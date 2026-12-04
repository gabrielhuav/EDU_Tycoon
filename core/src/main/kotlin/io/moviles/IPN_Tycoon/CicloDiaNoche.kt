package io.moviles.IPN_Tycoon

import com.badlogic.gdx.graphics.Color

/**
 * Luz del campus según la hora del día. Un día dura [CICLOS_POR_DIA] ciclos
 * escolares y la hora sale de los ciclos jugados más el avance del ciclo
 * actual, así que no hay que guardar nada: al cargar una partida la luz es
 * la misma. En pausa la hora se detiene junto con el ciclo.
 *
 * [tinte] multiplica los colores del mapa y los edificios; [noche] (0 a 1)
 * indica cuánto brillan los faroles.
 */
class CicloDiaNoche {

    enum class Fase(val nombre: String, val deNoche: Boolean) {
        AMANECER("Amanecer", false), DIA("Día", false), ATARDECER("Atardecer", false), NOCHE("Noche", true)
    }

    /** Hora del día de 0 (amanecer) a 1. */
    var hora = 0f
        private set
    val tinte = Color(Color.WHITE)
    var noche = 0f
        private set
    var fase = Fase.AMANECER
        private set

    fun actualizar(ciclosJugados: Int, progresoCiclo: Float) {
        hora = horaDe(ciclosJugados, progresoCiclo)
        interpolar(hora, tinte)
        noche = nocheEn(hora)
        fase = faseEn(hora)
    }

    companion object {
        const val CICLOS_POR_DIA = 4

        // (hora, r, g, b, noche): luz cálida al amanecer y atardecer, azul de noche.
        private val CLAVES = arrayOf(
            floatArrayOf(0.00f, 1.00f, 0.86f, 0.76f, 0.30f),
            floatArrayOf(0.10f, 1.00f, 1.00f, 1.00f, 0.00f),
            floatArrayOf(0.55f, 1.00f, 1.00f, 1.00f, 0.00f),
            floatArrayOf(0.67f, 1.00f, 0.80f, 0.62f, 0.25f),
            floatArrayOf(0.77f, 0.48f, 0.55f, 0.80f, 1.00f),
            floatArrayOf(0.93f, 0.48f, 0.55f, 0.80f, 1.00f),
            floatArrayOf(1.00f, 1.00f, 0.86f, 0.76f, 0.30f),
        )

        fun horaDe(ciclosJugados: Int, progresoCiclo: Float): Float {
            val ciclo = ((ciclosJugados % CICLOS_POR_DIA) + CICLOS_POR_DIA) % CICLOS_POR_DIA
            return ((ciclo + progresoCiclo.coerceIn(0f, 1f)) / CICLOS_POR_DIA).coerceIn(0f, 1f)
        }

        fun faseEn(hora: Float): Fase = when {
            hora < 0.10f -> Fase.AMANECER
            hora < 0.60f -> Fase.DIA
            hora < 0.75f -> Fase.ATARDECER
            else -> Fase.NOCHE
        }

        fun nocheEn(hora: Float): Float = valor(hora, 4)

        fun interpolar(hora: Float, salida: Color): Color =
            salida.set(valor(hora, 1), valor(hora, 2), valor(hora, 3), 1f)

        private fun valor(hora: Float, i: Int): Float {
            for (k in 1 until CLAVES.size) {
                val a = CLAVES[k - 1]; val b = CLAVES[k]
                if (hora <= b[0]) {
                    val t = if (b[0] > a[0]) (hora - a[0]) / (b[0] - a[0]) else 0f
                    // Suavizado para que el cambio de luz no se note brusco
                    val s = t * t * (3f - 2f * t)
                    return a[i] + (b[i] - a[i]) * s
                }
            }
            return CLAVES.last()[i]
        }
    }
}
