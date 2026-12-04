package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.CampusPopularidadManager
import io.moviles.IPN_Tycoon.engine.ResultadoCompraDecoracion
import ktx.actors.onChange
import ktx.scene2d.*

/**
 * Ficha individual de una zona de decoración politécnica al tocarla directamente en el mapa.
 */
class DecoracionSpotWindow(
    private val data: Decoracion,
    private val onDecoracionComprada: (Decoracion) -> Unit
) : VisWindow("Decoración del Campus") {

    private lateinit var saldoLabel: Label
    private lateinit var estadoLabel: Label
    private lateinit var botonAccion: TextButton
    private var saldoMostrado = Long.MIN_VALUE

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        add(scene2d.table {
            label(data.nombre) {
                color = Color.GOLD
            }.cell(padBottom = 4f)
            row()

            label("[${data.categoria.etiqueta}]") {
                color = Color.CYAN
                setFontScale(0.9f)
            }.cell(padBottom = 6f)
            row()

            label(data.descripcion) {
                setWrap(true)
                color = Color.LIGHT_GRAY
            }.cell(width = 290f, padBottom = 8f)
            row()

            label("Ubicación: ${data.zonaReferencia}") {
                setWrap(true)
                color = Color.WHITE
                setFontScale(0.92f)
            }.cell(width = 290f, padBottom = 6f)
            row()

            label("Bono de popularidad: +${data.bonoPopularidadPct}% aspirantes e ingresos") {
                color = Color.GREEN
            }.cell(padBottom = 2f)
            row()

            label("Bienestar estudiantil: +${data.puntosFelicidad} pts (evita paros)") {
                color = Color.YELLOW
            }.cell(padBottom = 6f)
            row()

            if (!data.comprada) {
                label("Costo: \$${fmtDeco(data.precio)}") {
                    color = Color.LIGHT_GRAY
                }.cell(padTop = 4f)
                row()
            }

            label("") {
                color = Color.LIGHT_GRAY
                saldoLabel = this
            }.cell(padTop = 2f, padBottom = 2f)
            row()

            label("") {
                estadoLabel = this
            }.cell(padBottom = 4f)
            row()

            textButton("") {
                botonAccion = this
                onChange { intentarCompra() }
            }.cell(padTop = 10f, expandX = true, fillX = true)
        }).pad(16f)

        actualizarEstado()
        pack()
        centerWindow()
    }

    override fun act(delta: Float) {
        super.act(delta)
        if (::botonAccion.isInitialized && GameState.dinero != saldoMostrado) {
            actualizarEstado()
        }
    }

    fun show(stage: Stage) {
        stage.addActor(this)
    }

    private fun actualizarEstado() {
        saldoMostrado = GameState.dinero
        saldoLabel.setText("Tu presupuesto: \$${fmtDeco(saldoMostrado)}")

        if (data.comprada) {
            estadoLabel.setText("★ Instalada en el campus")
            estadoLabel.color = Color.GOLD
            botonAccion.setText("DECORACIÓN INSTALADA")
            botonAccion.isDisabled = true
            botonAccion.color = Color.GREEN
        } else if (GameState.puedeComprar(data.precio)) {
            val restante = saldoMostrado - data.precio
            estadoLabel.setText("Saldo después: \$${fmtDeco(restante)}")
            estadoLabel.color = Color.LIGHT_GRAY
            botonAccion.setText("CONSTRUIR  \$${fmtDeco(data.precio)}")
            botonAccion.isDisabled = false
            botonAccion.color = Color.GOLD
        } else {
            val falta = data.precio - saldoMostrado
            estadoLabel.setText("Te faltan \$${fmtDeco(falta)}")
            estadoLabel.color = Color.SALMON
            botonAccion.setText("SALDO INSUFICIENTE")
            botonAccion.isDisabled = true
            botonAccion.color = Color.GRAY
        }
    }

    private fun intentarCompra() {
        when (CampusPopularidadManager.comprar(data)) {
            is ResultadoCompraDecoracion.Exito -> {
                onDecoracionComprada(data)
                remove()
            }
            else -> actualizarEstado()
        }
    }

    private fun fmtDeco(v: Long) = when {
        v >= 1_000_000L -> "${"%.2f".format(v / 1_000_000.0)}M"
        v >= 1_000L     -> "${"%.1f".format(v / 1_000.0)}K"
        else            -> v.toString()
    }
}
