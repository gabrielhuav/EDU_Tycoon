package io.moviles.IPN_Tycoon

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

/**
 * Comprueba que assets/ trae las imágenes que Propiedad promete para cada nivel.
 * Android distingue mayúsculas y minúsculas, así que un nombre mal escrito solo
 * fallaría en el teléfono.
 */
class AssetsEdificiosTest {

    // Gradle corre las pruebas de :core con el directorio core/ como actual.
    private val edificios = listOf(File("../assets/Mapa/Edificios"), File("assets/Mapa/Edificios"))
        .first { it.isDirectory }
    private val archivos: Set<String> = edificios.list()!!.toSet()

    /** Misma normalización que GameScreen.clavePNG: sin acentos, minúsculas y solo letras y números. */
    private fun clave(nombre: String) = Normalizer.normalize(nombre, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase().replace(Regex("[^a-z0-9]"), "")

    @Test
    fun `cada edificio tiene fachada para cada nivel`() {
        val claves = archivos.filter { it.endsWith(".png") }.map { clave(it.removeSuffix(".png")) }.toSet()
        val faltan = PropiedadRepository.propiedades.values.flatMap { p ->
            val prefijo = p.texturePrefix ?: return@flatMap emptyList()
            (1..p.mejoraMax).map { "${prefijo}lvl$it" }.filter { clave(it) !in claves }
        }
        assertTrue("Fachadas que faltan en assets/Mapa/Edificios: $faltan", faltan.isEmpty())
    }

    @Test
    fun `cada edificio con interior tiene el PNG exacto de cada nivel`() {
        val faltan = PropiedadRepository.propiedades.values.flatMap { p ->
            val prefijo = p.interiorTexturePrefix ?: return@flatMap emptyList()
            (1..p.mejoraMax).map { InteriorAssets.ruta(prefijo, it).substringAfterLast('/') }
                .filter { it !in archivos }
        }
        assertTrue("Interiores que faltan (con mayúsculas exactas): $faltan", faltan.isEmpty())
    }
}
