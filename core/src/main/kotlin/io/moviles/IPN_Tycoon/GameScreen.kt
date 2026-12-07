package io.moviles.IPN_Tycoon

import io.moviles.IPN_Tycoon.rendering.IsometricObjectLayerRenderer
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
import com.badlogic.gdx.math.Interpolation
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import com.badlogic.gdx.utils.viewport.ExtendViewport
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
import io.moviles.IPN_Tycoon.engine.GestorCuadrillas
import io.moviles.IPN_Tycoon.engine.HudMetricsHelper
import io.moviles.IPN_Tycoon.engine.ProgressiveMoneyCounter
import io.moviles.IPN_Tycoon.engine.TiemposDeObra
import io.moviles.IPN_Tycoon.engine.Trabajo
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.OpcionDecision
import io.moviles.IPN_Tycoon.engine.CicloDiaNoche
import io.moviles.IPN_Tycoon.engine.RegistroDia
import io.moviles.IPN_Tycoon.engine.Resultado
import io.moviles.IPN_Tycoon.engine.RivalEngine
import io.moviles.IPN_Tycoon.engine.VelocidadCiclo
import io.moviles.IPN_Tycoon.rival.MercadoAlumnos
import io.moviles.IPN_Tycoon.rival.RivalAccion
import io.moviles.IPN_Tycoon.rival.RivalAgent
import io.moviles.IPN_Tycoon.rival.RivalState
import io.moviles.IPN_Tycoon.theme.AtardecerThemeUi
import io.moviles.IPN_Tycoon.theme.ThemeManager
import io.moviles.IPN_Tycoon.ui.CoinCollectionAnimator
import io.moviles.IPN_Tycoon.ui.ColoresReputacion
import io.moviles.IPN_Tycoon.ui.MoneyInfoWindow
import io.moviles.IPN_Tycoon.ui.ReputationInfoWindow
import io.moviles.IPN_Tycoon.ui.StudentsInfoWindow
import ktx.actors.onChange
import ktx.app.clearScreen
import ktx.assets.toInternalFile
import ktx.scene2d.*

class GameScreen(game: Main) : BaseScreen(game, ExtendViewport(800f, 480f)) {

    // EDU_PASO4_MAIN_V1: recursos audiovisuales y progreso independientes del mapa V7/V3.
    private val audioAmbiente = AudioAmbiente()
    private val caminantesCampus = CaminantesCampus()
    private val animacionesCampus = AnimacionesCampus() // EDU_ANIMACIONES_CAMPUS_V4
    private var avisoMuerteVisible = false
    private var energyLabel: Label? = null
    private var healthLabel: Label? = null
    private var energyProgress: ProgressBar? = null
    private var healthProgress: ProgressBar? = null
    private var knowledgeProgress: ProgressBar? = null
    private var lastEnergy = -1
    private var lastHealth = -1
    private var lastXp = -1
    private var tiempoDiagnosticoFPS = 0f

    // El TMX de Android NO contiene las 250,000 celdas de Fondo_pasto.
    // Se dibuja un fondo verde texturizado con una sola llamada a GPU.
    private val pastoDetallado = false
    private var fondoPastoRapido: Texture? = null
    private var fondoPastoIntentado = false
    private var camaraCentradaEnCampus = false

    private val objectLayerRenderer by lazy { map?.let { IsometricObjectLayerRenderer(it) } }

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
    private val cycleDuration     = 30f
    private val cycleTimeController = CycleTimeController(cycleDuration)

    // ── Guardado automático (cada ciclo, al pausar y al salir) ───────
    private val autoGuardado = AutoGuardado(game.saveManager) { ok ->
        if (!ok) Gdx.app.error("AUTOSAVE", "No se pudo guardar automáticamente")
    }

    // ── Ajustes de Optimización ──────────────────────────────────────
    private val maxZoom                = 7.0f
    private val virtualHeight = 480f
    private val maxZoomForLabels       = 4.0f

    init {
        cycleEngine.addListener(economyEngine)
        cycleEngine.addListener(estudiantesEngine)
        cycleEngine.addListener(eventEngine)
        cycleEngine.addListener(decisionEngine)
        cycleEngine.addListener(rivalEngine)
    }

    // ── Mapa ──────────────────────────────────────────────────────────

    private val map: TiledMap? by lazy {
        val ruta = "Mapa/Mapa_Android_Optimizado.tmx"

        try {
            val archivo = Gdx.files.internal(ruta)

            Gdx.app.log(
                "MAP_DEBUG",
                "Existe el archivo TMX: ${archivo.exists()}"
            )

            val mapaCargado = TmxMapLoader().load(ruta)

            Gdx.app.log(
                "MAP_DEBUG",
                "MAPA CARGADO CORRECTAMENTE"
            )

            Gdx.app.log(
                "MAP_DEBUG",
                "Numero de capas: ${mapaCargado.layers.count}"
            )

            for (i in 0 until mapaCargado.layers.count) {
                val capa = mapaCargado.layers[i]

                Gdx.app.log(
                    "MAP_DEBUG",
                    "Capa: ${capa.name} - Visible: ${capa.isVisible}"
                )
            }

            mapaCargado

        } catch (e: Exception) {
            Gdx.app.error(
                "MAP_DEBUG",
                "ERROR AL CARGAR EL MAPA",
                e
            )
            null
        }
    }

    private val renderer: IsometricTiledMapRenderer? by lazy {
        map?.let { IsometricTiledMapRenderer(it) }
    }

    private val layerIndicesToRender: IntArray by lazy {
        val m = map ?: return@lazy intArrayOf()
        (0 until m.layers.count)
            .filter { m.layers[it] is com.badlogic.gdx.maps.tiled.TiledMapTileLayer }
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
    private val missingBuildingTextures = mutableSetOf<String>()

    // OPTIMIZACIÓN: Pre-resolvemos la textura en BuildingRenderInfo para
    // no llamar a getBuildingTexture() cada frame (evita hashmap lookup + lambda)
    // Índice de los archivos reales de Android assets: se crea una sola vez.
    // Android distingue mayúsculas/minúsculas, a diferencia de Windows.
    private fun clavePNG(valor: String): String =
        java.text.Normalizer.normalize(valor, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(java.util.Locale.ROOT)
            .replace(Regex("[^a-z0-9]"), "")

    private val indicesPNG: Map<String, com.badlogic.gdx.files.FileHandle> by lazy {
        val carpeta = Gdx.files.internal("Mapa/Edificios")
        val archivos = carpeta.list().filter {
            it.extension().equals("png", ignoreCase = true)
        }
        Gdx.app.log("TEXTURE", "PNG de edificios detectados en assets: ${archivos.size}")
        archivos.associateBy { clavePNG(it.nameWithoutExtension()) }
    }

    /** Fachada del edificio en [nivel]; el rival la pide con su propio nivel. */
    private fun getBuildingTexture(propiedad: Propiedad, nivel: Int = propiedad.nivel): Texture? {
        val prefix = propiedad.texturePrefix ?: return null
        val key = "${prefix}lvl${nivel}"
        if (buildingTextureCache.containsKey(key)) return buildingTextureCache[key]

        val exacto = Gdx.files.internal("Mapa/Edificios/$key.png")
        val frontal = if (propiedad.id == "Biblioteca" && nivel == 3)
            Gdx.files.internal("Mapa/Edificios/Bibliotecalvl3_frente.png") else null
        val archivo = if (frontal != null && frontal.exists()) frontal
            else if (exacto.exists()) exacto
            else indicesPNG[clavePNG(key)]
        if (archivo == null && nivel > 1) {
            // Falta la fachada de este nivel: se reutiliza la textura del nivel 1
            // en vez de cargar el mismo PNG dos veces en la GPU.
            Gdx.app.error("EDU_TILED_NIVELES", "Falta fachada N${nivel} " +
                "para ${propiedad.id}: $key.png; provisionalmente se muestra N1")
            return getBuildingTexture(propiedad, 1).also { buildingTextureCache[key] = it }
        }
        val tex = try {
            if (archivo != null && archivo.exists()) {
                Texture(archivo).apply {
                    setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                }
            } else null
        } catch (e: Exception) {
            Gdx.app.error("TEXTURE", "No se pudo abrir el PNG de ${propiedad.id}", e)
            null
        }
        if (tex == null && missingBuildingTextures.add(key)) {
            Gdx.app.error("TEXTURE", "FALTA el PNG para ${propiedad.id}: $key.png " +
                "(nivel $nivel); comprueba assets/Mapa/Edificios")
        }
        buildingTextureCache[key] = tex
        return tex
    }

    /** Se carga solo al instalar la decoración: las que no se compran no ocupan memoria. */
    private fun getDecoracionTexture(deco: Decoracion): Texture? =
        decoracionTextureCache.getOrPut(deco.textureName) {
            val archivo = Gdx.files.internal("Mapa/Decoraciones/${deco.textureName}.png")
            if (archivo.exists()) {
                Texture(archivo).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
            } else {
                Gdx.app.error("EDU_DECO", "Falta el PNG de ${deco.id}: Mapa/Decoraciones/${deco.textureName}.png")
                null
            }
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

    // Píldoras de las etiquetas del mapa (#12), con el borde del color de su texto.
    private val pildoraEdificio: NinePatch by lazy { EstiloUI.pildoraMundo(Color(1f, 0.80f, 0.20f, 0.95f)) }
    private val pildoraDecoracion: NinePatch by lazy { EstiloUI.pildoraMundo(Color(0.30f, 0.88f, 1f, 0.95f)) }
    private val pildoraObra: NinePatch by lazy { EstiloUI.pildoraMundo(Color(1f, 0.60f, 0.15f, 0.95f)) }

    /** Etiqueta centrada en ([cx], [cy]); nunca más baja que las esquinas de la píldora, para que no se deforme. */
    private fun dibujarPildora(
        batch: com.badlogic.gdx.graphics.g2d.Batch, pildora: NinePatch, cx: Float, cy: Float, ancho: Float, alto: Float
    ) {
        val w = maxOf(ancho, pildora.totalWidth)
        val h = maxOf(alto, pildora.totalHeight)
        pildora.draw(batch, cx - w / 2f, cy - h / 2f, w, h)
    }

    // ── Diálogo ───────────────────────────────────────────────────────
    private var dialogoActor: DialogoActor? = null
    private var currentInfoWindow: VisWindow? = null
    private var botonObras: TextButton? = null
    private var lastObrasKey = ""
    private var momentoDePausa = 0L
    private var resumenDiaVentana: ResumenDiaWindow? = null

    // EDU_DISENO_UNIFICADO_V3: interior integrado, seguimiento de cámara y
    // gestión disponible para edificios sin PNG de interior (p. ej. Palapas).
    private var interiorAbierto: InteriorOverlay? = null
    private var camaraAnteriorInterior: Vector3? = null
    private var zoomAnteriorInterior: Float? = null
    private var zoomObjetivoInterior: Float? = null

    private fun restaurarCamaraAnteriorInterior() {
        camaraAnteriorInterior?.let { targetCameraPos.set(it) }
        zoomAnteriorInterior?.let {
            zoomObjetivoInterior = it
            initialZoom = it
        }
        camaraAnteriorInterior = null
        zoomAnteriorInterior = null
    }

    // EDU_FIX_INTERIORES_VISIBLES_V6: diagnóstico visible, sin cierre ni
    // deshabilitar compras. Palapas nunca entra aquí desde la gestión.
    private fun avisarInteriorNoDisponible(mensaje: String) {
        try {
            val aviso = com.kotcrab.vis.ui.widget.VisWindow("Interior no disponible")
            aviso.addCloseButton()
            val texto = com.kotcrab.vis.ui.widget.VisLabel(mensaje)
            texto.setWrap(true)
            aviso.add(texto).width(360f).pad(18f)
            aviso.pack()
            aviso.centerWindow()
            stage.addActor(aviso)
            aviso.toFront()
        } catch (fallo: Throwable) {
            Gdx.app.error("EDU_INTERIOR", "V6 no pudo mostrar el aviso: $mensaje", fallo)
        }
    }

    // EDU_FIX_INTERIORES_ANCLAJE_V7: encuadre con margen para controles.
    private fun abrirInterior(propiedad: Propiedad) {
        if (!modoCarga || !propiedad.comprada || propiedad.nivel < 1) return
        val ruta = InteriorAssets.buscar(propiedad)
        if (ruta == null || !Gdx.files.internal(ruta).exists()) {
            Gdx.app.log("EDU_INTERIOR", "V4 sin PNG interior: id=${propiedad.id} nivel=${propiedad.nivel}")
            // No desactivar la mejora: solo avisar del PNG faltante.
            mostrarGestion(propiedad)
            if (propiedad.interiorTexturePrefix != null) {
                avisarInteriorNoDisponible(InteriorAssets.ultimoError ?: "Falta el PNG de nivel ${propiedad.nivel}.")
            }
            return
        }
        val entry = renderEntries.firstOrNull { it.propiedad.id == propiedad.id }
        if (entry == null) {
            mostrarGestion(propiedad)
            return
        }
        if (interiorAbierto != null) cerrarInterior()
        val geometria = geometriaEdificio(entry)
        val centroX = entry.bWorldX + geometria.desplazamientoX
        val centroY = entry.bWorldY + geometria.desplazamientoY + geometria.alto * 0.5f
        val nuevo = InteriorOverlay(
            stage = stage,
            propiedad = propiedad,
            camera = camera,
            edificioCentroX = centroX,
            edificioCentroY = centroY,
            edificioAnchoMundo = geometria.ancho,
            edificioAltoMundo = geometria.alto,
            rotacionExterior = geometria.rotacion ?: entry.bRotation,
            reflejoExteriorX = geometria.reflejoX ?: entry.bFlipX,
            reflejoExteriorY = geometria.reflejoY ?: entry.bFlipY,
            alReto = { mostrarMinijuego(it) },
            alAdministrar = { mostrarGestion(it) },
            alCerrar = {
                objectLayerRenderer?.setInteriorFocus(null)
                interiorAbierto = null
                restaurarCamaraAnteriorInterior()
                audioAmbiente.campus()
            }
        )
        // EDU_FIX_INTERIORES_CRASH_V5: si falla cualquier recurso, conservar
        // la pantalla de gestion, los niveles y la partida actual.
        val interiorVisible = try {
            nuevo.mostrar()
        } catch (fallo: Throwable) {
            Gdx.app.error("EDU_INTERIOR", "V5 fallo de apertura: ${propiedad.id} N${propiedad.nivel}", fallo)
            false
        }
        if (!interiorVisible) {
            Gdx.app.log("EDU_INTERIOR", "V6 apertura fallida; se conserva gestión")
            mostrarGestion(propiedad)
            avisarInteriorNoDisponible(InteriorAssets.ultimoError ?:
                "Falló la creación del interior. Consulta Logcat con filtro EDU_INTERIOR.")
            return
        }
        camaraAnteriorInterior = Vector3(targetCameraPos)
        zoomAnteriorInterior = camera.zoom
        targetCameraPos.set(centroX, centroY, 0f)
        zoomObjetivoInterior = kotlin.math.max(
            geometria.ancho / (camera.viewportWidth * 0.84f),
            geometria.alto / (camera.viewportHeight * 0.73f)
        ).coerceIn(1f, 14f)
        currentInfoWindow?.remove()
        currentInfoWindow = null
        interiorAbierto = nuevo
        objectLayerRenderer?.setInteriorFocus(propiedad.id)
        audioAmbiente.interior(propiedad)
    }

    private fun cerrarInterior(): Boolean {
        val actual = interiorAbierto ?: return false
        actual.cerrar() // Su callback restaura cámara y opacidad.
        return true
    }

    private fun mostrarGestion(propiedad: Propiedad) {
        // Con una obra encargada se abre su detalle en lugar de la ficha (#13).
        if (GestorCuadrillas.trabajo(propiedad.id) != null) {
            abrirObra(propiedad.id)
            return
        }
        currentInfoWindow?.remove()
        val ficha = BuildingInfoWindow(
            propiedad,
            // La compra o mejora queda encargada a una cuadrilla: el edificio cambia al terminar la obra.
            onBuildingChanged = { alCambiarObras() },
            onInteriorRequested = { abrirInterior(it) },
            onChallengeRequested = { mostrarMinijuego(it) },
            onRestRequested = { VentanaDescanso { hudDirty = true }.mostrarEn(stage) },
            onFoodRequested = {
                VentanaComida(it.id == "cafeteria") { hudDirty = true }.mostrarEn(stage)
            }
        )
        currentInfoWindow = ficha
        ficha.show(stage)
    }

    private val backgroundTexture: Texture by lazy {
        Texture("background.png".toInternalFile()).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }
    private var backgroundImage: Image? = null

    private fun mostrarMinijuego(propiedad: Propiedad) {
        MinijuegoWindow(propiedad) { hudDirty = true }.mostrarEn(stage)
    }

    /** La salud del administrador llegó a 0: se borra el slot y se vuelve al menú. */
    private fun mostrarFinPorSalud() {
        if (avisoMuerteVisible) return
        avisoMuerteVisible = true
        cerrarInterior()
        currentInfoWindow?.remove()
        currentInfoWindow = null
        val skin = Scene2DSkin.defaultSkin
        val dialogo = com.kotcrab.vis.ui.widget.VisWindow("Fin de la partida")
        dialogo.isModal = true
        dialogo.add(Label("La salud del administrador llegó a 0. La partida se reiniciará.", skin))
            .width(380f).pad(16f).row()
        val reiniciar = com.badlogic.gdx.scenes.scene2d.ui.TextButton("REINICIAR", skin)
        reiniciar.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                dialogo.remove()
                val slot = GameState.slotActual
                // Sin slot, ningún autoguardado puede reescribir la partida mientras se borra.
                // avisoMuerteVisible sigue en true y mantiene el juego detenido hasta salir.
                GameState.slotActual = 0
                val terminar = {
                    avisoMuerteVisible = false
                    GameState.reset(GameState.presupuestoNuevaPartida())
                    RivalState.reset()
                    PropiedadRepository.resetProgress()
                    modoCarga = false
                    game.setScreen<SeleccionPartida>()
                }
                if (slot in 1..3) game.saveManager.eliminarSlot(slot) { terminar() }
                else terminar()
            }
        })
        dialogo.add(reiniciar).width(230f).pad(12f)
        dialogo.pack()
        dialogo.centerWindow()
        stage.addActor(dialogo)
        dialogo.toFront()
    }

