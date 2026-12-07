package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.Decoracion
import io.moviles.IPN_Tycoon.DecoracionRepository
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository

enum class EstadoAnimoEstudiantil(val etiqueta: String) {
    ENTUSIASTA("Entusiasta"),
    SATISFECHO("Satisfecho"),
    INCONFORME("Inconforme"),
    RIESGO_PARO("¡Riesgo de paro!")
}

sealed class ResultadoCompraDecoracion {
    data class Exito(val decoracion: Decoracion, val saldoRestante: Long) : ResultadoCompraDecoracion()
    data class FondosInsuficientes(val faltante: Long) : ResultadoCompraDecoracion()
    object YaInstalada : ResultadoCompraDecoracion()
}

/**
 * Calcula el impacto de las decoraciones politécnicas en:
 * 1. **Popularidad del campus:** porcentaje extra de aspirantes inscritos y bonificación
 *    directa sobre los ingresos generados por cada edificio.
 * 2. **Bienestar estudiantil y riesgo de huelga/paro:** conforme el campus crece en
 *    edificios escolares, la comunidad estudiantil demanda áreas deportivas, culturales,
 *    estacionamiento e identidad politécnica. Si no se construyen decoraciones, cae la
 *    felicidad y aumentan los paros estudiantiles.
 */
object CampusPopularidadManager {

    const val FELICIDAD_BASE = 80
    const val PENALIZACION_POR_FALTANTE = 22

    /** Suma total del porcentaje de bonificación de popularidad de las decoraciones activas. */
    fun bonoPopularidadPct(): Int =
        DecoracionRepository.compradas().sumOf { it.bonoPopularidadPct }

    /**
     * Multiplicador aplicado a la matrícula de aspirantes y a los ingresos del jugador.
     * Cuando no hay decoraciones instaladas retorna exactamente `1.0`.
     */
    fun multiplicadorPopularidad(): Double =
        1.0 + (bonoPopularidadPct() / 100.0)

    /**
     * Cantidad mínima de decoraciones que los estudiantes esperan según el tamaño del campus.
     * Al inicio (0 o 1 edificio) no se exige ninguna para permitir despegar la economía.
     */
    fun decoracionesEsperadas(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada }
    ): Int = when {
        edificiosComprados <= 1 -> 0
        edificiosComprados <= 3 -> 1
        edificiosComprados <= 5 -> 2
        edificiosComprados <= 8 -> 4
        else                    -> 6
    }

    /** Déficit de decoraciones respecto a lo que demanda la matrícula actual. */
    fun deficitDecoraciones(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada },
        decoracionesInstaladas: Int = DecoracionRepository.cantidadCompradas()
    ): Int = (decoracionesEsperadas(edificiosComprados) - decoracionesInstaladas).coerceAtLeast(0)

    /**
     * Índice de felicidad estudiantil (0 a 100 %).
     * Sube con los puntos de bienestar de cada decoración instalada y baja si el campus
     * tiene varios edificios pero carece de áreas comunes/decoraciones suficientes.
     */
    fun indiceFelicidad(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada }
    ): Int {
        val puntosDecos = DecoracionRepository.compradas().sumOf { it.puntosFelicidad }
        val deficit = deficitDecoraciones(edificiosComprados)
        val bruto = if (edificiosComprados <= 1) {
            // Campus recién fundado: nadie exige áreas comunes todavía y cada decoración suma.
            FELICIDAD_BASE + (puntosDecos / 2)
        } else {
            70 + (puntosDecos / 2) - (deficit * PENALIZACION_POR_FALTANTE)
        }
        return bruto.coerceIn(10, 100)
    }

    fun estadoAnimo(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada }
    ): EstadoAnimoEstudiantil {
        val felicidad = indiceFelicidad(edificiosComprados)
        return when {
            felicidad >= 85 -> EstadoAnimoEstudiantil.ENTUSIASTA
            felicidad >= 65 -> EstadoAnimoEstudiantil.SATISFECHO
            felicidad >= 45 -> EstadoAnimoEstudiantil.INCONFORME
            else            -> EstadoAnimoEstudiantil.RIESGO_PARO
        }
    }

    /** `true` cuando la falta de decoraciones provoca descontento estudiantil activo. */
    fun hayInconformidadEstudiantil(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada }
    ): Boolean = edificiosComprados >= 2 && deficitDecoraciones(edificiosComprados) > 0

    /**
     * Probabilidad extra de que estalle un evento o paro estudiantil durante el ciclo
     * cuando el jugador expande edificios sin invertir en decoraciones del campus.
     */
    fun probabilidadExtraHuelga(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada }
    ): Float {
        val deficit = deficitDecoraciones(edificiosComprados)
        if (edificiosComprados < 2 || deficit <= 0) return 0f
        return (0.14f * deficit).coerceAtMost(0.45f)
    }

    /**
     * Factor multiplicador sobre el peso de eventos de huelga/paro en [EventEngine]:
     * - Si faltan decoraciones, las huelgas pesan mucho más (`2.5x` a `4.5x`).
     * - Si el alumnado está entusiasta con su campus decorado, el peso baja a `0.25x`.
     */
    fun multiplicadorPesoHuelga(
        edificiosComprados: Int = PropiedadRepository.propiedades.values.count { it.comprada }
    ): Float {
        val deficit = deficitDecoraciones(edificiosComprados)
        if (edificiosComprados >= 2 && deficit > 0) {
            return (1.8f + deficit * 0.9f).coerceAtMost(4.5f)
        }
        return if (indiceFelicidad(edificiosComprados) >= 85) 0.25f else 1.0f
    }

    /** Ejecuta la compra de una decoración respetando la regla estricta de saldo no negativo. */
    fun comprar(decoracion: Decoracion): ResultadoCompraDecoracion {
        if (decoracion.comprada) return ResultadoCompraDecoracion.YaInstalada
        if (!GameState.puedeComprar(decoracion.precio)) {
            return ResultadoCompraDecoracion.FondosInsuficientes(decoracion.precio - GameState.dinero)
        }
        GameState.gastar(decoracion.precio)
        CoinHistoryManager.registrar("Decoración: ${decoracion.nombre}", -decoracion.precio, TipoMovimientoMoneda.DECORACION)
        decoracion.comprada = true
        return ResultadoCompraDecoracion.Exito(decoracion, GameState.dinero)
    }
}
