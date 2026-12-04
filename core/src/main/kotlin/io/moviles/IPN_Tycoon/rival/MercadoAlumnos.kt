package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.engine.CampusPopularidadManager
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Modelo de cuota de mercado de alumnos entre el jugador y el Instituto Rival.
 *
 * El "poder" de una escuela es la suma de baseAlumnos * nivel de sus edificios.
 * La cuota del jugador es su proporcion del poder total y se traduce en un factor
 * de atraccion (0.75 - 1.25) que multiplica alumnos e ingresos.
 *
 * Nota de balance: si el rival no tiene edificios y el jugador si, la cuota es 1.0
 * y el factor 1.25 (bonus de monopolio). Si ninguno tiene edificios la cuota es 0.5.
 */
object MercadoAlumnos {

    const val INGRESO_POR_ALUMNO = 100L
    const val FACTOR_MIN = 0.75
    const val FACTOR_MAX = 1.25

    /** Poder de una lista de edificios dados como (baseAlumnos, nivel). */
    fun poder(edificios: Iterable<Pair<Int, Int>>): Long =
        edificios.sumOf { (base, nivel) -> base.toLong() * nivel }

    fun poderJugador(): Long = poder(
        PropiedadRepository.propiedades.values
            .filter { it.comprada }
            .map { it.baseAlumnos to it.nivel }
    )

    fun poderRival(): Long = if (!Configuracion.rivalActivo) 0L else poder(
        RivalState.edificios.mapNotNull { (id, nivel) ->
            PropiedadRepository.getPropiedad(id)?.let { it.baseAlumnos to nivel }
        }
    )

    /** Cuota del jugador: poderJ / (poderJ + poderR), 0.5 si ambos son 0. */
    fun cuota(poderJugador: Long, poderRival: Long): Double {
        val total = poderJugador + poderRival
        return if (total <= 0L) 0.5 else poderJugador.toDouble() / total
    }

    fun cuotaJugador(): Double = cuota(poderJugador(), poderRival())

    /** Factor de atraccion = 0.75 + 0.5 * cuota, acotado a [0.75, 1.25]. */
    fun factorAtraccion(cuota: Double): Double =
        (FACTOR_MIN + 0.5 * cuota).coerceIn(FACTOR_MIN, FACTOR_MAX)

    /**
     * Factor que se aplica al jugador: el de atraccion si el rival esta activo y 1.0
     * si esta apagado, para que la economia quede como antes de la IA.
     */
    fun factorJugador(cuota: Double = cuotaJugador()): Double =
        if (Configuracion.rivalActivo) factorAtraccion(cuota) else 1.0

    /** Alumnos del jugador (con factor de atraccion y bono de popularidad por decoraciones). */
    fun alumnosJugador(): Int {
        val base = PropiedadRepository.propiedades.values
            .filter { it.comprada }
            .sumOf { it.baseAlumnos * it.nivel }
        val bonoDecoraciones = CampusPopularidadManager.multiplicadorPopularidad()
        return (base * factorJugador() * bonoDecoraciones).roundToInt()
    }

    /** Ingreso por ciclo del jugador sin factor de atraccion ni bonos. */
    fun ingresoBaseJugador(): Long = PropiedadRepository.propiedades.values
        .filter { it.comprada }
        .sumOf { it.baseAlumnos * it.nivel * INGRESO_POR_ALUMNO }

    /** Ingreso por ciclo del jugador con factor de atraccion y bono por decoraciones. */
    fun ingresoJugador(): Long = PropiedadRepository.propiedades.values
        .filter { it.comprada }
        .sumOf { ingresoEdificio(it.baseAlumnos, it.nivel) }

    /**
     * Ingreso por ciclo de un solo edificio del jugador, con el factor de atraccion
     * y la bonificacion de popularidad de las decoraciones del campus.
     * [poderExtra]: 0 para el estado actual y baseAlumnos para mostrar lo que dara
     * al comprarlo o subirlo un nivel.
     */
    fun ingresoEdificio(baseAlumnos: Int, nivel: Int, poderExtra: Long = 0L): Long {
        val factor = factorJugador(cuota(poderJugador() + poderExtra, poderRival()))
        val bonoDecoraciones = CampusPopularidadManager.multiplicadorPopularidad()
        return (baseAlumnos.toLong() * nivel * INGRESO_POR_ALUMNO * factor * bonoDecoraciones).roundToLong()
    }

    /** Ingreso por ciclo del rival con su factor (1 - cuotaJugador). */
    fun ingresoRival(): Long {
        val base = RivalState.edificios.entries.sumOf { (id, nivel) ->
            (PropiedadRepository.getPropiedad(id)?.baseAlumnos ?: 0) * nivel * INGRESO_POR_ALUMNO
        }
        return (base * factorAtraccion(1.0 - cuotaJugador())).roundToLong()
    }
}
