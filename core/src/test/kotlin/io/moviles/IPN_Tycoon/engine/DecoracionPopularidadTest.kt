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
import kotlin.math.abs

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
    fun `ningun par de decoraciones se sobrepone en coordenadas del mundo isometrico`() {
        val lista = DecoracionRepository.decoraciones.values.toList()
        for (i in lista.indices) {
            val a = lista[i]
            val ay = DecoracionRepository.MAP_PIXEL_HEIGHT - a.originTmxY
            val awx = a.originTmxX + ay
            val awy = (ay - a.originTmxX) * 0.5f
            for (j in i + 1 until lista.size) {
                val b = lista[j]
                val by = DecoracionRepository.MAP_PIXEL_HEIGHT - b.originTmxY
                val bwx = b.originTmxX + by
                val bwy = (by - b.originTmxX) * 0.5f

                val sepX = abs(awx - bwx) > (a.renderW + b.renderW) * 0.45f
                val sepY = abs(awy - bwy) > (a.renderH + b.renderH) * 0.55f
                assertTrue(
                    "Las decoraciones ${a.id} y ${b.id} no deben sobreponerse",
                    sepX || sepY
                )
            }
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
}
