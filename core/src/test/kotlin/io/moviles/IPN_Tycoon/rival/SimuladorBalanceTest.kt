package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.ProgresoAdministrador
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.engine.BuildingIncomeManager
import io.moviles.IPN_Tycoon.engine.ReglaDeCompra
import io.moviles.IPN_Tycoon.engine.Resultado
import io.moviles.IPN_Tycoon.engine.RivalEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

/**
 * Simulación sin interfaz de partidas completas contra cada dificultad.
 *
 * El jugador simulado cobra sus burbujas (cada edificio produce 30 s / su ciclo
 * veces por ciclo global, por la fracción [Jugador.cobra]) y cada [Jugador.compraCada]
 * ciclos compra o mejora lo que más alumnos le dé por su precio. El rival es la IA real
 * (RivalEngine + RivalAgent + ReglaFinPartida). Solo se comprueban relaciones entre
 * dificultades, no cifras exactas, para que ajustar un valor no rompa la prueba.
 */
class SimuladorBalanceTest {

    data class Jugador(val nombre: String, val compraCada: Int, val cobra: Double)

    data class Resumen(
        val resultado: Resultado?,
        val cicloFin: Int?,
        val edificiosRival30: Int,
        val poderRival30: Long,
        val dineroRival30: Long,
        val cuotaJugador30: Int
    )

    private val optimo = Jugador("óptimo", compraCada = 1, cobra = 1.0)
    private val casual = Jugador("casual", compraCada = 4, cobra = 0.6)
    private val pasivo = Jugador("pasivo", compraCada = Int.MAX_VALUE, cobra = 0.5)

    @Before
    fun setUp() {
        Configuracion.rivalActivo = true
    }

    @After
    fun tearDown() {
        GameState.reset(); PropiedadRepository.resetProgress(); RivalState.reset()
    }

    private fun simular(perfil: RivalPerfil, jugador: Jugador, seed: Int, ciclos: Int = 40): Resumen {
        GameState.reset(); PropiedadRepository.resetProgress(); RivalState.reset()
        RivalState.aplicarPerfil(perfil)
        // El jugador simulado también supera los retos: conocimiento de sobra para medir solo la economía (#7).
        ProgresoAdministrador.deserializar("xp=100000")
        var resultado: Resultado? = null
        var cicloFin: Int? = null
        val engine = RivalEngine(
            RivalAgent(Random(seed)),
            cicloActual = { GameState.ciclosJugados },
            onFinPartida = { r -> if (resultado == null) { resultado = r; cicloFin = GameState.ciclosJugados } }
        )
        var a30 = Resumen(null, null, 0, 0, 0, 0)
        for (c in 1..ciclos) {
            val ingreso = PropiedadRepository.propiedades.values.filter { it.comprada }.sumOf {
                (BuildingIncomeManager.calcularIngresoPorCiclo(it) * (30.0 / it.tiempoCicloSegundos) * jugador.cobra).toLong()
            }
            GameState.acreditar(ingreso)
            if (c % jugador.compraCada == 0) comprarMejorOpcion()
            GameState.ciclosJugados++
            engine.onResolveCycle(c)
            if (c == 30) a30 = Resumen(
                null, null,
                edificiosRival30 = RivalState.edificios.size,
                poderRival30 = MercadoAlumnos.poderRival(),
                dineroRival30 = RivalState.dinero,
                cuotaJugador30 = Math.round(MercadoAlumnos.cuotaJugador() * 100).toInt()
            )
        }
        return a30.copy(resultado = resultado, cicloFin = cicloFin)
    }

    private fun comprarMejorOpcion() {
        PropiedadRepository.propiedades.values
            .filter { (!it.comprada && !RivalState.posee(it.id)) || (it.comprada && it.nivel < it.mejoraMax) }
            .mapNotNull { p -> ReglaDeCompra.costoSiguiente(p)?.let { p to it } }
            .filter { it.second <= GameState.dinero }
            .maxByOrNull { it.first.baseAlumnos.toDouble() / it.second }
            ?.let { ReglaDeCompra.comprar(it.first) }
    }

    private val jugadores get() = listOf(optimo, casual, pasivo)

    @Test
    fun `normal reproduces the balance measured before difficulties`() {
        // Línea base en 64559f6: el jugador óptimo gana en el ciclo 12 y el rival tiene 1 edificio.
        // Con los edificios nuevos del #7 (Biblioteca, Dormitorios, Gastronomía, Arte) el rival
        // encuentra un segundo edificio asequible; el ciclo de la victoria no cambia.
        val r = simular(RivalPerfil.NORMAL, optimo, seed = 42)
        assertEquals(Resultado.VICTORIA, r.resultado)
        assertEquals(12, r.cicloFin)
        assertEquals(2, r.edificiosRival30)
    }

    @Test
    fun `a harder profile always builds a stronger rival`() {
        for (j in jugadores) {
            val (f, n, d) = RivalPerfil.values().map { simular(it, j, seed = 42).poderRival30 }
            assertTrue("${j.nombre}: $f < $n < $d", f < n && n < d)
        }
    }

    @Test
    fun `an optimal player wins every profile but later on hard`() {
        val fines = RivalPerfil.values().associateWith { simular(it, optimo, seed = 42) }
        fines.forEach { (p, r) -> assertEquals(p.name, Resultado.VICTORIA, r.resultado) }
        assertTrue(fines.getValue(RivalPerfil.DIFICIL).cicloFin!! > fines.getValue(RivalPerfil.NORMAL).cicloFin!!)
    }

    @Test
    fun `a casual player wins easy and normal but hard stays open past cycle 30`() {
        assertEquals(Resultado.VICTORIA, simular(RivalPerfil.FACIL, casual, seed = 42).resultado)
        assertEquals(Resultado.VICTORIA, simular(RivalPerfil.NORMAL, casual, seed = 42).resultado)
        val dificil = simular(RivalPerfil.DIFICIL, casual, seed = 42)
        assertTrue("$dificil", dificil.resultado == null || dificil.cicloFin!! > 30)
        assertTrue("$dificil", dificil.cuotaJugador30 < simular(RivalPerfil.NORMAL, casual, seed = 42).cuotaJugador30)
    }

    @Test
    fun `a player who never buys loses on every profile`() {
        for (p in RivalPerfil.values()) {
            assertEquals(p.name, Resultado.DERROTA, simular(p, pasivo, seed = 7).resultado)
        }
    }

    @Test
    fun `the same seed gives the same game`() {
        assertEquals(simular(RivalPerfil.DIFICIL, casual, seed = 3), simular(RivalPerfil.DIFICIL, casual, seed = 3))
        assertNotEquals(simular(RivalPerfil.FACIL, casual, seed = 3), simular(RivalPerfil.DIFICIL, casual, seed = 3))
    }

    /** Tabla para docs/rival-ia.md: ./gradlew core:test --tests '*SimuladorBalanceTest' y ver el reporte. */
    @Test
    fun `prints the balance table`() {
        println("| Jugador | Dificultad | Fin | Edificios del rival (c30) | Poder del rival (c30) | Tu cuota (c30) |")
        for (j in jugadores) for (p in RivalPerfil.values()) {
            val r = simular(p, j, seed = 42)
            val fin = r.resultado?.let { "${it.name.lowercase()} en ciclo ${r.cicloFin}" } ?: "sin fin en 40 ciclos"
            println("| ${j.nombre} | ${p.etiqueta} | $fin | ${r.edificiosRival30} | ${r.poderRival30} | ${r.cuotaJugador30}% |")
        }
    }
}
