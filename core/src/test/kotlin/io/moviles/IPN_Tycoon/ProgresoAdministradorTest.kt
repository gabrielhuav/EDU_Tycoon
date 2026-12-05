package io.moviles.IPN_Tycoon

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProgresoAdministradorTest {

    private val escom get() = PropiedadRepository.getPropiedad("escom_hitbox")!!

    @Before
    fun preparar() {
        GameState.reset(1_000_000L)
        PropiedadRepository.resetProgress()
    }

    @After
    fun limpiar() {
        GameState.reset()
        PropiedadRepository.resetProgress()
    }

    private fun comprarEscom() {
        escom.comprada = true
        escom.nivel = 1
    }

    // ── Conocimiento ──────────────────────────────────────────────────

    @Test
    fun `el conocimiento sube al juntar la experiencia de cada nivel`() {
        assertEquals(1, ProgresoAdministrador.nivelConocimiento)
        ProgresoAdministrador.deserializar("xp=249")
        assertEquals(1, ProgresoAdministrador.nivelConocimiento)
        ProgresoAdministrador.deserializar("xp=250")
        assertEquals(2, ProgresoAdministrador.nivelConocimiento)
        assertEquals(0, ProgresoAdministrador.xpNivel)
        assertEquals(400, ProgresoAdministrador.xpSiguienteNivel)
        ProgresoAdministrador.deserializar("xp=700")   // 250 + 400 + 50
        assertEquals(3, ProgresoAdministrador.nivelConocimiento)
        assertEquals(50, ProgresoAdministrador.xpNivel)
    }

    @Test
    fun `comprar pide conocimiento 1 salvo los edificios avanzados`() {
        assertEquals(1, ProgresoAdministrador.conocimientoRequerido(escom))
        assertEquals(3, ProgresoAdministrador.conocimientoRequerido(PropiedadRepository.getPropiedad("Direccion")!!))
        comprarEscom()
        assertEquals(5, ProgresoAdministrador.conocimientoRequerido(escom))
    }

    // ── Retos ─────────────────────────────────────────────────────────

    @Test
    fun `un reto acertado da experiencia y dinero y avanza al siguiente`() {
        comprarEscom()
        val antes = GameState.dinero

        val r = ProgresoAdministrador.jugar(escom, respuestaCorrecta = true)

        assertTrue(r.correcto)
        assertEquals(40, r.experienciaGanada)          // 25 + 1 × 15
        assertEquals(55_000L, r.dineroGanado)          // 35 000 + 1 × 20 000
        assertEquals(antes + 55_000L, GameState.dinero)
        assertEquals(1, ProgresoAdministrador.completados(escom.id))
        assertEquals(2, ProgresoAdministrador.siguienteReto(escom.id))
        assertEquals(ProgresoAdministrador.ENERGIA_MAX, ProgresoAdministrador.energia)
    }

    @Test
    fun `un reto fallado cuesta energia y no avanza`() {
        comprarEscom()
        val r = ProgresoAdministrador.jugar(escom, respuestaCorrecta = false)

        assertFalse(r.correcto)
        assertEquals(ProgresoAdministrador.ENERGIA_MAX - ProgresoAdministrador.COSTO_ERROR, ProgresoAdministrador.energia)
        assertEquals(0, ProgresoAdministrador.completados(escom.id))
    }

    @Test
    fun `sin energia o sin comprar el edificio no se juega`() {
        val sinComprar = ProgresoAdministrador.jugar(escom, respuestaCorrecta = true)
        assertFalse(sinComprar.correcto)

        comprarEscom()
        ProgresoAdministrador.deserializar("energia=0")
        val sinEnergia = ProgresoAdministrador.jugar(escom, respuestaCorrecta = true)
        assertFalse(sinEnergia.correcto)
        assertEquals(0, ProgresoAdministrador.completados(escom.id))
    }

    @Test
    fun `el repaso paga una sola vez por ciclo escolar`() {
        comprarEscom()
        ProgresoAdministrador.deserializar("retos=escom_hitbox:5")
        assertTrue(ProgresoAdministrador.enRepaso(escom.id))

        val primero = ProgresoAdministrador.jugar(escom, respuestaCorrecta = true)
        val dineroTrasPrimero = GameState.dinero
        val segundo = ProgresoAdministrador.jugar(escom, respuestaCorrecta = true)

        assertTrue(primero.dineroGanado > 0L)
        assertEquals(0, primero.experienciaGanada)
        assertEquals(0L, segundo.dineroGanado)
        assertEquals(dineroTrasPrimero, GameState.dinero)

        GameState.ciclosJugados++
        val siguienteCiclo = ProgresoAdministrador.jugar(escom, respuestaCorrecta = true)
        assertTrue(siguienteCiclo.dineroGanado > 0L)
    }

    // ── Salud, comida y descanso ──────────────────────────────────────

    @Test
    fun `cada minuto sin comer cuesta salud`() {
        // avanzarTiempo acepta como mucho 0.25 s por llamada (un frame largo no cuenta de más)
        repeat(239) { ProgresoAdministrador.avanzarTiempo(0.25f) }
        assertEquals(ProgresoAdministrador.SALUD_MAX, ProgresoAdministrador.salud)
        ProgresoAdministrador.avanzarTiempo(0.25f)
        assertEquals(ProgresoAdministrador.SALUD_MAX - ProgresoAdministrador.SALUD_POR_HAMBRE, ProgresoAdministrador.salud)

        assertFalse(ProgresoAdministrador.avanzarTiempo(100f))   // se recorta a 0.25 s
    }

    @Test
    fun `con salud en cero avanzar tiempo avisa el fin`() {
        ProgresoAdministrador.deserializar("salud=0")
        assertTrue(ProgresoAdministrador.avanzarTiempo(0.1f))
    }

    @Test
    fun `comer gasta dinero, sube la salud y reinicia el hambre`() {
        ProgresoAdministrador.deserializar("salud=50;sinComer=30")
        val plato = ProgresoAdministrador.menuRestaurante.first()

        assertTrue(ProgresoAdministrador.comer(plato))
        assertEquals(50 + plato.recuperacion, ProgresoAdministrador.salud)
        assertEquals(0f, ProgresoAdministrador.tiempoSinComer, 0f)
        assertEquals(1_000_000L - plato.precio, GameState.dinero)
    }

    @Test
    fun `sin dinero no se come`() {
        GameState.dinero = 0L
        ProgresoAdministrador.deserializar("salud=50")
        assertFalse(ProgresoAdministrador.comer(ProgresoAdministrador.menuPuesto.first()))
        assertEquals(50, ProgresoAdministrador.salud)
    }

    @Test
    fun `descansar recupera toda la energia`() {
        ProgresoAdministrador.deserializar("energia=5")
        assertEquals(15, ProgresoAdministrador.descansarEnDormitorios())
        assertEquals(ProgresoAdministrador.ENERGIA_MAX, ProgresoAdministrador.energia)
    }

    // ── Guardado ──────────────────────────────────────────────────────

    @Test
    fun `serializar y deserializar conserva el progreso`() {
        comprarEscom()
        ProgresoAdministrador.jugar(escom, respuestaCorrecta = true)
        ProgresoAdministrador.jugar(escom, respuestaCorrecta = false)
        ProgresoAdministrador.avanzarTiempo(0.25f)
        val texto = ProgresoAdministrador.serializar()
        val xp = ProgresoAdministrador.experiencia
        val energia = ProgresoAdministrador.energia
        val sinComer = ProgresoAdministrador.tiempoSinComer

        ProgresoAdministrador.reset()
        ProgresoAdministrador.deserializar(texto)

        assertEquals(xp, ProgresoAdministrador.experiencia)
        assertEquals(energia, ProgresoAdministrador.energia)
        assertEquals(sinComer, ProgresoAdministrador.tiempoSinComer, 0.0001f)
        assertEquals(1, ProgresoAdministrador.completados(escom.id))
    }

    @Test
    fun `texto vacio o ilegible deja el progreso inicial`() {
        ProgresoAdministrador.deserializar("xp=500")
        ProgresoAdministrador.deserializar("")
        assertEquals(0, ProgresoAdministrador.experiencia)

        ProgresoAdministrador.deserializar("basura;;xp=abc;energia=;=3")
        assertEquals(0, ProgresoAdministrador.experiencia)
        assertEquals(ProgresoAdministrador.ENERGIA_MAX, ProgresoAdministrador.energia)
        assertEquals(ProgresoAdministrador.SALUD_MAX, ProgresoAdministrador.salud)
    }

    @Test
    fun `deserializar recorta valores fuera de rango e ignora edificios desconocidos`() {
        ProgresoAdministrador.deserializar(
            "xp=-5;energia=99;salud=500;sinComer=NaN;retos=escom_hitbox:9,noExiste:2,Museo:x"
        )
        assertEquals(0, ProgresoAdministrador.experiencia)
        assertEquals(ProgresoAdministrador.ENERGIA_MAX, ProgresoAdministrador.energia)
        assertEquals(ProgresoAdministrador.SALUD_MAX, ProgresoAdministrador.salud)
        assertEquals(0f, ProgresoAdministrador.tiempoSinComer, 0f)
        assertEquals(ProgresoAdministrador.RETOS_POR_EDIFICIO, ProgresoAdministrador.completados("escom_hitbox"))
        assertEquals(0, ProgresoAdministrador.completados("noExiste"))
        assertEquals(0, ProgresoAdministrador.completados("Museo"))
    }

    @Test
    fun `una partida nueva reinicia el progreso`() {
        ProgresoAdministrador.deserializar("xp=900;energia=3;retos=escom_hitbox:4")
        GameState.reset()
        assertEquals(0, ProgresoAdministrador.experiencia)
        assertEquals(ProgresoAdministrador.ENERGIA_MAX, ProgresoAdministrador.energia)
        assertEquals(0, ProgresoAdministrador.completados("escom_hitbox"))
    }
}
