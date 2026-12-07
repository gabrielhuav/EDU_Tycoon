package io.moviles.IPN_Tycoon.engine

/**
 * Línea de tiempo de una obra: preparación (aparece el terreno y la grúa), un bloque tras otro
 * y cierre (se retira la grúa). No depende de libGDX.
 *
 * @param bloques Números de bloque en el orden en que se colocan.
 * @param remodela En una mejora, cada bloque es una zona: primero se retira lo viejo y luego baja lo nuevo.
 */
class ObraEnCurso(
    val propiedadId: String,
    val bloques: List<Int>,
    val esMejora: Boolean,
    val remodela: Boolean = false
) {

    val preparacion: Float = when {
        remodela -> 1f
        esMejora -> 0.4f
        else     -> 1.2f
    }
    val cierre: Float = when {
        remodela -> 1.1f
        esMejora -> 0.9f
        else     -> 1.3f
    }
    val duracionBloque: Float = when {
        remodela -> (MAXIMO_REMODELANDO / bloques.size.coerceAtLeast(1)).coerceAtMost(1.3f)
        esMejora -> 0.9f
        else     -> (MAXIMO_COLOCANDO / bloques.size.coerceAtLeast(1)).coerceAtMost(1.05f)
    }

    private val finDeColocacion = preparacion + duracionBloque * bloques.size
    val duracionTotal: Float = finDeColocacion + cierre

    var tiempo: Float = 0f
        private set

    init {
        require(bloques.isNotEmpty()) { "Una obra necesita al menos un bloque" }
    }

    /** Segundos de animación en tiempo real: mueve a los trabajadores aunque la obra sea larga. */
    var reloj: Float = 0f
        private set

    /** Segundos que faltan según las cuadrillas, o null si la animación corre por su cuenta. */
    var restante: Float? = null
        private set

    private var avanceReal: Float? = null
    private var finalizando = false

    fun avanzar(delta: Float) {
        if (delta <= 0f) return
        reloj += delta
        if (avanceReal != null && !finalizando) return
        tiempo = if (finalizando && tiempo < finDeColocacion) {
            // Si se terminó antes de tiempo, lo que faltaba se coloca deprisa
            (tiempo + delta * PRISA).coerceAtMost(finDeColocacion)
        } else {
            (tiempo + delta).coerceAtMost(duracionTotal)
        }
    }

    /** true en una mejora larga: la grúa se mueve sin pausas, tan despacio como dure su turno. */
    val continua: Boolean get() = esMejora && avanceReal != null && !finalizando

    /**
     * Ajusta la animación a una obra larga. Al construir, cada bloque espera su turno colgado de la
     * grúa y baja en los últimos segundos; al mejorar, el movimiento se reparte en todo el turno.
     */
    fun sincronizar(transcurrido: Float, duracion: Float) {
        if (finalizando || duracion <= 0f) return
        val hecho = transcurrido.coerceIn(0f, duracion)
        avanceReal = hecho / duracion
        restante = duracion - hecho
        val util = duracion - preparacion
        tiempo = if (hecho < preparacion || util <= 0f) {
            hecho.coerceAtMost(preparacion)
        } else {
            val turno = util / bloques.size
            val enTurnos = ((hecho - preparacion) / turno).coerceAtMost(bloques.size - 0.001f)
            val indice = enTurnos.toInt()
            val dentro = (enTurnos - indice) * turno
            val avance = (if (esMejora) {
                // El polvo del final se asienta pronto; el resto del turno es para retirar y colocar
                val asentar = (turno * (1f - ENCAJE)).coerceAtMost(MAXIMO_ASENTANDO)
                val colocar = turno - asentar
                if (dentro < colocar) ENCAJE * dentro / colocar
                else ENCAJE + (1f - ENCAJE) * (dentro - colocar) / asentar
            } else {
                val movimiento = duracionBloque.coerceAtMost(turno)
                (dentro - (turno - movimiento)) / movimiento
            }).coerceIn(0f, 0.999f)
            preparacion + duracionBloque * (indice + avance)
        }
    }

    /** La obra quedó pagada y entregada: solo falta que la animación cierre. */
    fun finalizar() {
        finalizando = true
        avanceReal = 1f
        restante = 0f
    }

    /** true mientras un bloque espera su turno. */
    val esperando: Boolean
        get() = !esMejora && avanceReal != null && !finalizando && indiceActual >= 0 && avanceBloque <= 0.0005f

    val terminada: Boolean get() = tiempo >= duracionTotal

    /** true cuando el último bloque ya está en su lugar. */
    val colocacionCompleta: Boolean get() = tiempo >= finDeColocacion

    /** Segundos transcurridos desde que se colocó el último bloque. */
    val tiempoDeCierre: Float get() = (tiempo - finDeColocacion).coerceAtLeast(0f)

    private val posicion: Float get() = (tiempo - preparacion) / duracionBloque

    /** Índice (en [bloques]) del bloque que la grúa está trabajando, o -1 si no hay ninguno. */
    val indiceActual: Int
        get() = if (tiempo < preparacion || colocacionCompleta) -1 else posicion.toInt().coerceAtMost(bloques.size - 1)

    /** Avance del bloque actual de 0 a 1. A partir de [ENCAJE] ya está en su lugar. */
    val avanceBloque: Float
        get() = if (indiceActual < 0) 0f else (posicion - indiceActual).coerceIn(0f, 1f)

    /** Cuántos bloques de la lista ya están en su lugar. */
    val colocados: Int
        get() = when {
            colocacionCompleta -> bloques.size
            indiceActual < 0   -> 0
            else               -> indiceActual + if (avanceBloque >= ENCAJE) 1 else 0
        }

    /** Valor de la barra de progreso: llega a 1 al colocar el último bloque. */
    val progreso: Float get() = avanceReal ?: (tiempo / finDeColocacion).coerceIn(0f, 1f)

    /** Opacidad del terreno sólido sobre el fantasma. */
    val terreno: Float get() = (tiempo / (preparacion * 0.9f)).coerceIn(0f, 1f)

    /** Qué tanto está levantada la grúa: sube al inicio y baja durante el cierre. */
    val montaje: Float
        get() = if (!colocacionCompleta) (tiempo / (preparacion * 0.8f)).coerceIn(0f, 1f)
        else (1f - (tiempoDeCierre - 0.3f) / 0.6f).coerceIn(0f, 1f)

    companion object {
        const val ENCAJE = 0.78f
        /** En una remodelación, parte del turno de cada zona que se va en retirar lo viejo. */
        const val RETIRO = 0.36f
        private const val PRISA = 5f
        private const val MAXIMO_ASENTANDO = 1.1f
        private const val MAXIMO_COLOCANDO = 7.5f
        private const val MAXIMO_REMODELANDO = 6.9f
    }
}

