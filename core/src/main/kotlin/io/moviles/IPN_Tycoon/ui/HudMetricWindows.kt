package io.moviles.IPN_Tycoon.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.engine.BuildingIncomeManager
import io.moviles.IPN_Tycoon.engine.CampusPopularidadManager
import io.moviles.IPN_Tycoon.engine.CoinHistoryManager
import io.moviles.IPN_Tycoon.engine.HudMetricsHelper
import io.moviles.IPN_Tycoon.engine.RangoReputacion
import io.moviles.IPN_Tycoon.rival.MercadoAlumnos
import ktx.scene2d.*
import kotlin.math.roundToInt

/**
 * Ventanas emergentes informativas que se abren al tocar las tarjetas
 * DINERO y ALUMNOS del HUD y la etiqueta de Reputación.
 */

/** Colores de la escala de reputación: los usa la etiqueta del HUD y la ventana. */
object ColoresReputacion {
    // Tonos claros: se leen sobre el fondo semitransparente del HUD y el de las ventanas.
    val BAJA: Color  = Color.valueOf("FF6B66")
    val MEDIA: Color = Color.valueOf("FFD54F")
    val ALTA: Color  = Color.valueOf("69D46E")

    fun de(reputacion: Int): Color = when (HudMetricsHelper.clasificarReputacion(reputacion)) {
        RangoReputacion.BAJA  -> BAJA
        RangoReputacion.MEDIA -> MEDIA
        RangoReputacion.ALTA  -> ALTA
    }
}

class MoneyInfoWindow : VisWindow("  Monedas y Finanzas") {

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val contentWidth = 370f
        val propiedadesCompradas = PropiedadRepository.propiedades.values.filter { it.comprada }
        val ingresoPotencialCiclo = propiedadesCompradas.sumOf {
            BuildingIncomeManager.calcularIngresoPorCiclo(it)
        }
        val historial = CoinHistoryManager.obtenerHistorial()

        val inner = scene2d.table {
            defaults().left().width(contentWidth)

            // ── Resumen financiero ────────────────────────────────────
            label("Saldo actual: \$${HudMetricsHelper.formatMoneyExact(GameState.dinero)}") {
                color = Color.GOLD
                setWrap(true)
            }.cell(padBottom = 4f)
            row()

            label(
                "Ingresos de la sesión: +\$${HudMetricsHelper.formatMoney(CoinHistoryManager.totalRecolectado())}\n" +
                "Gastos de la sesión: -\$${HudMetricsHelper.formatMoney(CoinHistoryManager.totalGastado())}\n" +
                "Producción sumada por ciclo: \$${HudMetricsHelper.formatMoney(ingresoPotencialCiclo)}"
            ) {
                color = Color.LIGHT_GRAY
                setWrap(true)
            }.cell(padBottom = 10f)
            row()

            // ── ¿Cómo funcionan y cómo conseguirlas? ──────────────────
            label("¿Cómo se consiguen las monedas?") {
                color = Color.CYAN
            }.cell(padBottom = 3f)
            row()

            label(
                "• Recolección interactiva: cada edificio adquirido tiene su propio ciclo de producción. " +
                "Al completarse aparece una burbuja de moneda sobre el inmueble; tócala para cobrar y sumar las monedas a tu presupuesto.\n" +
                "• Eventos y decisiones: durante los ciclos escolares surgen becas, convenios, donaciones y decisiones directivas que otorgan ingresos extra."
            ) {
                color = Color.WHITE
                setWrap(true)
            }.cell(padBottom = 10f)
            row()

            // ── ¿Cómo aumentar los ingresos? ──────────────────────────
            label("¿Cómo aumentar tus ingresos?") {
                color = Color.GREEN
            }.cell(padBottom = 3f)
            row()

            label(
                "• Cada alumno matriculado genera \$${BuildingIncomeManager.INGRESO_POR_ALUMNO} por ciclo de su plantel.\n" +
                "• Mejora el nivel de tus edificios para multiplicar sus alumnos y ganancias.\n" +
                "• Cada plantel tiene su propio tiempo de producción, de 15 a 50 segundos. El de cada uno aparece en la ventana de Alumnos."
            ) {
                color = Color.WHITE
                setWrap(true)
            }.cell(padBottom = 12f)
            row()

            // ── Historial de monedas ──────────────────────────────────
            label("Historial reciente de monedas") {
                color = Color.GOLD
            }.cell(padBottom = 4f)
            row()

            if (historial.isEmpty()) {
                label("Aún no se han registrado movimientos en esta sesión.") {
                    color = Color.GRAY
                    setWrap(true)
                }.cell(padBottom = 12f)
                row()
            } else {
                for (mov in historial) {
                    val signo = if (mov.monto >= 0L) "+" else "-"
                    val montoTexto = "$signo\$${HudMetricsHelper.formatMoney(kotlin.math.abs(mov.monto))}"
                    val filaColor = if (mov.monto >= 0L) Color(0.45f, 0.95f, 0.55f, 1f) else Color.SALMON
                    // Mismo número de ciclo que el HUD ("Ciclo #N" = ciclosJugados + 1)
                    label("• [Ciclo ${mov.ciclo + 1}] ${mov.concepto}: $montoTexto") {
                        color = filaColor
                        setWrap(true)
                    }.cell(padBottom = 3f)
                    row()
                }
            }

            // ── Mensaje final al hacer scroll hacia abajo ─────────────
            label("- - - - - - - - - - - - - - - - - - - -") {
                color = Color.DARK_GRAY
            }.cell(padTop = 10f, padBottom = 6f)
            row()

            label(HudMetricsHelper.MENSAJE_MAS_MONEDAS) {
                color = Color(1f, 0.85f, 0.35f, 1f)
                setWrap(true)
                setAlignment(Align.center)
            }.cell(padTop = 4f, padBottom = 12f)
            row()
        }

