package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.kotcrab.vis.ui.widget.VisLabel
import com.kotcrab.vis.ui.widget.VisRadioButton
import com.kotcrab.vis.ui.widget.VisTextButton
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.rival.OpcionRival
import ktx.actors.onChange

/**
 * Selector de dificultad del Instituto Rival al crear una partida nueva.
 * "Sin rival" viene marcado porque el rival está apagado por defecto.
 */
class DificultadRivalWindow(
    private val onConfirmar: (OpcionRival) -> Unit
) : VisWindow("Nueva partida") {

    var seleccion: OpcionRival = OpcionRival.PREDETERMINADA
        private set

    init {
        isModal = true
        isMovable = false
        addCloseButton()
        closeOnEscape()

        val grupo = ButtonGroup<VisRadioButton>()
        val contenido = Table().apply { defaults().left() }

        contenido.add(VisLabel("Instituto Rival controlado por IA", Color.GOLD)).padBottom(8f).row()

        for (opcion in OpcionRival.values()) {
            val radio = VisRadioButton(opcion.etiqueta).apply {
                onChange { if (isChecked) seleccion = opcion }
            }
            grupo.add(radio)
            radio.isChecked = opcion == OpcionRival.PREDETERMINADA

            val descripcion = VisLabel(opcion.descripcion, Color.LIGHT_GRAY).apply { setWrap(true) }

            // Toda la fila (no solo el círculo) elige la opción: área táctil más grande.
            val fila = Table().apply {
                touchable = Touchable.enabled
                left()
                add(radio).left().row()
                add(descripcion).width(ANCHO_TEXTO).padLeft(28f).left()
                addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        radio.isChecked = true
                    }
                })
            }
            contenido.add(fila).minHeight(ALTO_MIN_FILA).fillX().padBottom(4f).row()
        }

        val botones = Table().apply {
            add(VisTextButton("Cancelar").apply {
                onChange { this@DificultadRivalWindow.remove() }
            }).width(140f).height(ALTO_MIN_FILA).padRight(12f)
            add(VisTextButton("Comenzar").apply {
                color = Color.GREEN
                onChange {
                    this@DificultadRivalWindow.remove()
                    onConfirmar(seleccion)
                }
            }).width(140f).height(ALTO_MIN_FILA)
        }
        contenido.add(botones).center().padTop(10f)

        add(contenido).pad(14f)
        pack()
        centerWindow()
    }

    fun show(stage: Stage) { stage.addActor(this) }

    private companion object {
        const val ANCHO_TEXTO = 380f
        /** Alto mínimo de cada opción y botón (área táctil cómoda en el celular). */
        const val ALTO_MIN_FILA = 52f
    }
}
