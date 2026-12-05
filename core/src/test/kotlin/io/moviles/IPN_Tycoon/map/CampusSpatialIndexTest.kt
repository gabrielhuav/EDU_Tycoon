package io.moviles.IPN_Tycoon.map

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusSpatialIndexTest {

    @Test
    fun `forEachInBounds retorna solo elementos de chunks visibles`() {
        val index = CampusSpatialIndex<String>(chunkSize = 1000f)
        index.insert(500f, 500f, "cerca")
        index.insert(1500f, 500f, "vecino")
        index.insert(9500f, 9500f, "lejano")

        val encontrados = mutableListOf<String>()
        index.forEachInBounds(0f, 0f, 999f, 999f) { encontrados.add(it) }

        assertEquals(listOf("cerca"), encontrados)
        assertEquals(3, index.totalItems())
    }

    @Test
    fun `overlapsAnyBox impide colocar vegetacion sobre lotes comprables`() {
        val lots = listOf(
            CampusSpatialIndex.Companion.WorldBox(1000f, 1000f, 3000f, 2500f)
        )

        assertTrue(CampusSpatialIndex.overlapsAnyBox(1500f, 1500f, lots, pad = 200f))
        assertTrue(CampusSpatialIndex.overlapsAnyBox(850f, 1500f, lots, pad = 200f))
        assertFalse(CampusSpatialIndex.overlapsAnyBox(4000f, 4000f, lots, pad = 200f))
    }
}