        val scrollPane = ScrollPane(inner, Scene2DSkin.defaultSkin).apply {
            setFadeScrollBars(false)
            setScrollingDisabled(true, false)
            setOverscroll(false, false)
        }

        add(scrollPane).width(contentWidth + 24f).height(255f).pad(12f)
        pack()
        centerWindow()
    }

    fun show(stage: Stage) {
        stage.addActor(this)
        centerWindow()
    }
}

class StudentsInfoWindow : VisWindow("  Matrícula y Alumnos") {

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val contentWidth = 370f
        val compradas = PropiedadRepository.propiedades.values.filter { it.comprada }
        // Mismo número que la tarjeta ALUMNOS: con el factor frente al rival y el bono de decoraciones.
        val totalAlumnos = MercadoAlumnos.alumnosJugador()
        val ajuste = MercadoAlumnos.factorJugador() * CampusPopularidadManager.multiplicadorPopularidad()
        val capacidadTotal = compradas.sumOf { it.capacidad }
        val ingresoTotalPorCiclo = compradas.sumOf { BuildingIncomeManager.calcularIngresoPorCiclo(it) }

        val inner = scene2d.table {
            defaults().left().width(contentWidth)

            label("Alumnos activos: ${HudMetricsHelper.formatAlumnos(totalAlumnos)} / $capacidadTotal cap.") {
                color = Color.CYAN
                setWrap(true)
            }.cell(padBottom = 4f)
            row()

            label("Aporte económico total por ciclos: \$${HudMetricsHelper.formatMoney(ingresoTotalPorCiclo)}") {
                color = Color.GOLD
                setWrap(true)
            }.cell(padBottom = 10f)
            row()

            label("¿Cómo funcionan los alumnos?") {
                color = Color.GOLD
            }.cell(padBottom = 3f)
            row()

            label(
                "• Cada edificio adquirido aporta una matrícula base multiplicada por su nivel. La competencia con el Instituto Rival y las decoraciones del campus la suben o la bajan.\n" +
                "• Los alumnos son el motor de tu economía: cada estudiante genera \$${BuildingIncomeManager.INGRESO_POR_ALUMNO} en cada ciclo de recaudación de su plantel.\n" +
                "• Comprar nuevas facultades y subir de nivel las existentes incrementa la población estudiantil y acelera tu crecimiento hacia un imperio educativo."
            ) {
                color = Color.WHITE
                setWrap(true)
            }.cell(padBottom = 12f)
            row()

            label("Desglose por plantel adquirido") {
                color = Color.CYAN
            }.cell(padBottom = 4f)
            row()

            if (compradas.isEmpty()) {
                label("Todavía no tienes edificios adquiridos. Toca un terreno del mapa para comprar tu primer plantel y atraer estudiantes.") {
                    color = Color.LIGHT_GRAY
                    setWrap(true)
                }.cell(padBottom = 8f)
                row()
            } else {
                for (prop in compradas) {
                    val alumnosProp = (prop.baseAlumnos * prop.nivel * ajuste).roundToInt()
                    val ingreso = BuildingIncomeManager.calcularIngresoPorCiclo(prop)
                    label(
                        "• ${prop.nombre} (Nvl ${prop.nivel}/${prop.mejoraMax}): " +
                        "$alumnosProp alumnos, \$${HudMetricsHelper.formatMoney(ingreso)} cada ${prop.tiempoCicloSegundos.toInt()} s"
                    ) {
                        color = Color.WHITE
                        setWrap(true)
                    }.cell(padBottom = 4f)
                    row()
                }
            }
        }

