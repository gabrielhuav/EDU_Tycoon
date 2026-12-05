package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.Align
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.ResumenDia
import ktx.actors.onChange
import ktx.scene2d.*
import kotlin.math.abs

/** Ventana que aparece al amanecer con lo que pasó el día anterior. */
class ResumenDiaWindow(resumen: ResumenDia) : VisWindow("Fin del día ${resumen.dia}") {

    init {
        closeOnEscape()
        isModal = false

        add(scene2d.table {
            label("¡Buenos días! Así terminó el día ${resumen.dia}:") {
                color = Color.GOLD
            }.cell(padBottom = 10f)
            row()

            // Tabla de dos columnas: concepto | cantidad
            table {
                fila(this, "Ganado:", Color.GREEN, "+\$${fmt(resumen.ganado)}", Color.WHITE)
                fila(this, "Gastado:", Color.ORANGE, "-\$${fmt(resumen.gastado)}", Color.WHITE)
                fila(
                    this, "Balance:", Color.CYAN,
                    signo(resumen.balance) + "\$${fmt(abs(resumen.balance))}",
                    if (resumen.balance >= 0) Color.GREEN else Color.RED
                )
                fila(
                    this, "Reputación:", Color.GOLD,
                    signo(resumen.cambioReputacion.toLong()) + "${abs(resumen.cambioReputacion)}%",
                    if (resumen.cambioReputacion >= 0) Color.GREEN else Color.RED
                )
            }.cell(expandX = true, fillX = true, padBottom = 12f)
            row()

            textButton("Empezar día ${resumen.dia + 1}") {
                onChange { this@ResumenDiaWindow.remove() }
            }.cell(expandX = true, fillX = true)
        }).pad(18f).minWidth(280f)

        pack()
        centerWindow()
    }

    private fun fila(tabla: KTableWidget, concepto: String, colorConcepto: Color, valor: String, colorValor: Color) {
        tabla.add(com.badlogic.gdx.scenes.scene2d.ui.Label(concepto, skin).apply {
            color = colorConcepto
            setAlignment(Align.left)
        }).expandX().fillX().padRight(12f).padBottom(6f)
        tabla.add(com.badlogic.gdx.scenes.scene2d.ui.Label(valor, skin).apply {
            color = colorValor
            setAlignment(Align.right)
        }).padBottom(6f)
        tabla.row()
    }

    fun show(stage: Stage) { stage.addActor(this) }

    private fun signo(v: Long) = if (v >= 0) "+" else "-"

    private fun fmt(v: Long) = when {
        v >= 1_000_000L -> "${"%.1f".format(v / 1_000_000.0)}M"
        v >= 1_000L     -> "${"%.1f".format(v / 1_000.0)}K"
        else            -> v.toString()
    }
}
