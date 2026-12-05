package io.moviles.IPN_Tycoon.map

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.maps.objects.RectangleMapObject
import com.badlogic.gdx.maps.tiled.TiledMap
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.utils.Disposable
import io.moviles.IPN_Tycoon.Propiedad
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.theme.ThemeManager
import ktx.assets.toInternalFile
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Renderizador de campus de alto rendimiento e inspiración visual en *Los Sims 3* móvil.
 *
 * Resuelve la caída severa de FPS en zoom out reemplazando el recorrido bruto de
 * 250,000 celdas (500×500) de IsometricTiledMapRenderer por:
 * 1. Un único quad con textura orgánica de césped tileable + mipmaps (1 draw call) que cubre
 *    un terreno verde ampliado eliminando por completo el fondo negro.
 * 2. Culling espacial por chunks de los ~2,977 tiles reales de calles ordenados por textura.
 * 3. Lotes delimitados estilo *Los Sims 3* (jardín, bordes, cercas blancas al comprarse,
 *    sombra de contacto suave bajo edificios) y arboledas variadas (cipreses, árboles frondosos,
 *    árboles otoñales y arbustos) en un único spritesheet con culling espacial.
 */
class OptimizedCampusRenderer(
    map: TiledMap,
    puntosAPropiedad: Map<String, String>
) : Disposable {

    private data class RoadTile(
        val x: Float,
        val y: Float,
        val w: Float,
        val h: Float,
        val region: TextureRegion,
        val textureHash: Int
    )

    private data class LotDiamond(
        val propiedadId: String,
        val topX: Float, val topY: Float,
        val rightX: Float, val rightY: Float,
        val bottomX: Float, val bottomY: Float,
        val leftX: Float, val leftY: Float,
        val minX: Float, val maxX: Float,
        val minY: Float, val maxY: Float
    )

    private data class SceneryProp(
        val x: Float,
        val y: Float,
        val w: Float,
        val h: Float,
        val region: TextureRegion
    )

    private val roadIndex = CampusSpatialIndex<RoadTile>(chunkSize = 2048f)
    private val sceneryIndex = CampusSpatialIndex<SceneryProp>(chunkSize = 2048f)
    private val lots = mutableListOf<LotDiamond>()

    // Texturas cargadas desde assets/campus_rework/ (con mipmaps y fallback procedural)
    private val grassTexture: Texture
    private val viceGrassGradientTexture: Texture
    private val grassDetailOverlayTexture: Texture
    private val ownedExtraTextures = mutableListOf<Texture>()
    private val sceneryAtlasTexture: Texture?
    private val shadowTexture: Texture
    private val linePixelTexture: Texture
    private val lotTurfTexture: Texture

    private val treeRegions: List<TextureRegion>
    private val bushRegion: TextureRegion

    private val tempColor = Color()

    init {
        grassTexture = cargarOGenerarTexturaRepetida("campus_rework/grass_sims3.png") { crearTexturaCespedSims() }
        viceGrassGradientTexture = cargarOGenerarTexturaSimple("campus_rework/grass_vice_city.png") { crearTexturaDegradadoViceCity() }
        grassDetailOverlayTexture = crearTexturaDetallePastoOverlay()
        shadowTexture = crearTexturaSombraSuave()
        linePixelTexture = crearTexturaLinea()
        lotTurfTexture = crearTexturaLote()

        val cypressTex = cargarSpriteConMipmaps("campus_rework/tree_cypress.png")
        val leafyTex   = cargarSpriteConMipmaps("campus_rework/tree_leafy.png")
        val autumnTex  = cargarSpriteConMipmaps("campus_rework/tree_autumn.png")
        val bushTex    = cargarSpriteConMipmaps("campus_rework/bush_flowers.png")

        if (cypressTex != null && leafyTex != null && autumnTex != null && bushTex != null) {
            ownedExtraTextures.addAll(listOf(cypressTex, leafyTex, autumnTex, bushTex))
            sceneryAtlasTexture = null
            treeRegions = listOf(
                TextureRegion(cypressTex),
                TextureRegion(leafyTex),
                TextureRegion(autumnTex)
            )
            bushRegion = TextureRegion(bushTex)
        } else {
            val fallbackAtlas = crearAtlasVegetacionSims()
            sceneryAtlasTexture = fallbackAtlas
            treeRegions = listOf(
                TextureRegion(fallbackAtlas, 0, 0, 128, 160),
                TextureRegion(fallbackAtlas, 128, 0, 128, 160),
                TextureRegion(fallbackAtlas, 256, 0, 128, 160)
            )
            bushRegion = TextureRegion(fallbackAtlas, 384, 0, 128, 160)
        }

        val roadBoxes = extraerCallesDelMapa(map)
        val lotBoxes = extraerLotesDelMapa(map, puntosAPropiedad)
        generarVegetacionCampus(lotBoxes, roadBoxes)
    }

    private fun cargarOGenerarTexturaRepetida(path: String, fallback: () -> Texture): Texture {
        val file = path.toInternalFile()
        return if (file.exists()) {
            Texture(file, true).apply {
                setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat)
                setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
            }
        } else {
            fallback()
        }
    }

    private fun cargarOGenerarTexturaSimple(path: String, fallback: () -> Texture): Texture {
        val file = path.toInternalFile()
        return if (file.exists()) {
            Texture(file).apply {
                setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            }
        } else {
            fallback()
        }
    }

    private fun cargarSpriteConMipmaps(path: String): Texture? {
        val file = path.toInternalFile()
        return if (file.exists()) {
            Texture(file, true).apply {
                setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
            }
        } else null
    }

    /**
     * Dibuja terreno verde expandido, lotes estilo Sims 3, calles y vegetación de fondo.
     */
    fun renderGroundAndRoads(batch: Batch, visibleRect: Rectangle) {
        // 1. Terreno ampliado continuo (pasto verde Sims 3 o degradado Vice City con textura de pasto)
        batch.color = Color.WHITE
        val terrainW = TERRAIN_MAX_X - TERRAIN_MIN_X
        val terrainH = TERRAIN_MAX_Y - TERRAIN_MIN_Y
        val uRepeat = terrainW / GRASS_TILE_WORLD_SIZE
        val vRepeat = terrainH / GRASS_TILE_WORLD_SIZE

        if (ThemeManager.isViceCity) {
            // Capa A: Degradado Vice City continuo a lo largo del campus (1 draw call)
            batch.draw(
                viceGrassGradientTexture,
                TERRAIN_MIN_X,
                TERRAIN_MIN_Y,
                terrainW,
                terrainH
            )
            // Capa B: Textura orgánica tileable de mechones/franjas de pasto encima (1 draw call)
            batch.draw(
                grassDetailOverlayTexture,
                TERRAIN_MIN_X,
                TERRAIN_MIN_Y,
                terrainW,
                terrainH,
                0f,
                0f,
                uRepeat,
                vRepeat
            )
        } else {
            batch.draw(
                grassTexture,
                TERRAIN_MIN_X,
                TERRAIN_MIN_Y,
                terrainW,
                terrainH,
                0f,
                0f,
                uRepeat,
                vRepeat
            )
        }

        // 2. Lotes comprables (césped recortado + borde/cerca blanca estilo Sims 3)
        renderizarLotes(batch, visibleRect)

        // 3. Calles del mapa (solo tiles no-pasto visibles, agrupados por textura)
        batch.color = Color.WHITE
        val pad = 160f
        roadIndex.forEachInBounds(
            visibleRect.x - pad,
            visibleRect.y - pad,
            visibleRect.x + visibleRect.width + pad,
            visibleRect.y + visibleRect.height + pad
        ) { tile ->
            if (tile.x + tile.w >= visibleRect.x &&
                tile.x <= visibleRect.x + visibleRect.width &&
                tile.y + tile.h >= visibleRect.y &&
                tile.y <= visibleRect.y + visibleRect.height
            ) {
                batch.draw(tile.region, tile.x, tile.y, tile.w, tile.h)
            }
        }
    }

    /**
     * Dibuja sombras de contacto suaves debajo de cada edificio adquirido para dar volumen.
     */
    fun renderBuildingShadow(batch: Batch, centerX: Float, baseY: Float, renderW: Float, renderH: Float) {
        val sw = renderW * 0.92f
        val sh = renderH * 0.34f
        if (ThemeManager.isViceCity) {
            tempColor.set(0.05f, 0.01f, 0.13f, 0.42f)
        } else {
            tempColor.set(0.05f, 0.14f, 0.04f, 0.38f)
        }
        batch.color = tempColor
        batch.draw(shadowTexture, centerX - sw * 0.5f, baseY - sh * 0.22f, sw, sh)
        batch.color = Color.WHITE
    }

    /**
     * Dibuja árboles, cipreses, árboles otoñales y arbustos en un solo atlas con culling espacial.
     */
    fun renderScenery(batch: Batch, visibleRect: Rectangle) {
        batch.color = Color.WHITE
        val pad = 420f
        sceneryIndex.forEachInBounds(
            visibleRect.x - pad,
            visibleRect.y - pad,
            visibleRect.x + visibleRect.width + pad,
            visibleRect.y + visibleRect.height + pad
        ) { prop ->
            if (prop.x + prop.w >= visibleRect.x &&
                prop.x - prop.w <= visibleRect.x + visibleRect.width &&
                prop.y + prop.h >= visibleRect.y &&
                prop.y - prop.h <= visibleRect.y + visibleRect.height
            ) {
                batch.draw(prop.region, prop.x - prop.w * 0.5f, prop.y, prop.w, prop.h)
            }
        }
    }

    private fun renderizarLotes(batch: Batch, visibleRect: Rectangle) {
        for (i in lots.indices) {
            val lot = lots[i]
            if (lot.maxX < visibleRect.x || lot.minX > visibleRect.x + visibleRect.width ||
                lot.maxY < visibleRect.y || lot.minY > visibleRect.y + visibleRect.height
            ) {
                continue
            }

            val prop = PropiedadRepository.getPropiedad(lot.propiedadId)
            val comprada = prop?.comprada == true

            // Sutil base de césped cuidado en el interior del lote
            val cx = (lot.leftX + lot.rightX) * 0.5f
            val cy = (lot.topY + lot.bottomY) * 0.5f
            val lotW = (lot.rightX - lot.leftX) * 0.88f
            val lotH = (lot.topY - lot.bottomY) * 0.88f
            val isVice = ThemeManager.isViceCity
            if (isVice) {
                tempColor.set(
                    if (comprada) 0.96f else 0.79f,
                    if (comprada) 0.52f else 0.22f,
                    if (comprada) 0.58f else 0.62f,
                    if (comprada) 0.26f else 0.18f
                )
            } else {
                tempColor.set(
                    if (comprada) 0.52f else 0.48f,
                    if (comprada) 0.82f else 0.78f,
                    if (comprada) 0.30f else 0.26f,
                    if (comprada) 0.35f else 0.22f
                )
            }
            batch.color = tempColor
            batch.draw(lotTurfTexture, cx - lotW * 0.5f, cy - lotH * 0.5f, lotW, lotH)

            // Perímetro del lote: cerca blanca brillante si está comprado (estilo Sims 3),
            // o borde de parcela suave si está disponible para comprar.
            if (comprada) {
                dibujarCercaBlancaSims(batch, lot.topX, lot.topY, lot.rightX, lot.rightY)
                dibujarCercaBlancaSims(batch, lot.rightX, lot.rightY, lot.bottomX, lot.bottomY)
                dibujarCercaBlancaSims(batch, lot.bottomX, lot.bottomY, lot.leftX, lot.leftY)
                dibujarCercaBlancaSims(batch, lot.leftX, lot.leftY, lot.topX, lot.topY)
            } else {
                if (isVice) {
                    tempColor.set(0.0f, 0.82f, 1.0f, 0.58f)
                } else {
                    tempColor.set(0.95f, 0.98f, 0.82f, 0.55f)
                }
                batch.color = tempColor
                dibujarSegmento(batch, lot.topX, lot.topY, lot.rightX, lot.rightY, 24f)
                dibujarSegmento(batch, lot.rightX, lot.rightY, lot.bottomX, lot.bottomY, 24f)
                dibujarSegmento(batch, lot.bottomX, lot.bottomY, lot.leftX, lot.leftY, 24f)
                dibujarSegmento(batch, lot.leftX, lot.leftY, lot.topX, lot.topY, 24f)
            }
        }
        batch.color = Color.WHITE
    }

    private fun dibujarCercaBlancaSims(batch: Batch, x1: Float, y1: Float, x2: Float, y2: Float) {
        // Sombra de la cerca
        tempColor.set(0.12f, 0.24f, 0.08f, 0.45f)
        batch.color = tempColor
        dibujarSegmento(batch, x1, y1 - 14f, x2, y2 - 14f, 26f)

        // Barandal blanco principal
        tempColor.set(0.97f, 0.97f, 0.95f, 0.94f)
        batch.color = tempColor
        dibujarSegmento(batch, x1, y1 + 10f, x2, y2 + 10f, 34f)

        // Postes verticales espaciados (efecto valla blanca Sims 3)
        val dx = x2 - x1
        val dy = y2 - y1
        val dist = kotlin.math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
        val steps = (dist / 220f).toInt().coerceIn(3, 18)
        for (s in 0..steps) {
            val t = s.toFloat() / steps
            val px = x1 + dx * t
            val py = y1 + dy * t
            batch.draw(linePixelTexture, px - 14f, py - 6f, 28f, 68f)
        }
    }

    private fun dibujarSegmento(batch: Batch, x1: Float, y1: Float, x2: Float, y2: Float, thickness: Float) {
        val dx = x2 - x1
        val dy = y2 - y1
        val len = kotlin.math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
        if (len < 1f) return
        val angleDeg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
        batch.draw(
            linePixelTexture,
            x1,
            y1 - thickness * 0.5f,
            0f,
            thickness * 0.5f,
            len,
            thickness,
            1f,
            1f,
            angleDeg,
            0,
            0,
            linePixelTexture.width,
            linePixelTexture.height,
            false,
            false
        )
    }

    private fun extraerCallesDelMapa(map: TiledMap): List<CampusSpatialIndex.Companion.WorldBox> {
        val layer = map.layers["Capa 1"] as? TiledMapTileLayer ?: return emptyList()
        val tileW = layer.tileWidth
        val tileH = layer.tileHeight
        val halfW = tileW * 0.5f
        val halfH = tileH * 0.5f

        val roadBoxes = mutableListOf<CampusSpatialIndex.Companion.WorldBox>()
        var roadCellStride = 0

        for (row in 0 until layer.height) {
            for (col in 0 until layer.width) {
                val cell = layer.getCell(col, row) ?: continue
                val tile = cell.tile ?: continue
                // ID 1 = pasto.png (247,016 celdas) -> omitido porque ya dibujamos el césped en 1 quad
                if (tile.id == GRASS_TILE_GID) continue

                val region = tile.textureRegion ?: continue
                // Habilitar filtrado lineal en los tiles de calle para evitar parpadeo en zoom out
                region.texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)

                val wx = (col * halfW) + (row * halfW) + tile.offsetX
                val wy = (row * halfH) - (col * halfH) + tile.offsetY
                val rw = region.regionWidth.toFloat()
                val rh = region.regionHeight.toFloat()

                roadIndex.insert(
                    wx,
                    wy,
                    RoadTile(
                        x = wx,
                        y = wy,
                        w = rw,
                        h = rh,
                        region = region,
                        textureHash = System.identityHashCode(region.texture)
                    )
                )

                // Guardar cajas espaciadas de carreteras para evitar que nazcan árboles sobre el asfalto
                if (roadCellStride % 3 == 0) {
                    roadBoxes.add(CampusSpatialIndex.Companion.WorldBox(wx - 220f, wy - 180f, wx + rw + 220f, wy + rh + 180f))
                }
                roadCellStride++
            }
        }

        // Ordenar cada chunk por textura para minimizar cambios de estado OpenGL (máximo batching)
        roadIndex.sortChunks(compareBy<RoadTile> { it.textureHash }.thenByDescending { it.y })
        return roadBoxes
    }

    private fun extraerLotesDelMapa(
        map: TiledMap,
        puntosAPropiedad: Map<String, String>
    ): List<CampusSpatialIndex.Companion.WorldBox> {
        val boxes = mutableListOf<CampusSpatialIndex.Companion.WorldBox>()
        val logicaLayer = map.layers["Logica_Clics"] ?: return boxes

        for (obj in logicaLayer.objects.getByType(RectangleMapObject::class.java)) {
            val rawName = obj.name ?: continue
            val propId = puntosAPropiedad[rawName] ?: rawName
            if (PropiedadRepository.getPropiedad(propId) == null) continue

            val r = obj.rectangle
            // 4 esquinas del rectángulo de Tiled convertidas a proyección isométrica de GameScreen:
            // wx = tx + ty, wy = (ty - tx) * 0.5f
            val x0 = r.x; val y0 = r.y
            val x1 = r.x + r.width; val y1 = r.y + r.height

            val topX = x0 + y1; val topY = (y1 - x0) * 0.5f
            val rightX = x1 + y1; val rightY = (y1 - x1) * 0.5f
            val bottomX = x1 + y0; val bottomY = (y0 - x1) * 0.5f
            val leftX = x0 + y0; val leftY = (y0 - x0) * 0.5f

            val minX = minOf(topX, rightX, bottomX, leftX)
            val maxX = maxOf(topX, rightX, bottomX, leftX)
            val minY = minOf(topY, rightY, bottomY, leftY)
            val maxY = maxOf(topY, rightY, bottomY, leftY)

            lots.add(
                LotDiamond(
                    propiedadId = propId,
                    topX = topX, topY = topY,
                    rightX = rightX, rightY = rightY,
                    bottomX = bottomX, bottomY = bottomY,
                    leftX = leftX, leftY = leftY,
                    minX = minX, maxX = maxX,
                    minY = minY, maxY = maxY
                )
            )
            boxes.add(CampusSpatialIndex.Companion.WorldBox(minX, minY, maxX, maxY))
        }
        return boxes
    }

    private fun generarVegetacionCampus(
        lotBoxes: List<CampusSpatialIndex.Companion.WorldBox>,
        roadBoxes: List<CampusSpatialIndex.Companion.WorldBox>
    ) {
        val rng = Random(20261203L)
        val totalIntentos = 560

        for (i in 0 until totalIntentos) {
            val wx = rng.nextFloat() * (MapCameraController.WORLD_MAX_X - MapCameraController.WORLD_MIN_X + 6000f) +
                (MapCameraController.WORLD_MIN_X - 3000f)
            val wy = rng.nextFloat() * (MapCameraController.WORLD_MAX_Y - MapCameraController.WORLD_MIN_Y + 4000f) +
                (MapCameraController.WORLD_MIN_Y - 2000f)

            // No colocar árboles dentro de lotes comprables ni encima de avenidas
            if (CampusSpatialIndex.overlapsAnyBox(wx, wy, lotBoxes, pad = 420f)) continue
            if (CampusSpatialIndex.overlapsAnyBox(wx, wy, roadBoxes, pad = 120f)) continue

            val esArbusto = rng.nextFloat() < 0.24f
            val region = if (esArbusto) bushRegion else treeRegions[rng.nextInt(treeRegions.size)]
            val scale = if (esArbusto) {
                rng.nextFloat() * 0.35f + 0.55f
            } else {
                rng.nextFloat() * 0.45f + 0.90f
            }
            val w = 640f * scale
            val h = 800f * scale
            sceneryIndex.insert(wx, wy, SceneryProp(wx, wy, w, h, region))
        }

        // Ordenar de arriba a abajo dentro de cada chunk para solapamiento isométrico natural
        sceneryIndex.sortChunks(compareByDescending { it.y })
    }

    // ── Generadores de texturas estilo Los Sims 3 móvil ───────────────

    private fun crearTexturaCespedSims(): Texture {
        val size = 256
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        val rng = Random(42L)

        // Base verde césped vivo estilo Sims 3
        for (y in 0 until size) {
            for (x in 0 until size) {
                // Ondulación suave diagonal + microtextura orgánica tileable
                val wave = sin((x + y) * (2.0 * Math.PI / size)).toFloat() * 0.032f +
                    cos((x - y) * (4.0 * Math.PI / size)).toFloat() * 0.022f
                val noise = (rng.nextFloat() - 0.5f) * 0.045f
                val r = (0.42f + wave + noise).coerceIn(0.30f, 0.56f)
                val g = (0.68f + wave * 1.2f + noise).coerceIn(0.55f, 0.80f)
                val b = (0.21f + wave * 0.5f + noise * 0.6f).coerceIn(0.14f, 0.32f)
                pixmap.setColor(r, g, b, 1f)
                pixmap.drawPixel(x, y)
            }
        }

        // Pequeños mechones de pasto y flores sutiles para sensación orgánica
        for (i in 0 until 220) {
            val px = rng.nextInt(size)
            val py = rng.nextInt(size)
            val bright = rng.nextBoolean()
            pixmap.setColor(
                if (bright) Color(0.54f, 0.78f, 0.28f, 0.85f)
                else Color(0.33f, 0.58f, 0.17f, 0.85f)
            )
            pixmap.drawPixel(px, py)
            pixmap.drawPixel((px + 1) % size, py)
            pixmap.drawPixel(px, (py + 1) % size)
        }

        val tex = Texture(pixmap, true).apply {
            setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat)
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        return tex
    }

    /**
     * Genera un degradado diagonal suave con la paleta oficial GTA VI / Vice City
     * (Deep Violet -> Purple -> Magenta -> Coral Pink -> Miami Peach -> Warm Yellow)
     * para bañar el terreno cuando el Easter Egg está activo.
     */
    private fun crearTexturaDegradadoViceCity(): Texture {
        val size = 256
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        val p = ThemeManager.VICE_CITY_PALETTE
        val stops = arrayOf(
            0.00f to Color.valueOf(p.deepViolet),
            0.22f to Color.valueOf(p.neonPurple),
            0.46f to Color.valueOf(p.magenta),
            0.68f to Color.valueOf(p.coralPink),
            0.85f to Color.valueOf(p.miamiPeach),
            1.00f to Color.valueOf(p.warmYellow)
        )
        val tmp = Color()

        for (y in 0 until size) {
            for (x in 0 until size) {
                // Degradado diagonal desde esquina superior izquierda (violeta) a inferior derecha (durazno/oro)
                val nx = x.toFloat() / (size - 1)
                val ny = y.toFloat() / (size - 1)
                val t = (nx * 0.55f + ny * 0.45f).coerceIn(0f, 1f)

                var idx = 0
                while (idx < stops.size - 2 && t > stops[idx + 1].first) {
                    idx++
                }
                val (t0, c0) = stops[idx]
                val (t1, c1) = stops[idx + 1]
                val localT = ((t - t0) / (t1 - t0)).coerceIn(0f, 1f)
                tmp.set(c0).lerp(c1, localT)
                pixmap.setColor(tmp)
                pixmap.drawPixel(x, y)
            }
        }

        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        return tex
    }

    /**
     * Textura semitransparente y repetible de relieve/mechones de pasto orgánico
     * que se superpone sobre el degradado Vice City para conservar el aspecto táctil de césped.
     */
    private fun crearTexturaDetallePastoOverlay(): Texture {
        val size = 256
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        val rng = Random(42L)

        for (y in 0 until size) {
            for (x in 0 until size) {
                val wave = sin((x + y) * (2.0 * Math.PI / size)).toFloat() * 0.5f +
                    cos((x - y) * (4.0 * Math.PI / size)).toFloat() * 0.35f
                val noise = (rng.nextFloat() - 0.5f) * 0.9f
                val v = wave + noise
                if (v >= 0f) {
                    // Destellos claros de hojas de pasto
                    pixmap.setColor(1f, 0.92f, 0.98f, (v * 0.14f).coerceIn(0f, 0.22f))
                } else {
                    // Sombras suaves de relieve de pasto en tono violeta profundo
                    pixmap.setColor(0.10f, 0.02f, 0.18f, (-v * 0.18f).coerceIn(0f, 0.26f))
                }
                pixmap.drawPixel(x, y)
            }
        }

        // Mechones finos de césped repetibles
        for (i in 0 until 320) {
            val px = rng.nextInt(size)
            val py = rng.nextInt(size)
            val bright = rng.nextBoolean()
            pixmap.setColor(
                if (bright) Color(1f, 0.88f, 0.72f, 0.30f)
                else Color(0.16f, 0.03f, 0.28f, 0.34f)
            )
            pixmap.drawPixel(px, py)
            pixmap.drawPixel((px + 1) % size, py)
            pixmap.drawPixel(px, (py + 1) % size)
            pixmap.drawPixel((px + 1) % size, (py + 2) % size)
        }

        val tex = Texture(pixmap, true).apply {
            setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat)
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        return tex
    }

    private fun crearAtlasVegetacionSims(): Texture {
        val pixmap = Pixmap(512, 160, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.SourceOver
        pixmap.setColor(0f, 0f, 0f, 0f)
        pixmap.fill()

        // Slot 0 (x=0): Ciprés verde esbelto (igual que en la referencia Sims 3)
        dibujarSombraArbol(pixmap, 64, 142, 34, 14)
        dibujarTronco(pixmap, 64, 140, 12, 30)
        dibujarFollajeElipse(pixmap, 64, 88, 28, 48, Color.valueOf("2E7D32"), Color.valueOf("55B44A"), Color.valueOf("81D468"))

        // Slot 1 (x=128): Árbol frondoso verde
        dibujarSombraArbol(pixmap, 192, 142, 42, 16)
        dibujarTronco(pixmap, 192, 140, 14, 38)
        dibujarFollajeElipse(pixmap, 174, 86, 26, 26, Color.valueOf("2A6E2B"), Color.valueOf("4DA843"), Color.valueOf("79C963"))
        dibujarFollajeElipse(pixmap, 210, 88, 26, 26, Color.valueOf("2A6E2B"), Color.valueOf("4DA843"), Color.valueOf("79C963"))
        dibujarFollajeElipse(pixmap, 192, 66, 32, 32, Color.valueOf("2E7D32"), Color.valueOf("58B84E"), Color.valueOf("8DE072"))

        // Slot 2 (x=256): Árbol otoñal dorado/naranja (presente en la referencia Sims 3)
        dibujarSombraArbol(pixmap, 320, 142, 40, 16)
        dibujarTronco(pixmap, 320, 140, 14, 36)
        dibujarFollajeElipse(pixmap, 304, 86, 24, 24, Color.valueOf("9E5A16"), Color.valueOf("D68A27"), Color.valueOf("F3B649"))
        dibujarFollajeElipse(pixmap, 336, 88, 24, 24, Color.valueOf("9E5A16"), Color.valueOf("D68A27"), Color.valueOf("F3B649"))
        dibujarFollajeElipse(pixmap, 320, 68, 30, 30, Color.valueOf("B56B1B"), Color.valueOf("E59E32"), Color.valueOf("FFCC66"))

        // Slot 3 (x=384): Arbusto con flores sutiles
        dibujarSombraArbol(pixmap, 448, 144, 32, 12)
        dibujarFollajeElipse(pixmap, 434, 130, 18, 16, Color.valueOf("286B29"), Color.valueOf("479E41"), Color.valueOf("72C462"))
        dibujarFollajeElipse(pixmap, 462, 130, 18, 16, Color.valueOf("286B29"), Color.valueOf("479E41"), Color.valueOf("72C462"))
        dibujarFollajeElipse(pixmap, 448, 122, 22, 18, Color.valueOf("2F7E32"), Color.valueOf("59B84F"), Color.valueOf("8AE073"))
        pixmap.setColor(Color.valueOf("FFE066"))
        pixmap.fillCircle(440, 120, 3)
        pixmap.fillCircle(456, 124, 3)
        pixmap.setColor(Color.valueOf("FF8A80"))
        pixmap.fillCircle(448, 114, 3)

        val tex = Texture(pixmap, true).apply {
            setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        return tex
    }

    private fun dibujarSombraArbol(pixmap: Pixmap, cx: Int, cy: Int, rx: Int, ry: Int) {
        pixmap.setColor(0.06f, 0.16f, 0.05f, 0.34f)
        for (dy in -ry..ry) {
            val factor = kotlin.math.sqrt((1.0 - (dy.toDouble() * dy) / (ry * ry)).coerceAtLeast(0.0))
            val hw = (rx * factor).toInt()
            pixmap.fillRectangle(cx - hw, cy + dy, hw * 2, 1)
        }
    }

    private fun dibujarTronco(pixmap: Pixmap, cx: Int, bottomY: Int, width: Int, height: Int) {
        pixmap.setColor(Color.valueOf("5D4037"))
        pixmap.fillRectangle(cx - width / 2, bottomY - height, width, height)
        pixmap.setColor(Color.valueOf("795548"))
        pixmap.fillRectangle(cx - width / 2 + 2, bottomY - height, (width / 3).coerceAtLeast(2), height)
    }

    private fun dibujarFollajeElipse(
        pixmap: Pixmap,
        cx: Int,
        cy: Int,
        rx: Int,
        ry: Int,
        dark: Color,
        mid: Color,
        light: Color
    ) {
        // Sombra inferior
        fillEllipse(pixmap, cx, cy + 3, rx, ry, dark)
        // Cuerpo principal
        fillEllipse(pixmap, cx, cy, (rx * 0.92f).toInt(), (ry * 0.92f).toInt(), mid)
        // Brillo superior izquierdo
        fillEllipse(pixmap, cx - rx / 4, cy - ry / 4, (rx * 0.52f).toInt(), (ry * 0.52f).toInt(), light)
    }

    private fun fillEllipse(pixmap: Pixmap, cx: Int, cy: Int, rx: Int, ry: Int, color: Color) {
        if (rx <= 0 || ry <= 0) return
        pixmap.setColor(color)
        for (dy in -ry..ry) {
            val f = kotlin.math.sqrt((1.0 - (dy.toDouble() * dy) / (ry * ry)).coerceAtLeast(0.0))
            val hw = (rx * f).toInt()
            if (hw > 0) pixmap.fillRectangle(cx - hw, cy + dy, hw * 2, 1)
        }
    }

    private fun crearTexturaSombraSuave(): Texture {
        val size = 128
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        val half = size / 2f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = (x - half) / half
                val dy = (y - half) / half
                val d = kotlin.math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                val alpha = (1f - d).coerceIn(0f, 1f)
                pixmap.setColor(1f, 1f, 1f, alpha * alpha)
                pixmap.drawPixel(x, y)
            }
        }
        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        return tex
    }

    private fun crearTexturaLote(): Texture {
        val size = 128
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        val half = size / 2f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val diamondDist = abs(x - half) / half + abs(y - half) / half
                val alpha = if (diamondDist <= 1f) 1f else 0f
                pixmap.setColor(1f, 1f, 1f, alpha)
                pixmap.drawPixel(x, y)
            }
        }
        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        return tex
    }

    private fun crearTexturaLinea(): Texture {
        val pixmap = Pixmap(4, 4, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        return tex
    }

    override fun dispose() {
        grassTexture.dispose()
        viceGrassGradientTexture.dispose()
        grassDetailOverlayTexture.dispose()
        sceneryAtlasTexture?.dispose()
        ownedExtraTextures.forEach { it.dispose() }
        ownedExtraTextures.clear()
        shadowTexture.dispose()
        linePixelTexture.dispose()
        lotTurfTexture.dispose()
        roadIndex.clear()
        sceneryIndex.clear()
    }

    companion object {
        private const val GRASS_TILE_GID = 1
        private const val GRASS_TILE_WORLD_SIZE = 2048f

        // Terreno verde expandido mucho más allá de los límites de cámara -> 0% fondo negro
        private const val TERRAIN_MIN_X = -18_000f
        private const val TERRAIN_MAX_X = 48_000f
        private const val TERRAIN_MIN_Y = -24_000f
        private const val TERRAIN_MAX_Y = 26_000f
    }
}
