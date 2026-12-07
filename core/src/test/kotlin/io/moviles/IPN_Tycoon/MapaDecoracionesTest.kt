package io.moviles.IPN_Tycoon

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Las decoraciones se ubican en el mapa de Tiled, no en el código. Estas pruebas leen el
 * TMX que carga el juego y comprueban que cada decoración del catálogo tiene su área táctil,
 * su anclaje de dibujo y su PNG, y que no se enciman entre sí.
 */
class MapaDecoracionesTest {

    // Gradle corre las pruebas de :core con el directorio core/ como actual.
    private val carpetaMapa = listOf(File("../assets/Mapa"), File("assets/Mapa")).first { it.isDirectory }

    private fun objetos(tmx: String, capa: String): List<Element> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(carpetaMapa, tmx))
        val grupos = doc.getElementsByTagName("objectgroup")
        for (i in 0 until grupos.length) {
            val g = grupos.item(i) as Element
            if (g.getAttribute("name") != capa) continue
            val lista = g.getElementsByTagName("object")
            return (0 until lista.length).map { lista.item(it) as Element }
        }
        return emptyList()
    }

    private fun propiedad(e: Element, nombre: String): String? {
        val props = e.getElementsByTagName("property")
        for (i in 0 until props.length) {
            val p = props.item(i) as Element
            if (p.getAttribute("name") == nombre) return p.getAttribute("value")
        }
        return null
    }

    private val runtime = "Mapa_Android_Optimizado.tmx"

    @Test
    fun `cada decoracion tiene area, anclaje y PNG en el mapa que carga el juego`() {
        val areas = objetos(runtime, "Logica_Decoraciones").associateBy { it.getAttribute("name") }
        val puntos = objetos(runtime, "Puntos_Decoraciones").associateBy { it.getAttribute("name") }
        for (deco in DecoracionRepository.decoraciones.values) {
            val area = areas[deco.id]
            assertNotNull("${deco.id} sin rectángulo en Logica_Decoraciones", area)
            assertTrue("${deco.id}: el área debe tener tamaño", area!!.getAttribute("width").toFloat() > 0f)
            val punto = puntos[deco.id]
            assertNotNull("${deco.id} sin punto en Puntos_Decoraciones", punto)
            assertTrue("${deco.id}: falta renderW", (propiedad(punto!!, "renderW")?.toFloat() ?: 0f) > 0f)
            assertTrue("${deco.id}: falta renderH", (propiedad(punto, "renderH")?.toFloat() ?: 0f) > 0f)
            assertTrue("Falta Mapa/Decoraciones/${deco.textureName}.png",
                File(carpetaMapa, "Decoraciones/${deco.textureName}.png").isFile)
        }
        assertEquals("Áreas sin decoración en el catálogo", DecoracionRepository.decoraciones.keys, areas.keys)
    }

    @Test
    fun `ningun par de decoraciones se enciman en el mapa`() {
        // Un rectángulo de Tiled en un mapa isométrico es el rombo que se ve en pantalla.
        val areas = objetos(runtime, "Logica_Decoraciones").map { e ->
            val x = e.getAttribute("x").toFloat()
            val y = e.getAttribute("y").toFloat()
            Triple(e.getAttribute("name"), floatArrayOf(x, y), floatArrayOf(x + e.getAttribute("width").toFloat(), y + e.getAttribute("height").toFloat()))
        }
        for (i in areas.indices) for (j in i + 1 until areas.size) {
            val (na, a0, a1) = areas[i]
            val (nb, b0, b1) = areas[j]
            val seCruzan = a0[0] < b1[0] && b0[0] < a1[0] && a0[1] < b1[1] && b0[1] < a1[1]
            assertTrue("$na y $nb se enciman", !seCruzan)
        }
    }

    @Test
    fun `lo que tapa cada decoracion apunta a una decoracion existente y no a un edificio comprable`() {
        val marcados = listOf("Logica_Clics", "Camino", "Edificios", "Arboles_arbustos").flatMap { objetos(runtime, it) }
            .filter { propiedad(it, "decoracionId") != null }
        assertTrue("Ninguna decoración oculta objetos del mapa", marcados.isNotEmpty())
        for (o in marcados) {
            for (id in propiedad(o, "decoracionId")!!.split(',')) {
                assertNotNull("Objeto ${o.getAttribute("id")} apunta a la decoración inexistente $id",
                    DecoracionRepository.getDecoracion(id.trim()))
            }
            assertEquals("El edificio comprable ${o.getAttribute("id")} no puede ocultarse", null, propiedad(o, "propiedadId"))
        }
    }

    @Test
    fun `el mapa del editor y el del juego traen las mismas decoraciones`() {
        fun resumen(tmx: String) = objetos(tmx, "Logica_Decoraciones")
            .map { listOf("name", "x", "y", "width", "height").joinToString("|") { a -> it.getAttribute(a) } }
            .sorted()
        assertEquals("Regenera el mapa con herramientas/generar_mapa_android.py",
            resumen("Mapa_General.tmx"), resumen(runtime))
    }
}
