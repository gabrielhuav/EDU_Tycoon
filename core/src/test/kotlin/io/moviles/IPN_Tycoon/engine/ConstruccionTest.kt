package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Ignore
import org.junit.Test

class ConstruccionTest {

    private val escom get() = PropiedadRepository.getPropiedad("escom_hitbox")!!
    private val plano get() = PlanosDeObra.para("escom")!!

    @Before
    fun preparar() = PropiedadRepository.resetProgress()

    @After
    fun limpiar() = PropiedadRepository.resetProgress()

    // Los planos de bloques se recortaron sobre los dibujos anteriores al #7. Con el arte nuevo
    // GameScreen no usa la animación por bloques hasta que se rehagan los planos.
    @Ignore("Pendiente: rehacer PlanosDeObra para los dibujos de edificios del #7")
    @Test
    fun `todo edificio con dibujo tiene plano de obra`() {
        PropiedadRepository.propiedades.values
            .filter { it.id != "Mac_and_cheese" } // todavía no tiene dibujo
            .forEach { assertNotNull("Falta el plano de ${it.id}", PlanosDeObra.para(it.texturePrefix)) }
    }

    @Test
    fun `el mapa de bloques usa todos los bloques de cada plano`() {
        PropiedadRepository.propiedades.values.mapNotNull { PlanosDeObra.para(it.texturePrefix) }.forEach { p ->
            val presentes = p.mapaDeBloques(600, 400).map { it.toInt() }.toSet()
            assertEquals((0..p.numBloques).toSet(), presentes)
        }
    }

    @Test
    fun `dentro de una parte los pisos altos van despues de la planta baja`() {
        val parte = plano.partes.first()
        val x = (parte.minX + parte.maxX) / 2f
        assertEquals(0, parte.pisoEn(x, parte.baseEn(x) - 1f))
        assertEquals(parte.numBloques - 1, parte.pisoEn(x, parte.minY))
    }

    @Test
    fun `la pluma de la grua queda por encima de todos los edificios`() {
        PropiedadRepository.propiedades.values.mapNotNull { PlanosDeObra.para(it.texturePrefix) }.forEach { p ->
            p.partes.forEach { assertTrue(p.grua.plumaEn(it.maxX) < it.minY) }
            assertTrue(p.grua.x - p.grua.largo <= p.partes.minOf { it.minX })
        }
    }

    @Test
    fun `la obra coloca los bloques en orden y termina`() {
        val obra = GestorObras.iniciar(escom.id, plano, esMejora = false)
        assertEquals(0, obra.colocados)
        assertEquals(-1, obra.indiceActual)

        var anteriores = 0
        while (!obra.terminada) {
            obra.avanzar(0.05f)
            assertTrue(obra.colocados >= anteriores)
            anteriores = obra.colocados
        }
        assertEquals(plano.numBloques, obra.colocados)
        assertEquals(1f, obra.progreso, 0.001f)
    }

    @Test
    fun `una mejora es mas corta y solo baja las secciones superiores`() {
        val nueva = ObraEnCurso("a", (1..plano.numBloques).toList(), esMejora = false)
        val mejora = ObraEnCurso("a", plano.bloquesDeMejora, esMejora = true)
        assertTrue(mejora.duracionTotal < nueva.duracionTotal)
        assertEquals(listOf(3, 6), plano.bloquesDeMejora)
    }

    @Test
    fun `un edificio en obra no produce hasta terminar`() {
        escom.comprada = true
        escom.nivel = 1
        val obra = GestorObras.iniciar(escom.id, plano, esMejora = false)

        BuildingIncomeManager.actualizar(escom.tiempoCicloSegundos * 2)
        assertFalse(BuildingIncomeManager.tieneIngresoListo(escom.id))

        assertEquals(listOf(escom.id), GestorObras.actualizar(obra.duracionTotal + 0.1f))
        assertNull(GestorObras.obra(escom.id))
        BuildingIncomeManager.actualizar(escom.tiempoCicloSegundos)
        assertTrue(BuildingIncomeManager.tieneIngresoListo(escom.id))
    }

    @Test
    fun `una mejora no detiene la produccion`() {
        escom.comprada = true
        escom.nivel = 2
        GestorObras.iniciar(escom.id, plano, esMejora = true)
        BuildingIncomeManager.actualizar(escom.tiempoCicloSegundos)
        assertTrue(BuildingIncomeManager.tieneIngresoListo(escom.id))
    }

    @Test
    fun `reiniciar la partida da por terminadas las obras`() {
        GestorObras.iniciar(escom.id, plano, esMejora = false)
        PropiedadRepository.resetProgress()
        assertNull(GestorObras.obra(escom.id))
    }
}
