package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.input.GestureDetector
import com.badlogic.gdx.input.GestureDetector.GestureAdapter
import com.badlogic.gdx.maps.objects.PointMapObject
import com.badlogic.gdx.maps.objects.RectangleMapObject
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.maps.tiled.TmxMapLoader
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.AudioManager
import io.moviles.IPN_Tycoon.engine.BuildingIncomeManager
import io.moviles.IPN_Tycoon.engine.CycleTimeController
import io.moviles.IPN_Tycoon.engine.DecisionEngine
import io.moviles.IPN_Tycoon.engine.DecisionEvent
import io.moviles.IPN_Tycoon.engine.EconomyEngine
import io.moviles.IPN_Tycoon.engine.EstudiantesEngine
import io.moviles.IPN_Tycoon.engine.EventEngine
import io.moviles.IPN_Tycoon.engine.EventoEfecto
import io.moviles.IPN_Tycoon.engine.GameCycleEngine
import io.moviles.IPN_Tycoon.engine.GameEvent
import io.moviles.IPN_Tycoon.engine.FantasmasEncimados
import io.moviles.IPN_Tycoon.engine.GestorCuadrillas
import io.moviles.IPN_Tycoon.engine.GestorObras
import io.moviles.IPN_Tycoon.engine.HudMetricsHelper
import io.moviles.IPN_Tycoon.engine.TiemposDeObra
import io.moviles.IPN_Tycoon.engine.Trabajo
import io.moviles.IPN_Tycoon.engine.VistaMapa
import io.moviles.IPN_Tycoon.engine.OpcionDecision
import io.moviles.IPN_Tycoon.engine.ProgressiveMoneyCounter
import io.moviles.IPN_Tycoon.engine.VelocidadCiclo
import io.moviles.IPN_Tycoon.engine.CicloDiaNoche
import io.moviles.IPN_Tycoon.engine.RegistroDia
import io.moviles.IPN_Tycoon.engine.Resultado
import io.moviles.IPN_Tycoon.engine.RivalEngine
import io.moviles.IPN_Tycoon.rival.MercadoAlumnos
import io.moviles.IPN_Tycoon.rival.RivalAccion
import io.moviles.IPN_Tycoon.rival.RivalAgent
import io.moviles.IPN_Tycoon.rival.RivalState
import io.moviles.IPN_Tycoon.map.MapCameraController
import io.moviles.IPN_Tycoon.map.OptimizedCampusRenderer
import io.moviles.IPN_Tycoon.theme.ThemeManager
import io.moviles.IPN_Tycoon.theme.ViceThemeUi
import io.moviles.IPN_Tycoon.ui.CoinCollectionAnimator
import io.moviles.IPN_Tycoon.ui.MoneyInfoWindow
import io.moviles.IPN_Tycoon.ui.ReputationInfoWindow
import io.moviles.IPN_Tycoon.ui.StudentsInfoWindow
import io.moviles.IPN_Tycoon.ui.TopHudBar
import ktx.actors.onChange
import ktx.app.clearScreen
import ktx.assets.toInternalFile
import ktx.scene2d.*

class GameScreen(game: Main) : BaseScreen(game) {

    // ── Motor de ciclos ───────────────────────────────────────────────
    private val cycleEngine       = GameCycleEngine()
    private val economyEngine     = EconomyEngine()
    private val estudiantesEngine = EstudiantesEngine()
    private val eventEngine       = EventEngine { evento -> showEventToast(evento) }
    private val decisionEngine    = DecisionEngine { evento -> mostrarDecision(evento) }
    private var decisionWindow: DecisionEventWindow? = null
    private val rivalEngine       = RivalEngine(
        RivalAgent(),
        onAccion    = { accion -> onRivalAccion(accion) },
        // El contador del motor no se reinicia entre partidas; ciclosJugados si.
        cicloActual = { GameState.ciclosJugados },
        onFinPartida = { resultado -> mostrarFinPartida(resultado) }
    )
    private var cycleTimer        = 0f

    // ── Guardado automático (cada ciclo, al pausar y al salir) ───────
    private val autoGuardado = AutoGuardado(game.saveManager) { ok ->
        if (!ok) Gdx.app.error("AUTOSAVE", "No se pudo guardar automáticamente")
    }
    private val cycleDuration     = 30f
    private val cycleTimeController = CycleTimeController(cycleDuration)

    // ── Ajustes de Optimización ──────────────────────────────────────
    private val maxZoomForLabels = 5.2f

    init {
        cycleEngine.addListener(economyEngine)
        cycleEngine.addListener(estudiantesEngine)
        cycleEngine.addListener(eventEngine)
        cycleEngine.addListener(decisionEngine)
        cycleEngine.addListener(rivalEngine)
    }

    // ── Mapa ──────────────────────────────────────────────────────────
    private val map: TiledMap? by lazy {
        try {
            TmxMapLoader().load("Mapa/Mapa_General.tmx")
        } catch (e: Exception) {
            Gdx.app.error("MAP_ERROR", "Error cargando mapa: ${e.message}")
            null
        }
    }
    private val worldBatch: SpriteBatch by lazy {
        // Buffer amplio de 4096 sprites para minimizar flushes de OpenGL en zoom out
        SpriteBatch(4096)
    }
    private val campusRenderer: OptimizedCampusRenderer? by lazy {
        map?.let { OptimizedCampusRenderer(it, puntosAPropiedad) }
    }

    // ── Cámara y controlador fluido (1:1 pan + inercia independiente de FPS) ──
    private val cameraController = MapCameraController()
    private val camera = OrthographicCamera().apply {
        setToOrtho(false, 800f, 480f)
        zoom = cameraController.zoom
        position.set(cameraController.x, cameraController.y, 0f)
    }
    /** Para la transparencia de los fantasmas, un edificio en obra cuenta como comprado. */
    private val estaComprado: (String) -> Boolean = {
        PropiedadRepository.getPropiedad(it)?.comprada == true || GestorCuadrillas.estaActivo(it)
    }
    private val distanciaALaCamara: (String) -> Float = { id ->
        val entry = renderEntries.firstOrNull { it.propiedad.id == id }
        if (entry == null) Float.MAX_VALUE / 4f
        else Vector2.dst(camera.position.x, camera.position.y, entry.bWorldX, entry.bWorldY + entry.propiedad.renderH / 2f)
    }

    // ── OPTIMIZACIÓN: Screen-space rect para culling 2D barato ────────
    // Reusable para no generar GC cada frame
    private val screenRect = Rectangle()
    private val tempBubblePos = Vector2()

    /**
     * Actualiza screenRect con los límites del mundo visibles en pantalla.
     * Mucho más rápido que frustum.boundsInFrustum para sprites 2D isométricos.
     * Se llama una vez por frame en actualizarCamara().
     */
    private fun updateScreenRect() {
        val halfW = camera.viewportWidth  * camera.zoom * 0.5f
        val halfH = camera.viewportHeight * camera.zoom * 0.5f

        val margin = when {
            camera.zoom > 6f -> 60f
            camera.zoom > 4f -> 100f
            else             -> 140f
        } * camera.zoom

        screenRect.set(
            camera.position.x - halfW - margin,
            camera.position.y - halfH - margin,
            (halfW + margin) * 2f,
            (halfH + margin) * 2f
        )
    }

    /** Culling 2D: más rápido que frustum 3D para sprites isométricos */
    private fun isVisible(worldX: Float, worldY: Float, w: Float, h: Float): Boolean {
        return screenRect.overlaps(
            // Reutilizar un Rectangle temporal para evitar allocations
            tempRect.also { it.set(worldX - w * 0.5f, worldY - h * 0.5f, w, h) }
        )
    }
    private val tempRect = Rectangle()

    // ── Caché de texturas de edificios ────────────────────────────────
    private val buildingTextureCache = mutableMapOf<String, Texture?>()

    // OPTIMIZACIÓN: Pre-resolvemos la textura en BuildingRenderInfo para
    // no llamar a getBuildingTexture() cada frame (evita hashmap lookup + lambda)
    private fun getBuildingTexture(propiedad: Propiedad, nivel: Int = propiedad.nivel): Texture? {
        val prefix = propiedad.texturePrefix ?: return null
        // Un edificio sin comprar usa el dibujo de nivel 1 para mostrarse como fantasma
        val key    = "${prefix}lvl${nivel.coerceAtLeast(1)}"
        // getOrPut con valor ya computado evita la lambda en cache hit
        val cached = buildingTextureCache[key]
        if (cached != null) return cached
        val file = "Mapa/Edificios/$key.png".toInternalFile()
        val tex = if (file.exists()) {
            // Mipmaps habilitados para nitidez y alto rendimiento de caché GPU al hacer zoom out
            Texture(file, true).apply {
                setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
            }
        } else null
        if (tex == null) Gdx.app.error("TEXTURE", "No encontrado: $key.png")
        buildingTextureCache[key] = tex
        return tex
    }

    private val worldFont: BitmapFont by lazy {
        val skinFont = Scene2DSkin.defaultSkin.getFont("default-font")
        skinFont.data.setScale(1.0f)
        val fontData = com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData(
            skinFont.data.fontFile,
            skinFont.data.flipped
        )
        BitmapFont(fontData, skinFont.regions, false).apply {
            data.setScale(4.5f)
        }
    }

