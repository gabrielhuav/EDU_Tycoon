package io.moviles.IPN_Tycoon.rival

import io.moviles.IPN_Tycoon.Configuracion
import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

class InformeRivalTest {

    @Before
    fun setUp() {
        GameState.reset()
        PropiedadRepository.resetProgress()
        RivalState.reset()
        Configuracion.rivalActivo = true
    }

    private fun ctx(
        ciclo: Int = 10, dinero: Long = 300_000L, compras: Int = 2, mejoras: Int = 1, cuota: Double = 0.5
    ) = ContextoRival(ciclo, dinero, reservaMinima = 150_000L, ciclosGracia = 3,
        compras = compras, mejoras = mejoras, cuotaJugador = cuota, umbralCompetir = 0.60)

    @Test
    fun `explains the grace period with the cycle when the rival starts`() {
        val t = MotivoRival.texto(ctx(ciclo = 2))
        assertTrue(t, t.contains("gracia") && t.contains("ciclo 4"))
    }

    @Test
    fun `explains saving below the reserve and when nothing is affordable`() {
        assertEquals(RivalEstado.AHORRAR, MotivoRival.decidir(ctx(dinero = 100_000L)))
        assertTrue(MotivoRival.texto(ctx(dinero = 100_000L)).contains("reserva mínima"))
        assertEquals(RivalEstado.AHORRAR, MotivoRival.decidir(ctx(compras = 0, mejoras = 0)))
        assertTrue(MotivoRival.texto(ctx(compras = 0, mejoras = 0)).contains("No le alcanza"))
    }

    @Test
    fun `explains competing with the player share and the threshold`() {
        assertEquals(RivalEstado.COMPETIR, MotivoRival.decidir(ctx(cuota = 0.8)))
        val t = MotivoRival.texto(ctx(cuota = 0.8))
        assertTrue(t, t.contains("80%") && t.contains("60%"))
        assertEquals(RivalEstado.COMPETIR, MotivoRival.decidir(ctx(compras = 0)))
        assertTrue(MotivoRival.texto(ctx(compras = 0)).contains("mejorará los suyos"))
    }

    @Test
    fun `explains expanding with the number of affordable buildings`() {
        assertEquals(RivalEstado.EXPANDIR, MotivoRival.decidir(ctx()))
        assertTrue(MotivoRival.texto(ctx(compras = 3)).contains("3 edificio"))
    }

    @Test
    fun `the explained decision is what the agent actually does`() {
        val agente = RivalAgent(Random(5))
        for (c in 1..40) {
            if (c > RivalState.parametros.ciclosGracia) {
                val esperado = MotivoRival.decidir(agente.contexto(c))
                agente.tomarTurno(c)
                assertEquals("ciclo $c", esperado, RivalState.estado)
            }
            RivalState.dinero += MercadoAlumnos.ingresoRival() + 20_000L
        }
    }

    @Test
    fun `the report lists buildings, share, profile and at most five actions`() {
        RivalState.aplicarPerfil(RivalPerfil.DIFICIL)
        RivalState.edificios["cafeteria"] = 2
        for (c in 1..7) RivalState.bitacora.registrar(c, "a$c")
        val inf = InformeRival.actual()
        assertTrue(inf.activo)
        assertEquals(RivalPerfil.DIFICIL, inf.perfil)
        assertEquals(listOf("Cafetería" to 2), inf.edificios)
        // El jugador no tiene edificios: la cuota es toda del rival.
        assertEquals(100, inf.cuotaRivalPct)
        assertEquals(5, inf.ultimas.size)
        assertEquals("a7", inf.ultimas.first().texto)
    }

    @Test
    fun `the report says when the rival is off`() {
        Configuracion.rivalActivo = false
        assertFalse(InformeRival.actual().activo)
        Configuracion.rivalActivo = true
    }

    @Test
    fun `texts avoid the inverted exclamation mark missing from the UI font`() {
        val textos = listOf(
            ctx(ciclo = 1), ctx(dinero = 1L), ctx(compras = 0, mejoras = 0),
            ctx(cuota = 0.9), ctx(compras = 0), ctx()
        ).map { MotivoRival.texto(it) } +
            RivalPerfil.values().map { it.descripcion } + OpcionRival.values().map { it.descripcion }
        assertTrue(textos.none { it.contains('¡') })
    }
}
