package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.example.ui.theme.CaramelWood
import com.example.ui.theme.CaramelWoodDark
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.FrostingWhite
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDeep
import com.example.ui.theme.LavenderBright
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintBright
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.StrawberryBright
import com.example.ui.theme.StrawberryDeep
import com.example.ui.theme.StrawberryTertiary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Runtime state for interactive in-course baking & decorating stations:
 * - OVEN: raw dough rolls in, door closes, temperature dial ticks with warm glow & steam, DING!, pops out golden-baked!
 * - FROSTING_PRESS: pastry waits beneath icing nozzle; child taps big glowing lever to squirt glossy glaze!
 * - TOPPING_CAROUSEL: spinning umbrella carousel; child taps to drop sprinkles / star candy / berries / whipped cream!
 */
class StationRuntime(val def: StationDef) {
    var completed: Boolean = false
    var isHoldingPastry: Boolean = false
    var ovenTimer: Float = 0f // 0..1.45s bake cycle
    var doorOpenProgress: Float = 1f // 1 = open, 0 = shut
    var dialAngleDeg: Float = -120f
    var sprayTimer: Float = 0f
    var nozzleBounce: Float = 0f
    var leverPullAnim: Float = 0f // 0..1 pulled down
    var carouselAngle: Float = 0f
    var pulsePhase: Float = 0f
}

fun DrawScope.drawStationBack(st: StationRuntime, fallbackFrosting: FrostingColor, time: Float, spriteAtlas: SpriteAtlas? = null) {
    when (st.def.type) {
        StationType.OVEN -> drawOvenBack(st, time, spriteAtlas)
        StationType.FROSTING_PRESS -> drawFrostingPressBack(st, fallbackFrosting, time)
        StationType.TOPPING_CAROUSEL -> drawToppingCarouselBack(st, time)
    }
}

fun DrawScope.drawStationFront(st: StationRuntime, fallbackFrosting: FrostingColor, time: Float, spriteAtlas: SpriteAtlas? = null) {
    when (st.def.type) {
        StationType.OVEN -> drawOvenFront(st, time, spriteAtlas)
        StationType.FROSTING_PRESS -> drawFrostingPressFront(st, fallbackFrosting, time)
        StationType.TOPPING_CAROUSEL -> drawToppingCarouselFront(st, time)
    }
}

