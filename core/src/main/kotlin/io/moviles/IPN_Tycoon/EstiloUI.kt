package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle
import com.badlogic.gdx.scenes.scene2d.ui.Window.WindowStyle
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.kotcrab.vis.ui.widget.VisImageButton
import com.kotcrab.vis.ui.widget.VisTextButton
import com.kotcrab.vis.ui.widget.VisTextField
import ktx.scene2d.Scene2DSkin

/**
 * Botones y ventanas del estilo tycoon para todo el juego.
 *
 * Botones redondeados con contorno oscuro, brillo arriba y "labio" inferior
 * (relieve), en verde y naranja como los árboles del campus. [aplicar] cambia
 * los estilos "default" del skin de VisUI, así que todas las ventanas y los
 * textButton del juego los heredan; "naranja" queda registrado para acciones
 * secundarias o de salida. Las pantallas de menú usan [boton] con su propia fuente.
 */
object EstiloUI {

    enum class Variante { VERDE, NARANJA }

    // Mismos tonos que arbol_verde / arbol_otono (README_for_IAs/tools/generar_estilo_visual.py).
    private val VERDE        = Color.valueOf("5ca642")
    private val VERDE_BRILLO = Color.valueOf("96cd64")
    private val VERDE_LABIO  = Color.valueOf("34702e")
    private val NARANJA        = Color.valueOf("e88030")
    private val NARANJA_BRILLO = Color.valueOf("fab45f")
    private val NARANJA_LABIO  = Color.valueOf("a84c22")
    private val GRIS        = Color.valueOf("8a8f99")
    private val GRIS_BRILLO = Color.valueOf("aeb3bc")
    private val GRIS_LABIO  = Color.valueOf("5d626b")
    private val CONTORNO    = Color.valueOf("23283a")

    private val texturas = mutableListOf<Texture>()
    private val cache = HashMap<String, NinePatchDrawable>()

    /** Estilo de botón con la fuente dada (texto blanco). */
    fun boton(font: BitmapFont, variante: Variante = Variante.VERDE): TextButtonStyle {
        val (base, brillo, labio) = when (variante) {
            Variante.VERDE   -> Triple(VERDE, VERDE_BRILLO, VERDE_LABIO)
            Variante.NARANJA -> Triple(NARANJA, NARANJA_BRILLO, NARANJA_LABIO)
        }
        return TextButtonStyle().apply {
            this.font = font
            fontColor = Color.WHITE
            downFontColor = Color(0.92f, 0.92f, 0.92f, 1f)
            disabledFontColor = Color(0.85f, 0.86f, 0.88f, 1f)
            up = fondoBoton(base, brillo, labio, presionado = false)
            over = fondoBoton(base.cpy().lerp(Color.WHITE, 0.10f), brillo, labio, presionado = false)
            down = fondoBoton(base.cpy().lerp(Color.BLACK, 0.12f), base, labio, presionado = true)
            disabled = fondoBoton(GRIS, GRIS_BRILLO, GRIS_LABIO, presionado = false)
            // El texto baja un poco al presionar, como si el botón se hundiera.
            pressedOffsetY = -2f
        }
    }

    /**
     * Cambia los estilos del skin (VisUI) para que ventanas y botones del juego
     * usen el estilo tycoon. Llamar una vez tras VisUI.load().
     */
    fun aplicar(skin: Skin) {
        // Fredoka en todo el juego: texto normal, y con contorno para botones y títulos.
        val vieja = skin.getFont("default-font")
        val texto = fuente(16)
        val conContorno = fuente(16, contorno = true)
        reemplazarFuente(skin, vieja, texto)
        skin.add("default-font", texto, BitmapFont::class.java)

        // Botones: "default" verde (acción principal) y "naranja" (secundaria/salir).
        val verde = boton(conContorno, Variante.VERDE)
        skin.get(TextButtonStyle::class.java).apply {
            font = conContorno
            up = verde.up; over = verde.over; down = verde.down; disabled = verde.disabled
            checked = null; focused = null
            fontColor = verde.fontColor; downFontColor = verde.downFontColor
            overFontColor = null; disabledFontColor = verde.disabledFontColor
            pressedOffsetY = verde.pressedOffsetY
        }
        skin.add("naranja", boton(conContorno, Variante.NARANJA), TextButtonStyle::class.java)

        // Ventanas: panel azul noche con encabezado verde y esquinas redondeadas.
        listOf("default", "dialog").forEach { nombre ->
            if (skin.has(nombre, WindowStyle::class.java)) {
                skin.get(nombre, WindowStyle::class.java).apply {
                    background = fondoVentana()
                    titleFont = fuente(18, contorno = true)
                    titleFontColor = Color.WHITE
                }
            }
        }
        // La "X" de cerrar va directo sobre el encabezado verde, sin el cuadro oscuro de VisUI.
        if (skin.has("close-window", VisImageButton.VisImageButtonStyle::class.java)) {
            skin.get("close-window", VisImageButton.VisImageButtonStyle::class.java).apply {
                up = null; over = null; down = null; checked = null; focused = null
            }
        }
    }

