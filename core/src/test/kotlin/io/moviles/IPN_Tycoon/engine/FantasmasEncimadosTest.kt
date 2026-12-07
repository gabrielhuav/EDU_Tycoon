package io.moviles.IPN_Tycoon.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FantasmasEncimadosTest {

    private val soloEscom: (String) -> Boolean = { it == "escom_hitbox" }

    /** Distancias con la cámara a una fracción [t] del camino de ESCOM (0) al fantasma de Biológicas (1). */
    private fun camaraEn(t: Float): (String) -> Float = { if (it == "escom_hitbox") t else 1f - t }
    private val enEscom = camaraEn(0f)

    @Test
    fun deCercaSeAclaraElFantasmaQueTapaUnEdificioComprado() {
        val opacidad = FantasmasEncimados.opacidad("Biologicas", 3f, soloEscom, enEscom)
        assertEquals(FantasmasEncimados.OPACIDAD_MINIMA, opacidad, 0.001f)
        assertTrue(opacidad > 0f) // sigue visible
    }

    @Test
    fun deLejosSeVeComoSiempre() {
        assertEquals(1f, FantasmasEncimados.opacidad("Biologicas", 7f, soloEscom, enEscom), 0.001f)
    }

    @Test
    fun elCambioEsGradualConElZoom() {
        val intermedia = FantasmasEncimados.opacidad("Biologicas", 4.9f, soloEscom, enEscom)
        assertTrue(intermedia > FantasmasEncimados.OPACIDAD_MINIMA && intermedia < 1f)
    }

    @Test
    fun sinCompraDetrasNoCambia() {
        assertEquals(1f, FantasmasEncimados.opacidad("Biologicas", 3f, { false }, enEscom), 0.001f)
        assertEquals(1f, FantasmasEncimados.opacidad("Museo", 3f, { true }, enEscom), 0.001f)
    }

    @Test
    fun alDejarDeEnfocarElEdificioCompradoElFantasmaRecuperaOpacidadPocoAPoco() {
        val valores = listOf(0f, 0.45f, 0.5f, 0.55f, 1f).map {
            FantasmasEncimados.opacidad("Biologicas", 3f, soloEscom, camaraEn(it))
        }
        assertEquals(FantasmasEncimados.OPACIDAD_MINIMA, valores.first(), 0.001f)
        assertEquals(1f, valores.last(), 0.001f)
        valores.zipWithNext().forEach { (antes, despues) -> assertTrue(despues > antes) }
    }
}
