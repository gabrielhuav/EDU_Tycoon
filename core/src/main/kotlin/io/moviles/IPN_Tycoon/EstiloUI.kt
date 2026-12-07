package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import io.moviles.IPN_Tycoon.theme.ThemeHexPalette

/**
 * Fuente Fredoka One, piezas del cuadro de diálogo de los personajes y la
 * píldora de las etiquetas del mapa.
 *
 * La fuente solo la usan el diálogo y las etiquetas del mapa; el skin de VisUI
 * no se toca, así que ventanas, HUD y botones del resto del juego conservan su
 * letra. GameScreen libera estos recursos al cerrarse ([dispose]).
 */
object EstiloUI {

    // Verdes del estilo tycoon (los mismos del árbol verde que dibujó el #12).
    private val VERDE        = Color.valueOf("5ca642")
    private val VERDE_BRILLO = Color.valueOf("96cd64")
    private val VERDE_LABIO  = Color.valueOf("34702e")
    private val CONTORNO     = Color.valueOf("23283a")

    /** Fondo azul noche translúcido de las etiquetas del mapa. */
    private val FONDO_ETIQUETA = Color(0.11f, 0.13f, 0.24f, 0.82f)

    /** Texto oscuro sobre fondos claros (campo del nombre). */
    val TEXTO_OSCURO = Color(0.16f, 0.14f, 0.26f, 1f)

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

    // ── Colores del cuadro de diálogo ─────────────────────────────────

    /** Colores del cuadro de diálogo; [coloresDialogo] los elige según el tema. */
    data class ColoresDialogo(
        val contorno: Color,     // borde oscuro de la caja, la placa y el campo
        val filo: Color,         // filo claro de la caja
        val relleno: Color,      // fondo de la caja
        val placa: Color,        // cara de la placa con el nombre de quien habla
        val placaLabio: Color,   // labio inferior de la placa
        val placaBrillo: Color,  // brillo superior de la placa
        val texto: Color,        // texto del diálogo
        val nombre: Color,       // nombre de quien habla y pregunta sobre el campo
        val pista: Color,        // "Toca para continuar"
        val flecha: Color,       // flecha del indicador
        val campoBorde: Color,
        val campoRelleno: Color,
        val campoTexto: Color,
        val campoAyuda: Color    // "Escribe aquí..."
    )

    /**
     * Con el tema Atardecer Guinda los colores salen de su paleta, como en el resto
     * de las pantallas; si no, son los del estilo tycoon: caja azul noche y placa verde.
     */
    fun coloresDialogo(tematico: Boolean, paleta: ThemeHexPalette): ColoresDialogo =
        if (tematico) ColoresDialogo(
            contorno = Color.valueOf(paleta.oceanBlack),
            filo = Color.valueOf(paleta.dialogBorder),
            relleno = Color.valueOf(paleta.dialogBg),
            placa = Color.valueOf(paleta.buttonFill),
            placaLabio = Color.valueOf(paleta.buttonShadow),
            placaBrillo = Color.valueOf(paleta.buttonHighlight),
            texto = Color.valueOf(paleta.dialogText),
            nombre = Color.valueOf(paleta.warmYellow),
            pista = Color.valueOf(paleta.dialogText).apply { a = 0.75f },
            flecha = Color.valueOf(paleta.coralPink),
            campoBorde = Color.valueOf(paleta.dialogBorder),
            campoRelleno = Color.valueOf(paleta.dialogText),
            campoTexto = Color.valueOf(paleta.dialogBg),
            campoAyuda = Color.valueOf(paleta.dialogBorder)
        ) else ColoresDialogo(
            contorno = Color(CONTORNO),
            filo = Color.valueOf("3a4470"),
            relleno = Color.valueOf("1f2540"),
            placa = Color(VERDE),
            placaLabio = Color(VERDE_LABIO),
            placaBrillo = Color(VERDE_BRILLO),
            texto = Color(Color.WHITE),
            nombre = Color(Color.WHITE),
            pista = Color(0.72f, 0.75f, 0.85f, 1f),
            flecha = Color.valueOf("fab45f"),
            campoBorde = Color(VERDE),
            campoRelleno = Color.valueOf("fbfaf4"),
            campoTexto = Color(TEXTO_OSCURO),
            campoAyuda = Color(0.55f, 0.57f, 0.62f, 1f)
        )

