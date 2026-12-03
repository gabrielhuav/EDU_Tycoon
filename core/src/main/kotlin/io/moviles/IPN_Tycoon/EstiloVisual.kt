package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.utils.Disposable

/**
 * Paleta y piezas visuales del estilo "tycoon" (paneles redondeados, íconos del HUD).
 *
 * Los paneles se generan con Pixmap en tiempo de ejecución (no hay PNG de 9-patch);
 * los íconos están en assets/ui y son blancos, así que se tiñen con [Color].
 * Todas las texturas creadas aquí se liberan con [dispose].
 */
class EstiloVisual : Disposable {

    companion object {
        // Paleta inspirada en los tycoon móviles: paneles azul noche, acentos vivos.
        val PANEL        = Color(0.11f, 0.13f, 0.24f, 0.86f)
        val PANEL_BORDE  = Color(0.03f, 0.04f, 0.10f, 0.90f)
        val BOTON_CLARO  = Color(0.97f, 0.97f, 1.00f, 1f)
        val BOTON_BORDE  = Color(0.30f, 0.22f, 0.48f, 1f)
        val BOTON_NARANJA = Color(1.00f, 0.66f, 0.16f, 1f)
        val BOTON_NARANJA_BORDE = Color(0.70f, 0.38f, 0.05f, 1f)
        val MORADO       = Color(0.46f, 0.26f, 0.78f, 1f)
        val MORADO_OSC   = Color(0.30f, 0.15f, 0.55f, 1f)
        val VERDE_DINERO = Color(0.42f, 0.90f, 0.40f, 1f)
        val AZUL_ALUMNOS = Color(0.45f, 0.82f, 1.00f, 1f)
        val ORO          = Color(1.00f, 0.80f, 0.20f, 1f)
        val SALMON       = Color(1.00f, 0.55f, 0.50f, 1f)
        val TEXTO_OSCURO = Color(0.16f, 0.14f, 0.26f, 1f)

        /** Color del césped del mapa: se usa como fondo fuera de los tiles. */
        val CESPED       = Color(139 / 255f, 181 / 255f, 74 / 255f, 1f) // mismo verde que pasto.png
    }

    private val texturas = mutableListOf<Texture>()
    private val iconos = HashMap<String, Texture>()

    /**
     * Rectángulo redondeado con borde, escalable sin deformar las esquinas.
     * @param radio radio de la esquina en píxeles de la textura (y del 9-patch)
     */
    fun panel(relleno: Color, borde: Color? = null, radio: Int = 12, grosorBorde: Int = 2): NinePatchDrawable =
        cache.getOrPut("p|$relleno|$borde|$radio|$grosorBorde") { crearPanel(relleno, borde, radio, grosorBorde) }

    /** Botón con "relieve": borde inferior más grueso, como los botones de los tycoon. */
    fun boton(relleno: Color, borde: Color, radio: Int = 12): NinePatchDrawable =
        cache.getOrPut("b|$relleno|$borde|$radio") { crearBoton(relleno, borde, radio) }

    // El HUD se reconstruye al volver a una partida: se reutilizan las mismas texturas.
    private val cache = HashMap<String, NinePatchDrawable>()

    private fun crearPanel(relleno: Color, borde: Color?, radio: Int, grosorBorde: Int): NinePatchDrawable {
        val lado = radio * 2 + 2
        val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        if (borde != null) {
            redondeado(pm, 0, 0, lado, lado, radio, borde)
            redondeado(pm, grosorBorde, grosorBorde, lado - grosorBorde * 2, lado - grosorBorde * 2,
                (radio - grosorBorde).coerceAtLeast(1), relleno)
        } else {
            redondeado(pm, 0, 0, lado, lado, radio, relleno)
        }
        val tex = Texture(pm).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
        pm.dispose()
        texturas += tex
        return NinePatchDrawable(NinePatch(tex, radio, radio, radio, radio))
    }

    private fun crearBoton(relleno: Color, borde: Color, radio: Int): NinePatchDrawable {
        val lado = radio * 2 + 6
        val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        redondeado(pm, 0, 0, lado, lado, radio, borde)
        // En Pixmap la Y crece hacia abajo: dejar 5 px de borde abajo y 2 px arriba/lados.
        redondeado(pm, 2, 2, lado - 4, lado - 7, radio - 2, relleno)
        val tex = Texture(pm).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
        pm.dispose()
        texturas += tex
        return NinePatchDrawable(NinePatch(tex, radio, radio, radio, radio + 4))
    }

    /** Ícono blanco de assets/ui (cacheado). */
    fun icono(nombre: String): Texture = iconos.getOrPut(nombre) {
        Texture(Gdx.files.internal("ui/$nombre.png"), true).apply {
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }
    }

    private fun redondeado(pm: Pixmap, x: Int, y: Int, w: Int, h: Int, r: Int, c: Color) {
        pm.setColor(c)
        pm.fillRectangle(x + r, y, w - 2 * r, h)
        pm.fillRectangle(x, y + r, w, h - 2 * r)
        pm.fillCircle(x + r, y + r, r)
        pm.fillCircle(x + w - r - 1, y + r, r)
        pm.fillCircle(x + r, y + h - r - 1, r)
        pm.fillCircle(x + w - r - 1, y + h - r - 1, r)
    }

    override fun dispose() {
        texturas.forEach { it.dispose() }
        texturas.clear()
        cache.clear()
        iconos.values.forEach { it.dispose() }
        iconos.clear()
    }
}
