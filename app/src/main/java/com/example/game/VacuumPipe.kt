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
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.FrostingWhite
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDeep
import com.example.ui.theme.LavenderBright
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.MintBright
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.StrawberryBright
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class PipeSample(
    val position: Offset,
    val angleRad: Float
)

/**
 * Curved transparent glass Pneumatic Vacuum Pipe runtime state with arc-length spline sampling
 * and visible traveling bulge when a pastry zips inside!
 */
class VacuumPipeRuntime(val def: VacuumPipeDef) {
    val samples: List<Offset>
    private val cumLengths: FloatArray
    val totalLength: Float
    val fullPath: Path

    var isActive: Boolean = false
    var travelProgress: Float = 0f // 0..1 when pastry zips inside
    var suctionPhase: Float = 0f

    init {
        samples = buildSmoothSamples(def.controlPoints, stepsPerSegment = 14)
        cumLengths = FloatArray(samples.size)
        var acc = 0f
        for (i in 1 until samples.size) {
            acc += hypot(samples[i].x - samples[i - 1].x, samples[i].y - samples[i - 1].y)
            cumLengths[i] = acc
        }
        totalLength = acc.coerceAtLeast(1f)
        fullPath = Path().apply {
            if (samples.isNotEmpty()) {
                moveTo(samples.first().x, samples.first().y)
                for (i in 1 until samples.size) {
                    lineTo(samples[i].x, samples[i].y)
                }
            }
        }
    }

    val intakePos: Offset get() = samples.firstOrNull() ?: Offset.Zero
    val exitPos: Offset get() = samples.lastOrNull() ?: Offset.Zero

    fun sampleAt(tRaw: Float): PipeSample {
        if (samples.size < 2) {
            return PipeSample(samples.firstOrNull() ?: Offset.Zero, 0f)
        }
        val t = tRaw.coerceIn(0f, 1f)
        val targetDist = t * totalLength
        var idx = 1
        while (idx < cumLengths.size - 1 && cumLengths[idx] < targetDist) {
            idx++
        }
        val d0 = cumLengths[idx - 1]
        val d1 = cumLengths[idx]
        val segFrac = if (d1 > d0) (targetDist - d0) / (d1 - d0) else 0f
        val p0 = samples[idx - 1]
        val p1 = samples[idx]
        val pos = Offset(
            x = p0.x + (p1.x - p0.x) * segFrac,
            y = p0.y + (p1.y - p0.y) * segFrac
        )
        val angle = atan2(p1.y - p0.y, p1.x - p0.x)
        return PipeSample(pos, angle)
    }

    private fun buildSmoothSamples(pts: List<Offset>, stepsPerSegment: Int): List<Offset> {
        if (pts.size < 2) return pts
        val out = mutableListOf<Offset>()
        for (i in 0 until pts.size - 1) {
            val p0 = pts[(i - 1).coerceAtLeast(0)]
            val p1 = pts[i]
            val p2 = pts[i + 1]
            val p3 = pts[(i + 2).coerceAtMost(pts.size - 1)]
            val steps = if (i == pts.size - 2) stepsPerSegment else stepsPerSegment
            for (s in 0 until steps) {
                val u = s.toFloat() / steps
                out.add(catmullRom(p0, p1, p2, p3, u))
            }
        }
        out.add(pts.last())
        return out
    }

