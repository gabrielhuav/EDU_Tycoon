package io.moviles.IPN_Tycoon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogoRetosTest {

    @Test
    fun `cada edificio del campus tiene sus cinco retos`() {
        val cobertura = CatalogoRetos.cobertura()
        for (id in PropiedadRepository.propiedades.keys) {
            assertEquals("Retos de $id", ProgresoAdministrador.RETOS_POR_EDIFICIO, cobertura[id])
        }
    }

    @Test
    fun `la respuesta correcta de cada reto es una de sus opciones`() {
        for (id in PropiedadRepository.propiedades.keys) {
            for (nivel in 1..ProgresoAdministrador.RETOS_POR_EDIFICIO) {
                val reto = CatalogoRetos.obtener(id, nivel)
                assertNotNull("$id reto $nivel", reto)
                reto!!
                assertTrue("$id reto $nivel: sin opciones", reto.opciones.size >= 2)
                assertTrue("$id reto $nivel: índice ${reto.correcta}", reto.correcta in reto.opciones.indices)
                assertEquals("$id reto $nivel: opciones repetidas", reto.opciones.size, reto.opciones.toSet().size)
            }
        }
    }

    @Test
    fun `fuera de rango no hay reto`() {
        assertNull(CatalogoRetos.obtener("escom_hitbox", 0))
        assertNull(CatalogoRetos.obtener("escom_hitbox", 6))
        assertNull(CatalogoRetos.obtener("noExiste", 1))
    }
}
