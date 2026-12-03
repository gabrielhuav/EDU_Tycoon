package io.moviles.IPN_Tycoon.rival

/**
 * Parametros que cambian segun la dificultad del Instituto Rival.
 *
 * @param dineroInicial        Dinero con el que empieza el rival.
 * @param multiplicadorIngreso Factor sobre el ingreso por ciclo del rival.
 * @param reservaMinima        Por debajo de este dinero el rival solo ahorra.
 * @param umbralCompetir       Cuota del jugador a partir de la cual el rival prefiere mejorar.
 * @param ciclosGracia         Ciclos iniciales en los que el rival no compra ni mejora.
 * @param cicloMinimoFin       Primer ciclo en el que puede terminar la partida.
 * @param ciclosRequeridos     Ciclos seguidos que debe mantenerse la condicion de fin.
 * @param umbralVictoria       Cuota del jugador que cuenta para la victoria.
 * @param umbralDerrota        Cuota del jugador que cuenta para la derrota.
 * @param ruido                Variacion aleatoria al elegir edificio (0 = siempre la mejor opcion).
 */
data class ParametrosRival(
    val dineroInicial: Long,
    val multiplicadorIngreso: Double,
    val reservaMinima: Long,
    val umbralCompetir: Double,
    val ciclosGracia: Int,
    val cicloMinimoFin: Int,
    val ciclosRequeridos: Int,
    val umbralVictoria: Double,
    val umbralDerrota: Double,
    val ruido: Double
)

/**
 * Dificultad del Instituto Rival. NORMAL conserva exactamente los valores que
 * tenia el rival antes de existir las dificultades, asi que las partidas
 * guardadas antes de este cambio se juegan igual.
 */
enum class RivalPerfil(val etiqueta: String, val descripcion: String, val p: ParametrosRival) {

    FACIL(
        "Fácil", "Empieza con menos dinero, gasta con cautela y es fácil de superar.",
        ParametrosRival(
            dineroInicial = 300_000L, multiplicadorIngreso = 0.8, reservaMinima = 250_000L,
            umbralCompetir = 0.75, ciclosGracia = 6, cicloMinimoFin = 10, ciclosRequeridos = 2,
            umbralVictoria = 0.60, umbralDerrota = 0.15, ruido = 0.25
        )
    ),
    NORMAL(
        "Normal", "El rival original: compra, mejora y compite por tus alumnos.",
        ParametrosRival(
            dineroInicial = RivalState.DINERO_INICIAL,
            multiplicadorIngreso = 1.0,
            reservaMinima = RivalAgent.RESERVA_MINIMA,
            umbralCompetir = RivalAgent.UMBRAL_COMPETIR,
            ciclosGracia = RivalAgent.CICLOS_GRACIA,
            cicloMinimoFin = ReglaFinPartida.CICLO_MINIMO,
            ciclosRequeridos = ReglaFinPartida.CICLOS_REQUERIDOS,
            umbralVictoria = ReglaFinPartida.UMBRAL_VICTORIA,
            umbralDerrota = ReglaFinPartida.UMBRAL_DERROTA,
            ruido = RivalAgent.RUIDO
        )
    ),
    DIFICIL(
        "Difícil", "Más dinero e ingresos, actúa desde el inicio y la partida dura más.",
        ParametrosRival(
            dineroInicial = 700_000L, multiplicadorIngreso = 1.25, reservaMinima = 80_000L,
            umbralCompetir = 0.45, ciclosGracia = 1, cicloMinimoFin = 15, ciclosRequeridos = 4,
            umbralVictoria = 0.80, umbralDerrota = 0.30, ruido = 0.0
        )
    )
}

/** Opciones del selector de partida nueva. [perfil] es null cuando no hay rival. */
enum class OpcionRival(val etiqueta: String, val descripcion: String, val perfil: RivalPerfil?) {
    SIN_RIVAL("Sin rival", "Juega solo, sin cuota de mercado ni fin de partida.", null),
    FACIL(RivalPerfil.FACIL.etiqueta, RivalPerfil.FACIL.descripcion, RivalPerfil.FACIL),
    NORMAL(RivalPerfil.NORMAL.etiqueta, RivalPerfil.NORMAL.descripcion, RivalPerfil.NORMAL),
    DIFICIL(RivalPerfil.DIFICIL.etiqueta, RivalPerfil.DIFICIL.descripcion, RivalPerfil.DIFICIL);

    companion object {
        /** Opción marcada al abrir el selector: el rival está apagado por defecto. */
        val PREDETERMINADA = SIN_RIVAL
    }
}