    private fun catmullRom(p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float): Offset {
        val t2 = t * t
        val t3 = t2 * t
        val x = 0.5f * (
            (2f * p1.x) +
                (-p0.x + p2.x) * t +
                (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * t2 +
                (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * t3
            )
        val y = 0.5f * (
            (2f * p1.y) +
                (-p0.y + p2.y) * t +
                (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
                (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3
            )
        return Offset(x, y)
    }
}

/**
 * Draws the transparent curved glass pneumatic pipe shell, animated suction rings, and bulge!
 * Call `drawVacuumPipeGlassBack` before drawing the character inside, and `drawVacuumPipeGlassFront` after
 * so the pastry looks authentically inside the transparent glass tube!
 */
fun DrawScope.drawVacuumPipeGlassBack(pipe: VacuumPipeRuntime, time: Float) {
    val r = pipe.def.tubeRadius
    val glowColor = when {
        pipe.def.isBubbleTube -> Color(0xFFD6CCFF)
        pipe.def.isCandyCane -> Color(0xFFFFF0F4)
        pipe.def.isShopDelivery -> Color(0xFFFFD8EA)
        else -> Color(0xFFD6F7FF)
    }
    val rimColor = when {
        pipe.def.isBubbleTube -> Color(0xFF6E5AF7)
        pipe.def.isCandyCane -> Color(0xFFEB4E5E)
        pipe.def.isShopDelivery -> LavenderPrimary
        else -> MintSecondary
    }

    // Soft ambient shadow behind glass tube
    drawPath(
        path = pipe.fullPath,
        color = CocoaInk.copy(alpha = 0.12f),
        style = Stroke(width = r * 2.28f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Back wall rim & translucent tinted glass interior
    drawPath(
        path = pipe.fullPath,
        color = rimColor.copy(alpha = 0.72f),
        style = Stroke(width = r * 2.12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = pipe.fullPath,
        color = glowColor.copy(alpha = 0.62f),
        style = Stroke(width = r * 1.94f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Soft inner core depth glow
    drawPath(
        path = pipe.fullPath,
        color = FrostingWhite.copy(alpha = 0.25f),
        style = Stroke(width = r * 1.25f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Candy-cane festive stripes for Gingerbread Workshop!
    if (pipe.def.isCandyCane) {
        val stripes = (pipe.totalLength / 64f).toInt().coerceIn(4, 22)
        for (i in 0 until stripes) {
            val t = i.toFloat() / stripes
            val sample = pipe.sampleAt(t)
            val deg = sample.angleRad * 180f / PI.toFloat() + 30f
            rotate(degrees = deg, pivot = sample.position) {
                drawLine(
                    color = Color(0xFFEB4E5E).copy(alpha = 0.45f),
                    start = Offset(sample.position.x, sample.position.y - r * 0.85f),
                    end = Offset(sample.position.x, sample.position.y + r * 0.85f),
                    strokeWidth = 14f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // Animated floating bubbles for Space Low-Gravity Bubble Tube!
    if (pipe.def.isBubbleTube) {
        val bCount = (pipe.totalLength / 96f).toInt().coerceIn(5, 16)
        for (i in 0 until bCount) {
            val t = ((i.toFloat() / bCount) + pipe.suctionPhase * 0.34f) % 1f
            val sample = pipe.sampleAt(t)
            val wobble = sin(time * 3.8f + i) * r * 0.34f
            val br = 12f + (i % 3) * 5f
            val bc = Offset(sample.position.x + wobble * 0.5f, sample.position.y + wobble)
            drawCircle(color = FrostingWhite.copy(alpha = 0.55f), radius = br, center = bc)
            drawCircle(color = Color(0xFF9C8CFF).copy(alpha = 0.48f), radius = br, center = bc, style = Stroke(3f))
            drawCircle(color = FrostingWhite.copy(alpha = 0.85f), radius = br * 0.28f, center = Offset(bc.x - br * 0.3f, bc.y - br * 0.3f))
        }
    }

    // Animated suction air rings traveling from intake to exit!
    val ringCount = (pipe.totalLength / 145f).toInt().coerceIn(3, 12)
    for (i in 0 until ringCount) {
        val t = ((i.toFloat() / ringCount) + pipe.suctionPhase * (if (pipe.isActive) 0.55f else 0.40f)) % 1f
        val sample = pipe.sampleAt(t)
        val deg = sample.angleRad * 180f / PI.toFloat()
        rotate(degrees = deg, pivot = sample.position) {
            val ringH = r * 0.72f
            val alpha = sin(t * PI.toFloat()).coerceIn(0.14f, if (pipe.isActive) 0.90f else 0.72f)
            drawLine(
                color = FrostingWhite.copy(alpha = alpha),
                start = Offset(sample.position.x - 10f, sample.position.y - ringH),
                end = Offset(sample.position.x + 12f, sample.position.y),
                strokeWidth = 6.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = FrostingWhite.copy(alpha = alpha),
                start = Offset(sample.position.x + 12f, sample.position.y),
                end = Offset(sample.position.x - 10f, sample.position.y + ringH),
                strokeWidth = 6.5f,
                cap = StrokeCap.Round
            )
        }
    }

    // Flared intake funnel pulsing halo inviting the pastry inside!
    val intake = pipe.intakePos
    val pulse = (sin(time * 4.5f) + 1f) * 0.5f
    drawCircle(
        color = (if (pipe.def.isShopDelivery) HoneyGold else MintBright).copy(alpha = 0.22f + pulse * 0.24f),
        radius = r * 1.48f + pulse * 14f,
        center = intake
    )
    drawCircle(
        color = (if (pipe.def.isShopDelivery) HoneyGold else MintBright).copy(alpha = 0.38f * (1f - pulse)),
        radius = r * 1.25f + pulse * 26f,
        center = intake,
        style = Stroke(width = 5f)
    )
}

fun DrawScope.drawVacuumPipeGlassFront(pipe: VacuumPipeRuntime, time: Float) {
    val r = pipe.def.tubeRadius
    val rimColor = if (pipe.def.isShopDelivery) LavenderDeep else MintDeep

    // Subtle glass sheen overlay across the top of the pastry
    drawPath(
        path = pipe.fullPath,
        color = FrostingWhite.copy(alpha = 0.20f),
        style = Stroke(width = r * 1.62f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Crisp double white specular reflection ribbons curving smoothly along the glass wall!
    val streakCount = (pipe.totalLength / 68f).toInt().coerceIn(6, 30)
    for (i in 0 until streakCount) {
        val t0 = (i.toFloat() + 0.04f) / streakCount
        val t1 = (i.toFloat() + 0.96f) / streakCount
        if (t1 >= 0.995f) continue
        val s0 = pipe.sampleAt(t0)
        val s1 = pipe.sampleAt(t1)
        val nx0 = -sin(s0.angleRad) * r
        val ny0 = cos(s0.angleRad) * r
        val nx1 = -sin(s1.angleRad) * r
        val ny1 = cos(s1.angleRad) * r
        // Primary bold upper glass reflection ribbon
        drawLine(
            color = FrostingWhite.copy(alpha = 0.72f),
            start = Offset(s0.position.x - nx0 * 0.56f, s0.position.y - ny0 * 0.56f),
            end = Offset(s1.position.x - nx1 * 0.56f, s1.position.y - ny1 * 0.56f),
            strokeWidth = 9.5f,
            cap = StrokeCap.Round
        )
        // Secondary sleek lower glass reflection ribbon
        drawLine(
            color = FrostingWhite.copy(alpha = 0.42f),
            start = Offset(s0.position.x + nx0 * 0.50f, s0.position.y + ny0 * 0.50f),
            end = Offset(s1.position.x + nx1 * 0.50f, s1.position.y + ny1 * 0.50f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
    }

    // Moving glass bulge right around the zipping pastry!
    if (pipe.isActive) {
        val sample = pipe.sampleAt(pipe.travelProgress)
        drawCircle(
            color = FrostingWhite.copy(alpha = 0.38f),
            radius = r * 1.24f,
            center = sample.position
        )
        drawCircle(
            color = rimColor.copy(alpha = 0.55f),
            radius = r * 1.26f,
            center = sample.position,
            style = Stroke(width = 6f)
        )
        // Bright sparkle aura around the bulge + trailing star
        drawCircle(
            color = HoneyGold.copy(alpha = 0.52f),
            radius = r * 1.44f,
            center = sample.position,
            style = Stroke(width = 4.5f)
        )
        val starOffset = Offset(
            sample.position.x + cos(time * 9f) * r * 0.95f,
            sample.position.y + sin(time * 9f) * r * 0.95f
        )
        drawCandyStar(starOffset, 12f, HoneyGold, FrostingWhite, time * 140f)
    }

    // Heavy bolted brass flange rings at coupling joints & flared tube ends!
    val jointCount = (pipe.totalLength / 280f).toInt().coerceIn(2, 7)
    for (j in 0..jointCount) {
        val t = j.toFloat() / jointCount
        val sample = pipe.sampleAt(t)
        val deg = sample.angleRad * 180f / PI.toFloat()
        val isEnd = j == 0 || j == jointCount
        rotate(degrees = deg, pivot = sample.position) {
            val w = if (isEnd) 34f else 28f
            val h = if (isEnd) r * 2.66f else r * 2.38f
            // Flange drop shadow
            drawRoundRect(
                color = Color(0x40261308),
                topLeft = Offset(sample.position.x - w * 0.5f + 2f, sample.position.y - h * 0.5f + 4f),
                size = Size(w, h),
                cornerRadius = CornerRadius(9f, 9f)
            )
            // Brushed antique brass body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFF0A8), HoneyGold, Color(0xFFC48210), Color(0xFF7D4B08))
                ),
                topLeft = Offset(sample.position.x - w * 0.5f, sample.position.y - h * 0.5f),
                size = Size(w, h),
                cornerRadius = CornerRadius(9f, 9f)
            )
            // Center groove seam separating bolted halves
            drawLine(
                color = Color(0xFF5A3405).copy(alpha = 0.65f),
                start = Offset(sample.position.x, sample.position.y - h * 0.48f),
                end = Offset(sample.position.x, sample.position.y + h * 0.48f),
                strokeWidth = 2.5f
            )
            // Top glossy bevel highlight
            drawRoundRect(
                color = FrostingWhite.copy(alpha = 0.52f),
                topLeft = Offset(sample.position.x - w * 0.36f, sample.position.y - h * 0.46f),
                size = Size(w * 0.72f, 6f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Dark bronze rounded outline
            drawRoundRect(
                color = Color(0xFF4A2A08),
                topLeft = Offset(sample.position.x - w * 0.5f, sample.position.y - h * 0.5f),
                size = Size(w, h),
                cornerRadius = CornerRadius(9f, 9f),
                style = Stroke(width = 4f)
            )
            // Heavy raised metallic bolt heads along both flange collars
            val boltRows = if (isEnd) listOf(-0.38f, -0.14f, 0.14f, 0.38f) else listOf(-0.36f, 0f, 0.36f)
            boltRows.forEach { ry ->
                val by = sample.position.y + h * ry
                listOf(-w * 0.24f, w * 0.24f).forEach { ox ->
                    val bx = sample.position.x + ox
                    drawCircle(Color(0xFF4A2A08), radius = 4.6f, center = Offset(bx, by))
                    drawCircle(Color(0xFFFFD866), radius = 3.2f, center = Offset(bx, by))
                    drawCircle(FrostingWhite.copy(alpha = 0.85f), radius = 1.2f, center = Offset(bx - 0.9f, by - 0.9f))
                }
            }
        }
    }

    // Intake glowing invitation ring arrow
    val intakeSample = pipe.sampleAt(0f)
    val intakeAngle = intakeSample.angleRad * 180f / PI.toFloat()
    val bob = sin(time * 5.2f) * 8f
    val arrowCenter = Offset(
        intakeSample.position.x - cos(intakeSample.angleRad) * (r * 0.9f + bob),
        intakeSample.position.y - sin(intakeSample.angleRad) * (r * 0.9f + bob)
    )
    rotate(degrees = intakeAngle, pivot = arrowCenter) {
        val chevron = Path().apply {
            moveTo(arrowCenter.x - 14f, arrowCenter.y - 16f)
            lineTo(arrowCenter.x + 12f, arrowCenter.y)
            lineTo(arrowCenter.x - 14f, arrowCenter.y + 16f)
        }
        drawPath(
            path = chevron,
            color = HoneyGoldDeep,
            style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = chevron,
            color = HoneyGold,
            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // Giant Shop Delivery Pipe cute striped awning sign at exit!
    if (pipe.def.isShopDelivery) {
        val ex = pipe.exitPos
        val badgeCenter = Offset(ex.x, (ex.y + 52f).coerceAtLeast(110f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(LavenderBright, LavenderPrimary)),
            topLeft = Offset(badgeCenter.x - 56f, badgeCenter.y - 26f),
            size = Size(112f, 52f),
            cornerRadius = CornerRadius(20f, 20f)
        )
        drawRoundRect(
            color = LavenderDeep,
            topLeft = Offset(badgeCenter.x - 56f, badgeCenter.y - 26f),
            size = Size(112f, 52f),
            cornerRadius = CornerRadius(20f, 20f),
            style = Stroke(width = 4f)
        )
        // Little striped awning icon inside badge
        val awningColors = listOf(FrostingWhite, StrawberryBright, FrostingWhite, StrawberryBright)
        awningColors.forEachIndexed { idx, c ->
            drawCircle(
                color = c,
                radius = 10f,
                center = Offset(badgeCenter.x - 27f + idx * 18f, badgeCenter.y - 4f)
            )
        }
        drawRoundRect(
            color = FrostingWhite,
            topLeft = Offset(badgeCenter.x - 32f, badgeCenter.y + 4f),
            size = Size(64f, 14f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}
