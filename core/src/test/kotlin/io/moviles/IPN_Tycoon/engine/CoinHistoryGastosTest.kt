package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.DecoracionRepository
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.ProgresoAdministrador
import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * El historial de monedas (#14) tiene que anotar los gastos que llegaron a main después:
 * obras de las cuadrillas (#13), decoraciones (#11) y comida y retos del administrador (#7).
 */
class CoinHistoryGastosTest {

    private val cafeteria get() = PropiedadRepository.getPropiedad("cafeteria")!!

    @Before
    fun preparar() {
        PropiedadRepository.resetProgress()
        DecoracionRepository.resetProgress()
        GameState.reset(GameState.DINERO_INICIAL_TEST)
        ProgresoAdministrador.deserializar("xp=100000")
    }

    @After
    fun limpiar() {
        PropiedadRepository.resetProgress()
        DecoracionRepository.resetProgress()
        GameState.reset()
    }

    private fun ultimo() = CoinHistoryManager.obtenerHistorial().first()

    @Test
    fun `encargar una obra anota la compra con su costo`() {
        assertTrue(GestorCuadrillas.encargar(cafeteria) is ResultadoEncargo.Iniciado)
        assertEquals(TipoMovimientoMoneda.OBRA, ultimo().tipo)
        assertEquals("Compra: ${cafeteria.nombre}", ultimo().concepto)
        assertEquals(-cafeteria.precio, ultimo().monto)
        assertEquals(cafeteria.precio, CoinHistoryManager.totalGastado())
    }

    @Test
    fun `cancelar una obra resta el reembolso de lo gastado sin contarlo como ingreso`() {
        GestorCuadrillas.encargar(cafeteria)
        val devuelto = GestorCuadrillas.cancelar(cafeteria.id)!!
        assertEquals(TipoMovimientoMoneda.REEMBOLSO, ultimo().tipo)
        assertEquals(devuelto, ultimo().monto)
        assertEquals(cafeteria.precio - devuelto, CoinHistoryManager.totalGastado())
        assertEquals(0L, CoinHistoryManager.totalRecolectado())
    }

    @Test
    fun `comprar una decoracion la anota en el historial`() {
        val deco = DecoracionRepository.decoraciones.getValue("establo_burritos")
        assertTrue(CampusPopularidadManager.comprar(deco) is ResultadoCompraDecoracion.Exito)
        assertEquals(TipoMovimientoMoneda.DECORACION, ultimo().tipo)
        assertEquals(-deco.precio, ultimo().monto)
    }

    @Test
    fun `comer anota el gasto y el saldo resultante`() {
        val comida = ProgresoAdministrador.Alimento("Sándwich", 2500L, 24)
        assertTrue(ProgresoAdministrador.comer(comida))
        assertEquals("Comida: Sándwich", ultimo().concepto)
        assertEquals(-2500L, ultimo().monto)
        assertEquals(GameState.dinero, ultimo().saldoResultante)
    }

    @Test
    fun `al cargar una partida el historial empieza con el saldo cargado`() {
        CoinHistoryManager.reiniciar(1_234_000L, "Saldo al cargar la partida")
        val historial = CoinHistoryManager.obtenerHistorial()
        assertEquals(1, historial.size)
        assertEquals("Saldo al cargar la partida", historial.first().concepto)
        assertEquals(0L, CoinHistoryManager.totalRecolectado())
    }
}