    // ── Icono Menú ────────────────────────────────────────────────────
    private val menuIconTexture: Texture by lazy {
        Texture("menuicon.png".toInternalFile()).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
    }

    // ── HUD ───────────────────────────────────────────────────────────
    private var moneyLabel:       Label? = null
    private var alumnosLabel:     Label? = null
    private var knowledgeLabel:   Label? = null
    private var lastMoney:        Long = -1
    // Saldo que se ve en el HUD: sube conforme llegan las monedas voladoras (#14).
    private val moneyCounter      = ProgressiveMoneyCounter(GameState.dinero)
    private var dineroTarjeta:    Table? = null
    private var activeHudWindow:  VisWindow? = null
    private var lastStudents:     Int = -1
    private var eventTituloLabel: Label? = null
    private var eventEfectoLabel: Label? = null
    private var eventTable:       Table? = null
    private var reputationLabel:  Label? = null
    private var lastReputation:   Int = -1
    private var cycleTimerLabel:  Label? = null
    private var lastCycleKey:     Int = -1
    private var cycleProgressFill: Image? = null
    private var speedButton:      TextButton? = null
    private val cycleBarMaxWidth: Float = 110f
    private var rivalShareLabel:  Label? = null
    private var lastCuota:        Int = -1
    private var cachedCuota:      Int = 50
    private var lastRivalActivo:  Boolean? = null
    private var rivalToastLabel:  Label? = null
    private var rivalToastTable:  Table? = null

    // ── Ciclo día/noche (#13) ─────────────────────────────────────────
    private val cicloDiaNoche = CicloDiaNoche(ciclosPorDia = 4)
    private val registroDia   = RegistroDia()
    private var relojLabel:   Label? = null
    private var lucesButton:  TextButton? = null
    private var pixelBlancoTex: Texture? = null
    private var brilloTex:      Texture? = null
    private val colorNoche = Color(0.04f, 0.06f, 0.22f, 1f)
    private val colorRelojNoche = Color(0.7f, 0.8f, 1f, 1f)

    // ── Burbujas interactivas de ingresos (Tycoon) ────────────────────
    private var bubbleAnimTimer = 0f
    private var tonoMoneda = Color.WHITE
    private var tonoIngreso = Color.GREEN
    private var bubbleTextureCargada: Texture? = null
    private val bubbleTexture: Texture
        get() = bubbleTextureCargada ?: cargarTexturaBurbuja().also { bubbleTextureCargada = it }

