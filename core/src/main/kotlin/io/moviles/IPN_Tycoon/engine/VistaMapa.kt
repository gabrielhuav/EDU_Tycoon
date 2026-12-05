package io.moviles.IPN_Tycoon.engine

import kotlin.math.abs
import kotlin.math.max

/** Una casilla del mapa (columna y fila de Tiled). */
data class Casilla(val col: Int, val fila: Int)

/**
 * Cuentas de la vista alejada del mapa, para poder ver el terreno completo.
 * El mapa es un rombo de 500 x 500 casillas de 64 x 32 unidades de mundo.
 */
object VistaMapa {
    /** Hasta este zoom el mapa se dibuja casilla por casilla, como siempre. */
    const val ZOOM_NORMAL = 7f

    const val CENTRO_X = 16018f
    const val CENTRO_Y = 32.5f
    const val ANCHO_TERRENO = 32036f
    const val ALTO_TERRENO = 16033f

    /** Aire alrededor del terreno en el alejamiento máximo. */
    private const val MARGEN = 1.08f

    /** Zoom con el que el terreno completo cabe en una pantalla de ese tamaño. */
    fun zoomMaximo(anchoPantalla: Float, altoPantalla: Float): Float {
        if (anchoPantalla <= 0f || altoPantalla <= 0f) return ZOOM_NORMAL
        val completo = max(ANCHO_TERRENO / anchoPantalla, ALTO_TERRENO / altoPantalla) * MARGEN
        return max(ZOOM_NORMAL, completo)
    }

    /**
     * Cuánto se acerca la cámara al centro del mapa: 0 con zoom normal (se queda
     * donde el jugador la dejó) y 1 en el alejamiento máximo (terreno centrado).
     */
    fun mezclaCentro(zoom: Float, zoomMaximo: Float): Float {
        if (zoomMaximo <= ZOOM_NORMAL) return 0f
        return ((zoom - ZOOM_NORMAL) / (zoomMaximo - ZOOM_NORMAL)).coerceIn(0f, 1f)
    }

    /**
     * Casillas que hay que pintar sobre un fondo de pasto liso para que se vea igual
     * que el mapa completo: las que no son pasto y las de pasto que se dibujan
     * después y las tapan en parte. Salen en el mismo orden que usa libGDX.
     */
    fun casillasAPintar(distintas: Collection<Casilla>, columnas: Int, filas: Int): List<Casilla> {
        val resultado = HashSet<Casilla>()
        for (c in distintas) {
            resultado.add(c)
            for (df in -3..0) {
                for (dc in -3..3) {
                    val despues = df < 0 || dc > 0
                    // El dibujo de una casilla mide 100 x 65 y la rejilla avanza 32 x 16
                    val seEnciman = abs(dc + df) * 32 < 100 && abs(df - dc) * 16 < 65
                    if (!despues || !seEnciman) continue
                    val col = c.col + dc
                    val fila = c.fila + df
                    if (col in 0 until columnas && fila in 0 until filas) resultado.add(Casilla(col, fila))
                }
            }
        }
        return resultado.sortedWith(compareByDescending<Casilla> { it.fila }.thenBy { it.col })
    }
}
