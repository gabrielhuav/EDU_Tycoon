package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Scaling
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.BuildingIncomeManager
import io.moviles.IPN_Tycoon.engine.ReglaDeCompra
import io.moviles.IPN_Tycoon.engine.ResultadoCompra
import io.moviles.IPN_Tycoon.rival.RivalState
import ktx.actors.onChange
import ktx.scene2d.Scene2DSkin

/**
 * Ficha de un edificio: datos en tarjetas con íconos (capacidad, ciclo, ingreso,
 * nivel), costo y saldo, y el botón de comprar o mejorar.
 */
class BuildingInfoWindow(
    private val data: Propiedad,
    private val onBuildingChanged: () -> Unit
) : VisWindow("Gestión del Plantel") {

    private lateinit var saldoLabel: Label
    private lateinit var estadoLabel: Label
    private lateinit var botonAccion: TextButton

    /** Último saldo mostrado. Si el dinero cambia con la ventana abierta (fin de ciclo o evento), se recalcula. */
    private var saldoMostrado = Long.MIN_VALUE

    private val estiloTexto = Label.LabelStyle(EstiloUI.fuente(14), Color.WHITE)
    private val estiloValor = Label.LabelStyle(EstiloUI.fuente(15), Color.WHITE)
    private val grisClaro = Color(0.72f, 0.75f, 0.85f, 1f)

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val nivelRival = if (data.comprada) 0 else RivalState.nivel(data.id)
        val segundos = data.tiempoCicloSegundos.toInt()

        val contenido = Table().apply {
            defaults().width(330f)

            // ── Encabezado: nombre y descripción ─────────────────────
            add(Label(data.nombre, Label.LabelStyle(EstiloUI.fuente(21, contorno = true), Color.WHITE)).apply {
                color = EstiloVisual.ORO
                setAlignment(Align.center)
                setWrap(true)
            }).padBottom(2f).row()
            add(Label(data.descripcion, estiloTexto).apply {
                color = grisClaro
                setAlignment(Align.center)
                setWrap(true)
            }).padBottom(10f).row()

            // ── Tarjeta de datos ─────────────────────────────────────
            val datos = tarjeta()
            datos.add(fila("ic_alumnos", EstiloVisual.AZUL_ALUMNOS, "Capacidad", "${data.capacidad} alumnos")).row()
            datos.add(fila("ic_reloj", EstiloVisual.ORO, "Ciclo de producción", "${segundos}s")).row()

            // Los ingresos llevan el mismo factor de mercado que se cobra en las burbujas.
            when {
                nivelRival > 0 -> {
                    datos.add(fila("ic_rival", EstiloVisual.SALMON, "Instituto Rival", "Nivel $nivelRival",
                        EstiloVisual.SALMON)).row()
                }
                data.comprada -> {
                    datos.add(fila("ic_reputacion", EstiloVisual.ORO, "Nivel",
                        "${data.nivel} / ${data.mejoraMax}")).row()
                    val ingreso = BuildingIncomeManager.calcularIngresoPorCiclo(data)
                    datos.add(fila("ic_dinero", EstiloVisual.VERDE_DINERO, "Ingreso",
                        "\$${fmt(ingreso)} / ${segundos}s", EstiloVisual.VERDE_DINERO)).row()
                    if (data.nivel < data.mejoraMax) {
                        val siguiente = BuildingIncomeManager.calcularIngresoPorCiclo(
                            data, data.nivel + 1, poderExtra = data.baseAlumnos.toLong()
                        )
                        datos.add(fila("ic_rapido", grisClaro, "Con nivel ${data.nivel + 1}",
                            "\$${fmt(siguiente)} / ${segundos}s")).row()
                    }
                }
                else -> {
                    val ingreso = BuildingIncomeManager.calcularIngresoPorCiclo(
                        data, 1, poderExtra = data.baseAlumnos.toLong()
                    )
                    datos.add(fila("ic_dinero", EstiloVisual.VERDE_DINERO, "Ingreso al comprar",
                        "\$${fmt(ingreso)} / ${segundos}s", EstiloVisual.VERDE_DINERO)).row()
                }
            }
            add(datos).padBottom(8f).row()

            // Aviso de cobro pendiente o tiempo para el siguiente
            if (data.comprada && nivelRival == 0) {
                val listo = BuildingIncomeManager.tieneIngresoListo(data.id)
                val aviso = if (listo)
                    "¡\$${fmt(BuildingIncomeManager.obtenerGananciasListas(data.id))} listos! Toca la burbuja en el mapa"
                else "Próximo cobro en ${BuildingIncomeManager.obtenerTiempoRestante(data).toInt()}s"
                add(Label(aviso, estiloTexto).apply {
                    color = if (listo) EstiloVisual.ORO else grisClaro
                    setAlignment(Align.center)
                    setWrap(true)
                }).padBottom(8f).row()
            }

            // El edificio del rival no se puede comprar: sin costo, saldo ni botón.
            if (nivelRival == 0) {
                val compra = tarjeta()
                ReglaDeCompra.costoSiguiente(data)?.let { costo ->
                    compra.add(fila("ic_dinero", EstiloVisual.ORO, "Costo", "\$${fmt(costo)}", EstiloVisual.ORO)).row()
                }
                saldoLabel = Label("", estiloValor)
                compra.add(filaConValor("ic_dinero", grisClaro, "Tu saldo", saldoLabel)).row()
                add(compra).padBottom(6f).row()

                estadoLabel = Label("", estiloTexto).apply { setAlignment(Align.center) }
                add(estadoLabel).padBottom(8f).row()

                botonAccion = TextButton("", Scene2DSkin.defaultSkin).apply {
                    onChange { intentarCompra() }
                }
                add(botonAccion).height(46f).row()
            }
        }

        add(contenido).pad(10f, 14f, 14f, 14f)
        if (nivelRival == 0) actualizarEstado()
        pack()
        centerWindow()
    }

    override fun act(delta: Float) {
        super.act(delta)
        if (::botonAccion.isInitialized && GameState.dinero != saldoMostrado) actualizarEstado()
    }

    fun show(stage: Stage) { stage.addActor(this) }

    private fun tarjeta() = Table().apply {
        background = EstiloUI.tarjeta()
        defaults().growX().padTop(3f).padBottom(3f)
    }

    private fun fila(icono: String, tinte: Color, etiqueta: String, valor: String, colorValor: Color = Color.WHITE) =
        filaConValor(icono, tinte, etiqueta, Label(valor, estiloValor).apply { color = colorValor })

    /** Fila "ícono · etiqueta ........ valor" de las tarjetas. */
    private fun filaConValor(icono: String, tinte: Color, etiqueta: String, valor: Label) = Table().apply {
        add(Image(EstiloUI.icono(icono)).apply { color = tinte; setScaling(Scaling.fit) }).size(18f).padRight(8f)
        add(Label(etiqueta, estiloTexto).apply { color = Color(0.80f, 0.83f, 0.92f, 1f) }).left().expandX()
        add(valor).right()
    }

    /** Aplica la regla de compra a la ventana: textos, colores y si el botón está habilitado. */
    private fun actualizarEstado() {
        saldoMostrado = GameState.dinero
        saldoLabel.setText("\$${fmt(saldoMostrado)}")

        when (val resultado = ReglaDeCompra.evaluar(saldoMostrado, ReglaDeCompra.costoSiguiente(data))) {
            is ResultadoCompra.Permitida -> {
                estadoLabel.setText("Saldo después: \$${fmt(resultado.saldoDespues)}")
                estadoLabel.color = grisClaro
                botonAccion.setText(textoAccion(resultado.costo))
                botonAccion.isDisabled = false
            }
            is ResultadoCompra.SaldoInsuficiente -> {
                estadoLabel.setText("Te faltan \$${fmt(resultado.faltante)}")
                estadoLabel.color = EstiloVisual.SALMON
                botonAccion.setText("SALDO INSUFICIENTE")
                botonAccion.isDisabled = true
            }
            ResultadoCompra.NivelMaximo -> {
                estadoLabel.setText("¡Este edificio ya está al máximo!")
                estadoLabel.color = EstiloVisual.ORO
                botonAccion.setText("NIVEL MÁXIMO")
                botonAccion.isDisabled = true
            }
            ResultadoCompra.PropiedadDelRival -> mostrarPropiedadDelRival()
        }
    }

    private fun intentarCompra() {
        when (ReglaDeCompra.comprar(data)) {
            is ResultadoCompra.Permitida -> {
                onBuildingChanged()
                remove()
            }
            // El rival pudo comprarlo mientras esta ventana estaba abierta.
            ResultadoCompra.PropiedadDelRival -> mostrarPropiedadDelRival()
            // Si el saldo cambió justo antes del clic, la compra no se hace y la ventana muestra el estado real.
            else -> actualizarEstado()
        }
    }

    private fun mostrarPropiedadDelRival() {
        estadoLabel.setText("")
        botonAccion.setText("PROPIEDAD DEL RIVAL")
        botonAccion.isDisabled = true
    }

    private fun textoAccion(costo: Long) =
        if (!data.comprada) "COMPRAR  \$${fmt(costo)}"
        else "MEJORAR A NIVEL ${data.nivel + 1}  \$${fmt(costo)}"

    private fun fmt(v: Long) = when {
        v >= 1_000_000L -> "${"%.2f".format(v / 1_000_000.0)}M"
        v >= 1_000L     -> "${"%.1f".format(v / 1_000.0)}K"
        else            -> v.toString()
    }
}
