package io.moviles.IPN_Tycoon.engine

import io.moviles.IPN_Tycoon.GameState
import io.moviles.IPN_Tycoon.ProgresoAdministrador
import io.moviles.IPN_Tycoon.PropiedadRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CuadrillasTest {

    private val escom get() = PropiedadRepository.getPropiedad("escom_hitbox")!!
    private val cafeteria get() = PropiedadRepository.getPropiedad("cafeteria")!!
    private val auditorio get() = PropiedadRepository.getPropiedad("auditorio")!!

    @Before
    fun preparar() {
        PropiedadRepository.resetProgress()
        GameState.reset(GameState.DINERO_INICIAL_TEST)
        // Conocimiento de sobra: estas pruebas miden cuadrillas y cola, no el candado de retos (#7).
        ProgresoAdministrador.deserializar("xp=100000")
    }

    @After
    fun limpiar() {
        PropiedadRepository.resetProgress()
        GameState.reset()
    }

    @Test
    fun `la duracion depende del edificio y se duplica con cada nivel`() {
        assertEquals(30f, TiemposDeObra.segundos(cafeteria, 1), 0f)
        assertEquals(60f, TiemposDeObra.segundos(cafeteria, 2), 0f)
        assertEquals(60f, TiemposDeObra.segundos(auditorio, 1), 0f)
        val direccion = PropiedadRepository.getPropiedad("Direccion")!!
        assertEquals(960f, TiemposDeObra.segundos(direccion, 4), 0f)
        assertEquals("1:45", TiemposDeObra.texto(104.2f))
        assertEquals("0:00", TiemposDeObra.texto(0f))
    }

    @Test
    fun `encargar cobra de inmediato pero el edificio se entrega al terminar`() {
        val saldo = GameState.dinero
        assertTrue(GestorCuadrillas.encargar(cafeteria) is ResultadoEncargo.Iniciado)
        assertEquals(saldo - cafeteria.precio, GameState.dinero)
        GestorCuadrillas.avanzar(29f)
        assertFalse(cafeteria.comprada)
        assertEquals(listOf("cafeteria"), GestorCuadrillas.avanzar(1f).map { it.propiedadId })
        assertTrue(cafeteria.comprada)
        assertEquals(1, cafeteria.nivel)
    }

    @Test
    fun `una mejora conserva el nivel anterior mientras dura la obra`() {
        cafeteria.comprada = true
        cafeteria.nivel = 1
        GestorCuadrillas.encargar(cafeteria)
        GestorCuadrillas.avanzar(30f)
        assertEquals(1, cafeteria.nivel)
        GestorCuadrillas.avanzar(30f)
        assertEquals(2, cafeteria.nivel)
    }

    @Test
    fun `sin cuadrillas libres la obra queda en cola y arranca sola`() {
        GestorCuadrillas.encargar(cafeteria)
        val segundo = GestorCuadrillas.encargar(escom)
        assertEquals(1, (segundo as ResultadoEncargo.EnCola).posicion)
        GestorCuadrillas.avanzar(30f)
        assertTrue(GestorCuadrillas.estaActivo("escom_hitbox"))
        assertEquals(30f, GestorCuadrillas.trabajo("escom_hitbox")!!.restante, 0.01f)
    }

    @Test
    fun `el tiempo con el juego cerrado alcanza para varias obras seguidas`() {
        GestorCuadrillas.encargar(cafeteria)   // 30 s
        GestorCuadrillas.encargar(escom)       // 30 s
        GestorCuadrillas.encargar(auditorio)   // 60 s
        val listas = GestorCuadrillas.avanzar(70f)
        assertEquals(listOf("cafeteria", "escom_hitbox"), listas.map { it.propiedadId })
        assertEquals(50f, GestorCuadrillas.trabajo("auditorio")!!.restante, 0.01f)
    }

    @Test
    fun `con saldo insuficiente no se encarga nada`() {
        GameState.dinero = 100L
        val resultado = GestorCuadrillas.encargar(cafeteria)
        assertEquals(cafeteria.precio - 100L, (resultado as ResultadoEncargo.SaldoInsuficiente).faltante)
        assertEquals(100L, GameState.dinero)
        assertNull(GestorCuadrillas.trabajo("cafeteria"))
    }

    @Test
    fun `no se encarga dos veces el mismo edificio`() {
        GestorCuadrillas.encargar(cafeteria)
        val saldo = GameState.dinero
        assertEquals(ResultadoEncargo.YaEncargado, GestorCuadrillas.encargar(cafeteria))
        assertEquals(saldo, GameState.dinero)
    }

    @Test
    fun `la cola tiene un limite y no cobra cuando esta llena`() {
        val ids = PropiedadRepository.propiedades.values.toList()
        ids.take(1 + GestorCuadrillas.MAXIMO_EN_COLA).forEach { GestorCuadrillas.encargar(it) }
        val saldo = GameState.dinero
        assertEquals(ResultadoEncargo.ColaLlena, GestorCuadrillas.encargar(ids[1 + GestorCuadrillas.MAXIMO_EN_COLA]))
        assertEquals(saldo, GameState.dinero)
    }

    @Test
    fun `terminar ya cuesta menos conforme avanza la obra`() {
        GestorCuadrillas.encargar(cafeteria)
        assertEquals(75_000L, GestorCuadrillas.costoTerminarYa("cafeteria"))
        GestorCuadrillas.avanzar(15f)
        assertEquals(37_500L, GestorCuadrillas.costoTerminarYa("cafeteria"))
        val saldo = GameState.dinero
        assertTrue(GestorCuadrillas.terminarYa("cafeteria"))
        assertEquals(saldo - 37_500L, GameState.dinero)
        assertTrue(cafeteria.comprada)
        assertEquals(1, GestorCuadrillas.consumirTerminadas().size)
        assertTrue(GestorCuadrillas.consumirTerminadas().isEmpty())
    }

    @Test
    fun `no se puede terminar ya sin saldo`() {
        GestorCuadrillas.encargar(cafeteria)
        GameState.dinero = 0L
        assertFalse(GestorCuadrillas.terminarYa("cafeteria"))
        assertTrue(GestorCuadrillas.estaActivo("cafeteria"))
    }

    @Test
    fun `cancelar devuelve la mitad si ya habia empezado y todo si estaba en cola`() {
        GestorCuadrillas.encargar(cafeteria)
        GestorCuadrillas.encargar(escom)
        val saldo = GameState.dinero
        assertEquals(escom.precio, GestorCuadrillas.cancelar("escom_hitbox"))
        assertEquals(cafeteria.precio / 2, GestorCuadrillas.cancelar("cafeteria"))
        assertEquals(saldo + escom.precio + cafeteria.precio / 2, GameState.dinero)
        assertFalse(cafeteria.comprada)
        assertEquals(0, GestorCuadrillas.ocupadas)
    }

    @Test
    fun `se puede adelantar una obra en la cola`() {
        GestorCuadrillas.encargar(cafeteria)
        GestorCuadrillas.encargar(escom)
        GestorCuadrillas.encargar(auditorio)
        assertTrue(GestorCuadrillas.adelantar("auditorio"))
        assertEquals(1, GestorCuadrillas.posicionEnCola("auditorio"))
        assertFalse(GestorCuadrillas.adelantar("auditorio"))
    }

    @Test
    fun `contratar una cuadrilla arranca la obra que esperaba`() {
        GestorCuadrillas.encargar(cafeteria)
        GestorCuadrillas.encargar(escom)
        assertTrue(GestorCuadrillas.contratar())
        assertEquals(2, GestorCuadrillas.ocupadas)
        assertTrue(GestorCuadrillas.contratar())
        assertNull(GestorCuadrillas.costoContratar())
        assertFalse(GestorCuadrillas.contratar())
    }

    @Test
    fun `guardar y restaurar conserva cuadrillas, obras y cola`() {
        GestorCuadrillas.contratar()
        GestorCuadrillas.encargar(cafeteria)
        GestorCuadrillas.encargar(escom)
        GestorCuadrillas.encargar(auditorio)
        GestorCuadrillas.avanzar(10f)
        val texto = GestorCuadrillas.exportar()
        GestorCuadrillas.reiniciar()
        GestorCuadrillas.restaurar(texto)
        assertEquals(2, GestorCuadrillas.cuadrillas)
        assertEquals(20f, GestorCuadrillas.trabajo("cafeteria")!!.restante, 0.01f)
        assertEquals(1, GestorCuadrillas.posicionEnCola("auditorio"))
        assertEquals(texto, GestorCuadrillas.exportar())
    }

    @Test
    fun `una partida anterior o danada se restaura sin obras`() {
        GestorCuadrillas.restaurar("")
        assertEquals(1, GestorCuadrillas.cuadrillas)
        GestorCuadrillas.restaurar("9|noexiste:1:5:30.0:30.0,cafeteria:7:5:30.0:30.0,basura|")
        assertEquals(GestorCuadrillas.MAXIMO_CUADRILLAS, GestorCuadrillas.cuadrillas)
        assertEquals(0, GestorCuadrillas.ocupadas)
    }

    @Test
    fun `reiniciar el progreso tambien borra las obras`() {
        GestorCuadrillas.encargar(cafeteria)
        PropiedadRepository.resetProgress()
        assertNull(GestorCuadrillas.trabajo("cafeteria"))
    }

    @Test
    fun `en una obra larga cada bloque espera su turno y la barra sigue el tiempo real`() {
        val obra = ObraEnCurso("cafeteria", listOf(1, 2, 3, 4), esMejora = false)
        obra.sincronizar(60f, 240f)
        assertEquals(0.25f, obra.progreso, 0.001f)
        assertEquals(180f, obra.restante!!, 0.001f)
        assertEquals(0, obra.colocados)
        obra.sincronizar(120f, 240f)
        assertEquals(1, obra.colocados)
        assertFalse(obra.colocacionCompleta)
        obra.avanzar(100f)
        assertFalse("La animación no se adelanta a las cuadrillas", obra.colocacionCompleta)
        assertEquals(100f, obra.reloj, 0f)
    }

    @Test
    fun `al finalizar la animacion coloca lo que falta y termina`() {
        val obra = ObraEnCurso("cafeteria", listOf(1, 2, 3, 4), esMejora = false)
        obra.sincronizar(10f, 240f)
        assertTrue(obra.esperando)
        obra.finalizar()
        repeat(200) { obra.avanzar(0.05f) }
        assertTrue(obra.terminada)
        assertEquals(1f, obra.progreso, 0f)
    }

    @Test
    fun `en una mejora larga la grua avanza sin pausas`() {
        val obra = ObraEnCurso("cafeteria", listOf(1, 2, 3, 4), esMejora = true, remodela = true)
        var anterior = -1f
        for (decimas in 20..2390 step 5) {
            obra.sincronizar(decimas / 10f, 240f)
            val posicion = obra.indiceActual + obra.avanceBloque
            assertTrue("Se detuvo en ${decimas / 10f} s", posicion > anterior)
            assertFalse(obra.esperando)
            anterior = posicion
        }
    }

    @Test
    fun `sin conocimiento suficiente no se encarga ni se cobra`() {
        ProgresoAdministrador.reset()
        val cafeteria = PropiedadRepository.getPropiedad("cafeteria")!!
        cafeteria.comprada = true
        cafeteria.nivel = 1
        val saldo = GameState.dinero

        val resultado = GestorCuadrillas.encargar(cafeteria)

        assertTrue(resultado is ResultadoEncargo.ConocimientoInsuficiente)
        assertEquals(saldo, GameState.dinero)
        assertNull(GestorCuadrillas.trabajo("cafeteria"))
    }
}
