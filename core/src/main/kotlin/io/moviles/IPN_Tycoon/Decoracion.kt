package io.moviles.IPN_Tycoon

enum class CategoriaDecoracion(val etiqueta: String) {
    IDENTIDAD_IPN("Identidad Politécnica"),
    DEPORTES("Deporte y Recreación"),
    SERVICIOS("Servicios e Infraestructura"),
    AREAS_COMUNES("Áreas Verdes y Convivencia")
}

/**
 * Representa una decoración opcional del campus con ubicación fija en el mapa isométrico.
 *
 * La ubicación vive en el mapa de Tiled, no aquí: `Logica_Decoraciones` trae el área táctil
 * (un rectángulo con el nombre del id) y `Puntos_Decoraciones` el anclaje inferior del dibujo
 * con `renderW` y `renderH`. Los árboles y objetos que la decoración tapa llevan la propiedad
 * `decoracionId` y dejan de dibujarse cuando se instala.
 *
 * Ordenadas progresivamente desde la más accesible ($500,000) hasta la más emblemática
 * ($30,000,000), incrementando el porcentaje de popularidad (más aspirantes e ingresos)
 * y el bienestar estudiantil para prevenir huelgas y paros.
 */
data class Decoracion(
    val id: String,
    val nombre: String,
    val categoria: CategoriaDecoracion,
    val precio: Long,
    val descripcion: String,
    val zonaReferencia: String,
    /** Porcentaje adicional de aspirantes e ingresos que aporta al campus (ej. 16 = +16 %). */
    val bonoPopularidadPct: Int,
    /** Puntos de bienestar que suma al índice de felicidad estudiantil. */
    val puntosFelicidad: Int,
    /** Nombre base del archivo PNG dentro de `assets/Mapa/Decoraciones/`. */
    val textureName: String,
    var comprada: Boolean = false
)

object DecoracionRepository {

    /** Catálogo ordenado de menor a mayor inversión ($500K -> $30M). */
    val decoraciones: Map<String, Decoracion> = linkedMapOf(
        "establo_burritos" to Decoracion(
            id                 = "establo_burritos",
            nombre             = "Establo de Burritos Blancos",
            categoria          = CategoriaDecoracion.IDENTIDAD_IPN,
            precio             = 500_000L,
            descripcion        = "Hogar de la mascota oficial del Politécnico; punto favorito de visita estudiantil.",
            zonaReferencia     = "Entre Bioquímica y Matemáticas",
            bonoPopularidadPct = 5,
            puntosFelicidad    = 14,
            textureName        = "establo_burritos"
        ),
        "banderas_ipn" to Decoracion(
            id                 = "banderas_ipn",
            nombre             = "Plaza de Banderas Politécnicas",
            categoria          = CategoriaDecoracion.IDENTIDAD_IPN,
            precio             = 1_200_000L,
            descripcion        = "Astas con banderas del IPN, ESCOM, Turismo, Biológicas y Arquitectura.",
            zonaReferencia     = "Entre Medicina y el Consultorio",
            bonoPopularidadPct = 6,
            puntosFelicidad    = 15,
            textureName        = "banderas_ipn"
        ),
        "jardin_guinda" to Decoracion(
            id                 = "jardin_guinda",
            nombre             = "Jardín y Mesas El Queso",
            categoria          = CategoriaDecoracion.AREAS_COMUNES,
            precio             = 2_500_000L,
            descripcion        = "Andadores arbolados, sombrillas y bancas de convivencia entre clases.",
            zonaReferencia     = "Entre Bioquímica y Arte, Diseño y Deporte",
            bonoPopularidadPct = 7,
            puntosFelicidad    = 16,
            textureName        = "jardin_guinda"
        ),
        "gimnasio_aire_libre" to Decoracion(
            id                 = "gimnasio_aire_libre",
            nombre             = "Parque de Calistenia IPN",
            categoria          = CategoriaDecoracion.DEPORTES,
            precio             = 4_800_000L,
            descripcion        = "Barras deportivas, aparatos al aire libre y circuito recreativo estudiantil.",
            zonaReferencia     = "Junto a la Escuela de Gastronomía",
            bonoPopularidadPct = 8,
            puntosFelicidad    = 18,
            textureName        = "gimnasio_aire_libre"
        ),
        "estacionamiento_ipn" to Decoracion(
            id                 = "estacionamiento_ipn",
            nombre             = "Estacionamiento y Ciclopuerto",
            categoria          = CategoriaDecoracion.SERVICIOS,
            precio             = 8_500_000L,
            descripcion        = "Cajones vehiculares, caseta de acceso y ciclopuerto seguro para la comunidad.",
            zonaReferencia     = "Entre el Consultorio y Computación",
            bonoPopularidadPct = 9,
            puntosFelicidad    = 20,
            textureName        = "estacionamiento_ipn"
        ),
        "monumento_escudo_ipn" to Decoracion(
            id                 = "monumento_escudo_ipn",
            nombre             = "Fuente del Engrane Politécnico",
            categoria          = CategoriaDecoracion.AREAS_COMUNES,
            precio             = 14_000_000L,
            descripcion        = "Fuente monumental con escultura del engrane y lema La Técnica al Servicio de la Patria.",
            zonaReferencia     = "Junto a Mac and Cheese",
            bonoPopularidadPct = 11,
            puntosFelicidad    = 22,
            textureName        = "monumento_escudo_ipn"
        ),
        "cancha_futbol" to Decoracion(
            id                 = "cancha_futbol",
            nombre             = "Campo de Fútbol Burros Blancos",
            categoria          = CategoriaDecoracion.DEPORTES,
            precio             = 21_000_000L,
            descripcion        = "Cancha empastada con gradas guindas e iluminación para torneos interpolitécnicos.",
            zonaReferencia     = "Junto a la Cafetería",
            bonoPopularidadPct = 13,
            puntosFelicidad    = 25,
            textureName        = "cancha_futbol"
        ),
        "estatua_cardenas" to Decoracion(
            id                 = "estatua_cardenas",
            nombre             = "Estatua de Lázaro Cárdenas",
            categoria          = CategoriaDecoracion.IDENTIDAD_IPN,
            precio             = 30_000_000L,
            descripcion        = "Gran monumento al fundador del IPN en la explanada sur; máxima insignia de prestigio.",
            zonaReferencia     = "Junto a la fuente y Arquitectura",
            bonoPopularidadPct = 16,
            puntosFelicidad    = 30,
            textureName        = "estatua_cardenas"
        )
    )

    fun getDecoracion(id: String): Decoracion? =
        decoraciones[id] ?: decoraciones.values.find { it.id.equals(id, ignoreCase = true) }

    fun compradas(): List<Decoracion> =
        decoraciones.values.filter { it.comprada }

    fun cantidadCompradas(): Int =
        decoraciones.values.count { it.comprada }

    fun resetProgress() {
        decoraciones.values.forEach { it.comprada = false }
    }

    /** Serializa los IDs comprados separados por coma (ej. `"establo_burritos,cancha_futbol"`). */
    fun serializar(): String =
        decoraciones.values
            .filter { it.comprada }
            .joinToString(",") { it.id }

    /** Restaura las decoraciones compradas desde la cadena guardada en Room. */
    fun deserializar(raw: String) {
        resetProgress()
        if (raw.isBlank()) return
        raw.split(",").forEach { token ->
            val id = token.trim()
            if (id.isNotEmpty()) {
                getDecoracion(id)?.comprada = true
            }
        }
    }
}
