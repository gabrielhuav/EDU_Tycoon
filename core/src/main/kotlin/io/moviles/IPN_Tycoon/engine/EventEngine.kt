package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.DecoracionRepository
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import kotlin.random.Random

class EventEngine(
    private val random: Random = Random.Default,
    private val onEvento: (GameEvent) -> Unit
) : GameCycleListener {

    override val resolutionOrder = ResolutionOrder.EVENTS

    private val probabilidadEvento = 0.40f

    private val idsHuelgaEstudiantil = setOf(
        "huelga_estudiantil",
        "paro_areas_comunes",
        "pliego_petitorio_ipn"
    )

    private val eventos = listOf(

        // ── Gastos e incidentes ───────────────────────────────────────
        GameEvent(
            id                = "fuga_agua",
            titulo            = "Fuga de agua",
            descripcion       = "Una tuberia rota requiere reparacion urgente.",
            probabilidad      = 0.25f,
            efecto            = EventoEfecto.Gasto(25_000L),
            requiereEdificios = 1
        ),
        GameEvent(
            id                = "corte_energia",
            titulo            = "Corte de energia",
            descripcion       = "Fallo electrico. Clases suspendidas un dia.",
            probabilidad      = 0.20f,
            efecto            = EventoEfecto.Gasto(40_000L),
            requiereEdificios = 1
        ),
        GameEvent(
            id                = "huelga_estudiantil",
            titulo            = "Huelga estudiantil",
            descripcion       = "Los alumnos exigen mejores condiciones y áreas dignas.",
            probabilidad      = 0.15f,
            efecto            = EventoEfecto.Gasto(80_000L),
            requiereEdificios = 2
        ),
        GameEvent(
            id                = "paro_areas_comunes",
            titulo            = "Paro por falta de áreas recreativas",
            descripcion       = "Estudiantes toman instalaciones exigiendo canchas, jardines y espacios comunes.",
            probabilidad      = 0.22f,
            efecto            = EventoEfecto.Gasto(95_000L),
            requiereEdificios = 2
        ),
        GameEvent(
            id                = "pliego_petitorio_ipn",
            titulo            = "Pliego petitorio estudiantil",
            descripcion       = "La comunidad demanda estacionamiento, bancas e identidad politécnica en el campus.",
            probabilidad      = 0.20f,
            efecto            = EventoEfecto.Gasto(70_000L),
            requiereEdificios = 3
        ),
        GameEvent(
            id                = "mantenimiento_emergencia",
            titulo            = "Mantenimiento de emergencia",
            descripcion       = "Reparaciones urgentes en infraestructura.",
            probabilidad      = 0.15f,
            efecto            = EventoEfecto.Gasto(50_000L),
            requiereEdificios = 2
        ),
        GameEvent(
            id                = "inspeccion_stps",
            titulo            = "Inspeccion de STPS",
            descripcion       = "Irregularidades detectadas en una revision laboral.",
            probabilidad      = 0.10f,
            efecto            = EventoEfecto.Gasto(60_000L),
            requiereEdificios = 3
        ),

        // ── Ingresos y bonificaciones ─────────────────────────────────
        GameEvent(
            id                = "feria_ciencias",
            titulo            = "Feria de Ciencias",
            descripcion       = "Exitosa feria atrae visitantes y nuevas matriculas.",
            probabilidad      = 0.20f,
            efecto            = EventoEfecto.Ingreso(80_000L),
            requiereEdificios = 1
        ),
        GameEvent(
            id                = "donacion_exalumno",
            titulo            = "Donacion de exalumno",
            descripcion       = "Un exalumno exitoso dona fondos al plantel.",
            probabilidad      = 0.15f,
            efecto            = EventoEfecto.Ingreso(120_000L),
            requiereEdificios = 2
        ),
        GameEvent(
            id                = "beca_conahcyt",
            titulo            = "Beca CONAHCYT",
            descripcion       = "Proyecto de investigacion aprobado. Fondos recibidos.",
            probabilidad      = 0.15f,
            efecto            = EventoEfecto.Ingreso(150_000L),
            requiereEdificios = 2
        ),
        GameEvent(
            id                = "jornada_identidad_ipn",
            titulo            = "Festival de Identidad Politécnica",
            descripcion       = "Tus monumentos y áreas deportivas llenan el campus de aspirantes entusiastas.",
            probabilidad      = 0.18f,
            efecto            = EventoEfecto.Ingreso(130_000L),
            requiereEdificios = 2
        ),
        GameEvent(
            id                = "convenio_empresa",
            titulo            = "Convenio empresarial",
            descripcion       = "Empresa tecnologica firma convenio de colaboracion.",
            probabilidad      = 0.10f,
            efecto            = EventoEfecto.Ingreso(200_000L),
            requiereEdificios = 3
        ),
        GameEvent(
            id                = "premio_excelencia",
            titulo            = "Premio nacional",
            descripcion       = "El plantel recibe reconocimiento de excelencia educativa.",
            probabilidad      = 0.05f,
            efecto            = EventoEfecto.Ingreso(350_000L),
            requiereEdificios = 4
        )
    )

    override fun onResolveCycle(cycle: Int) {
        val edificiosComprados = PropiedadRepository.propiedades.values.count { it.comprada }
        if (edificiosComprados == 0) return

        val probEfectiva = (probabilidadEvento + CampusPopularidadManager.probabilidadExtraHuelga(edificiosComprados))
            .coerceAtMost(0.85f)
        if (random.nextFloat() > probEfectiva) return

        val hayInconformidad = CampusPopularidadManager.hayInconformidadEstudiantil(edificiosComprados)
        val decosCompradas = DecoracionRepository.cantidadCompradas()

        val disponibles = eventos.filter { ev ->
            if (ev.requiereEdificios > edificiosComprados) return@filter false
            // Los paros específicos por falta de áreas solo ocurren si faltan decoraciones
            if ((ev.id == "paro_areas_comunes" || ev.id == "pliego_petitorio_ipn") && !hayInconformidad) {
                return@filter false
            }
            // El festival de identidad requiere haber invertido en al menos 2 decoraciones
            if (ev.id == "jornada_identidad_ipn" && decosCompradas < 2) {
                return@filter false
            }
            true
        }
        if (disponibles.isEmpty()) return

        val evento = seleccionarEvento(disponibles, edificiosComprados) ?: return
        aplicarEfecto(evento)
        onEvento(evento)
    }

    private fun pesoEfectivo(evento: GameEvent, edificiosComprados: Int): Float {
        return if (evento.id in idsHuelgaEstudiantil) {
            evento.probabilidad * CampusPopularidadManager.multiplicadorPesoHuelga(edificiosComprados)
        } else {
            evento.probabilidad
        }
    }

    private fun seleccionarEvento(disponibles: List<GameEvent>, edificiosComprados: Int): GameEvent? {
        val totalPeso = disponibles.sumOf { pesoEfectivo(it, edificiosComprados).toDouble() }.toFloat()
        if (totalPeso <= 0f) return null
        var aleatorio = random.nextFloat() * totalPeso
        return disponibles.firstOrNull { evento ->
            aleatorio -= pesoEfectivo(evento, edificiosComprados)
            aleatorio <= 0f
        } ?: disponibles.last()
    }

    private fun aplicarEfecto(evento: GameEvent) {
        when (val efecto = evento.efecto) {
            is EventoEfecto.Gasto   -> {
                // Regla de saldo no negativo: el historial anota lo que de verdad se descontó.
                val descontado = GameState.descontarHastaCero(efecto.cantidad)
                if (descontado > 0L) {
                    CoinHistoryManager.registrar(
                        concepto = "Evento: ${evento.titulo}",
                        monto = -descontado,
                        tipo = TipoMovimientoMoneda.EVENTO
                    )
                }
            }
            is EventoEfecto.Ingreso -> {
                GameState.acreditar(efecto.cantidad)
                CoinHistoryManager.registrar(
                    concepto = "Evento: ${evento.titulo}",
                    monto = efecto.cantidad,
                    tipo = TipoMovimientoMoneda.EVENTO
                )
            }
        }
    }
}
