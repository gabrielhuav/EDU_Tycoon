package io.moviles.IPN_Tycoon.theme

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.kotcrab.vis.ui.VisUI
import com.kotcrab.vis.ui.widget.VisWindow

object AtardecerThemeUi {
    fun colorOf(hex: String, alpha: Float = 1f): Color = Color.valueOf(hex).apply { a = alpha }

    /** Reutiliza el blanco de VisUI y conserva los márgenes del fondo original. */
    fun fondo(color: Color, referencia: Drawable): Drawable =
        VisUI.getSkin().newDrawable("white", color).apply {
            leftWidth = referencia.leftWidth
            rightWidth = referencia.rightWidth
            topHeight = referencia.topHeight
            bottomHeight = referencia.bottomHeight
            minWidth = referencia.minWidth
            minHeight = referencia.minHeight
        }

    fun estilizarVentana(window: VisWindow) {
        if (!ThemeManager.isAtardecerGuinda) return
        val paleta = ThemeManager.palette
        window.background = fondo(colorOf(paleta.oceanBlack, 0.97f), window.background)
        window.titleLabel.color.set(colorOf(paleta.warmYellow))
        tintarBotones(window, colorOf(paleta.coralPink))
    }

    private fun tintarBotones(actor: Actor, tono: Color) {
        if (actor is TextButton && !actor.isDisabled && actor.color == Color.WHITE) {
            actor.color.set(tono)
        }
        if (actor is Group) {
            actor.children.forEach { tintarBotones(it, tono) }
        }
    }
}
