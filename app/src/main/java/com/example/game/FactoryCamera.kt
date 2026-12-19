package com.example.game

import kotlin.math.exp

/**
 * Smooth, critically-damped 2D camera tracking the pastry across the multi-room factory world.
 * Adds gentle look-ahead in the direction of travel so little players always see upcoming toys.
 */
class FactoryCamera(
    var worldWidth: Float = FACTORY_WORLD_WIDTH,
    var worldHeight: Float = FACTORY_WORLD_HEIGHT,
    var viewHeight: Float = 720f
) {
    var viewWidth: Float = 1280f
        private set
    var x: Float = 0f
        private set
    var y: Float = 0f
        private set

    var scaleFactor: Float = 1f
        private set

    private var smoothedLookAheadX: Float = 110f
    private var smoothedLookAheadY: Float = 0f

    fun updateViewport(canvasWidthPx: Float, canvasHeightPx: Float) {
        if (canvasWidthPx <= 0f || canvasHeightPx <= 0f) return
        val aspect = (canvasWidthPx / canvasHeightPx).coerceIn(1.25f, 2.4f)
        viewHeight = 720f
        viewWidth = (viewHeight * aspect).coerceAtMost(worldWidth)
        scaleFactor = canvasHeightPx / viewHeight
    }

    fun snapTo(targetX: Float, targetY: Float) {
        smoothedLookAheadX = 110f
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
            (velocityX * 0.14f).coerceIn(-100f, 120f)
        } else {
            (velocityX * 0.48f + 95f).coerceIn(-70f, 210f)
        }
        val desiredLookY = if (inPipe) {
            (velocityY * 0.14f).coerceIn(-90f, 90f)
        } else {
            (velocityY * 0.10f).coerceIn(-65f, 55f)
        }

        val lookLerp = 1f - exp(-4.2f * safeDt)
        smoothedLookAheadX += (desiredLookX - smoothedLookAheadX) * lookLerp
        smoothedLookAheadY += (desiredLookY - smoothedLookAheadY) * lookLerp

        val anchorRatioX = if (inPipe) 0.50f else 0.38f
        val anchorRatioY = if (inPipe) 0.50f else 0.57f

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
