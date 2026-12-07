package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.GameState

/**
 * Reloj del día de juego y reglas de la noche.
 *
 * Un día de juego dura [ciclosPorDia] ciclos y va de las 06:00 a las 06:00 del día siguiente.
 * La hora sale de [GameState.ciclosJugados], así que se conserva al guardar y cargar.
 *
 * De noche (21:00 a 06:00) los edificios producen a la mitad de velocidad,
 * salvo que el jugador pague por encender las luces del campus esa noche.
 *
 * No depende de libGDX, así que se puede probar con pruebas unitarias.
 */
class CicloDiaNoche(val ciclosPorDia: Int = 4) {

    init {
        require(ciclosPorDia > 0) { "Un día debe tener al menos un ciclo." }
    }

    /** Día en que se pagaron las luces (solo sirven esa noche). */
    private var diaLucesPagadas = -1

    /** Día de juego (1, 2, 3…). */
    fun dia(ciclosJugados: Int): Int = ciclosJugados / ciclosPorDia + 1

    /** Hora decimal entre 0 y 24 (6.5 = 06:30). */
    fun hora(ciclosJugados: Int, progresoCiclo: Float): Float {
        val avanceDia = ((ciclosJugados % ciclosPorDia) + progresoCiclo.coerceIn(0f, 1f)) / ciclosPorDia
        return (HORA_INICIO + avanceDia * 24f) % 24f
    }

    fun esNoche(hora: Float): Boolean = hora >= HORA_ANOCHECER || hora < HORA_AMANECER

    /** "HH:MM" en bloques de 10 minutos para que el reloj no parpadee. */
    fun textoHora(hora: Float): String {
        val totalMin = ((hora * 60f).toInt() / 10) * 10
        return "%02d:%02d".format((totalMin / 60) % 24, totalMin % 60)
    }

    /**
     * Qué tan oscuro se ve el mapa (0 = pleno día, [OSCURIDAD_MAX] = noche cerrada).
     * Atardece de 19:00 a 21:00 y amanece de 05:00 a 07:00.
     */
    fun oscuridad(hora: Float): Float = when {
        hora >= 21f || hora < 5f -> OSCURIDAD_MAX
        hora >= 19f              -> (hora - 19f) / 2f * OSCURIDAD_MAX
        hora < 7f                -> (7f - hora) / 2f * OSCURIDAD_MAX
        else                     -> 0f
    }

    /**
     * Color del cielo (fondo fuera del mapa) a cierta hora: azul de día,
     * naranja al atardecer, azul marino de noche y salmón al amanecer.
     */
    fun colorCielo(hora: Float): ColorCielo {
        val h = ((hora % 24f) + 24f) % 24f
        val i = PUNTOS_CIELO.indexOfLast { it.first <= h }.coerceAtLeast(0)
        val (h1, c1) = PUNTOS_CIELO[i]
        val (h2, c2) = PUNTOS_CIELO[(i + 1).coerceAtMost(PUNTOS_CIELO.lastIndex)]
        val t = if (h2 > h1) ((h - h1) / (h2 - h1)).coerceIn(0f, 1f) else 0f
        return ColorCielo(
            c1.r + (c2.r - c1.r) * t,
            c1.g + (c2.g - c1.g) * t,
            c1.b + (c2.b - c1.b) * t
        )
    }

    /** Tinte cálido sobre el mapa (0..[TINTE_CALIDO_MAX]): sube al atardecer (19:30) y al amanecer (06:00). */
    fun tinteCalido(hora: Float): Float {
        fun pico(centro: Float, ancho: Float) =
            (1f - kotlin.math.abs(hora - centro) / ancho).coerceAtLeast(0f)
        return maxOf(pico(19.5f, 1.5f), pico(6f, 1.2f)) * TINTE_CALIDO_MAX
    }

    /** Qué tanto se ven las estrellas (0 de día, 1 de noche cerrada). */
    fun brilloEstrellas(hora: Float): Float = oscuridad(hora) / OSCURIDAD_MAX

    // ── Luces ─────────────────────────────────────────────────────────

    fun lucesEncendidas(ciclosJugados: Int): Boolean = diaLucesPagadas == dia(ciclosJugados)

    /** Costo de encender las luces: crece con el número de edificios comprados. */
    fun costoLuces(edificiosComprados: Int): Long =
        maxOf(COSTO_LUCES_MINIMO, edificiosComprados * COSTO_LUCES_POR_EDIFICIO)

