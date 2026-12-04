package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.Align
import com.kotcrab.vis.ui.widget.VisScrollPane
import com.kotcrab.vis.ui.widget.VisWindow
import io.moviles.IPN_Tycoon.engine.CampusPopularidadManager
import io.moviles.IPN_Tycoon.engine.EstadoAnimoEstudiantil
import io.moviles.IPN_Tycoon.engine.ResultadoCompraDecoracion
import ktx.actors.onChange
import ktx.scene2d.*

/**
 * Catálogo completo de decoraciones politécnicas opcionales.
 * Diseñado específicamente para ajustarse con holgura al viewport base 800x480
 * sin recortar botones laterales en ninguna relación de aspecto móvil.
 */
class DecoracionMenuWindow(
    private val onIrAZona: (Decoracion) -> Unit,
    private val onDecoracionComprada: (Decoracion) -> Unit,
    private val onMostrarConsejoCardenas: () -> Unit = {}
) : VisWindow("  Decoraciones Politécnicas") {

    private data class FilaControles(
        val decoracion: Decoracion,
        val estadoLbl: Label,
        val comprarBtn: TextButton
    )

    private lateinit var resumenPopularidadLbl: Label
    private lateinit var resumenAnimoLbl: Label
    private lateinit var saldoActualLbl: Label
    private val filas = mutableListOf<FilaControles>()
    private var ultimoSaldo = Long.MIN_VALUE
    private var ultimaCantidad = -1

    init {
        addCloseButton()
        closeOnEscape()
        isModal = true

        val skin = Scene2DSkin.defaultSkin
        val cardBg = skin.newDrawable("white", Color(0.14f, 0.12f, 0.17f, 0.94f))
        val headerBg = skin.newDrawable("white", Color(0.32f, 0.08f, 0.15f, 0.92f))

        val rootTable = scene2d.table {
            defaults().left()

            // ── Encabezado compacto con botón de guía del Ing. Cárdenas ──
            table {
                background = headerBg
                pad(6f, 10f, 6f, 10f)
                defaults().left()

                label("") {
                    resumenPopularidadLbl = this
                    color = Color.GOLD
                    setFontScale(0.92f)
                }.cell(expandX = true)

                label("") {
                    saldoActualLbl = this
                    color = Color.WHITE
                    setFontScale(0.92f)
                }.cell(align = Align.right, padRight = 8f)

                textButton("? Ing. Cárdenas") {
                    color = Color.CYAN
                    onChange {
                        this@DecoracionMenuWindow.remove()
                        onMostrarConsejoCardenas()
                    }
                }.cell(width = 132f, height = 26f, align = Align.right)
                row()

                label("") {
                    resumenAnimoLbl = this
                    setWrap(true)
                    setFontScale(0.86f)
                }.cell(colspan = 3, width = 620f, padTop = 3f)
            }.cell(width = 650f, padBottom = 6f)
            row()

            // ── Lista desplazable ajustada a 650px (cabe holgado en 800x480) ──
            val listTable = Table().apply {
                top().left()
                defaults().width(624f).padBottom(6f)
            }

            for (deco in DecoracionRepository.decoraciones.values) {
                val card = scene2d.table {
                    background = cardBg
                    pad(7f, 10f, 7f, 10f)

                    // Columna izquierda: nombre, descripción y zona (ancho fijo 400px)
                    table {
                        defaults().left()
                        label("${deco.nombre}  [${deco.categoria.etiqueta}]") {
                            setWrap(true)
                            color = Color.GOLD
                            setFontScale(0.94f)
                        }.cell(width = 395f)
                        row()

                        label(deco.descripcion) {
                            setWrap(true)
                            color = Color.LIGHT_GRAY
                            setFontScale(0.84f)
                        }.cell(width = 395f, padTop = 2f, padBottom = 3f)
                        row()

                        label("${deco.zonaReferencia}  •  +${deco.bonoPopularidadPct}% Pop.  •  +${deco.puntosFelicidad} Bienestar") {
                            setWrap(true)
                            color = Color.CYAN
                            setFontScale(0.82f)
                        }.cell(width = 395f)
                    }.cell(width = 400f, padRight = 12f)

                    // Columna derecha apilada verticalmente (188px): siempre 100% visible
                    table {
                        defaults().right().padBottom(3f)
                        lateinit var lblEstado: Label
                        lateinit var btnComprar: TextButton

                        label("") {
                            lblEstado = this
                            setFontScale(0.86f)
                            setAlignment(Align.right)
                        }.cell(width = 186f)
                        row()

                        textButton("Ver zona en mapa") {
                            color = Color.CYAN
                            onChange {
                                onIrAZona(deco)
                                this@DecoracionMenuWindow.remove()
                            }
                        }.cell(width = 186f, height = 28f)
                        row()

                        textButton("") {
                            btnComprar = this
                            onChange {
                                if (CampusPopularidadManager.comprar(deco) is ResultadoCompraDecoracion.Exito) {
                                    onDecoracionComprada(deco)
                                    refrescarVista()
                                } else {
                                    refrescarVista()
                                }
                            }
                        }.cell(width = 186f, height = 30f, padBottom = 0f)

                        filas.add(FilaControles(deco, lblEstado, btnComprar))
                    }.cell(width = 190f)
                }
                listTable.add(card).row()
            }

            val scroll = VisScrollPane(listTable).apply {
                setFadeScrollBars(false)
                setScrollingDisabled(true, false)
            }
            add(scroll).width(650f).height(275f)
        }.pad(8f)

        add(rootTable)
        refrescarVista()
        pack()
        centerWindow()
    }

    override fun act(delta: Float) {
        super.act(delta)
        val compradas = DecoracionRepository.cantidadCompradas()
        if (GameState.dinero != ultimoSaldo || compradas != ultimaCantidad) {
            refrescarVista()
        }
    }

    fun show(stage: Stage) {
        stage.addActor(this)
    }

    private fun refrescarVista() {
        ultimoSaldo = GameState.dinero
        ultimaCantidad = DecoracionRepository.cantidadCompradas()
        val total = DecoracionRepository.decoraciones.size
        val bonoPct = CampusPopularidadManager.bonoPopularidadPct()
        val felicidad = CampusPopularidadManager.indiceFelicidad()
        val animo = CampusPopularidadManager.estadoAnimo()
        val deficit = CampusPopularidadManager.deficitDecoraciones()

        resumenPopularidadLbl.setText(
            "Instaladas: $ultimaCantidad/$total  |  Popularidad: +$bonoPct% aspirantes e ingresos"
        )
        saldoActualLbl.setText("Saldo: \$${fmtMenu(ultimoSaldo)}")

        val textoAnimo = if (deficit > 0 && PropiedadRepository.propiedades.values.count { it.comprada } >= 2) {
            "Bienestar: $felicidad% (${animo.etiqueta}) — ¡Construye $deficit decoración(es) más para evitar paros estudiantiles!"
        } else {
            "Bienestar: $felicidad% (${animo.etiqueta}) — Comunidad contenta y con bajo riesgo de huelga."
        }
        resumenAnimoLbl.setText(textoAnimo)
        resumenAnimoLbl.color = when (animo) {
            EstadoAnimoEstudiantil.ENTUSIASTA  -> Color.GREEN
            EstadoAnimoEstudiantil.SATISFECHO  -> Color.CYAN
            EstadoAnimoEstudiantil.INCONFORME  -> Color.ORANGE
            EstadoAnimoEstudiantil.RIESGO_PARO -> Color.SALMON
        }

        for (fila in filas) {
            val d = fila.decoracion
            if (d.comprada) {
                fila.estadoLbl.setText("★ Ya instalada")
                fila.estadoLbl.color = Color.GREEN
                fila.comprarBtn.setText("INSTALADA")
                fila.comprarBtn.isDisabled = true
                fila.comprarBtn.color = Color.GREEN
            } else if (GameState.puedeComprar(d.precio)) {
                fila.estadoLbl.setText("Costo: \$${fmtMenu(d.precio)}")
                fila.estadoLbl.color = Color.LIGHT_GRAY
                fila.comprarBtn.setText("Comprar \$${fmtMenu(d.precio)}")
                fila.comprarBtn.isDisabled = false
                fila.comprarBtn.color = Color.GOLD
            } else {
                val falta = d.precio - ultimoSaldo
                fila.estadoLbl.setText("Faltan \$${fmtMenu(falta)}")
                fila.estadoLbl.color = Color.SALMON
                fila.comprarBtn.setText("\$${fmtMenu(d.precio)}")
                fila.comprarBtn.isDisabled = true
                fila.comprarBtn.color = Color.GRAY
            }
        }
    }

    private fun fmtMenu(v: Long) = when {
        v >= 1_000_000L -> {
            val m = v / 1_000_000.0
            if (v % 1_000_000L == 0L) "${v / 1_000_000L}M" else "${"%.1f".format(m)}M"
        }
        v >= 1_000L -> "${v / 1_000L}K"
        else -> v.toString()
    }
}
