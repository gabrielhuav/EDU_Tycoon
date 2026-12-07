package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import io.moviles.IPN_Tycoon.theme.AtardecerThemeUi
import io.moviles.IPN_Tycoon.theme.ThemeManager

/** HOTFIX_PASO5_V3_HUD: barra fina dentro de cada tarjeta, sin solapamientos. */
object HUDTematico {
    data class Componentes(
        val raiz: Table,
        val energia: ProgressBar,
        val salud: ProgressBar,
        val xp: ProgressBar,
        /** Tarjeta de DINERO: destino de las monedas voladoras y su rebote (#14). */
        val dinero: Table
    )

    fun crear(
        dinero: Label, alumnos: Label, conocimiento: Label,
        energiaTexto: Label, saludTexto: Label,
        alDinero: (() -> Unit)? = null,
        alAlumnos: (() -> Unit)? = null,
        alMenu: () -> Unit
    ): Componentes {
        val energiaBar = UIEstiloPaso5.barra(20f, ProgresoAdministrador.energia.toFloat(), "energia")
        val saludBar = UIEstiloPaso5.barra(100f, ProgresoAdministrador.salud.toFloat(), "salud")
        val xpBar = UIEstiloPaso5.barra(
            ProgresoAdministrador.xpSiguienteNivel.toFloat(),
            ProgresoAdministrador.xpNivel.toFloat(), "xp"
        )

        val tema = ThemeManager.palette.takeIf { ThemeManager.isAtardecerGuinda }
        val panel = UIEstiloPaso5.panel.let { normal ->
            tema?.let { AtardecerThemeUi.fondo(AtardecerThemeUi.colorOf(it.deepViolet), normal) } ?: normal
        }
        val tonoTitulo = tema?.let { AtardecerThemeUi.colorOf(it.warmYellow) } ?: UIEstiloPaso5.celeste

        fun tarjeta(
            titulo: String, icono: String, valor: Label,
            barra: ProgressBar?, ancho: Float,
            alTocar: (() -> Unit)? = null
        ): Table {
            val tarjeta = Table().apply {
                background = panel
                pad(4f)
            }
            UIEstiloPaso5.icono("ui/hud/$icono.png")?.let {
                if (tema != null) {
                    when (icono) {
                        "monedas" -> it.color.set(AtardecerThemeUi.colorOf(tema.coralPink))
                        "alumnos" -> it.color.set(AtardecerThemeUi.colorOf(tema.warmYellow))
                    }
                }
                tarjeta.add(it).size(27f).padRight(4f).center()
            }
            val contenido = Table()
            val rotulo = UIEstiloPaso5.etiqueta(titulo, tonoTitulo).apply {
                setFontScale(0.70f)
            }
            valor.setFontScale(0.78f)
            contenido.add(rotulo).left().height(13f).row()
            contenido.add(valor).left().height(16f).row()
            if (barra != null) {
                contenido.add(barra).width(ancho - 43f).height(6f)
                    .padTop(2f).left().row()
            }
            tarjeta.add(contenido).left().expandX()
            if (alTocar != null) {
                // Tocar la tarjeta abre su ventana de detalle (#14)
                tarjeta.touchable = Touchable.enabled
                tarjeta.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) = alTocar()
                })
            }
            return tarjeta
        }

        val fila = Table()
        fila.add(tarjeta("ENERGÍA", "energia", energiaTexto, energiaBar, 130f))
            .width(130f).height(50f).padRight(4f)
        fila.add(tarjeta("SALUD", "salud", saludTexto, saludBar, 126f))
            .width(126f).height(50f).padRight(4f)
        // isTransform solo en DINERO: necesita escalar para el rebote de las monedas.
        val dineroTarjeta = tarjeta(if (tema == null) "DINERO" else "FICHAS", "monedas", dinero, null, 119f, alDinero).apply { isTransform = true }
        fila.add(dineroTarjeta)
            .width(119f).height(50f).padRight(4f)
        fila.add(tarjeta("ALUMNOS", "alumnos", alumnos, null, 122f, alAlumnos))
            .width(122f).height(50f).padRight(4f)
        fila.add(tarjeta("CONOCIMIENTO", "conocimiento", conocimiento, xpBar, 172f))
            .width(172f).height(50f).padRight(4f)
        val menu = UIEstiloPaso5.boton("MENÚ").apply {
            label.setFontScale(0.82f)
            if (tema != null) {
                style.up = AtardecerThemeUi.fondo(AtardecerThemeUi.colorOf(tema.buttonFill), style.up)
                style.down = AtardecerThemeUi.fondo(AtardecerThemeUi.colorOf(tema.buttonBorder), style.down)
                setStyle(style)
            }
        }
        menu.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) = alMenu()
        })
        fila.add(menu).size(48f, 44f)

        val raiz = Table().apply {
            setFillParent(true)
            top()
            add(fila).padTop(3f).center()
        }
        return Componentes(raiz, energiaBar, saludBar, xpBar, dineroTarjeta)
    }
}
