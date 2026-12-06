package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.rival.RivalAgent
import io.moviles.IPN_Tycoon.rival.RivalState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Integración entre las cuadrillas de construcción y el Instituto Rival. */
class CuadrillasRivalTest {

    private val cafeteria get() = PropiedadRepository.getPropiedad("cafeteria")!!

    @Before
    fun preparar() {
        PropiedadRepository.resetProgress()
        GameState.reset(GameState.DINERO_INICIAL_TEST)
        RivalState.reset()
        Configuracion.rivalActivo = true
    }

    @After
    fun limpiar() {
        PropiedadRepository.resetProgress()
        GameState.reset()
        RivalState.reset()
        Configuracion.rivalActivo = false
    }

    @Test
    fun `no se puede encargar la obra de un edificio del rival`() {
        RivalState.edificios["cafeteria"] = 1
        val dinero = GameState.dinero

        assertEquals(ResultadoEncargo.PropiedadDelRival, GestorCuadrillas.encargar(cafeteria))
        assertEquals(dinero, GameState.dinero)   // no se cobra nada
    }

    @Test
    fun `el rival no compra un terreno con obra encargada por el jugador`() {
        assertTrue(GestorCuadrillas.encargar(cafeteria) is ResultadoEncargo.Iniciado)
        assertFalse(cafeteria in RivalAgent().edificiosLibres())
    }

    @Test
    fun `al entregar la obra el edificio deja de ser del rival`() {
        Configuracion.rivalActivo = false            // con el rival apagado sí se puede encargar
        RivalState.edificios["cafeteria"] = 1
        assertTrue(GestorCuadrillas.encargar(cafeteria) is ResultadoEncargo.Iniciado)

        GestorCuadrillas.avanzar(TiemposDeObra.segundos(cafeteria, 1) + 1f)

        assertTrue(cafeteria.comprada)
        assertFalse(RivalState.edificios.containsKey("cafeteria"))
    }
}