// --- 1. BAKING OVEN CHAMBER ---
private fun DrawScope.drawOvenBack(st: StationRuntime, time: Float, spriteAtlas: SpriteAtlas?) {
    val x = st.def.x
    val floorY = st.def.floorY
    val w = 186f
    val h = 195f
    val topY = floorY - h

    val ovenSprite = spriteAtlas?.propBakingOven
    if (ovenSprite != null) {
        // Soft grounded contact shadow on walnut plank
        drawOval(Color(0x48201007), Offset(x - 118f, floorY - 14f), Size(236f, 28f))

        // Rising cute steam puffs emitted from the top-right brass chimney!
        if (st.isHoldingPastry || st.sprayTimer > 0f) {
            val chimneyX = x + 68f
            val chimneyTopY = floorY - 216f
            for (i in 0..4) {
                val phase = ((time * 1.9f + i * 0.22f) % 1f)
                val puffY = chimneyTopY - phase * 112f
                val puffX = chimneyX + sin(time * 3.2f + i * 1.9f) * 16f
                drawCircle(
                    color = FrostingWhite.copy(alpha = (1f - phase) * 0.86f),
                    radius = 12f + phase * 24f,
                    center = Offset(puffX, puffY)
                )
            }
        }

        // Gentle squash-wiggle while baking inside the 3D clay oven!
        val wiggle = if (st.isHoldingPastry) sin(time * 22f) else 0f
        val scaleX = if (st.isHoldingPastry) 1f + wiggle * 0.045f else 1f
        val scaleY = if (st.isHoldingPastry) 1f - wiggle * 0.045f else 1f
        val rotDeg = if (st.isHoldingPastry) sin(time * 14f) * 1.8f else 0f
        rotate(degrees = rotDeg, pivot = Offset(x, floorY)) {
            scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset(x, floorY)) {
                drawSpriteFit(
                    image = ovenSprite,
                    center = Offset(x, floorY),
                    maxWidth = 248f,
                    maxHeight = 248f,
                    bottomAlignY = floorY + 8f
                )
            }
        }
        return
    }

    // Soft cast shadow on counter
    drawOval(CocoaInk.copy(alpha = 0.14f), Offset(x - w * 0.56f, floorY - 12f), Size(w * 1.12f, 24f))

    // Chimney pipe rising up with brass rivets
    drawRect(
        brush = Brush.horizontalGradient(listOf(CaramelWoodDark, CaramelWood, CaramelWoodDark)),
        topLeft = Offset(x - 24f, topY - 84f),
        size = Size(48f, 94f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE994), HoneyGold, HoneyGoldDeep)),
        topLeft = Offset(x - 36f, topY - 96f),
        size = Size(72f, 22f),
        cornerRadius = CornerRadius(11f, 11f)
    )
    drawRoundRect(HoneyGoldDeep, Offset(x - 36f, topY - 96f), Size(72f, 22f), CornerRadius(11f, 11f), style = Stroke(3.5f))

    // Rising cute steam puffs while baking or just popped!
    if (st.isHoldingPastry || st.sprayTimer > 0f) {
        for (i in 0..3) {
            val phase = ((time * 2.2f + i * 0.25f) % 1f)
            val puffY = topY - 108f - phase * 105f
            val puffX = x + sin(time * 3.4f + i * 2.1f) * 18f
            drawCircle(
                color = FrostingWhite.copy(alpha = (1f - phase) * 0.88f),
                radius = 14f + phase * 22f,
                center = Offset(puffX, puffY)
            )
        }
    }

    // Outer cream/copper arched oven shell with warm storybook gradient
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF8EE), Color(0xFFFFE7C9), Color(0xFFF3C696))),
        topLeft = Offset(x - w * 0.5f, topY),
        size = Size(w, h),
        cornerRadius = CornerRadius(48f, 48f)
    )
    // Specular curved highlight along oven shoulder
    drawRoundRect(
        color = FrostingWhite.copy(alpha = 0.65f),
        topLeft = Offset(x - w * 0.42f, topY + 12f),
        size = Size(w * 0.84f, 16f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFFAC5E30),
        topLeft = Offset(x - w * 0.5f, topY),
        size = Size(w, h),
        cornerRadius = CornerRadius(48f, 48f),
        style = Stroke(width = 7f)
    )

    // Decorative corner brass rivets
    listOf(Offset(x - w * 0.36f, floorY - 22f), Offset(x + w * 0.36f, floorY - 22f)).forEach { pt ->
        drawCircle(HoneyGold, radius = 6f, center = pt)
        drawCircle(HoneyGoldDeep, radius = 6f, center = pt, style = Stroke(2f))
    }

    // Warm dark oven interior (glows bright orange with pulsing coils while baking!)
    val bakeGlow = if (st.isHoldingPastry) (0.55f + 0.45f * sin(time * 13f)) else 0.14f
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(
                Color(0xFF5A2A1A).copy(alpha = 0.65f - bakeGlow * 0.25f),
                Color(0xFFFFA040).copy(alpha = 0.28f + bakeGlow * 0.52f),
                Color(0xFFFF6D2E).copy(alpha = 0.28f + bakeGlow * 0.56f)
            )
        ),
        topLeft = Offset(x - 66f, floorY - 118f),
        size = Size(132f, 114f),
        cornerRadius = CornerRadius(32f, 32f)
    )
    // Glowing heating coil waves inside oven top
    if (st.isHoldingPastry) {
        drawLine(Color(0xFFFFE57F).copy(alpha = bakeGlow), Offset(x - 46f, floorY - 102f), Offset(x + 46f, floorY - 102f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF9100).copy(alpha = bakeGlow), Offset(x - 52f, floorY - 12f), Offset(x + 52f, floorY - 12f), strokeWidth = 7f, cap = StrokeCap.Round)
    }
    drawRoundRect(
        color = CocoaInk.copy(alpha = 0.52f),
        topLeft = Offset(x - 66f, floorY - 118f),
        size = Size(132f, 114f),
        cornerRadius = CornerRadius(32f, 32f),
        style = Stroke(5f)
    )
}

