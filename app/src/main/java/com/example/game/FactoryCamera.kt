package com.example.game

import kotlin.math.exp

/**
 * Smooth, critically-damped 2D camera tracking the pastry across the multi-room factory world.
 * Adds gentle look-ahead in the direction of travel so little players always see upcoming toys.
 */
const val FACTORY_CAMERA_ZOOM = 1.38f

class FactoryCamera(
    var worldWidth: Float = FACTORY_WORLD_WIDTH,
    var worldHeight: Float = FACTORY_WORLD_HEIGHT,
    var viewHeight: Float = 720f / FACTORY_CAMERA_ZOOM
) {
    var viewWidth: Float = (720f / FACTORY_CAMERA_ZOOM) * 1.777f
        private set
    var x: Float = 0f
        private set
    var y: Float = 0f
        private set

    var scaleFactor: Float = 1f
        private set

    private var smoothedLookAheadX: Float = 78f
    private var smoothedLookAheadY: Float = 0f

    fun updateViewport(canvasWidthPx: Float, canvasHeightPx: Float) {
        if (canvasWidthPx <= 0f || canvasHeightPx <= 0f) return
        val aspect = (canvasWidthPx / canvasHeightPx).coerceIn(1.25f, 2.4f)
        viewHeight = 720f / FACTORY_CAMERA_ZOOM
        viewWidth = (viewHeight * aspect).coerceAtMost(worldWidth)
        scaleFactor = canvasHeightPx / viewHeight
    }

    fun snapTo(targetX: Float, targetY: Float) {
        smoothedLookAheadX = 78f
        smoothedLookAheadY = 0f
        x = (targetX - viewWidth * 0.36f).coerceIn(0f, (worldWidth - viewWidth).coerceAtLeast(0f))
        y = (targetY - viewHeight * 0.56f).coerceIn(0f, (worldHeight - viewHeight).coerceAtLeast(0f))
    }

    fun follow(
        targetX: Float,
        targetY: Float,
        velocityX: Float,
        velocityY: Float,
        dt: Float,
        inPipe: Boolean = false
    ) {
        val safeDt = dt.coerceIn(0f, 0.05f)
        val desiredLookX = if (inPipe) {
            (velocityX * 0.12f).coerceIn(-75f, 95f)
        } else {
            (velocityX * 0.38f + 68f).coerceIn(-55f, 155f)
        }
        val desiredLookY = if (inPipe) {
            (velocityY * 0.12f).coerceIn(-65f, 65f)
        } else {
            (velocityY * 0.09f).coerceIn(-50f, 45f)
        }

        val lookLerp = 1f - exp(-4.2f * safeDt)
        smoothedLookAheadX += (desiredLookX - smoothedLookAheadX) * lookLerp
        smoothedLookAheadY += (desiredLookY - smoothedLookAheadY) * lookLerp

        val anchorRatioX = if (inPipe) 0.50f else 0.38f
        val anchorRatioY = if (inPipe) 0.50f else 0.58f

        val targetCamX = (targetX + smoothedLookAheadX - viewWidth * anchorRatioX)
            .coerceIn(0f, (worldWidth - viewWidth).coerceAtLeast(0f))
        val targetCamY = (targetY + smoothedLookAheadY - viewHeight * anchorRatioY)
            .coerceIn(0f, (worldHeight - viewHeight).coerceAtLeast(0f))

        val stiffness = if (inPipe) 5.5f else 4.6f
        val followLerp = 1f - exp(-stiffness * safeDt)
        x += (targetCamX - x) * followLerp
        y += (targetCamY - y) * followLerp
    }

    fun screenToWorldX(screenX: Float): Float = x + (screenX / scaleFactor.coerceAtLeast(0.001f))
    fun screenToWorldY(screenY: Float): Float = y + (screenY / scaleFactor.coerceAtLeast(0.001f))
}
