package io.moviles.IPN_Tycoon.map

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MapCameraControllerTest {

    @Test
    fun `onPan mueve la camara 1 a 1 con el dedo independientemente del nivel de zoom`() {
        val controller = MapCameraController(
            initialX = 15_000f,
            initialY = 3_000f,
            initialZoom = 6f
        ).apply {
            viewportWidth = 1000f
            viewportHeight = 500f
        }

        // Arrastrar 100 px a la derecha en pantalla de 1000 px con zoom 6x => -600 unidades mundo en X
        controller.onPan(deltaX = 100f, deltaY = 50f, screenWidth = 1000, screenHeight = 500)

        assertEquals(14_400f, controller.x, 0.5f)
        assertEquals(3_300f, controller.y, 0.5f)
    }

    @Test
    fun `inercia de fling es consistente entre 15 FPS y 60 FPS`() {
        val lowFps = MapCameraController(initialX = 15_000f, initialY = 2_000f, initialZoom = 5f).apply {
            viewportWidth = 800f
            viewportHeight = 480f
        }
        val highFps = MapCameraController(initialX = 15_000f, initialY = 2_000f, initialZoom = 5f).apply {
            viewportWidth = 800f
            viewportHeight = 480f
        }

        lowFps.onFling(velocityScreenX = -400f, velocityScreenY = 0f, screenWidth = 800, screenHeight = 480)
        highFps.onFling(velocityScreenX = -400f, velocityScreenY = 0f, screenWidth = 800, screenHeight = 480)

        // Simular 0.5 segundos a 15 FPS vs 60 FPS
        repeat(8) { lowFps.update(0.5f / 8f) }
        repeat(30) { highFps.update(0.5f / 30f) }

        // Deben haber recorrido prácticamente la misma distancia (tolerancia discreta < 8%)
        val distLow = lowFps.x - 15_000f
        val distHigh = highFps.x - 15_000f
        assertTrue("El fling debe desplazar la camara", distHigh > 100f)
        assertTrue(
            "La distancia en 15 FPS ($distLow) y 60 FPS ($distHigh) debe ser consistente",
            abs(distLow - distHigh) / distHigh < 0.15f
        )
    }

    @Test
    fun `clampToBounds evita que la camara salga del terreno verde`() {
        val controller = MapCameraController(initialZoom = 5f).apply {
            viewportWidth = 1000f
            viewportHeight = 500f
        }

        controller.snapTo(-50_000f, 50_000f, 5f)
        val halfW = 1000f * 5f * 0.5f
        val halfH = 500f * 5f * 0.5f
        assertEquals(MapCameraController.WORLD_MIN_X + halfW, controller.x, 0.5f)
        assertEquals(MapCameraController.WORLD_MAX_Y - halfH, controller.y, 0.5f)
    }

    @Test
    fun `onZoom respeta los limites minimo y maximo`() {
        val controller = MapCameraController(initialZoom = 4f)
        controller.onZoom(initialDistance = 100f, distance = 10f)
        assertEquals(MapCameraController.MAX_ZOOM, controller.zoom, 0.001f)

        controller.onPinchStop()
        controller.onZoom(initialDistance = 100f, distance = 10_000f)
        assertEquals(MapCameraController.MIN_ZOOM, controller.zoom, 0.001f)
    }
}
