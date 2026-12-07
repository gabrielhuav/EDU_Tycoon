package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import io.moviles.IPN_Tycoon.theme.ThemeManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Font
import java.io.File
import kotlin.math.pow

/** Diálogo y etiquetas con el estilo del #12: colores según el tema, contraste y recursos. */
class EstiloUITest {

    private val tycoon = EstiloUI.coloresDialogo(tematico = false, paleta = ThemeManager.DEFAULT_PALETTE)
    private val atardecer = EstiloUI.coloresDialogo(tematico = true, paleta = ThemeManager.ATARDECER_GUINDA_PALETTE)

    // Gradle corre las pruebas de :core con el directorio core/ como actual.
    private fun recurso(ruta: String): File {
        val archivo = listOf(File("../assets/$ruta"), File("assets/$ruta")).firstOrNull { it.isFile }
        assertNotNull("Falta assets/$ruta", archivo)
        return archivo!!
    }

    /** Color que se ve al pintar [frente] (con su transparencia) sobre [fondo]. */
    private fun sobre(frente: Color, fondo: Color) = Color(fondo).lerp(frente.r, frente.g, frente.b, 1f, frente.a)

    /** Contraste WCAG entre dos colores opacos: de 1 a 21. */
    private fun contraste(a: Color, b: Color): Double {
        fun canal(c: Float) = if (c <= 0.03928f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        fun luminancia(c: Color) = 0.2126 * canal(c.r) + 0.7152 * canal(c.g) + 0.0722 * canal(c.b)
        val (claro, oscuro) = listOf(luminancia(a), luminancia(b)).sortedDescending()
        return (claro + 0.05) / (oscuro + 0.05)
    }

    @Test
    fun `sin el tema el dialogo usa la caja azul noche y la placa verde`() {
        assertEquals(Color.valueOf("1f2540"), tycoon.relleno)
        assertEquals(Color.valueOf("5ca642"), tycoon.placa)
        assertEquals(Color.WHITE, tycoon.texto)
    }

    @Test
    fun `con Atardecer Guinda el dialogo toma los colores de su paleta`() {
        val p = ThemeManager.ATARDECER_GUINDA_PALETTE
        assertEquals(Color.valueOf(p.dialogBg), atardecer.relleno)
        assertEquals(Color.valueOf(p.dialogBorder), atardecer.filo)
        assertEquals(Color.valueOf(p.dialogText), atardecer.texto)
        assertEquals(Color.valueOf(p.warmYellow), atardecer.nombre)
        assertEquals(Color.valueOf(p.buttonFill), atardecer.placa)
    }

    @Test
    fun `el dialogo se lee bien en los dos temas`() {
        for ((tema, c) in listOf("tycoon" to tycoon, "Atardecer Guinda" to atardecer)) {
            assertTrue("$tema: texto sobre la caja", contraste(c.texto, c.relleno) >= 4.5)
            assertTrue("$tema: «Toca para continuar»", contraste(sobre(c.pista, c.relleno), c.relleno) >= 4.5)
            assertTrue("$tema: texto del campo", contraste(c.campoTexto, c.campoRelleno) >= 4.5)
            // El nombre va en letra grande con contorno oscuro: basta 3:1 (WCAG, texto grande).
            assertTrue("$tema: nombre sobre la placa", contraste(c.nombre, c.placa) >= 3.0)
        }
    }

    @Test
    fun `modificar unos colores no altera los que se piden despues`() {
        // Un Label guarda la referencia del color: si fueran constantes compartidas
        // (o Color.WHITE), teñir un diálogo teñiría todos.
        val primero = EstiloUI.coloresDialogo(tematico = false, paleta = ThemeManager.DEFAULT_PALETTE)
        primero.texto.set(1f, 0f, 0f, 1f)
        primero.placa.set(1f, 0f, 0f, 1f)
        val despues = EstiloUI.coloresDialogo(tematico = false, paleta = ThemeManager.DEFAULT_PALETTE)
        assertEquals(Color(1f, 1f, 1f, 1f), despues.texto)
        assertEquals(Color.valueOf("5ca642"), despues.placa)
    }

    @Test
    fun `Fredoka trae los signos del espanol que le faltan a la fuente de VisUI`() {
        System.setProperty("java.awt.headless", "true")
        val fredoka = Font.createFont(Font.TRUETYPE_FONT, recurso("fuentes/FredokaOne-Regular.ttf"))
        val faltan = "¡¿·—áéíóúÁÉÍÓÚñÑü$%+:0123456789".filterNot { fredoka.canDisplay(it) }
        assertTrue("Fredoka One no trae: $faltan", faltan.isEmpty())
    }

    @Test
    fun `la fuente viaja con su licencia y el indicador tiene su icono`() {
        assertTrue(recurso("fuentes/OFL-Fredoka.txt").readText().contains("SIL OPEN FONT LICENSE Version 1.1"))
        assertTrue(recurso("ui/ic_play.png").length() > 0)
    }
}
