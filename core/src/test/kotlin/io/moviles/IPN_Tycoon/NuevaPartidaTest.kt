package io.moviles.IPN_Tycoon

import io.moviles.IPN_Tycoon.rival.OpcionRival
import io.moviles.IPN_Tycoon.rival.RivalPerfil
import io.moviles.IPN_Tycoon.rival.RivalState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NuevaPartidaTest {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        RivalState.reset()
        Configuracion.rivalActivo = true
    }

    @After
    fun tearDown() {
        Configuracion.rivalActivo = false
    }

    @Test
    fun `no rival turns the rival off and keeps the normal profile`() {
        NuevaPartida.iniciar(OpcionRival.SIN_RIVAL)
        assertFalse(Configuracion.rivalActivo)
        assertEquals(RivalPerfil.NORMAL, RivalState.perfil)
        assertEquals(RivalState.DINERO_INICIAL, RivalState.dinero)
    }

    @Test
    fun `each difficulty turns the rival on with its profile and money`() {
        for (opcion in listOf(OpcionRival.FACIL, OpcionRival.NORMAL, OpcionRival.DIFICIL)) {
            Configuracion.rivalActivo = false
            NuevaPartida.iniciar(opcion)
            assertTrue(opcion.name, Configuracion.rivalActivo)
            assertEquals(opcion.perfil, RivalState.perfil)
            assertEquals(opcion.perfil!!.p.dineroInicial, RivalState.dinero)
        }
    }

    @Test
    fun `the player starts with the usual budget`() {
        GameState.dinero = 1L
        NuevaPartida.iniciar(OpcionRival.DIFICIL)
        assertEquals(GameState.DINERO_INICIAL_REAL, GameState.dinero)
    }

    @Test
    fun `the slot is set only when one was chosen`() {
        NuevaPartida.iniciar(OpcionRival.FACIL)
        assertEquals(0, GameState.slotActual)
        NuevaPartida.iniciar(OpcionRival.FACIL, slot = 2)
        assertEquals(2, GameState.slotActual)
    }

    @Test
    fun `the previous game is cleared`() {
        PropiedadRepository.getPropiedad("cafeteria")!!.apply { comprada = true; nivel = 2 }
        RivalState.edificios["Museo"] = 1
        RivalState.bitacora.registrar(5, "x")
        GameState.ciclosJugados = 30

        NuevaPartida.iniciar(OpcionRival.NORMAL)

        assertTrue(PropiedadRepository.propiedades.values.none { it.comprada })
        assertTrue(RivalState.edificios.isEmpty())
        assertTrue(RivalState.bitacora.ultimas().isEmpty())
        assertEquals(0, GameState.ciclosJugados)
    }
}
