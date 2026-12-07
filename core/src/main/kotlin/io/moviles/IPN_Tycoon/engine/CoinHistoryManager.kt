package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.GameState

/**
 * Categoría de un movimiento registrado en el historial de monedas de la sesión.
 */
enum class TipoMovimientoMoneda {
    INICIO,
    RECOLECCION,
    COMPRA,
    MEJORA,
    EVENTO,
    DECISION,
    /** Pago de una obra (compra o mejora) a las cuadrillas, o terminarla al instante. */
    OBRA,
    DECORACION,
    /** Luces nocturnas, comida del administrador y contratación de cuadrillas. */
    SERVICIO,
    /** Recompensa de un reto superado. */
    RECOMPENSA,
    /** Dinero devuelto al cancelar una obra: resta de lo gastado, no es un ingreso. */
    REEMBOLSO
}

/**
 * Registro inmutable de una entrada o salida de monedas del presupuesto del jugador.
 */
data class MovimientoMoneda(
    val concepto: String,
    val monto: Long,
    val tipo: TipoMovimientoMoneda,
    val ciclo: Int,
    val saldoResultante: Long
)

/**
 * Mantiene el historial cronológico de movimientos de monedas durante la partida.
 * No depende de libGDX para poder validarse mediante pruebas unitarias.
 */
object CoinHistoryManager {

    const val MAX_REGISTROS = 50

    private val movimientos = ArrayDeque<MovimientoMoneda>()
    private var acumuladoRecolectado: Long = 0L
    private var acumuladoGastado: Long = 0L

    /** [concepto]: "Presupuesto inicial" en una partida nueva, "Saldo al cargar la partida" al cargar. */
    fun reiniciar(saldoInicial: Long = GameState.dinero, concepto: String = "Presupuesto inicial") {
        movimientos.clear()
        acumuladoRecolectado = 0L
        acumuladoGastado = 0L
        if (saldoInicial > 0L) {
            movimientos.addFirst(
                MovimientoMoneda(
                    concepto = concepto,
                    monto = saldoInicial,
                    tipo = TipoMovimientoMoneda.INICIO,
                    ciclo = GameState.ciclosJugados,
                    saldoResultante = saldoInicial
                )
            )
        }
    }

    fun registrar(
        concepto: String,
        monto: Long,
        tipo: TipoMovimientoMoneda,
        ciclo: Int = GameState.ciclosJugados,
        saldoResultante: Long = GameState.dinero
    ) {
        if (monto == 0L) return

        if (tipo == TipoMovimientoMoneda.REEMBOLSO) {
            acumuladoGastado = (acumuladoGastado - monto).coerceAtLeast(0L)
        } else if (monto > 0L && tipo != TipoMovimientoMoneda.INICIO) {
            acumuladoRecolectado += monto
        } else if (monto < 0L) {
            acumuladoGastado += -monto
        }

        movimientos.addFirst(
            MovimientoMoneda(
                concepto = concepto,
                monto = monto,
                tipo = tipo,
                ciclo = ciclo,
                saldoResultante = saldoResultante
            )
        )
        while (movimientos.size > MAX_REGISTROS) {
            movimientos.removeLast()
        }
    }

    /** Lista de movimientos más recientes primero. */
    fun obtenerHistorial(): List<MovimientoMoneda> = movimientos.toList()

    fun totalRecolectado(): Long = acumuladoRecolectado

    fun totalGastado(): Long = acumuladoGastado
}
