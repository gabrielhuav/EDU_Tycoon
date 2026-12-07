package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CoinHistoryManagerTest {

    @Before
    fun setUp() {
        GameState.reset(500_000L)
    }

    @Test
    fun `reiniciar registra el presupuesto inicial y limpia totales`() {
        val historial = CoinHistoryManager.obtenerHistorial()
        assertEquals(1, historial.size)
        assertEquals(TipoMovimientoMoneda.INICIO, historial.first().tipo)
        assertEquals(500_000L, historial.first().monto)
        assertEquals(0L, CoinHistoryManager.totalRecolectado())
        assertEquals(0L, CoinHistoryManager.totalGastado())
    }

    @Test
    fun `registrar movimientos actualiza totales y ordena del mas reciente al mas antiguo`() {
        CoinHistoryManager.registrar("Recolección: Cafetería", 10_000L, TipoMovimientoMoneda.RECOLECCION, ciclo = 1)
        CoinHistoryManager.registrar("Compra: Palapas", -350_000L, TipoMovimientoMoneda.COMPRA, ciclo = 2)

        val historial = CoinHistoryManager.obtenerHistorial()
        assertEquals(3, historial.size)
        assertEquals("Compra: Palapas", historial[0].concepto)
        assertEquals(-350_000L, historial[0].monto)
        assertEquals("Recolección: Cafetería", historial[1].concepto)
        assertEquals(10_000L, CoinHistoryManager.totalRecolectado())
        assertEquals(350_000L, CoinHistoryManager.totalGastado())
    }

    @Test
    fun `respeta el limite maximo de registros`() {
        repeat(CoinHistoryManager.MAX_REGISTROS + 15) { idx ->
            CoinHistoryManager.registrar("Movimiento #$idx", 1_000L, TipoMovimientoMoneda.RECOLECCION, ciclo = idx)
        }
        assertEquals(CoinHistoryManager.MAX_REGISTROS, CoinHistoryManager.obtenerHistorial().size)
        assertTrue(CoinHistoryManager.obtenerHistorial().first().concepto.contains("#${CoinHistoryManager.MAX_REGISTROS + 14}"))
    }
}
