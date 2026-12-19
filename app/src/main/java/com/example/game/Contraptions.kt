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
import com.example.ui.theme.CaramelWood
import com.example.ui.theme.CaramelWoodDark
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CookieBrown
import com.example.ui.theme.CookieBrownDark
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

// --- 1. REVERSIBLE CONVEYOR BELT ---
class ConveyorRuntime(val def: ConveyorDef) {
    var movingRight: Boolean = def.startsRight
    var scrollPhase: Float = 0f
    var flipFlashAnim: Float = 0f
    val currentVelocityX: Float get() = if (movingRight) def.speed else -def.speed
}

// --- 2. PASTRY FERRIS WHEEL LIFT (4 scooping cups) ---
class FerrisWheelRuntime(val def: FerrisWheelDef) {
    var angleRad: Float = 0f
    var heldCupIndex: Int = -1
    var dropCooldown: Float = 0f
    var boostTimer: Float = 0f

    fun cupPosition(cupIndex: Int): Offset {
        val a = angleRad + cupIndex * (PI.toFloat() * 0.5f)
        return Offset(
            def.centerX + cos(a) * def.radius,
            def.centerY + sin(a) * def.radius
        )
    }
}

// --- 3. CUSHIONED SPRING PLUNGER / FLIPPER ---
class SpringPlungerRuntime(val def: SpringPlungerDef) {
    var compressAnim: Float = 0f // 0..1 fired rebound
    var isReadyWithPastry: Boolean = false
    var pulsePhase: Float = 0f
}

// --- 4. COOKIE SEESAW TILT-BRIDGE ---
class SeesawRuntime(val def: SeesawDef) {
    var tiltRight: Boolean = def.initialTiltRight
    var currentAngleDeg: Float = if (def.initialTiltRight) def.maxAngleDeg else -def.maxAngleDeg

    fun surfaceYAt(worldX: Float): Float {
        val dx = (worldX - def.pivotX).coerceIn(-def.halfLength, def.halfLength)
        val rad = currentAngleDeg * (PI.toFloat() / 180f)
        return def.pivotY + kotlin.math.tan(rad.toDouble()).toFloat() * dx
    }
}

// --- RENDERERS ---

