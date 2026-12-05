package io.moviles.IPN_Tycoon.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToLong

/**
 * Clasificación visual de la reputación institucional (0–100%).
 * - BAJA:  0..30  (Rojo)
 * - MEDIA: 31..60 (Amarillo)
 * - ALTA:  61..100 (Verde)
 */
enum class RangoReputacion(val etiqueta: String) {
    BAJA("Baja"),
    MEDIA("Media"),
    ALTA("Alta")
}

/**
 * Utilidades puras (sin dependencia de libGDX) para el HUD interactivo:
 * rangos de reputación, formateo de métricas y contador progresivo de saldo.
 */
object HudMetricsHelper {

    const val MENSAJE_MAS_MONEDAS =
        "Si quieres más monedas, contacta al administrador, o, a HerMosso."

    fun clasificarReputacion(reputacion: Int): RangoReputacion {
        val clamped = reputacion.coerceIn(0, 100)
        return when {
            clamped <= 30 -> RangoReputacion.BAJA
            clamped <= 60 -> RangoReputacion.MEDIA
            else          -> RangoReputacion.ALTA
        }
    }

    fun formatMoney(v: Long): String {
        val sign = if (v < 0L) "-" else ""
        val absV = abs(v)
        val formatted = when {
            absV >= 1_000_000L -> "${"%.2f".format(absV / 1_000_000.0)}M"
            absV >= 1_000L     -> "${"%.1f".format(absV / 1_000.0)}K"
            else               -> absV.toString()
        }
        return "$sign$formatted"
    }

    fun formatMoneyExact(v: Long): String {
        val sign = if (v < 0L) "-" else ""
        val absV = abs(v)
        return "$sign${"%,d".format(absV)}"
    }

    fun formatAlumnos(v: Int): String = when {
        v >= 1_000 -> "${"%.1f".format(v / 1_000.0)}K"
        else       -> v.toString()
    }
}

/**
 * Controla el conteo visual progresivo del saldo en el HUD.
 *
 * El dinero real se acredita de inmediato en [io.moviles.IPN_Tycoon.GameState.dinero]
 * para garantizar integridad al guardar o comprar; mientras las monedas vuelan hacia
 * la esquina superior izquierda, este contador retiene visualmente el monto en vuelo
 * y lo suma paso a paso al llegar cada moneda hasta converger al saldo exacto.
 */
class ProgressiveMoneyCounter(saldoInicial: Long) {

    var displayedMoney: Long = saldoInicial
        private set

    private var displayedFloat: Double = saldoInicial.toDouble()
    private var inFlightAmount: Long = 0L

    /** Resetea inmediatamente el contador (al abrir o cargar una partida). */
    fun reset(saldoActual: Long) {
        inFlightAmount = 0L
        displayedMoney = saldoActual
        displayedFloat = saldoActual.toDouble()
    }

    /**
     * Reserva un monto que ya fue acreditado en GameState.dinero pero cuyas
     * monedas visuales todavía están volando hacia el HUD.
     */
    fun reservarMontoEnVuelo(monto: Long) {
        if (monto <= 0L) return
        inFlightAmount += monto
    }

    /**
     * Libera una porción del monto en vuelo cuando una moneda impacta el recuadro del HUD.
     */
    fun registrarImpactoMoneda(montoParcial: Long) {
        if (montoParcial <= 0L) return
        inFlightAmount = (inFlightAmount - montoParcial).coerceAtLeast(0L)
    }

    /**
     * Avanza la interpolación del saldo mostrado hacia (saldoReal - inFlightAmount).
     * @param saldoReal Valor actual real de GameState.dinero.
     * @param delta Segundos transcurridos desde el último frame.
     */
    fun actualizar(saldoReal: Long, delta: Float): Long {
        val target = (saldoReal - inFlightAmount).coerceAtLeast(0L)
        if (displayedMoney == target && displayedFloat.roundToLong() == target) {
            return displayedMoney
        }

        val diff = target - displayedFloat
        if (abs(diff) <= 1.0) {
            displayedFloat = target.toDouble()
            displayedMoney = target
            return displayedMoney
        }

        // Si el saldo bajó (por una compra o gasto), reflejarlo rápidamente pero suave
        val speed = if (diff < 0) 18.0 else 11.0
        val factor = (1.0 - kotlin.math.exp(-speed * delta.coerceIn(0f, 0.1f))).coerceIn(0.05, 1.0)
        val minStep = max(1.0, abs(diff) * factor)

        displayedFloat = if (diff > 0) {
            (displayedFloat + minStep).coerceAtMost(target.toDouble())
        } else {
            (displayedFloat - minStep).coerceAtLeast(target.toDouble())
        }
        displayedMoney = displayedFloat.roundToLong()
        return displayedMoney
    }

    fun montoEnVuelo(): Long = inFlightAmount
}