    /**
     * Ajusta los botones de una ventana ajena (como el menú de pausa) sin editar su código.
     * Esas ventanas tiñen sus botones con `color` (verde = activo, coral = inactivo, dorado…);
     * sobre un botón verde ese tinte se ve sucio. Aquí el tinte se traduce a la variante
     * verde o naranja y el color vuelve a blanco. Se revisa cada frame porque la ventana
     * cambia el tinte al pulsar sus interruptores. "Menu principal" siempre va en naranja.
     */
    fun adaptarBotones(raiz: Group) {
        val skin = Scene2DSkin.defaultSkin
        val verde = skin.get(TextButtonStyle::class.java)
        val naranja = skin.get("naranja", TextButtonStyle::class.java)
        botonesDe(raiz).forEach { boton ->
            val texto = boton.text.toString().lowercase()
            val salir = texto.startsWith("menu principal") || texto.startsWith("menú principal")
            boton.addAction(Actions.forever(Actions.run {
                val c = boton.color
                val tenido = c.r < 0.99f || c.g < 0.99f || c.b < 0.99f
                val deseado = when {
                    salir -> naranja
                    !tenido -> boton.style
                    c.g >= c.r && c.g >= c.b -> verde          // verde: activo
                    else -> naranja                            // coral, dorado, rojo…
                }
                if (boton.style !== deseado) boton.style = deseado
                if (tenido) boton.color.set(1f, 1f, 1f, c.a)
            }))
        }
    }

    /** Todos los TextButton dentro de [g], a cualquier profundidad. */
    private fun botonesDe(g: Group, res: MutableList<TextButton> = mutableListOf()): List<TextButton> {
        for (a in g.children) {
            if (a is TextButton) res += a
            if (a is Group) botonesDe(a, res)
        }
        return res
    }

    // ── Fuente (Fredoka One, OFL: assets/fuentes/OFL-Fredoka.txt) ─────

    private val fuentes = HashMap<String, BitmapFont>()

    /**
     * Fredoka One de [tam] píxeles virtuales (las pantallas usan 800×480).
     * Se rasteriza al tamaño físico de la pantalla y se escala hacia abajo,
     * así se ve nítida en cualquier resolución. [contorno] agrega un borde
     * oscuro como el texto de los botones. Las fuentes las libera [dispose].
     */
    fun fuente(tam: Int, contorno: Boolean = false): BitmapFont =
        fuentes.getOrPut("$tam|$contorno") { nuevaFuente(tam, contorno) }

