package io.moviles.IPN_Tycoon.rival

/** Una accion del rival y el ciclo en que ocurrio. */
data class RegistroRival(val ciclo: Int, val texto: String)

/**
 * Ultimas acciones del Instituto Rival para la ventana "Inteligencia del rival".
 * Guarda como maximo [capacidad] registros; al llenarse descarta el mas antiguo.
 * Vive solo en memoria: al cargar una partida empieza vacia.
 */
class BitacoraRival(val capacidad: Int = CAPACIDAD) {

    private val registros = ArrayDeque<RegistroRival>()

    fun registrar(ciclo: Int, texto: String) {
        registros.addLast(RegistroRival(ciclo, texto))
        while (registros.size > capacidad) registros.removeFirst()
    }

    /** Registros del mas reciente al mas antiguo. */
    fun ultimas(): List<RegistroRival> = registros.reversed()

    fun limpiar() = registros.clear()

    companion object {
        const val CAPACIDAD = 5
    }
}

/** Nombre del estado para mostrarlo al jugador. */
fun RivalEstado.nombre(): String = when (this) {
    RivalEstado.EXPANDIR -> "Expandir"
    RivalEstado.AHORRAR  -> "Ahorrar"
    RivalEstado.COMPETIR -> "Competir"
}

/** Texto corto de la accion para la bitacora. */
fun RivalAccion.descripcion(): String = when (this) {
    is RivalAccion.Compra       -> "Compró $nombre por \$${formatoDinero(precio)}"
    is RivalAccion.Mejora       -> "Mejoró $nombre a nivel $nivel por \$${formatoDinero(costo)}"
    is RivalAccion.CambioEstado -> "Cambió de ${de.nombre()} a ${a.nombre()}"
}

/** Mismo formato abreviado que la ventana de estadísticas (150K, 1.2M). */
fun formatoDinero(v: Long): String = when {
    v >= 1_000_000L -> "${"%.1f".format(v / 1_000_000.0)}M"
    v >= 1_000L     -> "${"%.0f".format(v / 1_000.0)}K"
    else            -> v.toString()
}
