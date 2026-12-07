package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.ProgresoAdministrador
import io.moviles.IPN_Tycoon.Propiedad
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.rival.RivalState
import kotlin.math.ceil
import kotlin.math.min

/** Cuánto tarda cada obra según lo que cuesta el edificio y el nivel que se va a construir. */
object TiemposDeObra {

    const val ECONOMICO = 30
    const val MEDIANO = 60
    const val CARO = 120

    private const val PRECIO_MEDIANO = 400_000L
    private const val PRECIO_CARO = 1_000_000L

    /** Segundos para construir el nivel 1. */
    fun base(precio: Long): Int = when {
        precio < PRECIO_MEDIANO -> ECONOMICO
        precio <= PRECIO_CARO   -> MEDIANO
        else                    -> CARO
    }

    /** Cada nivel tarda el doble que el anterior. */
    fun segundos(propiedad: Propiedad, nivelDestino: Int): Float =
        (base(propiedad.precio) * (1 shl (nivelDestino.coerceAtLeast(1) - 1))).toFloat()

    /** "1:45" */
    fun texto(segundos: Float): String {
        val total = ceil(segundos.coerceAtLeast(0f)).toInt()
        return "${total / 60}:${(total % 60).toString().padStart(2, '0')}"
    }
}

/** Una compra o mejora encargada a las cuadrillas. */
data class Trabajo(
    val propiedadId: String,
    val nivelDestino: Int,
    val costo: Long,
    val duracion: Float,
    var restante: Float = duracion
) {
    val esMejora: Boolean get() = nivelDestino > 1
    val transcurrido: Float get() = duracion - restante
}

sealed class ResultadoEncargo {
    data class Iniciado(val trabajo: Trabajo) : ResultadoEncargo()
    data class EnCola(val trabajo: Trabajo, val posicion: Int) : ResultadoEncargo()
    data class SaldoInsuficiente(val faltante: Long) : ResultadoEncargo()
    data object YaEncargado : ResultadoEncargo()
    data object ColaLlena : ResultadoEncargo()
    data object NivelMaximo : ResultadoEncargo()
    /** El edificio es del Instituto Rival: el jugador no lo puede encargar. */
    data object PropiedadDelRival : ResultadoEncargo()
    /** Falta conocimiento: hay que superar retos hasta llegar al nivel [requerido]. */
    data class ConocimientoInsuficiente(val requerido: Int, val actual: Int) : ResultadoEncargo()
}

/**
 * Las cuadrillas de construcción: cuántas hay, en qué trabajan y qué está esperando turno.
 *
 * El dinero se cobra al encargar, pero la propiedad cambia hasta que la obra termina.
 * No depende de libGDX, así que se puede probar con pruebas unitarias.
 */
object GestorCuadrillas {

    const val MAXIMO_CUADRILLAS = 3
    const val MAXIMO_EN_COLA = 5
    const val COSTO_SEGUNDA = 500_000L
    const val COSTO_TERCERA = 1_500_000L
    /** Terminar ya una obra recién empezada cuesta esta parte de su precio. */
    const val RECARGO_TERMINAR = 0.5
    const val MINIMO_TERMINAR = 1_000L

    var cuadrillas: Int = 1
        private set

    private val enCurso = mutableListOf<Trabajo>()
    private val enEspera = mutableListOf<Trabajo>()
    /** Obras terminadas que la pantalla todavía no ha anunciado. */
    private val porAvisar = mutableListOf<Trabajo>()

    val activos: List<Trabajo> get() = enCurso.toList()
    val cola: List<Trabajo> get() = enEspera.toList()
    val ocupadas: Int get() = enCurso.size
    val libres: Int get() = (cuadrillas - enCurso.size).coerceAtLeast(0)

    fun trabajo(propiedadId: String): Trabajo? =
        enCurso.find { it.propiedadId == propiedadId } ?: enEspera.find { it.propiedadId == propiedadId }

    fun estaActivo(propiedadId: String): Boolean = enCurso.any { it.propiedadId == propiedadId }

    /** Turno en la cola empezando en 1, o 0 si no está esperando. */
    fun posicionEnCola(propiedadId: String): Int = enEspera.indexOfFirst { it.propiedadId == propiedadId } + 1