    private val labelBgTexture: Texture by lazy {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color(0f, 0f, 0f, 0.6f))
        pixmap.fill()
        val tex = Texture(pixmap)
        pixmap.dispose()
        tex.apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
    }

    // ── Obras: construcción por bloques ───────────────────────────────
    private val obraRenderer = ObraRenderer()

    // ── Diálogo ───────────────────────────────────────────────────────
    private var dialogoActor: DialogoActor? = null
    private var currentInfoWindow: VisWindow? = null
    private var botonObras: TextButton? = null
    /** Obras sin dibujo propio, para no reintentar su animación en cada cuadro. */
    private val sinAnimacion = mutableSetOf<String>()
    private var momentoDePausa = 0L
    private val backgroundTexture: Texture by lazy {
        Texture("background.png".toInternalFile()).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }
    private var backgroundImage: Image? = null

    // ── Icono Menú ────────────────────────────────────────────────────
    private val menuIconTexture: Texture by lazy {
        Texture("menuicon.png".toInternalFile()).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }

    // ── HUD ───────────────────────────────────────────────────────────
    private var topHudBar:          TopHudBar? = null
    private var activeHudWindow:    VisWindow? = null
    private val moneyCounter        = ProgressiveMoneyCounter(GameState.dinero)
    private var toastLine1:         Label? = null
    private var toastLine2:         Label? = null
    private var toastTable:         Table? = null
    private var eventTituloLabel:   Label? = null
    private var eventEfectoLabel:   Label? = null
    private var eventTable:         Table? = null
    private var rivalShareLabel:  Label? = null
    private var lastCuota:        Int = -1
    private var cachedCuota:      Int = 50
    private var lastRivalActivo:  Boolean? = null
    private var rivalToastLabel:  Label? = null
    private var rivalToastTable:  Table? = null
    private val rivalTexCache     = HashMap<String, Pair<Int, Texture?>>()

    // ── Ciclo día/noche ───────────────────────────────────────────────
    private val cicloDiaNoche = CicloDiaNoche(ciclosPorDia = 4)
    private val registroDia   = RegistroDia()
    private var relojLabel:   Label? = null
    private var lucesButton:  TextButton? = null
    private var pixelBlancoTex: Texture? = null
    private var brilloTex:      Texture? = null
    private val colorNoche = Color(0.04f, 0.06f, 0.22f, 1f)
    private val colorRelojNoche = Color(0.7f, 0.8f, 1f, 1f)

    /** Estrellas en posiciones relativas de la pantalla (x, y en 0..1) y fase de parpadeo. */
    private val estrellas: List<Triple<Float, Float, Float>> = kotlin.random.Random(7).let { rnd ->
        List(160) { Triple(rnd.nextFloat(), rnd.nextFloat(), rnd.nextFloat() * 6.28f) }
    }
    private var tiempoCielo = 0f

    /** Nube del cielo: textura, altura (0..1 de la pantalla), inicio, velocidad y tamaño. */
    private class NubeCielo(val archivo: String, val y: Float, val x0: Float, val velocidad: Float, val escala: Float)
    private val nubesCielo = listOf(
        NubeCielo("nube_3.png", 0.86f, 0.05f, 0.010f, 1.10f),
        NubeCielo("nube_1.png", 0.70f, 0.55f, 0.014f, 0.90f),
        NubeCielo("nube_2.png", 0.55f, 0.25f, 0.018f, 0.70f),
        NubeCielo("nube_1.png", 0.38f, 0.90f, 0.012f, 1.00f),
        NubeCielo("nube_3.png", 0.20f, 0.40f, 0.009f, 1.20f),
        NubeCielo("nube_2.png", 0.08f, 0.75f, 0.016f, 0.80f)
    )
    private val cieloTexturas = mutableMapOf<String, Texture>()
    private val colorNube = Color()
    private val ARCHIVOS_ESTRELLA = listOf("estrella_1.png", "estrella_2.png", "estrella_3.png", "estrella_3.png")

    private fun texturaCielo(archivo: String): Texture =
        cieloTexturas.getOrPut(archivo) {
            Texture("Cielo/$archivo".toInternalFile()).apply {
                setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
            }
        }

    // ── Estado ────────────────────────────────────────────────────────
    var modoCarga: Boolean = false
    private var tutorialHighlightPos: Vector3? = null
    private var tutorialTimer = 0f
    private val highlightTexture: Texture by lazy {
        val pixmap = Pixmap(64, 64, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color(1f, 1f, 1f, 1f))
        pixmap.fillCircle(32, 32, 30)
        Texture(pixmap).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
    }

    // ── Burbujas interactivas de ingresos (Tycoon) ────────────────────
    private var bubbleAnimTimer = 0f
    private val bubbleTexture: Texture by lazy {
        try {
            val file = "bubble_coin.png".toInternalFile()
            if (file.exists()) {
                Texture(file).apply {
                    setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                }
            } else {
                crearTexturaBurbujaFallback()
            }
        } catch (_: Exception) {
            crearTexturaBurbujaFallback()
        }
    }

    private fun crearTexturaBurbujaFallback(): Texture {
        val pixmap = Pixmap(128, 128, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color(0.85f, 0.7f, 0.1f, 1f))
        pixmap.fillCircle(64, 64, 60)
        pixmap.setColor(Color(1f, 0.85f, 0f, 1f))
        pixmap.fillCircle(64, 64, 52)
        val tex = Texture(pixmap)
        pixmap.dispose()
        return tex.apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
    }

    private val coinAnimator: CoinCollectionAnimator by lazy {
        CoinCollectionAnimator(bubbleTexture)
    }
    private val bubbleLabelLayout = GlyphLayout()

    // ── OPTIMIZACIÓN: Datos de renderizado pre-calculados ─────────────
    /**
     * Combina edificio + etiqueta en un solo objeto para:
     * 1. Iterar la lista UNA sola vez (antes eran 3 pasadas separadas)
     * 2. Evitar búsquedas repetidas por propiedad
     * 3. Almacenar la textura resuelta para no hacer hashmap lookup cada frame
     */
    private data class RenderEntry(
        val propiedad:   Propiedad,
        // Coordenadas del Edificio (Building)
        val bWorldX:     Float,
        val bWorldY:     Float,
        val bDrawX:      Float,   // bWorldX - renderW/2
        // Coordenadas de la Etiqueta (Label)
        val lWorldX:     Float,
        val lWorldY:     Float,
        val nameLayout:  GlyphLayout?,
        val nameBgW:     Float,
        val nameBgH:     Float,
        // Posición del texto centrado
        val nameTextX:   Float,
        val nameTextY:   Float,
        // Textura resuelta (se invalida al subir de nivel)
        var cachedTex:   Texture?
    )
    private val renderEntries = mutableListOf<RenderEntry>()

    // OPTIMIZACIÓN: Acumuladores pre-calculados para HUD — solo se recalculan
    // cuando cambia el estado de una propiedad, no en cada frame
    private var cachedTotalAlumnos:   Int = 0
    private var cachedTotalMaxLevel:  Int = 0
    private var cachedCurrentLevel:   Int = 0
    private var hudDirty = true   // Marca que hay que recalcular los acumuladores

    // ── Mapa auxiliar punto → propiedad ───────────────────────────────
    private val puntosAPropiedad = mapOf(
        "escom"          to "escom_hitbox",
        "escom_hitbox"   to "escom_hitbox",
        "ESCOM"          to "escom_hitbox",
        "Computacion"    to "escom_hitbox",
        "computacion"    to "escom_hitbox",
        "Direccion"      to "Direccion",
        "direccion"      to "Direccion",
        "Mac_and_cheese" to "Mac_and_cheese",
        "cafeteria"      to "cafeteria",
        "Cafeteria"      to "cafeteria",
        "auditorio"      to "auditorio",
        "Auditorio"      to "auditorio",
        "Arquitectura"   to "Arquitectura",
        "arquitectura"   to "Arquitectura",
        "Biologicas"     to "Biologicas",
        "biologicas"     to "Biologicas",
        "Bioquimica"     to "Bioquimica",
        "bioquimica"     to "Bioquimica",
        "Matematicas"    to "Matematicas",
        "matematicas"    to "Matematicas",
        "Edificio1"      to "Edificio1",
        "edificio1"      to "Edificio1",
        "Edificio2"      to "Edificio2",
        "edificio2"      to "Edificio2",
        "Museo"          to "Museo",
        "museo"          to "Museo",
        "Turismo"        to "Turismo",
        "turismo"        to "Turismo",
        "Palapas"        to "palapas",
        "palapas"        to "palapas"
    )

    // ─────────────────────────────────────────────────────────────────
    override fun show() {
        super.show()
        io.moviles.IPN_Tycoon.engine.AudioManager.iniciarMusicaAmbiental()
        val skin   = Scene2DSkin.defaultSkin
        val fuente = skin.getFont("default-font")

        buildingTextureCache.clear()

        if (dialogoActor == null) {
            dialogoActor = DialogoActor(fuente) { path ->
                TextureRegion(Texture(path.toInternalFile()))
            }
        }

        if (backgroundImage == null) {
            backgroundImage = Image(backgroundTexture).apply {
                setScaling(Scaling.fill)
                setAlign(Align.center)
            }
            backgroundImage?.setFillParent(true)
        }
        backgroundImage?.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(
            if (ThemeManager.isViceCity) ViceThemeUi.getViceGradientTexture() else backgroundTexture
        )

        stage.clear()

        stage.addListener(object : InputListener() {
            override fun keyDown(event: InputEvent?, keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    if (!modoCarga && dialogoActor?.isVisible == true) {
                        if (!(dialogoActor?.retroceder() ?: false)) game.setScreen<SeleccionPartida>()
                        return true
                    } else if (modoCarga) {
                        game.setScreen<SeleccionPartida>()
                        return true
                    }
                }
                return false
            }
        })

        if (!modoCarga) {
            backgroundImage?.let { stage.addActor(it) }
            dialogoActor?.let { actor ->
                stage.addActor(actor)
                actor.width  = stage.width
                actor.height = stage.height

                actor.alTerminarNombre = { nombre ->
                    GameState.nombreJugador = nombre
                    actor.variables["nombre"] = nombre
                    ThemeManager.aplicarSegunNombreJugador(nombre)
                    actor.aplicarTemaActual()
                    if (ThemeManager.isViceCity) {
                        backgroundImage?.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(
                            ViceThemeUi.getViceGradientTexture()
                        )
                    }
                }
                actor.alTerminarEscuela = { escuela ->
                    GameState.nombreEscuela = escuela
                    actor.variables["escuela"] = escuela
                }

                actor.mostrarConversacion(listOf(
                    Dialogo("?????",         "¡Hola! Soy el Ing. Lázaro Cárdenas.",                                       "sprite_saludando.png"),
                    Dialogo("Ing. Cárdenas", "Bienvenido a EDU-TYCOON. Aquí podrás crear tu propia institución educativa.", "sprite_apenado.png"),
                    Dialogo("Ing. Cárdenas", "¿Y por qué no? Llegar a construir un ¡¡IMPERIO EDUCATIVO!!",                 "sprite_explicando.png"),
                    Dialogo("Ing. Cárdenas", "Pero antes que nada, empecemos por lo básico....",                           "sprite_serio.png"),
                    Dialogo("Ing. Cárdenas", "¿Cuál es tu nombre?",                                                        "sprite_hablando.png", TipoDialogo.INPUT),
                    Dialogo("Ing. Cárdenas", "¡Un gusto conocerte {nombre}! Prepárate para el resto.",                     "sprite_saludando.png"),
                    Dialogo("Ing. Cárdenas", "Tener un buen nombre para tu institución lo es todo.",                       "sprite_serio.png"),
                    Dialogo("Ing. Cárdenas", "Así que dime, ¿qué nombre llevará?",                                         "sprite_hablando.png", TipoDialogo.INPUT),
                    Dialogo("Ing. Cárdenas", "¿{escuela}? Suena genial",                                                   "sprite_explicando.png")
                ))
            }

            stage.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    if (event?.isHandled == true) return
                    dialogoActor?.let { actor ->
                        if (actor.isVisible) {
                            actor.avanzar()
                        } else if (!modoCarga) {
                            modoCarga = true
                            backgroundImage?.remove()
                            stage.root.clearListeners()
                            reAgregarListenerBack()
                            configurarControlesMapa()
                            mostrarTutorial()
                        }
                    }
                }
            })
            Gdx.input.inputProcessor = stage
        } else {
            configurarControlesMapa()
        }

        Gdx.input.setCatchKey(Input.Keys.BACK, true)
    }

    private fun reAgregarListenerBack() {
        stage.addListener(object : InputListener() {
            override fun keyDown(event: InputEvent?, keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    game.setScreen<SeleccionPartida>()
                    return true
                }
                return false
            }
        })
    }

    // ── Controles ────────────────────────────────────────────────────
    private fun configurarControlesMapa() {
        lastCuota      = -1
        lastRivalActivo = null
        cycleTimer     = 0f
        cycleTimeController.reiniciar()
        hudDirty       = true
        moneyCounter.reset(GameState.dinero)
        coinAnimator.clear()

        // stage.clear() ya quitó las ventanas activas
        decisionWindow  = null
        activeHudWindow = null
        decisionEngine.reset()
        cicloDiaNoche.reiniciar()
        registroDia.reiniciar()

        // Una obra que se quedó a medias aparece terminada
        terminarObras()

        val multiplexer = InputMultiplexer()
        multiplexer.addProcessor(stage)

        val gestureDetector = GestureDetector(object : GestureAdapter() {

            override fun tap(x: Float, y: Float, count: Int, button: Int): Boolean {
                // Con una decisión abierta no se pueden abrir edificios
                if (decisionWindow != null) return true
                val m = map ?: return false
                val worldTouch = Vector3(x, y, 0f)
                camera.unproject(worldTouch)

                val tileWidth  = 64f
                val tileHeight = 32f
                val tiledX = (worldTouch.x / (tileWidth  / 2f) - worldTouch.y / (tileHeight / 2f)) / 2f * tileHeight
                val tiledY = (worldTouch.y / (tileHeight / 2f) + worldTouch.x / (tileWidth  / 2f)) / 2f * tileHeight

                // Al tocar el mapa, cerramos cualquier ficha o ventana del HUD que esté abierta.
                // Si tocamos una estructura, se abrirá la nueva abajo.
                cerrarVentanasAbiertas()

                // 1. PRIORIDAD: Comprobar si se tocó alguna burbuja de ingresos interactiva
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada && BuildingIncomeManager.tieneIngresoListo(entry.propiedad.id)) {
                        val bubblePos = calcularPosicionBurbuja(entry, tempBubblePos)
                        val touchRadius = 280f * camera.zoom.coerceAtMost(3.8f)
                        val dist = Vector2.dst(worldTouch.x, worldTouch.y, bubblePos.x, bubblePos.y)
                        if (dist <= touchRadius) {
                            val recolectado = BuildingIncomeManager.recolectar(entry.propiedad.id)
                            if (recolectado > 0L) {
                                AudioManager.reproducirSonidoDinero()
                                moneyCounter.reservarMontoEnVuelo(recolectado)
                                coinAnimator.triggerCollection(bubblePos.x, bubblePos.y, recolectado)
                                hudDirty = true
                                Gdx.app.log("TYCOON", "Recaudados \$${recolectado} en ${entry.propiedad.nombre}")
                                return true
                            }
                        }
                    }
                }

                try {
                    val logicaLayer = m.layers["Logica_Clics"] ?: return false
                    logicaLayer.objects.filterIsInstance<RectangleMapObject>().forEach { obj ->
                        if (obj.rectangle.contains(tiledX, tiledY)) {
                            val rawName   = obj.name ?: ""
                            val propId    = puntosAPropiedad[rawName] ?: rawName
                            val propiedad = PropiedadRepository.getPropiedad(propId) ?: return false
                            // Con una obra encargada se abre su detalle en lugar de la ficha
                            if (GestorCuadrillas.trabajo(propiedad.id) != null) {
                                abrirObra(propiedad.id)
                                return true
                            }
                            // La animación de cierre todavía está corriendo
                            if (GestorObras.obra(propiedad.id) != null) return true

                            val ficha = BuildingInfoWindow(propiedad) { alCambiarObras() }
                            currentInfoWindow = ficha
                            ficha.show(stage)
                            return true
                        }
                    }
                } catch (_: Exception) {}
                return false
            }

            override fun touchDown(x: Float, y: Float, pointer: Int, button: Int): Boolean {
                cameraController.onTouchDown()
                return false
            }

            override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean {
                cameraController.onPan(deltaX, deltaY, Gdx.graphics.width, Gdx.graphics.height)
                return true
            }

            override fun fling(velocityX: Float, velocityY: Float, button: Int): Boolean {
                cameraController.onFling(velocityX, velocityY, Gdx.graphics.width, Gdx.graphics.height)
                return true
            }

            override fun zoom(initialDistance: Float, distance: Float): Boolean {
                cameraController.onZoom(initialDistance, distance)
                return true
            }

            override fun pinchStop() {
                cameraController.onPinchStop()
            }
        })

        multiplexer.addProcessor(gestureDetector)
        Gdx.input.inputProcessor = multiplexer

        prepararRenderEntries()
        cameraController.viewportWidth = camera.viewportWidth
        cameraController.viewportHeight = camera.viewportHeight
        cameraController.snapTo(
            MapCameraController.DEFAULT_CENTER_X,
            MapCameraController.DEFAULT_CENTER_Y,
            MapCameraController.DEFAULT_ZOOM
        )
        setupHUD()
        sincronizarObras()
    }

    /**
     * Invalida la textura cacheada de un entry específico cuando sube de nivel.
     * Así no tenemos que regenerar toda la lista.
     */
    private fun invalidateRenderEntry(propId: String) {
        renderEntries.find { it.propiedad.id == propId }?.let { entry ->
            entry.cachedTex = getBuildingTexture(entry.propiedad)
        }
    }

    // ── Obras y cuadrillas ───────────────────────────────────────────

    /** Arranca la animación de las obras en curso que aún no la tengan y las pone al día. */
    private fun sincronizarObras() {
        GestorCuadrillas.activos.forEach { trabajo ->
            if (GestorObras.obra(trabajo.propiedadId) == null && trabajo.propiedadId !in sinAnimacion) {
                iniciarObra(trabajo)
            }
            GestorObras.obra(trabajo.propiedadId)?.sincronizar(trabajo.transcurrido, trabajo.duracion)
        }
    }

    private fun iniciarObra(trabajo: Trabajo) {
        val entry = renderEntries.find { it.propiedad.id == trabajo.propiedadId } ?: return
        val destino = getBuildingTexture(entry.propiedad, trabajo.nivelDestino)
        obraRenderer.iniciar(entry.propiedad, destino, entry.cachedTex, trabajo.nivelDestino)
        if (GestorObras.obra(trabajo.propiedadId) == null) sinAnimacion.add(trabajo.propiedadId)
    }

    /** Actualiza dibujos, avisa y guarda cuando una o varias obras quedan listas. */
    private fun anunciarTerminadas() {
        val terminadas = GestorCuadrillas.consumirTerminadas()
        if (terminadas.isEmpty()) return
        terminadas.forEach {
            invalidateRenderEntry(it.propiedadId)
            GestorObras.obra(it.propiedadId)?.finalizar()
            sinAnimacion.remove(it.propiedadId)
        }
        hudDirty = true
        AudioManager.reproducirSonidoDinero()
        showObraToast(terminadas)
        autoGuardado.guardarAhora()
    }

    private fun alCambiarObras() {
        hudDirty = true
        autoGuardado.guardarAhora()
    }

    private fun alCancelarObra(propId: String) {
        GestorObras.quitar(propId)
        obraRenderer.liberar(propId)
        sinAnimacion.remove(propId)
        alCambiarObras()
    }

    private fun abrirObra(propId: String) {
        currentInfoWindow?.remove()
        val ventana = VentanaObra(propId, ::alCambiarObras, ::alCancelarObra)
        currentInfoWindow = ventana
        stage.addActor(ventana)
    }

    private fun abrirCuadrillas() {
        if (decisionWindow != null) return
        currentInfoWindow?.remove()
        val ventana = VentanaCuadrillas(::abrirObra, ::alCambiarObras)
        currentInfoWindow = ventana
        stage.addActor(ventana)
    }

    /** Quita las animaciones; las obras siguen con las cuadrillas. */
    private fun terminarObras() {
        GestorObras.reiniciar()
        obraRenderer.limpiar()
        sinAnimacion.clear()
    }

    /** Sin encogimiento en zoom out (Entrega 3): respeta el tamaño ampliado completo. */
    private fun areaDe(entry: RenderEntry): AreaEdificio {
        val p = entry.propiedad
        return AreaEdificio(entry.bDrawX, entry.bWorldY, p.renderW, p.renderH)
    }

    /**
     * Calcula la posición en el mundo de la burbuja interactiva de recaudación
     * encima del edificio (sin asignar memoria por frame).
     */
    private fun calcularPosicionBurbuja(entry: RenderEntry, out: Vector2): Vector2 {
        val bubbleY = entry.bWorldY + entry.propiedad.renderH * 0.88f
        return out.set(entry.bWorldX, bubbleY)
    }

    /**
     * OPTIMIZACIÓN PRINCIPAL: Combina la preparación de edificios y etiquetas
     * en una sola pasada. Pre-calcula todo lo necesario para el render loop.
     * Solo se llama al cargar el mapa, no cada frame.
     */
    private fun prepararRenderEntries() {
        renderEntries.clear()

        val edificiosLayer = map?.layers?.get("Puntos_origen") ?: return
        val nombresLayer   = map?.layers?.get("Puntos_Nombres")

        // Construir mapa de posiciones de etiquetas indexado por nombre
        val nombresPorId = mutableMapOf<String, Pair<Float, Float>>()
        nombresLayer?.objects?.filterIsInstance<PointMapObject>()?.forEach { obj ->
            val rawName = obj.name ?: ""
            val propId  = puntosAPropiedad[rawName] ?: rawName
            val wx = obj.point.x + obj.point.y
            val wy = (obj.point.y - obj.point.x) * 0.5f
            nombresPorId[propId] = Pair(wx, wy)
        }

        // Una sola pasada para edificios — también une info de etiqueta si existe
        edificiosLayer.objects.filterIsInstance<PointMapObject>().forEach { obj ->
            val rawName   = obj.name ?: ""
            val propId    = puntosAPropiedad[rawName] ?: rawName
            val propiedad = PropiedadRepository.getPropiedad(propId) ?: return@forEach

            val buildingWorldX = obj.point.x + obj.point.y
            val buildingWorldY = (obj.point.y - obj.point.x) * 0.5f

            // Datos de la etiqueta flotante (si hay punto de nombre asociado)
            val (labelWorldX, labelWorldY) = nombresPorId[propId] ?: Pair(buildingWorldX, buildingWorldY)
            val texto   = "Edificio de ${propiedad.nombre}"
            val layout  = GlyphLayout(worldFont, texto)
            val padX    = 40f; val padY = 20f
            val bgW     = layout.width  + padX * 2f
            val bgH     = layout.height + padY * 2f

            renderEntries.add(RenderEntry(
                propiedad  = propiedad,
                bWorldX    = buildingWorldX,
                bWorldY    = buildingWorldY,
                bDrawX     = buildingWorldX - (propiedad.renderW / 2f),
                lWorldX    = labelWorldX,
                lWorldY    = labelWorldY,
                nameLayout = layout,
                nameBgW    = bgW,
                nameBgH    = bgH,
                nameTextX  = labelWorldX - (layout.width  / 2f),
                nameTextY  = labelWorldY + (layout.height / 2f),
                cachedTex  = getBuildingTexture(propiedad)
            ))
        }

        // Ordenar de arriba hacia abajo (atrás hacia adelante) para solapamiento isométrico correcto de edificios ampliados y fantasmas
        renderEntries.sortByDescending { it.bWorldY }

        // Precalcular acumuladores para el HUD
        recalcularHUDCache()
    }

    /** Recalcula los totales para el HUD. Se llama solo cuando cambia el estado. */
    private fun recalcularHUDCache() {
        val props = PropiedadRepository.propiedades.values
        cachedTotalAlumnos  = MercadoAlumnos.alumnosJugador()
        cachedCuota         = Math.round(MercadoAlumnos.cuotaJugador() * 100).toInt()
        cachedTotalMaxLevel = props.sumOf { it.mejoraMax }
        cachedCurrentLevel  = props.filter { it.comprada }.sumOf { it.nivel }
        hudDirty = false
    }

    // ── HUD ───────────────────────────────────────────────────────────
    private fun cerrarVentanasAbiertas() {
        currentInfoWindow?.remove()
        currentInfoWindow = null
        activeHudWindow?.remove()
        activeHudWindow = null
    }

    private fun calcularProgresoEdificios(): Int {
        if (hudDirty) recalcularHUDCache()
        return if (cachedTotalMaxLevel > 0) {
            ((cachedCurrentLevel.toFloat() / cachedTotalMaxLevel) * 100).toInt().coerceIn(0, 100)
        } else 0
    }

    private fun abrirVentanaHUD(ventana: VisWindow) {
        if (decisionWindow != null) return
        cerrarVentanasAbiertas()
        io.moviles.IPN_Tycoon.theme.ViceThemeUi.estilizarVentana(ventana)
        activeHudWindow = ventana
        stage.addActor(ventana)
        ventana.centerWindow()
    }

    private fun setupHUD() {
        val skin    = Scene2DSkin.defaultSkin
        val font    = skin.getFont("default-font")
        val isVice  = ThemeManager.isViceCity
        val p       = ThemeManager.palette
        val toastBg = skin.newDrawable(
            "white",
            if (isVice) ViceThemeUi.colorOf(p.deepViolet, 0.88f) else Color(0f, 0f, 0f, 0.72f)
        )

        toastLine1 = Label("", Label.LabelStyle(font, if (isVice) ViceThemeUi.colorOf(p.warmYellow) else Color.GREEN))
        toastLine2 = Label("", Label.LabelStyle(font, if (isVice) ViceThemeUi.colorOf(p.viceBlue) else Color.CYAN))

        val sw = stage.width
        val sh = stage.height

        toastTable = Table().apply {
            background = toastBg
            pad(8f, 16f, 8f, 16f)
            defaults().left().padBottom(2f)
            add(toastLine1).row()
            add(toastLine2)
            pack()
            color.a = 0f
            setPosition((sw - width) / 2f, sh * 0.08f)
        }
        stage.addActor(toastTable)

        eventTituloLabel = Label("", Label.LabelStyle(font, Color.WHITE))
        eventEfectoLabel = Label("", Label.LabelStyle(font, Color.WHITE))
        val eventBg = skin.newDrawable(
            "white",
            if (isVice) ViceThemeUi.colorOf(p.oceanBlack, 0.90f) else Color(0.1f, 0.05f, 0.2f, 0.85f)
        )
        eventTable = Table().apply {
            background = eventBg
            pad(10f, 18f, 10f, 18f)
            defaults().left().padBottom(3f)
            add(eventTituloLabel).row()
            add(eventEfectoLabel)
            pack()
            color.a = 0f
            setPosition((sw - width) / 2f, sh * 0.22f)
        }
        stage.addActor(eventTable)

        rivalToastLabel = Label("", Label.LabelStyle(font, Color.SALMON))
        rivalToastTable = Table().apply {
            background = skin.newDrawable("white", Color(0.25f, 0.05f, 0.05f, 0.85f))
            pad(8f, 16f, 8f, 16f)
            add(rivalToastLabel)
            pack()
            color.a = 0f
            setPosition((sw - width) / 2f, sh * 0.30f)
        }
        stage.addActor(rivalToastTable)

        topHudBar?.dispose()
        val hudBar = TopHudBar(
            skin = skin,
            onMoneyClicked = { abrirVentanaHUD(MoneyInfoWindow()) },
            onStudentsClicked = { abrirVentanaHUD(StudentsInfoWindow()) },
            onReputationClicked = {
                val progreso = calcularProgresoEdificios()
                val rep = GameState.reputacionTotal(progreso)
                abrirVentanaHUD(ReputationInfoWindow(progreso, rep))
            },
            onToggleSpeed = { cycleTimeController.alternarVelocidad() }
        )
        topHudBar = hudBar
        ViceThemeUi.aplicarAHudYMonedas(hudBar, coinAnimator, bubbleTexture)

        val hudTable = Table().apply {
            setFillParent(true)
            top()
            add(hudBar).left().pad(8f)
            rivalShareLabel = Label("", Label.LabelStyle(font, Color.SALMON)).apply { setFontScale(1.1f) }
            add(rivalShareLabel).left().expandX().padLeft(10f)

            add(scene2d.image(menuIconTexture) {
                setScaling(Scaling.fit)
                setAlign(Align.center)
                if (isVice) color = ViceThemeUi.colorOf(p.coralPink)
                addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        cerrarVentanasAbiertas()
                        PauseMenuWindow(game) {
                            // Antes de modoCarga = false: hide() ya no guardaría.
                            autoGuardado.guardarAhora()
                            modoCarga = false
                            game.setScreen<SeleccionPartida>()
                        }.show(stage)
                    }
                })
            }).right().pad(8f).size(66f)
        }
        stage.addActor(hudTable)

        val obrasBoton = TextButton("OBRAS", skin).apply { onChange { abrirCuadrillas() } }
        botonObras = obrasBoton
        stage.addActor(Table().apply {
            setFillParent(true)
            bottom().left()
            add(obrasBoton).width(150f).height(44f).pad(12f)
        })

        // ── Reloj del día y botón de luces nocturnas ──
        val relojBg = skin.newDrawable("white", Color(0f, 0f, 0f, 0.55f))
        relojLabel = Label("Día 1 · 06:00", Label.LabelStyle(font, Color.WHITE))
        lucesButton = TextButton("Encender luces", skin).apply {
            color = Color.GOLD
            isVisible = false
            onChange { intentarEncenderLuces() }
        }
        val relojTable = Table().apply {
            setFillParent(true)
            top().left()
            add(Table().apply {
                background = relojBg
                pad(6f, 10f, 6f, 10f)
                add(relojLabel).padRight(10f)
                add(lucesButton).height(32f)
            }).padTop(70f).padLeft(10f)
        }
        stage.addActor(relojTable)

        // Capa de monedas voladoras encima del HUD
        coinAnimator.attachToStage(stage)
        moneyCounter.reset(GameState.dinero)
        hudBar.setDisplayedMoney(GameState.dinero)
    }

    // ── Render ────────────────────────────────────────────────────────
    override fun render(delta: Float) {
        if (modoCarga) {
            // Color base acorde al tema activo (elimina por completo cualquier franja o fondo negro)
            if (ThemeManager.isViceCity) {
                clearScreen(0.23f, 0.08f, 0.42f, 1f)
            } else {
                clearScreen(0.37f, 0.63f, 0.19f, 1f)
            }
            actualizarCamara(delta) // También llama updateScreenRect()
            renderizarMundo(delta)
            dibujarNoche()
            actualizarCicloDeJuego(delta)
            coinAnimator.update(
                delta = delta,
                camera = camera,
                stage = stage,
                getMoneyTarget = { out ->
                    topHudBar?.getMoneyTargetStagePosition(out) ?: out.set(70f, stage.height - 28f)
                },
                onCoinLanded = { partialAmount ->
                    moneyCounter.registrarImpactoMoneda(partialAmount)
                    topHudBar?.triggerMoneyBounce()
                }
            )
            actualizarIndicadoresHUD(delta)
        } else {
            clearScreen(0f, 0f, 0f, 1f)
        }

        stage.act(delta)
        stage.draw()
    }

    private fun actualizarCamara(delta: Float) {
        cameraController.update(delta)
        camera.position.set(cameraController.x, cameraController.y, 0f)
        camera.zoom = cameraController.zoom
        camera.update()
        worldBatch.projectionMatrix = camera.combined
        // OPTIMIZACIÓN: Actualizar el rect de culling 2D una vez por frame
        updateScreenRect()
    }

    private fun renderizarMundo(delta: Float) {
        val campus = campusRenderer ?: return
        val zoom = camera.zoom
        dibujarCielo(worldBatch, delta)

        worldBatch.begin()
        try {
            worldBatch.color = Color.WHITE

            // 1. Terreno verde ampliado estilo Sims 3 (1 draw call), lotes y calles con culling espacial
            campus.renderGroundAndRoads(worldBatch, screenRect)

            // 2. Arboledas y vegetación estilo Sims 3 (1 atlas con culling por chunks)
            campus.renderScenery(worldBatch, screenRect)

            val drawLabels = zoom <= maxZoomForLabels

            // ====================== EDIFICIOS (fantasma, en obra o comprados) ======================
            for (entry in renderEntries) {
                val p = entry.propiedad
                // Edificio del Instituto Rival: se dibuja con su textura y tinte rojo
                val rivalNivel = if (p.comprada) 0 else RivalState.nivel(p.id)
                val tex = (if (rivalNivel > 0) rivalTexture(p, rivalNivel) else entry.cachedTex) ?: continue

                // Culling 2D usando coordenadas del EDIFICIO
                if (!isVisible(entry.bWorldX, entry.bWorldY, p.renderW, p.renderH)) continue

                val area = areaDe(entry)
                if (p.comprada || rivalNivel > 0 || obraRenderer.tieneObra(p.id)) {
                    // Sombra de contacto suave debajo del edificio
                    campus.renderBuildingShadow(worldBatch, entry.bWorldX, area.y, area.ancho, area.alto)
                }
                when {
                    obraRenderer.tieneObra(p.id) -> obraRenderer.dibujarEdificio(worldBatch, p.id, area)
                    rivalNivel > 0 -> {
                        worldBatch.setColor(1f, 0.55f, 0.55f, 1f)
                        worldBatch.draw(tex, area.x, area.y, area.ancho, area.alto)
                        worldBatch.color = Color.WHITE
                    }
                    p.comprada -> worldBatch.draw(tex, area.x, area.y, area.ancho, area.alto)
                    else -> {
                        val opacidad = FantasmasEncimados.opacidad(p.id, zoom, estaComprado, distanciaALaCamara)
                        obraRenderer.dibujarFantasma(worldBatch, tex, area, opacidad)
                    }
                }
            }

            // ====================== ETIQUETAS (solo si cerca) ======================
            if (drawLabels) {
                // PASO B: Fondos de etiquetas (no comprados)
                worldBatch.color = Color.WHITE
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada || obraRenderer.tieneObra(entry.propiedad.id) ||
                        RivalState.posee(entry.propiedad.id)) continue
                    // Culling 2D usando coordenadas de la ETIQUETA
                    if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW * 0.9f, entry.nameBgH * 0.9f)) continue
                    worldBatch.draw(
                        labelBgTexture,
                        entry.lWorldX - (entry.nameBgW / 2f),
                        entry.lWorldY - (entry.nameBgH / 2f),
                        entry.nameBgW,
                        entry.nameBgH
                    )
                }

                // PASO C: Textos (la fuente mantiene el color internamente)
                worldFont.color = if (ThemeManager.isViceCity) ViceThemeUi.colorOf(ThemeManager.palette.warmYellow) else Color.GOLD
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada || obraRenderer.tieneObra(entry.propiedad.id) ||
                        RivalState.posee(entry.propiedad.id)) continue
                    val layout = entry.nameLayout ?: continue
                    // Culling 2D usando coordenadas de la ETIQUETA
                    if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW, entry.nameBgH)) continue
                    worldFont.draw(worldBatch, layout, entry.nameTextX, entry.nameTextY)
                }
            }

            // ====================== OBRAS: grúa, bloques, trabajadores y progreso ======================
            for (entry in renderEntries) {
                if (obraRenderer.tieneObra(entry.propiedad.id)) {
                    obraRenderer.dibujarEfectos(worldBatch, entry.propiedad.id, areaDe(entry))
                }
            }

            // Turno de las obras que esperan cuadrilla (y tiempo de las que no tienen dibujo)
            for (entry in renderEntries) {
                val trabajo = GestorCuadrillas.trabajo(entry.propiedad.id) ?: continue
                if (obraRenderer.tieneObra(entry.propiedad.id)) continue
                val turno = GestorCuadrillas.posicionEnCola(entry.propiedad.id)
                val texto = if (turno > 0) "En cola $turno" else "En obra ${TiemposDeObra.texto(trabajo.restante)}"
                if (!isVisible(entry.bWorldX, entry.bWorldY, entry.propiedad.renderW, entry.propiedad.renderH)) continue
                val layout = GlyphLayout(worldFont, texto)
                val x = entry.lWorldX
                val y = entry.lWorldY + entry.nameBgH * 1.2f
                worldBatch.color = Color.WHITE
                worldBatch.draw(labelBgTexture, x - layout.width / 2f - 40f, y - layout.height / 2f - 20f, layout.width + 80f, layout.height + 40f)
                worldFont.color = Color.ORANGE
                worldFont.draw(worldBatch, texto, x - layout.width / 2f, y + layout.height / 2f)
            }

            // Tutorial highlight
            tutorialHighlightPos?.let { pos ->
                tutorialTimer += delta
                val pulse = 1f + 0.3f * MathUtils.sin(tutorialTimer * 10f)
                val size  = 380f * pulse
                worldBatch.color = Color(1f, 0.9f, 0f, 0.45f)
                worldBatch.draw(highlightTexture, pos.x - size / 2f, pos.y - size / 4f, size, size / 2f)
                worldBatch.color = Color.WHITE
            }

            // ====================== BURBUJAS DE RECAUDACIÓN TYCOON ======================
            bubbleAnimTimer += delta
            val bobOffset = MathUtils.sin(bubbleAnimTimer * 4.5f) * 20f
            val bubblePulse = 1f + 0.08f * MathUtils.sin(bubbleAnimTimer * 5.5f)
            val activeBubbleTex = if (ThemeManager.isViceCity) ViceThemeUi.getBuckMeTexture() else bubbleTexture

            for (entry in renderEntries) {
                if (!entry.propiedad.comprada) continue
                if (!BuildingIncomeManager.tieneIngresoListo(entry.propiedad.id)) continue

                val bubblePos = calcularPosicionBurbuja(entry, tempBubblePos)
                val baseSize = 380f * bubblePulse * (zoom / VistaMapa.ZOOM_NORMAL).coerceAtLeast(1f)
                val drawBX = bubblePos.x - baseSize / 2f
                val drawBY = bubblePos.y + bobOffset - baseSize / 2f

                // Dibujar burbuja circular interactiva (BuckMe en Vice City, dorada en tema normal)
                worldBatch.color = Color.WHITE
                worldBatch.draw(activeBubbleTex, drawBX, drawBY, baseSize, baseSize)

                // Etiqueta flotante con el importe listo para recaudar
                val monto = BuildingIncomeManager.obtenerGananciasListas(entry.propiedad.id)
                val labelTexto = "+$${formatMoney(monto)}"
                bubbleLabelLayout.setText(worldFont, labelTexto)

                val labelX = bubblePos.x - bubbleLabelLayout.width / 2f
                val labelY = drawBY - 12f
                worldFont.color = if (ThemeManager.isViceCity) ViceThemeUi.colorOf(ThemeManager.palette.viceBlue) else Color.GREEN
                worldFont.draw(worldBatch, bubbleLabelLayout, labelX, labelY)
            }

            // ====================== EFECTOS DE PONCHADO Y LEYENDA (+$X) ======================
            coinAnimator.renderWorldEffects(worldBatch, worldFont)

        } catch (e: Exception) {
            Gdx.app.error("RENDER", "Error en renderizado de mundo: ${e.message}")
        }
        worldBatch.color = Color.WHITE
        worldBatch.end()
    }

    /**
     * true con una ventana que detiene el juego abierta: una decisión sin responder,
     * el menú de pausa (y lo que se abre desde él) o el fin de partida.
     */
    private fun juegoBloqueado(): Boolean {
        if (decisionWindow != null) return true
        for (actor in stage.actors) {
            if (actor is PauseMenuWindow || actor is FinPartidaWindow) return true
        }
        return false
    }

    private fun actualizarCicloDeJuego(delta: Float) {
        // Juego en pausa con una ventana bloqueante abierta o con el reloj en PAUSA
        val bloqueado = juegoBloqueado()
        val ciclosCompletados = cycleTimeController.avanzar(delta, bloqueado = bloqueado)
        cycleTimer = cycleTimeController.tiempoTranscurrido
        repeat(ciclosCompletados) {
            if (decisionWindow != null) return@repeat
            cycleEngine.advanceCycle()
            hudDirty = true   // El ciclo avanza semestre y eventos → invalidar caché HUD
            autoGuardado.alTerminarCiclo()
            if (cicloDiaNoche.esAmanecer(GameState.ciclosJugados)) mostrarResumenDelDia()
        }

        // Actualizar ciclos independientes por edificio respetando la velocidad seleccionada (1x / 2x / PAUSA)
        if (!bloqueado && !cycleTimeController.estaPausado) {
            GestorCuadrillas.avanzar(delta * cycleTimeController.velocidadActual.multiplicador)
            anunciarTerminadas()
            sincronizarObras()
            GestorObras.actualizar(delta * cycleTimeController.velocidadActual.multiplicador)
                .forEach { obraRenderer.liberar(it) }
            val completados = BuildingIncomeManager.actualizar(
                delta * cycleTimeController.velocidadActual.multiplicador * multiplicadorNoche()
            )
            if (completados.isNotEmpty()) {
                hudDirty = true
            }
        }
    }

    /**
     * OPTIMIZACIÓN: Ya no hace sumOf en cada frame.
     * Solo recalcula si hudDirty = true (al comprar/mejorar/fin de ciclo).
     */
    private fun actualizarIndicadoresHUD(delta: Float) {
        // También en pausa: una obra puede terminarse pagando o mientras la app estuvo en segundo plano
        anunciarTerminadas()
        sincronizarObras()
        botonObras?.setText("OBRAS ${GestorCuadrillas.ocupadas}/${GestorCuadrillas.cuadrillas}" +
            if (GestorCuadrillas.cola.isEmpty()) "" else " +${GestorCuadrillas.cola.size}")
        // El rival se puede encender o apagar desde el menú con la partida abierta.
        val rivalActivo = Configuracion.rivalActivo
        if (rivalActivo != lastRivalActivo) {
            lastRivalActivo = rivalActivo
            lastCuota = -1
            hudDirty  = true
            if (!rivalActivo) rivalShareLabel?.setText("")
        }

        if (hudDirty) recalcularHUDCache()
        val hud = topHudBar ?: return

        val saldoVisual = moneyCounter.actualizar(GameState.dinero, delta)
        hud.setDisplayedMoney(saldoVisual)
        hud.setStudents(cachedTotalAlumnos)

        if (rivalActivo && cachedCuota != lastCuota) {
            lastCuota = cachedCuota
            rivalShareLabel?.setText("Tú $lastCuota% | Rival ${100 - lastCuota}%")
        }

        val progresoEdificios = calcularProgresoEdificios()
        val reputation = GameState.reputacionTotal(progresoEdificios)
        hud.setReputation(reputation)

        // Actualizar barra y etiqueta del ciclo escolar en tiempo real
        hud.setCycleInfo(
            numCiclo = GameState.ciclosJugados + 1,
            segundosRestantes = cycleTimeController.segundosRestantes(),
            progreso = cycleTimeController.progreso(),
            velocidad = cycleTimeController.velocidadActual
        )
        // Reloj del día y botón de luces
        val hora   = horaActual()
        val noche  = cicloDiaNoche.esNoche(hora)
        val luces  = cicloDiaNoche.lucesEncendidas(GameState.ciclosJugados)
        val dia    = cicloDiaNoche.dia(GameState.ciclosJugados)
        val estado = when {
            !noche -> ""
            luces  -> "  ·  Noche (luces encendidas)"
            else   -> "  ·  Noche: ingresos -50%"
        }
        relojLabel?.setText("Día $dia  ·  ${cicloDiaNoche.textoHora(hora)}$estado")
        relojLabel?.color = if (noche) colorRelojNoche else Color.WHITE
        lucesButton?.let { btn ->
            btn.isVisible = noche && !luces
            val texto = "Encender luces \$${formatMoney(costoLucesActual())}"
            if (btn.text.toString() != texto) btn.setText(texto)
        }
        registroDia.observar(GameState.dinero, reputation, dia)
    }

    // ── Ciclo día/noche ───────────────────────────────────────────────
    private fun horaActual(): Float =
        cicloDiaNoche.hora(GameState.ciclosJugados, cycleTimeController.progreso())

    private fun multiplicadorNoche(): Float =
        cicloDiaNoche.multiplicadorProduccion(GameState.ciclosJugados, cycleTimeController.progreso())

    private fun edificiosComprados(): Int =
        PropiedadRepository.propiedades.values.count { it.comprada }

    private fun costoLucesActual(): Long = cicloDiaNoche.costoLuces(edificiosComprados())

    private fun intentarEncenderLuces() {
        val costo = costoLucesActual()
        val ok = cicloDiaNoche.encenderLuces(
            GameState.ciclosJugados, cycleTimeController.progreso(), edificiosComprados()
        )
        if (ok) {
            hudDirty = true
            mostrarAvisoNoche("Luces encendidas", "-\$${formatMoney(costo)}  —  Los edificios producen al 100% esta noche.", Color.GOLD)
        } else {
            mostrarAvisoNoche("No alcanza el dinero", "Encender las luces cuesta \$${formatMoney(costo)}.", Color.RED)
        }
    }

    private fun mostrarResumenDelDia() {
        if (!registroDia.iniciado) return
        val rep = GameState.reputacionTotal(calcularProgresoEdificios())
        val resumen = registroDia.cerrar(GameState.dinero, rep)
        ResumenDiaWindow(resumen).show(stage)
        registroDia.iniciar(cicloDiaNoche.dia(GameState.ciclosJugados), GameState.dinero, rep)
    }

    private fun pixelBlanco(): Texture = pixelBlancoTex ?: run {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        Texture(pixmap).also { pixmap.dispose(); pixelBlancoTex = it }
    }

    /** Degradado radial blanco para el brillo cálido de las ventanas. */
    private fun brillo(): Texture = brilloTex ?: run {
        val n = 128
        val pixmap = Pixmap(n, n, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        for (py in 0 until n) for (px in 0 until n) {
            val dx = (px - n / 2f) / (n / 2f)
            val dy = (py - n / 2f) / (n / 2f)
            val a = (1f - (dx * dx + dy * dy)).coerceIn(0f, 1f)
            pixmap.setColor(1f, 1f, 1f, a * a)
            pixmap.drawPixel(px, py)
        }
        Texture(pixmap).also {
            it.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            pixmap.dispose()
            brilloTex = it
        }
    }

    /**
     * Fondo fuera del mapa: cambia de color con la hora y de noche aparecen estrellas.
     * Así el ciclo se nota aunque la cámara esté lejos.
     */
    private fun dibujarCielo(batch: com.badlogic.gdx.graphics.g2d.Batch, delta: Float) {
        tiempoCielo += delta
        val hora = horaActual()
        val cielo = cicloDiaNoche.colorCielo(hora)
        batch.begin()
        batch.setColor(cielo.r, cielo.g, cielo.b, 1f)
        batch.draw(pixelBlanco(), screenRect.x, screenRect.y, screenRect.width, screenRect.height)

        // Estrellas (sprites en assets/Cielo): tamaño constante en pantalla
        val brillo = cicloDiaNoche.brilloEstrellas(hora)
        if (brillo > 0.05f) {
            estrellas.forEachIndexed { i, (sx, sy, fase) ->
                val tex = texturaCielo(ARCHIVOS_ESTRELLA[i % ARCHIVOS_ESTRELLA.size])
                val tam = tex.width * 2.5f * camera.zoom
                val parpadeo = 0.55f + 0.45f * MathUtils.sin(tiempoCielo * 2f + fase)
                batch.setColor(1f, 1f, 1f, brillo * parpadeo)
                batch.draw(
                    tex,
                    screenRect.x + sx * screenRect.width - tam / 2f,
                    screenRect.y + sy * screenRect.height - tam / 2f,
                    tam, tam
                )
            }
        }

        // Nubes que cruzan despacio; toman el color del cielo y se oscurecen de noche
        val noche = brillo
        colorNube.set(
            (0.6f + 0.4f * cielo.r) * (1f - 0.55f * noche),
            (0.6f + 0.4f * cielo.g) * (1f - 0.55f * noche),
            (0.6f + 0.4f * cielo.b) * (1f - 0.45f * noche),
            0.95f - 0.25f * noche
        )
        batch.color = colorNube
        for (nube in nubesCielo) {
            val tex = texturaCielo(nube.archivo)
            val w = screenRect.width * 0.22f * nube.escala
            val h = w * tex.height / tex.width
            val fx = ((nube.x0 + tiempoCielo * nube.velocidad) % 1.4f) - 0.2f
            batch.draw(
                tex,
                screenRect.x + fx * screenRect.width - w / 2f,
                screenRect.y + nube.y * screenRect.height - h / 2f,
                w, h
            )
        }
        batch.color = Color.WHITE
        batch.end()
    }

    /** Oscurece el mapa de noche y enciende un brillo cálido en los edificios comprados. */
    private fun dibujarNoche() {
        val hora = horaActual()
        val oscuridad = cicloDiaNoche.oscuridad(hora)
        val calido    = cicloDiaNoche.tinteCalido(hora)
        if (oscuridad <= 0.01f && calido <= 0.01f) return
        val luces = cicloDiaNoche.lucesEncendidas(GameState.ciclosJugados)
        val batch = worldBatch

        batch.begin()
        batch.setColor(colorNoche.r, colorNoche.g, colorNoche.b, if (luces) oscuridad * 0.6f else oscuridad)
        batch.draw(pixelBlanco(), screenRect.x, screenRect.y, screenRect.width, screenRect.height)

        // Tinte naranja del atardecer y del amanecer
        if (calido > 0.01f) {
            batch.setColor(1f, 0.55f, 0.25f, calido)
            batch.draw(pixelBlanco(), screenRect.x, screenRect.y, screenRect.width, screenRect.height)
        }

        // Brillo aditivo: más fuerte con las luces encendidas
        val intensidad = (oscuridad / CicloDiaNoche.OSCURIDAD_MAX) * (if (luces) 0.55f else 0.22f)
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE)
        batch.setColor(1f, 0.78f, 0.38f, intensidad)
        for (entry in renderEntries) {
            val p = entry.propiedad
            if (!p.comprada) continue
            val w = p.renderW * 0.8f
            val h = p.renderH * 0.6f
            val y = entry.bWorldY + p.renderH * 0.15f
            if (!isVisible(entry.bWorldX, y + h / 2f, w, h)) continue
            batch.draw(brillo(), entry.bWorldX - w / 2f, y, w, h)
        }
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        batch.color = Color.WHITE
        batch.end()
    }

    private fun mostrarAvisoNoche(titulo: String, texto: String, color: Color) {
        val toast = eventTable ?: return
        eventTituloLabel?.setText(titulo)
        eventTituloLabel?.setColor(color)
        eventEfectoLabel?.setText(texto)
        eventEfectoLabel?.setColor(Color.WHITE)
        toast.clearActions()
        toast.color.a = 0f
        toast.invalidateHierarchy(); toast.pack()
        toast.setPosition((stage.width - toast.width) / 2f, stage.height * 0.22f)
        toast.addAction(Actions.sequence(
            Actions.fadeIn(0.25f), Actions.delay(3f), Actions.fadeOut(0.4f)
        ))
    }

    // ── Ciclo de vida: guardar al pausar la app o salir de la partida ─
    /** La app pasa a segundo plano (botón Home, llamada, cambiar de app). */
    override fun pause() {
        super.pause()
        if (modoCarga) {
            autoGuardado.guardarAhora()
            momentoDePausa = System.currentTimeMillis()
        }
    }

    /** Al volver, las cuadrillas cuentan el tiempo que la app estuvo en segundo plano. */
    override fun resume() {
        super.resume()
        if (momentoDePausa > 0L) {
            GestorCuadrillas.avanzar((System.currentTimeMillis() - momentoDePausa) / 1000f)
            momentoDePausa = 0L
        }
    }

    /** Se sale de la partida (menú principal o botón Atrás). */
    override fun hide() {
        super.hide()
        if (modoCarga) autoGuardado.guardarAhora()
        momentoDePausa = 0L
        terminarObras()
    }

    // ── Resize / Dispose ──────────────────────────────────────────────
    override fun resize(width: Int, height: Int) {
        super.resize(width, height)
        dialogoActor?.setSize(stage.width, stage.height)
        camera.viewportWidth  = width.toFloat()
        camera.viewportHeight = height.toFloat()
        cameraController.viewportWidth = camera.viewportWidth
        cameraController.viewportHeight = camera.viewportHeight
        cameraController.clampToBounds()
        camera.position.set(cameraController.x, cameraController.y, 0f)
        camera.update()
    }

    override fun dispose() {
        super.dispose()
        pixelBlancoTex?.dispose()
        brilloTex?.dispose()
        cieloTexturas.values.forEach { it.dispose() }
        cieloTexturas.clear()
        backgroundTexture.dispose()
        menuIconTexture.dispose()
        highlightTexture.dispose()
        bubbleTexture.dispose()
        coinAnimator.dispose()
        topHudBar?.dispose()
        worldFont.dispose()
        labelBgTexture.dispose()
        obraRenderer.dispose()
        buildingTextureCache.values.forEach { it?.dispose() }
        buildingTextureCache.clear()
        campusRenderer?.dispose()
        worldBatch.dispose()
        map?.dispose()
    }

    // ── Tutorial ──────────────────────────────────────────────────────
    private fun getBuildingPos(id: String): Vector3? {
        return renderEntries.find { it.propiedad.id == id }
            ?.let { Vector3(it.bWorldX, it.bWorldY, 0f) }
    }

    private fun mostrarTutorial() {
        val posEscom     = getBuildingPos("escom_hitbox")
        val posDireccion = getBuildingPos("Direccion")

        dialogoActor?.let { actor ->
            actor.isVisible = true
            actor.mostrarConversacion(listOf(
                Dialogo("Ing. Cárdenas", "¡Bienvenido, Director! Vamos a darte un recorrido rápido por las herramientas de gestión.", "sprite_saludando.png") {
                    cameraController.focusOn(
                        MapCameraController.DEFAULT_CENTER_X,
                        MapCameraController.DEFAULT_CENTER_Y,
                        5.2f
                    )
                    tutorialHighlightPos = null
                },
                Dialogo("Ing. Cárdenas", "Mira arriba a la izquierda. Ese es tu Presupuesto. Úsalo sabiamente para expandir el campus.", "sprite_explicando.png"),
                Dialogo("Ing. Cárdenas", "A su lado verás el número de Alumnos. Entre más y mejores edificios tengas, más estudiantes atraerás.", "sprite_hablando.png"),
                Dialogo("Ing. Cárdenas", "La Reputación indica el progreso global de tu institución. ¡Tu meta es alcanzar el 100%!", "sprite_serio.png"),
                Dialogo("Ing. Cárdenas", "Para crecer, simplemente toca cualquier edificio o terreno en el mapa.", "sprite_hablando.png") {
                    posEscom?.let {
                        cameraController.focusOn(it.x, it.y, 2.8f)
                        tutorialHighlightPos = it
                    }
                },
                Dialogo("Ing. Cárdenas", "Al tocar un lugar como la ESCOM, se abrirá una ventana para comprarlo o subirlo de nivel.", "sprite_explicando.png"),
                Dialogo("Ing. Cárdenas", "Subir de nivel un edificio aumenta su capacidad de alumnos y la reputación de la escuela.", "sprite_hablando.png") {
                    posDireccion?.let {
                        cameraController.focusOn(it.x, it.y, 3.6f)
                        tutorialHighlightPos = it
                    }
                },
                Dialogo("Ing. Cárdenas", "No olvides explorar todo el campus arrastrando el dedo y haciendo zoom.", "sprite_saludando.png") {
                    cameraController.focusOn(
                        MapCameraController.DEFAULT_CENTER_X,
                        MapCameraController.DEFAULT_CENTER_Y,
                        MapCameraController.DEFAULT_ZOOM
                    )
                    tutorialHighlightPos = null
                },
                Dialogo("Ing. Cárdenas", "¡Ahora sí, pon la técnica al servicio de la patria! ¡¡HUÉLUM!!", "sprite_saludando.png")
            ))
        }
    }

    // ── Toasts ────────────────────────────────────────────────────────
    private fun showCycleToast(result: EconomyEngine.CycleResult) {
        val toast = toastTable ?: return
        toastLine1?.setText("Ingresos:  +${formatMoney(result.ingresos)}")
        toastLine2?.setText("Alumnos:    ${formatAlumnos(GameState.alumnosTotales)}")
        toast.clearActions()
        toast.color.a = 0f
        toast.invalidateHierarchy(); toast.pack()
        toast.setPosition((stage.width - toast.width) / 2f, stage.height * 0.08f)
        toast.addAction(Actions.sequence(
            Actions.fadeIn(0.25f), Actions.delay(3.5f), Actions.fadeOut(0.4f)
        ))
    }

    private fun showEventToast(evento: GameEvent) {
        val toast   = eventTable ?: return
        val esGasto = evento.efecto is EventoEfecto.Gasto
        val cantidad = when (val e = evento.efecto) {
            is EventoEfecto.Gasto   -> e.cantidad
            is EventoEfecto.Ingreso -> e.cantidad
        }
        val signo = if (esGasto) "-" else "+"
        eventTituloLabel?.setText(evento.titulo)
        eventTituloLabel?.setColor(if (esGasto) Color.RED else Color.GREEN)
        eventEfectoLabel?.setText("${signo}\$${formatMoney(cantidad)}  —  ${evento.descripcion}")
        eventEfectoLabel?.setColor(if (esGasto) Color.RED else Color.GREEN)
        toast.clearActions()
        toast.color.a = 0f
        toast.invalidateHierarchy(); toast.pack()
        toast.setPosition((stage.width - toast.width) / 2f, stage.height * 0.22f)
        toast.addAction(Actions.sequence(
            Actions.fadeIn(0.25f), Actions.delay(5f), Actions.fadeOut(0.4f)
        ))
    }

    private fun showObraToast(terminadas: List<Trabajo>) {
        val toast = eventTable ?: return
        val nombres = terminadas.mapNotNull { PropiedadRepository.getPropiedad(it.propiedadId)?.nombre }
        eventTituloLabel?.setText(if (nombres.size == 1) "Obra terminada" else "${nombres.size} obras terminadas")
        eventTituloLabel?.setColor(Color.GREEN)
        eventEfectoLabel?.setText(
            if (terminadas.size == 1 && terminadas[0].esMejora) "${nombres.joinToString()} subió a nivel ${terminadas[0].nivelDestino}"
            else nombres.joinToString()
        )
        eventEfectoLabel?.setColor(Color.WHITE)
        toast.clearActions()
        toast.color.a = 0f
        toast.invalidateHierarchy(); toast.pack()
        toast.setPosition((stage.width - toast.width) / 2f, stage.height * 0.22f)
        toast.addAction(Actions.sequence(
            Actions.fadeIn(0.25f), Actions.delay(4f), Actions.fadeOut(0.4f)
        ))
    }

    // ── Eventos de decisión ───────────────────────────────────────────
    private fun mostrarDecision(evento: DecisionEvent) {
        cerrarVentanasAbiertas()

        decisionWindow = DecisionEventWindow(
            evento      = evento,
            puedeElegir = decisionEngine::puedeElegir
        ) { opcion ->
            decisionWindow = null
            if (decisionEngine.elegir(opcion)) {
                hudDirty = true
                showDecisionToast(evento, opcion)
            }
        }
        decisionWindow?.show(stage)
    }

    private fun showDecisionToast(evento: DecisionEvent, opcion: OpcionDecision) {
        val toast = eventTable ?: return
        val positivo = opcion.dinero >= 0 && opcion.reputacion >= 0
        val color = if (positivo) Color.GREEN else Color.ORANGE
        eventTituloLabel?.setText("${evento.titulo}: ${opcion.texto}")
        eventTituloLabel?.setColor(color)
        eventEfectoLabel?.setText(DecisionEventWindow.efectos(opcion))
        eventEfectoLabel?.setColor(color)
        toast.clearActions()
        toast.color.a = 0f
        toast.invalidateHierarchy(); toast.pack()
        toast.setPosition((stage.width - toast.width) / 2f, stage.height * 0.22f)
        toast.addAction(Actions.sequence(
            Actions.fadeIn(0.25f), Actions.delay(4f), Actions.fadeOut(0.4f)
        ))
    }

    /** Textura del edificio segun el nivel del rival (cache por id, sin asignaciones por frame). */
    private fun rivalTexture(p: Propiedad, nivel: Int): Texture? {
        val cached = rivalTexCache[p.id]
        if (cached != null && cached.first == nivel) return cached.second
        val prefix = p.texturePrefix ?: return null
        val key = "${prefix}lvl$nivel"
        val tex = buildingTextureCache[key] ?: run {
            val file = "Mapa/Edificios/$key.png".toInternalFile()
            (if (file.exists()) Texture(file) else null).also { buildingTextureCache[key] = it }
        }
        rivalTexCache[p.id] = nivel to tex
        return tex
    }

    private fun onRivalAccion(accion: RivalAccion) {
        when (accion) {
            is RivalAccion.Compra -> {
                Gdx.app.log("RIVAL", "Compra ${accion.propId} por ${accion.precio} (dinero=${RivalState.dinero})")
                showRivalToast("Instituto Rival compró: ${accion.nombre}")
            }
            is RivalAccion.Mejora -> {
                Gdx.app.log("RIVAL", "Mejora ${accion.propId} a nivel ${accion.nivel} por ${accion.costo} (dinero=${RivalState.dinero})")
                showRivalToast("Instituto Rival mejoró: ${accion.nombre} (Nv ${accion.nivel})")
            }
            is RivalAccion.CambioEstado ->
                Gdx.app.log("RIVAL", "Estado ${accion.de} -> ${accion.a}")
        }
        hudDirty = true
    }

    private fun mostrarFinPartida(resultado: Resultado) {
        val tu = Math.round(MercadoAlumnos.cuotaJugador() * 100).toInt()
        Gdx.app.log("RIVAL", "Fin de partida: $resultado (Tú $tu% | Rival ${100 - tu}%)")
        FinPartidaWindow(resultado, tu) {
            autoGuardado.guardarAhora()
            modoCarga = false
            game.setScreen<SeleccionPartida>()
        }.show(stage)
    }

    private fun showRivalToast(texto: String) {
        val toast = rivalToastTable ?: return
        rivalToastLabel?.setText(texto)
        toast.clearActions()
        toast.color.a = 0f
        toast.invalidateHierarchy(); toast.pack()
        toast.setPosition((stage.width - toast.width) / 2f, stage.height * 0.30f)
        toast.addAction(Actions.sequence(
            Actions.fadeIn(0.25f), Actions.delay(4f), Actions.fadeOut(0.4f)
        ))
    }

    private fun formatMoney(v: Long) = when {
        v >= 1_000_000L -> "${"%.2f".format(v / 1_000_000.0)}M"
        v >= 1_000L     -> "${"%.1f".format(v / 1_000.0)}K"
        else            -> v.toString()
    }

    private fun formatAlumnos(v: Int) = when {
        v >= 1_000 -> "${"%.1f".format(v / 1_000.0)}K"
        else       -> v.toString()
    }
}
