package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.GameState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CicloDiaNocheTest {

    private val ciclo = CicloDiaNoche(ciclosPorDia = 4)

    /** Ciclo y progreso que corresponden a las 23:00 del primer día (avance 17/24). */
    private val cicloNoche = 2
    private val progresoNoche = 0.833f

    @Before
    fun preparar() = GameState.reset(presupuestoInicial = 100_000L)

    @After
    fun limpiar() = GameState.reset()

    // ── Reloj ─────────────────────────────────────────────────────────

    @Test
    fun `el dia empieza a las 6 y cada ciclo avanza 6 horas`() {
        assertEquals(6f, ciclo.hora(0, 0f), 0.01f)
        assertEquals(12f, ciclo.hora(1, 0f), 0.01f)
        assertEquals(18f, ciclo.hora(2, 0f), 0.01f)
        assertEquals(0f, ciclo.hora(3, 0f), 0.01f)
        assertEquals(6f, ciclo.hora(4, 0f), 0.01f)      // siguiente día
    }

    @Test
    fun `el numero de dia sale de los ciclos jugados`() {
        assertEquals(1, ciclo.dia(0))
        assertEquals(1, ciclo.dia(3))
        assertEquals(2, ciclo.dia(4))
    }

    @Test
    fun `texto de la hora en bloques de 10 minutos`() {
        assertEquals("06:00", ciclo.textoHora(6f))
        assertEquals("21:30", ciclo.textoHora(21.55f))
        assertEquals("00:00", ciclo.textoHora(0f))
    }

    @Test
    fun `noche de las 21 a las 6`() {
        assertTrue(ciclo.esNoche(21f))
        assertTrue(ciclo.esNoche(2f))
        assertFalse(ciclo.esNoche(6f))
        assertFalse(ciclo.esNoche(14f))
    }

    @Test
    fun `la oscuridad sube al atardecer y baja al amanecer`() {
        assertEquals(0f, ciclo.oscuridad(12f), 0.001f)
        assertEquals(CicloDiaNoche.OSCURIDAD_MAX / 2f, ciclo.oscuridad(20f), 0.001f)
        assertEquals(CicloDiaNoche.OSCURIDAD_MAX, ciclo.oscuridad(23f), 0.001f)
        assertEquals(CicloDiaNoche.OSCURIDAD_MAX / 2f, ciclo.oscuridad(6f), 0.001f)
        assertEquals(0f, ciclo.oscuridad(7f), 0.001f)
    }

    @Test
    fun `el cielo es azul de dia, naranja al atardecer y oscuro de noche`() {
        val dia = ciclo.colorCielo(12f)
        val atardecer = ciclo.colorCielo(19.5f)
        val noche = ciclo.colorCielo(2f)
        assertTrue(dia.b > dia.r)                    // azul
        assertTrue(atardecer.r > atardecer.b)        // naranja
        assertTrue(noche.r + noche.g + noche.b < 0.3f) // oscuro
        // Entre dos puntos clave el color se mezcla poco a poco
        val medio = ciclo.colorCielo(18.5f)
        assertTrue(medio.r > dia.r && medio.r < atardecer.r)
    }

    @Test
    fun `tinte calido solo al atardecer y amanecer y estrellas solo de noche`() {
        assertEquals(CicloDiaNoche.TINTE_CALIDO_MAX, ciclo.tinteCalido(19.5f), 0.001f)
        assertTrue(ciclo.tinteCalido(6f) > 0f)
        assertEquals(0f, ciclo.tinteCalido(12f), 0.001f)
        assertEquals(1f, ciclo.brilloEstrellas(23f), 0.001f)
        assertEquals(0f, ciclo.brilloEstrellas(12f), 0.001f)
    }

    // ── Producción y luces ────────────────────────────────────────────

    @Test
    fun `de noche sin luces los edificios producen a la mitad`() {
        assertEquals(1f, ciclo.multiplicadorProduccion(1, 0.5f), 0.001f)   // 15:00
        assertEquals(0.5f, ciclo.multiplicadorProduccion(cicloNoche, progresoNoche), 0.001f)
    }

    @Test
    fun `encender luces cuesta dinero y quita la penalizacion esa noche`() {
        val costo = ciclo.costoLuces(edificiosComprados = 3)
        assertTrue(ciclo.encenderLuces(cicloNoche, progresoNoche, edificiosComprados = 3))
        assertEquals(100_000L - costo, GameState.dinero)
        assertEquals(1f, ciclo.multiplicadorProduccion(cicloNoche, progresoNoche), 0.001f)
        // No se cobra dos veces la misma noche
        assertFalse(ciclo.encenderLuces(cicloNoche, progresoNoche, edificiosComprados = 3))
        assertEquals(100_000L - costo, GameState.dinero)
    }

    @Test
    fun `las luces solo duran una noche`() {
        ciclo.encenderLuces(cicloNoche, progresoNoche, edificiosComprados = 1)
        // Misma hora, pero del día siguiente (4 ciclos después)
        assertEquals(0.5f, ciclo.multiplicadorProduccion(cicloNoche + 4, progresoNoche), 0.001f)
    }

    @Test
    fun `no se pueden encender de dia ni sin dinero`() {
        assertFalse(ciclo.encenderLuces(1, 0.5f, edificiosComprados = 1))
        GameState.dinero = 1_000L
        assertFalse(ciclo.encenderLuces(cicloNoche, progresoNoche, edificiosComprados = 1))
        assertEquals(1_000L, GameState.dinero)
    }

    @Test
    fun `el costo de las luces crece con los edificios y tiene minimo`() {
        assertEquals(CicloDiaNoche.COSTO_LUCES_MINIMO, ciclo.costoLuces(0))
        assertEquals(10 * CicloDiaNoche.COSTO_LUCES_POR_EDIFICIO, ciclo.costoLuces(10))
    }

    @Test
    fun `amanece cada 4 ciclos a partir del segundo dia`() {
        assertFalse(ciclo.esAmanecer(0))
        assertFalse(ciclo.esAmanecer(3))
        assertTrue(ciclo.esAmanecer(4))
        assertTrue(ciclo.esAmanecer(8))
    }

    // ── Resumen del día ───────────────────────────────────────────────

    @Test
    fun `el registro separa lo ganado de lo gastado`() {
        val registro = RegistroDia()
        registro.observar(dinero = 1_000L, reputacion = 20, diaActual = 1)   // inicia
        registro.observar(1_500L, 20, 1)   // +500
        registro.observar(1_200L, 20, 1)   // -300
        registro.observar(2_000L, 25, 1)   // +800

        val resumen = registro.cerrar(dinero = 2_000L, reputacion = 25)
        assertEquals(ResumenDia(dia = 1, ganado = 1_300L, gastado = 300L, balance = 1_000L, cambioReputacion = 5), resumen)
    }
}