private fun DrawScope.drawOvenFront(st: StationRuntime, time: Float, spriteAtlas: SpriteAtlas?) {
    val x = st.def.x
    val floorY = st.def.floorY
    val topY = floorY - 195f

    if (spriteAtlas?.propBakingOven != null) {
        // Warm golden radial glow pulsing gently over the center glass window (no overlaid dial needle!)
        val pulse = (sin(time * (if (st.isHoldingPastry) 10f else 3f)) + 1f) * 0.5f
        val glowCenter = Offset(x, floorY - 82f)
        val glowAlpha = if (st.isHoldingPastry) 0.42f + pulse * 0.28f else 0.14f + pulse * 0.06f
        val glowRadius = if (st.isHoldingPastry) 78f + pulse * 18f else 52f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFE57F).copy(alpha = glowAlpha),
                    Color(0xFFFF9800).copy(alpha = glowAlpha * 0.48f),
                    Color.Transparent
                ),
                center = glowCenter,
                radius = glowRadius
            ),
            radius = glowRadius,
            center = glowCenter
        )
        if (st.completed) {
            val starPulse = (sin(time * 5f) + 1f) * 0.5f
            drawCandyStar(Offset(x + 86f, floorY - 178f), 15f + starPulse * 4f, HoneyGold, HoneyGoldDeep)
        }
        return
    }

    // Translucent glass oven door that drops down when CLOSED and lifts cleanly when OPEN!
    val shutAmount = 1f - st.doorOpenProgress.coerceIn(0f, 1f)
    if (shutAmount > 0.05f) {
        val doorH = 114f * shutAmount
        drawRoundRect(
            color = Color(0xFFFFD8B0).copy(alpha = 0.42f * shutAmount),
            topLeft = Offset(x - 64f, floorY - 118f),
            size = Size(128f, doorH),
            cornerRadius = CornerRadius(26f, 26f)
        )
        // Diagonal glass reflection streak on oven window!
        if (doorH > 32f) {
            drawLine(
                color = FrostingWhite.copy(alpha = 0.55f * shutAmount),
                start = Offset(x - 44f, floorY - 102f),
                end = Offset(x - 10f, floorY - 118f + doorH - 16f),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )
        }
        drawRoundRect(
            color = CaramelWoodDark,
            topLeft = Offset(x - 64f, floorY - 118f),
            size = Size(128f, doorH),
            cornerRadius = CornerRadius(26f, 26f),
            style = Stroke(6f)
        )
        // Brass door handle
        if (shutAmount > 0.45f) {
            drawLine(
                color = HoneyGoldDeep,
                start = Offset(x - 36f, floorY - 118f + doorH - 16f),
                end = Offset(x + 36f, floorY - 118f + doorH - 16f),
                strokeWidth = 12f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = HoneyGold,
                start = Offset(x - 34f, floorY - 118f + doorH - 18f),
                end = Offset(x + 34f, floorY - 118f + doorH - 18f),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
        }
    }

    // Big adorable circular Temperature Dial perched on upper oven forehead!
    val dialCenter = Offset(x, topY + 38f)
    val dialR = 30f
    drawCircle(CocoaInk.copy(alpha = 0.14f), radius = dialR + 2f, center = Offset(dialCenter.x, dialCenter.y + 3f))
    drawCircle(FrostingWhite, radius = dialR, center = dialCenter)
    drawCircle(if (st.isHoldingPastry) Color(0xFFFF7A2F) else HoneyGoldDeep, radius = dialR, center = dialCenter, style = Stroke(5.5f))
    // Heat arc
    drawArc(
        color = Color(0xFFFF8F3F),
        startAngle = 140f,
        sweepAngle = 260f * ((st.dialAngleDeg + 120f) / 240f).coerceIn(0.08f, 1f),
        useCenter = false,
        topLeft = Offset(dialCenter.x - 20f, dialCenter.y - 20f),
        size = Size(40f, 40f),
        style = Stroke(7f, cap = StrokeCap.Round)
    )
    // Little temperature tick marks
    for (i in 0..4) {
        val a = (145f + i * 62.5f) * PI.toFloat() / 180f
        drawLine(
            color = CocoaInk.copy(alpha = 0.55f),
            start = Offset(dialCenter.x + cos(a) * 19f, dialCenter.y + sin(a) * 19f),
            end = Offset(dialCenter.x + cos(a) * 24f, dialCenter.y + sin(a) * 24f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }
    // Ticking dial needle
    rotate(degrees = st.dialAngleDeg, pivot = dialCenter) {
        drawLine(CocoaInk, dialCenter, Offset(dialCenter.x, dialCenter.y - 21f), strokeWidth = 5f, cap = StrokeCap.Round)
    }
    drawCircle(HoneyGoldDeep, radius = 6f, center = dialCenter)
    drawCircle(HoneyGold, radius = 3.5f, center = dialCenter)

    // Warm shimmer glow badge when baked!
    if (st.completed) {
        val pulse = (sin(time * 5f) + 1f) * 0.5f
        drawCandyStar(Offset(x + 70f, topY + 34f), 15f + pulse * 4f, HoneyGold, HoneyGoldDeep)
    }
}

// --- 2. FROSTING DISPENSER PRESS ---
private fun DrawScope.drawFrostingPressBack(st: StationRuntime, fallbackFrosting: FrostingColor, time: Float) {
    val x = st.def.x
    val topY = st.def.topY
    val frosting = st.def.frostingColor ?: fallbackFrosting
    val bounce = sin(st.nozzleBounce * PI.toFloat()) * 16f

    // Ceiling supply pipe with glass sheen
    drawRect(frosting.color.copy(alpha = 0.58f), Offset(x - 18f, 0f), Size(36f, topY))
    drawLine(FrostingWhite.copy(alpha = 0.55f), Offset(x - 8f, 0f), Offset(x - 8f, topY), strokeWidth = 6f)
    drawRect(frosting.darkColor.copy(alpha = 0.45f), Offset(x - 18f, 0f), Size(36f, topY), style = Stroke(4f))

    // Translucent glass jar tank body showing glossy liquid frosting!
    drawRoundRect(CocoaInk.copy(alpha = 0.12f), Offset(x - 56f, topY - 8f + bounce * 0.4f), Size(116f, 66f), CornerRadius(24f, 24f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(frosting.highlightColor, frosting.color, frosting.darkColor.copy(alpha = 0.90f))),
        topLeft = Offset(x - 58f, topY - 14f + bounce * 0.4f),
        size = Size(116f, 64f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(frosting.darkColor, Offset(x - 58f, topY - 14f + bounce * 0.4f), Size(116f, 64f), CornerRadius(24f, 24f), style = Stroke(5.5f))
    // Crisp specular glass streak
    drawRoundRect(FrostingWhite.copy(alpha = 0.72f), Offset(x - 44f, topY - 4f + bounce * 0.4f), Size(86f, 12f), CornerRadius(6f, 6f))

    // Brass icing nozzle with beveled ring
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE994), HoneyGold, HoneyGoldDeep)),
        topLeft = Offset(x - 32f, topY + 46f + bounce),
        size = Size(64f, 28f),
        cornerRadius = CornerRadius(11f, 11f)
    )
    drawRoundRect(HoneyGoldDeep, Offset(x - 32f, topY + 46f + bounce), Size(64f, 28f), CornerRadius(11f, 11f), style = Stroke(4f))

    // Shimmering dripping icing droplets OR big squirt stream!
    val spraying = st.sprayTimer > 0f
    val dropCount = if (spraying) 10 else 3
    for (i in 0 until dropCount) {
        val phase = ((time * (if (spraying) 5.5f else 1.45f) + i * 0.24f) % 1f)
        val dx = if (spraying) (i - 4.5f) * 11f else (i - 1) * 16f
        val dy = topY + 76f + phase * (if (spraying) (st.def.floorY - topY - 94f) else 95f)
        val dr = if (spraying) 11f else (6f + (1f - phase) * 3f)
        drawCircle(frosting.color.copy(alpha = if (spraying) 0.94f else (1f - phase * 0.55f) * 0.8f), radius = dr, center = Offset(x + dx, dy))
        drawCircle(FrostingWhite.copy(alpha = 0.65f), radius = dr * 0.35f, center = Offset(x + dx - dr * 0.25f, dy - dr * 0.25f))
    }

    // Waiting spotlight plate on counter
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(x - 64f, st.def.floorY - 6f), Size(128f, 14f), CornerRadius(7f, 7f))
    drawRoundRect(FrostingWhite, Offset(x - 62f, st.def.floorY - 12f), Size(124f, 16f), CornerRadius(8f, 8f))
    drawRoundRect(frosting.color, Offset(x - 54f, st.def.floorY - 7f), Size(108f, 7f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawFrostingPressFront(st: StationRuntime, fallbackFrosting: FrostingColor, time: Float) {
    val x = st.def.x
    val leverX = x + 98f
    val leverBaseY = st.def.topY + 56f
    val pulse = (sin(st.pulsePhase) + 1f) * 0.5f
    val pullAngle = -28f + st.leverPullAnim * 72f

    // Dual glowing pulse rings inviting tap on lever when pastry is waiting!
    if (st.isHoldingPastry && !st.completed) {
        drawCircle(
            color = HoneyGold.copy(alpha = 0.28f + pulse * 0.32f),
            radius = 52f + pulse * 14f,
            center = Offset(leverX + 18f, leverBaseY - 12f)
        )
        drawCircle(
            color = HoneyGold.copy(alpha = 0.55f * (1f - pulse)),
            radius = 42f + pulse * 36f,
            center = Offset(leverX + 18f, leverBaseY - 12f),
            style = Stroke(width = 5f)
        )
    }

    // Side mount box
    drawCircle(LavenderSoft, radius = 21f, center = Offset(leverX, leverBaseY))
    drawCircle(LavenderDeep, radius = 21f, center = Offset(leverX, leverBaseY), style = Stroke(4f))

    // Chunky interactive lever handle!
    rotate(degrees = pullAngle, pivot = Offset(leverX, leverBaseY)) {
        drawLine(CocoaInk, Offset(leverX, leverBaseY), Offset(leverX, leverBaseY - 78f), strokeWidth = 14f, cap = StrokeCap.Round)
        drawLine(HoneyGold, Offset(leverX, leverBaseY), Offset(leverX, leverBaseY - 78f), strokeWidth = 7.5f, cap = StrokeCap.Round)
        val knobBrush = if (st.completed) {
            Brush.radialGradient(listOf(MintBright, MintSecondary, MintDeep), Offset(leverX - 6f, leverBaseY - 90f), 32f)
        } else {
            Brush.radialGradient(listOf(Color(0xFFFFB8CE), StrawberryTertiary, StrawberryDeep), Offset(leverX - 6f, leverBaseY - 90f), 32f)
        }
        val knobDark = if (st.completed) MintDeep else StrawberryDeep
        drawCircle(knobBrush, radius = 25f, center = Offset(leverX, leverBaseY - 84f))
        drawCircle(knobDark, radius = 25f, center = Offset(leverX, leverBaseY - 84f), style = Stroke(4.5f))
        drawCircle(FrostingWhite.copy(alpha = 0.85f), radius = 7.5f, center = Offset(leverX - 7f, leverBaseY - 92f))
    }
}

// --- 3. SPRINKLE & TOPPING CAROUSEL ---
private fun DrawScope.drawToppingCarouselBack(st: StationRuntime, time: Float) {
    val x = st.def.x
    val topY = st.def.topY
    val poleColor = LavenderDeep

    // Center support pole down from ceiling with specular stripe
    drawRect(LavenderSoft, Offset(x - 13f, 0f), Size(26f, topY + 24f))
    drawLine(FrostingWhite.copy(alpha = 0.7f), Offset(x - 5f, 0f), Offset(x - 5f, topY + 20f), strokeWidth = 5f)
    drawLine(poleColor, Offset(x - 13f, 0f), Offset(x - 13f, topY + 24f), strokeWidth = 3f)
    drawLine(poleColor, Offset(x + 13f, 0f), Offset(x + 13f, topY + 24f), strokeWidth = 3f)

    // Scalloped candy-striped umbrella canopy with brass finial!
    val canopyW = 196f
    val stripeColors = listOf(LavenderPrimary, FrostingWhite, StrawberryBright, MintBright)
    val segs = 4
    val sw = canopyW / segs
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(x - canopyW * 0.5f, topY - 12f), Size(canopyW, 42f), CornerRadius(14f, 14f))
    for (i in 0 until segs) {
        val sx = x - canopyW * 0.5f + i * sw
        drawRoundRect(stripeColors[i], Offset(sx, topY - 18f), Size(sw + 1f, 36f), CornerRadius(12f, 12f))
        drawCircle(stripeColors[i], radius = sw * 0.46f, center = Offset(sx + sw * 0.5f, topY + 18f))
    }
    drawRoundRect(LavenderDeep, Offset(x - canopyW * 0.5f, topY - 18f), Size(canopyW, 36f), CornerRadius(14f, 14f), style = Stroke(4.5f))
    // Top golden finial ball
    drawCircle(HoneyGold, radius = 11f, center = Offset(x, topY - 22f))
    drawCircle(HoneyGoldDeep, radius = 11f, center = Offset(x, topY - 22f), style = Stroke(3f))

    // Hanging rotating topping pods!
    val podTopping = st.def.toppingType ?: ToppingType.PURPLE_SPRINKLES
    for (i in 0..2) {
        val ang = st.carouselAngle + i * (2f * PI.toFloat() / 3f)
        val px = x + cos(ang) * 64f
        val py = topY + 58f + sin(ang) * 7f
        drawLine(CocoaInk.copy(alpha = 0.48f), Offset(px, topY + 22f), Offset(px, py - 14f), strokeWidth = 3.5f)
        drawCircle(CocoaInk.copy(alpha = 0.12f), radius = 23f, center = Offset(px, py + 3f))
        drawCircle(FrostingWhite, radius = 23f, center = Offset(px, py))
        drawCircle(podTopping.accentColor, radius = 23f, center = Offset(px, py), style = Stroke(4.5f))
        drawToppingBadgeIcon(podTopping, Offset(px, py), 15f)
    }

    // Active sprinkle shower!
    if (st.sprayTimer > 0f) {
        for (i in 0..11) {
            val phase = ((time * 5.4f + i * 0.12f) % 1f)
            val dx = (i - 5.5f) * 14f
            val dy = topY + 80f + phase * (st.def.floorY - topY - 95f)
            val color = listOf(LavenderPrimary, HoneyGold, StrawberryBright, MintSecondary)[i % 4]
            drawCircle(color, radius = 8f, center = Offset(x + dx, dy))
            drawCircle(FrostingWhite.copy(alpha = 0.7f), radius = 3f, center = Offset(x + dx - 2f, dy - 2f))
        }
    }
}

private fun DrawScope.drawToppingCarouselFront(st: StationRuntime, time: Float) {
    val x = st.def.x
    val topY = st.def.topY
    val pulse = (sin(st.pulsePhase) + 1f) * 0.5f

    if (st.isHoldingPastry && !st.completed) {
        // Dual glowing tap halo around the spinning umbrella!
        drawCircle(
            color = HoneyGold.copy(alpha = 0.25f + pulse * 0.30f),
            radius = 92f + pulse * 14f,
            center = Offset(x, topY + 28f),
            style = Stroke(width = 7f)
        )
        drawCircle(
            color = HoneyGold.copy(alpha = 0.50f * (1f - pulse)),
            radius = 84f + pulse * 36f,
            center = Offset(x, topY + 28f),
            style = Stroke(width = 4.5f)
        )
    }
    if (st.completed) {
        drawCandyStar(Offset(x + 86f, topY - 12f), 15f + pulse * 4f, HoneyGold, HoneyGoldDeep)
    }
}
