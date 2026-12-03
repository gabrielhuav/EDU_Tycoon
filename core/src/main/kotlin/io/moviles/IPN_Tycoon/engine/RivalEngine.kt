package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.rival.MercadoAlumnos
import io.moviles.IPN_Tycoon.rival.RivalAccion
import io.moviles.IPN_Tycoon.rival.RivalAgent
import io.moviles.IPN_Tycoon.rival.ReglaFinPartida
import io.moviles.IPN_Tycoon.rival.RivalState
import io.moviles.IPN_Tycoon.rival.descripcion
import kotlin.math.roundToLong

/** Resultado de la partida contra el rival (lo usa la etapa de fin de partida). */
enum class Resultado { VICTORIA, DERROTA }

/**
 * Acredita los ingresos del rival y le da un turno a su IA cada ciclo.
 * Corre despues de STUDENTS (ResolutionOrder.RIVAL).
 */
class RivalEngine(
    private val agent: RivalAgent = RivalAgent(),
    private val onAccion: (RivalAccion) -> Unit = {},
    private val cicloActual: (Int) -> Int = { it },
    private val onFinPartida: (Resultado) -> Unit = {}
) : GameCycleListener {

    override val resolutionOrder = ResolutionOrder.RIVAL

    override fun onResolveCycle(cycle: Int) {
        // Apagado en la configuración: el rival no cobra, no juega y no hay fin de partida.
        if (!Configuracion.rivalActivo) return
        // El ingreso del rival escala con su dificultad (x1.0 en NORMAL).
        RivalState.dinero += (MercadoAlumnos.ingresoRival() * RivalState.parametros.multiplicadorIngreso).roundToLong()
        val ciclo = cicloActual(cycle)
        agent.tomarTurno(ciclo).forEach { accion ->
            // La bitácora alimenta la ventana "Inteligencia del rival".
            RivalState.bitacora.registrar(ciclo, accion.descripcion())
            onAccion(accion)
        }
        ReglaFinPartida.evaluar(ciclo, MercadoAlumnos.cuotaJugador())?.let(onFinPartida)
    }
}
