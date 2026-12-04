package io.moviles.IPN_Tycoon

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.input.GestureDetector
import com.badlogic.gdx.input.GestureDetector.GestureAdapter
import com.badlogic.gdx.maps.objects.PointMapObject
import com.badlogic.gdx.maps.objects.RectangleMapObject
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.maps.tiled.TmxMapLoader
import com.badlogic.gdx.maps.tiled.renderers.IsometricTiledMapRenderer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.graphics.Pixmap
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
import io.moviles.IPN_Tycoon.engine.AudioManager
import io.moviles.IPN_Tycoon.engine.BuildingIncomeManager
import io.moviles.IPN_Tycoon.engine.CampusPopularidadManager
import io.moviles.IPN_Tycoon.engine.CardenasDecoracionAdvisor
import io.moviles.IPN_Tycoon.engine.CycleTimeController
import io.moviles.IPN_Tycoon.engine.DecisionEngine
import io.moviles.IPN_Tycoon.engine.DecisionEvent
import io.moviles.IPN_Tycoon.engine.EconomyEngine
import io.moviles.IPN_Tycoon.engine.EstadoAnimoEstudiantil
import io.moviles.IPN_Tycoon.engine.EstudiantesEngine
import io.moviles.IPN_Tycoon.engine.EventEngine
import io.moviles.IPN_Tycoon.engine.EventoEfecto
import io.moviles.IPN_Tycoon.engine.GameCycleEngine
import io.moviles.IPN_Tycoon.engine.GameEvent
import io.moviles.IPN_Tycoon.engine.OpcionDecision
import io.moviles.IPN_Tycoon.engine.VelocidadCiclo
import io.moviles.IPN_Tycoon.engine.Resultado
import io.moviles.IPN_Tycoon.engine.RivalEngine
import io.moviles.IPN_Tycoon.rival.MercadoAlumnos
import io.moviles.IPN_Tycoon.rival.RivalAccion
import io.moviles.IPN_Tycoon.rival.RivalAgent
import io.moviles.IPN_Tycoon.rival.RivalState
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
    private val maxZoom                = 7.0f
    private val maxZoomForLabels       = 4.0f
    private val maxZoomForFullBuildings = 5.8f

    // Offset vertical para edificios generales al encogerse (LOD)
    private val smallBuildingYOffset = mapOf(
        "Edificio1" to 35f,
        "Edificio2" to 35f,
        "edificio1" to 35f,
        "edificio2" to 35f
    )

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
    private val renderer: IsometricTiledMapRenderer? by lazy {
        map?.let { IsometricTiledMapRenderer(it) }
    }

    private val layerIndicesToRender: IntArray by lazy {
        val m = map ?: return@lazy intArrayOf()
        (0 until m.layers.count)
            .filter { m.layers[it].name != "Edificios" }
            .toIntArray()
    }

    // ── Cámara ────────────────────────────────────────────────────────
    private val camera = OrthographicCamera().apply {
        setToOrtho(false, 800f, 480f)
        zoom = 5f
        position.set(-436f, 1360f, 0f)
    }
    private var initialZoom = 5f
    private val targetCameraPos = Vector3(-436f, 1360f, 0f)

    // ── OPTIMIZACIÓN: Screen-space rect para culling 2D barato ────────
    // Reusable para no generar GC cada frame
    private val screenRect = Rectangle()
    private val tempVec2   = Vector2()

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
    private fun getBuildingTexture(propiedad: Propiedad): Texture? {
        val prefix = propiedad.texturePrefix ?: return null
        val key    = "${prefix}lvl${propiedad.nivel}"
        // getOrPut con valor ya computado evita la lambda en cache hit
        val cached = buildingTextureCache[key]
        if (cached != null) return cached
        val file = "Mapa/Edificios/$key.png".toInternalFile()
        val tex = if (file.exists()) Texture(file) else null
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

    // ── Diálogo y Ventanas ───────────────────────────────────────────
    private var dialogoActor: DialogoActor? = null
    private var currentInfoWindow: BuildingInfoWindow? = null
    private var currentDecoWindow: DecoracionSpotWindow? = null
    private val decoracionTextureCache = mutableMapOf<String, Texture?>()
    private var decoHighlightPos: Vector3? = null
    private var decoHighlightTimer = 0f

    private fun getDecoracionTexture(deco: Decoracion): Texture? {
        val cached = decoracionTextureCache[deco.textureName]
        if (cached != null) return cached
        val file = "Mapa/Decoraciones/${deco.textureName}.png".toInternalFile()
        val tex = if (file.exists()) {
            Texture(file).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
        } else {
            Gdx.app.error("DECO_TEXTURE", "No encontrado: ${deco.textureName}.png")
            null
        }
        decoracionTextureCache[deco.textureName] = tex
        return tex
    }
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
    private var moneySymbolLabel: Label? = null
    private var moneyLabel:       Label? = null
    private var alumnosLabel:     Label? = null
    private var reputationLabel:  Label? = null
    private var cycleTimerLabel:  Label? = null
    private var cycleProgressFill: Image? = null
    private var speedButton:      TextButton? = null
    private var animoCampusBtn:   TextButton? = null
    private var lastDecoCount:    Int = -1
    private var lastFelicidad:    Int = -1
    private val cycleBarMaxWidth: Float = 110f
    private var lastMoney:        Long = -1
    private var lastStudents:     Int = -1
    private var lastReputation:   Int = -1
    private var toastLine1:       Label? = null
    private var toastLine2:       Label? = null
    private var toastTable:       Table? = null
    private var eventTituloLabel: Label? = null
    private var eventEfectoLabel: Label? = null
    private var eventTable:       Table? = null
    private var rivalShareLabel:  Label? = null
    private var lastCuota:        Int = -1
    private var cachedCuota:      Int = 50
    private var lastRivalActivo:  Boolean? = null
    private var rivalToastLabel:  Label? = null
    private var rivalToastTable:  Table? = null
    private val rivalTexCache     = HashMap<String, Pair<Int, Texture?>>()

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

    private data class FloatingRevenueEffect(
        val text: String,
        var worldX: Float,
        var worldY: Float,
        var life: Float = 0f,
        val maxLife: Float = 1.3f
    )
    private val floatingEffects = mutableListOf<FloatingRevenueEffect>()
    // Un solo GlyphLayout para las burbujas y los efectos: sin asignaciones por frame.
    private val glyph = GlyphLayout()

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

    private data class DecoracionRenderEntry(
        val decoracion: Decoracion,
        val dWorldX:    Float,
        val dWorldY:    Float,
        val dDrawX:     Float,
        val lWorldX:    Float,
        val lWorldY:    Float,
        val nameLayout: GlyphLayout,
        val nameBgW:    Float,
        val nameBgH:    Float,
        val nameTextX:  Float,
        val nameTextY:  Float,
        var cachedTex:  Texture?
    )
    private val decoRenderEntries = mutableListOf<DecoracionRenderEntry>()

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
        decoracionTextureCache.clear()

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
        lastMoney      = -1
        lastStudents   = -1
        lastReputation = -1
        lastCuota      = -1
        lastDecoCount  = -1
        lastFelicidad  = -1
        lastRivalActivo = null
        cycleTimer     = 0f
        cycleTimeController.reiniciar()
        hudDirty       = true

        // stage.clear() ya quitó la ventana; una decisión sin responder se descarta
        decisionWindow = null
        decisionEngine.reset()

        val multiplexer = InputMultiplexer()
        multiplexer.addProcessor(stage)

        val gestureDetector = GestureDetector(object : GestureAdapter() {

            override fun tap(x: Float, y: Float, count: Int, button: Int): Boolean {
                // Si el Ing. Cárdenas está hablando, tocar la pantalla avanza su diálogo
                if (dialogoActor?.isVisible == true) {
                    dialogoActor?.avanzar()
                    return true
                }
                // Con una decisión abierta no se pueden abrir edificios
                if (decisionWindow != null) return true
                val m = map ?: return false
                val worldTouch = Vector3(x, y, 0f)
                camera.unproject(worldTouch)

                val tileWidth  = 64f
                val tileHeight = 32f
                val tiledX = (worldTouch.x / (tileWidth  / 2f) - worldTouch.y / (tileHeight / 2f)) / 2f * tileHeight
                val tiledY = (worldTouch.y / (tileHeight / 2f) + worldTouch.x / (tileWidth  / 2f)) / 2f * tileHeight

                // Al tocar el mapa, cerramos cualquier ficha que esté abierta.
                // Si tocamos una estructura, se abrirá la nueva abajo.
                currentInfoWindow?.remove()
                currentInfoWindow = null
                currentDecoWindow?.remove()
                currentDecoWindow = null

                // 1. PRIORIDAD: Comprobar si se tocó alguna burbuja de ingresos interactiva
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada && BuildingIncomeManager.tieneIngresoListo(entry.propiedad.id)) {
                        val bubblePos = calcularPosicionBurbuja(entry)
                        val touchRadius = 280f * camera.zoom.coerceAtMost(3.5f)
                        val dist = Vector2.dst(worldTouch.x, worldTouch.y, bubblePos.x, bubblePos.y)
                        if (dist <= touchRadius) {
                            val recolectado = BuildingIncomeManager.recolectar(entry.propiedad.id)
                            if (recolectado > 0L) {
                                AudioManager.reproducirSonidoDinero()
                                floatingEffects.add(FloatingRevenueEffect(
                                    text = "+$${formatMoney(recolectado)}",
                                    worldX = bubblePos.x,
                                    worldY = bubblePos.y + 60f
                                ))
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

                            currentInfoWindow = BuildingInfoWindow(propiedad) {
                                // Invalidar HUD y refrescar la textura cacheada del entry
                                hudDirty = true
                                invalidateRenderEntry(propId)
                                Gdx.app.log("GAME", "${propiedad.nombre} → nivel ${propiedad.nivel}")
                                verificarEventoCardenasDecoracion()
                            }
                            currentInfoWindow?.show(stage)
                            return true
                        }
                    }

                    val logicaDecos = m.layers["Logica_Decoraciones"]
                    logicaDecos?.objects?.filterIsInstance<RectangleMapObject>()?.forEach { obj ->
                        if (obj.rectangle.contains(tiledX, tiledY)) {
                            val decoId = obj.name ?: ""
                            val deco = DecoracionRepository.getDecoracion(decoId) ?: return false
                            abrirFichaDecoracion(deco)
                            return true
                        }
                    }
                } catch (_: Exception) {}
                return false
            }

            override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean {
                targetCameraPos.add(-deltaX * camera.zoom, deltaY * camera.zoom, 0f)
                return true
            }

            override fun zoom(initialDistance: Float, distance: Float): Boolean {
                val ratio = if (distance > 0) initialDistance / distance else 1f
                camera.zoom = (initialZoom * ratio).coerceIn(1f, maxZoom)
                return true
            }

            override fun pinchStop() { initialZoom = camera.zoom }
        })

        multiplexer.addProcessor(gestureDetector)
        Gdx.input.inputProcessor = multiplexer

        prepararRenderEntries()
        setupHUD()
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

    /**
     * Calcula la posición en el mundo de la burbuja interactiva de recaudación
     * encima del edificio según su escala actual y offsets de LOD.
     */
    private fun calcularPosicionBurbuja(entry: RenderEntry): Vector2 {
        val p = entry.propiedad
        val zoom = camera.zoom
        val useSmallScale = zoom > maxZoomForFullBuildings
        var drawY = entry.bWorldY
        var scale = 1f

        if (useSmallScale) {
            scale = 0.72f
            smallBuildingYOffset[p.id]?.let { offset ->
                drawY += offset * (zoom - maxZoomForFullBuildings) / 2f
            }
        }

        val h = p.renderH * scale
        val bubbleY = drawY + h * 0.90f
        return Vector2(entry.bWorldX, bubbleY)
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

        // Precalcular acumuladores para el HUD y decoraciones
        prepararDecoracionEntries()
        recalcularHUDCache()
    }

    private fun prepararDecoracionEntries() {
        decoRenderEntries.clear()
        val puntosDecos = map?.layers?.get("Puntos_Decoraciones")
        val origenPorId = mutableMapOf<String, Pair<Float, Float>>()
        puntosDecos?.objects?.filterIsInstance<PointMapObject>()?.forEach { obj ->
            val id = obj.name ?: ""
            if (id.isNotEmpty()) {
                origenPorId[id] = Pair(obj.point.x, obj.point.y)
            }
        }

        for (deco in DecoracionRepository.decoraciones.values) {
            val (ox, oy) = origenPorId[deco.id]
                ?: Pair(deco.originTmxX, DecoracionRepository.MAP_PIXEL_HEIGHT - deco.originTmxY)
            val dWorldX = ox + oy
            val dWorldY = (oy - ox) * 0.5f

            val centerTmxX = deco.hitboxTmxX + deco.hitboxW * 0.5f
            val centerLibY = DecoracionRepository.MAP_PIXEL_HEIGHT - (deco.hitboxTmxY + deco.hitboxH * 0.5f)
            val lWorldX = centerTmxX + centerLibY
            val lWorldY = (centerLibY - centerTmxX) * 0.5f

            val texto = "[Decorar] ${deco.nombre}"
            val layout = GlyphLayout(worldFont, texto)
            val padX = 34f
            val padY = 18f
            val bgW = layout.width + padX * 2f
            val bgH = layout.height + padY * 2f

            decoRenderEntries.add(
                DecoracionRenderEntry(
                    decoracion = deco,
                    dWorldX    = dWorldX,
                    dWorldY    = dWorldY,
                    dDrawX     = dWorldX - deco.renderW * 0.5f,
                    lWorldX    = lWorldX,
                    lWorldY    = lWorldY,
                    nameLayout = layout,
                    nameBgW    = bgW,
                    nameBgH    = bgH,
                    nameTextX  = lWorldX - layout.width * 0.5f,
                    nameTextY  = lWorldY + layout.height * 0.5f,
                    cachedTex  = if (deco.comprada) getDecoracionTexture(deco) else null
                )
            )
        }
        decoRenderEntries.sortByDescending { it.dWorldY }
    }

    private fun onDecoracionInstalada(deco: Decoracion) {
        AudioManager.reproducirSonidoDinero()
        decoRenderEntries.find { it.decoracion.id == deco.id }?.let { entry ->
            entry.cachedTex = getDecoracionTexture(deco)
            floatingEffects.add(
                FloatingRevenueEffect(
                    text   = "+${deco.bonoPopularidadPct}% Popularidad",
                    worldX = entry.dWorldX,
                    worldY = entry.dWorldY + deco.renderH * 0.65f
                )
            )
        }
        hudDirty = true
        autoGuardado.guardarAhora()
    }

    private fun enfocarDecoracion(deco: Decoracion) {
        decoRenderEntries.find { it.decoracion.id == deco.id }?.let { entry ->
            val centerY = entry.dWorldY + deco.renderH * 0.35f
            targetCameraPos.set(entry.dWorldX, centerY, 0f)
            initialZoom = 3.2f
            camera.zoom = 3.2f
            decoHighlightPos = Vector3(entry.dWorldX, centerY, 0f)
            decoHighlightTimer = 5.5f
            if (!deco.comprada) {
                abrirFichaDecoracion(deco)
            }
        }
    }

    private fun abrirFichaDecoracion(deco: Decoracion) {
        currentInfoWindow?.remove()
        currentInfoWindow = null
        currentDecoWindow?.remove()
        currentDecoWindow = DecoracionSpotWindow(deco) { instalada ->
            onDecoracionInstalada(instalada)
        }.also { it.show(stage) }
    }

    private fun abrirMenuDecoraciones() {
        currentInfoWindow?.remove()
        currentInfoWindow = null
        currentDecoWindow?.remove()
        currentDecoWindow = null
        DecoracionMenuWindow(
            onIrAZona               = { deco -> enfocarDecoracion(deco) },
            onDecoracionComprada    = { deco -> onDecoracionInstalada(deco) },
            onMostrarConsejoCardenas = { mostrarEventoCardenasDecoracion() }
        ).show(stage)
    }

    private fun verificarEventoCardenasDecoracion() {
        if (decisionWindow != null || dialogoActor?.isVisible == true) return
        if (CardenasDecoracionAdvisor.debeDispararEvento(ciclosJugados = GameState.ciclosJugados)) {
            mostrarEventoCardenasDecoracion()
        }
    }

    private fun mostrarEventoCardenasDecoracion() {
        CardenasDecoracionAdvisor.avisoAutomaticoMostrado = true
        currentInfoWindow?.remove()
        currentInfoWindow = null
        currentDecoWindow?.remove()
        currentDecoWindow = null

        val actor = dialogoActor ?: return
        if (actor.stage !== stage) {
            stage.addActor(actor)
        }
        actor.setSize(stage.width, stage.height)
        actor.toFront()

        val ejemploEntry = decoRenderEntries.find { it.decoracion.id == "establo_burritos" }
            ?: decoRenderEntries.firstOrNull()

        actor.mostrarConversacion(
            CardenasDecoracionAdvisor.construirDialogos(
                onEnfocarEjemplo = {
                    ejemploEntry?.let { entry ->
                        val cy = entry.dWorldY + entry.decoracion.renderH * 0.35f
                        targetCameraPos.set(entry.dWorldX, cy, 0f)
                        initialZoom = 3.4f
                        camera.zoom = 3.4f
                        decoHighlightPos = Vector3(entry.dWorldX, cy, 0f)
                        decoHighlightTimer = 8f
                    }
                },
                onFinalizarEnfoque = {
                    decoHighlightPos = null
                    decoHighlightTimer = 0f
                }
            )
        )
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
    private fun setupHUD() {
        val skin          = Scene2DSkin.defaultSkin
        val font          = skin.getFont("default-font")
        val goldStyle     = Label.LabelStyle(font, Color.GOLD)
        val cyanStyle     = Label.LabelStyle(font, Color.CYAN)
        val whiteDrawable = skin.newDrawable("white", Color(0f, 0f, 0f, 0.45f))
        val toastBg       = skin.newDrawable("white", Color(0f, 0f, 0f, 0.72f))

        moneyLabel   = Label(formatMoney(GameState.dinero), goldStyle).apply { setFontScale(1.1f) }
        alumnosLabel = Label(formatAlumnos(GameState.alumnosTotales), cyanStyle).apply { setFontScale(1.1f) }

        toastLine1 = Label("", Label.LabelStyle(font, Color.GREEN))
        toastLine2 = Label("", Label.LabelStyle(font, Color.CYAN))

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
        val eventBg = skin.newDrawable("white", Color(0.1f, 0.05f, 0.2f, 0.85f))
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

        val hudTable = Table().apply {
            setFillParent(true)
            top()
            add(Table().apply {
                background = whiteDrawable
                pad(8f)
                moneySymbolLabel = Label("$ ", goldStyle)
                add(moneySymbolLabel)
                add(moneyLabel).padRight(16f)
                add(Label("Alumnos: ", cyanStyle))
                add(alumnosLabel).padRight(16f)
                add(Label("Reputación: ", goldStyle)).padRight(4f)
                reputationLabel = Label("0%", goldStyle).apply { setFontScale(1.1f) }
                add(reputationLabel).padRight(18f)
                rivalShareLabel = Label("", Label.LabelStyle(font, Color.SALMON)).apply { setFontScale(1.1f) }
                add(rivalShareLabel).padRight(18f)

                // ── Barra de progreso del ciclo escolar + Control de velocidad ──
                val cycleInfoTable = Table().apply {
                    cycleTimerLabel = Label("Ciclo: 30s", Label.LabelStyle(font, Color.LIGHT_GRAY)).apply {
                        setFontScale(0.9f)
                    }
                    add(cycleTimerLabel).left().padBottom(3f).row()

                    val barTrack = Table().apply {
                        background = skin.newDrawable("white", Color(0.18f, 0.18f, 0.24f, 0.95f))
                        val barGroup = com.badlogic.gdx.scenes.scene2d.Group().apply {
                            setSize(cycleBarMaxWidth, 8f)
                        }
                        val fillImg = Image(skin.newDrawable("white", Color.WHITE)).apply {
                            color = Color.CYAN
                            setBounds(0f, 0f, 0f, 8f)
                        }
                        cycleProgressFill = fillImg
                        barGroup.addActor(fillImg)
                        add(barGroup).width(cycleBarMaxWidth).height(8f)
                    }
                    add(barTrack).width(cycleBarMaxWidth).height(8f).left()
                }
                add(cycleInfoTable).padRight(10f)

                val btnSpeed = TextButton("1x", skin).apply {
                    color = Color.GREEN
                    onChange {
                        val nuevaVel = cycleTimeController.alternarVelocidad()
                        setText(nuevaVel.etiqueta)
                        color = when (nuevaVel) {
                            VelocidadCiclo.NORMAL -> Color.GREEN
                            VelocidadCiclo.RAPIDO -> Color.CYAN
                            VelocidadCiclo.PAUSA  -> Color.ORANGE
                        }
                    }
                }
                speedButton = btnSpeed
                add(btnSpeed).width(68f).height(34f)
            }).left().expandX().pad(10f)

            add(scene2d.image(menuIconTexture) {
                setScaling(Scaling.fit)
                setAlign(Align.center)
                addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        PauseMenuWindow(
                            game = game,
                            onOpenDecoraciones = { abrirMenuDecoraciones() },
                            onGoToMainMenu = {
                                // Antes de modoCarga = false: hide() ya no guardaría.
                                autoGuardado.guardarAhora()
                                modoCarga = false
                                game.setScreen<SeleccionPartida>()
                            }
                        ).show(stage)
                    }
                })
            }).right().pad(10f).size(80f)
        }
        stage.addActor(hudTable)

        // ── Barra inferior: Estado de Bienestar Estudiantil + Botón Decorar ──
        val bottomHud = Table().apply {
            setFillParent(true)
            bottom()

            val btnAnimo = TextButton("Bienestar: 80%", skin).apply {
                color = Color.CYAN
                onChange { abrirMenuDecoraciones() }
            }
            animoCampusBtn = btnAnimo
            add(btnAnimo).left().expandX().padLeft(12f).padBottom(10f).height(36f)

            val btnDecorar = TextButton("★ Decorar Campus", skin).apply {
                color = Color.GOLD
                onChange { abrirMenuDecoraciones() }
            }
            add(btnDecorar).right().padRight(12f).padBottom(10f).width(168f).height(40f)
        }
        stage.addActor(bottomHud)

        // Asegurar que DialogoActor esté en el stage (también en partidas cargadas) y al frente
        dialogoActor?.let { actor ->
            if (actor.stage !== stage) stage.addActor(actor)
            actor.setSize(stage.width, stage.height)
            actor.toFront()
        }
    }

    // ── Render ────────────────────────────────────────────────────────
    override fun render(delta: Float) {
        clearScreen(0f, 0f, 0f, 1f)

        if (modoCarga) {
            actualizarCamara()      // También llama updateScreenRect()
            renderizarMundo(delta)
            actualizarCicloDeJuego(delta)
            actualizarIndicadoresHUD()
        }

        stage.act(delta)
        stage.draw()
    }

    private fun actualizarCamara() {
        camera.position.lerp(targetCameraPos, 0.2f)
        camera.update()
        renderer?.setView(camera)
        // OPTIMIZACIÓN: Actualizar el rect de culling 2D una vez por frame
        updateScreenRect()
    }

    private fun renderizarMundo(delta: Float) {
        val r = renderer ?: return
        val zoom = camera.zoom
        r.render(layerIndicesToRender)

        r.batch.begin()
        try {
            r.batch.color = Color.WHITE

            val drawLabels    = zoom <= maxZoomForLabels
            val useSmallScale = zoom > maxZoomForFullBuildings

            // ====================== EDIFICIOS COMPRADOS ======================
            for (entry in renderEntries) {
                val p = entry.propiedad
                val rivalNivel = if (p.comprada) 0 else RivalState.nivel(p.id)
                if (!p.comprada && rivalNivel == 0) continue

                val tex = (if (rivalNivel > 0) rivalTexture(p, rivalNivel) else entry.cachedTex) ?: continue

                // Culling 2D usando coordenadas del EDIFICIO
                if (!isVisible(entry.bWorldX, entry.bWorldY, p.renderW, p.renderH)) continue

                var drawY = entry.bWorldY
                var scale = 1f

                // LOD + Fix visual para Edificios generales
                if (useSmallScale) {
                    scale = 0.72f
                    // Subir un poco los edificios 1 y 2 cuando se encogen para que no se hundan
                    smallBuildingYOffset[p.id]?.let { offset ->
                        drawY += offset * (zoom - maxZoomForFullBuildings) / 2f
                    }
                }

                val w = p.renderW * scale
                val h = p.renderH * scale
                // Centrar horizontalmente al escalar (usando el centro original bWorldX)
                val drawX = entry.bDrawX + (p.renderW - w) * 0.5f

                if (rivalNivel > 0) r.batch.setColor(1f, 0.55f, 0.55f, 1f)
                r.batch.draw(tex, drawX, drawY, w, h)
                if (rivalNivel > 0) r.batch.color = Color.WHITE
            }

            // ====================== DECORACIONES POLITÉCNICAS ======================
            for (dEntry in decoRenderEntries) {
                val d = dEntry.decoracion
                if (!d.comprada) continue
                val tex = dEntry.cachedTex ?: getDecoracionTexture(d)?.also { dEntry.cachedTex = it } ?: continue
                if (!isVisible(dEntry.dWorldX, dEntry.dWorldY, d.renderW, d.renderH)) continue

                val scale = if (useSmallScale) 0.80f else 1f
                val w = d.renderW * scale
                val h = d.renderH * scale
                val drawX = dEntry.dDrawX + (d.renderW - w) * 0.5f
                r.batch.draw(tex, drawX, dEntry.dWorldY, w, h)
            }

            // ====================== ETIQUETAS (solo si cerca) ======================
            if (drawLabels) {
                // PASO B: Fondos de etiquetas (no comprados)
                r.batch.color = Color.WHITE
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada || RivalState.posee(entry.propiedad.id)) continue
                    // Culling 2D usando coordenadas de la ETIQUETA
                    if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW * 0.9f, entry.nameBgH * 0.9f)) continue
                    r.batch.draw(
                        labelBgTexture,
                        entry.lWorldX - (entry.nameBgW / 2f),
                        entry.lWorldY - (entry.nameBgH / 2f),
                        entry.nameBgW,
                        entry.nameBgH
                    )
                }

                // PASO C: Textos (la fuente mantiene el color internamente)
                worldFont.color = Color.GOLD
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada || RivalState.posee(entry.propiedad.id)) continue
                    val layout = entry.nameLayout ?: continue
                    // Culling 2D usando coordenadas de la ETIQUETA
                    if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW, entry.nameBgH)) continue
                    worldFont.draw(r.batch, layout, entry.nameTextX, entry.nameTextY)
                }

                // Etiquetas de zonas disponibles para decoración (en cian suave)
                r.batch.color = Color.WHITE
                for (dEntry in decoRenderEntries) {
                    if (dEntry.decoracion.comprada) continue
                    if (!isVisible(dEntry.lWorldX, dEntry.lWorldY, dEntry.nameBgW * 0.9f, dEntry.nameBgH * 0.9f)) continue
                    r.batch.draw(
                        labelBgTexture,
                        dEntry.lWorldX - dEntry.nameBgW * 0.5f,
                        dEntry.lWorldY - dEntry.nameBgH * 0.5f,
                        dEntry.nameBgW,
                        dEntry.nameBgH
                    )
                }
                worldFont.color = Color.CYAN
                for (dEntry in decoRenderEntries) {
                    if (dEntry.decoracion.comprada) continue
                    if (!isVisible(dEntry.lWorldX, dEntry.lWorldY, dEntry.nameBgW, dEntry.nameBgH)) continue
                    worldFont.draw(r.batch, dEntry.nameLayout, dEntry.nameTextX, dEntry.nameTextY)
                }
            }

            // Resaltado temporal al localizar una decoración desde el catálogo
            if (decoHighlightTimer > 0f) {
                decoHighlightTimer = (decoHighlightTimer - delta).coerceAtLeast(0f)
                decoHighlightPos?.let { pos ->
                    val pulse = 1f + 0.22f * MathUtils.sin(decoHighlightTimer * 9f)
                    val size = 520f * pulse
                    r.batch.setColor(0.2f, 0.95f, 1f, 0.45f)
                    r.batch.draw(highlightTexture, pos.x - size * 0.5f, pos.y - size * 0.25f, size, size * 0.5f)
                    r.batch.color = Color.WHITE
                }
                if (decoHighlightTimer <= 0f) decoHighlightPos = null
            }

            // Tutorial highlight
            tutorialHighlightPos?.let { pos ->
                tutorialTimer += delta
                val pulse = 1f + 0.3f * MathUtils.sin(tutorialTimer * 10f)
                val size  = 380f * pulse
                r.batch.color = Color(1f, 0.9f, 0f, 0.45f)
                r.batch.draw(highlightTexture, pos.x - size / 2f, pos.y - size / 4f, size, size / 2f)
                r.batch.color = Color.WHITE
            }

            // ====================== BURBUJAS DE RECAUDACIÓN TYCOON ======================
            bubbleAnimTimer += delta
            val bobOffset = MathUtils.sin(bubbleAnimTimer * 4.5f) * 20f
            val bubblePulse = 1f + 0.08f * MathUtils.sin(bubbleAnimTimer * 5.5f)

            for (entry in renderEntries) {
                if (!entry.propiedad.comprada) continue
                if (!BuildingIncomeManager.tieneIngresoListo(entry.propiedad.id)) continue

                val bubblePos = calcularPosicionBurbuja(entry)
                val baseSize = 360f * bubblePulse
                val drawBX = bubblePos.x - baseSize / 2f
                val drawBY = bubblePos.y + bobOffset - baseSize / 2f

                // Dibujar burbuja circular interactiva
                r.batch.color = Color.WHITE
                r.batch.draw(bubbleTexture, drawBX, drawBY, baseSize, baseSize)

                // Etiqueta flotante con el importe listo para recaudar
                val monto = BuildingIncomeManager.obtenerGananciasListas(entry.propiedad.id)
                worldFont.color = Color.GREEN
                glyph.setText(worldFont, "+$${formatMoney(monto)}")

                val labelX = bubblePos.x - glyph.width / 2f
                val labelY = drawBY - 12f
                worldFont.draw(r.batch, glyph, labelX, labelY)
            }

            // ====================== EFECTOS FLOTANTES DE DINERO (POPUP ANIMADO) ======================
            val iterator = floatingEffects.iterator()
            while (iterator.hasNext()) {
                val effect = iterator.next()
                effect.life += delta
                effect.worldY += 160f * delta

                val progress = effect.life / effect.maxLife
                if (progress >= 1f) {
                    iterator.remove()
                    continue
                }

                val alpha = (1f - progress).coerceIn(0f, 1f)
                worldFont.setColor(1f, 0.85f, 0.1f, alpha)
                glyph.setText(worldFont, effect.text)
                worldFont.draw(r.batch, glyph, effect.worldX - glyph.width / 2f, effect.worldY)
            }

        } catch (e: Exception) {
            Gdx.app.error("RENDER", "Error en renderizado de mundo: ${e.message}")
        }
        r.batch.color = Color.WHITE
        r.batch.end()
    }

    /**
     * true con una ventana que detiene el juego abierta: una decisión sin responder,
     * el menú de pausa (y lo que se abre desde él) o el fin de partida.
     */
    private fun juegoBloqueado(): Boolean {
        if (decisionWindow != null || dialogoActor?.isVisible == true) return true
        for (actor in stage.actors) {
            if (actor is PauseMenuWindow || actor is FinPartidaWindow || actor is DecoracionMenuWindow) return true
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
            verificarEventoCardenasDecoracion()
        }

        // Actualizar ciclos independientes por edificio respetando la velocidad seleccionada (1x / 2x / PAUSA)
        if (!bloqueado && !cycleTimeController.estaPausado) {
            val completados = BuildingIncomeManager.actualizar(delta * cycleTimeController.velocidadActual.multiplicador)
            if (completados.isNotEmpty()) {
                hudDirty = true
            }
        }
    }

    /**
     * OPTIMIZACIÓN: Ya no hace sumOf en cada frame.
     * Solo recalcula si hudDirty = true (al comprar/mejorar/fin de ciclo).
     */
    private fun actualizarIndicadoresHUD() {
        // El rival se puede encender o apagar desde el menú con la partida abierta.
        val rivalActivo = Configuracion.rivalActivo
        if (rivalActivo != lastRivalActivo) {
            lastRivalActivo = rivalActivo
            lastCuota = -1
            hudDirty  = true
            if (!rivalActivo) rivalShareLabel?.setText("")
        }

        if (hudDirty) recalcularHUDCache()

        if (GameState.dinero != lastMoney) {
            lastMoney = GameState.dinero
            moneyLabel?.setText(formatMoney(lastMoney))

            // Feedback visual: Si no hay fondos suficientes ($0), mostrar en rojo
            val colorDinero = if (lastMoney == 0L) Color.RED else Color.GOLD
            moneyLabel?.color = colorDinero
            moneySymbolLabel?.color = colorDinero
        }

        if (cachedTotalAlumnos != lastStudents) {
            lastStudents = cachedTotalAlumnos
            alumnosLabel?.setText(formatAlumnos(lastStudents))
        }

        if (rivalActivo && cachedCuota != lastCuota) {
            lastCuota = cachedCuota
            rivalShareLabel?.setText("Tú $lastCuota% | Rival ${100 - lastCuota}%")
        }

        val progresoEdificios = if (cachedTotalMaxLevel > 0) {
            ((cachedCurrentLevel.toFloat() / cachedTotalMaxLevel) * 100).toInt().coerceIn(0, 100)
        } else 0
        val reputation = GameState.reputacionTotal(progresoEdificios)

        if (reputation != lastReputation) {
            lastReputation = reputation
            reputationLabel?.setText("$lastReputation%")
            reputationLabel?.color = when {
                reputation >= 80 -> Color.GOLD
                reputation >= 50 -> Color.YELLOW
                else             -> Color.WHITE
            }
        }

        val numDecos = DecoracionRepository.cantidadCompradas()
        val felicidad = CampusPopularidadManager.indiceFelicidad()
        if (numDecos != lastDecoCount || felicidad != lastFelicidad) {
            lastDecoCount = numDecos
            lastFelicidad = felicidad
            val bonoPct = CampusPopularidadManager.bonoPopularidadPct()
            val animo = CampusPopularidadManager.estadoAnimo()
            animoCampusBtn?.let { btn ->
                btn.setText("Ánimo: ${animo.etiqueta} ($felicidad%) | +$bonoPct% Pop.")
                btn.color = when (animo) {
                    EstadoAnimoEstudiantil.ENTUSIASTA  -> Color.GREEN
                    EstadoAnimoEstudiantil.SATISFECHO  -> Color.CYAN
                    EstadoAnimoEstudiantil.INCONFORME  -> Color.ORANGE
                    EstadoAnimoEstudiantil.RIESGO_PARO -> Color.SALMON
                }
            }
        }

        // Actualizar barra y etiqueta del ciclo escolar en tiempo real
        val segRestantes = cycleTimeController.segundosRestantes()
        val numCiclo = GameState.ciclosJugados + 1
        cycleTimerLabel?.setText(
            if (cycleTimeController.estaPausado) "Ciclo #$numCiclo (PAUSA)"
            else "Ciclo #$numCiclo (${segRestantes}s)"
        )
        cycleProgressFill?.let { fill ->
            fill.width = cycleBarMaxWidth * cycleTimeController.progreso()
            fill.color = when (cycleTimeController.velocidadActual) {
                VelocidadCiclo.PAUSA  -> Color.ORANGE
                VelocidadCiclo.RAPIDO -> Color.GOLD
                VelocidadCiclo.NORMAL -> Color.CYAN
            }
        }
    }

    // ── Ciclo de vida: guardar al pausar la app o salir de la partida ─
    /** La app pasa a segundo plano (botón Home, llamada, cambiar de app). */
    override fun pause() {
        super.pause()
        if (modoCarga) autoGuardado.guardarAhora()
    }

    /** Se sale de la partida (menú principal o botón Atrás). */
    override fun hide() {
        super.hide()
        if (modoCarga) autoGuardado.guardarAhora()
    }

    // ── Resize / Dispose ──────────────────────────────────────────────
    override fun resize(width: Int, height: Int) {
        super.resize(width, height)
        dialogoActor?.setSize(stage.width, stage.height)
        camera.viewportWidth  = width.toFloat()
        camera.viewportHeight = height.toFloat()
        camera.update()
    }

    override fun dispose() {
        super.dispose()
        backgroundTexture.dispose()
        menuIconTexture.dispose()
        highlightTexture.dispose()
        bubbleTexture.dispose()
        worldFont.dispose()
        labelBgTexture.dispose()
        buildingTextureCache.values.forEach { it?.dispose() }
        buildingTextureCache.clear()
        decoracionTextureCache.values.forEach { it?.dispose() }
        decoracionTextureCache.clear()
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
                    targetCameraPos.set(-436f, 1360f, 0f)
                    camera.zoom = 6f
                    tutorialHighlightPos = null
                },
                Dialogo("Ing. Cárdenas", "Mira arriba a la izquierda. Ese es tu Presupuesto. Úsalo sabiamente para expandir el campus.", "sprite_explicando.png"),
                Dialogo("Ing. Cárdenas", "A su lado verás el número de Alumnos. Entre más y mejores edificios tengas, más estudiantes atraerás.", "sprite_hablando.png"),
                Dialogo("Ing. Cárdenas", "La Reputación indica el progreso global de tu institución. ¡Tu meta es alcanzar el 100%!", "sprite_serio.png"),
                Dialogo("Ing. Cárdenas", "Para crecer, simplemente toca cualquier edificio o terreno en el mapa.", "sprite_hablando.png") {
                    posEscom?.let {
                        targetCameraPos.set(it.x, it.y, 0f)
                        initialZoom = 3f; camera.zoom = 3f
                        tutorialHighlightPos = it
                    }
                },
                Dialogo("Ing. Cárdenas", "Al tocar un lugar como la ESCOM, se abrirá una ventana para comprarlo o subirlo de nivel.", "sprite_explicando.png"),
                Dialogo("Ing. Cárdenas", "Subir de nivel un edificio aumenta su capacidad de alumnos y la reputación de la escuela.", "sprite_hablando.png") {
                    posDireccion?.let {
                        targetCameraPos.set(it.x, it.y, 0f)
                        initialZoom = 4f; camera.zoom = 4f
                        tutorialHighlightPos = it
                    }
                },
                Dialogo("Ing. Cárdenas", "No olvides explorar todo el campus arrastrando el dedo y haciendo zoom.", "sprite_saludando.png") {
                    targetCameraPos.set(-436f, 1360f, 0f)
                    initialZoom = 5f; camera.zoom = 5f
                    tutorialHighlightPos = null
                },
                Dialogo("Ing. Cárdenas", "Y recuerda: con '★ Decorar Campus' podrás colocar símbolos politécnicos para atraer más aspirantes y evitar huelgas.", "sprite_explicando.png"),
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
        val detalle = if (esGasto && GameState.dinero == 0L) {
            "${signo}\$${formatMoney(cantidad)} (¡FONDOS EN CERO!) — ${evento.descripcion}"
        } else {
            "${signo}\$${formatMoney(cantidad)} — ${evento.descripcion}"
        }
        eventTituloLabel?.setText(evento.titulo)
        eventTituloLabel?.setColor(if (esGasto) Color.RED else Color.GREEN)
        eventEfectoLabel?.setText(detalle)
        eventEfectoLabel?.setColor(if (esGasto) Color.RED else Color.GREEN)
        toast.clearActions()
        toast.color.a = 0f
        toast.invalidateHierarchy(); toast.pack()
        toast.setPosition((stage.width - toast.width) / 2f, stage.height * 0.22f)
        toast.addAction(Actions.sequence(
            Actions.fadeIn(0.25f), Actions.delay(5f), Actions.fadeOut(0.4f)
        ))
    }

    // ── Eventos de decisión ───────────────────────────────────────────
    private fun mostrarDecision(evento: DecisionEvent) {
        currentInfoWindow?.remove()
        currentInfoWindow = null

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
