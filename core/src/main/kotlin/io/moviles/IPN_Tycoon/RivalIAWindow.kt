package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.rival.InformeRival
import io.moviles.IPN_Tycoon.rival.formatoDinero
import io.moviles.IPN_Tycoon.rival.nombre
import ktx.scene2d.*

/**
 * "Inteligencia del rival": qué hace el Instituto Rival, por qué, y sus últimas
 * acciones. Se abre desde el menú de pausa; los datos vienen de [InformeRival].
 */
class RivalIAWindow : VisWindow("Inteligencia del rival") {

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val inf = InformeRival.actual()

        add(scene2d.table {
            defaults().left()

            if (!inf.activo) {
                label("Rival desactivado.") { color = Color.CORAL }.cell(padBottom = 6f)
                row()
                label("Actívalo en el menú con \"Instituto Rival\". Dificultad guardada en esta partida: ${inf.perfil.etiqueta}.") {
                    setWrap(true)
                    color = Color.LIGHT_GRAY
                }.cell(width = ANCHO)
                row()
            } else {
                fila("Dificultad:", inf.perfil.etiqueta, Color.ORANGE)
                fila("Estado actual:", inf.estado.nombre(), Color.SALMON)
                fila("Próxima decisión:", inf.proximo.nombre(), Color.SALMON)

                label(inf.motivo) {
                    setWrap(true)
                    color = Color.LIGHT_GRAY
                }.cell(colspan = 2, width = ANCHO, padBottom = 10f)
                row()

                fila("Dinero:", "\$${formatoDinero(inf.dinero)}", Color.GOLD)
                fila("Cuota:", "Rival ${inf.cuotaRivalPct}% | Tú ${100 - inf.cuotaRivalPct}%", Color.ORANGE)
                fila(
                    "Edificios:",
                    if (inf.edificios.isEmpty()) "Ninguno"
                    else inf.edificios.joinToString(", ") { (nombre, nivel) -> "$nombre Nv $nivel" },
                    Color.CYAN
                )

                label("Últimas acciones:") { color = Color.SALMON }.cell(colspan = 2, padTop = 6f, padBottom = 4f)
                row()
                if (inf.ultimas.isEmpty()) {
                    label("Sin acciones desde que se abrió la partida.") {
                        color = Color.LIGHT_GRAY
                    }.cell(colspan = 2)
                    row()
                } else {
                    for (r in inf.ultimas) {
                        label("Ciclo ${r.ciclo}: ${r.texto}") {
                            setWrap(true)
                        }.cell(colspan = 2, width = ANCHO, padBottom = 2f)
                        row()
                    }
                }
            }
        }).pad(18f)

        pack()
        centerWindow()
    }

    /** Fila de dos columnas como en la ventana de estadísticas. */
    private fun KTableWidget.fila(titulo: String, valor: String, colorTitulo: Color) {
        label(titulo) { color = colorTitulo }.cell(padRight = 10f, padBottom = 6f)
        label(valor) { setWrap(true) }.cell(width = ANCHO_VALOR, padBottom = 6f)
        row()
    }

    fun show(stage: Stage) {
        stage.addActor(this)
        toFront()
    }

    private companion object {
        const val ANCHO = 420f
        const val ANCHO_VALOR = 280f
    }
}
