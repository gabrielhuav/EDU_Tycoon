package io.moviles.IPN_Tycoon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveSlotDeleteRulesTest {

    @Test
    fun nombreVisibleUsaNombreDeEscuelaYRecortaEspacios() {
        assertEquals("ESCOM IPN", SaveSlotDeleteRules.nombreVisible(1, "  ESCOM IPN  "))
    }

    @Test
    fun nombreVisibleUsaRespaldoCuandoEstaVacioONulo() {
        assertEquals("Partida 2", SaveSlotDeleteRules.nombreVisible(2, ""))
        assertEquals("Partida 3", SaveSlotDeleteRules.nombreVisible(3, "   "))
        assertEquals("Partida 1", SaveSlotDeleteRules.nombreVisible(1, null))
    }

    @Test
    fun mensajeConfirmacionIncluyeEscuelaDirectorSlotYCiclos() {
        val mensaje = SaveSlotDeleteRules.mensajeConfirmacion(
            slotNum = 1,
            nombreEscuela = "Poli Norte",
            nombreJugador = "Carlos",
            ciclosJugados = 5,
        )
        assertTrue(mensaje.contains("Poli Norte"))
        assertTrue(mensaje.contains("(Carlos)"))
        assertTrue(mensaje.contains("Slot 1"))
        assertTrue(mensaje.contains("Ciclos jugados: 5"))
    }

    @Test
    fun mensajeConfirmacionOmiteParentesisSinDirectorYSaneaCiclosNegativos() {
        val mensaje = SaveSlotDeleteRules.mensajeConfirmacion(
            slotNum = 2,
            nombreEscuela = "  ",
            nombreJugador = "   ",
            ciclosJugados = -3,
        )
        assertTrue(mensaje.contains("Partida 2"))
        assertFalse(mensaje.contains("()"))
        assertTrue(mensaje.contains("Ciclos jugados: 0"))
    }

    @Test
    fun etiquetaSlotVacioIncluyeAcentoYNumero() {
        assertEquals("Slot 1 vacío", SaveSlotDeleteRules.etiquetaSlotVacio(1))
        assertEquals("Slot 3 vacío", SaveSlotDeleteRules.etiquetaSlotVacio(3))
    }
}