/** Obras activas. Mientras un edificio nuevo está en obra todavía no genera ingresos. */
object GestorObras {

    private val obras = linkedMapOf<String, ObraEnCurso>()

    fun iniciar(
        propiedadId: String,
        plano: PlanoObra,
        esMejora: Boolean,
        mejora: PlanoMejora? = null
    ): ObraEnCurso {
        val remodelacion = mejora.takeIf { esMejora }
        val bloques = when {
            remodelacion != null -> (1..remodelacion.zonas.size).toList()
            esMejora             -> plano.bloquesDeMejora
            else                 -> (1..plano.numBloques).toList()
        }
        return ObraEnCurso(propiedadId, bloques, esMejora, remodelacion != null)
            .also { obras[propiedadId] = it }
    }

    fun obra(propiedadId: String): ObraEnCurso? = obras[propiedadId]

    /** true solo para un edificio recién comprado: las mejoras no detienen la producción. */
    fun enConstruccion(propiedadId: String): Boolean = obras[propiedadId]?.esMejora == false

    /** @return IDs de las obras que terminaron en esta llamada. */
    fun actualizar(delta: Float): List<String> {
        obras.values.forEach { it.avanzar(delta) }
        val terminadas = obras.values.filter { it.terminada }.map { it.propiedadId }
        terminadas.forEach { obras.remove(it) }
        return terminadas
    }

    /** Quita la animación de una obra cancelada. */
    fun quitar(propiedadId: String) { obras.remove(propiedadId) }

    /** Quita todas las animaciones (al salir de la partida o cargar otra). */
    fun reiniciar() = obras.clear()
}
