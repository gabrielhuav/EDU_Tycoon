package io.moviles.IPN_Tycoon.map

import kotlin.math.floor

/**
 * Índice espacial basado en rejilla de chunks 2D (puro Kotlin, sin libGDX).
 * Permite consultar tiles de calles y vegetación visibles en O(chunks visibles)
 * sin asignaciones de memoria por frame.
 */
class CampusSpatialIndex<T>(
    val chunkSize: Float = 2048f
) {
    private val chunks = HashMap<Long, MutableList<T>>()

    private fun chunkKey(cx: Int, cy: Int): Long =
        (cx.toLong() shl 32) or (cy.toLong() and 0xFFFFFFFFL)

    fun insert(worldX: Float, worldY: Float, item: T) {
        val cx = floor(worldX / chunkSize).toInt()
        val cy = floor(worldY / chunkSize).toInt()
        chunks.getOrPut(chunkKey(cx, cy)) { mutableListOf() }.add(item)
    }

    /** Ordena internamente cada chunk (ej. por textura o por Y para profundidad isométrica). */
    fun sortChunks(comparator: Comparator<T>) {
        for (list in chunks.values) {
            list.sortWith(comparator)
        }
    }

    /**
     * Itera sobre todos los elementos cuyos chunks intersectan el rectángulo visible
     * `[minX..maxX, minY..maxY]`.
     */
    inline fun forEachInBounds(
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
        action: (T) -> Unit
    ) {
        val startCx = floor(minX / chunkSize).toInt()
        val endCx = floor(maxX / chunkSize).toInt()
        val startCy = floor(minY / chunkSize).toInt()
        val endCy = floor(maxY / chunkSize).toInt()

        for (cy in startCy..endCy) {
            for (cx in startCx..endCx) {
                val list = getChunk(cx, cy) ?: continue
                for (i in list.indices) {
                    action(list[i])
                }
            }
        }
    }

    @PublishedApi
    internal fun getChunk(cx: Int, cy: Int): List<T>? = chunks[chunkKey(cx, cy)]

    fun totalItems(): Int = chunks.values.sumOf { it.size }

    fun chunkCount(): Int = chunks.size

    fun clear() = chunks.clear()

    companion object {
        /** Rectángulo simple eje-alineado para evitar solapar decoración con lotes de edificios. */
        data class WorldBox(val minX: Float, val minY: Float, val maxX: Float, val maxY: Float) {
            fun contains(x: Float, y: Float, pad: Float = 0f): Boolean =
                x >= minX - pad && x <= maxX + pad && y >= minY - pad && y <= maxY + pad
        }

        fun overlapsAnyBox(x: Float, y: Float, boxes: List<WorldBox>, pad: Float = 0f): Boolean {
            for (i in boxes.indices) {
                if (boxes[i].contains(x, y, pad)) return true
            }
            return false
        }
    }
}