    // ── Piezas del cuadro de diálogo ──────────────────────────────────

    /** Caja con contorno oscuro y filo claro. */
    fun panelDialogo(c: ColoresDialogo): NinePatchDrawable = cache.getOrPut("dialogo|${c.contorno}|${c.filo}|${c.relleno}") {
        val r = 14
        val lado = r * 2 + 8
        val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        redondeado(pm, 0, 0, lado, lado, r, c.contorno)
        redondeado(pm, 3, 3, lado - 6, lado - 6, r - 3, c.filo)
        redondeado(pm, 5, 5, lado - 10, lado - 10, r - 5, c.relleno)
        NinePatchDrawable(NinePatch(textura(pm), r, r, r, r))
    }

    /** Placa con relieve (la del nombre de quien habla). */
    fun placa(c: ColoresDialogo): NinePatchDrawable =
        cache.getOrPut("placa|${c.contorno}|${c.placa}|${c.placaLabio}|${c.placaBrillo}") {
            val r = 12
            val lado = r * 2 + 8
            val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
            pm.blending = Pixmap.Blending.None
            redondeado(pm, 0, 0, lado, lado, r, c.contorno)
            redondeado(pm, 3, 3, lado - 6, lado - 6, r - 3, c.placaLabio)          // labio inferior
            redondeado(pm, 3, 3, lado - 6, lado - 6 - 6, r - 3, c.placa)           // cara
            pm.setColor(c.placaBrillo)
            pm.fillRectangle(r, 5, lado - r * 2, 3)                                // brillo
            NinePatchDrawable(NinePatch(textura(pm), r, r, r, r)).apply {
                leftWidth = 14f; rightWidth = 14f; topHeight = 8f; bottomHeight = 14f
            }
        }

    /** Campo de texto claro con borde de color. */
    fun campoTexto(c: ColoresDialogo): NinePatchDrawable =
        cache.getOrPut("campo|${c.contorno}|${c.campoBorde}|${c.campoRelleno}") {
            val r = 12
            val lado = r * 2 + 6
            val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
            pm.blending = Pixmap.Blending.None
            redondeado(pm, 0, 0, lado, lado, r, c.contorno)
            redondeado(pm, 3, 3, lado - 6, lado - 6, r - 3, c.campoBorde)
            redondeado(pm, 6, 6, lado - 12, lado - 12, r - 6, c.campoRelleno)
            NinePatchDrawable(NinePatch(textura(pm), r, r, r, r)).apply {
                leftWidth = 16f; rightWidth = 16f; topHeight = 10f; bottomHeight = 10f
            }
        }

    // ── Etiquetas del mapa ────────────────────────────────────────────

    /**
     * Píldora de las etiquetas del mapa: fondo azul noche translúcido y borde [borde].
     * Devuelve una copia propia escalada a unidades de mundo ([escala]): escalar el
     * 9-patch compartido deformaría las demás etiquetas. Sus esquinas miden
     * `totalHeight / 2`; dibujarla más baja que `totalHeight` la deforma.
     */
    fun pildoraMundo(borde: Color, escala: Float = 4f): NinePatch {
        val base = cache.getOrPut("pildora|$borde") {
            val r = 12
            val grosor = 3
            val lado = r * 2 + 2
            val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
            pm.blending = Pixmap.Blending.None
            redondeado(pm, 0, 0, lado, lado, r, borde)
            redondeado(pm, grosor, grosor, lado - grosor * 2, lado - grosor * 2, r - grosor, FONDO_ETIQUETA)
            NinePatchDrawable(NinePatch(textura(pm), r, r, r, r))
        }
        return NinePatch(base.patch).apply { scale(escala, escala) }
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
