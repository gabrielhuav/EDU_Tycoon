package io.moviles.IPN_Tycoon.engine

/**
 * Cómo se remodela un edificio al subir de nivel: en cada zona primero se retira
 * lo que había y después baja lo nuevo.
 *
 * @param zonas Polígonos (x, y, x, y...) sobre el dibujo en una imagen de 1000 x [alto].
 *              Si dos se enciman, gana el primero.
 */
class PlanoMejora(val alto: Float, val zonas: List<FloatArray>) {

    /** Etiqueta cada pixel de un dibujo de [ancho] x [altura] con su zona (0 = fuera de todas). */
    fun mapaDeZonas(ancho: Int, altura: Int): ByteArray {
        val mapa = ByteArray(ancho * altura)
        for (z in zonas.indices.reversed()) {
            val zona = zonas[z]
            val puntos = zona.size / 2
            val xs = FloatArray(puntos) { zona[it * 2] / ANCHO * ancho }
            val ys = FloatArray(puntos) { zona[it * 2 + 1] / alto * altura }
            val cruces = FloatArray(puntos)
            val filaInicial = ys.min().toInt().coerceIn(0, altura)
            val filaFinal = (ys.max().toInt() + 1).coerceIn(0, altura)
            for (fila in filaInicial until filaFinal) {
                val centro = fila + 0.5f
                var n = 0
                var j = puntos - 1
                for (i in 0 until puntos) {
                    if ((ys[i] > centro) != (ys[j] > centro)) {
                        cruces[n++] = xs[i] + (centro - ys[i]) / (ys[j] - ys[i]) * (xs[j] - xs[i])
                    }
                    j = i
                }
                cruces.sort(0, n)
                var c = 0
                while (c + 1 < n) {
                    val desde = (cruces[c] + 0.5f).toInt().coerceIn(0, ancho)
                    val hasta = (cruces[c + 1] + 0.5f).toInt().coerceIn(0, ancho)
                    for (columna in desde until hasta) mapa[fila * ancho + columna] = (z + 1).toByte()
                    c += 2
                }
            }
        }
        return mapa
    }

    private companion object {
        const val ANCHO = 1000f
    }
}
