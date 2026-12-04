package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.DecoracionRepository
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class HuelgaDecoracionesTest {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        DecoracionRepository.resetProgress()
    }

    private fun activarEdificios(cantidad: Int) {
        PropiedadRepository.propiedades.values.take(cantidad).forEach {
            it.comprada = true
            it.nivel = 1
        }
    }

    @Test
    fun `expandir edificios sin decoraciones reduce felicidad y activa riesgo de huelga`() {
        activarEdificios(1)
        assertFalse(CampusPopularidadManager.hayInconformidadEstudiantil())
        assertEquals(0f, CampusPopularidadManager.probabilidadExtraHuelga(), 0.0001f)

        // Al crecer a 6 edificios sin ninguna decoración, cae el bienestar estudiantil
        activarEdificios(6)
        assertTrue(CampusPopularidadManager.hayInconformidadEstudiantil())
        assertTrue(CampusPopularidadManager.indiceFelicidad() < 45)
        assertEquals(EstadoAnimoEstudiantil.RIESGO_PARO, CampusPopularidadManager.estadoAnimo())
        assertTrue(CampusPopularidadManager.probabilidadExtraHuelga() > 0.30f)
        assertTrue(CampusPopularidadManager.multiplicadorPesoHuelga() > 3.0f)
    }

    @Test
    fun `instalar decoraciones politécnicas restablece felicidad y elimina sobrepeso de paros`() {
        activarEdificios(4)
        assertTrue(CampusPopularidadManager.hayInconformidadEstudiantil())

        DecoracionRepository.getDecoracion("estatua_cardenas")!!.comprada = true
        DecoracionRepository.getDecoracion("establo_burritos")!!.comprada = true
        DecoracionRepository.getDecoracion("cancha_futbol")!!.comprada = true

        assertFalse(CampusPopularidadManager.hayInconformidadEstudiantil())
        assertEquals(0f, CampusPopularidadManager.probabilidadExtraHuelga(), 0.0001f)
        assertTrue(CampusPopularidadManager.indiceFelicidad() >= 85)
        assertEquals(EstadoAnimoEstudiantil.ENTUSIASTA, CampusPopularidadManager.estadoAnimo())
    }

    @Test
    fun `event engine dispara paros por areas comunes cuando existe deficit de decoraciones`() {
        activarEdificios(5) // 5 edificios y 0 decoraciones -> inconformidad activa
        GameState.dinero = 500_000L

        val disparados = mutableListOf<String>()
        val engine = EventEngine(random = Random(42)) { ev -> disparados += ev.id }

        repeat(40) { ciclo -> engine.onResolveCycle(ciclo + 1) }

        assertTrue("Deben dispararse eventos durante 40 ciclos", disparados.isNotEmpty())
        val huboParoEstudiantil = disparados.any {
            it == "paro_areas_comunes" || it == "pliego_petitorio_ipn" || it == "huelga_estudiantil"
        }
        assertTrue("Sin decoraciones deben ocurrir paros o huelgas estudiantiles", huboParoEstudiantil)
    }
}
