package io.moviles.IPN_Tycoon.theme

import io.moviles.IPN_Tycoon.GameState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ThemeManagerTest {
    @Before
    @After
    fun restablecerTema() {
        ThemeManager.restablecerDefault()
    }

    @Test
    fun `detecta Ambar del Campus con o sin acentos y sin distinguir mayusculas`() {
        assertTrue(ThemeManager.esNombreEasterEgg("Ámbar del Campus"))
        assertTrue(ThemeManager.esNombreEasterEgg("AMBAR DEL CAMPUS"))
        assertTrue(ThemeManager.esNombreEasterEgg("a\u0301mbar del campus"))
    }

    @Test
    fun `detecta Bruno del Taller con espacios redundantes y separadores Unicode`() {
        assertTrue(ThemeManager.esNombreEasterEgg("Bruno del Taller"))
        assertTrue(ThemeManager.esNombreEasterEgg("  BRUNO\tdel\u00A0Taller\u2003"))
    }

    @Test
    fun `el nombre debe coincidir completo`() {
        assertFalse(ThemeManager.esNombreEasterEgg(""))
        assertFalse(ThemeManager.esNombreEasterEgg("   "))
        assertFalse(ThemeManager.esNombreEasterEgg("Ámbar"))
        assertFalse(ThemeManager.esNombreEasterEgg("Bruno del Taller II"))
        assertFalse(ThemeManager.esNombreEasterEgg("Camila Hernández"))
    }

    @Test
    fun `la paleta cambia con el nombre de la partida`() {
        assertSame(ThemeManager.DEFAULT_PALETTE, ThemeManager.palette)
        assertEquals(AppTheme.ATARDECER_GUINDA, ThemeManager.aplicarSegunNombreJugador("Ámbar del Campus"))
        assertTrue(ThemeManager.isAtardecerGuinda)
        assertSame(ThemeManager.ATARDECER_GUINDA_PALETTE, ThemeManager.palette)

        assertEquals(AppTheme.DEFAULT_IPN, ThemeManager.aplicarSegunNombreJugador("Camila Hernández"))
        assertFalse(ThemeManager.isAtardecerGuinda)
        assertSame(ThemeManager.DEFAULT_PALETTE, ThemeManager.palette)
    }

    @Test
    fun `reiniciar la partida restaura el tema IPN`() {
        ThemeManager.aplicarSegunNombreJugador("Bruno del Taller")

        GameState.reset()

        assertEquals(AppTheme.DEFAULT_IPN, ThemeManager.temaActual)
        assertFalse(ThemeManager.isAtardecerGuinda)
    }
}
