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
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import com.badlogic.gdx.scenes.scene2d.actions.Actions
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
import io.moviles.IPN_Tycoon.engine.OpcionDecision
import io.moviles.IPN_Tycoon.engine.VelocidadCiclo
import io.moviles.IPN_Tycoon.engine.Resultado
import io.moviles.IPN_Tycoon.engine.RivalEngine
import io.moviles.IPN_Tycoon.rival.MercadoAlumnos
import io.moviles.IPN_Tycoon.rival.RivalAccion
import io.moviles.IPN_Tycoon.rival.RivalAgent
import io.moviles.IPN_Tycoon.rival.RivalState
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
    /** Centro de los edificios del mapa; destino del botón "centrar campus". */
    private val centroCampus = Vector3(-436f, 1360f, 0f)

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

    /** Fuente de etiquetas y montos sobre el mapa (Fredoka con contorno, en unidades de mundo). */
    private val worldFont: BitmapFont by lazy {
        // Fuente propia (no la del skin): aquí se cambia su escala y su color.
        val gen = com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator(
            "fuentes/FredokaOne-Regular.ttf".toInternalFile()
        )
        gen.generateFont(com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 56
            color = Color.WHITE
            borderWidth = 4f
            borderColor = Color(0.10f, 0.12f, 0.20f, 1f)
            minFilter = Texture.TextureFilter.Linear
            magFilter = Texture.TextureFilter.Linear
            characters = com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.DEFAULT_CHARS + "¡¿"
        }).also { gen.dispose() }.apply {
            data.setScale(1.2f)
            setUseIntegerPositions(false)
        }
    }

    // ── Estilo visual tycoon: paneles, íconos y decoración del campus ──
    private val estilo = EstiloVisual()
    private val ambientacion = AmbientacionCampus()
    private var ambientacionGenerada = false
    private val ambientacionVisible = com.badlogic.gdx.utils.Array<AmbientacionCampus.Pieza>(false, 256)

    /** Etiqueta flotante de edificio en venta: píldora redondeada (se dibuja en el mundo). */
    private val etiquetaMundo: com.badlogic.gdx.graphics.g2d.NinePatch by lazy {
        val base = estilo.panel(Color(0.11f, 0.13f, 0.24f, 0.82f), Color(1f, 0.80f, 0.20f, 0.95f), radio = 14, grosorBorde = 3)
        // Copia propia: escalar el 9-patch compartido deformaría los paneles del HUD.
        com.badlogic.gdx.graphics.g2d.NinePatch(base.patch).apply { scale(4f, 4f) }
    }
    private val loteTexture: Texture by lazy { texturaDeco("lote") }
    private val letreroTexture: Texture by lazy { texturaDeco("letrero_venta") }

    // ── Construcción animada y ciclo de día y noche ──
    private val construcciones = ConstruccionAnimada()
    private val cicloDia = CicloDiaNoche()
    private val andamioTexture: Texture by lazy { texturaDeco("andamio") }
    private val haloTexture: Texture by lazy { texturaDeco("halo") }
    private val farolesVisibles = com.badlogic.gdx.utils.Array<AmbientacionCampus.Pieza>(false, 64)
    /** Barra de obra en unidades de mundo (copias propias: se escalan sin afectar al HUD). */
    private val barraFondo: com.badlogic.gdx.graphics.g2d.NinePatch by lazy {
        com.badlogic.gdx.graphics.g2d.NinePatch(estilo.panel(Color(0.11f, 0.13f, 0.24f, 0.92f),
            Color(0.03f, 0.04f, 0.10f, 1f), radio = 8).patch).apply { scale(4f, 4f) }
    }
    private val barraRelleno: com.badlogic.gdx.graphics.g2d.NinePatch by lazy {
        com.badlogic.gdx.graphics.g2d.NinePatch(estilo.panel(Color.valueOf("5ca642"), radio = 5).patch)
            .apply { scale(4f, 4f) }
    }

    private fun texturaDeco(nombre: String): Texture =
        Texture("Mapa/Ambientacion/$nombre.png".toInternalFile(), true).apply {
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }

    // ── Diálogo ───────────────────────────────────────────────────────
    private var dialogoActor: DialogoActor? = null
    private var currentInfoWindow: BuildingInfoWindow? = null
    private val backgroundTexture: Texture by lazy {
        Texture("background.png".toInternalFile()).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }
    private var backgroundImage: Image? = null

    // ── HUD ───────────────────────────────────────────────────────────
    private var moneyLabel:         Label? = null
    private var alumnosLabel:       Label? = null
    private var reputationLabel:    Label? = null
    private var cycleTimerLabel:    Label? = null
    private var cycleStateLabel:    Label? = null
    private var cycleProgressFill:  Image? = null
    private var speedIcon:          Image? = null
    private var speedLabel:         Label? = null
    private var rivalPanel:         Table? = null
    private val cycleBarMaxWidth:   Float = 96f
    private var lastMoney:          Long = -1
    private var lastStudents:       Int = -1
    private var lastReputation:     Int = -1
    private var lastSegundos:       Int = -1
    private var lastCiclo:          Int = -1
    private var lastPausado:        Boolean? = null
    private var lastFase:           CicloDiaNoche.Fase? = null
    private var faseIcon:           Image? = null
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
        lastRivalActivo = null
        lastSegundos   = -1
        lastCiclo      = -1
        lastPausado    = null
        lastFase       = null
        construcciones.limpiar()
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
                                construcciones.iniciar(propId, nivelAnterior = propiedad.nivel - 1)
                                Gdx.app.log("GAME", "${propiedad.nombre} → nivel ${propiedad.nivel}")
                            }
                            currentInfoWindow?.show(stage)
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

        // De atrás hacia adelante: así se intercalan bien con los árboles al pintar.
        renderEntries.sortByDescending { it.bWorldY }
        if (renderEntries.isNotEmpty()) {
            centroCampus.set(
                renderEntries.map { it.bWorldX }.average().toFloat(),
                renderEntries.map { it.bWorldY }.average().toFloat(),
                0f
            )
        }
        generarAmbientacion()

        // Precalcular acumuladores para el HUD
        recalcularHUDCache()
    }

    /** Terreno (rombo isométrico) que ocupa el edificio a nivel de suelo. */
    private fun terreno(entry: RenderEntry): AmbientacionCampus.Rombo {
        val semiAncho = entry.propiedad.renderW * 0.5f
        return AmbientacionCampus.Rombo(entry.bWorldX, entry.bWorldY + semiAncho * 0.5f, semiAncho, semiAncho * 0.5f)
    }

    private fun generarAmbientacion() {
        if (ambientacionGenerada) return
        val m = map ?: return
        // Toda capa de lotes ("Logica_Clics", "Logica_Decoraciones", …) queda libre de
        // árboles y mobiliario, así no se tapan edificios ni lotes que agreguen otros módulos.
        val zonas = (0 until m.layers.count)
            .map { m.layers[it] }
            .filter { it.name?.startsWith("Logica_") == true }
            .flatMap { it.objects.filterIsInstance<RectangleMapObject>() }
            .map { Rectangle(it.rectangle).apply { x -= 64f; y -= 64f; width += 128f; height += 128f } }
        try {
            ambientacion.generar(m, zonas, renderEntries.map { terreno(it) })
            ambientacionGenerada = true
        } catch (e: Exception) {
            Gdx.app.error("AMBIENTACION", "No se pudo generar la ambientación: ${e.message}")
        }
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
        val toastBg       = estilo.panel(EstiloVisual.PANEL, EstiloVisual.PANEL_BORDE, radio = 12)

        moneyLabel   = Label(formatMoney(GameState.dinero), goldStyle)
        alumnosLabel = Label(formatAlumnos(GameState.alumnosTotales), cyanStyle)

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
        val eventBg = estilo.panel(Color(0.20f, 0.10f, 0.38f, 0.90f), EstiloVisual.MORADO, radio = 12)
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
            background = estilo.panel(Color(0.32f, 0.08f, 0.10f, 0.90f), EstiloVisual.SALMON, radio = 12)
            pad(8f, 16f, 8f, 16f)
            add(rivalToastLabel)
            pack()
            color.a = 0f
            setPosition((sw - width) / 2f, sh * 0.30f)
        }
        stage.addActor(rivalToastTable)

        // Tamaños propios de Fredoka (setFontScale pisaría la escala de la fuente).
        val blanco = Label.LabelStyle(EstiloUI.fuente(18), Color.WHITE)
        moneyLabel?.style = blanco
        alumnosLabel?.style = blanco
        reputationLabel = Label("0%", blanco)
        rivalShareLabel = Label("", Label.LabelStyle(EstiloUI.fuente(16), Color.WHITE))

        // ── Columna izquierda: recursos + reloj del ciclo escolar ──
        val rival = pastilla("ic_rival", EstiloVisual.SALMON, rivalShareLabel!!, 0f)
        rivalPanel = rival
        val recursos = Table().apply {
            defaults().left().padBottom(6f)
            add(Table().apply {
                add(pastilla("ic_dinero", EstiloVisual.VERDE_DINERO, moneyLabel!!, 112f)).padRight(6f)
                add(pastilla("ic_reputacion", EstiloVisual.ORO, reputationLabel!!, 72f))
            }).row()
            add(Table().apply {
                add(pastilla("ic_alumnos", EstiloVisual.AZUL_ALUMNOS, alumnosLabel!!, 112f)).padRight(6f)
                add(rival)
            }).row()
            add(panelReloj(skin, font)).padTop(2f).row()
        }

        // ── Columna derecha: menú y velocidad ──
        val botonMenu = botonIcono("ic_menu", 28f) {
            PauseMenuWindow(game) {
                // Antes de modoCarga = false: hide() ya no guardaría.
                autoGuardado.guardarAhora()
                modoCarga = false
                game.setScreen<SeleccionPartida>()
            }.also { EstiloUI.adaptarBotones(it) }.show(stage)
        }
        speedIcon = Image(estilo.icono("ic_play")).apply { color = EstiloVisual.MORADO; setScaling(Scaling.fit) }
        speedLabel = Label("1x", Label.LabelStyle(EstiloUI.fuente(12), EstiloVisual.TEXTO_OSCURO))
        val botonVelocidad = Table().apply {
            background = estilo.boton(EstiloVisual.BOTON_CLARO, EstiloVisual.BOTON_BORDE)
            touchable = com.badlogic.gdx.scenes.scene2d.Touchable.enabled
            add(speedIcon).size(22f).padTop(2f).row()
            add(speedLabel).padTop(-2f)
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    actualizarBotonVelocidad(cycleTimeController.alternarVelocidad())
                }
            })
        }
        actualizarBotonVelocidad(cycleTimeController.velocidadActual)
        // Centrar campus y zoom van en la misma columna: las esquinas de abajo
        // quedan libres para barras o botones de otros módulos.
        val botonCentrar = botonIcono("ic_centrar", 28f, EstiloVisual.BOTON_NARANJA,
            EstiloVisual.BOTON_NARANJA_BORDE, Color.WHITE) {
            targetCameraPos.set(centroCampus)
            camera.zoom = 6f; initialZoom = 6f
        }
        val derecha = Table().apply {
            defaults().size(50f).padBottom(6f)
            add(botonMenu).row()
            add(botonVelocidad).padBottom(14f).row()
            add(botonCentrar).row()
            add(botonIcono("ic_zoom_mas", 22f) { aplicarZoom(0.8f) }).size(44f).row()
            add(botonIcono("ic_zoom_menos", 22f) { aplicarZoom(1.25f) }).size(44f).row()
        }

        val hudTable = Table().apply {
            setFillParent(true)
            pad(10f)
            add(recursos).top().left().expand()
            add(derecha).top().right()
        }
        stage.addActor(hudTable)
    }

    /** Píldora oscura con ícono de color y valor, como las barras de recursos de los tycoon. */
    private fun pastilla(icono: String, tinte: Color, valor: Label, anchoMin: Float): Table = Table().apply {
        background = estilo.panel(EstiloVisual.PANEL, EstiloVisual.PANEL_BORDE, radio = 12)
        pad(4f, 6f, 4f, 10f)
        add(Image(estilo.icono(icono)).apply { color = tinte; setScaling(Scaling.fit) }).size(22f).padRight(6f)
        add(valor).left().minWidth((anchoMin - 44f).coerceAtLeast(0f))
    }

    /** Reloj del ciclo: tarjeta clara con tiempo y barra, y etiqueta morada debajo. */
    private fun panelReloj(skin: com.badlogic.gdx.scenes.scene2d.ui.Skin, font: BitmapFont): Table {
        cycleTimerLabel = Label("Ciclo #1", Label.LabelStyle(EstiloUI.fuente(15), EstiloVisual.TEXTO_OSCURO))
        cycleStateLabel = Label("Ciclo escolar", Label.LabelStyle(EstiloUI.fuente(12), Color.WHITE))

        val barra = com.badlogic.gdx.scenes.scene2d.Group().apply { setSize(cycleBarMaxWidth, 7f) }
        barra.addActor(Image(estilo.panel(Color(0.84f, 0.83f, 0.90f, 1f), radio = 3)).apply {
            setBounds(0f, 0f, cycleBarMaxWidth, 7f)
        })
        cycleProgressFill = Image(estilo.panel(Color.WHITE, radio = 3)).apply {
            color = EstiloVisual.MORADO
            setBounds(0f, 0f, 0f, 7f)
        }
        barra.addActor(cycleProgressFill)

        val tarjeta = Table().apply {
            background = estilo.boton(EstiloVisual.BOTON_CLARO, EstiloVisual.BOTON_BORDE, radio = 10)
            pad(4f, 8f, 7f, 10f)
            add(Image(estilo.icono("ic_reloj")).apply { color = EstiloVisual.MORADO; setScaling(Scaling.fit) })
                .size(22f).padRight(6f)
            add(Table().apply {
                add(cycleTimerLabel).left().row()
                add(barra).size(cycleBarMaxWidth, 7f).left().padTop(2f)
            })
        }
        val etiqueta = Table().apply {
            background = estilo.panel(EstiloVisual.MORADO, EstiloVisual.MORADO_OSC, radio = 6)
            pad(1f, 8f, 2f, 8f)
            faseIcon = Image(estilo.icono("ic_sol")).apply { color = EstiloVisual.ORO; setScaling(Scaling.fit) }
            add(faseIcon).size(12f).padRight(4f)
            add(cycleStateLabel)
        }
        return Table().apply {
            add(tarjeta).left().row()
            add(etiqueta).left().padTop(-3f)
        }
    }

    /** Botón cuadrado con relieve y un ícono centrado. */
    private fun botonIcono(
        icono: String,
        tamIcono: Float,
        fondo: Color = EstiloVisual.BOTON_CLARO,
        borde: Color = EstiloVisual.BOTON_BORDE,
        tinte: Color = EstiloVisual.MORADO,
        alTocar: () -> Unit
    ): Table = Table().apply {
        background = estilo.boton(fondo, borde)
        touchable = com.badlogic.gdx.scenes.scene2d.Touchable.enabled
        add(Image(estilo.icono(icono)).apply { color = tinte; setScaling(Scaling.fit) }).size(tamIcono).padBottom(3f)
        addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) = alTocar()
        })
    }

    private fun actualizarBotonVelocidad(vel: VelocidadCiclo) {
        val (icono, tinte) = when (vel) {
            VelocidadCiclo.NORMAL -> "ic_play" to EstiloVisual.MORADO
            VelocidadCiclo.RAPIDO -> "ic_rapido" to Color(0.10f, 0.62f, 0.85f, 1f)
            VelocidadCiclo.PAUSA  -> "ic_pausa" to Color(0.92f, 0.45f, 0.10f, 1f)
        }
        speedIcon?.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(estilo.icono(icono))
        speedIcon?.color = tinte
        speedLabel?.setText(vel.etiqueta)
    }

    private fun aplicarZoom(factor: Float) {
        camera.zoom = (camera.zoom * factor).coerceIn(1f, maxZoom)
        initialZoom = camera.zoom
    }

    // ── Render ────────────────────────────────────────────────────────
    override fun render(delta: Float) {
        if (modoCarga) {
            // Fuera de los tiles se ve césped, no un vacío negro.
            cicloDia.actualizar(GameState.ciclosJugados, cycleTimeController.progreso())
            val c = EstiloVisual.CESPED
            val t = cicloDia.tinte
            clearScreen(c.r * t.r, c.g * t.g, c.b * t.b, 1f)
        } else {
            clearScreen(0f, 0f, 0f, 1f)
        }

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
        val luz = cicloDia.tinte
        // El renderer de tiles usa el color del batch: así el mapa también cambia de luz.
        r.batch.color = luz
        r.render(layerIndicesToRender)

        r.batch.begin()
        try {
            r.batch.color = luz

            val drawLabels    = zoom <= maxZoomForLabels
            val useSmallScale = zoom > maxZoomForFullBuildings

            // ====================== ANDADORES (a ras de suelo) ======================
            ambientacion.sueloVisible(screenRect, ambientacionVisible)
            for (i in 0 until ambientacionVisible.size) {
                val s = ambientacionVisible[i]
                r.batch.draw(s.textura, s.x - s.ancho / 2f, s.y - s.alto / 2f, s.ancho, s.alto)
            }

            // ====================== TERRENOS EN VENTA (a ras de suelo) ======================
            for (entry in renderEntries) {
                val p = entry.propiedad
                if (p.comprada || RivalState.posee(p.id)) continue
                val t = terreno(entry)
                val w = t.semiAncho * 1.3f
                val h = w * 0.5f
                if (!isVisible(t.cx, t.cy, w, h)) continue
                r.batch.draw(loteTexture, t.cx - w / 2f, t.cy - h / 2f, w, h)
                val lw = (p.renderW * 0.14f).coerceIn(420f, 900f)
                val lh = lw * 150f / 140f
                r.batch.draw(letreroTexture, t.cx - lw / 2f, t.cy - lh * 0.15f, lw, lh)
            }

            // ============ EDIFICIOS Y DECORACIÓN, de atrás hacia adelante ============
            // renderEntries ya viene ordenado por bWorldY descendente; la decoración visible
            // también, así que basta con mezclar las dos listas.
            ambientacion.visibles(screenRect, incluirMenores = zoom <= maxZoomForLabels, salida = ambientacionVisible)
            var iDeco = 0
            for (entry in renderEntries) {
                while (iDeco < ambientacionVisible.size && ambientacionVisible[iDeco].y > entry.bWorldY) {
                    dibujarPieza(r.batch, ambientacionVisible[iDeco++])
                }
                dibujarEdificio(r.batch, entry, zoom, useSmallScale)
            }
            while (iDeco < ambientacionVisible.size) dibujarPieza(r.batch, ambientacionVisible[iDeco++])

            // ====================== LUZ DE LOS FAROLES (de noche) ======================
            val noche = cicloDia.noche
            if (noche > 0.02f && farolesVisibles.size > 0) {
                r.batch.setBlendFunction(com.badlogic.gdx.graphics.GL20.GL_SRC_ALPHA, com.badlogic.gdx.graphics.GL20.GL_ONE)
                for (i in 0 until farolesVisibles.size) {
                    val f = farolesVisibles[i]
                    // Charco de luz en el suelo y resplandor en la lámpara
                    r.batch.setColor(1f, 0.82f, 0.45f, 0.45f * noche)
                    r.batch.draw(haloTexture, f.x - 300f, f.y - 130f, 600f, 300f)
                    r.batch.setColor(1f, 0.88f, 0.55f, 0.85f * noche)
                    r.batch.draw(haloTexture, f.x - 110f, f.y + f.alto * 0.86f - 110f, 220f, 220f)
                }
                r.batch.setBlendFunction(com.badlogic.gdx.graphics.GL20.GL_SRC_ALPHA, com.badlogic.gdx.graphics.GL20.GL_ONE_MINUS_SRC_ALPHA)
            }
            farolesVisibles.clear()

            // ====================== BARRAS DE OBRA ======================
            r.batch.color = Color.WHITE
            for (obra in construcciones.enCurso) {
                val e = renderEntries.find { it.propiedad.id == obra.propId } ?: continue
                val prog = construcciones.progreso(obra.propId) ?: continue
                val bw = (e.propiedad.renderW * 0.40f).coerceIn(1400f, 2400f)
                val bh = 200f
                val bx = e.bWorldX - bw / 2f
                val by = e.bWorldY + e.propiedad.renderH * 0.55f
                if (!isVisible(e.bWorldX, by, bw, bh)) continue
                barraFondo.draw(r.batch, bx, by, bw, bh)
                val margen = 26f
                val relleno = ((bw - margen * 2f) * prog).coerceAtLeast(90f)
                barraRelleno.draw(r.batch, bx + margen, by + margen, relleno, bh - margen * 2f)
                // Reloj y segundos restantes a la izquierda de la barra
                r.batch.color = EstiloVisual.ORO
                r.batch.draw(estilo.icono("ic_reloj"), bx - 250f, by - 15f, 230f, 230f)
                r.batch.color = Color.WHITE
                val escalaFuente = worldFont.data.scaleX
                worldFont.data.setScale(2.4f)
                worldFont.color = Color.WHITE
                glyph.setText(worldFont, "${construcciones.segundosRestantes(obra.propId)}s")
                worldFont.draw(r.batch, glyph, e.bWorldX - glyph.width / 2f, by + bh / 2f + glyph.height / 2f)
                worldFont.data.setScale(escalaFuente)
            }

            // ====================== ETIQUETAS (solo si cerca) ======================
            if (drawLabels) {
                // PASO B: Fondos de etiquetas (no comprados)
                r.batch.color = Color.WHITE
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada || RivalState.posee(entry.propiedad.id)) continue
                    // Culling 2D usando coordenadas de la ETIQUETA
                    if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW * 0.9f, entry.nameBgH * 0.9f)) continue
                    etiquetaMundo.draw(
                        r.batch,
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
                if (construcciones.obra(entry.propiedad.id) != null) continue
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

    private fun dibujarPieza(batch: com.badlogic.gdx.graphics.g2d.Batch, p: AmbientacionCampus.Pieza) {
        batch.draw(p.textura, p.x - p.ancho / 2f, p.y, p.ancho, p.alto)
        if (p.farol) farolesVisibles.add(p)
    }

    private fun dibujarEdificio(
        batch: com.badlogic.gdx.graphics.g2d.Batch,
        entry: RenderEntry,
        zoom: Float,
        useSmallScale: Boolean
    ) {
        val p = entry.propiedad
        val rivalNivel = if (p.comprada) 0 else RivalState.nivel(p.id)
        if (!p.comprada && rivalNivel == 0) return

        val tex = (if (rivalNivel > 0) rivalTexture(p, rivalNivel) else entry.cachedTex) ?: return

        // Culling 2D usando coordenadas del EDIFICIO
        if (!isVisible(entry.bWorldX, entry.bWorldY, p.renderW, p.renderH)) return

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

        val luz = cicloDia.tinte
        val prog = if (rivalNivel == 0) construcciones.progreso(p.id) else null
        if (prog != null) {
            // Obra: nivel anterior completo, el nuevo "crece" de abajo hacia arriba, y andamio encima.
            val anterior = construcciones.obra(p.id)?.nivelAnterior ?: 0
            if (anterior > 0) texturaNivel(p, anterior)?.let { batch.draw(it, drawX, drawY, w, h) }
            val srcH = (tex.height * prog).toInt()
            if (srcH > 0) batch.draw(tex, drawX, drawY, w, h * srcH / tex.height,
                0, tex.height - srcH, tex.width, srcH, false, false)
            val aw = w * 0.86f
            val ah = aw * 420f / 512f * 0.85f
            batch.draw(andamioTexture, entry.bWorldX - aw / 2f, drawY, aw, ah)
            return
        }

        if (rivalNivel > 0) batch.setColor(luz.r, luz.g * 0.55f, luz.b * 0.55f, 1f)
        batch.draw(tex, drawX, drawY, w, h)
        if (rivalNivel > 0) batch.color = luz
    }

    /** Textura de un nivel concreto del edificio (cacheada). */
    private fun texturaNivel(p: Propiedad, nivel: Int): Texture? {
        val prefix = p.texturePrefix ?: return null
        val key = "${prefix}lvl$nivel"
        return buildingTextureCache[key] ?: run {
            val file = "Mapa/Edificios/$key.png".toInternalFile()
            (if (file.exists()) Texture(file) else null).also { buildingTextureCache[key] = it }
        }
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
        }

        // Actualizar ciclos independientes por edificio respetando la velocidad seleccionada (1x / 2x / PAUSA)
        if (!bloqueado && !cycleTimeController.estaPausado) {
            val completados = BuildingIncomeManager.actualizar(delta * cycleTimeController.velocidadActual.multiplicador)
            if (completados.isNotEmpty()) {
                hudDirty = true
            }
            // Las obras avanzan con la velocidad del juego (se detienen en pausa)
            for (obra in construcciones.actualizar(delta * cycleTimeController.velocidadActual.multiplicador)) {
                renderEntries.find { it.propiedad.id == obra.propId }?.let { e ->
                    floatingEffects.add(FloatingRevenueEffect("¡Listo!", e.bWorldX, e.bWorldY + e.propiedad.renderH * 0.75f))
                }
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
            rivalPanel?.isVisible = rivalActivo
        }

        if (hudDirty) recalcularHUDCache()

        if (GameState.dinero != lastMoney) {
            lastMoney = GameState.dinero
            moneyLabel?.setText(formatMoney(lastMoney))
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

        // Actualizar reloj y barra del ciclo escolar en tiempo real (solo si cambian)
        val segRestantes = cycleTimeController.segundosRestantes()
        val numCiclo = GameState.ciclosJugados + 1
        val pausado = cycleTimeController.estaPausado
        val fase = cicloDia.fase
        if (segRestantes != lastSegundos || numCiclo != lastCiclo || pausado != lastPausado || fase != lastFase) {
            lastSegundos = segRestantes; lastCiclo = numCiclo; lastPausado = pausado; lastFase = fase
            faseIcon?.drawable = com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(
                estilo.icono(if (fase.deNoche) "ic_luna" else "ic_sol"))
            faseIcon?.color = if (fase.deNoche) Color(0.80f, 0.86f, 1f, 1f) else EstiloVisual.ORO
            cycleTimerLabel?.setText("Ciclo #$numCiclo   0:${segRestantes.toString().padStart(2, '0')}")
            cycleStateLabel?.setText(if (pausado) "En pausa" else fase.nombre)
        }
        cycleProgressFill?.let { fill ->
            fill.width = cycleBarMaxWidth * cycleTimeController.progreso()
            fill.color = when (cycleTimeController.velocidadActual) {
                VelocidadCiclo.PAUSA  -> Color(0.92f, 0.45f, 0.10f, 1f)
                VelocidadCiclo.RAPIDO -> Color(0.10f, 0.62f, 0.85f, 1f)
                VelocidadCiclo.NORMAL -> EstiloVisual.MORADO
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
        highlightTexture.dispose()
        bubbleTexture.dispose()
        worldFont.dispose()
        loteTexture.dispose()
        letreroTexture.dispose()
        andamioTexture.dispose()
        haloTexture.dispose()
        ambientacion.dispose()
        estilo.dispose()
        buildingTextureCache.values.forEach { it?.dispose() }
        buildingTextureCache.clear()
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
