package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.kotcrab.vis.ui.widget.VisLabel
import com.kotcrab.vis.ui.widget.VisTextButton
import com.kotcrab.vis.ui.widget.VisWindow
import ktx.actors.onChange

/**
 * Diálogo modal de confirmación antes de borrar un slot de partida guardada.
 */
class ConfirmarEliminarSlotWindow(
    slotNum: Int,
    data: GameSaveData,
    private val onConfirmar: () -> Unit,
) : VisWindow("Eliminar partida") {

    init {
        isModal = true
        isMovable = false
        addCloseButton()
        closeOnEscape()

        val contenido = Table().apply { defaults().left() }

        val mensaje = VisLabel(
            SaveSlotDeleteRules.mensajeConfirmacion(
                slotNum = slotNum,
                nombreEscuela = data.nombreEscuela,
                nombreJugador = data.nombreJugador,
                ciclosJugados = data.ciclosJugados,
            ),
            Color.WHITE,
        ).apply { setWrap(true) }

        val advertencia = VisLabel(
            "Esta acción no se puede deshacer.",
            Color.GOLD,
        ).apply { setWrap(true) }

        contenido.add(mensaje).width(ANCHO_TEXTO).padBottom(8f).row()
        contenido.add(advertencia).width(ANCHO_TEXTO).padBottom(14f).row()

        val botones = Table().apply {
            add(VisTextButton("Cancelar").apply {
                onChange { this@ConfirmarEliminarSlotWindow.remove() }
            }).width(140f).height(ALTO_BOTON).padRight(12f)

            add(VisTextButton("Eliminar").apply {
                color = Color.valueOf("cc4444")
                onChange {
                    this@ConfirmarEliminarSlotWindow.remove()
                    onConfirmar()
                }
            }).width(140f).height(ALTO_BOTON)
        }
        contenido.add(botones).center()

        add(contenido).pad(14f)
        pack()
        centerWindow()
    }

    fun show(stage: Stage) {
        stage.addActor(this)
    }

    private companion object {
        const val ANCHO_TEXTO = 360f
        const val ALTO_BOTON = 52f
    }
}
