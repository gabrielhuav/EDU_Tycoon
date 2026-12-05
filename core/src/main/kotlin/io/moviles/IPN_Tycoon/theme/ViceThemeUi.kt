package io.moviles.IPN_Tycoon.theme

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.ui.CoinCollectionAnimator
import io.moviles.IPN_Tycoon.ui.TopHudBar
import ktx.assets.toInternalFile

/**
 * Recursos gráficos y utilidades de estilizado Scene2D/VisUI para el tema Vice City (GTA VI).
 */
object ViceThemeUi {

    private var buckMeTexture: Texture? = null
    private var viceStudentsTexture: Texture? = null
    private var viceGradientTexture: Texture? = null
    private var viceWindowTexture: Texture? = null
    private var viceButtonTexture: Texture? = null

    fun colorOf(hex: String, alpha: Float = 1f): Color {
        val c = Color.valueOf(hex)
        c.a = alpha
        return c
    }

    /** Textura PNG sin fondo de BuckMe para barra superior y monedas voladoras. */
    fun getBuckMeTexture(): Texture {
        buckMeTexture?.let { return it }
        val file = "themes/vice_city/icon_buckme.png".toInternalFile()
        val tex = if (file.exists()) {
            Texture(file).apply {
                setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            }
        } else {
            val pixmap = Pixmap(64, 64, Pixmap.Format.RGBA8888)
            pixmap.setColor(colorOf(ThemeManager.VICE_CITY_PALETTE.magenta))
            pixmap.fillCircle(32, 32, 28)
            val fallback = Texture(pixmap)
            pixmap.dispose()
            fallback
        }
        buckMeTexture = tex
        return tex
    }

    /** Textura PNG sin fondo de alumnos en degradado Vice City para la barra superior. */
    fun getViceStudentsTexture(): Texture {
        viceStudentsTexture?.let { return it }
        val file = "themes/vice_city/icon_students_vice.png".toInternalFile()
        val tex = if (file.exists()) {
            Texture(file).apply {
                setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            }
        } else {
            val fallbackFile = "ui/icon_students.png".toInternalFile()
            if (fallbackFile.exists()) {
                Texture(fallbackFile).apply {
                    setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                }
            } else {
                getBuckMeTexture()
            }
        }
        viceStudentsTexture = tex
        return tex
    }

    /** Textura de degradado diagonal Vice City para menús y overlays. */
    fun getViceGradientTexture(): Texture {
        viceGradientTexture?.let { return it }
        val file = "themes/vice_city/bg_vice_gradient.jpg".toInternalFile()
        val tex = if (file.exists()) {
            Texture(file).apply {
                setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            }
        } else {
            crearDegradadoFallback()
        }
        viceGradientTexture = tex
        return tex
    }