    /** Encarga la compra o la siguiente mejora. Solo cobra si la obra queda en curso o en cola. */
    fun encargar(propiedad: Propiedad): ResultadoEncargo {
        if (trabajo(propiedad.id) != null) return ResultadoEncargo.YaEncargado
        if (!propiedad.comprada && RivalState.posee(propiedad.id)) return ResultadoEncargo.PropiedadDelRival
        val costo = ReglaDeCompra.costoSiguiente(propiedad) ?: return ResultadoEncargo.NivelMaximo
        if (!ProgresoAdministrador.puedeConstruirOMejorar(propiedad)) {
            return ResultadoEncargo.ConocimientoInsuficiente(
                requerido = ProgresoAdministrador.conocimientoRequerido(propiedad),
                actual = ProgresoAdministrador.nivelConocimiento
            )
        }
        if (libres == 0 && enEspera.size >= MAXIMO_EN_COLA) return ResultadoEncargo.ColaLlena
        if (!GameState.gastar(costo)) return ResultadoEncargo.SaldoInsuficiente(costo - GameState.dinero)

        val nivel = if (propiedad.comprada) propiedad.nivel + 1 else 1
        CoinHistoryManager.registrar(
            concepto = if (nivel == 1) "Compra: ${propiedad.nombre}" else "Mejora Nvl $nivel: ${propiedad.nombre}",
            monto = -costo,
            tipo = TipoMovimientoMoneda.OBRA
        )
        val nuevo = Trabajo(propiedad.id, nivel, costo, TiemposDeObra.segundos(propiedad, nivel))
        return if (libres > 0) {
            enCurso.add(nuevo)
            ResultadoEncargo.Iniciado(nuevo)
        } else {
            enEspera.add(nuevo)
            ResultadoEncargo.EnCola(nuevo, enEspera.size)
        }
    }

    /**
     * Hace avanzar las obras. Sirve igual para un cuadro del juego que para las horas que estuvo cerrado:
     * cuando una cuadrilla se desocupa, la siguiente obra aprovecha el tiempo que sobra.
     * @return Obras que terminaron en esta llamada.
     */
    fun avanzar(segundos: Float): List<Trabajo> {
        val terminadas = mutableListOf<Trabajo>()
        var sobrante = segundos
        repartir()
        while (sobrante > 0f && enCurso.isNotEmpty()) {
            val paso = min(sobrante, enCurso.minOf { it.restante })
            enCurso.forEach { it.restante -= paso }
            sobrante -= paso
            enCurso.filter { it.restante <= MARGEN }.forEach {
                entregar(it)
                terminadas.add(it)
            }
            repartir()
        }
        return terminadas
    }

    // ── Terminar ya, cancelar y reordenar ────────────────────────────

    /** Precio por terminar al instante una obra en curso: baja conforme avanza. */
    fun costoTerminarYa(propiedadId: String): Long? {
        val t = enCurso.find { it.propiedadId == propiedadId } ?: return null
        val proporcion = (t.restante / t.duracion).toDouble().coerceIn(0.0, 1.0)
        return ceil(t.costo * RECARGO_TERMINAR * proporcion).toLong().coerceAtLeast(MINIMO_TERMINAR)
    }

    fun terminarYa(propiedadId: String): Boolean {
        val precio = costoTerminarYa(propiedadId) ?: return false
        if (!GameState.gastar(precio)) return false
        CoinHistoryManager.registrar("Terminar ya: ${nombreDe(propiedadId)}", -precio, TipoMovimientoMoneda.OBRA)
        entregar(enCurso.first { it.propiedadId == propiedadId })
        repartir()
        return true
    }

    /** Lo que se recupera al cancelar: todo si seguía en cola, la mitad si ya había empezado. */
    fun reembolso(propiedadId: String): Long? {
        val t = trabajo(propiedadId) ?: return null
        return if (estaActivo(propiedadId)) t.costo / 2 else t.costo
    }

    /** @return El dinero devuelto, o null si no había obra. */
    fun cancelar(propiedadId: String): Long? {
        val devuelto = reembolso(propiedadId) ?: return null
        enCurso.removeAll { it.propiedadId == propiedadId }
        enEspera.removeAll { it.propiedadId == propiedadId }
        GameState.acreditar(devuelto)
        CoinHistoryManager.registrar("Obra cancelada: ${nombreDe(propiedadId)}", devuelto, TipoMovimientoMoneda.REEMBOLSO)
        repartir()
        return devuelto
    }

