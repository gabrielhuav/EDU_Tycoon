package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextField
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import io.moviles.IPN_Tycoon.theme.ThemeManager
import ktx.scene2d.Scene2DSkin

/**
 * Cuadro de diálogo de los personajes (tutorial e introducción): caja azul noche,
 * placa verde con el nombre de quien habla, texto en Fredoka y un indicador
 * naranja cuando se puede avanzar. Con el tema Atardecer Guinda toma los colores
 * de su paleta ([aplicarTemaActual]).
 */
class DialogoActor(
    private val textureManager: (String) -> TextureRegion
) : Group() {

    private val labelTexto: Label
    private val labelNombre: Label
    private val placaNombre: Table
    private val labelPromptInput: Label // Etiqueta superior para guiar el input
    private val imagenPersonaje = Image()
    private val caja: Image
    private val indicador: Table
    private val labelPista: Label
    private val flecha: Image
    private val inputNombre: TextField
    private val overlayOscuro: Image // Para oscurecer el fondo al escribir

    var alTerminarNombre: ((String) -> Unit)? = null
    var alTerminarEscuela: ((String) -> Unit)? = null
    val variables = mutableMapOf<String, String>()

    private var listaDialogos = listOf<Dialogo>()
    private var indiceActual = 0
    private var textoCompleto = ""
    private var caracteresVisibles = 0
    private var tiempoAcumulado = 0f
    private val velocidadTexto = 0.03f

    private val whiteRegion: TextureRegion by lazy {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        val texture = Texture(pixmap)
        pixmap.dispose()
        TextureRegion(texture)
    }

    init {
        val c = coloresDelTema()

        // --- OVERLAY ---
        overlayOscuro = Image(TextureRegionDrawable(whiteRegion)).apply {
            color = Color(0f, 0f, 0f, 0.6f)
            isVisible = false
            setFillParent(true)
        }

        // --- CAJA, PLACA Y TEXTO ---
        caja = Image(EstiloUI.panelDialogo(c))

        labelNombre = Label("", Label.LabelStyle(EstiloUI.fuente(17, contorno = true), c.nombre))
        placaNombre = Table().apply {
            background = EstiloUI.placa(c)
            add(labelNombre).pad(0f, 6f, 0f, 6f)
        }

        labelTexto = Label("", Label.LabelStyle(EstiloUI.fuente(17), c.texto)).apply {
            wrap = true
            setAlignment(Align.topLeft)
        }

        // "Toca para continuar ▸" en naranja, con un pequeño rebote
        labelPista = Label("Toca para continuar", Label.LabelStyle(EstiloUI.fuente(12), c.pista))
        flecha = Image(EstiloUI.icono("ic_play")).apply {
            color = c.flecha
            setScaling(Scaling.fit)
        }
        indicador = Table().apply {
            add(labelPista).padRight(6f)
            add(flecha).size(14f)
            pack()
            isVisible = false
        }

        labelPromptInput = Label("", Label.LabelStyle(EstiloUI.fuente(24, contorno = true), c.nombre)).apply {
            setAlignment(Align.center)
            isVisible = false
        }

        inputNombre = TextField("", Scene2DSkin.defaultSkin).apply {
            isVisible = false
            setSize(440f, 64f)
            setAlignment(Align.center)
            messageText = "Escribe aquí..."
            style = estiloCampo(style, c)

            addListener(object : com.badlogic.gdx.scenes.scene2d.InputListener() {
                override fun keyDown(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, keycode: Int): Boolean {
                    if (keycode == com.badlogic.gdx.Input.Keys.ENTER) {
                        avanzar()
                        return true
                    }
                    return false
                }
            })
        }

        imagenPersonaje.setSize(280f, 280f)

        // --- HIERARCHY ---
        addActor(overlayOscuro)
        addActor(imagenPersonaje)
        addActor(caja)
        addActor(placaNombre)
        addActor(labelTexto)
        addActor(indicador)
        addActor(inputNombre)
        addActor(labelPromptInput)

        this.isVisible = false

        // --- INTERACTION ---
        addListener(object : com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
            override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                if (isVisible) {
                    avanzar()
                    event?.handle()
                }
            }
        })
    }

    private fun coloresDelTema() = EstiloUI.coloresDialogo(ThemeManager.isAtardecerGuinda, ThemeManager.palette)

    private fun estiloCampo(base: TextField.TextFieldStyle, c: EstiloUI.ColoresDialogo) =
        TextField.TextFieldStyle(base).apply {
            font = EstiloUI.fuente(22)
            messageFont = EstiloUI.fuente(22)
            fontColor = c.campoTexto
            focusedFontColor = c.campoTexto
            messageFontColor = c.campoAyuda
            background = EstiloUI.campoTexto(c)
            focusedBackground = EstiloUI.campoTexto(c)
            cursor = Scene2DSkin.defaultSkin.newDrawable("white", c.campoBorde).apply { minWidth = 3f }
        }

    override fun sizeChanged() {
        super.sizeChanged()
        actualizarPosicionesLayout()
    }

    private fun actualizarPosicionesLayout() {
        val currentW = if (width > 0f) width else (stage?.width ?: 800f)
        val currentH = if (height > 0f) height else (stage?.height ?: 480f)
        val offsetX = ((currentW - 800f) / 2f).coerceAtLeast(0f)

        overlayOscuro.setBounds(0f, 0f, currentW, currentH)
        caja.setBounds(offsetX + 20f, 16f, 760f, 150f)
        placaNombre.pack()
        placaNombre.setPosition(offsetX + 40f, 16f + 150f - placaNombre.height * 0.5f)
        labelTexto.setBounds(offsetX + 44f, 40f, 712f, 98f)
        indicador.setPosition(offsetX + 780f - 20f - indicador.width, 26f)
        imagenPersonaje.setPosition(offsetX + 500f, 170f)

        if (inputNombre.isVisible) {
            val centroX = currentW / 2f
            val posYInput = 320f
            labelPromptInput.pack()
            labelPromptInput.setPosition(centroX - labelPromptInput.width / 2f, posYInput + 84f)
            inputNombre.setPosition(centroX - inputNombre.width / 2f, posYInput)
        }
    }

    fun mostrarConversacion(dialogos: List<Dialogo>) {
        this.listaDialogos = dialogos
        this.indiceActual = 0
        this.isVisible = true
        aplicarTemaActual()
        actualizarPosicionesLayout()
        actualizarContenido()
    }

    /** El nombre del jugador puede activar Atardecer Guinda a mitad de la introducción. */
    fun aplicarTemaActual() {
        val c = coloresDelTema()
        caja.drawable = EstiloUI.panelDialogo(c)
        placaNombre.background = EstiloUI.placa(c)
        labelNombre.style = Label.LabelStyle(labelNombre.style.font, c.nombre)
        labelTexto.style = Label.LabelStyle(labelTexto.style.font, c.texto)
        labelPromptInput.style = Label.LabelStyle(labelPromptInput.style.font, c.nombre)
        labelPista.style = Label.LabelStyle(labelPista.style.font, c.pista)
        flecha.color = c.flecha
        inputNombre.style = estiloCampo(inputNombre.style, c)
    }

    private fun actualizarContenido() {
        if (indiceActual >= listaDialogos.size) return
        val actual = listaDialogos[indiceActual]

        actual.alMostrar?.invoke()

        try {
            val region = textureManager(actual.spritePath)
            imagenPersonaje.drawable = TextureRegionDrawable(region)
        } catch (e: Exception) {}

        labelNombre.setText(actual.nombre)
        actualizarPosicionesLayout() // la placa cambia de ancho con el nombre

        var textoFinal = actual.texto
        variables.forEach { (clave, valor) -> textoFinal = textoFinal.replace("{$clave}", valor) }

        textoCompleto = textoFinal
        caracteresVisibles = 0
        tiempoAcumulado = 0f
        labelTexto.setText("")
        mostrarIndicador(false)

        if (actual.tipo == TipoDialogo.INPUT) {
            prepararInput(textoFinal)
        } else {
            ocultarInput()
        }
    }

    /** El indicador aparece (con rebote) cuando ya se mostró todo el texto. */
    private fun mostrarIndicador(visible: Boolean) {
        if (indicador.isVisible == visible) return
        indicador.isVisible = visible
        indicador.clearActions()
        if (visible) {
            val y = indicador.y
            indicador.addAction(Actions.forever(Actions.sequence(
                Actions.moveTo(indicador.x, y + 3f, 0.35f),
                Actions.moveTo(indicador.x, y, 0.35f)
            )))
        }
    }

    private fun prepararInput(pregunta: String) {
        overlayOscuro.isVisible = true
        inputNombre.isVisible = true
        labelPromptInput.isVisible = true
        inputNombre.text = ""

        // Texto guía basado en lo que se pregunta
        labelPromptInput.setText(pregunta)
        actualizarPosicionesLayout()

        stage?.keyboardFocus = inputNombre
        Gdx.input.setOnscreenKeyboardVisible(true)
    }

    private fun ocultarInput() {
        overlayOscuro.isVisible = false
        inputNombre.isVisible = false
        labelPromptInput.isVisible = false
        // Ocultar teclado físicamente en Android
        Gdx.input.setOnscreenKeyboardVisible(false)
    }

    override fun act(delta: Float) {
        super.act(delta)
        if (!isVisible) return

        if (caracteresVisibles < textoCompleto.length) {
            tiempoAcumulado += delta
            if (tiempoAcumulado >= velocidadTexto) {
                caracteresVisibles++
                labelTexto.setText(textoCompleto.substring(0, caracteresVisibles))
                tiempoAcumulado = 0f
            }
        } else if (!inputNombre.isVisible) {
            mostrarIndicador(true)
        }
    }

    fun avanzar() {
        if (caracteresVisibles < textoCompleto.length) {
            caracteresVisibles = textoCompleto.length
            labelTexto.setText(textoCompleto)
        } else {
            val actual = listaDialogos.getOrNull(indiceActual)
            if (actual?.tipo == TipoDialogo.INPUT) {
                if (inputNombre.text.isNotBlank()) {
                    if (indiceActual == listaDialogos.indexOfFirst { it.tipo == TipoDialogo.INPUT }) {
                        alTerminarNombre?.invoke(inputNombre.text)
                    } else {
                        alTerminarEscuela?.invoke(inputNombre.text)
                    }
                    ocultarInput()
                    stage?.keyboardFocus = null
                } else {
                    return
                }
            }

            indiceActual++
            if (indiceActual < listaDialogos.size) {
                actualizarContenido()
            } else {
                this.isVisible = false
                // Asegurar que se oculte el teclado al cerrar el diálogo
                Gdx.input.setOnscreenKeyboardVisible(false)
            }
        }
    }

    fun retroceder(): Boolean {
        if (indiceActual > 0) {
            indiceActual--
            actualizarContenido()
            caracteresVisibles = textoCompleto.length
            labelTexto.setText(textoCompleto)
            return true
        }
        return false
    }

    fun dispose() {
        try { whiteRegion.texture.dispose() } catch (_: Exception) {}
    }
}
