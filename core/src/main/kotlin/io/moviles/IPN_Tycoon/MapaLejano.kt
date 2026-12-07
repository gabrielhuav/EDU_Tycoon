package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer
import com.badlogic.gdx.utils.Disposable
import io.moviles.IPN_Tycoon.engine.Casilla
import io.moviles.IPN_Tycoon.engine.VistaMapa

/**
 * Dibuja el terreno cuando la cámara está muy alejada. Pintar las 500 x 500
 * casillas en cada cuadro haría lento el juego, así que se pinta un solo rombo
 * del color del pasto y encima solo las casillas que cambian algo (las calles).
 */
class MapaLejano(private val mapa: TiledMap) : Disposable {

    private class Pieza(val region: TextureRegion, val x: Float, val y: Float, val volteadaX: Boolean, val volteadaY: Boolean)

    private val blanco: Texture by lazy {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        Texture(pixmap).also { pixmap.dispose() }
    }
    private var blancoCreado = false

    private val piezas: List<Pieza> by lazy {
        mapa.layers.filterIsInstance<TiledMapTileLayer>().flatMap { capa -> piezasDe(capa) }
    }

    private fun piezasDe(capa: TiledMapTileLayer): List<Pieza> {
        val distintas = ArrayList<Casilla>()
        for (col in 0 until capa.width) {
            for (fila in 0 until capa.height) {
                val tile = capa.getCell(col, fila)?.tile ?: continue
                if (tile.id != ID_PASTO) distintas.add(Casilla(col, fila))
            }
        }
        return VistaMapa.casillasAPintar(distintas, capa.width, capa.height).mapNotNull { c ->
            val celda = capa.getCell(c.col, c.fila) ?: return@mapNotNull null
            val tile = celda.tile ?: return@mapNotNull null
            Pieza(
                region = tile.textureRegion,
                x = (c.col + c.fila) * capa.tileWidth * 0.5f + tile.offsetX,
                y = (c.fila - c.col) * capa.tileHeight * 0.5f + tile.offsetY,
                volteadaX = celda.flipHorizontally,
                volteadaY = celda.flipVertically
            )
        }
    }

    private val rombo: FloatArray by lazy {
        val color = Color(139f / 255f, 181f / 255f, 74f / 255f, 1f).toFloatBits()
        val medioAncho = VistaMapa.ANCHO_TERRENO / 2f
        val medioAlto = VistaMapa.ALTO_TERRENO / 2f
        val cx = VistaMapa.CENTRO_X
        val cy = VistaMapa.CENTRO_Y
        floatArrayOf(
            cx - medioAncho, cy, color, 0f, 0f,
            cx, cy + medioAlto, color, 0f, 1f,
            cx + medioAncho, cy, color, 1f, 1f,
            cx, cy - medioAlto, color, 1f, 0f
        )
    }

    /** Se llama entre batch.begin() y batch.end(). */
    fun dibujar(batch: Batch) {
        blancoCreado = true
        batch.color = Color.WHITE
        batch.draw(blanco, rombo, 0, rombo.size)
        for (p in piezas) {
            val ancho = p.region.regionWidth.toFloat()
            val alto = p.region.regionHeight.toFloat()
            batch.draw(
                p.region.texture, p.x, p.y, ancho, alto,
                if (p.volteadaX) p.region.u2 else p.region.u,
                if (p.volteadaY) p.region.v else p.region.v2,
                if (p.volteadaX) p.region.u else p.region.u2,
                if (p.volteadaY) p.region.v2 else p.region.v
            )
        }
    }

    override fun dispose() {
        if (blancoCreado) blanco.dispose()
    }

    private companion object {
        const val ID_PASTO = 1
    }
}