    /**
     * Paga y enciende las luces para la noche actual.
     * @return false si es de día, ya estaban encendidas o no alcanza el dinero.
     */
    fun encenderLuces(ciclosJugados: Int, progresoCiclo: Float, edificiosComprados: Int): Boolean {
        if (!esNoche(hora(ciclosJugados, progresoCiclo))) return false
        if (lucesEncendidas(ciclosJugados)) return false
        val costo = costoLuces(edificiosComprados)
        if (!GameState.gastar(costo)) return false
        CoinHistoryManager.registrar("Luces nocturnas", -costo, TipoMovimientoMoneda.SERVICIO, ciclo = ciclosJugados)
        diaLucesPagadas = dia(ciclosJugados)
        return true
    }

    /** Velocidad de producción de los edificios: 0.5 de noche sin luces, 1 el resto del tiempo. */
    fun multiplicadorProduccion(ciclosJugados: Int, progresoCiclo: Float): Float {
        val noche = esNoche(hora(ciclosJugados, progresoCiclo))
        return if (noche && !lucesEncendidas(ciclosJugados)) MULTIPLICADOR_NOCHE else 1f
    }

    /** true justo al empezar un día nuevo (después del primer día). */
    fun esAmanecer(ciclosJugados: Int): Boolean =
        ciclosJugados > 0 && ciclosJugados % ciclosPorDia == 0

    fun reiniciar() {
        diaLucesPagadas = -1
    }

    companion object {
        const val HORA_INICIO = 6f
        const val HORA_AMANECER = 6f
        const val HORA_ANOCHECER = 21f
        const val OSCURIDAD_MAX = 0.6f
        const val TINTE_CALIDO_MAX = 0.22f
        const val MULTIPLICADOR_NOCHE = 0.5f
        const val COSTO_LUCES_MINIMO = 5_000L
        const val COSTO_LUCES_POR_EDIFICIO = 3_000L

        private val NOCHE     = ColorCielo(0.02f, 0.03f, 0.10f)
        private val AMANECER  = ColorCielo(0.95f, 0.62f, 0.45f)
        private val DIA       = ColorCielo(0.55f, 0.75f, 0.95f)
        private val ATARDECER = ColorCielo(0.95f, 0.50f, 0.30f)
        private val ANOCHECER = ColorCielo(0.07f, 0.06f, 0.20f)

        /** Puntos clave (hora, color) del cielo; entre ellos se mezcla. */
        private val PUNTOS_CIELO = listOf(
            0f to NOCHE, 5f to NOCHE, 6.5f to AMANECER, 8f to DIA,
            17.5f to DIA, 19.5f to ATARDECER, 21f to ANOCHECER, 24f to NOCHE
        )
    }
}

/** Color RGB del cielo (0..1), sin depender de libGDX. */
data class ColorCielo(val r: Float, val g: Float, val b: Float)

/** Resumen que se muestra al amanecer. */
data class ResumenDia(
    val dia: Int,
    val ganado: Long,
    val gastado: Long,
    val balance: Long,
    val cambioReputacion: Int
)

/**
 * Lleva la cuenta de lo ganado y gastado durante el día observando el dinero cada frame.
 * Cualquier subida cuenta como ganancia y cualquier bajada como gasto.
 */
class RegistroDia {

    var dia: Int = 0
        private set
    private var dineroInicial = 0L
    private var reputacionInicial = 0
    private var ultimoDinero = 0L
    private var ganado = 0L
    private var gastado = 0L

    val iniciado: Boolean get() = dia > 0

    fun iniciar(dia: Int, dinero: Long, reputacion: Int) {
        this.dia = dia
        dineroInicial = dinero
        reputacionInicial = reputacion
        ultimoDinero = dinero
        ganado = 0L
        gastado = 0L
    }

    /** Se llama cada frame. Si no se había iniciado, empieza el registro en el día indicado. */
    fun observar(dinero: Long, reputacion: Int, diaActual: Int) {
        if (!iniciado) {
            iniciar(diaActual, dinero, reputacion)
            return
        }
        val diferencia = dinero - ultimoDinero
        if (diferencia > 0) ganado += diferencia else gastado -= diferencia
        ultimoDinero = dinero
    }

    fun cerrar(dinero: Long, reputacion: Int): ResumenDia {
        observar(dinero, reputacion, dia)
        return ResumenDia(
            dia              = dia,
            ganado           = ganado,
            gastado          = gastado,
            balance          = dinero - dineroInicial,
            cambioReputacion = reputacion - reputacionInicial
        )
    }

    fun reiniciar() {
        dia = 0
    }
}
