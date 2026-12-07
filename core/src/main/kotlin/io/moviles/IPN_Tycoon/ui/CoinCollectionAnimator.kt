package io.moviles.IPN_Tycoon.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.math.Interpolation
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Disposable
import io.moviles.IPN_Tycoon.engine.HudMetricsHelper

/**
 * Orquesta la secuencia completa de animación al recolectar una burbuja de ingresos:
 * 1. "Ponchado" visual de la burbuja (onda expansiva / destello en espacio de mundo).
 * 2. Leyenda flotante `+$X` sobre el edificio.
 * 3. Antes de que la leyenda desaparezca, se transforma en monedas animadas que vuelan
 *    en curva Bézier hacia el recuadro de saldo en la esquina superior izquierda (Stage).
 * 4. Al aterrizar cada moneda, invoca [onCoinLanded] para disparar el rebote del recuadro
 *    de dinero e incrementar progresivamente el contador hasta el total exacto.
 */
class CoinCollectionAnimator(
    defaultCoinTexture: Texture
) : Disposable {

    private var coinTexture: Texture = defaultCoinTexture

    private val popRingTexture: Texture by lazy {
        val size = 128
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        pixmap.setColor(0f, 0f, 0f, 0f)
        pixmap.fill()
        // Aro exterior dorado brillante
        pixmap.setColor(Color(1f, 0.92f, 0.35f, 1f))
        pixmap.fillCircle(size / 2, size / 2, 58)
        pixmap.setColor(0f, 0f, 0f, 0f)
        pixmap.fillCircle(size / 2, size / 2, 46)
        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        tex
    }

    private data class PopBurst(
        val worldX: Float,
        val worldY: Float,
        var life: Float = 0f,
        val maxLife: Float = 0.28f
    )

    private data class FloatingCaption(
        val text: String,
        val totalAmount: Long,
        var worldX: Float,
        var worldY: Float,
        var life: Float = 0f,
        val spawnCoinsAt: Float = 0.42f,
        val maxLife: Float = 0.85f,
        var coinsSpawned: Boolean = false
    )

    private data class FlyingCoin(
        val actor: Image,
        val startX: Float,
        val startY: Float,
        val ctrlX: Float,
        val ctrlY: Float,
        val delay: Float,
        val duration: Float,
        val partialAmount: Long,
        var elapsed: Float = 0f
    )

    private val popBursts = mutableListOf<PopBurst>()
    private val captions = mutableListOf<FloatingCaption>()
    private val flyingCoins = mutableListOf<FlyingCoin>()

    private val overlayGroup = Group().apply {
        touchable = Touchable.disabled
    }

    private val tempVec3 = Vector3()
    private val tempTarget = Vector2()
    private val tempLayout = GlyphLayout()
    private val tempColor = Color()

    var coinTintColor: Color = Color.WHITE
    var popTintColor: Color = Color(1f, 0.9f, 0.25f, 1f)
    var captionColor: Color = Color(1f, 0.88f, 0.18f, 1f)

    /** Adjunta la capa overlay no-bloqueante encima del HUD en el Stage. */
    fun attachToStage(stage: Stage) {
        overlayGroup.remove()
        stage.addActor(overlayGroup)
    }

    /** Permite cambiar la textura de las monedas voladoras (por ejemplo, con otro tema visual). */
    fun setCoinTexture(texture: Texture) {
        coinTexture = texture
    }

    /** Inicia la animación completa desde el toque de una burbuja. */
    fun triggerCollection(worldX: Float, worldY: Float, amount: Long) {
        if (amount <= 0L) return
        popBursts.add(PopBurst(worldX = worldX, worldY = worldY))
        captions.add(
            FloatingCaption(
                text = "+$${HudMetricsHelper.formatMoney(amount)}",
                totalAmount = amount,
                worldX = worldX,
                worldY = worldY + 55f
            )
        )
    }

    /**
     * Actualiza las animaciones de mundo y de monedas en vuelo hacia el HUD.
     */
    fun update(
        delta: Float,
        camera: OrthographicCamera,
        stage: Stage,
        getMoneyTarget: (Vector2) -> Vector2,
        onCoinLanded: (partialAmount: Long) -> Unit
    ) {
        // 1. Actualizar ondas de ponchado
        val burstIt = popBursts.iterator()
        while (burstIt.hasNext()) {
            val b = burstIt.next()
            b.life += delta
            if (b.life >= b.maxLife) burstIt.remove()
        }

        // 2. Actualizar leyendas y transformarlas en monedas antes de que desaparezcan
        val captionIt = captions.iterator()
        while (captionIt.hasNext()) {
            val c = captionIt.next()
            c.life += delta
            c.worldY += 140f * delta

            if (!c.coinsSpawned && c.life >= c.spawnCoinsAt) {
                c.coinsSpawned = true
                spawnCoinsFromCaption(c, camera, stage, getMoneyTarget)
            }

            if (c.life >= c.maxLife) {
                // Red de seguridad: si por un delta grande pasó maxLife sin spawnear
                if (!c.coinsSpawned) {
                    c.coinsSpawned = true
                    spawnCoinsFromCaption(c, camera, stage, getMoneyTarget)
                }
                captionIt.remove()
            }
        }

        // 3. Actualizar monedas voladoras en Stage hacia el recuadro de saldo
        if (flyingCoins.isNotEmpty()) {
            val target = getMoneyTarget(tempTarget)
            val coinIt = flyingCoins.iterator()
            while (coinIt.hasNext()) {
                val fc = coinIt.next()
                fc.elapsed += delta
                if (fc.elapsed < fc.delay) {
                    fc.actor.isVisible = false
                    continue
                }
                fc.actor.isVisible = true
                val tRaw = ((fc.elapsed - fc.delay) / fc.duration).coerceIn(0f, 1f)
                val t = Interpolation.pow2In.apply(tRaw)
                val inv = 1f - t

                // Curva Bézier cuadrática
                val x = inv * inv * fc.startX + 2f * inv * t * fc.ctrlX + t * t * target.x
                val y = inv * inv * fc.startY + 2f * inv * t * fc.ctrlY + t * t * target.y
                val coinSize = MathUtils.lerp(24f, 16f, t)

                fc.actor.setSize(coinSize, coinSize)
                fc.actor.setOrigin(Align.center)
                fc.actor.setPosition(x - coinSize * 0.5f, y - coinSize * 0.5f)
                fc.actor.rotation = tRaw * 360f
                fc.actor.color.a = if (tRaw < 0.1f) tRaw / 0.1f else 1f

                if (tRaw >= 1f) {
                    fc.actor.remove()
                    coinIt.remove()
                    onCoinLanded(fc.partialAmount)
                }
            }
        }
    }

    /**
     * Dibuja en el Batch del mundo las ondas de ponchado y las leyendas `+$X`.
     */
    fun renderWorldEffects(batch: Batch, worldFont: BitmapFont) {
        // Ondas de ponchado de burbuja
        for (b in popBursts) {
            val progress = (b.life / b.maxLife).coerceIn(0f, 1f)
            val size = MathUtils.lerp(320f, 620f, Interpolation.pow2Out.apply(progress))
            val alpha = (1f - progress).coerceIn(0f, 1f)
            tempColor.set(popTintColor.r, popTintColor.g, popTintColor.b, alpha)
            batch.color = tempColor
            batch.draw(popRingTexture, b.worldX - size * 0.5f, b.worldY - size * 0.5f, size, size)
        }
        batch.color = Color.WHITE

        // Leyendas flotantes (+$X) que se encojen suavemente al transformarse en monedas
        for (c in captions) {
            val progress = (c.life / c.maxLife).coerceIn(0f, 1f)
            val alpha = if (progress < 0.55f) {
                1f
            } else {
                (1f - (progress - 0.55f) / 0.45f).coerceIn(0f, 1f)
            }
            tempColor.set(captionColor.r, captionColor.g, captionColor.b, alpha)
            worldFont.color = tempColor
            tempLayout.setText(worldFont, c.text)
            worldFont.draw(batch, tempLayout, c.worldX - tempLayout.width * 0.5f, c.worldY)
        }
    }

    private fun spawnCoinsFromCaption(
        caption: FloatingCaption,
        camera: OrthographicCamera,
        stage: Stage,
        getMoneyTarget: (Vector2) -> Vector2
    ) {
        // Proyectar coordenadas de mundo -> pantalla -> Stage
        tempVec3.set(caption.worldX, caption.worldY, 0f)
        camera.project(tempVec3)
        // camera.project devuelve Y de abajo hacia arriba; Viewport.unproject espera screen Y de arriba hacia abajo
        val screenYTopDown = com.badlogic.gdx.Gdx.graphics.height - tempVec3.y
        val stagePos = stage.viewport.unproject(Vector2(tempVec3.x, screenYTopDown))
        val clampedX = stagePos.x.coerceIn(24f, stage.width - 24f)
        val clampedY = stagePos.y.coerceIn(24f, stage.height - 24f)

        val target = getMoneyTarget(tempTarget)
        val coinCount = when {
            caption.totalAmount >= 200_000L -> 10
            caption.totalAmount >= 50_000L  -> 8
            else                            -> 6
        }

        val baseStep = caption.totalAmount / coinCount
        val remainder = caption.totalAmount % coinCount
        val drawable = TextureRegionDrawable(coinTexture)

        for (i in 0 until coinCount) {
            val spreadX = MathUtils.random(-36f, 36f)
            val spreadY = MathUtils.random(-22f, 26f)
            val sx = clampedX + spreadX
            val sy = clampedY + spreadY

            // Punto de control elevado/arqueado para trayectoria orgánica
            val midX = (sx + target.x) * 0.5f + MathUtils.random(-85f, 85f)
            val midY = kotlin.math.max(sy, target.y) + MathUtils.random(35f, 110f)

            val img = Image(drawable).apply {
                color.set(coinTintColor)
                setSize(22f, 22f)
                setOrigin(Align.center)
                setPosition(sx - 11f, sy - 11f)
                isVisible = false
                touchable = Touchable.disabled
            }
            overlayGroup.addActor(img)

            val partial = baseStep + if (i == coinCount - 1) remainder else 0L
            flyingCoins.add(
                FlyingCoin(
                    actor = img,
                    startX = sx,
                    startY = sy,
                    ctrlX = midX,
                    ctrlY = midY,
                    delay = i * 0.038f,
                    duration = 0.52f + MathUtils.random(-0.04f, 0.08f),
                    partialAmount = partial
                )
            )
        }
    }

    /** Limpia efectos activos (al cambiar de pantalla o reiniciar partida). */
    fun clear() {
        popBursts.clear()
        captions.clear()
        flyingCoins.forEach { it.actor.remove() }
        flyingCoins.clear()
    }

    override fun dispose() {
        clear()
        popRingTexture.dispose()
    }
}
