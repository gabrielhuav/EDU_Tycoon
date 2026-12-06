package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import kotlin.math.roundToInt

/** Lo que el rival toma en cuenta para decidir su siguiente estado (sin libGDX). */
data class ContextoRival(
    /** Ciclo que se está jugando (el rival actúa al terminarlo). */
    val ciclo: Int,
    val dinero: Long,
    val reservaMinima: Long,
    val ciclosGracia: Int,
    /** Edificios libres que puede comprar con su dinero. */
    val compras: Int,
    /** Edificios propios que puede mejorar con su dinero. */
    val mejoras: Int,
    val cuotaJugador: Double,
    val umbralCompetir: Double
)

/**
 * Regla de decisión del rival y su explicación para el jugador. [RivalAgent.siguienteEstado]
 * usa [decidir], así que el motivo mostrado siempre coincide con lo que hará el rival.
 */
object MotivoRival {

    /** Prioridad AHORRAR > COMPETIR > EXPANDIR. */
    fun decidir(ctx: ContextoRival): RivalEstado = when {
        ctx.dinero < ctx.reservaMinima || (ctx.compras == 0 && ctx.mejoras == 0) -> RivalEstado.AHORRAR
        ctx.cuotaJugador > ctx.umbralCompetir && ctx.mejoras > 0 -> RivalEstado.COMPETIR
        ctx.compras > 0 -> RivalEstado.EXPANDIR
        // Solo hay mejoras asequibles: competir aunque la cuota sea baja.
        else -> RivalEstado.COMPETIR
    }

    fun texto(ctx: ContextoRival): String {
        if (ctx.ciclo <= ctx.ciclosGracia) {
            return "Periodo de gracia: empezará a actuar al terminar el ciclo ${ctx.ciclosGracia + 1}."
        }
        return when (decidir(ctx)) {
            RivalEstado.AHORRAR ->
                if (ctx.dinero < ctx.reservaMinima)
                    "Su dinero (\$${formatoDinero(ctx.dinero)}) está por debajo de su reserva mínima (\$${formatoDinero(ctx.reservaMinima)}): ahorrará."
                else
                    "No le alcanza para ningún edificio libre ni para una mejora: ahorrará."
            RivalEstado.COMPETIR ->
                if (ctx.cuotaJugador > ctx.umbralCompetir)
                    "Tu cuota (${pct(ctx.cuotaJugador)}%) supera su umbral (${pct(ctx.umbralCompetir)}%): mejorará sus edificios para quitarte alumnos."
                else
                    "No hay edificios libres a su alcance: mejorará los suyos."
            RivalEstado.EXPANDIR ->
                "Puede pagar ${ctx.compras} edificio(s) libre(s): comprará el que más alumnos le dé por su precio."
        }
    }

    private fun pct(v: Double) = (v * 100).roundToInt()
}

/** Cifras de la ventana "Inteligencia del rival" (mismo patrón que StatsEscuela). */
data class InformeRival(
    val activo: Boolean,
    val perfil: RivalPerfil,
    val estado: RivalEstado,
    val proximo: RivalEstado,
    val motivo: String,
    val dinero: Long,
    /** (nombre, nivel) de cada edificio del rival. */
    val edificios: List<Pair<String, Int>>,
    val cuotaRivalPct: Int,
    val ultimas: List<RegistroRival>
) {
    companion object {

        /** Arma el informe a partir de datos ya leídos (lógica pura). */
        fun calcular(
            activo: Boolean,
            perfil: RivalPerfil,
            estado: RivalEstado,
            ctx: ContextoRival,
            edificios: Map<String, Int>,
            nombre: (String) -> String,
            ultimas: List<RegistroRival>
        ): InformeRival {
            val cuotaJugadorPct = (ctx.cuotaJugador * 100).roundToInt()
            return InformeRival(
                activo = activo,
                perfil = perfil,
                estado = estado,
                proximo = MotivoRival.decidir(ctx),
                motivo = MotivoRival.texto(ctx),
                dinero = ctx.dinero,
                edificios = edificios.map { (id, nivel) -> nombre(id) to nivel },
                cuotaRivalPct = 100 - cuotaJugadorPct,
                ultimas = ultimas.take(BitacoraRival.CAPACIDAD)
            )
        }

        /** Lee GameState, PropiedadRepository y RivalState. */
        fun actual(): InformeRival = calcular(
            activo = Configuracion.rivalActivo,
            perfil = RivalState.perfil,
            estado = RivalState.estado,
            ctx = RivalAgent().contexto(GameState.ciclosJugados + 1),
            edificios = RivalState.edificios,
            nombre = { id -> PropiedadRepository.getPropiedad(id)?.nombre ?: id },
            ultimas = RivalState.bitacora.ultimas()
        )
    }
}