    /** Como [fuente], pero sin caché: quien la pide la libera (pantallas de menú). */
    fun nuevaFuente(tam: Int, contorno: Boolean = false): BitmapFont {
        val escala = (Gdx.graphics.height / 480f).coerceAtLeast(1f)
        val archivo = Gdx.files.internal("fuentes/FredokaOne-Regular.ttf")
        val gen = FreeTypeFontGenerator(archivo)
        val font = gen.generateFont(FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = (tam * escala).toInt()
            color = Color.WHITE
            if (contorno) {
                borderWidth = 1.6f * escala
                borderColor = CONTORNO
            }
            minFilter = Texture.TextureFilter.Linear
            magFilter = Texture.TextureFilter.Linear
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿—·←★"
        })
        gen.dispose()
        font.data.setScale(1f / escala)
        font.setUseIntegerPositions(false)
        return font
    }

    /** Cambia [vieja] por [nueva] en todos los estilos del skin que la usan. */
    private fun reemplazarFuente(skin: Skin, vieja: BitmapFont, nueva: BitmapFont) {
        for (estilo in skin.getAll(Label.LabelStyle::class.java)?.values() ?: emptyList())
            if (estilo.font == vieja) estilo.font = nueva
        for (clase in listOf(TextButtonStyle::class.java, VisTextButton.VisTextButtonStyle::class.java))
            for (estilo in skin.getAll(clase)?.values() ?: emptyList())
                if (estilo.font == vieja) estilo.font = nueva
        for (clase in listOf(TextField.TextFieldStyle::class.java, VisTextField.VisTextFieldStyle::class.java))
            for (estilo in skin.getAll(clase)?.values() ?: emptyList()) {
                if (estilo.font == vieja) estilo.font = nueva
                if (estilo.messageFont == vieja) estilo.messageFont = nueva
            }
        for (estilo in skin.getAll(WindowStyle::class.java)?.values() ?: emptyList())
            if (estilo.titleFont == vieja) estilo.titleFont = nueva
    }

    // ── Tarjetas e íconos para el contenido de las ventanas ───────────

    private val iconos = HashMap<String, Texture>()

    /** Ícono blanco de assets/ui (se tiñe con el color de la imagen). */
    fun icono(nombre: String): Texture = iconos.getOrPut(nombre) {
        Texture(Gdx.files.internal("ui/$nombre.png"), true).apply {
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }
    }

    /** Recuadro interior de las ventanas: azul un poco más claro con borde suave. */
    fun tarjeta(): NinePatchDrawable = cache.getOrPut("tarjeta") {
        val lado = 10 * 2 + 4
        val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        redondeado(pm, 0, 0, lado, lado, 10, Color.valueOf("3a4470"))
        redondeado(pm, 2, 2, lado - 4, lado - 4, 8, Color.valueOf("2a3256"))
        NinePatchDrawable(NinePatch(textura(pm), 10, 10, 10, 10)).apply {
            leftWidth = 12f; rightWidth = 12f; topHeight = 8f; bottomHeight = 8f
        }
    }

    // ── Piezas del cuadro de diálogo ──────────────────────────────────

    /** Caja azul noche con contorno oscuro y filo claro, como el cuerpo de las ventanas. */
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
    fun placa(): NinePatchDrawable = fondoBoton(VERDE, VERDE_BRILLO, VERDE_LABIO, presionado = false)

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

    // ── Generación de 9-patches ───────────────────────────────────────

    private const val RADIO = 12
    private const val LABIO = 6

    private fun fondoBoton(base: Color, brillo: Color, labio: Color, presionado: Boolean): NinePatchDrawable =
        cache.getOrPut("b|$base|$brillo|$labio|$presionado") {
            val lado = RADIO * 2 + 8
            val pm = Pixmap(lado, lado, Pixmap.Format.RGBA8888)
            pm.blending = Pixmap.Blending.None
            // Contorno oscuro
            redondeado(pm, 0, 0, lado, lado, RADIO, CONTORNO)
            // Labio inferior (relieve); al presionar casi desaparece
            val labioAlto = if (presionado) 2 else LABIO
            redondeado(pm, 3, 3, lado - 6, lado - 6, RADIO - 3, labio)
            // Cara del botón
            redondeado(pm, 3, 3, lado - 6, lado - 6 - labioAlto, RADIO - 3, base)
            // Brillo en la parte superior
            pm.setColor(brillo)
            pm.fillRectangle(RADIO, 5, lado - RADIO * 2, 3)
            val tex = textura(pm)
            NinePatchDrawable(NinePatch(tex, RADIO, RADIO, RADIO, RADIO)).apply {
                // Margen interior para el texto (el labio cuenta en la parte de abajo)
                leftWidth = 14f; rightWidth = 14f; topHeight = 8f; bottomHeight = 8f + labioAlto
            }
        }

    private const val ENCABEZADO = 34

    private fun fondoVentana(): NinePatchDrawable = cache.getOrPut("ventana") {
        val ancho = RADIO * 2 + 8
        val alto = ENCABEZADO + RADIO + 8
        val pm = Pixmap(ancho, alto, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        redondeado(pm, 0, 0, ancho, alto, RADIO, CONTORNO)
        // Encabezado verde (la franja del título) y cuerpo azul noche
        redondeado(pm, 3, 3, ancho - 6, alto - 6, RADIO - 3, Color.valueOf("1f2540"))
        redondeado(pm, 3, 3, ancho - 6, ENCABEZADO, RADIO - 3, VERDE)
        pm.setColor(VERDE)
        pm.fillRectangle(3, RADIO, ancho - 6, ENCABEZADO - RADIO)
        pm.setColor(VERDE_LABIO)
        pm.fillRectangle(3, ENCABEZADO, ancho - 6, 3)
        pm.setColor(VERDE_BRILLO)
        pm.fillRectangle(RADIO, 5, ancho - RADIO * 2, 2)
        val tex = textura(pm)
        // top = alto del encabezado: Window dibuja el título en ese margen.
        NinePatchDrawable(NinePatch(tex, RADIO, RADIO, ENCABEZADO + 3, RADIO))
    }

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
