package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.BuildingIncomeManager
import io.moviles.IPN_Tycoon.engine.GestorCuadrillas
import io.moviles.IPN_Tycoon.engine.ReglaDeCompra
import io.moviles.IPN_Tycoon.engine.ResultadoCompra
import io.moviles.IPN_Tycoon.engine.ResultadoEncargo
import io.moviles.IPN_Tycoon.engine.TiemposDeObra
import io.moviles.IPN_Tycoon.rival.RivalState
import ktx.actors.onChange
import ktx.scene2d.*

class BuildingInfoWindow(
    private val data: Propiedad,
    private val onBuildingChanged: () -> Unit
) : VisWindow("Gestión del Plantel") {

    private lateinit var saldoLabel: Label
    private lateinit var estadoLabel: Label
    private lateinit var botonAccion: TextButton
    private lateinit var obraLabel: Label

    /** Último saldo mostrado. Si el dinero cambia con la ventana abierta (fin de ciclo o evento), se recalcula. */
    private var saldoMostrado = Long.MIN_VALUE
    private var libresMostradas = -1

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val nivelRival = if (data.comprada) 0 else RivalState.nivel(data.id)
        val segundos = data.tiempoCicloSegundos.toInt()

        add(scene2d.table {

            // ── Nombre ────────────────────────────────────────────────
            label(data.nombre) {
                color = Color.GOLD
            }.cell(padBottom = 6f)
            row()

            // ── Descripción ───────────────────────────────────────────
            label(data.descripcion) {
                setWrap(true)
                color = Color.LIGHT_GRAY
            }.cell(width = 280f, padBottom = 10f)
            row()

            // ── Stats ─────────────────────────────────────────────────
            label("Capacidad: ${data.capacidad} alumnos"); row()
            label("Ciclo de producción: ${segundos}s") {
                color = Color.YELLOW
            }.cell(padBottom = 2f)
            row()

            // Los ingresos llevan el mismo factor de mercado que se cobra en las burbujas.
            if (nivelRival > 0) {
                label("Propiedad del Instituto Rival (Nivel $nivelRival)") {
                    color = Color.SALMON
                }.cell(padTop = 6f)
                row()
            } else if (data.comprada) {
                label("Nivel actual: ${data.nivel} / ${data.mejoraMax}") {
                    color = Color.CYAN
                }.cell(padBottom = 2f)
                row()

                val ingresoCiclo = BuildingIncomeManager.calcularIngresoPorCiclo(data)
                label("Ingreso: \$${fmt(ingresoCiclo)} cada ${segundos}s") {
                    color = Color.GREEN
                }
                row()

                if (BuildingIncomeManager.tieneIngresoListo(data.id)) {
                    val listas = BuildingIncomeManager.obtenerGananciasListas(data.id)
                    label("★ ¡\$${fmt(listas)} listos! Toca la burbuja en el mapa") {
                        color = Color.GOLD
                    }.cell(padTop = 2f, padBottom = 2f)
                    row()
                } else {
                    val restante = BuildingIncomeManager.obtenerTiempoRestante(data).toInt()
                    label("Próximo cobro en: ${restante}s") {
                        color = Color.LIGHT_GRAY
                    }.cell(padBottom = 2f)
                    row()
                }

                if (data.nivel < data.mejoraMax) {
                    val ingresoSiguiente = BuildingIncomeManager.calcularIngresoPorCiclo(
                        data, data.nivel + 1, poderExtra = data.baseAlumnos.toLong()
                    )
                    label("Nivel ${data.nivel + 1}: \$${fmt(ingresoSiguiente)} cada ${segundos}s") {
                        color = Color.GRAY
                    }
                    row()
                }
            } else {
                val ingresoNivel1 = BuildingIncomeManager.calcularIngresoPorCiclo(
                    data, 1, poderExtra = data.baseAlumnos.toLong()
                )
                label("Ingreso al comprar: \$${fmt(ingresoNivel1)} cada ${segundos}s") {
                    color = Color.GREEN
                }
                row()
            }

            // El edificio del rival no se puede comprar: sin costo, saldo ni botón.
            if (nivelRival == 0) {
                // ── Costo ─────────────────────────────────────────────
                ReglaDeCompra.costoSiguiente(data)?.let { costo ->
                    label("Costo: \$${fmt(costo)}") {
                        color = Color.LIGHT_GRAY
                    }.cell(padTop = 6f)
                    row()
                }

                // ── Saldo actual ──────────────────────────────────────
                label("") {
                    color = Color.LIGHT_GRAY
                    saldoLabel = this
                }.cell(padTop = 2f, padBottom = 2f)
                row()

                // ── Saldo después o cuánto falta ──────────────────────
                label("") {
                    estadoLabel = this
                }.cell(padBottom = 4f)
                row()

                // ── Tiempo de obra y cuadrillas ───────────────────────
                label("") {
                    color = Color.LIGHT_GRAY
                    obraLabel = this
                }
                row()

                // ── Botón acción ──────────────────────────────────────
                textButton("") {
                    botonAccion = this
                    onChange { intentarCompra() }
                }.cell(padTop = 14f, expandX = true, fillX = true)
            }
        }).pad(16f)

        if (nivelRival == 0) actualizarEstado()
        io.moviles.IPN_Tycoon.theme.ViceThemeUi.estilizarVentana(this)
        pack()
        centerWindow()
    }

    override fun act(delta: Float) {
        super.act(delta)
        if (::botonAccion.isInitialized &&
            (GameState.dinero != saldoMostrado || GestorCuadrillas.libres != libresMostradas)
        ) actualizarEstado()
    }

    fun show(stage: Stage) { stage.addActor(this) }

    /** Aplica la regla de compra a la ventana: textos, colores y si el botón está habilitado. */
    private fun actualizarEstado() {
        saldoMostrado = GameState.dinero
        saldoLabel.setText("Tu saldo: \$${fmt(saldoMostrado)}")
        libresMostradas = GestorCuadrillas.libres
        obraLabel.setText(
            if (ReglaDeCompra.costoSiguiente(data) == null) ""
            else {
                val nivel = if (data.comprada) data.nivel + 1 else 1
                "Tiempo de obra: ${TiemposDeObra.texto(TiemposDeObra.segundos(data, nivel))}" +
                    "\nCuadrillas libres: $libresMostradas de ${GestorCuadrillas.cuadrillas}"
            }
        )

        when (val resultado = ReglaDeCompra.evaluar(saldoMostrado, ReglaDeCompra.costoSiguiente(data))) {
            is ResultadoCompra.Permitida -> {
                estadoLabel.setText("Saldo después: \$${fmt(resultado.saldoDespues)}")
                estadoLabel.color = Color.LIGHT_GRAY
                botonAccion.setText(textoAccion(resultado.costo))
                botonAccion.isDisabled = false
                botonAccion.color = Color.WHITE
                if (libresMostradas == 0 && GestorCuadrillas.cola.size >= GestorCuadrillas.MAXIMO_EN_COLA) {
                    botonAccion.setText("COLA LLENA")
                    botonAccion.isDisabled = true
                    botonAccion.color = Color.GRAY
                }
            }
            is ResultadoCompra.SaldoInsuficiente -> {
                estadoLabel.setText("Te faltan \$${fmt(resultado.faltante)}")
                estadoLabel.color = Color.SALMON
                botonAccion.setText("SALDO INSUFICIENTE")
                botonAccion.isDisabled = true
                botonAccion.color = Color.GRAY
            }
            ResultadoCompra.NivelMaximo -> {
                estadoLabel.setText("")
                botonAccion.setText("NIVEL MÁXIMO")
                botonAccion.isDisabled = true
                botonAccion.color = Color.WHITE
            }
            ResultadoCompra.PropiedadDelRival -> mostrarPropiedadDelRival()
        }
    }

    private fun intentarCompra() {
        when (GestorCuadrillas.encargar(data)) {
            is ResultadoEncargo.Iniciado, is ResultadoEncargo.EnCola -> {
                onBuildingChanged()
                remove()
            }
            // El rival pudo comprarlo mientras esta ventana estaba abierta.
            ResultadoEncargo.PropiedadDelRival -> mostrarPropiedadDelRival()
            // Si el saldo cambió justo antes del clic, la compra no se hace y la ventana muestra el estado real.
            else -> actualizarEstado()
        }
    }

    private fun mostrarPropiedadDelRival() {
        estadoLabel.setText("")
        botonAccion.setText("PROPIEDAD DEL RIVAL")
        botonAccion.isDisabled = true
        botonAccion.color = Color.SALMON
    }

    private fun textoAccion(costo: Long): String {
        val accion = if (!data.comprada) "COMPRAR" else "MEJORAR LVL ${data.nivel + 1}"
        val turno = if (GestorCuadrillas.libres == 0) " (EN COLA)" else ""
        return "$accion$turno  \$${fmt(costo)}"
    }

    private fun fmt(v: Long) = when {
        v >= 1_000_000L -> "${"%.2f".format(v / 1_000_000.0)}M"
        v >= 1_000L     -> "${"%.1f".format(v / 1_000.0)}K"
        else            -> v.toString()
    }
}
