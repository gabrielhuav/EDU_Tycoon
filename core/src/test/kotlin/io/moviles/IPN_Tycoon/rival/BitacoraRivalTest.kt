package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import io.moviles.IPN_Tycoon.engine.GameCycleEngine
import io.moviles.IPN_Tycoon.engine.RivalEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class BitacoraRivalTest {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        RivalState.reset()
        Configuracion.rivalActivo = true
    }

    @Test
    fun `keeps only the last five entries, newest first`() {
        val b = BitacoraRival()
        for (c in 1..7) b.registrar(c, "accion $c")
        val u = b.ultimas()
        assertEquals(5, u.size)
        assertEquals(listOf(7, 6, 5, 4, 3), u.map { it.ciclo })
        assertEquals("accion 7", u.first().texto)
    }

    @Test
    fun `limpiar empties the log`() {
        val b = BitacoraRival()
        b.registrar(1, "x")
        b.limpiar()
        assertTrue(b.ultimas().isEmpty())
    }

    @Test
    fun `actions are described for the player`() {
        assertEquals("Compró Cafetería por \$150K",
            RivalAccion.Compra("cafeteria", "Cafetería", 150_000L).descripcion())
        assertEquals("Mejoró Cafetería a nivel 2 por \$150K",
            RivalAccion.Mejora("cafeteria", "Cafetería", 2, 150_000L).descripcion())
        assertEquals("Cambió de Ahorrar a Expandir",
            RivalAccion.CambioEstado(RivalEstado.AHORRAR, RivalEstado.EXPANDIR).descripcion())
    }

    @Test
    fun `the engine records every action with its cycle`() {
        val vistas = mutableListOf<RivalAccion>()
        val engine = GameCycleEngine()
        engine.addListener(RivalEngine(RivalAgent(Random(1)), { vistas.add(it) }))
        repeat(RivalAgent.CICLOS_GRACIA + 1) { engine.advanceCycle() }

        val log = RivalState.bitacora.ultimas()
        assertTrue(log.isNotEmpty())
        assertEquals(vistas.takeLast(log.size).reversed().map { it.descripcion() }, log.map { it.texto })
        assertTrue(log.all { it.ciclo == RivalAgent.CICLOS_GRACIA + 1 })
    }

    @Test
    fun `nothing is recorded while the rival is off`() {
        Configuracion.rivalActivo = false
        val engine = GameCycleEngine()
        engine.addListener(RivalEngine(RivalAgent(Random(1))))
        repeat(10) { engine.advanceCycle() }
        assertTrue(RivalState.bitacora.ultimas().isEmpty())
        Configuracion.rivalActivo = true
    }

    @Test
    fun `starting or loading a game clears the log`() {
        RivalState.bitacora.registrar(4, "x")
        RivalState.reset()
        assertTrue(RivalState.bitacora.ultimas().isEmpty())

        RivalState.bitacora.registrar(4, "x")
        RivalState.deserializar("400000|EXPANDIR|0|0|0|cafeteria:1|FACIL")
        assertTrue(RivalState.bitacora.ultimas().isEmpty())
    }
}
