package io.moviles.IPN_Tycoon

/**
 * Obras en curso: al comprar o mejorar un edificio, se muestra unos segundos
 * con andamios mientras "crece" de abajo hacia arriba, con una barra y los
 * segundos restantes encima.
 *
 * Es solo visual: la compra o mejora ya quedó aplicada (precio, nivel e
 * ingresos no cambian). El tiempo avanza con la velocidad del juego, así que
 * se detiene en pausa y va al doble en 2x.
 */
class ConstruccionAnimada(private val duracion: Float = DURACION) {

    class Obra(val propId: String, val nivelAnterior: Int) {
        var transcurrido = 0f
            internal set
    }

    private val obras = LinkedHashMap<String, Obra>()

    /** Inicia (o reinicia) la obra de [propId]; [nivelAnterior] = 0 si es una compra. */
    fun iniciar(propId: String, nivelAnterior: Int) {
        obras[propId] = Obra(propId, nivelAnterior)
    }

    /** Avanza las obras; devuelve las que terminaron en este paso. */
    fun actualizar(delta: Float): List<Obra> {
        if (obras.isEmpty() || delta <= 0f) return emptyList()
        val terminadas = mutableListOf<Obra>()
        val it = obras.values.iterator()
        while (it.hasNext()) {
            val obra = it.next()
            obra.transcurrido += delta
            if (obra.transcurrido >= duracion) {
                terminadas += obra
                it.remove()
            }
        }
        return terminadas
    }

    fun obra(propId: String): Obra? = obras[propId]

    /** Progreso de 0 a 1, o null si el edificio no está en obra. */
    fun progreso(propId: String): Float? = obras[propId]?.let { (it.transcurrido / duracion).coerceIn(0f, 1f) }

    /** Segundos que faltan, redondeados hacia arriba. */
    fun segundosRestantes(propId: String): Int =
        obras[propId]?.let { kotlin.math.ceil(duracion - it.transcurrido).toInt().coerceAtLeast(0) } ?: 0

    val enCurso: Collection<Obra> get() = obras.values

    fun limpiar() = obras.clear()

    companion object {
        const val DURACION = 4f
    }
}
