package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Construcción animada y ciclo de día y noche (lógica pura, sin gráficos). */
class EstiloVisualNuevoTest {

    private val d = 0.0001f

    @Test
    fun `una obra avanza y termina tras su duracion`() {
        val obras = ConstruccionAnimada(duracion = 4f)
        obras.iniciar("escom_hitbox", nivelAnterior = 0)
        assertEquals(0f, obras.progreso("escom_hitbox")!!, d)
        assertEquals(4, obras.segundosRestantes("escom_hitbox"))

        assertTrue(obras.actualizar(1f).isEmpty())
        assertEquals(0.25f, obras.progreso("escom_hitbox")!!, d)
        assertEquals(3, obras.segundosRestantes("escom_hitbox"))

        val terminadas = obras.actualizar(3f)
        assertEquals(listOf("escom_hitbox"), terminadas.map { it.propId })
        assertNull(obras.progreso("escom_hitbox"))
    }

    @Test
    fun `en pausa la obra no avanza`() {
        val obras = ConstruccionAnimada(duracion = 4f)
        obras.iniciar("Museo", nivelAnterior = 1)
        obras.actualizar(0f)
        assertEquals(0f, obras.progreso("Museo")!!, d)
        assertEquals(1, obras.obra("Museo")?.nivelAnterior)
    }

    @Test
    fun `mejorar durante una obra la reinicia`() {
        val obras = ConstruccionAnimada(duracion = 4f)
        obras.iniciar("Museo", nivelAnterior = 1)
        obras.actualizar(3f)
        obras.iniciar("Museo", nivelAnterior = 2)
        assertEquals(0f, obras.progreso("Museo")!!, d)
    }

    @Test
    fun `la hora recorre un dia cada cuatro ciclos`() {
        assertEquals(0f, CicloDiaNoche.horaDe(0, 0f), d)
        assertEquals(0.5f, CicloDiaNoche.horaDe(2, 0f), d)
        assertEquals(0.625f, CicloDiaNoche.horaDe(2, 0.5f), d)
        // El quinto ciclo vuelve a empezar el día
        assertEquals(0f, CicloDiaNoche.horaDe(4, 0f), d)
    }

    @Test
    fun `fases y luz del dia`() {
        assertEquals(CicloDiaNoche.Fase.AMANECER, CicloDiaNoche.faseEn(0.05f))
        assertEquals(CicloDiaNoche.Fase.DIA, CicloDiaNoche.faseEn(0.3f))
        assertEquals(CicloDiaNoche.Fase.ATARDECER, CicloDiaNoche.faseEn(0.65f))
        assertEquals(CicloDiaNoche.Fase.NOCHE, CicloDiaNoche.faseEn(0.85f))

        // Mediodía: sin tinte y faroles apagados
        val c = CicloDiaNoche.interpolar(0.3f, Color())
        assertEquals(1f, c.r, d); assertEquals(1f, c.g, d); assertEquals(1f, c.b, d)
        assertEquals(0f, CicloDiaNoche.nocheEn(0.3f), d)

        // Noche: más azul que rojo y faroles al máximo
        val n = CicloDiaNoche.interpolar(0.85f, Color())
        assertTrue(n.b > n.r)
        assertEquals(1f, CicloDiaNoche.nocheEn(0.85f), d)
    }
}