    private fun nombreDe(propiedadId: String): String =
        PropiedadRepository.getPropiedad(propiedadId)?.nombre ?: propiedadId

    /** Sube un lugar en la cola. */
    fun adelantar(propiedadId: String): Boolean {
        val i = enEspera.indexOfFirst { it.propiedadId == propiedadId }
        if (i <= 0) return false
        enEspera.add(i - 1, enEspera.removeAt(i))
        return true
    }

    // ── Cuadrillas ───────────────────────────────────────────────────

    fun costoContratar(): Long? = when (cuadrillas) {
        1    -> COSTO_SEGUNDA
        2    -> COSTO_TERCERA
        else -> null
    }

    fun contratar(): Boolean {
        val costo = costoContratar() ?: return false
        if (!GameState.gastar(costo)) return false
        CoinHistoryManager.registrar("Contratar cuadrilla ${cuadrillas + 1}", -costo, TipoMovimientoMoneda.SERVICIO)
        cuadrillas++
        repartir()
        return true
    }

    /** Entrega una sola vez las obras terminadas desde la última consulta. */
    fun consumirTerminadas(): List<Trabajo> = porAvisar.toList().also { porAvisar.clear() }

    fun reiniciar() {
        cuadrillas = 1
        enCurso.clear()
        enEspera.clear()
        porAvisar.clear()
    }

    // ── Guardado ─────────────────────────────────────────────────────

    /** "2|escom_hitbox:1:300000:30.0:12.5|cafeteria:2:150000:60.0:60.0" (cuadrillas | en curso | en cola) */
    fun exportar(): String {
        fun lista(trabajos: List<Trabajo>) =
            trabajos.joinToString(",") { "${it.propiedadId}:${it.nivelDestino}:${it.costo}:${it.duracion}:${it.restante}" }
        return "$cuadrillas|${lista(enCurso)}|${lista(enEspera)}"
    }

    /**
     * Reemplaza el estado por el guardado. Las propiedades ya deben estar cargadas.
     * Un texto vacío (partidas anteriores) deja una cuadrilla sin obras; las entradas inválidas se ignoran.
     */
    fun restaurar(texto: String) {
        reiniciar()
        val partes = texto.split("|")
        if (partes.size != 3) return
        cuadrillas = (partes[0].toIntOrNull() ?: 1).coerceIn(1, MAXIMO_CUADRILLAS)
        (leer(partes[1]) + leer(partes[2]))
            .distinctBy { it.propiedadId }
            .forEach { if (libres > 0) enCurso.add(it) else enEspera.add(it) }
    }

    private fun leer(lista: String): List<Trabajo> = lista.split(",").mapNotNull { entrada ->
        val c = entrada.split(":")
        if (c.size != 5) return@mapNotNull null
        val propiedad = PropiedadRepository.getPropiedad(c[0]) ?: return@mapNotNull null
        val nivel = c[1].toIntOrNull() ?: return@mapNotNull null
        val costo = c[2].toLongOrNull() ?: return@mapNotNull null
        val duracion = c[3].toFloatOrNull() ?: return@mapNotNull null
        val restante = c[4].toFloatOrNull() ?: return@mapNotNull null
        val siguiente = if (propiedad.comprada) propiedad.nivel + 1 else 1
        if (nivel != siguiente || nivel > propiedad.mejoraMax || costo < 0 || !(duracion > 0f)) return@mapNotNull null
        Trabajo(propiedad.id, nivel, costo, duracion, restante.coerceIn(0f, duracion))
    }

    private fun repartir() {
        while (libres > 0 && enEspera.isNotEmpty()) enCurso.add(enEspera.removeAt(0))
    }

    private fun entregar(t: Trabajo) {
        t.restante = 0f
        enCurso.remove(t)
        PropiedadRepository.getPropiedad(t.propiedadId)?.let {
            it.comprada = true
            it.nivel = t.nivelDestino
            // Con el rival apagado pudo encargarse un edificio suyo: deja de ser del rival
            // para que no tenga dos dueños al volver a encenderlo (igual que ReglaDeCompra).
            RivalState.edificios.remove(it.id)
        }
        porAvisar.add(t)
    }

    private const val MARGEN = 0.001f
}
