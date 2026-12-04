package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable

/**
 * Fuente Fredoka One y piezas del cuadro de diálogo de los personajes.
 *
 * La fuente solo la usan los componentes de este módulo (diálogo, etiquetas
 * del mapa, barra de obra e indicador del día); el skin de VisUI no se toca,
 * así que ventanas, HUD y botones del resto del juego conservan su letra.
 * GameScreen libera estos recursos al cerrarse ([dispose]).
 */
object EstiloUI {

    // Mismos tonos que arbol_verde (README_for_IAs/tools/generar_estilo_visual.py).
    private val VERDE        = Color.valueOf("5ca642")
    private val VERDE_BRILLO = Color.valueOf("96cd64")
    private val VERDE_LABIO  = Color.valueOf("34702e")
    private val CONTORNO     = Color.valueOf("23283a")

    private val texturas = mutableListOf<Texture>()
    private val cache = HashMap<String, NinePatchDrawable>()
    private val fuentes = HashMap<String, BitmapFont>()
    private val iconos = HashMap<String, Texture>()

    // ── Fuente (Fredoka One, OFL: assets/fuentes/OFL-Fredoka.txt) ─────

    /**
     * Fredoka One de [tam] píxeles virtuales (las pantallas usan 800×480).
     * Se rasteriza al tamaño físico de la pantalla y se escala hacia abajo,
     * así se ve nítida en cualquier resolución. [contorno] agrega un borde
     * oscuro. No usar `setFontScale` sobre estas fuentes: pisa su escala.
     */
    fun fuente(tam: Int, contorno: Boolean = false): BitmapFont = fuentes.getOrPut("$tam|$contorno") {
        val escala = (Gdx.graphics.height / 480f).coerceAtLeast(1f)
        val gen = FreeTypeFontGenerator(Gdx.files.internal("fuentes/FredokaOne-Regular.ttf"))
        val font = gen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = (tam * escala).toInt()
            color = Color.WHITE
            if (contorno) {
                borderWidth = 1.6f * escala
                borderColor = CONTORNO
            }
            minFilter = Texture.TextureFilter.Linear
            magFilter = Texture.TextureFilter.Linear
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿—·"
        })
        gen.dispose()
        font.data.setScale(1f / escala)
        font.setUseIntegerPositions(false)
        font
    }

    /** Ícono blanco de assets/ui (se tiñe con el color de la imagen). */
    fun icono(nombre: String): Texture = iconos.getOrPut(nombre) {
        Texture(Gdx.files.internal("ui/$nombre.png"), true).apply {
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }
    }

    // ── Piezas del cuadro de diálogo ──────────────────────────────────

    /** Caja azul noche con contorno oscuro y filo claro. */
    fun panelDialogo(): NinePatchDrawable = cache.getOrPut("dialogo") {
        val r = 14
        val lado = r * 2 + 8
        val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        redondeado(pm, 0, 0, lado, lado, r, CONTORNO)
        redondeado(pm, 3, 3, lado - 6, lado - 6, r - 3, Color.valueOf("3a4470"))
        redondeado(pm, 5, 5, lado - 10, lado - 10, r - 5, Color.valueOf("1f2540"))
        NinePatchDrawable(NinePatch(textura(pm), r, r, r, r))
    }

    /** Placa verde con relieve (la del nombre de quien habla). */
    fun placa(): NinePatchDrawable = cache.getOrPut("placa") {
        val r = 12
        val lado = r * 2 + 8
        val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        redondeado(pm, 0, 0, lado, lado, r, CONTORNO)
        redondeado(pm, 3, 3, lado - 6, lado - 6, r - 3, VERDE_LABIO)          // labio inferior
        redondeado(pm, 3, 3, lado - 6, lado - 6 - 6, r - 3, VERDE)            // cara
        pm.setColor(VERDE_BRILLO)
        pm.fillRectangle(r, 5, lado - r * 2, 3)                               // brillo
        NinePatchDrawable(NinePatch(textura(pm), r, r, r, r)).apply {
            leftWidth = 14f; rightWidth = 14f; topHeight = 8f; bottomHeight = 14f
        }
    }

    /** Campo de texto claro con borde verde. */
    fun campoTexto(): NinePatchDrawable = cache.getOrPut("campo") {
        val r = 12
        val lado = r * 2 + 6
        val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        redondeado(pm, 0, 0, lado, lado, r, CONTORNO)
        redondeado(pm, 3, 3, lado - 6, lado - 6, r - 3, VERDE)
        redondeado(pm, 6, 6, lado - 12, lado - 12, r - 6, Color.valueOf("fbfaf4"))
        NinePatchDrawable(NinePatch(textura(pm), r, r, r, r)).apply {
            leftWidth = 16f; rightWidth = 16f; topHeight = 10f; bottomHeight = 10f
        }
    }

    // ── Utilidades ────────────────────────────────────────────────────

    private fun textura(pm: Pixmap): Texture {
        val tex = Texture(pm).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
        pm.dispose()
        texturas += tex
        return tex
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

    fun dispose() {
        texturas.forEach { it.dispose() }
        texturas.clear()
        cache.clear()
        iconos.values.forEach { it.dispose() }
        iconos.clear()
        fuentes.values.forEach { it.dispose() }
        fuentes.clear()
    }
}
