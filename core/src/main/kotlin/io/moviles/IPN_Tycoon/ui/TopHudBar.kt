package io.moviles.IPN_Tycoon.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.math.Interpolation
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Disposable
import com.badlogic.gdx.utils.Scaling
import io.moviles.IPN_Tycoon.engine.HudMetricsHelper
import io.moviles.IPN_Tycoon.engine.RangoReputacion
import io.moviles.IPN_Tycoon.engine.VelocidadCiclo
import ktx.actors.onChange
import ktx.assets.toInternalFile

/**
 * Barra HUD superior izquierda rediseñada, compacta e interactiva.
 *
 * Agrupa 3 píldoras clickeables por separado (Dinero, Alumnos y Reputación con barra
 * de progreso reactiva rojo/amarillo/verde) junto con la barra de ciclo escolar y
 * control de velocidad (1x / 2x / PAUSA).
 */
class TopHudBar(
    private val skin: Skin,
    private val onMoneyClicked: () -> Unit,
    private val onStudentsClicked: () -> Unit,
    private val onReputationClicked: () -> Unit,
    private val onToggleSpeed: () -> VelocidadCiclo
) : Table(), Disposable {

    private val ownedTextures = mutableListOf<Texture>()

    private val panelBgDrawable: NinePatchDrawable
    private val pillBgDrawable: NinePatchDrawable
    private val barTrackDrawable: NinePatchDrawable
    private val barFillDrawable: NinePatchDrawable

    private val coinIconImage: Image
    private val studentsIconImage: Image
    private val moneyValueLabel: Label
    private val studentsValueLabel: Label
    private val reputationValueLabel: Label
    private val reputationBarFill: Image
    private val cycleTimerLabel: Label
    private val cycleProgressFill: Image
    private val speedButton: TextButton

    private val moneyPill: Table
    private val studentsPill: Table
    private val reputationPill: Table

    private val repBarMaxWidth = 58f
    private val repBarHeight = 11f
    private val cycleBarMaxWidth = 86f

    private var lastDisplayedMoney: Long = Long.MIN_VALUE
    private var lastStudents: Int = -1
    private var lastReputation: Int = -1

    init {
        val font = skin.getFont("default-font")

        panelBgDrawable = createRoundedDrawable(
            fill = Color(0.08f, 0.09f, 0.13f, 0.78f),
            border = Color(1f, 1f, 1f, 0.16f),
            radius = 10
        )
        pillBgDrawable = createRoundedDrawable(
            fill = Color(0.15f, 0.17f, 0.23f, 0.90f),
            border = Color(1f, 1f, 1f, 0.22f),
            radius = 8
        )
        barTrackDrawable = createRoundedDrawable(
            fill = Color(0.12f, 0.13f, 0.18f, 0.98f),
            border = Color(1f, 1f, 1f, 0.20f),
            radius = 5
        )
        barFillDrawable = createRoundedDrawable(
            fill = Color.WHITE,
            border = Color.WHITE,
            radius = 4
        )

        val coinTex = loadIconTexture("ui/icon_coin.png", "bubble_coin.png")
        val studentsTex = loadIconTexture("ui/icon_students.png", null)

        coinIconImage = Image(TextureRegionDrawable(coinTex)).apply {
            setScaling(Scaling.fit)
        }
        studentsIconImage = Image(TextureRegionDrawable(studentsTex)).apply {
            setScaling(Scaling.fit)
            color = Color(0.55f, 0.92f, 1f, 1f)
        }

        moneyValueLabel = Label("$0", Label.LabelStyle(font, Color(1f, 0.86f, 0.25f, 1f))).apply {
            setFontScale(0.95f)
        }
        studentsValueLabel = Label("0", Label.LabelStyle(font, Color(0.45f, 0.92f, 1f, 1f))).apply {
            setFontScale(0.95f)
        }
        reputationValueLabel = Label("0%", Label.LabelStyle(font, Color.WHITE)).apply {
            setFontScale(0.88f)
        }

        // ── Píldora 1: Dinero (con soporte de rebote y transform) ─────
        moneyPill = createClickablePill(onMoneyClicked).apply {
            isTransform = true
            add(coinIconImage).size(22f, 22f).padRight(5f)
            add(moneyValueLabel).minWidth(56f)
        }

        // ── Píldora 2: Alumnos ────────────────────────────────────────
        studentsPill = createClickablePill(onStudentsClicked).apply {
            add(studentsIconImage).size(26f, 18f).padRight(5f)
            add(studentsValueLabel).minWidth(30f)
        }

        // ── Píldora 3: Reputación (barra reactiva rojo/amarillo/verde) ─
        val repBarGroup = Group().apply {
            setSize(repBarMaxWidth, repBarHeight)
        }
        val repTrackImg = Image(barTrackDrawable).apply {
            setBounds(0f, 0f, repBarMaxWidth, repBarHeight)
        }
        reputationBarFill = Image(barFillDrawable).apply {
            setBounds(1f, 1f, 0f, repBarHeight - 2f)
            color = COLOR_REP_BAJA
        }
        repBarGroup.addActor(repTrackImg)
        repBarGroup.addActor(reputationBarFill)

        reputationPill = createClickablePill(onReputationClicked).apply {
            add(Label("Rep", Label.LabelStyle(font, Color(0.85f, 0.88f, 0.94f, 1f))).apply {
                setFontScale(0.78f)
            }).padRight(5f)
            add(repBarGroup).size(repBarMaxWidth, repBarHeight).padRight(5f)
            add(reputationValueLabel).minWidth(28f)
        }

        // ── Sección de Ciclo Escolar + Velocidad (preservado de main) ─
        cycleTimerLabel = Label("Ciclo #1 (30s)", Label.LabelStyle(font, Color.LIGHT_GRAY)).apply {
            setFontScale(0.76f)
        }
        val cycleTrack = Table().apply {
            background = barTrackDrawable
            val barGroup = Group().apply { setSize(cycleBarMaxWidth, 7f) }
            cycleProgressFill = Image(barFillDrawable).apply {
                color = Color.CYAN
                setBounds(0f, 0f, 0f, 7f)
            }
            barGroup.addActor(cycleProgressFill)
            add(barGroup).size(cycleBarMaxWidth, 7f)
        }
        val cycleInfoTable = Table().apply {
            add(cycleTimerLabel).left().padBottom(2f).row()
            add(cycleTrack).size(cycleBarMaxWidth, 7f).left()
        }

        speedButton = TextButton("1x", skin).apply {
            color = Color.GREEN
            label.setFontScale(0.88f)
            onChange {
                val nuevaVel = onToggleSpeed()
                actualizarEstiloVelocidad(nuevaVel)
            }
        }

        background = panelBgDrawable
        pad(5f, 7f, 5f, 7f)
        defaults().center()
        add(moneyPill).padRight(6f)
        add(studentsPill).padRight(6f)
        add(reputationPill).padRight(8f)
        add(cycleInfoTable).padRight(6f)
        add(speedButton).width(54f).height(28f)
    }

    private fun createClickablePill(onClick: () -> Unit): Table {
        return Table().apply {
            background = pillBgDrawable
            pad(4f, 8f, 4f, 8f)
            touchable = Touchable.enabled
            addListener(object : ClickListener() {
                override fun touchDown(
                    event: InputEvent?,
                    x: Float,
                    y: Float,
                    pointer: Int,
                    button: Int
                ): Boolean {
                    event?.handle()
                    return super.touchDown(event, x, y, pointer, button)
                }

                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    event?.handle()
                    onClick()
                }
            })
        }
    }

    /** Actualiza el monto mostrado en el recuadro de dinero. */
    fun setDisplayedMoney(money: Long) {
        if (money == lastDisplayedMoney) return
        lastDisplayedMoney = money
        moneyValueLabel.setText("$${HudMetricsHelper.formatMoney(money)}")
    }

    /** Actualiza la cantidad de alumnos mostrada. */
    fun setStudents(students: Int) {
        if (students == lastStudents) return
        lastStudents = students
        studentsValueLabel.setText(HudMetricsHelper.formatAlumnos(students))
    }

    /**
     * Actualiza la reputación y el color de la barra de progreso reactiva:
     * - 0..30  -> Rojo
     * - 31..60 -> Amarillo
     * - 61..100 -> Verde
     */
    fun setReputation(reputation: Int) {
        val clamped = reputation.coerceIn(0, 100)
        if (clamped == lastReputation) return
        lastReputation = clamped
        reputationValueLabel.setText("$clamped%")

        val rango = HudMetricsHelper.clasificarReputacion(clamped)
        val fillColor = when (rango) {
            RangoReputacion.BAJA  -> COLOR_REP_BAJA
            RangoReputacion.MEDIA -> COLOR_REP_MEDIA
            RangoReputacion.ALTA  -> COLOR_REP_ALTA
        }

        val innerMax = (repBarMaxWidth - 2f).coerceAtLeast(1f)
        val fillWidth = if (clamped == 0) 0f else (innerMax * (clamped / 100f)).coerceAtLeast(4f)
        reputationBarFill.width = fillWidth
        reputationBarFill.color = fillColor
        reputationValueLabel.color = fillColor
    }

    /** Actualiza el texto y barra de progreso del ciclo escolar. */
    fun setCycleInfo(
        numCiclo: Int,
        segundosRestantes: Int,
        progreso: Float,
        velocidad: VelocidadCiclo
    ) {
        cycleTimerLabel.setText(
            if (velocidad == VelocidadCiclo.PAUSA) "Ciclo #$numCiclo (PAUSA)"
            else "Ciclo #$numCiclo (${segundosRestantes}s)"
        )
        cycleProgressFill.width = cycleBarMaxWidth * progreso.coerceIn(0f, 1f)
        cycleProgressFill.color = when (velocidad) {
            VelocidadCiclo.PAUSA  -> Color.ORANGE
            VelocidadCiclo.RAPIDO -> Color.GOLD
            VelocidadCiclo.NORMAL -> Color.CYAN
        }
    }

    fun actualizarEstiloVelocidad(velocidad: VelocidadCiclo) {
        speedButton.setText(velocidad.etiqueta)
        speedButton.color = when (velocidad) {
            VelocidadCiclo.NORMAL -> Color.GREEN
            VelocidadCiclo.RAPIDO -> Color.CYAN
            VelocidadCiclo.PAUSA  -> Color.ORANGE
        }
    }

    /**
     * Efecto de impacto/rebote en el recuadro de saldo al recibir cada moneda voladora.
     */
    fun triggerMoneyBounce() {
        moneyPill.setOrigin(Align.center)
        moneyPill.clearActions()
        moneyPill.addAction(
            Actions.sequence(
                Actions.scaleTo(1.16f, 1.16f, 0.055f, Interpolation.sineOut),
                Actions.scaleTo(0.95f, 0.95f, 0.055f, Interpolation.sineIn),
                Actions.scaleTo(1.0f, 1.0f, 0.07f, Interpolation.sineOut)
            )
        )
    }

    /**
     * Devuelve el centro del recuadro de dinero en coordenadas del Stage
     * para que las monedas voladoras aterricen exactamente dentro del contador.
     */
    fun getMoneyTargetStagePosition(out: Vector2 = Vector2()): Vector2 {
        out.set(moneyPill.width * 0.5f, moneyPill.height * 0.5f)
        moneyPill.localToStageCoordinates(out)
        return out
    }

    /** Permite sustituir el ícono de moneda (usado por el tema Easter Egg Vice City). */
    fun setCoinIconDrawable(drawable: Drawable) {
        coinIconImage.drawable = drawable
    }

    /** Permite sustituir el ícono de alumnos (usado por el tema Easter Egg Vice City). */
    fun setStudentsIconDrawable(drawable: Drawable, tint: Color = Color.WHITE) {
        studentsIconImage.drawable = drawable
        studentsIconImage.color = tint
    }

    /** Permite aplicar tintes de tema al panel y píldoras sin alterar los íconos/barra de reputación. */
    fun applyPanelTheme(panelTint: Color, pillTint: Color, moneyTextColor: Color) {
        background = panelBgDrawable.tint(panelTint)
        val tintedPill = pillBgDrawable.tint(pillTint)
        moneyPill.background = tintedPill
        studentsPill.background = tintedPill
        reputationPill.background = tintedPill
        moneyValueLabel.style = Label.LabelStyle(moneyValueLabel.style.font, moneyTextColor)
    }

    private fun loadIconTexture(primaryPath: String, fallbackPath: String?): Texture {
        val primary = primaryPath.toInternalFile()
        if (primary.exists()) {
            return Texture(primary).apply {
                setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                ownedTextures.add(this)
            }
        }
        if (fallbackPath != null) {
            val fallback = fallbackPath.toInternalFile()
            if (fallback.exists()) {
                return Texture(fallback).apply {
                    setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                    ownedTextures.add(this)
                }
            }
        }
        val pixmap = Pixmap(32, 32, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.GOLD)
        pixmap.fillCircle(16, 16, 14)
        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        ownedTextures.add(tex)
        return tex
    }

    private fun createRoundedDrawable(fill: Color, border: Color, radius: Int): NinePatchDrawable {
        val size = radius * 2 + 6
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        pixmap.setColor(0f, 0f, 0f, 0f)
        pixmap.fill()

        drawRoundedRect(pixmap, 0, 0, size, size, radius, border)
        if (size > 4) {
            drawRoundedRect(pixmap, 1, 1, size - 2, size - 2, (radius - 1).coerceAtLeast(1), fill)
        }

        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        }
        pixmap.dispose()
        ownedTextures.add(tex)
        val split = radius.coerceAtLeast(2)
        return NinePatchDrawable(NinePatch(tex, split, split, split, split))
    }

    private fun drawRoundedRect(
        pixmap: Pixmap,
        x: Int,
        y: Int,
        w: Int,
        h: Int,
        r: Int,
        color: Color
    ) {
        pixmap.setColor(color)
        pixmap.fillRectangle(x + r, y, w - 2 * r, h)
        pixmap.fillRectangle(x, y + r, w, h - 2 * r)
        pixmap.fillCircle(x + r, y + r, r)
        pixmap.fillCircle(x + w - r - 1, y + r, r)
        pixmap.fillCircle(x + r, y + h - r - 1, r)
        pixmap.fillCircle(x + w - r - 1, y + h - r - 1, r)
    }

    override fun dispose() {
        ownedTextures.forEach { it.dispose() }
        ownedTextures.clear()
    }

    companion object {
        val COLOR_REP_BAJA: Color  = Color.valueOf("E53935")
        val COLOR_REP_MEDIA: Color = Color.valueOf("FBC02D")
        val COLOR_REP_ALTA: Color  = Color.valueOf("43A047")
    }
}
