package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.BuildingIncomeManager
import io.moviles.IPN_Tycoon.engine.GestorCuadrillas
import io.moviles.IPN_Tycoon.engine.ReglaDeCompra
import io.moviles.IPN_Tycoon.engine.ResultadoCompra
import io.moviles.IPN_Tycoon.engine.ResultadoEncargo
import io.moviles.IPN_Tycoon.engine.TiemposDeObra
import io.moviles.IPN_Tycoon.rival.RivalState
import io.moviles.IPN_Tycoon.theme.AtardecerThemeUi

/**
 * Gestión de un edificio: datos, ingresos de su burbuja, compra o mejora con la
 * regla de compra (rival, conocimiento y saldo) y accesos a retos, comida,
 * descanso e interior.
 */
class BuildingInfoWindow(
    private val data: Propiedad,
    private val onBuildingChanged: () -> Unit,
    private val onInteriorRequested: ((Propiedad) -> Unit)? = null,
    private val onChallengeRequested: ((Propiedad) -> Unit)? = null,
    private val onRestRequested: ((Propiedad) -> Unit)? = null,
    private val onFoodRequested: ((Propiedad) -> Unit)? = null
) : VisWindow("Gestión del plantel") {

    private val nivelRival = if (data.comprada) 0 else RivalState.nivel(data.id)

    private var saldoLabel: Label? = null
    private var estadoLabel: Label? = null
    private var botonAccion: TextButton? = null
    private var obraLabel: Label? = null

    /** Último saldo mostrado. Si el dinero cambia con la ventana abierta, se recalcula. */
    private var saldoMostrado = Long.MIN_VALUE
    private var libresMostradas = -1

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val segundos = data.tiempoCicloSegundos.toInt()

        val contenido = Table().apply { background = UIEstiloPaso5.panel; pad(16f) }
        contenido.add(UIEstiloPaso5.etiqueta(data.nombre.uppercase(), UIEstiloPaso5.oro))
            .width(ANCHO).padBottom(7f).left().row()
        val descripcion = UIEstiloPaso5.etiqueta(data.descripcion)
        descripcion.setWrap(true)
        contenido.add(descripcion).width(ANCHO).padBottom(12f).left().row()

        // ── Datos ─────────────────────────────────────────────────────
        val estadisticas = Table().apply { background = UIEstiloPaso5.panelSecundario; pad(12f) }
        fun dato(nombre: String, valor: String, color: Color = UIEstiloPaso5.texto) {
            estadisticas.add(UIEstiloPaso5.etiqueta(nombre, UIEstiloPaso5.celeste)).left().width(150f).padTop(5f)
            estadisticas.add(UIEstiloPaso5.etiqueta(valor, color)).left().padTop(5f).row()
        }
        dato("CAPACIDAD", "${data.capacidad} alumnos")
        dato("EDIFICIO", when {
            nivelRival > 0 -> "Del Instituto Rival (nivel $nivelRival)"
            data.comprada -> "Nivel ${data.nivel} de ${data.mejoraMax}"
            else -> "Sin adquirir"
        }, if (nivelRival > 0) Color.SALMON else UIEstiloPaso5.texto)
        // Los ingresos llevan el mismo factor de mercado que se cobra en las burbujas.
        when {
            nivelRival > 0 -> Unit
            data.comprada -> {
                dato("INGRESO", "\$${fmt(BuildingIncomeManager.calcularIngresoPorCiclo(data))} cada ${segundos}s",
                    UIEstiloPaso5.verde)
                if (BuildingIncomeManager.tieneIngresoListo(data.id)) {
                    dato("BURBUJA", "\$${fmt(BuildingIncomeManager.obtenerGananciasListas(data.id))} listos: tócala en el mapa",
                        UIEstiloPaso5.oro)
                } else {
                    dato("PRÓXIMO COBRO", "en ${BuildingIncomeManager.obtenerTiempoRestante(data).toInt()}s")
                }
                if (data.nivel < data.mejoraMax) {
                    val siguiente = BuildingIncomeManager.calcularIngresoPorCiclo(
                        data, data.nivel + 1, poderExtra = data.baseAlumnos.toLong()
                    )
                    dato("NIVEL ${data.nivel + 1}", "\$${fmt(siguiente)} cada ${segundos}s", Color.LIGHT_GRAY)
                }
            }
            else -> {
                val nivel1 = BuildingIncomeManager.calcularIngresoPorCiclo(
                    data, 1, poderExtra = data.baseAlumnos.toLong()
                )
                dato("AL COMPRARLO", "\$${fmt(nivel1)} cada ${segundos}s", UIEstiloPaso5.verde)
            }
        }
        if (data.comprada) dato("RETOS", "${ProgresoAdministrador.completados(data.id)} de ${ProgresoAdministrador.RETOS_POR_EDIFICIO}")
        dato("CONOCIMIENTO", "Nivel ${ProgresoAdministrador.nivelConocimiento}")
        contenido.add(estadisticas).width(ANCHO).padBottom(12f).left().row()

        // ── Compra o mejora ───────────────────────────────────────────
        // El edificio del rival no se puede comprar: sin costo, saldo ni botón.
        if (nivelRival == 0) {
            ReglaDeCompra.costoSiguiente(data)?.let { costo ->
                contenido.add(UIEstiloPaso5.etiqueta(
                    "Costo: \$${fmt(costo)}  ·  requiere conocimiento N${ProgresoAdministrador.conocimientoRequerido(data)}"
                )).width(ANCHO).left().padBottom(4f).row()
            }
            saldoLabel = UIEstiloPaso5.etiqueta("").also {
                contenido.add(it).width(ANCHO).left().padBottom(2f).row()
            }
            estadoLabel = UIEstiloPaso5.etiqueta("").also {
                it.setWrap(true)
                contenido.add(it).width(ANCHO).left().padBottom(8f).row()
            }
            // Tiempo de obra y cuadrillas libres (#13)
            obraLabel = UIEstiloPaso5.etiqueta("", Color.LIGHT_GRAY).also {
                it.setWrap(true)
                contenido.add(it).width(ANCHO).left().padBottom(8f).row()
            }
            botonAccion = UIEstiloPaso5.boton("", true).also { boton ->
                boton.addListener(object : ClickListener() {
                    override fun clicked(event: InputEvent?, x: Float, y: Float) {
                        if (!boton.isDisabled) intentarCompra()
                    }
                })
                contenido.add(boton).width(ANCHO).height(46f).padBottom(8f).row()
            }
            actualizarEstado()
        }

        // ── Acciones del edificio ─────────────────────────────────────
        fun accion(titulo: String, callback: (() -> Unit)?) {
            if (callback == null) return
            val boton = UIEstiloPaso5.boton(titulo)
            boton.addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    remove()
                    callback()
                }
            })
            contenido.add(boton).width(ANCHO).height(44f).padBottom(7f).row()
        }
        if (data.comprada) {
            val completados = ProgresoAdministrador.completados(data.id)
            accion("JUGAR RETO · $completados/${ProgresoAdministrador.RETOS_POR_EDIFICIO}") {
                onChallengeRequested?.invoke(data)
            }
            if (data.id == "Dormitorios")
                accion("DESCANSAR · RECUPERAR ENERGÍA") { onRestRequested?.invoke(data) }
            if (data.id == "cafeteria" || data.id == "Mac_and_cheese")
                accion("COMPRAR ALIMENTOS · RECUPERAR SALUD") { onFoodRequested?.invoke(data) }
            if (data.interiorTexturePrefix != null)
                accion("ENTRAR AL INTERIOR · NIVEL ${data.nivel}") { onInteriorRequested?.invoke(data) }
        }

        val desplazar = ScrollPane(contenido)
        desplazar.setFadeScrollBars(false)
        add(desplazar).width(ANCHO + 45f).height(386f)
        AtardecerThemeUi.estilizarVentana(this)
        pack()
        centerWindow()
    }

    override fun act(delta: Float) {
        super.act(delta)
        if (botonAccion != null &&
            (GameState.dinero != saldoMostrado || GestorCuadrillas.libres != libresMostradas)
        ) actualizarEstado()
    }

    fun show(stage: Stage) { stage.addActor(this) }

    /** Aplica la regla de compra a la ventana: textos, colores y si el botón está habilitado. */
    private fun actualizarEstado() {
        val boton = botonAccion ?: return
        val estado = estadoLabel ?: return
        saldoMostrado = GameState.dinero
        saldoLabel?.setText("Tu saldo: \$${fmt(saldoMostrado)}")
        libresMostradas = GestorCuadrillas.libres
        obraLabel?.setText(
            if (ReglaDeCompra.costoSiguiente(data) == null) ""
            else {
                val nivel = if (data.comprada) data.nivel + 1 else 1
                "Tiempo de obra: ${TiemposDeObra.texto(TiemposDeObra.segundos(data, nivel))}  ·  " +
                    "cuadrillas libres: $libresMostradas de ${GestorCuadrillas.cuadrillas}"
            }
        )

        when (val resultado = ReglaDeCompra.evaluarPropiedad(data, saldoMostrado)) {
            is ResultadoCompra.Permitida -> {
                estado.setText("Saldo después: \$${fmt(resultado.saldoDespues)}")
                estado.color = Color.LIGHT_GRAY
                boton.setText(textoAccion(resultado.costo))
                boton.isDisabled = false
                if (libresMostradas == 0 && GestorCuadrillas.cola.size >= GestorCuadrillas.MAXIMO_EN_COLA) {
                    boton.setText("COLA LLENA")
                    boton.isDisabled = true
                }
            }
            is ResultadoCompra.SaldoInsuficiente -> {
                estado.setText("Te faltan \$${fmt(resultado.faltante)}")
                estado.color = Color.SALMON
                boton.setText("SALDO INSUFICIENTE")
                boton.isDisabled = true
            }
            is ResultadoCompra.ConocimientoInsuficiente -> {
                estado.setText("Necesitas conocimiento N${resultado.requerido} (tienes N${resultado.actual}). " +
                    "Supera retos en tus edificios para subirlo.")
                estado.color = UIEstiloPaso5.rojo
                boton.setText("CONOCIMIENTO INSUFICIENTE")
                boton.isDisabled = true
            }
            ResultadoCompra.NivelMaximo -> {
                estado.setText("")
                boton.setText("NIVEL MÁXIMO")
                boton.isDisabled = true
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
        estadoLabel?.setText("")
        botonAccion?.setText("PROPIEDAD DEL RIVAL")
        botonAccion?.isDisabled = true
    }

    private fun textoAccion(costo: Long): String {
        val accion = if (!data.comprada) "COMPRAR" else "MEJORAR A NIVEL ${data.nivel + 1}"
        val turno = if (GestorCuadrillas.libres == 0) " (EN COLA)" else ""
        return "$accion$turno  \$${fmt(costo)}"
    }

    private fun fmt(v: Long) = when {
        v >= 1_000_000L -> "${"%.2f".format(v / 1_000_000.0)}M"
        v >= 1_000L     -> "${"%.1f".format(v / 1_000.0)}K"
        else            -> v.toString()
    }

    private companion object {
        const val ANCHO = 425f
    }
}
