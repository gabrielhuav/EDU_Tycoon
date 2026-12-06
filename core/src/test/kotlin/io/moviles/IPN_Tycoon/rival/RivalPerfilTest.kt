package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RivalPerfilTest {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        RivalState.reset()
        Configuracion.rivalActivo = true
    }

    @Test
    fun `normal keeps the values the rival had before difficulties`() {
        val p = RivalPerfil.NORMAL.p
        assertEquals(500_000L, p.dineroInicial)
        assertEquals(1.0, p.multiplicadorIngreso, 0.0)
        assertEquals(150_000L, p.reservaMinima)
        assertEquals(0.60, p.umbralCompetir, 0.0)
        assertEquals(3, p.ciclosGracia)
        assertEquals(10, p.cicloMinimoFin)
        assertEquals(3, p.ciclosRequeridos)
        assertEquals(0.70, p.umbralVictoria, 0.0)
        assertEquals(0.25, p.umbralDerrota, 0.0)
        assertEquals(0.02, p.ruido, 0.0)
    }

    @Test
    fun `harder profiles give the rival more resources and act sooner`() {
        val (f, n, d) = Triple(RivalPerfil.FACIL.p, RivalPerfil.NORMAL.p, RivalPerfil.DIFICIL.p)
        assertTrue(f.dineroInicial < n.dineroInicial && n.dineroInicial < d.dineroInicial)
        assertTrue(f.multiplicadorIngreso < n.multiplicadorIngreso && n.multiplicadorIngreso < d.multiplicadorIngreso)
        assertTrue(f.reservaMinima > n.reservaMinima && n.reservaMinima > d.reservaMinima)
        assertTrue(f.ciclosGracia > n.ciclosGracia && n.ciclosGracia > d.ciclosGracia)
        assertTrue(f.umbralVictoria < n.umbralVictoria && n.umbralVictoria < d.umbralVictoria)
        assertTrue(f.umbralDerrota < n.umbralDerrota && n.umbralDerrota < d.umbralDerrota)
        assertTrue(d.cicloMinimoFin >= n.cicloMinimoFin)
    }

    @Test
    fun `the selector starts on no rival and maps options to profiles`() {
        assertEquals(OpcionRival.SIN_RIVAL, OpcionRival.PREDETERMINADA)
        assertNull(OpcionRival.SIN_RIVAL.perfil)
        assertEquals(RivalPerfil.FACIL, OpcionRival.FACIL.perfil)
        assertEquals(RivalPerfil.NORMAL, OpcionRival.NORMAL.perfil)
        assertEquals(RivalPerfil.DIFICIL, OpcionRival.DIFICIL.perfil)
    }

    @Test
    fun `applying a profile sets its starting money`() {
        RivalState.aplicarPerfil(RivalPerfil.DIFICIL)
        assertEquals(RivalPerfil.DIFICIL, RivalState.perfil)
        assertEquals(700_000L, RivalState.dinero)
        assertEquals(RivalPerfil.DIFICIL.p, RivalState.parametros)
    }

    @Test
    fun `reset goes back to the normal profile`() {
        RivalState.aplicarPerfil(RivalPerfil.FACIL)
        RivalState.reset()
        assertEquals(RivalPerfil.NORMAL, RivalState.perfil)
        assertEquals(RivalState.DINERO_INICIAL, RivalState.dinero)
    }
}
