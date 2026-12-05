package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RivalSerializacionV2Test {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        RivalState.reset()
        Configuracion.rivalActivo = true
    }

    @Test
    fun `every profile survives a save and load`() {
        for (perfil in RivalPerfil.values()) {
            RivalState.reset()
            RivalState.aplicarPerfil(perfil)
            RivalState.edificios["cafeteria"] = 2
            val s = RivalState.serializar()
            RivalState.reset()
            RivalState.deserializar(s)
            assertEquals(perfil, RivalState.perfil)
            assertEquals(perfil.p.dineroInicial, RivalState.dinero)
            assertEquals(2, RivalState.edificios["cafeteria"])
        }
    }

    @Test
    fun `the profile is always written as the seventh field`() {
        RivalState.aplicarPerfil(RivalPerfil.FACIL)
        val partes = RivalState.serializar().split("|")
        assertEquals(7, partes.size)
        assertEquals("FACIL", partes[6])
    }

    @Test
    fun `a game saved before difficulties loads as normal`() {
        RivalState.aplicarPerfil(RivalPerfil.DIFICIL)
        // Misma cadena que usa MigracionRivalTest.
        RivalState.deserializar("400000|EXPANDIR|0|0|0|cafeteria:1")
        assertEquals(RivalPerfil.NORMAL, RivalState.perfil)
        assertEquals(400_000L, RivalState.dinero)
        assertEquals(1, RivalState.edificios["cafeteria"])
    }

    @Test
    fun `a v1 game without buildings also loads`() {
        RivalState.deserializar("250000|AHORRAR|1|0|0|")
        assertEquals(RivalPerfil.NORMAL, RivalState.perfil)
        assertEquals(250_000L, RivalState.dinero)
        assertEquals(RivalEstado.AHORRAR, RivalState.estado)
        assertTrue(RivalState.edificios.isEmpty())
    }

    @Test
    fun `an unknown or blank profile resets the rival`() {
        for (malo in listOf("400000|EXPANDIR|0|0|0|cafeteria:1|EXTREMO",
                            "400000|EXPANDIR|0|0|0|cafeteria:1|",
                            "400000|EXPANDIR|0|0|0|cafeteria:1|FACIL|extra")) {
            RivalState.edificios["Museo"] = 1
            RivalState.deserializar(malo)
            assertEquals(malo, RivalState.DINERO_INICIAL, RivalState.dinero)
            assertTrue(malo, RivalState.edificios.isEmpty())
            assertEquals(malo, RivalPerfil.NORMAL, RivalState.perfil)
        }
    }
}