    private fun crearDegradadoFallback(): Texture {
        val w = 64
        val h = 64
        val pixmap = Pixmap(w, h, Pixmap.Format.RGBA8888)
        val c1 = colorOf(ThemeManager.VICE_CITY_PALETTE.oceanBlack)
        val c2 = colorOf(ThemeManager.VICE_CITY_PALETTE.magenta)
        val c3 = colorOf(ThemeManager.VICE_CITY_PALETTE.warmYellow)
        val tmp = Color()
        for (y in 0 until h) {
            for (x in 0 until w) {
                val t = ((x.toFloat() / w) + (y.toFloat() / h)) * 0.5f
                if (t < 0.5f) {
                    tmp.set(c1).lerp(c2, t * 2f)
                } else {
                    tmp.set(c2).lerp(c3, (t - 0.5f) * 2f)
                }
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

    /** Textura de botón estilo pixel/bevel en paleta Vice City (menús principales). */
    fun getViceButtonTexture(): Texture {
        viceButtonTexture?.let { return it }
        val p = ThemeManager.VICE_CITY_PALETTE
        val pixmap = Pixmap(12, 12, Pixmap.Format.RGBA8888)
        pixmap.blending = Pixmap.Blending.None
        pixmap.setColor(colorOf(p.buttonBorder))
        pixmap.fillRectangle(0, 0, 12, 12)
        pixmap.setColor(colorOf(p.magenta))
        pixmap.fillRectangle(1, 1, 10, 5)
        pixmap.setColor(colorOf(p.coralPink))
        pixmap.fillRectangle(1, 6, 10, 5)
        pixmap.setColor(colorOf(p.warmYellow))
        pixmap.fillRectangle(1, 1, 10, 1)
        pixmap.setColor(colorOf(p.deepViolet))
        pixmap.fillRectangle(1, 10, 10, 1)
        val tex = Texture(pixmap).apply {
            setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
        }
        pixmap.dispose()
        viceButtonTexture = tex
        return tex
    }

    /** Fondo NinePatch para ventanas VisWindow en modo Vice City. */
    fun getViceWindowDrawable(): NinePatchDrawable {
        val tex = viceWindowTexture ?: run {
            val p = ThemeManager.VICE_CITY_PALETTE
            val size = 32
            val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
            pixmap.blending = Pixmap.Blending.None
            // Borde magenta neón
            pixmap.setColor(colorOf(p.magenta, 0.96f))
            pixmap.fillRectangle(0, 0, size, size)
            // Segundo borde interior azul vice sutil
            pixmap.setColor(colorOf(p.deepViolet, 0.96f))
            pixmap.fillRectangle(2, 2, size - 4, size - 4)
            // Relleno oscuro océano
            pixmap.setColor(colorOf(p.oceanBlack, 0.93f))
            pixmap.fillRectangle(3, 3, size - 6, size - 6)
            val created = Texture(pixmap).apply {
                setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
            }
            pixmap.dispose()
            viceWindowTexture = created
            created
        }
        return NinePatchDrawable(NinePatch(tex, 6, 6, 6, 6))
    }

    /**
     * Aplica la paleta Vice City a una ventana modal/emergente VisWindow
     * (solo si el tema Easter Egg está activo).
     */
    fun estilizarVentana(window: VisWindow) {
        if (!ThemeManager.isViceCity) return
        val p = ThemeManager.VICE_CITY_PALETTE
        window.background = getViceWindowDrawable()
        window.titleLabel.color = colorOf(p.warmYellow)
        estilizarBotonesRecursivo(window, colorOf(p.coralPink))
    }

    private fun estilizarBotonesRecursivo(actor: Actor, buttonTint: Color) {
        if (actor is TextButton && !actor.isDisabled) {
            if (actor.color == Color.WHITE) {
                actor.color = buttonTint
            }
        }
        if (actor is Group) {
            for (child in actor.children) {
                estilizarBotonesRecursivo(child, buttonTint)
            }
        }
    }

    /**
     * Aplica el tema Vice City a la barra superior del Cambio 1 y a las monedas voladoras:
     * - Cambia la paleta de la barra a púrpura/violeta/durazno Vice City.
     * - Reemplaza el ícono de dinero por BuckMe (PNG sin fondo).
     * - Cambia las monedas voladoras a BuckMe.
     * - Mantiene intactos el ícono de alumnos y la barra de progreso de reputación.
     */
    fun aplicarAHudYMonedas(
        topHudBar: TopHudBar,
        coinAnimator: CoinCollectionAnimator,
        defaultBubbleTexture: Texture
    ) {
        if (ThemeManager.isViceCity) {
            val p = ThemeManager.VICE_CITY_PALETTE
            val buckMe = getBuckMeTexture()
            topHudBar.applyPanelTheme(
                panelTint = colorOf(p.deepViolet, 0.96f),
                pillTint = colorOf(p.neonPurple, 0.96f),
                moneyTextColor = colorOf(p.warmYellow)
            )
            topHudBar.setCoinIconDrawable(TextureRegionDrawable(buckMe))
            topHudBar.setStudentsIconDrawable(TextureRegionDrawable(getViceStudentsTexture()), Color.WHITE)
            coinAnimator.setCoinTexture(buckMe)
            coinAnimator.popTintColor = colorOf(p.coralPink)
            coinAnimator.captionColor = colorOf(p.warmYellow)
        } else {
            coinAnimator.setCoinTexture(defaultBubbleTexture)
            coinAnimator.popTintColor = Color(1f, 0.9f, 0.25f, 1f)
            coinAnimator.captionColor = Color(1f, 0.88f, 0.18f, 1f)
        }
    }

    fun dispose() {
        buckMeTexture?.dispose(); buckMeTexture = null
        viceStudentsTexture?.dispose(); viceStudentsTexture = null
        viceGradientTexture?.dispose(); viceGradientTexture = null
        viceWindowTexture?.dispose(); viceWindowTexture = null
        viceButtonTexture?.dispose(); viceButtonTexture = null
    }
}
