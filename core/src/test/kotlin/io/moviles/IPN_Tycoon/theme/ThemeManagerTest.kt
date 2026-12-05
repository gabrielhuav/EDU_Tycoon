package io.moviles.IPN_Tycoon.theme

import io.moviles.IPN_Tycoon.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ThemeManagerTest {

    @Before
    fun setUp() {
        ThemeManager.restablecerDefault()
    }

    @Test
    fun `detecta Jason Duval sin importar mayusculas minusculas acentos ni espacios extra`() {
        assertTrue(ThemeManager.esNombreEasterEgg("Jason Duval"))
        assertTrue(ThemeManager.esNombreEasterEgg("jason duval"))
        assertTrue(ThemeManager.esNombreEasterEgg("JASON DUVAL"))
        assertTrue(ThemeManager.esNombreEasterEgg("  Jásón   Duvál  "))
    }

    @Test
    fun `detecta Lucia Caminos sin importar mayusculas minusculas acentos ni espacios extra`() {
        assertTrue(ThemeManager.esNombreEasterEgg("Lucia Caminos"))
        assertTrue(ThemeManager.esNombreEasterEgg("Lucía Caminos"))
        assertTrue(ThemeManager.esNombreEasterEgg("LUCÍA CAMINOS"))
        assertTrue(ThemeManager.esNombreEasterEgg("  lucia   caminos "))
    }

    @Test
    fun `no activa el tema con otros nombres ni cadenas vacias`() {
        assertFalse(ThemeManager.esNombreEasterEgg(""))
        assertFalse(ThemeManager.esNombreEasterEgg("   "))
        assertFalse(ThemeManager.esNombreEasterEgg("Jason"))
        assertFalse(ThemeManager.esNombreEasterEgg("Lucia"))
        assertFalse(ThemeManager.esNombreEasterEgg("Manuel Aragon"))
        assertFalse(ThemeManager.esNombreEasterEgg("Tommy Vercetti"))
    }

    @Test
    fun `aplicarSegunNombreJugador activa Vice City y GameState reset restaura default`() {
        assertEquals(AppTheme.DEFAULT_IPN, ThemeManager.temaActual)
        assertFalse(ThemeManager.isViceCity)

        ThemeManager.aplicarSegunNombreJugador("Lucía Caminos")
        assertEquals(AppTheme.VICE_CITY, ThemeManager.temaActual)
        assertTrue(ThemeManager.isViceCity)
        assertEquals("C9349B", ThemeManager.palette.magenta)
        assertEquals("0D0221", ThemeManager.palette.oceanBlack)
        assertEquals("00D2FF", ThemeManager.palette.viceBlue)

        GameState.reset()
        assertEquals(AppTheme.DEFAULT_IPN, ThemeManager.temaActual)
        assertFalse(ThemeManager.isViceCity)
    }
}
