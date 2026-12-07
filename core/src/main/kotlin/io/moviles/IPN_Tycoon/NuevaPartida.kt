package io.moviles.IPN_Tycoon

import io.moviles.IPN_Tycoon.rival.OpcionRival
import io.moviles.IPN_Tycoon.rival.RivalPerfil
import io.moviles.IPN_Tycoon.rival.RivalState

/**
 * Deja el estado global listo para una partida nueva. Lo usan "Nueva partida"
 * (SeleccionPartida) y un slot vacío (PartidasGuardadas). No depende de libGDX.
 */
object NuevaPartida {

    /**
     * @param opcion Lo elegido en el selector: sin rival o una dificultad.
     * @param slot   Slot donde se guardará la partida, si ya se eligió uno.
     */
    fun iniciar(opcion: OpcionRival, slot: Int? = null) {
        // En debug, AndroidLauncher sube el presupuesto para probar; en release es DINERO_INICIAL_REAL.
        GameState.reset(GameState.presupuestoNuevaPartida())
        if (slot != null) GameState.slotActual = slot
        RivalState.reset()
        // "Sin rival" deja el perfil en NORMAL: si luego se activa desde el menú, juega como siempre.
        RivalState.aplicarPerfil(opcion.perfil ?: RivalPerfil.NORMAL)
        PropiedadRepository.resetProgress()
        Configuracion.rivalActivo = opcion.perfil != null
    }
}