        val scrollPane = ScrollPane(inner, Scene2DSkin.defaultSkin).apply {
            setFadeScrollBars(false)
            setScrollingDisabled(true, false)
            setOverscroll(false, false)
        }

        add(scrollPane).width(contentWidth + 24f).height(250f).pad(12f)
        pack()
        centerWindow()
    }

    fun show(stage: Stage) {
        stage.addActor(this)
        centerWindow()
    }
}

class ReputationInfoWindow(
    progresoEdificios: Int,
    reputacionFinal: Int
) : VisWindow("  Reputación Institucional") {

    init {
        addCloseButton()
        closeOnEscape()
        isModal = false

        val contentWidth = 370f
        val rango = HudMetricsHelper.clasificarReputacion(reputacionFinal)
        val estadoColor = ColoresReputacion.de(reputacionFinal)
        val bonus = GameState.reputacionBonus
        val bonusTxt = if (bonus >= 0) "+$bonus%" else "$bonus%"

        val inner = scene2d.table {
            defaults().left().width(contentWidth)

            label("Reputación actual: $reputacionFinal%  (${rango.etiqueta})") {
                color = estadoColor
                setWrap(true)
            }.cell(padBottom = 4f)
            row()

            label(
                "• Progreso por edificios y mejoras: $progresoEdificios%\n" +
                "• Ajuste por decisiones directivas: $bonusTxt"
            ) {
                color = Color.LIGHT_GRAY
                setWrap(true)
            }.cell(padBottom = 10f)
            row()

            label("Escala de colores") {
                color = Color.CYAN
            }.cell(padBottom = 3f)
            row()

            label("• 0% a 30%: Reputación Baja (Rojo)") {
                color = ColoresReputacion.BAJA
            }.cell(padBottom = 2f)
            row()
            label("• 31% a 60%: Reputación Media (Amarillo)") {
                color = ColoresReputacion.MEDIA
            }.cell(padBottom = 2f)
            row()
            label("• 61% a 100%: Reputación Alta / Buena (Verde)") {
                color = ColoresReputacion.ALTA
            }.cell(padBottom = 10f)
            row()

            label("¿Para qué sirve y cuál es su finalidad?") {
                color = Color.GOLD
            }.cell(padBottom = 3f)
            row()

            label(
                "La reputación refleja el prestigio académico y la calidad de gestión de tu institución. " +
                "Tu meta principal es consolidar tu campus y alcanzar el 100% de prestigio politécnico."
            ) {
                color = Color.WHITE
                setWrap(true)
            }.cell(padBottom = 10f)
            row()

            label("¿Cómo aumenta y cómo baja?") {
                color = Color.GREEN
            }.cell(padBottom = 3f)
            row()

            label(
                "• Aumenta: al comprar nuevos planteles, subirlos de nivel y elegir opciones responsables en los eventos de decisión (como reparar instalaciones, rechazar acuerdos dudosos o impulsar actividades académicas).\n" +
                "• Baja: al descuidar necesidades de los alumnos o aceptar dinero rápido sacrificando la ética e imagen del plantel."
            ) {
                color = Color.WHITE
                setWrap(true)
            }.cell(padBottom = 10f)
            row()

            label("Ventajas de mantenerla alta") {
                color = Color.CYAN
            }.cell(padBottom = 3f)
            row()

            label(
                "• Te acerca directamente al objetivo del 100% de excelencia institucional.\n" +
                "• Equilibra el crecimiento económico con una comunidad estudiantil satisfecha y te da margen estratégico para futuras decisiones difíciles."
            ) {
                color = Color.WHITE
                setWrap(true)
            }.cell(padBottom = 8f)
            row()
        }

        val scrollPane = ScrollPane(inner, Scene2DSkin.defaultSkin).apply {
            setFadeScrollBars(false)
            setScrollingDisabled(true, false)
            setOverscroll(false, false)
        }

        add(scrollPane).width(contentWidth + 24f).height(255f).pad(12f)
        pack()
        centerWindow()
    }

    fun show(stage: Stage) {
        stage.addActor(this)
        centerWindow()
    }
}
