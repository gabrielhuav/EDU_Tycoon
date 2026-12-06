package io.moviles.IPN_Tycoon.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VistaMapaTest {

    @Test
    fun alejamientoMaximoMuestraTodoElTerreno() {
        for ((w, h) in listOf(1600f to 738f, 2400f to 1080f, 1280f to 800f, 1080f to 2400f)) {
            val zoom = VistaMapa.zoomMaximo(w, h)
            assertTrue(w * zoom >= VistaMapa.ANCHO_TERRENO)
            assertTrue(h * zoom >= VistaMapa.ALTO_TERRENO)
        }
    }

    @Test
    fun nuncaSeReduceElZoomQueYaExistia() {
        assertEquals(VistaMapa.ZOOM_NORMAL, VistaMapa.zoomMaximo(20000f, 12000f), 0.001f)
        assertEquals(VistaMapa.ZOOM_NORMAL, VistaMapa.zoomMaximo(0f, 0f), 0.001f)
    }

    @Test
    fun laCamaraSoloSeCentraAlAlejarseDeMas() {
        assertEquals(0f, VistaMapa.mezclaCentro(5f, 20f), 0.001f)
        assertEquals(0.5f, VistaMapa.mezclaCentro(13.5f, 20f), 0.001f)
        assertEquals(1f, VistaMapa.mezclaCentro(20f, 20f), 0.001f)
    }

    @Test
    fun seRepintanLasCasillasQueTapanUnaCalleEnOrdenDeDibujo() {
        val calle = Casilla(10, 10)
        val pintar = VistaMapa.casillasAPintar(listOf(calle), 500, 500)
        assertTrue(calle in pintar)
        assertTrue(Casilla(11, 10) in pintar)
        assertTrue(Casilla(10, 9) in pintar)
        assertTrue(Casilla(9, 10) !in pintar) // se dibuja antes, no la tapa
        assertEquals(calle, pintar.first())
        assertEquals(pintar.sortedWith(compareByDescending<Casilla> { it.fila }.thenBy { it.col }), pintar)
    }

    @Test
    fun noSeSalenDelMapa() {
        val pintar = VistaMapa.casillasAPintar(listOf(Casilla(0, 0), Casilla(499, 499)), 500, 500)
        assertTrue(pintar.all { it.col in 0..499 && it.fila in 0..499 })
    }
}