    private fun cargarTexturaBurbuja(): Texture = try {
        val file = "bubble_coin.png".toInternalFile()
        if (file.exists()) {
            Texture(file).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }
        } else crearTexturaBurbujaFallback()
    } catch (_: Exception) {
        crearTexturaBurbujaFallback()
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
    private val bubblePos = Vector2()
    private val coinAnimatorLazy = lazy { CoinCollectionAnimator(bubbleTexture) }
    private val coinAnimator: CoinCollectionAnimator by coinAnimatorLazy

    // ── Estado ────────────────────────────────────────────────────────
    var modoCarga: Boolean = false
    private var tutorialHighlightPos: Vector3? = null
    private var tutorialTimer = 0f
    private val highlightTexture: Texture by lazy {
        val pixmap = Pixmap(64, 64, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color(1f, 1f, 1f, 1f))
        pixmap.fillCircle(32, 32, 30)
        Texture(pixmap).apply { setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear) }.also { pixmap.dispose() }
    }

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
        val bDrawX:      Float,   // Anclaje izquierdo del sprite
        val bWidth:      Float,   // Dimensiones visuales definidas en Tiled
        val bHeight:     Float,
        val bRotation:   Float,   // Rotación aplicada por el renderizador de objetos
        val bFlipX:      Boolean,
        val bFlipY:      Boolean,
        val bSortY:      Float,
        val bSortIndex:  Int,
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

    // ── Decoraciones politécnicas (#11) ──────────────────────────────
    /**
     * Una decoración ubicada en el mapa. Todo sale del TMX: [area] es su rectángulo de
     * `Logica_Decoraciones` (coordenadas de libGDX, las mismas del toque) y el anclaje y
     * el tamaño del dibujo son el punto de `Puntos_Decoraciones` con `renderW`/`renderH`.
     */
    private class DecoracionEnMapa(
        val decoracion: Decoracion,
        val area:       Rectangle,
        val worldX:     Float,   // centro inferior del dibujo
        val worldY:     Float,
        val ancho:      Float,
        val alto:       Float,
        val sortY:      Float,
        val centroX:    Float,   // centro de la losa, para etiqueta y resaltado
        val centroY:    Float,
        val nameLayout: GlyphLayout,
        val nameBgW:    Float,
        val nameBgH:    Float
    )
    private val decoracionesEnMapa = mutableListOf<DecoracionEnMapa>()
    private val decoracionTextureCache = mutableMapOf<String, Texture?>()
    private var decoHighlightPos: Vector2? = null
    private var decoHighlightTimer = 0f
    private var decoHighlightSize = 0f
    private var bienestarLabel: Label? = null
    private var lastDecoCount = -1
    private var lastFelicidad = -1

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
        "palapas"        to "palapas",
        "Computo" to "escom_hitbox",
        "Restaurante" to "cafeteria",
        "Comida" to "Mac_and_cheese",
        "comida" to "Mac_and_cheese",
        "medicina" to "Edificio1",
        "Medicina" to "Edificio1",
        "Consultorio" to "Edificio2",
        "Biblioteca" to "Biblioteca",
        "Dormitorios" to "Dormitorios",
        "Gastronomia" to "Gastronomia",
        "Arte_Diseño_Deporte" to "Arte_diseno_deporte",
        "Arte_diseño_deporte" to "Arte_diseno_deporte",
        "arte_diseño_deporte" to "Arte_diseno_deporte",
        "Arte_diseno_deporte" to "Arte_diseno_deporte",
    )

    // ─────────────────────────────────────────────────────────────────
    override fun show() {
        super.show()
        cerrarInterior()
        ThemeManager.aplicarSegunNombreJugador(GameState.nombreJugador)
        // Sólo Android DEBUG: omitir introducción/tutorial y abrir el mapa.
        if (game.modoPruebasAndroid) {
            modoCarga = true
            tutorialHighlightPos = null
        }
        // La música de los menús acompaña la introducción; en el campus suena AudioAmbiente.
        if (!modoCarga) AudioManager.iniciarMusicaAmbiental()

        // No vaciar caché aquí: las texturas son propiedad de esta pantalla.

        if (dialogoActor == null) {
            dialogoActor = DialogoActor { path ->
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
        aplicarTemaAlFondoDeIntroduccion()

        stage.clear()

        stage.addListener(object : InputListener() {
            override fun keyDown(event: InputEvent?, keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    if (cerrarInterior()) return true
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
                    aplicarTemaAlFondoDeIntroduccion()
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

    private fun aplicarTemaAlFondoDeIntroduccion() {
        val tono = if (ThemeManager.isAtardecerGuinda) AtardecerThemeUi.colorOf(ThemeManager.palette.coralPink) else Color.WHITE
        backgroundImage?.color?.set(tono)
    }

    private fun reAgregarListenerBack() {
        stage.addListener(object : InputListener() {
            override fun keyDown(event: InputEvent?, keycode: Int): Boolean {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    if (cerrarInterior()) return true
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
        lastXp = -1; lastEnergy = -1; lastHealth = -1
        lastReputation = -1
        lastCuota      = -1
        lastCycleKey   = -1
        lastRivalActivo = null
        lastObrasKey   = ""
        AudioManager.suspenderMusicaAmbiental()
        audioAmbiente.reanudar()
        cycleTimer     = 0f
        cycleTimeController.reiniciar()
        hudDirty       = true

        moneyCounter.reset(GameState.dinero)
        coinAnimator.clear()

        // stage.clear() ya quitó las ventanas; una decisión sin responder se descarta
        decisionWindow  = null
        activeHudWindow = null
        decisionEngine.reset()
        cicloDiaNoche.reiniciar()
        registroDia.reiniciar()

        val multiplexer = InputMultiplexer()
        // Los controles de Scene2D tienen prioridad sobre los gestos del mapa.
        multiplexer.addProcessor(stage)

        val gestureDetector = GestureDetector(object : GestureAdapter() {

            override fun tap(x: Float, y: Float, count: Int, button: Int): Boolean {
                if (interiorAbierto != null) return true
                // Con una decisión abierta no se pueden abrir edificios
                if (decisionWindow != null || avisoMuerteVisible) return true
                val m = map ?: return false
                val worldTouch = Vector3(x, y, 0f)
                camera.unproject(worldTouch)

                // Inversa exacta de wx=x+y, wy=(y-x)*0.5 usada en el render.
                val tiledX = worldTouch.x * 0.5f - worldTouch.y
                val tiledY = worldTouch.x * 0.5f + worldTouch.y

                // Al tocar el mapa, cerramos cualquier ficha o ventana del HUD que esté abierta.
                // Si tocamos una estructura, se abrirá la nueva abajo.
                cerrarVentanasAbiertas()

                // 1. PRIORIDAD: una burbuja de ingresos lista para cobrar
                if (cobrarBurbujaEn(worldTouch.x, worldTouch.y)) return true

                // 2. Decoraciones (#11): su área es exacta y va antes que las
                // hitboxes de edificios, que son rectángulos amplios.
                decoracionesEnMapa.firstOrNull { it.area.contains(tiledX, tiledY) }?.let {
                    abrirFichaDecoracion(it.decoracion)
                    return true
                }

                try {
                    // Seleccion por la posicion VISUAL de mejoras movidas en Tiled.
                    // Solo nivel >= 2; niveles 1 y desbloqueos mantienen las hitboxes.
                    val edificioMovido = renderEntries.asReversed().firstOrNull { entry ->
                        val propiedad = entry.propiedad
                        if (!propiedad.comprada || propiedad.nivel < 2) false
                        else {
                            val geo = geometriaEdificio(entry)
                            val centroX = entry.bWorldX + geo.desplazamientoX
                            val abajo = entry.bWorldY + geo.desplazamientoY
                            worldTouch.x >= centroX - geo.ancho * 0.38f &&
                            worldTouch.x <= centroX + geo.ancho * 0.38f &&
                            worldTouch.y >= abajo + geo.alto * 0.08f &&
                            worldTouch.y <= abajo + geo.alto * 0.75f
                        }
                    }
                    if (edificioMovido != null) {
                        mostrarGestion(edificioMovido.propiedad)
                        return true
                    }
                    val logicaLayer = m.layers["Logica_Clics"] ?: return false
                    for (obj in logicaLayer.objects) {
                        if (obj !is RectangleMapObject || !obj.isVisible) continue
                        if (obj.rectangle.contains(tiledX, tiledY)) {
                            val rawName   = obj.name ?: ""
                            val propId    = puntosAPropiedad[rawName] ?: rawName
                            val propiedad = PropiedadRepository.getPropiedad(propId) ?: continue

                            // EDU_FIX_INTERIORES_GESTION_V4:
                            // La gestión es la puerta de entrada universal.
                            // Así ninguna textura faltante bloquea el N2/N3.
                            mostrarGestion(propiedad)
                            return true
                        }
                    }
                    // Fallback táctil de Consultorios: la hitbox original
                    // cubre solo una parte del sprite según el TMX recibido.
                    // Se usa únicamente si ninguna hitbox tradicional coincidió.
                    val consultorio = renderEntries.firstOrNull {
                        it.propiedad.id == "Edificio2"
                    }
                    if (consultorio != null &&
                        worldTouch.x >= consultorio.bWorldX - consultorio.bWidth * 0.44f &&
                        worldTouch.x <= consultorio.bWorldX + consultorio.bWidth * 0.44f &&
                        worldTouch.y >= consultorio.bWorldY &&
                        worldTouch.y <= consultorio.bWorldY + consultorio.bHeight * 0.60f) {
                        val prop = consultorio.propiedad
                        // Mismo comportamiento para Consultorio.
                        mostrarGestion(prop)
                        Gdx.app.log("MAP_TOUCH", "Consultorio abierto desde área visual")
                        return true
                    }
                } catch (e: Exception) {
                    Gdx.app.error("MAP_TOUCH", "Error procesando toque", e)
                }
                return false
            }

            override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean {
                if (interiorAbierto != null) return true
                // Mover inmediatamente durante el arrastre: evita retraso acumulado.
                val unitsX = camera.viewportWidth * camera.zoom / Gdx.graphics.width.coerceAtLeast(1)
                val unitsY = camera.viewportHeight * camera.zoom / Gdx.graphics.height.coerceAtLeast(1)
                targetCameraPos.add(-deltaX * unitsX, deltaY * unitsY, 0f)
                limitarCamaraAlCampus()
                camera.position.set(targetCameraPos)
                return true
            }

            override fun zoom(initialDistance: Float, distance: Float): Boolean {
                if (interiorAbierto != null) return true
                zoomObjetivoInterior = null
                val ratio = if (distance > 0) initialDistance / distance else 1f
                camera.zoom = (initialZoom * ratio).coerceIn(1f, maxZoom)
                limitarCamaraAlCampus()
                return true
            }

            override fun pinchStop() { initialZoom = camera.zoom }
        })

        multiplexer.addProcessor(gestureDetector)
        Gdx.input.inputProcessor = multiplexer

        prepararRenderEntries()
        caminantesCampus.configurar(map) // EDU_PASO5_CAMINOS
        animacionesCampus.configurar(map, renderEntries.associate { it.propiedad.id to Vector2(it.bWorldX, it.bWorldY) })
        audioAmbiente.campus()
        if (!camaraCentradaEnCampus) {
            val centro = getBuildingPos("Biblioteca") ?: getBuildingPos("escom_hitbox")
            if (centro != null) {
                targetCameraPos.set(centro)
                camera.position.set(centro)
                camera.update()
            }
            camaraCentradaEnCampus = true
        }
        setupHUD()
    }

    /**
     * Invalida la textura cacheada de un entry específico cuando sube de nivel.
     * Así no tenemos que regenerar toda la lista.
     */
    private fun invalidateRenderEntry(propId: String) {
        val entry = renderEntries.find { it.propiedad.id == propId }
        if (entry == null) {
            Gdx.app.error("EDU_BUILD", "COMPRA SIN REGISTRO DE RENDER: id=$propId")
        } else {
            entry.cachedTex = if (entry.propiedad.comprada) getBuildingTexture(entry.propiedad) else null
            if (entry.propiedad.comprada) {
                if (entry.cachedTex == null) {
                    Gdx.app.error("EDU_BUILD", "COMPRA SIN TEXTURA: id=$propId, nivel=${entry.propiedad.nivel}, prefix=${entry.propiedad.texturePrefix}")
                } else {
                    Gdx.app.log("EDU_BUILD", "COMPRA VISUAL: id=$propId, nivel=${entry.propiedad.nivel}, posicion=(${entry.bWorldX},${entry.bWorldY}), tamaño=(${entry.bWidth},${entry.bHeight})")
                }
            }
        }
        sincronizarEdificiosComprados()
    }

    /** Inserta los comprados en la capa Edificios y en su orden real de Tiled. */
    /** Intercala los comprados en Edificios, respetando la profundidad de Tiled.
     * Medicina debe dibujarse DETRÁS de Consultorios, incluso si Tiled les dio
     * coordenadas Y de orden opuesto (no mover las posiciones visuales).
     */
    // EDU_PHASE1_SCALING: ajustes exclusivamente visuales; no modifican la economía.
    // Ajusta estos valores tras comprobar la separación con los caminos.
    // El nivel 1 siempre conserva las dimensiones originales de Tiled.
    // EDU_DISENO_UNIFICADO_V3: dimensiones independientes X/Y para evitar
    // deformar las texturas de niveles superiores y respetar la fachada.
    // El nivel 1 mantiene exactamente la geometría de Tiled.
    private data class GeometriaEdificio(
        val ancho: Float,
        val alto: Float,
        val desplazamientoX: Float = 0f,
        val desplazamientoY: Float = 0f,
        val rotacion: Float? = null,
        val reflejoX: Boolean? = null,
        val reflejoY: Boolean? = null
    )

    private fun factorEscalaVisual(id: String, nivel: Int): Float {
        if (nivel <= 1) return 1f
        return when (id) {
            "Biblioteca" -> when (nivel) {
                2 -> 0.87f
                3 -> 0.78f
                else -> 0.74f
            }
            else -> when (nivel) {
                2 -> 0.94f
                3 -> 0.88f
                else -> 0.84f
            }
        }
    }

    // ── Obras y cuadrillas (#13) ─────────────────────────────────────
    /** Actualiza los dibujos, avisa y guarda cuando una o varias obras quedan listas. */
    private fun anunciarTerminadas() {
        val terminadas = GestorCuadrillas.consumirTerminadas()
        if (terminadas.isEmpty()) return
        terminadas.forEach { invalidateRenderEntry(it.propiedadId) }
        hudDirty = true
        AudioManager.reproducirSonidoDinero()
        showObraToast(terminadas)
        autoGuardado.guardarAhora()
        verificarEventoCardenasDecoracion()
    }

    /** Se encargó, canceló o adelantó una obra: el terreno muestra o quita su plano. */
    private fun alCambiarObras() {
        hudDirty = true
        sincronizarEdificiosComprados()
        autoGuardado.guardarAhora()
    }

    private fun abrirObra(propId: String) {
        currentInfoWindow?.remove()
        val ventana = VentanaObra(propId, ::alCambiarObras) { alCambiarObras() }
        currentInfoWindow = ventana
        stage.addActor(ventana)
    }

    private fun abrirCuadrillas() {
        if (decisionWindow != null || interiorAbierto != null) return
        currentInfoWindow?.remove()
        val ventana = VentanaCuadrillas(::abrirObra, ::alCambiarObras)
        currentInfoWindow = ventana
        stage.addActor(ventana)
    }

    // ── Decoraciones politécnicas (#11) ──────────────────────────────

    /** Lee de Tiled dónde va cada decoración. Se llama una vez al cargar el mapa. */
    private fun prepararDecoraciones() {
        decoracionesEnMapa.clear()
        val m = map ?: return
        val altoMapa = (m.properties.get("height", Int::class.java) ?: 0) *
            (m.properties.get("tileheight", Int::class.java) ?: 0).toFloat()
        val areas = m.layers.get("Logica_Decoraciones")?.objects
            ?.filterIsInstance<RectangleMapObject>()?.associateBy { it.name ?: "" } ?: emptyMap()
        val puntos = m.layers.get("Puntos_Decoraciones")?.objects
            ?.filterIsInstance<PointMapObject>()?.associateBy { it.name ?: "" } ?: emptyMap()
        for (deco in DecoracionRepository.decoraciones.values) {
            val area = areas[deco.id]?.rectangle
            val punto = puntos[deco.id]
            if (area == null || punto == null) {
                Gdx.app.error("EDU_DECO", "${deco.id} sin ubicación en el mapa: revisa Logica_Decoraciones y Puntos_Decoraciones")
                continue
            }
            val ancho = (punto.properties.get("renderW") as? Number)?.toFloat() ?: area.width * 2f
            val alto = (punto.properties.get("renderH") as? Number)?.toFloat() ?: ancho * 0.58f
            val p = punto.point
            val cx = area.x + area.width * 0.5f
            val cy = area.y + area.height * 0.5f
            // El color va en el GlyphLayout: worldFont.color no tiñe un layout ya hecho.
            val layout = GlyphLayout(worldFont, deco.nombre, Color.CYAN, 0f, Align.left, false)
            decoracionesEnMapa.add(DecoracionEnMapa(
                decoracion = deco,
                area = Rectangle(area),
                worldX = p.x + p.y,
                worldY = (p.y - p.x) * 0.5f,
                ancho = ancho,
                alto = alto,
                // Igual que _eduSortY: la Y original del TMX (el cargador la invierte).
                sortY = altoMapa - p.y,
                centroX = cx + cy,
                centroY = (cy - cx) * 0.5f,
                nameLayout = layout,
                nameBgW = layout.width + 80f,
                nameBgH = layout.height + 40f
            ))
        }
        Gdx.app.log("EDU_DECO", "Decoraciones en el mapa: ${decoracionesEnMapa.size}/${DecoracionRepository.decoraciones.size}")
    }

    private fun onDecoracionInstalada(deco: Decoracion) {
        AudioManager.reproducirSonidoDinero()
        sincronizarEdificiosComprados()
        decoracionesEnMapa.find { it.decoracion === deco }?.let { d ->
            floatingEffects.add(FloatingRevenueEffect(
                text = "+${deco.bonoPopularidadPct}% popularidad",
                worldX = d.centroX,
                worldY = d.worldY + d.alto
            ))
        }
        hudDirty = true
        autoGuardado.guardarAhora()
    }

    /** Centra la cámara en la decoración y la resalta unos segundos. */
    private fun enfocarDecoracion(deco: Decoracion, segundos: Float = 5.5f) {
        val d = decoracionesEnMapa.find { it.decoracion === deco } ?: return
        targetCameraPos.set(d.centroX, d.centroY, 0f)
        initialZoom = 3.2f
        camera.zoom = 3.2f
        decoHighlightPos = Vector2(d.centroX, d.centroY)
        decoHighlightSize = d.ancho * 1.1f
        decoHighlightTimer = segundos
    }

    private fun abrirFichaDecoracion(deco: Decoracion) {
        currentInfoWindow?.remove()
        val ficha = DecoracionSpotWindow(deco) { onDecoracionInstalada(it) }
        currentInfoWindow = ficha
        ficha.show(stage)
    }

    private fun abrirMenuDecoraciones() {
        if (decisionWindow != null || interiorAbierto != null) return
        currentInfoWindow?.remove()
        currentInfoWindow = null
        DecoracionMenuWindow(
            onIrAZona = { deco ->
                enfocarDecoracion(deco)
                if (!deco.comprada) abrirFichaDecoracion(deco)
            },
            onDecoracionComprada = { onDecoracionInstalada(it) },
            onMostrarConsejoCardenas = { mostrarEventoCardenasDecoracion() }
        ).show(stage)
    }

    /** El Ing. Cárdenas avisa una vez por partida si el campus crece sin decoraciones. */
    private fun verificarEventoCardenasDecoracion() {
        // Con el resumen del día abierto el diálogo quedaría encimado: se reintenta el siguiente ciclo.
        if (decisionWindow != null || interiorAbierto != null || dialogoActor?.isVisible == true ||
            resumenDiaVentana?.stage != null) return
        if (CardenasDecoracionAdvisor.debeDispararEvento(ciclosJugados = GameState.ciclosJugados)) {
            mostrarEventoCardenasDecoracion()
        }
    }

    private fun mostrarEventoCardenasDecoracion() {
        CardenasDecoracionAdvisor.avisoAutomaticoMostrado = true
        currentInfoWindow?.remove()
        currentInfoWindow = null
        val actor = dialogoActor ?: return
        // En una partida cargada el diálogo no está en la escena: stage.clear() lo quitó.
        if (actor.stage !== stage) stage.addActor(actor)
        actor.setSize(stage.width, stage.height)
        actor.toFront()
        val ejemplo = DecoracionRepository.getDecoracion("establo_burritos")
        actor.mostrarConversacion(CardenasDecoracionAdvisor.construirDialogos(
            onEnfocarEjemplo = { ejemplo?.let { enfocarDecoracion(it, segundos = 8f) } },
            onFinalizarEnfoque = { decoHighlightPos = null; decoHighlightTimer = 0f }
        ))
    }

    // EDU_EDITOR_NIVELES_TILED_V1 / EDU_GEOMETRIA_RELATIVA_V3: datos pequeños por nivel.
    // Las capas EDU_NIVEL_* nunca se incluyen en Mapa_Android_Optimizado.tmx.
    private data class NivelTiled(
        val deltaMundoX: Float, val deltaMundoY: Float,
        val ancho: Float, val alto: Float,
        val rotacion: Float, val flipX: Boolean, val flipY: Boolean
    )

    private val posicionesNivelesTiled: Map<String, NivelTiled> by lazy {
        val fichero = Gdx.files.internal("Mapa/ajustes_niveles_runtime.txt")
        if (!fichero.exists() || !fichero.readString("UTF-8").startsWith("# EDU_GEOMETRIA_RELATIVA_V3")) {
            Gdx.app.log("EDU_TILED_NIVELES", "Sin ajustes V3 relativos; geometría V7 segura")
            emptyMap()
        } else {
            val datos = mutableMapOf<String, NivelTiled>()
            try {
                fichero.readString("UTF-8").lineSequence().forEach { linea ->
                    val l = linea.trim()
                    if (l.isBlank() || l.startsWith("#")) return@forEach
                    val p = l.split('|')
                    if (p.size != 9) return@forEach
                    val nivel = p[1].toIntOrNull() ?: return@forEach
                    val x = p[2].toFloatOrNull() ?: return@forEach
                    val y = p[3].toFloatOrNull() ?: return@forEach
                    val ancho = p[4].toFloatOrNull() ?: return@forEach
                    val alto = p[5].toFloatOrNull() ?: return@forEach
                    val rotacion = p[6].toFloatOrNull() ?: return@forEach
                    if (nivel < 2 || !x.isFinite() || !y.isFinite() ||
                        !ancho.isFinite() || !alto.isFinite() || !rotacion.isFinite() ||
                        ancho <= 0f || alto <= 0f) return@forEach
                    datos["${p[0]}|$nivel"] = NivelTiled(
                        x, y, ancho, alto, rotacion,
                        p[7].equals("true", ignoreCase = true),
                        p[8].equals("true", ignoreCase = true)
                    )
                }
            } catch (e: Exception) {
                Gdx.app.error("EDU_TILED_NIVELES", "Datos de Tiled ilegibles; conservar V7", e)
                datos.clear()
            }
            Gdx.app.log("EDU_TILED_NIVELES", "Ajustes visuales de nivel: ${datos.size}")
            datos
        }
    }

    /** [nivel] y [textura] son los del jugador salvo para los edificios del rival. */
    private fun geometriaEdificio(
        entry: RenderEntry,
        nivel: Int = entry.propiedad.nivel,
        textura: Texture? = entry.cachedTex
    ): GeometriaEdificio {
        val id = entry.propiedad.id
        if (nivel > 1) {
            // El editor visual tiene prioridad; si no hay ajuste conserva V7.
            posicionesNivelesTiled["$id|$nivel"]?.let { ajuste ->
                return GeometriaEdificio(
                    ajuste.ancho, ajuste.alto,
                    // El dato V3 es un DESPLAZAMIENTO respecto al nivel 1.
                    // No restar de nuevo las coordenadas absolutas del anclaje.
                    desplazamientoX = ajuste.deltaMundoX,
                    desplazamientoY = ajuste.deltaMundoY,
                    rotacion = ajuste.rotacion,
                    reflejoX = ajuste.flipX,
                    reflejoY = ajuste.flipY
                )
            }
        }
        if (nivel <= 1) return GeometriaEdificio(entry.bWidth, entry.bHeight)

        val escala = factorEscalaVisual(id, nivel)
        // Dirección N3: se aleja del mobiliario del borde izquierdo.
        // Biblioteca N3: el hueco de fachada es más alto y menos ancho.
        val limiteAncho = when {
            id == "Direccion" && nivel >= 3 -> entry.bWidth * 0.72f
            id == "Biblioteca" && nivel == 3 -> entry.bWidth * 0.70f
            else -> entry.bWidth * escala
        }
        val limiteAlto = when {
            id == "Direccion" && nivel >= 3 -> entry.bHeight * 0.82f
            id == "Biblioteca" && nivel == 3 -> entry.bHeight * 1.04f
            else -> entry.bHeight * escala
        }
        val desplazamiento = if (id == "Direccion" && nivel >= 3)
            entry.bWidth * 0.065f else 0f

        // No alterar las proporciones ya aprobadas de los otros 16 edificios.
        if (id != "Direccion" && id != "Biblioteca") {
            return GeometriaEdificio(limiteAncho, limiteAlto, desplazamiento)
        }
        if (textura == null || textura.width <= 0 || textura.height <= 0) {
            return GeometriaEdificio(limiteAncho, limiteAlto, desplazamiento)
        }
        // Ajuste de aspecto sin estirar: altura y anchura reales del PNG del
        // nivel actual, no la caja fija del nivel 1.
        val aspecto = textura.width.toFloat() / textura.height.toFloat()
        val ancho = kotlin.math.min(limiteAncho, limiteAlto * aspecto)
        val alto = ancho / aspecto
        return GeometriaEdificio(ancho, alto, desplazamiento)
    }

    private fun sincronizarEdificiosComprados() {
        val purchased = ArrayList<IsometricObjectLayerRenderer.PurchasedSprite>()
        var delRival = 0
        for (entry in renderEntries) {
            val p = entry.propiedad
            // Los edificios del rival se dibujan igual que los del jugador, con un tono rojizo.
            val nivelRival = if (p.comprada) 0 else RivalState.nivel(p.id)
            if (!p.comprada && nivelRival == 0) {
                // Terreno con obra encargada (#13): plano translúcido del nivel 1.
                if (GestorCuadrillas.trabajo(p.id) == null) continue
                val plano = getBuildingTexture(p, 1) ?: continue
                val geo = geometriaEdificio(entry, 1, plano)
                purchased.add(IsometricObjectLayerRenderer.PurchasedSprite(
                    id = p.id, texture = plano,
                    worldX = entry.bWorldX + geo.desplazamientoX,
                    worldY = entry.bWorldY + geo.desplazamientoY,
                    width = geo.ancho, height = geo.alto,
                    rotation = geo.rotacion ?: entry.bRotation,
                    flipX = geo.reflejoX ?: entry.bFlipX,
                    flipY = geo.reflejoY ?: entry.bFlipY,
                    sortY = entry.bSortY, sortIndex = entry.bSortIndex,
                    tint = TINTE_OBRA
                ))
                continue
            }
            val nivel = if (nivelRival > 0) nivelRival else p.nivel
            val texture = (if (nivelRival > 0) getBuildingTexture(p, nivelRival) else entry.cachedTex) ?: continue
            // Ajustar exclusivamente tamaño visual de mejoras, conservando centro inferior.
            val geometria = geometriaEdificio(entry, nivel, texture)
            purchased.add(IsometricObjectLayerRenderer.PurchasedSprite(
                id = p.id,
                texture = texture,
                worldX = entry.bWorldX + geometria.desplazamientoX,
                worldY = entry.bWorldY + geometria.desplazamientoY,
                width = geometria.ancho,
                height = geometria.alto,
                rotation = geometria.rotacion ?: entry.bRotation,
                flipX = geometria.reflejoX ?: entry.bFlipX,
                flipY = geometria.reflejoY ?: entry.bFlipY,
                sortY = entry.bSortY, // EDU_TILED_ORDEN_V4
                sortIndex = entry.bSortIndex,
                tint = if (nivelRival > 0) TINTE_RIVAL else Color.WHITE
            ))
            if (nivelRival > 0) delRival++
        }
        // Decoraciones instaladas (#11): van en la capa Edificios con el mismo orden de
        // profundidad que el resto, y lo que tapaban en el mapa deja de dibujarse.
        val instaladas = HashSet<String>()
        decoracionesEnMapa.forEachIndexed { i, d ->
            if (!d.decoracion.comprada) return@forEachIndexed
            instaladas.add(d.decoracion.id)
            val texture = getDecoracionTexture(d.decoracion) ?: return@forEachIndexed
            purchased.add(IsometricObjectLayerRenderer.PurchasedSprite(
                id = "deco:${d.decoracion.id}", texture = texture,
                worldX = d.worldX, worldY = d.worldY,
                width = d.ancho, height = d.alto,
                rotation = 0f, flipX = false, flipY = false,
                sortY = d.sortY, sortIndex = ORDEN_DECORACIONES + i
            ))
        }
        objectLayerRenderer?.setDecoracionesInstaladas(instaladas)
        objectLayerRenderer?.setPurchasedSprites(purchased)
        Gdx.app.log("EDU_BUILD", "Sprites en escena: ${purchased.size} (del rival: $delRival, decoraciones: ${instaladas.size})")
    }

    /**
     * Centro de la burbuja de cobro de [entry]: sobre el techo del edificio,
     * con la misma geometría con que se dibuja. Reutiliza [bubblePos].
     */
    private fun calcularPosicionBurbuja(entry: RenderEntry): Vector2 {
        val geo = geometriaEdificio(entry)
        return bubblePos.set(
            entry.bWorldX + geo.desplazamientoX,
            entry.bWorldY + geo.desplazamientoY + geo.alto * 0.90f
        )
    }

    /** Cobra la burbuja que haya en (x, y) del mundo. @return true si cobró alguna. */
    private fun cobrarBurbujaEn(x: Float, y: Float): Boolean {
        val touchRadius = BUBBLE_TOUCH_RADIUS * camera.zoom.coerceAtMost(3.5f)
        for (entry in renderEntries) {
            val p = entry.propiedad
            if (!p.comprada || !BuildingIncomeManager.tieneIngresoListo(p.id)) continue
            val pos = calcularPosicionBurbuja(entry)
            if (Vector2.dst(x, y, pos.x, pos.y) > touchRadius) continue
            val recolectado = BuildingIncomeManager.recolectar(p.id)
            if (recolectado <= 0L) continue
            AudioManager.reproducirSonidoDinero()
            // El dinero ya se acreditó; el HUD lo va sumando conforme llegan las monedas.
            moneyCounter.reservarMontoEnVuelo(recolectado)
            coinAnimator.triggerCollection(pos.x, pos.y, recolectado)
            hudDirty = true
            Gdx.app.log("TYCOON", "Recaudados \$${recolectado} en ${p.nombre}")
            return true
        }
        return false
    }

    /**
     * OPTIMIZACIÓN PRINCIPAL: Combina la preparación de edificios y etiquetas
     * en una sola pasada. Pre-calcula todo lo necesario para el render loop.
     * Solo se llama al cargar el mapa, no cada frame.
     */
    private fun prepararRenderEntries() {
        renderEntries.clear()
        val m = map ?: return

        fun idCanonico(nombre: String?): String {
            val raw = nombre ?: ""
            return puntosAPropiedad[raw] ?: raw
        }

        val origenPorId = HashMap<String, PointMapObject>()
        m.layers.get("Puntos_origen")?.objects
            ?.filterIsInstance<PointMapObject>()?.forEach { obj ->
                origenPorId[idCanonico(obj.name)] = obj
            }

        val anclajePorId = HashMap<String, PointMapObject>()
        m.layers.get("Puntos_Render_Edificios")?.objects
            ?.filterIsInstance<PointMapObject>()?.forEach { obj ->
                anclajePorId[idCanonico(obj.name)] = obj
            }

        val nombrePorId = HashMap<String, PointMapObject>()
        m.layers.get("Puntos_Nombres")?.objects
            ?.filterIsInstance<PointMapObject>()?.forEach { obj ->
                nombrePorId[idCanonico(obj.name)] = obj
            }

        var registrados = 0
        var sinAnclaje = 0
        for (propiedad in PropiedadRepository.propiedades.values) {
            val id = propiedad.id
            val anchor = anclajePorId[id]
            val origen = origenPorId[id]
            val etiqueta = nombrePorId[id]
            val posicion = anchor?.point ?: origen?.point ?: etiqueta?.point

            if (posicion == null) {
                Gdx.app.error("EDU_BUILD", "SIN POSICIÓN: id=$id. Revisa Puntos_Render_Edificios/Puntos_origen/Puntos_Nombres")
                continue
            }
            if (anchor == null) {
                sinAnclaje++
                Gdx.app.error("EDU_BUILD", "SIN ANCLAJE VISUAL: id=$id. Se emplea punto de origen o etiqueta; regenerar TMX optimizado para posición exacta")
            }

            val wx = posicion.x + posicion.y
            val wy = (posicion.y - posicion.x) * 0.5f
            val w = ((anchor?.properties?.get("renderW") as? Number)?.toFloat()
                ?: propiedad.renderW).coerceAtLeast(1f)
            val h = ((anchor?.properties?.get("renderH") as? Number)?.toFloat()
                ?: propiedad.renderH).coerceAtLeast(1f)
            val rot = (anchor?.properties?.get("renderRotation") as? Number)?.toFloat() ?: 0f
            val flipX = anchor?.properties?.get("renderFlipX") == true
            val flipY = anchor?.properties?.get("renderFlipY") == true
            val sortY = (anchor?.properties?.get("renderSortY") as? Number)?.toFloat() ?: 0f
            val sortIndex = (anchor?.properties?.get("renderSortIndex") as? Number)?.toInt() ?: 0

            val nombrePoint = etiqueta?.point ?: posicion
            val labelX = nombrePoint.x + nombrePoint.y
            val labelY = (nombrePoint.y - nombrePoint.x) * 0.5f
            // El color va en el GlyphLayout: worldFont.color no tiñe un layout ya hecho.
            val layout = GlyphLayout(worldFont, "Edificio de ${propiedad.nombre}", Color.GOLD, 0f, Align.left, false)
            val bgW = layout.width + 80f
            val bgH = layout.height + 40f

            renderEntries.add(RenderEntry(
                propiedad = propiedad,
                bWorldX = wx,
                bWorldY = wy,
                bDrawX = wx - w * 0.5f,
                bWidth = w,
                bHeight = h,
                bRotation = rot,
                bFlipX = flipX,
                bFlipY = flipY,
                bSortY = sortY,
                bSortIndex = sortIndex,
                lWorldX = labelX,
                lWorldY = labelY,
                nameLayout = layout,
                nameBgW = bgW,
                nameBgH = bgH,
                nameTextX = labelX - layout.width * 0.5f,
                nameTextY = labelY + layout.height * 0.5f,
                cachedTex = if (propiedad.comprada) getBuildingTexture(propiedad) else null
            ))
            registrados++
            Gdx.app.log("EDU_BUILD", "REGISTRO id=$id, comprada=${propiedad.comprada}, anclaje=${anchor != null}, origen=${origen != null}, posicion=($wx,$wy)")
        }
        Gdx.app.log("EDU_BUILD", "RESUMEN: ${registrados}/${PropiedadRepository.propiedades.size} propiedades, anclajes ausentes=$sinAnclaje")
        prepararDecoraciones()
        sincronizarEdificiosComprados()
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

    private fun progresoEdificios(): Int {
        if (hudDirty) recalcularHUDCache()
        return if (cachedTotalMaxLevel > 0) {
            ((cachedCurrentLevel.toFloat() / cachedTotalMaxLevel) * 100).toInt().coerceIn(0, 100)
        } else 0
    }

    /** Ventanas de Dinero, Alumnos y Reputación (#14). No se abren sobre una decisión ni un interior. */
    private fun abrirVentanaHUD(crear: () -> VisWindow) {
        if (decisionWindow != null || interiorAbierto != null || avisoMuerteVisible) return
        cerrarVentanasAbiertas()
        val ventana = crear()
        AtardecerThemeUi.estilizarVentana(ventana)
        activeHudWindow = ventana
        stage.addActor(ventana)
        ventana.centerWindow()
    }

    private fun abrirVentanaReputacion() = abrirVentanaHUD {
        val progreso = progresoEdificios()
        ReputationInfoWindow(progreso, GameState.reputacionTotal(progreso))
    }

    /** Rebote de la tarjeta de DINERO cuando le llega una moneda. */
    private fun rebotarTarjetaDinero() {
        val t = dineroTarjeta ?: return
        t.setOrigin(t.width / 2f, t.height / 2f)
        t.clearActions()
        t.setScale(1f)
        t.addAction(Actions.sequence(
            Actions.scaleTo(1.12f, 1.12f, 0.055f, Interpolation.sineOut),
            Actions.scaleTo(0.96f, 0.96f, 0.055f, Interpolation.sineIn),
            Actions.scaleTo(1f, 1f, 0.07f, Interpolation.sineOut)
        ))
    }

    /** Punto del escenario al que vuelan las monedas: el icono de la tarjeta de DINERO. */
    private fun destinoMonedas(out: Vector2): Vector2 {
        val t = dineroTarjeta ?: return out.set(stage.width / 2f, stage.height - 28f)
        out.set(18f, t.height / 2f)
        return t.localToStageCoordinates(out)
    }

    private fun setupHUD() {
        val skin          = Scene2DSkin.defaultSkin
        val font          = skin.getFont("default-font")
        val tema = ThemeManager.palette.takeIf { ThemeManager.isAtardecerGuinda }
        val dorado = tema?.let { AtardecerThemeUi.colorOf(it.warmYellow) } ?: Color.GOLD
        val celeste = tema?.let { AtardecerThemeUi.colorOf(it.accentBlue) } ?: Color.CYAN
        val fondo = tema?.let { AtardecerThemeUi.colorOf(it.oceanBlack, 0.78f) } ?: Color(0f, 0f, 0f, 0.45f)
        val goldStyle = Label.LabelStyle(font, dorado)
        val cyanStyle = Label.LabelStyle(font, celeste)
        val whiteDrawable = skin.newDrawable("white", fondo)

        tonoMoneda = tema?.let { AtardecerThemeUi.colorOf(it.coralPink) } ?: Color.WHITE
        tonoIngreso = if (tema != null) dorado else Color.GREEN
        coinAnimator.coinTintColor = tonoMoneda
        coinAnimator.popTintColor = if (tema != null) tonoMoneda else Color(1f, 0.9f, 0.25f, 1f)
        coinAnimator.captionColor = if (tema != null) dorado else Color(1f, 0.88f, 0.18f, 1f)

        moneyLabel   = Label(formatMoney(GameState.dinero), goldStyle).apply { setFontScale(1.1f) }
        alumnosLabel = Label(formatAlumnos(GameState.alumnosTotales), cyanStyle).apply { setFontScale(1.1f) }

        val sw = stage.width
        val sh = stage.height

        eventTituloLabel = Label("", Label.LabelStyle(font, Color.WHITE))
        eventEfectoLabel = Label("", Label.LabelStyle(font, Color.WHITE))
        val eventBg = skin.newDrawable(
            "white", tema?.let { AtardecerThemeUi.colorOf(it.oceanBlack, 0.90f) } ?: Color(0.1f, 0.05f, 0.2f, 0.85f)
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

        // EDU_PASO5_HUD: iconos, capsulas, barras reales y diseño compacto.
        knowledgeLabel = Label("N1 · 0/250 XP", goldStyle)
        energyLabel = Label("20/20", cyanStyle)
        healthLabel = Label("100/100", goldStyle)
        val hud5 = HUDTematico.crear(
            moneyLabel!!, alumnosLabel!!, knowledgeLabel!!, energyLabel!!, healthLabel!!,
            alDinero = {
                abrirVentanaHUD {
                    MoneyInfoWindow().apply {
                        if (tema != null) titleLabel.setText("Fichas Guinda")
                    }
                }
            },
            alAlumnos = { abrirVentanaHUD { StudentsInfoWindow() } }
        ) {
            cerrarVentanasAbiertas()
            PauseMenuWindow(
                game = game,
                onGoToMainMenu = {
                    // Antes de modoCarga = false: hide() ya no guardaría.
                    autoGuardado.guardarAhora()
                    modoCarga = false
                    game.setScreen<SeleccionPartida>()
                },
                onOpenDecoraciones = { abrirMenuDecoraciones() }
            ).show(stage)
        }
        energyProgress = hud5.energia
        dineroTarjeta = hud5.dinero
        healthProgress = hud5.salud
        knowledgeProgress = hud5.xp
        stage.addActor(hud5.raiz)
        stage.addActor(crearFilaCiclo(skin, font, goldStyle, whiteDrawable))

        // ── Cuadrillas de obra (#13) ──
        val obrasBoton = TextButton("OBRAS", skin).apply { onChange { abrirCuadrillas() } }
        botonObras = obrasBoton
        stage.addActor(Table().apply {
            setFillParent(true)
            bottom().left()
            add(obrasBoton).width(150f).height(44f).pad(12f)
        })

        // ── Decoraciones y bienestar estudiantil (#11), en la esquina libre ──
        val decorarBoton = TextButton("DECORAR", skin).apply {
            color = Color.GOLD
            onChange { abrirMenuDecoraciones() }
        }
        // fontColor blanco: Label multiplica fontColor por color, y el color cambia según el ánimo.
        bienestarLabel = Label("", Label.LabelStyle(font, Color.WHITE)).apply { setFontScale(0.75f) }
        lastDecoCount = -1
        lastFelicidad = -1
        stage.addActor(Table().apply {
            setFillParent(true)
            bottom().right()
            add(Table().apply {
                background = whiteDrawable
                pad(2f, 8f, 2f, 8f)
                add(bienestarLabel)
            }).right().padRight(12f).row()
            add(decorarBoton).width(150f).height(44f).pad(4f, 12f, 12f, 12f)
        })

        // ── Reloj del día y botón de luces nocturnas (#13) ──
        relojLabel = Label("Día 1 · 06:00", Label.LabelStyle(font, Color.WHITE)).apply { setFontScale(0.8f) }
        lucesButton = TextButton("Encender luces", skin).apply {
            color = Color.GOLD
            isVisible = false
            label.setFontScale(0.8f)
            onChange { intentarEncenderLuces() }
        }
        stage.addActor(Table().apply {
            setFillParent(true)
            top()
            add(Table().apply {
                background = whiteDrawable
                pad(3f, 10f, 3f, 10f)
                add(relojLabel).padRight(10f)
                add(lucesButton).height(28f)
            }).padTop(92f)
        })

        // Monedas voladoras encima del HUD (#14)
        coinAnimator.attachToStage(stage)
        moneyCounter.reset(GameState.dinero)
        lastMoney = -1

        // Una partida cargada no tiene el diálogo en la escena (stage.clear() lo quitó).
        // Se agrega después del HUD para quedar encima cuando el Ing. Cárdenas habla.
        dialogoActor?.let { actor ->
            if (actor.stage !== stage) stage.addActor(actor) else actor.toFront()
            actor.setSize(stage.width, stage.height)
        }
    }

    /**
     * Segunda fila del HUD, bajo las tarjetas: reputación, cuota frente al rival,
     * barra del ciclo escolar y control de velocidad (1x, 2x, pausa).
     */
    private fun crearFilaCiclo(
        skin: com.badlogic.gdx.scenes.scene2d.ui.Skin,
        font: BitmapFont,
        goldStyle: Label.LabelStyle,
        fondo: com.badlogic.gdx.scenes.scene2d.utils.Drawable
    ): Table {
        // fontColor blanco: el color del rango se multiplica por fontColor.
        reputationLabel = Label("Reputación 0%", Label.LabelStyle(font, Color.WHITE)).apply {
            setFontScale(0.8f)
            touchable = com.badlogic.gdx.scenes.scene2d.Touchable.enabled
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) = abrirVentanaReputacion()
            })
        }
        rivalShareLabel = Label("", Label.LabelStyle(font, Color.SALMON)).apply { setFontScale(0.8f) }
        cycleTimerLabel = Label("Ciclo #1", Label.LabelStyle(font, Color.LIGHT_GRAY)).apply { setFontScale(0.75f) }

        val barTrack = Table().apply {
            background = skin.newDrawable("white", Color(0.18f, 0.18f, 0.24f, 0.95f))
            val barGroup = com.badlogic.gdx.scenes.scene2d.Group().apply { setSize(cycleBarMaxWidth, 6f) }
            cycleProgressFill = Image(skin.newDrawable("white", Color.WHITE)).apply {
                color = Color.CYAN
                setBounds(0f, 0f, 0f, 6f)
            }.also { barGroup.addActor(it) }
            add(barGroup).width(cycleBarMaxWidth).height(6f)
        }
        val ciclo = Table().apply {
            add(cycleTimerLabel).left().padBottom(2f).row()
            add(barTrack).width(cycleBarMaxWidth).height(6f).left()
        }

        speedButton = TextButton("1x", skin).apply {
            color = Color.GREEN
            label.setFontScale(0.85f)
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

        val fila = Table().apply {
            background = fondo
            pad(3f, 10f, 3f, 6f)
            add(reputationLabel).padRight(14f)
            add(rivalShareLabel).padRight(14f)
            add(ciclo).padRight(10f)
            add(speedButton).width(52f).height(28f)
        }
        return Table().apply {
            setFillParent(true)
            top()
            add(fila).padTop(56f)
        }
    }

    // ── Render ────────────────────────────────────────────────────────
    override fun render(delta: Float) {
        clearScreen(0.34f, 0.51f, 0.22f, 1f)

        if (modoCarga) {
            // El campus permanece visible: el interior se superpone sin fondo negro.
            actualizarCamara(delta)
            renderizarMundo(delta)
            dibujarNoche()
            if (Gdx.graphics.frameId == 60L) {
                Gdx.app.log(
                    "MAP_DEBUG",
                    "Renderizador: ${renderer != null}"
                )

                Gdx.app.log(
                    "MAP_DEBUG",
                    "Camara: ${camera.position} Zoom: ${camera.zoom}"
                )
            }
            val corriendo = actualizarCicloDeJuego(delta)
            coinAnimator.update(
                delta = delta,
                camera = camera,
                stage = stage,
                getMoneyTarget = ::destinoMonedas,
                onCoinLanded = { parcial ->
                    moneyCounter.registrarImpactoMoneda(parcial)
                    rebotarTarjetaDinero()
                }
            )
            actualizarIndicadoresHUD(delta)
            // El hambre no avanza en pausa ni con una ventana que detiene el juego.
            if (corriendo && ProgresoAdministrador.avanzarTiempo(delta)) mostrarFinPorSalud()
        }
        audioAmbiente.actualizar(delta)

        if (modoCarga) {
            tiempoDiagnosticoFPS += delta
            if (tiempoDiagnosticoFPS >= 3f) {
                com.badlogic.gdx.Gdx.app.log("PERFORMANCE", "FPS: ${com.badlogic.gdx.Gdx.graphics.framesPerSecond}")
                tiempoDiagnosticoFPS = 0f
            }
        }
        interiorAbierto?.actualizarPosicion()
        stage.act(delta)
        stage.draw()
    }

    private val limitesVisualesCampus = Rectangle()
    private var limitesVisualesCalculados = false

    private fun limitarCamaraAlCampus() {
        if (!limitesVisualesCalculados) {
            limitesVisualesCalculados =
                objectLayerRenderer?.getVisualBounds(limitesVisualesCampus) == true
            if (!limitesVisualesCalculados) return
        }

        val halfW = camera.viewportWidth * camera.zoom * 0.5f
        val halfH = camera.viewportHeight * camera.zoom * 0.5f
        // Pequeño espacio para apreciar bardas y fachadas completas.
        val margenExterior = 225f
        val minX = limitesVisualesCampus.x + halfW - margenExterior
        val maxX = limitesVisualesCampus.x + limitesVisualesCampus.width - halfW + margenExterior
        val minY = limitesVisualesCampus.y + halfH - margenExterior
        val maxY = limitesVisualesCampus.y + limitesVisualesCampus.height - halfH + margenExterior

        targetCameraPos.x = if (minX <= maxX)
            targetCameraPos.x.coerceIn(minX, maxX)
        else limitesVisualesCampus.x + limitesVisualesCampus.width * 0.5f

        targetCameraPos.y = if (minY <= maxY)
            targetCameraPos.y.coerceIn(minY, maxY)
        else limitesVisualesCampus.y + limitesVisualesCampus.height * 0.5f
    }

    private fun actualizarCamara(delta: Float) {
        if (interiorAbierto == null && zoomObjetivoInterior == null) limitarCamaraAlCampus()
        val alpha = 1f - kotlin.math.exp(-10f * delta.coerceIn(0f, 0.05f))
        camera.position.lerp(targetCameraPos, alpha)
        zoomObjetivoInterior?.let { objetivo ->
            camera.zoom += (objetivo - camera.zoom) * alpha
            if (kotlin.math.abs(camera.zoom - objetivo) < 0.005f) {
                camera.zoom = objetivo
                zoomObjetivoInterior = null
            }
        }
        camera.update()
        renderer?.setView(camera)
        updateScreenRect()
    }


    /**
     * Césped liviano con la textura REAL de grasss.png, sin el contorno
     * transparente en rombos. Obtiene únicamente la zona central opaca de
     * la imagen isométrica y la convierte en una textura repetible.
     * La textura se crea una vez, no por fotograma.
     */
    private fun dibujarPastoRapido(batch: com.badlogic.gdx.graphics.g2d.Batch) {
        if (!fondoPastoIntentado) {
            fondoPastoIntentado = true
            var fuente: Pixmap? = null
            var textura: Pixmap? = null
            try {
                val src = Pixmap(Gdx.files.internal("Mapa/calles/grasss.png"))
                fuente = src
                // El centro del rombo es opaco. No copiar esquinas transparentes.
                val sw = (src.width / 3).coerceAtLeast(2)
                val sh = (src.height / 3).coerceAtLeast(2)
                val sx = (src.width - sw) / 2
                val sy = (src.height - sh) / 2
                val dst = Pixmap(128, 128, Pixmap.Format.RGBA8888)
                textura = dst
                val seed = src.getPixel(src.width / 2, src.height / 2)
                for (yy in 0 until 128) {
                    // Reflejar bordes: primero y último píxel coinciden.
                    val fy = if (yy < 64) yy else 127 - yy
                    val srcY = sy + fy * (sh - 1) / 63
                    for (xx in 0 until 128) {
                        val fx = if (xx < 64) xx else 127 - xx
                        val srcX = sx + fx * (sw - 1) / 63
                        val rgba = src.getPixel(srcX, srcY)
                        val color = if ((rgba and 255) < 32) seed else rgba
                        dst.drawPixel(xx, yy, (color and -256) or 255)
                    }
                }
                fondoPastoRapido = Texture(dst).apply {
                    setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat)
                    setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                }
                Gdx.app.log("MAP_GRASS", "Patrón real de grasss.png sin rombos: 128x128")
            } catch (e: Exception) {
                Gdx.app.error("MAP_GRASS", "No fue posible preparar grasss.png", e)
            } finally {
                textura?.dispose()
                fuente?.dispose()
            }
        }
        val tex = fondoPastoRapido ?: return
        val halfW = camera.viewportWidth * camera.zoom * 0.5f
        val halfH = camera.viewportHeight * camera.zoom * 0.5f
        val left = camera.position.x - halfW - 64f
        val bottom = camera.position.y - halfH - 64f
        val w = halfW * 2f + 128f
        val h = halfH * 2f + 128f
        batch.projectionMatrix = camera.combined
        batch.begin()
        try {
            batch.color = Color.WHITE
            val period = 128f
            batch.draw(tex, left, bottom, w, h,
                left / period, bottom / period,
                (left + w) / period, (bottom + h) / period)
        } finally {
            batch.end()
        }
    }

    private fun renderizarMundo(delta: Float) {
        val r = renderer ?: return
        val zoom = camera.zoom
        // La base de césped se mantiene ligera. Las teselas NUEVAS (pisos,
        // caminos decorativos) sobreviven en el Fondo_pasto del runtime.
        if (!pastoDetallado) dibujarPastoRapido(r.batch)
        if (layerIndicesToRender.isNotEmpty()) r.render(layerIndicesToRender)
        // Los objetos de Tiled se renderizan por separado: el renderer isometrico
        // no procesa TiledMapTileMapObject de las capas de objetos.
        // Capas y objetos en el mismo orden que Tiled; edificios comprados
        // intercalados con el resto de la capa Edificios.
        objectLayerRenderer?.render(r.batch, camera) { batch ->
            caminantesCampus.dibujarEnBatch(batch, camera, delta)
        } // EDU_PASO5_PROFUNDIDAD
        // Tráfico (asfalto exterior), aves y helicópteros POR ENCIMA de arbustos.
        animacionesCampus.actualizar(delta)
        r.batch.begin()
        try { animacionesCampus.dibujar(r.batch, camera) }
        finally { r.batch.end() }

        r.batch.begin()
        try {
            r.batch.color = Color.WHITE

            val drawLabels    = zoom <= maxZoomForLabels

            // Los edificios comprados ya se dibujaron en su posición correcta
            // dentro de Edificios; no repetirlos encima de árboles/caminos.

            // ====================== ETIQUETAS (solo si cerca) ======================
            if (drawLabels) {
                // PASO B: Fondos de etiquetas (no comprados ni del rival)
                r.batch.color = Color.WHITE
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada || GestorCuadrillas.trabajo(entry.propiedad.id) != null ||
                        RivalState.posee(entry.propiedad.id)) continue
                    // Culling 2D usando coordenadas de la ETIQUETA
                    if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW * 0.9f, entry.nameBgH * 0.9f)) continue
                    dibujarPildora(r.batch, pildoraEdificio, entry.lWorldX, entry.lWorldY, entry.nameBgW, entry.nameBgH)
                }

                // PASO C: Textos, en dorado (el color viene en nameLayout)
                for (entry in renderEntries) {
                    if (entry.propiedad.comprada || GestorCuadrillas.trabajo(entry.propiedad.id) != null ||
                        RivalState.posee(entry.propiedad.id)) continue
                    val layout = entry.nameLayout ?: continue
                    // Culling 2D usando coordenadas de la ETIQUETA
                    if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW, entry.nameBgH)) continue
                    worldFont.draw(r.batch, layout, entry.nameTextX, entry.nameTextY)
                }

                // Sitios de decoración libres (#11), en cian para distinguirlos de los edificios
                r.batch.color = Color.WHITE
                for (d in decoracionesEnMapa) {
                    if (d.decoracion.comprada || !isVisible(d.centroX, d.centroY, d.nameBgW, d.nameBgH)) continue
                    dibujarPildora(r.batch, pildoraDecoracion, d.centroX, d.centroY, d.nameBgW, d.nameBgH)
                }
                for (d in decoracionesEnMapa) {
                    if (d.decoracion.comprada || !isVisible(d.centroX, d.centroY, d.nameBgW, d.nameBgH)) continue
                    worldFont.draw(r.batch, d.nameLayout, d.centroX - d.nameLayout.width / 2f, d.centroY + d.nameLayout.height / 2f)
                }
            }

            // Resaltado temporal al localizar una decoración desde el catálogo o el aviso de Cárdenas
            if (decoHighlightTimer > 0f) {
                decoHighlightTimer = (decoHighlightTimer - delta).coerceAtLeast(0f)
                decoHighlightPos?.let { pos ->
                    val size = decoHighlightSize * (1f + 0.12f * MathUtils.sin(decoHighlightTimer * 9f))
                    r.batch.setColor(0.2f, 0.95f, 1f, 0.45f)
                    r.batch.draw(highlightTexture, pos.x - size / 2f, pos.y - size / 4f, size, size / 2f)
                    r.batch.color = Color.WHITE
                }
                if (decoHighlightTimer <= 0f) decoHighlightPos = null
            }

            // ====================== OBRAS: tiempo restante o turno en la cola (#13) ======================
            for (entry in renderEntries) {
                val trabajo = GestorCuadrillas.trabajo(entry.propiedad.id) ?: continue
                if (!isVisible(entry.lWorldX, entry.lWorldY, entry.nameBgW, entry.nameBgH)) continue
                val turno = GestorCuadrillas.posicionEnCola(entry.propiedad.id)
                worldFont.color = Color.ORANGE // antes de setText: el layout toma el color de la fuente
                glyph.setText(worldFont, if (turno > 0) "En cola $turno" else "En obra ${TiemposDeObra.texto(trabajo.restante)}")
                val x = entry.lWorldX
                val y = entry.lWorldY + entry.nameBgH * 1.2f
                r.batch.color = Color.WHITE
                dibujarPildora(r.batch, pildoraObra, x, y, glyph.width + 80f, glyph.height + 40f)
                worldFont.draw(r.batch, glyph, x - glyph.width / 2f, y + glyph.height / 2f)
            }
            worldFont.color = Color.WHITE

            // Tutorial highlight
            tutorialHighlightPos?.let { pos ->
                tutorialTimer += delta
                val pulse = 1f + 0.3f * MathUtils.sin(tutorialTimer * 10f)
                val size  = 380f * pulse
                r.batch.color = Color(1f, 0.9f, 0f, 0.45f)
                r.batch.draw(highlightTexture, pos.x - size / 2f, pos.y - size / 4f, size, size / 2f)
                r.batch.color = Color.WHITE
            }

            dibujarBurbujas(r.batch, delta)

        } catch (e: Exception) {
            Gdx.app.error("RENDER", "Error en renderizado de mundo: ${e.message}")
        }
        r.batch.color = Color.WHITE
        r.batch.end()
    }

    /** Burbujas de cobro sobre los edificios listos y los "+$" que suben al cobrar. */
    private fun dibujarBurbujas(batch: com.badlogic.gdx.graphics.g2d.Batch, delta: Float) {
        bubbleAnimTimer += delta
        val bobOffset = MathUtils.sin(bubbleAnimTimer * 4.5f) * 20f
        val baseSize = BUBBLE_SIZE * (1f + 0.08f * MathUtils.sin(bubbleAnimTimer * 5.5f))

        for (entry in renderEntries) {
            if (!entry.propiedad.comprada) continue
            if (!BuildingIncomeManager.tieneIngresoListo(entry.propiedad.id)) continue
            val pos = calcularPosicionBurbuja(entry)
            if (!isVisible(pos.x, pos.y, baseSize, baseSize)) continue
            val drawBX = pos.x - baseSize / 2f
            val drawBY = pos.y + bobOffset - baseSize / 2f

            batch.color = tonoMoneda
            batch.draw(bubbleTexture, drawBX, drawBY, baseSize, baseSize)
            batch.color = Color.WHITE

            // Etiqueta flotante con el importe listo para recaudar
            val monto = BuildingIncomeManager.obtenerGananciasListas(entry.propiedad.id)
            worldFont.color = tonoIngreso
            glyph.setText(worldFont, "+$${formatMoney(monto)}")
            worldFont.draw(batch, glyph, pos.x - glyph.width / 2f, drawBY - 12f)
        }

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
            worldFont.setColor(1f, 0.85f, 0.1f, (1f - progress).coerceIn(0f, 1f))
            glyph.setText(worldFont, effect.text)
            worldFont.draw(batch, glyph, effect.worldX - glyph.width / 2f, effect.worldY)
        }
        // Onda al cobrar y leyenda +$ que se convierte en monedas (#14)
        coinAnimator.renderWorldEffects(batch, worldFont)
        worldFont.color = Color.WHITE
    }

    /**
     * true con una ventana que detiene el juego abierta: una decisión sin responder,
     * el menú de pausa (y lo que se abre desde él), un fin de partida, un reto,
     * la comida o el descanso.
     */
    private fun juegoBloqueado(): Boolean {
        if (decisionWindow != null || avisoMuerteVisible || dialogoActor?.isVisible == true) return true
        for (actor in stage.actors) {
            if (actor is PauseMenuWindow || actor is FinPartidaWindow || actor is DecoracionMenuWindow ||
                actor is MinijuegoWindow || actor is VentanaComida || actor is VentanaDescanso) return true
        }
        return false
    }

    /** @return true si el juego avanzó (no está en pausa ni bloqueado por una ventana). */
    private fun actualizarCicloDeJuego(delta: Float): Boolean {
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
            verificarEventoCardenasDecoracion()
        }

        if (bloqueado || cycleTimeController.estaPausado) return false
        val avance = delta * cycleTimeController.velocidadActual.multiplicador
        GestorCuadrillas.avanzar(avance)
        anunciarTerminadas()
        // Ciclos independientes por edificio con la velocidad seleccionada (1x / 2x).
        // De noche, sin luces, los edificios producen menos (#13).
        val completados = BuildingIncomeManager.actualizar(avance * multiplicadorNoche())
        if (completados.isNotEmpty()) hudDirty = true
        return true
    }

    /**
     * OPTIMIZACIÓN: Ya no hace sumOf en cada frame.
     * Solo recalcula si hudDirty = true (al comprar/mejorar/fin de ciclo).
     */
    private fun actualizarIndicadoresHUD(delta: Float) {
        // También en pausa: una obra puede terminarse pagando o mientras la app estuvo en segundo plano
        anunciarTerminadas()
        val textoObras = "OBRAS ${GestorCuadrillas.ocupadas}/${GestorCuadrillas.cuadrillas}" +
            if (GestorCuadrillas.cola.isEmpty()) "" else " +${GestorCuadrillas.cola.size}"
        if (textoObras != lastObrasKey) {
            lastObrasKey = textoObras
            botonObras?.setText(textoObras)
        }
        // El rival se puede encender o apagar desde el menú con la partida abierta.
        val rivalActivo = Configuracion.rivalActivo
        if (rivalActivo != lastRivalActivo) {
            val habiaEstado = lastRivalActivo != null
            lastRivalActivo = rivalActivo
            lastCuota = -1
            hudDirty  = true
            if (!rivalActivo) rivalShareLabel?.setText("")
            // Aparecen o desaparecen sus edificios del mapa.
            if (habiaEstado) sincronizarEdificiosComprados()
        }

        val estadoCambio = hudDirty
        if (hudDirty) recalcularHUDCache()

        // Bienestar estudiantil y bono de popularidad de las decoraciones (#11).
        // Solo depende de lo comprado: se recalcula cuando cambia el estado, no en cada cuadro.
        val numDecos = DecoracionRepository.cantidadCompradas()
        if (estadoCambio || numDecos != lastDecoCount || lastFelicidad < 0) {
            val felicidad = CampusPopularidadManager.indiceFelicidad()
            lastDecoCount = numDecos
            lastFelicidad = felicidad
            val animo = CampusPopularidadManager.estadoAnimo()
            bienestarLabel?.setText("Bienestar $felicidad%  |  +${CampusPopularidadManager.bonoPopularidadPct()}% pop.")
            bienestarLabel?.color = when (animo) {
                EstadoAnimoEstudiantil.ENTUSIASTA  -> Color.GREEN
                EstadoAnimoEstudiantil.SATISFECHO  -> Color.CYAN
                EstadoAnimoEstudiantil.INCONFORME  -> Color.ORANGE
                EstadoAnimoEstudiantil.RIESGO_PARO -> Color.SALMON
            }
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
            reputationLabel?.setText("Reputación $reputation%")
            reputationLabel?.color = ColoresReputacion.de(reputation)
        }

        // Barra y etiqueta del ciclo escolar; el texto solo se rehace cuando cambia.
        val numCiclo = GameState.ciclosJugados + 1
        val segundos = if (cycleTimeController.estaPausado) -1 else cycleTimeController.segundosRestantes()
        val claveCiclo = numCiclo * 1000 + segundos
        if (claveCiclo != lastCycleKey) {
            lastCycleKey = claveCiclo
            cycleTimerLabel?.setText(
                if (segundos < 0) "Ciclo #$numCiclo (PAUSA)" else "Ciclo #$numCiclo (${segundos}s)"
            )
        }
        cycleProgressFill?.let { fill ->
            fill.width = cycleBarMaxWidth * cycleTimeController.progreso()
            fill.color = when (cycleTimeController.velocidadActual) {
                VelocidadCiclo.PAUSA  -> Color.ORANGE
                VelocidadCiclo.RAPIDO -> Color.GOLD
                VelocidadCiclo.NORMAL -> Color.CYAN
            }
        }

        val saldoVisible = moneyCounter.actualizar(GameState.dinero, delta)
        if (saldoVisible != lastMoney) {
            lastMoney = saldoVisible
            moneyLabel?.setText(formatMoney(lastMoney))
            // Sin fondos el saldo se pinta en rojo (regla de saldo no negativo, Entrega 1)
            moneyLabel?.color = if (GameState.dinero <= 0L) Color.RED else Color.WHITE
        }

        if (cachedTotalAlumnos != lastStudents) {
            lastStudents = cachedTotalAlumnos
            alumnosLabel?.setText(formatAlumnos(lastStudents))
        }

        if (lastXp != ProgresoAdministrador.experiencia) {
            lastXp = ProgresoAdministrador.experiencia
            knowledgeLabel?.setText("N${ProgresoAdministrador.nivelConocimiento} · ${ProgresoAdministrador.xpNivel}/${ProgresoAdministrador.xpSiguienteNivel} XP")
            knowledgeProgress?.setRange(0f, ProgresoAdministrador.xpSiguienteNivel.toFloat())
            knowledgeProgress?.value = ProgresoAdministrador.xpNivel.toFloat()
        }
        if (lastEnergy != ProgresoAdministrador.energia) {
            lastEnergy = ProgresoAdministrador.energia
            energyLabel?.setText("${lastEnergy}/${ProgresoAdministrador.ENERGIA_MAX}")
            energyProgress?.value = lastEnergy.toFloat()
            energyLabel?.color = if (lastEnergy <= 4) Color.ORANGE else Color.CYAN
        }
        if (lastHealth != ProgresoAdministrador.salud) {
            lastHealth = ProgresoAdministrador.salud
            healthLabel?.setText("${lastHealth}/${ProgresoAdministrador.SALUD_MAX}")
            healthProgress?.value = lastHealth.toFloat()
            healthLabel?.color = if (lastHealth <= 25) Color.RED else Color.GREEN
        }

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
        registroDia.observar(GameState.dinero, lastReputation, dia)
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
        val resumen = registroDia.cerrar(GameState.dinero, lastReputation)
        // Si el jugador no cerró el resumen de ayer, se reemplaza en lugar de apilarse.
        resumenDiaVentana?.remove()
        resumenDiaVentana = ResumenDiaWindow(resumen).also { it.show(stage) }
        registroDia.iniciar(cicloDiaNoche.dia(GameState.ciclosJugados), GameState.dinero, lastReputation)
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

    /** Oscurece el mapa de noche y enciende un brillo cálido en los edificios comprados. */
    private fun dibujarNoche() {
        val r = renderer ?: return
        val hora = horaActual()
        val oscuridad = cicloDiaNoche.oscuridad(hora)
        val calido    = cicloDiaNoche.tinteCalido(hora)
        if (oscuridad <= 0.01f && calido <= 0.01f) return
        val luces = cicloDiaNoche.lucesEncendidas(GameState.ciclosJugados)
        val batch = r.batch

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
            if (!entry.propiedad.comprada) continue
            // Con la misma geometría con que se dibuja el edificio en el mapa del #7.
            val geo = geometriaEdificio(entry)
            val w = geo.ancho * 0.8f
            val h = geo.alto * 0.6f
            val x = entry.bWorldX + geo.desplazamientoX
            val y = entry.bWorldY + geo.desplazamientoY + geo.alto * 0.15f
            if (!isVisible(x, y + h / 2f, w, h)) continue
            batch.draw(brillo(), x - w / 2f, y, w, h)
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
        audioAmbiente.suspender()
        cerrarInterior()
        super.hide()
        if (modoCarga) autoGuardado.guardarAhora()
        momentoDePausa = 0L
    }

    // ── Resize / Dispose ──────────────────────────────────────────────
    override fun resize(width: Int, height: Int) {
        super.resize(width, height)
        dialogoActor?.setSize(stage.width, stage.height)
        // Altura virtual fija: misma escala visual en dispositivos distintos.
        camera.viewportHeight = virtualHeight
        camera.viewportWidth = virtualHeight * width.coerceAtLeast(1).toFloat() / height.coerceAtLeast(1).toFloat()
        camera.update()
        interiorAbierto?.actualizarPosicion()
    }

    override fun dispose() {
        cerrarInterior()
        super.dispose()
        pixelBlancoTex?.dispose()
        brilloTex?.dispose()
        backgroundTexture.dispose()
        menuIconTexture.dispose()
        highlightTexture.dispose()
        if (coinAnimatorLazy.isInitialized()) coinAnimator.dispose()
        bubbleTextureCargada?.dispose()
        worldFont.dispose()
        EstiloUI.dispose() // diálogo y píldoras de las etiquetas (#12)
        decoracionTextureCache.values.forEach { it?.dispose() }
        decoracionTextureCache.clear()
        // Un nivel sin fachada propia comparte la textura del nivel 1: liberar cada una una vez.
        buildingTextureCache.values.filterNotNull().toSet().forEach { it.dispose() }
        buildingTextureCache.clear()
        fondoPastoRapido?.dispose()
        renderer?.dispose()
        map?.dispose()
        audioAmbiente.dispose()
        caminantesCampus.dispose()
        animacionesCampus.dispose()
        UIEstiloPaso5.dispose() // EDU_PASO5_RECURSOS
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
                    getBuildingPos("Biblioteca")?.let { targetCameraPos.set(it) }
                    camera.zoom = 6f
                    tutorialHighlightPos = null
                },
                Dialogo("Ing. Cárdenas", "Mira arriba: ahí está tu Dinero. Úsalo sabiamente para expandir el campus.", "sprite_explicando.png"),
                Dialogo("Ing. Cárdenas", "Cada edificio produce dinero a su ritmo. Cuando aparezca una burbuja de monedas encima, tócala para cobrar.", "sprite_hablando.png"),
                Dialogo("Ing. Cárdenas", "A su lado verás el número de Alumnos. Entre más y mejores edificios tengas, más estudiantes atraerás.", "sprite_hablando.png"),
                Dialogo("Ing. Cárdenas", "El Conocimiento crece al superar retos. Cuida tu energía y salud para continuar.", "sprite_serio.png"),
                Dialogo("Ing. Cárdenas", "Para crecer, simplemente toca cualquier edificio o terreno en el mapa.", "sprite_hablando.png") {
                    posEscom?.let {
                        targetCameraPos.set(it.x, it.y, 0f)
                        initialZoom = 3f; camera.zoom = 3f
                        tutorialHighlightPos = it
                    }
                },
                Dialogo("Ing. Cárdenas", "Al tocar un lugar como la ESCOM, se abrirá una ventana para comprarlo o subirlo de nivel.", "sprite_explicando.png"),
                Dialogo("Ing. Cárdenas", "Para mejorar edificios necesitas conocimiento obtenido en sus retos temáticos.", "sprite_hablando.png") {
                    posDireccion?.let {
                        targetCameraPos.set(it.x, it.y, 0f)
                        initialZoom = 4f; camera.zoom = 4f
                        tutorialHighlightPos = it
                    }
                },
                Dialogo("Ing. Cárdenas", "No olvides explorar todo el campus arrastrando el dedo y haciendo zoom.", "sprite_saludando.png") {
                    getBuildingPos("Biblioteca")?.let { targetCameraPos.set(it) }
                    initialZoom = 5f; camera.zoom = 5f
                    tutorialHighlightPos = null
                },
                Dialogo("Ing. Cárdenas", "Y recuerda: con el botón DECORAR, abajo a la derecha, puedes instalar símbolos politécnicos que atraen aspirantes y evitan paros.", "sprite_explicando.png"),
                Dialogo("Ing. Cárdenas", "¡Ahora sí, pon la técnica al servicio de la patria! ¡¡HUÉLUM!!", "sprite_saludando.png")
            ))
        }
    }

    // ── Toasts ────────────────────────────────────────────────────────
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
        val sinFondos = if (esGasto && GameState.dinero <= 0L) " (fondos en cero)" else ""
        eventEfectoLabel?.setText("${signo}\$${formatMoney(cantidad)}$sinFondos: ${evento.descripcion}")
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
        cerrarInterior()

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

    // ── Instituto Rival ───────────────────────────────────────────────
    private fun onRivalAccion(accion: RivalAccion) {
        when (accion) {
            is RivalAccion.Compra -> {
                Gdx.app.log("RIVAL", "Compra ${accion.propId} por ${accion.precio} (dinero=${RivalState.dinero})")
                showRivalToast("Instituto Rival compró: ${accion.nombre}")
                sincronizarEdificiosComprados()
            }
            is RivalAccion.Mejora -> {
                Gdx.app.log("RIVAL", "Mejora ${accion.propId} a nivel ${accion.nivel} por ${accion.costo} (dinero=${RivalState.dinero})")
                showRivalToast("Instituto Rival mejoró: ${accion.nombre} (Nv ${accion.nivel})")
                sincronizarEdificiosComprados()
            }
            is RivalAccion.CambioEstado ->
                Gdx.app.log("RIVAL", "Estado ${accion.de} -> ${accion.a}")
        }
        hudDirty = true
    }

    private fun mostrarFinPartida(resultado: Resultado) {
        val tu = Math.round(MercadoAlumnos.cuotaJugador() * 100).toInt()
        Gdx.app.log("RIVAL", "Fin de partida: $resultado (Tú $tu% | Rival ${100 - tu}%)")
        cerrarInterior()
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

    private companion object {
        /** Tono con que se dibujan los edificios del Instituto Rival. */
        val TINTE_OBRA = Color(0.55f, 0.75f, 1f, 0.55f)
        val TINTE_RIVAL = Color(1f, 0.55f, 0.55f, 1f)
        /** Lado de la burbuja de cobro y radio en que se acepta el toque, en unidades del mundo. */
        const val BUBBLE_SIZE = 360f
        const val BUBBLE_TOUCH_RADIUS = 280f
        /** Desempate de profundidad: con la misma Y, la decoración va después de los objetos de Tiled. */
        const val ORDEN_DECORACIONES = 100_000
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
