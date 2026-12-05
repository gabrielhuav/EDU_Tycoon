package io.moviles.IPN_Tycoon.map

import kotlin.math.abs
import kotlin.math.exp

/**
 * Controlador matemático puro de cámara 2D (sin dependencia de libGDX) para garantizar:
 * - Arrastre (pan) 1:1 instantáneo sin latencia por FPS.
 * - Inercia suave (fling) independiente de la tasa de fotogramas.
 * - Zoom con límites calibrados y anclaje sobre el punto focal del pellizco.
 * - Clamping estricto dentro del terreno verde ampliado para evitar fondo negro.
 */
class MapCameraController(
    initialX: Float = DEFAULT_CENTER_X,
    initialY: Float = DEFAULT_CENTER_Y,
    initialZoom: Float = DEFAULT_ZOOM,
    var worldMinX: Float = WORLD_MIN_X,
    var worldMaxX: Float = WORLD_MAX_X,
    var worldMinY: Float = WORLD_MIN_Y,
    var worldMaxY: Float = WORLD_MAX_Y
) {

    var x: Float = initialX
        private set
    var y: Float = initialY
        private set
    var zoom: Float = initialZoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        private set

    var viewportWidth: Float = 800f
    var viewportHeight: Float = 480f

    private var velocityX: Float = 0f
    private var velocityY: Float = 0f

    private var focusTargetX: Float? = null
    private var focusTargetY: Float? = null
    private var focusTargetZoom: Float? = null

    private var pinchStartZoom: Float = zoom

    /** Cancela inercia y animaciones de enfoque al iniciar un nuevo toque. */
    fun onTouchDown() {
        velocityX = 0f
        velocityY = 0f
        clearFocusAnimation()
    }

    /**
     * Arrastre directo 1:1 en espacio de pantalla -> mundo.
     * Escala por la relación real viewport/pantalla y zoom actual para que el mapa
     * siga exactamente al dedo sin sensación pesada ni dependiente de los FPS.
     */
    fun onPan(deltaX: Float, deltaY: Float, screenWidth: Int, screenHeight: Int) {
        if (screenWidth <= 0 || screenHeight <= 0) return
        clearFocusAnimation()
        velocityX = 0f
        velocityY = 0f

        val worldUnitsPerPixelX = (viewportWidth * zoom) / screenWidth.toFloat()
        val worldUnitsPerPixelY = (viewportHeight * zoom) / screenHeight.toFloat()

        x -= deltaX * worldUnitsPerPixelX
        y += deltaY * worldUnitsPerPixelY
        clampToBounds()
    }

    /** Registra velocidad de deslizamiento inercial al soltar el dedo tras arrastrar. */
    fun onFling(velocityScreenX: Float, velocityScreenY: Float, screenWidth: Int, screenHeight: Int) {
        if (screenWidth <= 0 || screenHeight <= 0) return
        clearFocusAnimation()

        val worldUnitsPerPixelX = (viewportWidth * zoom) / screenWidth.toFloat()
        val worldUnitsPerPixelY = (viewportHeight * zoom) / screenHeight.toFloat()

        velocityX = (-velocityScreenX * worldUnitsPerPixelX).coerceIn(-MAX_FLING_SPEED, MAX_FLING_SPEED)
        velocityY = (velocityScreenY * worldUnitsPerPixelY).coerceIn(-MAX_FLING_SPEED, MAX_FLING_SPEED)
    }

    /** Inicia o actualiza gesto de zoom por pellizco (pinch). */
    fun onZoom(initialDistance: Float, distance: Float) {
        if (distance <= 1f || initialDistance <= 1f) return
        clearFocusAnimation()
        val ratio = initialDistance / distance
        zoom = (pinchStartZoom * ratio).coerceIn(MIN_ZOOM, MAX_ZOOM)
        clampToBounds()
    }

    fun onPinchStop() {
        pinchStartZoom = zoom
    }

    /** Enfoca suavemente la cámara en un punto del campus (ej. durante el tutorial). */
    fun focusOn(targetX: Float, targetY: Float, targetZoom: Float? = null) {
        velocityX = 0f
        velocityY = 0f
        focusTargetX = targetX
        focusTargetY = targetY
        focusTargetZoom = targetZoom?.coerceIn(MIN_ZOOM, MAX_ZOOM)
    }

    /** Teletransporta inmediatamente la cámara a un punto válido del mapa. */
    fun snapTo(targetX: Float, targetY: Float, targetZoom: Float = zoom) {
        velocityX = 0f
        velocityY = 0f
        clearFocusAnimation()
        x = targetX
        y = targetY
        zoom = targetZoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        pinchStartZoom = zoom
        clampToBounds()
    }

    /**
     * Avanza la física de cámara (inercia y animaciones de enfoque) de manera
     * 100% independiente de los FPS mediante amortiguamiento exponencial con [delta].
     */
    fun update(delta: Float) {
        val dt = delta.coerceIn(0f, 0.1f)
        if (dt <= 0f) return

        // 1. Enfoque suave (tutorial)
        val fx = focusTargetX
        val fy = focusTargetY
        if (fx != null && fy != null) {
            val alpha = (1.0 - exp(-FOCUS_SPEED * dt.toDouble())).toFloat()
            x += (fx - x) * alpha
            y += (fy - y) * alpha
            focusTargetZoom?.let { fz ->
                zoom += (fz - zoom) * alpha
                pinchStartZoom = zoom
            }
            if (abs(fx - x) < 4f && abs(fy - y) < 4f &&
                (focusTargetZoom == null || abs(focusTargetZoom!! - zoom) < 0.02f)
            ) {
                x = fx
                y = fy
                focusTargetZoom?.let { zoom = it; pinchStartZoom = it }
                clearFocusAnimation()
            }
            clampToBounds()
            return
        }

        // 2. Inercia de deslizamiento (fling) con integral analítica exacta -> 0% variación por FPS
        if (abs(velocityX) > MIN_VELOCITY || abs(velocityY) > MIN_VELOCITY) {
            val damping = exp(-FLING_FRICTION * dt.toDouble()).toFloat()
            val displacementFactor = (1f - damping) / FLING_FRICTION
            x += velocityX * displacementFactor
            y += velocityY * displacementFactor
            velocityX *= damping
            velocityY *= damping
            clampToBounds()
        } else {
            velocityX = 0f
            velocityY = 0f
        }
    }

    fun clampToBounds() {
        val halfW = viewportWidth * zoom * 0.5f
        val halfH = viewportHeight * zoom * 0.5f

        val minAllowedX = worldMinX + halfW
        val maxAllowedX = worldMaxX - halfW
        x = if (minAllowedX <= maxAllowedX) {
            x.coerceIn(minAllowedX, maxAllowedX)
        } else {
            (worldMinX + worldMaxX) * 0.5f
        }

        val minAllowedY = worldMinY + halfH
        val maxAllowedY = worldMaxY - halfH
        y = if (minAllowedY <= maxAllowedY) {
            y.coerceIn(minAllowedY, maxAllowedY)
        } else {
            (worldMinY + worldMaxY) * 0.5f
        }
    }

    private fun clearFocusAnimation() {
        focusTargetX = null
        focusTargetY = null
        focusTargetZoom = null
    }

    companion object {
        // Centro inicial en el corazón del campus (zona ESCOM / Edificio1 / Cafetería)
        const val DEFAULT_CENTER_X = 15_320f
        const val DEFAULT_CENTER_Y = 4_200f
        const val DEFAULT_ZOOM = 4.2f

        const val MIN_ZOOM = 1.6f
        const val MAX_ZOOM = 8.5f

        // Área navegable holgada dentro del terreno verde expandido (sin alcanzar nunca vacío)
        const val WORLD_MIN_X = -1_500f
        const val WORLD_MAX_X = 31_500f
        const val WORLD_MIN_Y = -11_500f
        const val WORLD_MAX_Y = 12_500f

        private const val FLING_FRICTION = 6.5f
        private const val FOCUS_SPEED = 7.5f
        private const val MIN_VELOCITY = 12f
        private const val MAX_FLING_SPEED = 32_000f
    }
}
