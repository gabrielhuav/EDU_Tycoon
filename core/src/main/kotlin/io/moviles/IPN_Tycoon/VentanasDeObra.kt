package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.GestorCuadrillas
import io.moviles.IPN_Tycoon.engine.TiemposDeObra
import ktx.actors.onChange
import ktx.scene2d.*

internal fun dineroCorto(v: Long) = when {
    v >= 1_000_000L -> "${"%.2f".format(v / 1_000_000.0)}M"
    v >= 1_000L     -> "${"%.1f".format(v / 1_000.0)}K"
    else            -> v.toString()
}

private fun nombreDe(propiedadId: String) =
    PropiedadRepository.getPropiedad(propiedadId)?.nombre ?: propiedadId

/** Detalle de una obra en curso o en cola: tiempo, terminar ya, adelantar y cancelar. */
class VentanaObra(
    private val propiedadId: String,
    private val alCambiar: () -> Unit,
    private val alCancelar: (String) -> Unit
) : VisWindow("Obra") {

    private lateinit var estadoLabel: Label
    private lateinit var saldoLabel: Label
    private lateinit var botonTerminar: TextButton
    private lateinit var botonAdelantar: TextButton
    private lateinit var botonCancelar: TextButton
    private var confirmando = false

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val trabajo = GestorCuadrillas.trabajo(propiedadId)
        add(scene2d.table {
            label(nombreDe(propiedadId)) { color = Color.GOLD }.cell(padBottom = 6f)
            row()
            label(if (trabajo?.esMejora == true) "Mejora a nivel ${trabajo.nivelDestino}" else "Construcción") {
                color = Color.CYAN
            }
            row()
            label("") { estadoLabel = this }.cell(padTop = 4f)
            row()
            label("") {
                color = Color.LIGHT_GRAY
                saldoLabel = this
            }.cell(padBottom = 6f)
            row()
            textButton("") {
                botonTerminar = this
                onChange { if (GestorCuadrillas.terminarYa(propiedadId)) alCambiar() }
            }.cell(width = 300f, padTop = 4f)
            row()
            textButton("ADELANTAR EN LA COLA") {
                botonAdelantar = this
                onChange { if (GestorCuadrillas.adelantar(propiedadId)) alCambiar() }
            }.cell(width = 300f, padTop = 4f)
            row()
            textButton("") {
                botonCancelar = this
                onChange { pedirCancelacion() }
            }.cell(width = 300f, padTop = 10f)
        }).pad(16f)

        actualizar()
        pack()
        centerWindow()
    }

    private fun pedirCancelacion() {
        if (!confirmando) {
            confirmando = true
            actualizar()
            return
        }
        if (GestorCuadrillas.cancelar(propiedadId) != null) {
            alCancelar(propiedadId)
            remove()
        }
    }

    override fun act(delta: Float) {
        super.act(delta)
        actualizar()
    }

    private fun actualizar() {
        val trabajo = GestorCuadrillas.trabajo(propiedadId)
        if (trabajo == null) {
            remove()
            return
        }
        val turno = GestorCuadrillas.posicionEnCola(propiedadId)
        estadoLabel.setText(
            if (turno == 0) "Tiempo restante: ${TiemposDeObra.texto(trabajo.restante)}"
            else "En cola, turno $turno (dura ${TiemposDeObra.texto(trabajo.duracion)})"
        )
        saldoLabel.setText("Tu saldo: \$${dineroCorto(GameState.dinero)}")

        val precio = GestorCuadrillas.costoTerminarYa(propiedadId)
        botonTerminar.isVisible = precio != null
        if (precio != null) {
            val alcanza = GameState.puedeComprar(precio)
            botonTerminar.setText(
                if (alcanza) "TERMINAR YA  \$${dineroCorto(precio)}"
                else "TERMINAR YA: faltan \$${dineroCorto(precio - GameState.dinero)}"
            )
            botonTerminar.isDisabled = !alcanza
            botonTerminar.color = if (alcanza) Color.WHITE else Color.GRAY
        }
        botonAdelantar.isVisible = turno > 1
        val devuelto = GestorCuadrillas.reembolso(propiedadId) ?: 0L
        botonCancelar.setText(
            if (confirmando) "SEGURO? TOCA OTRA VEZ" else "CANCELAR (devuelve \$${dineroCorto(devuelto)})"
        )
        botonCancelar.color = if (confirmando) Color.SALMON else Color.WHITE
    }
}

/** Panel general: cuadrillas, obras en curso, cola y contratación. */
class VentanaCuadrillas(
    private val alElegir: (String) -> Unit,
    private val alCambiar: () -> Unit
) : VisWindow("Cuadrillas de construcción") {

    private var contenido = ""
    private val filas = mutableMapOf<String, TextButton>()
    private lateinit var botonContratar: TextButton

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false
        construir()
        centerWindow()
    }

    override fun act(delta: Float) {
        super.act(delta)
        // Solo se rearma cuando cambia la lista, para no perder el toque a media pulsación
        if (resumen() != contenido) construir() else actualizarTextos()
    }

    private fun resumen() = buildString {
        append(GestorCuadrillas.cuadrillas)
        GestorCuadrillas.activos.forEach { append('+').append(it.propiedadId) }
        GestorCuadrillas.cola.forEach { append('-').append(it.propiedadId) }
    }

    private fun construir() {
        contenido = resumen()
        filas.clear()
        clearChildren()
        add(scene2d.table {
            defaults().pad(2f)
            label("En obra: ${GestorCuadrillas.ocupadas} de ${GestorCuadrillas.cuadrillas} cuadrillas") {
                color = Color.GOLD
            }
            row()
            if (GestorCuadrillas.activos.isEmpty()) {
                label("No hay obras en curso") { color = Color.LIGHT_GRAY }
                row()
            }
            (GestorCuadrillas.activos + GestorCuadrillas.cola).forEach { t ->
                textButton("") {
                    filas[t.propiedadId] = this
                    onChange { alElegir(t.propiedadId) }
                }.cell(width = 360f)
                row()
            }
            textButton("") {
                botonContratar = this
                onChange {
                    if (GestorCuadrillas.contratar()) alCambiar()
                }
            }.cell(width = 360f, padTop = 10f)
        }).pad(12f)
        actualizarTextos()
        pack()
    }

    private fun actualizarTextos() {
        GestorCuadrillas.activos.forEach { t ->
            filas[t.propiedadId]?.setText("${nombreDe(t.propiedadId)}  ${TiemposDeObra.texto(t.restante)}")
        }
        GestorCuadrillas.cola.forEachIndexed { i, t ->
            filas[t.propiedadId]?.setText("En cola ${i + 1}: ${nombreDe(t.propiedadId)}")
        }
        val costo = GestorCuadrillas.costoContratar()
        val alcanza = costo != null && GameState.puedeComprar(costo)
        botonContratar.setText(
            if (costo == null) "MÁXIMO DE CUADRILLAS" else "CONTRATAR CUADRILLA  \$${dineroCorto(costo)}"
        )
        botonContratar.isDisabled = !alcanza
        botonContratar.color = if (alcanza) Color.WHITE else Color.GRAY
    }
}