fun DrawScope.drawConveyor(conv: ConveyorRuntime, time: Float) {
    val def = conv.def
    val r = def.height * 0.5f

    // Support legs with subtle shading
    listOf(def.x + 28f, def.x + def.width - 48f).forEach { lx ->
        drawRect(
            brush = Brush.horizontalGradient(listOf(LavenderDeep.copy(alpha = 0.25f), LavenderSoft, LavenderDeep.copy(alpha = 0.2f))),
            topLeft = Offset(lx, def.y + def.height - 4f),
            size = Size(20f, 180f)
        )
    }

    // Soft cast shadow beneath belt
    drawRoundRect(
        color = CocoaInk.copy(alpha = 0.14f),
        topLeft = Offset(def.x + 4f, def.y + 8f),
        size = Size(def.width, def.height),
        cornerRadius = CornerRadius(r, r)
    )

    // Shaded 3D beveled belt body
    val beltBrush = if (conv.flipFlashAnim > 0.1f) {
        Brush.verticalGradient(listOf(Color(0xFFFFEE9C), HoneyGold, HoneyGoldDeep))
    } else {
        Brush.verticalGradient(listOf(LavenderBright, LavenderPrimary, LavenderDeep))
    }
    drawRoundRect(beltBrush, Offset(def.x, def.y), Size(def.width, def.height), CornerRadius(r, r))
    // Glossy top bevel highlight
    drawRoundRect(
        color = FrostingWhite.copy(alpha = 0.36f),
        topLeft = Offset(def.x + r * 0.6f, def.y + 3f),
        size = Size(def.width - r * 1.2f, 8f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(LavenderDeep, Offset(def.x, def.y), Size(def.width, def.height), CornerRadius(r, r), style = Stroke(4.5f))

    // Rotating gear-spoke rollers on left & right ends
    listOf(def.x + r, def.x + def.width - r).forEach { rx ->
        val cy = def.y + r
        drawCircle(FrostingWhite, radius = r * 0.72f, center = Offset(rx, cy))
        rotate(degrees = conv.scrollPhase * (if (conv.movingRight) 90f else -90f), pivot = Offset(rx, cy)) {
            drawLine(MintSecondary, Offset(rx - r * 0.52f, cy), Offset(rx + r * 0.52f, cy), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(LavenderPrimary, Offset(rx, cy - r * 0.52f), Offset(rx, cy + r * 0.52f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(HoneyGold, radius = r * 0.22f, center = Offset(rx, cy))
        }
        drawCircle(LavenderDeep, radius = r * 0.72f, center = Offset(rx, cy), style = Stroke(3.5f))
    }

    // Bold animated directional chevrons so kids instantly know which way the belt moves & tap to flip!
    val arrowCount = (def.width / 78f).toInt().coerceIn(2, 6)
    val span = def.width - 68f
    val dir = if (conv.movingRight) 1f else -1f
    for (i in 0 until arrowCount) {
        val t = ((i.toFloat() / arrowCount) + (if (conv.movingRight) conv.scrollPhase * 0.15f else -conv.scrollPhase * 0.15f))
        val wrapped = ((t % 1f) + 1f) % 1f
        val ax = def.x + 34f + wrapped * span
        val ay = def.y + def.height * 0.5f
        val chevron = Path().apply {
            moveTo(ax - dir * 8f, ay - 9f)
            lineTo(ax + dir * 8f, ay)
            lineTo(ax - dir * 8f, ay + 9f)
        }
        drawPath(chevron, FrostingWhite, style = Stroke(5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    // Glowing flip hint badge floating above center
    val bob = sin(time * 4.5f) * 3f
    val pulse = (sin(time * 4.5f) + 1f) * 0.5f
    drawCircle(HoneyGold.copy(alpha = 0.25f + pulse * 0.25f), radius = 14f + pulse * 4f, center = Offset(def.x + def.width * 0.5f, def.y - 16f + bob))
    drawCircle(HoneyGold, radius = 8f, center = Offset(def.x + def.width * 0.5f, def.y - 16f + bob))
    drawCircle(HoneyGoldDeep, radius = 8f, center = Offset(def.x + def.width * 0.5f, def.y - 16f + bob), style = Stroke(2.5f))
}

fun DrawScope.drawFerrisWheel(fw: FerrisWheelRuntime, time: Float) {
    val cx = fw.def.centerX
    val cy = fw.def.centerY
    val r = fw.def.radius

    // Soft cast shadow behind wheel rim
    drawCircle(CocoaInk.copy(alpha = 0.10f), radius = r, center = Offset(cx + 6f, cy + 8f), style = Stroke(20f))

    // A-frame wooden/lavender support legs
    drawLine(LavenderDeep, Offset(cx - r * 0.58f, cy + r + 90f), Offset(cx, cy), strokeWidth = 17f, cap = StrokeCap.Round)
    drawLine(LavenderDeep, Offset(cx + r * 0.58f, cy + r + 90f), Offset(cx, cy), strokeWidth = 17f, cap = StrokeCap.Round)
    drawLine(LavenderBright, Offset(cx - r * 0.58f, cy + r + 90f), Offset(cx, cy), strokeWidth = 8.5f, cap = StrokeCap.Round)
    drawLine(LavenderBright, Offset(cx + r * 0.58f, cy + r + 90f), Offset(cx, cy), strokeWidth = 8.5f, cap = StrokeCap.Round)

    // Outer circular double wheel rim with festive warm glowing bulbs
    drawCircle(FrostingWhite.copy(alpha = 0.55f), radius = r, center = Offset(cx, cy), style = Stroke(19f))
    drawCircle(LavenderPrimary, radius = r, center = Offset(cx, cy), style = Stroke(9f))
    for (b in 0 until 8) {
        val ba = fw.angleRad + b * (PI.toFloat() * 0.25f)
        val bx = cx + cos(ba) * r
        val by = cy + sin(ba) * r
        drawCircle(HoneyGold.copy(alpha = 0.85f), radius = 6.5f, center = Offset(bx, by))
    }

    // 4 spokes & cute scalloped pastry cups (always upright!)
    for (i in 0 until 4) {
        val cup = fw.cupPosition(i)
        drawLine(HoneyGoldDeep, Offset(cx, cy), cup, strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(HoneyGold, Offset(cx, cy), cup, strokeWidth = 4.5f, cap = StrokeCap.Round)

        // Cup gondola basket with gradient & highlight
        val cupW = 88f
        val cupH = 40f
        val held = fw.heldCupIndex == i
        drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(cup.x - cupW * 0.5f, cup.y), Size(cupW, cupH), CornerRadius(18f, 18f))
        drawRoundRect(
            brush = if (held) {
                Brush.verticalGradient(listOf(Color(0xFFFFEE9C), HoneyGold, HoneyGoldDeep))
            } else {
                Brush.verticalGradient(listOf(MintBright, MintSecondary, MintDeep.copy(alpha = 0.85f)))
            },
            topLeft = Offset(cup.x - cupW * 0.5f, cup.y - 6f),
            size = Size(cupW, cupH),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = if (held) HoneyGoldDeep else MintDeep,
            topLeft = Offset(cup.x - cupW * 0.5f, cup.y - 6f),
            size = Size(cupW, cupH),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(4.5f)
        )
        drawRoundRect(FrostingWhite.copy(alpha = 0.55f), Offset(cup.x - cupW * 0.36f, cup.y - 1f), Size(cupW * 0.72f, 7f), CornerRadius(4f, 4f))
        drawCircle(FrostingWhite, radius = 6.5f, center = Offset(cup.x, cup.y - 6f))
    }

    // Center hub brass jewel
    val pulse = (sin(time * 4f) + 1f) * 0.5f
    drawCircle(CocoaInk.copy(alpha = 0.18f), radius = 29f + pulse * 3f, center = Offset(cx, cy + 4f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFEE9C), HoneyGold, HoneyGoldDeep), Offset(cx - 8f, cy - 8f), 34f),
        radius = 27f + pulse * 3f,
        center = Offset(cx, cy)
    )
    drawCircle(HoneyGoldDeep, radius = 27f + pulse * 3f, center = Offset(cx, cy), style = Stroke(5f))
    drawCandyStar(Offset(cx, cy), 14f, FrostingWhite, HoneyGoldDeep, time * 24f)
}

fun DrawScope.drawSpringPlunger(sp: SpringPlungerRuntime, time: Float) {
    val def = sp.def
    val recoil = sin(sp.compressAnim * PI.toFloat()) * 28f
    val padY = def.y + recoil
    val baseY = def.y + 52f
    val pulse = (sin(sp.pulsePhase) + 1f) * 0.5f
    val midX = def.x + def.width * 0.5f

    if (sp.isReadyWithPastry) {
        drawCircle(
            color = HoneyGold.copy(alpha = 0.25f + pulse * 0.28f),
            radius = 74f + pulse * 14f,
            center = Offset(midX, padY)
        )
        drawCircle(
            color = HoneyGold.copy(alpha = 0.52f * (1f - pulse)),
            radius = 64f + pulse * 34f,
            center = Offset(midX, padY),
            style = Stroke(width = 5f)
        )
    }

    // Chunky zigzag coil spring with shadow
    val coil = Path().apply {
        moveTo(midX - 24f, baseY)
        lineTo(midX + 24f, baseY - (baseY - padY) * 0.25f)
        lineTo(midX - 24f, baseY - (baseY - padY) * 0.5f)
        lineTo(midX + 24f, baseY - (baseY - padY) * 0.75f)
        lineTo(midX, padY + 12f)
    }
    drawPath(coil, LavenderDeep, style = Stroke(13f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(coil, LavenderBright, style = Stroke(6.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Beveled base plate
    drawRoundRect(CaramelWoodDark, Offset(def.x + 10f, baseY), Size(def.width - 20f, 16f), CornerRadius(8f, 8f))

    // Cushioned strawberry plunger pad with glossy top highlight!
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(def.x + 2f, padY + 6f), Size(def.width, 28f), CornerRadius(14f, 14f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFB2C8), StrawberryTertiary, StrawberryDeep)),
        topLeft = Offset(def.x, padY),
        size = Size(def.width, 28f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(FrostingWhite.copy(alpha = 0.55f), Offset(def.x + 12f, padY + 4f), Size(def.width - 24f, 9f), CornerRadius(5f, 5f))
    drawRoundRect(StrawberryDeep, Offset(def.x, padY), Size(def.width, 28f), CornerRadius(14f, 14f), style = Stroke(4.5f))

    // Up-right launch arrow hint
    val arrowY = padY - 22f - sin(time * 5.2f) * 6f
    val arrow = Path().apply {
        moveTo(midX - 16f, arrowY + 10f)
        lineTo(midX + 4f, arrowY - 8f)
        lineTo(midX + 20f, arrowY + 10f)
    }
    drawPath(arrow, HoneyGoldDeep, style = Stroke(8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(arrow, HoneyGold, style = Stroke(4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

fun DrawScope.drawSeesaw(ss: SeesawRuntime, time: Float) {
    val px = ss.def.pivotX
    val py = ss.def.pivotY
    val half = ss.def.halfLength

    // Soft fulcrum shadow
    val triShadow = Path().apply {
        moveTo(px + 4f, py + 2f)
        lineTo(px - 36f, py + 62f)
        lineTo(px + 44f, py + 62f)
        close()
    }
    drawPath(triShadow, CocoaInk.copy(alpha = 0.14f))

    // Caramel triangular fulcrum base
    val tri = Path().apply {
        moveTo(px, py - 4f)
        lineTo(px - 38f, py + 58f)
        lineTo(px + 38f, py + 58f)
        close()
    }
    drawPath(tri, Brush.verticalGradient(listOf(Color(0xFFF0C699), CaramelWood, CaramelWoodDark)))
    drawPath(tri, CaramelWoodDark, style = Stroke(4.5f, join = StrokeJoin.Round))

    // Tilting giant beveled chocolate-chip cookie plank!
    rotate(degrees = ss.currentAngleDeg, pivot = Offset(px, py)) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE6A76F), CookieBrown, CookieBrownDark)),
            topLeft = Offset(px - half, py - 16f),
            size = Size(half * 2f, 32f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = FrostingWhite.copy(alpha = 0.35f),
            topLeft = Offset(px - half + 16f, py - 12f),
            size = Size(half * 2f - 32f, 7f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Chocolate chips embedded on plank
        listOf(-0.72f, -0.38f, 0.0f, 0.38f, 0.72f).forEach { f ->
            drawCircle(CocoaInk, radius = 7.5f, center = Offset(px + half * f, py + (if (f == 0f) -2f else 3f)))
            drawCircle(Color(0xFF7D5A82), radius = 2.5f, center = Offset(px + half * f - 2f, py + (if (f == 0f) -4f else 1f)))
        }
        drawRoundRect(
            color = CookieBrownDark,
            topLeft = Offset(px - half, py - 16f),
            size = Size(half * 2f, 32f),
            cornerRadius = CornerRadius(16f, 16f),
            style = Stroke(4.5f)
        )
    }

    // Center brass pivot pin
    val pulse = (sin(time * 4f) + 1f) * 0.5f
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFEE9C), HoneyGold, HoneyGoldDeep), Offset(px - 4f, py - 4f), 18f),
        radius = 14f + pulse * 2f,
        center = Offset(px, py)
    )
    drawCircle(HoneyGoldDeep, radius = 14f + pulse * 2f, center = Offset(px, py), style = Stroke(3.5f))
}
