package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MejorasTest {

    @After
    fun limpiar() = PropiedadRepository.resetProgress()

    private val mejoras = mapOf(
        "Arquitectura" to 3, "Biologicas" to 3, "Bioquimica" to 3, "Direccion" to 4,
        "Matematicas" to 3, "Museo" to 3, "Turismo" to 3, "auditorio" to 2,
        "cafeteria" to 2, "escom" to 2, "palapas" to 2
    )

    @Test
    fun `cada mejora con dibujo tiene sus zonas`() {
        mejoras.forEach { (prefijo, maximo) ->
            (2..maximo).forEach { assertNotNull("Falta $prefijo nivel $it", PlanosDeMejora.para(prefijo, it)) }
        }
    }

    @Test
    fun `ninguna zona queda tapada por completo`() {
        mejoras.forEach { (prefijo, maximo) ->
            (2..maximo).forEach { nivel ->
                val plano = PlanosDeMejora.para(prefijo, nivel)!!
                val presentes = plano.mapaDeZonas(500, 400).map { it.toInt() }.toSet()
                assertEquals("$prefijo $nivel", (0..plano.zonas.size).toSet(), presentes)
            }
        }
    }

    @Test
    fun `una mejora remodela zona por zona y dura menos que construir`() {
        val escom = PlanosDeObra.para("escom")!!
        val zonas = PlanosDeMejora.para("escom", 2)!!
        val mejora = GestorObras.iniciar("escom_hitbox", escom, esMejora = true, mejora = zonas)
        assertTrue(mejora.remodela)
        assertEquals((1..zonas.zonas.size).toList(), mejora.bloques)
        val nueva = GestorObras.iniciar("escom_hitbox", escom, esMejora = false, mejora = zonas)
        assertTrue(!nueva.remodela)
        assertTrue(mejora.duracionTotal < nueva.duracionTotal)
    }
}
