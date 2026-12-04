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
    /** Coordenadas del rectángulo clicable en espacio Tiled (origen superior-izquierdo). */
    val hitboxTmxX: Float,
    val hitboxTmxY: Float,
    val hitboxW: Float,
    val hitboxH: Float,
    /** Punto de anclaje inferior del diamante en espacio Tiled (`Puntos_Decoraciones`). */
    val originTmxX: Float,
    val originTmxY: Float,
    /** Dimensiones de renderizado en unidades del mundo isométrico. */
    val renderW: Float = 2400f,
    val renderH: Float = 1350f,
    var comprada: Boolean = false
)

object DecoracionRepository {

    const val MAP_PIXEL_HEIGHT = 16000f

    /** Catálogo ordenado de menor a mayor inversión ($500K -> $30M). */
    val decoraciones: Map<String, Decoracion> = linkedMapOf(
        "establo_burritos" to Decoracion(
            id                 = "establo_burritos",
            nombre             = "Establo de Burritos Blancos",
            categoria          = CategoriaDecoracion.IDENTIDAD_IPN,
            precio             = 500_000L,
            descripcion        = "Hogar de la mascota oficial del Politécnico; punto favorito de visita estudiantil.",
            zonaReferencia     = "Pradera Norte (ESCOM / Cafetería)",
            bonoPopularidadPct = 5,
            puntosFelicidad    = 14,
            textureName        = "establo_burritos",
            hitboxTmxX         = 3456f,
            hitboxTmxY         = 1088f,
            hitboxW            = 1344f,
            hitboxH            = 1344f,
            originTmxX         = 4800f,
            originTmxY         = 2432f,
            renderW            = 2450f,
            renderH            = 1360f
        ),
        "banderas_ipn" to Decoracion(
            id                 = "banderas_ipn",
            nombre             = "Plaza de Banderas Politécnicas",
            categoria          = CategoriaDecoracion.IDENTIDAD_IPN,
            precio             = 1_200_000L,
            descripcion        = "Astas con banderas del IPN, ESCOM, Turismo, Biológicas y Arquitectura.",
            zonaReferencia     = "Acceso Norte (Arquitectura)",
            bonoPopularidadPct = 6,
            puntosFelicidad    = 15,
            textureName        = "banderas_ipn",
            hitboxTmxX         = 9120f,
            hitboxTmxY         = 1088f,
            hitboxW            = 1344f,
            hitboxH            = 1344f,
            originTmxX         = 10464f,
            originTmxY         = 2432f,
            renderW            = 2350f,
            renderH            = 1300f
        ),
        "jardin_guinda" to Decoracion(
            id                 = "jardin_guinda",
            nombre             = "Jardín y Mesas El Queso",
            categoria          = CategoriaDecoracion.AREAS_COMUNES,
            precio             = 2_500_000L,
            descripcion        = "Andadores arbolados, sombrillas y bancas de convivencia entre clases.",
            zonaReferencia     = "Costado Cultural (Auditorio Alejo Peralta)",
            bonoPopularidadPct = 7,
            puntosFelicidad    = 16,
            textureName        = "jardin_guinda",
            hitboxTmxX         = 5056f,
            hitboxTmxY         = 13920f,
            hitboxW            = 1344f,
            hitboxH            = 1344f,
            originTmxX         = 6400f,
            originTmxY         = 15264f,
            renderW            = 2450f,
            renderH            = 1360f
        ),
        "gimnasio_aire_libre" to Decoracion(
            id                 = "gimnasio_aire_libre",
            nombre             = "Parque de Calistenia IPN",
            categoria          = CategoriaDecoracion.DEPORTES,
            precio             = 4_800_000L,
            descripcion        = "Barras deportivas, aparatos al aire libre y circuito recreativo estudiantil.",
            zonaReferencia     = "Zona Este (Matemáticas)",
            bonoPopularidadPct = 8,
            puntosFelicidad    = 18,
            textureName        = "gimnasio_aire_libre",
            hitboxTmxX         = 11776f,
            hitboxTmxY         = 6784f,
            hitboxW            = 1344f,
            hitboxH            = 1344f,
            originTmxX         = 13120f,
            originTmxY         = 8128f,
            renderW            = 2450f,
            renderH            = 1360f
        ),
        "estacionamiento_ipn" to Decoracion(
            id                 = "estacionamiento_ipn",
            nombre             = "Estacionamiento y Ciclopuerto",
            categoria          = CategoriaDecoracion.SERVICIOS,
            precio             = 8_500_000L,
            descripcion        = "Cajones vehiculares, caseta de acceso y ciclopuerto seguro para la comunidad.",
            zonaReferencia     = "Zona Noreste (Arquitectura / Mac & Cheese)",
            bonoPopularidadPct = 9,
            puntosFelicidad    = 20,
            textureName        = "estacionamiento_ipn",
            hitboxTmxX         = 13600f,
            hitboxTmxY         = 896f,
            hitboxW            = 1472f,
            hitboxH            = 1472f,
            originTmxX         = 15072f,
            originTmxY         = 2368f,
            renderW            = 2650f,
            renderH            = 1460f
        ),
        "monumento_escudo_ipn" to Decoracion(
            id                 = "monumento_escudo_ipn",
            nombre             = "Fuente del Engrane Politécnico",
            categoria          = CategoriaDecoracion.AREAS_COMUNES,
            precio             = 14_000_000L,
            descripcion        = "Fuente monumental con escultura del engrane y lema La Técnica al Servicio de la Patria.",
            zonaReferencia     = "Glorieta Noreste (Av. Politécnico)",
            bonoPopularidadPct = 11,
            puntosFelicidad    = 22,
            textureName        = "monumento_escudo_ipn",
            hitboxTmxX         = 11648f,
            hitboxTmxY         = 1920f,
            hitboxW            = 1344f,
            hitboxH            = 1344f,
            originTmxX         = 12992f,
            originTmxY         = 3264f,
            renderW            = 2450f,
            renderH            = 1360f
        ),
        "cancha_futbol" to Decoracion(
            id                 = "cancha_futbol",
            nombre             = "Campo de Fútbol Burros Blancos",
            categoria          = CategoriaDecoracion.DEPORTES,
            precio             = 21_000_000L,
            descripcion        = "Cancha empastada con gradas guindas e iluminación para torneos interpolitécnicos.",
            zonaReferencia     = "Complejo Deportivo Este (Edificio 2)",
            bonoPopularidadPct = 13,
            puntosFelicidad    = 25,
            textureName        = "cancha_futbol",
            hitboxTmxX         = 13696f,
            hitboxTmxY         = 3776f,
            hitboxW            = 1600f,
            hitboxH            = 1600f,
            originTmxX         = 15296f,
            originTmxY         = 5376f,
            renderW            = 3100f,
            renderH            = 1700f
        ),
        "estatua_cardenas" to Decoracion(
            id                 = "estatua_cardenas",
            nombre             = "Estatua de Lázaro Cárdenas",
            categoria          = CategoriaDecoracion.IDENTIDAD_IPN,
            precio             = 30_000_000L,
            descripcion        = "Gran monumento al fundador del IPN en la explanada sur; máxima insignia de prestigio.",
            zonaReferencia     = "Explanada Sur (Dirección / Turismo)",
            bonoPopularidadPct = 16,
            puntosFelicidad    = 30,
            textureName        = "estatua_cardenas",
            hitboxTmxX         = 7936f,
            hitboxTmxY         = 13184f,
            hitboxW            = 1408f,
            hitboxH            = 1408f,
            originTmxX         = 9344f,
            originTmxY         = 14592f,
            renderW            = 2550f,
            renderH            = 1420f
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
