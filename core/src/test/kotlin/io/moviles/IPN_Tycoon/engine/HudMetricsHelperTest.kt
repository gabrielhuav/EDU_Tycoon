package io.moviles.IPN_Tycoon.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HudMetricsHelperTest {

    @Test
    fun `clasificarReputacion aplica exactamente los rangos rojo amarillo y verde`() {
        assertEquals(RangoReputacion.BAJA, HudMetricsHelper.clasificarReputacion(0))
        assertEquals(RangoReputacion.BAJA, HudMetricsHelper.clasificarReputacion(15))
        assertEquals(RangoReputacion.BAJA, HudMetricsHelper.clasificarReputacion(30))

        assertEquals(RangoReputacion.MEDIA, HudMetricsHelper.clasificarReputacion(31))
        assertEquals(RangoReputacion.MEDIA, HudMetricsHelper.clasificarReputacion(45))
        assertEquals(RangoReputacion.MEDIA, HudMetricsHelper.clasificarReputacion(60))

        assertEquals(RangoReputacion.ALTA, HudMetricsHelper.clasificarReputacion(61))
        assertEquals(RangoReputacion.ALTA, HudMetricsHelper.clasificarReputacion(85))
        assertEquals(RangoReputacion.ALTA, HudMetricsHelper.clasificarReputacion(100))
    }

    @Test
    fun `mensaje de mas monedas coincide exactamente con el texto requerido`() {
        assertEquals(
            "Si quieres más monedas, contacta al administrador, o, a HerMosso.",
            HudMetricsHelper.MENSAJE_MAS_MONEDAS
        )
    }

    @Test
    fun `ProgressiveMoneyCounter retiene monto en vuelo y suma progresivamente hasta total exacto`() {
        val counter = ProgressiveMoneyCounter(500_000L)

        // El jugador recolecta 10,000 (ya acreditados en saldoReal = 510,000)
        val saldoReal = 510_000L
        counter.reservarMontoEnVuelo(10_000L)

        // Mientras las monedas aún no aterrizan, el saldo mostrado permanece en 500,000
        assertEquals(500_000L, counter.actualizar(saldoReal, 0.016f))

        // Llegan 5 monedas de 2,000 cada una
        repeat(5) {
            counter.registrarImpactoMoneda(2_000L)
            repeat(8) { counter.actualizar(saldoReal, 0.016f) }
        }

        // Tras terminar los frames de convergencia, llega exactamente a 510,000
        repeat(60) { counter.actualizar(saldoReal, 0.016f) }
        assertEquals(0L, counter.montoEnVuelo())
        assertEquals(510_000L, counter.displayedMoney)
    }

    @Test
    fun `ProgressiveMoneyCounter maneja gastos ocurridos mientras vuelan monedas`() {
        val counter = ProgressiveMoneyCounter(500_000L)
        counter.reservarMontoEnVuelo(20_000L)

        // Antes de aterrizar las monedas, el jugador compra un edificio de 150,000
        // Saldo real: 500,000 + 20,000 - 150,000 = 370,000
        val saldoReal = 370_000L
        counter.registrarImpactoMoneda(20_000L)
        repeat(100) { counter.actualizar(saldoReal, 0.016f) }

        assertEquals(370_000L, counter.displayedMoney)
        assertTrue(counter.displayedMoney >= 0L)
    }
}
