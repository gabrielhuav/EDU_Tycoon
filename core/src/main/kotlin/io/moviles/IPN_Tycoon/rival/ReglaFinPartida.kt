package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.engine.Resultado

/**
 * Condiciones de fin de partida contra el rival (logica pura).
 *
 * Los valores dependen de la dificultad ([RivalState.perfil]); las constantes son las del
 * perfil NORMAL. Desde el ciclo [CICLO_MINIMO]: cuota >= [UMBRAL_VICTORIA] durante [CICLOS_REQUERIDOS]
 * ciclos seguidos es victoria; cuota <= [UMBRAL_DERROTA] durante el mismo numero es derrota.
 * Los contadores viven en [RivalState] y se reinician si la condicion se rompe.
 * El resultado se informa una sola vez por partida ([RivalState.finPartidaMostrado]).
 */
object ReglaFinPartida {

    const val CICLO_MINIMO = 10
    const val UMBRAL_VICTORIA = 0.70
    const val UMBRAL_DERROTA = 0.25
    const val CICLOS_REQUERIDOS = 3

    /** Devuelve el resultado la primera vez que se cumple una condicion; null en otro caso. */
    fun evaluar(ciclo: Int, cuotaJugador: Double, state: RivalState = RivalState): Resultado? {
        val p = state.parametros
        if (state.finPartidaMostrado || ciclo < p.cicloMinimoFin) return null

        state.ciclosVictoria = if (cuotaJugador >= p.umbralVictoria) state.ciclosVictoria + 1 else 0
        state.ciclosDerrota = if (cuotaJugador <= p.umbralDerrota) state.ciclosDerrota + 1 else 0

        val resultado = when {
            state.ciclosVictoria >= p.ciclosRequeridos -> Resultado.VICTORIA
            state.ciclosDerrota >= p.ciclosRequeridos -> Resultado.DERROTA
            else -> null
        }
        if (resultado != null) state.finPartidaMostrado = true
        return resultado
    }
}
