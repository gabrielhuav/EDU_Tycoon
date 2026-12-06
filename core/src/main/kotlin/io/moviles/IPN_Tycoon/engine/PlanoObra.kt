package io.moviles.IPN_Tycoon.engine

/** Punto en pixeles de diseño (ver [PlanosDeObra]). */
data class Punto(val x: Float, val y: Float)

/** Dónde se para cada trabajador alrededor del edificio. */
data class Cuadrilla(
    val carpintero: Punto,
    val ingeniera: Punto,
    val capataz: Punto,
    val cargadorDesde: Punto,
    val cargadorHasta: Punto
)

/**
 * Un cuerpo del edificio.
 *
 * @param contorno Polígono que lo encierra (x, y, x, y...).
 * @param base     Línea donde toca el suelo, de izquierda a derecha (x, y, x, y...).
 * @param cortes   Alturas sobre la base donde se separa en bloques, de menor a mayor.
 */
class ParteObra(val contorno: FloatArray, val base: FloatArray, val cortes: FloatArray) {

    val numBloques: Int get() = cortes.size + 1

    val minX: Float get() = (contorno.indices step 2).minOf { contorno[it] }
    val maxX: Float get() = (contorno.indices step 2).maxOf { contorno[it] }
    val minY: Float get() = (contorno.indices step 2).minOf { contorno[it + 1] }

    /** Y de la base en la columna [x]. */
    fun baseEn(x: Float): Float {
        if (x <= base[0]) return base[1]
        var i = 2
        while (i < base.size) {
            if (x <= base[i]) {
                val ancho = (base[i] - base[i - 2]).coerceAtLeast(1f)
                return base[i - 1] + (base[i + 1] - base[i - 1]) * (x - base[i - 2]) / ancho
            }
            i += 2
        }
        return base[base.size - 1]
    }

    /** Piso (0 = planta baja) al que pertenece el punto. */
    fun pisoEn(x: Float, y: Float): Int {
        val altura = baseEn(x) - y
        return cortes.count { altura >= it }
    }
}

/** Medidas de la grúa, calculadas a partir del tamaño del edificio (pixeles de diseño). */
data class MedidasGrua(val x: Float, val y: Float, val alturaPluma: Float, val largo: Float) {
    /** Y de la pluma sobre la columna [px]; sube hacia la izquierda. */
    fun plumaEn(px: Float): Float = alturaPluma - PENDIENTE * (x - px)

    companion object {
        const val PENDIENTE = 0.2f
    }
}

/**
 * Cómo se arma un edificio por bloques. Los bloques se numeran desde 1, en el orden en que se colocan:
 * parte por parte y, dentro de cada parte, de abajo hacia arriba. El 0 es el terreno.
 */
class PlanoObra(
    val origenU: Float,
    val origenV: Float,
    val pasoU: Float,
    val pasoV: Float,
    val altoPersona: Float,
    /** Alto de la parte visible del dibujo, en pixeles de diseño. */
    val altoDiseno: Float,
    val cuadrilla: Cuadrilla,
    val partes: List<ParteObra>
) {
    val numBloques: Int = partes.sumOf { it.numBloques }

    /** Bloques que bajan en una mejora: la sección superior de cada parte. */
    val bloquesDeMejora: List<Int> = partes.runningFold(0) { total, parte -> total + parte.numBloques }.drop(1)

    val grua: MedidasGrua = run {
        val derecha = partes.maxBy { it.maxX }
        val x = (derecha.maxX + 70f).coerceAtMost(985f)
        val y = derecha.baseEn(derecha.maxX) + 25f
        val alturaPluma = partes.minOf { it.minY } - 130f
        MedidasGrua(x, y, alturaPluma, x - partes.minOf { it.minX } + 40f)
    }

    /** Parte a la que pertenece el bloque (numerado desde 1). */
    fun parteDe(bloque: Int): ParteObra {
        require(bloque in 1..numBloques) { "Bloque fuera de rango: $bloque" }
        var acumulado = 0
        return partes.first { acumulado += it.numBloques; bloque <= acumulado }
    }

    /**
     * Etiqueta cada pixel de un dibujo de [ancho] x [alto] con su número de bloque (0 = terreno).
     * Si dos partes se enciman, gana la primera de la lista.
     */
    fun mapaDeBloques(ancho: Int, alto: Int): ByteArray {
        val mapa = ByteArray(ancho * alto)
        var primero = numBloques
        for (parte in partes.asReversed()) {
            primero -= parte.numBloques
            val puntos = parte.contorno.size / 2
            val xs = FloatArray(puntos) { (origenU + parte.contorno[it * 2] * pasoU) * ancho }
            val ys = FloatArray(puntos) { (origenV + parte.contorno[it * 2 + 1] * pasoV) * alto }
            val cruces = FloatArray(puntos)
            val filaInicial = ys.min().toInt().coerceIn(0, alto)
            val filaFinal = (ys.max().toInt() + 1).coerceIn(0, alto)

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
                val y = (centro / alto - origenV) / pasoV
                var c = 0
                while (c + 1 < n) {
                    val desde = (cruces[c] + 0.5f).toInt().coerceIn(0, ancho)
                    val hasta = (cruces[c + 1] + 0.5f).toInt().coerceIn(0, ancho)
                    for (columna in desde until hasta) {
                        val x = ((columna + 0.5f) / ancho - origenU) / pasoU
                        mapa[fila * ancho + columna] = (primero + parte.pisoEn(x, y) + 1).toByte()
                    }
                    c += 2
                }
            }
        }
        return mapa
    }
}
