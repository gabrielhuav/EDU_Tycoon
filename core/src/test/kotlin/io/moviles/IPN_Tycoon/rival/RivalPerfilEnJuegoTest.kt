package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.engine.Resultado
import io.moviles.IPN_Tycoon.engine.RivalEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

/** El agente, la regla de fin y el ingreso usan la dificultad de la partida. */
class RivalPerfilEnJuegoTest {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        RivalState.reset()
        Configuracion.rivalActivo = true
    }

    /** Resultado de evaluar la regla con la misma cuota durante [ciclos] ciclos seguidos. */
    private fun primerFin(cuota: Double, ciclos: IntRange): Pair<Int, Resultado>? {
        for (c in ciclos) ReglaFinPartida.evaluar(c, cuota)?.let { return c to it }
        return null
    }

    @Test
    fun `normal still ends at cycle 12 like before`() {
        assertEquals(12 to Resultado.VICTORIA, primerFin(0.9, 1..30))
    }

    @Test
    fun `easy ends after two cycles at a lower threshold`() {
        RivalState.aplicarPerfil(RivalPerfil.FACIL)
        // 0.65 no basta en NORMAL (0.70) pero si en FACIL (0.60).
        assertEquals(11 to Resultado.VICTORIA, primerFin(0.65, 1..30))
    }

    @Test
    fun `hard cannot end before cycle 15 and needs four cycles`() {
        RivalState.aplicarPerfil(RivalPerfil.DIFICIL)
        assertEquals(18 to Resultado.VICTORIA, primerFin(0.9, 1..30))
        RivalState.reset(); RivalState.aplicarPerfil(RivalPerfil.DIFICIL)
        // 0.75 es victoria en NORMAL, pero no llega al 0.80 de DIFICIL.
        assertNull(primerFin(0.75, 1..30))
    }

    @Test
    fun `grace period follows the profile`() {
        RivalState.aplicarPerfil(RivalPerfil.DIFICIL)
        val agente = RivalAgent(Random(1))
        assertTrue(agente.tomarTurno(1).isEmpty())
        assertTrue(agente.tomarTurno(2).any { it is RivalAccion.Compra })

        RivalState.reset(); RivalState.aplicarPerfil(RivalPerfil.FACIL)
        val facil = RivalAgent(Random(1))
        for (c in 1..RivalPerfil.FACIL.p.ciclosGracia) assertTrue(facil.tomarTurno(c).isEmpty())
    }

    @Test
    fun `rival income is scaled by the profile multiplier`() {
        RivalState.edificios["cafeteria"] = 1
        val base = MercadoAlumnos.ingresoRival()
        for (perfil in RivalPerfil.values()) {
            RivalState.perfil = perfil
            RivalState.dinero = 0L
            // ciclo 1: dentro de la gracia, el rival solo cobra.
            RivalEngine(RivalAgent(Random(1))).onResolveCycle(1)
            assertEquals(perfil.name, Math.round(base * perfil.p.multiplicadorIngreso), RivalState.dinero)
        }
    }

    @Test
    fun `a lower reserve lets the hard rival spend where normal saves`() {
        RivalState.dinero = 120_000L   // entre la reserva de DIFICIL (80K) y la de NORMAL (150K)
        assertEquals(RivalEstado.AHORRAR, RivalAgent(Random(1)).siguienteEstado())
        RivalState.perfil = RivalPerfil.DIFICIL
        assertEquals(RivalEstado.EXPANDIR, RivalAgent(Random(1)).siguienteEstado())
    }
}
