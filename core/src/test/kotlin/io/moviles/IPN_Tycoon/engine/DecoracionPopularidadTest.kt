package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.DecoracionRepository
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.StatsEscuela
import io.moviles.IPN_Tycoon.rival.MercadoAlumnos
import io.moviles.IPN_Tycoon.rival.RivalState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DecoracionPopularidadTest {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        DecoracionRepository.resetProgress()
        CardenasDecoracionAdvisor.reset()
        RivalState.reset()
        Configuracion.rivalActivo = false
    }

    @Test
    fun `sin decoraciones el multiplicador de popularidad es neutro`() {
        assertEquals(0, CampusPopularidadManager.bonoPopularidadPct())
        assertEquals(1.0, CampusPopularidadManager.multiplicadorPopularidad(), 0.0001)
    }

    @Test
    fun `el catalogo va en costos estrictamente crecientes de 500K a 30M`() {
        val lista = DecoracionRepository.decoraciones.values.toList()
        assertEquals("establo_burritos", lista.first().id)
        assertEquals(500_000L, lista.first().precio)
        assertEquals("estatua_cardenas", lista.last().id)
        assertEquals(30_000_000L, lista.last().precio)

        for (i in 1 until lista.size) {
            assertTrue(
                "El precio de ${lista[i].id} debe ser mayor que el de ${lista[i - 1].id}",
                lista[i].precio > lista[i - 1].precio
            )
        }
    }

    @Test
    fun `comprar decoracion descuenta dinero y aumenta aspirantes e ingresos`() {
        val escom = PropiedadRepository.getPropiedad("escom_hitbox")!!
        escom.comprada = true
        escom.nivel = 1

        assertEquals(600, MercadoAlumnos.alumnosJugador())
        assertEquals(60_000L, BuildingIncomeManager.calcularIngresoPorCiclo(escom))

        val burritos = DecoracionRepository.getDecoracion("establo_burritos")!!
        GameState.dinero = 650_000L

        val res = CampusPopularidadManager.comprar(burritos)
        assertTrue(res is ResultadoCompraDecoracion.Exito)
        assertTrue(burritos.comprada)
        assertEquals(150_000L, GameState.dinero)

        // +5% de popularidad -> 630 alumnos y $63,000 de ingreso por ciclo
        assertEquals(630, MercadoAlumnos.alumnosJugador())
        assertEquals(63_000L, BuildingIncomeManager.calcularIngresoPorCiclo(escom))
        assertEquals(63_000L, StatsEscuela.calcular().ingresosCiclo)
    }

    @Test
    fun `regla de saldo impide comprar decoracion sin presupuesto suficiente`() {
        val estatua = DecoracionRepository.getDecoracion("estatua_cardenas")!!
        GameState.dinero = 500_000L

        val res = CampusPopularidadManager.comprar(estatua)
        assertTrue(res is ResultadoCompraDecoracion.FondosInsuficientes)
        assertFalse(estatua.comprada)
        assertEquals(500_000L, GameState.dinero)
    }

    @Test
    fun `evento del Ing Cardenas se activa al crecer el campus sin decoraciones y solo una vez`() {
        assertFalse(CardenasDecoracionAdvisor.debeDispararEvento(edificiosComprados = 1, decoracionesCompradas = 0, ciclosJugados = 0))
        assertTrue(CardenasDecoracionAdvisor.debeDispararEvento(edificiosComprados = 2, decoracionesCompradas = 0, ciclosJugados = 0))

        CardenasDecoracionAdvisor.avisoAutomaticoMostrado = true
        assertFalse(CardenasDecoracionAdvisor.debeDispararEvento(edificiosComprados = 3, decoracionesCompradas = 0, ciclosJugados = 2))
        assertEquals(5, CardenasDecoracionAdvisor.construirDialogos().size)
    }

    @Test
    fun `serializar y deserializar conserva exactamente las decoraciones instaladas`() {
        DecoracionRepository.getDecoracion("establo_burritos")!!.comprada = true
        DecoracionRepository.getDecoracion("banderas_ipn")!!.comprada = true

        val guardado = DecoracionRepository.serializar()
        DecoracionRepository.resetProgress()
        assertEquals(0, DecoracionRepository.cantidadCompradas())

        DecoracionRepository.deserializar(guardado)
        assertEquals(2, DecoracionRepository.cantidadCompradas())
        assertTrue(DecoracionRepository.getDecoracion("establo_burritos")!!.comprada)
        assertTrue(DecoracionRepository.getDecoracion("banderas_ipn")!!.comprada)
        assertFalse(DecoracionRepository.getDecoracion("cancha_futbol")!!.comprada)
    }

    @Test
    fun `instalar una decoracion nunca baja el bienestar`() {
        val establo = DecoracionRepository.getDecoracion("establo_burritos")!!
        for (edificios in 0..PropiedadRepository.propiedades.size) {
            establo.comprada = false
            val antes = CampusPopularidadManager.indiceFelicidad(edificios)
            establo.comprada = true
            val despues = CampusPopularidadManager.indiceFelicidad(edificios)
            assertTrue("Con $edificios edificios el bienestar bajó de $antes a $despues", despues >= antes)
        }
    }

    @Test
    fun `al cargar una partida el aviso de Cardenas no se repite si ya tocaba`() {
        // Partida nueva sin edificios: el aviso sigue pendiente.
        CardenasDecoracionAdvisor.restaurarTrasCargar(edificiosComprados = 0, decoracionesCompradas = 0, ciclosJugados = 3)
        assertFalse(CardenasDecoracionAdvisor.avisoAutomaticoMostrado)
        // Ya cumplía la condición al guardarse: se mostró entonces y no vuelve en cada carga.
        CardenasDecoracionAdvisor.restaurarTrasCargar(edificiosComprados = 2, decoracionesCompradas = 0, ciclosJugados = 0)
        assertTrue(CardenasDecoracionAdvisor.avisoAutomaticoMostrado)
        assertFalse(CardenasDecoracionAdvisor.debeDispararEvento(edificiosComprados = 2, decoracionesCompradas = 0, ciclosJugados = 5))
        // Con decoraciones ya instaladas tampoco hace falta.
        CardenasDecoracionAdvisor.restaurarTrasCargar(edificiosComprados = 0, decoracionesCompradas = 1, ciclosJugados = 0)
        assertTrue(CardenasDecoracionAdvisor.avisoAutomaticoMostrado)
    }
}
