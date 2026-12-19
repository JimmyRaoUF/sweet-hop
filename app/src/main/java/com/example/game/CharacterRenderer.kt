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
import androidx.compose.ui.graphics.drawscope.translate
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CookieBrown
import com.example.ui.theme.CookieBrownDark
import com.example.ui.theme.CupcakeSponge
import com.example.ui.theme.CupcakeWrapper
import com.example.ui.theme.FrostingWhite
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDeep
import com.example.ui.theme.LavenderBright
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.PigletPink
import com.example.ui.theme.PigletPinkDark
import com.example.ui.theme.RedDress
import com.example.ui.theme.RedDressDark
import com.example.ui.theme.StrawberryTertiary
import com.example.ui.theme.WaffleTan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawBakeryCharacter(
    type: CharacterType,
    toppings: List<ToppingType>,
    centerX: Float,
    centerY: Float,
    radius: Float,
    rotationRad: Float = 0f,
    squashX: Float = 1f,
    squashY: Float = 1f,
    lookDirX: Float = 0f,
    lookDirY: Float = 0f,
    isBlinking: Boolean = false,
    isExcited: Boolean = false,
    frosting: FrostingColor = FrostingColor.LAVENDER,
    showFrosting: Boolean = true,
    bakeStage: BakeStage = BakeStage.GOLDEN_BAKED,
    breathPhase: Float = 0f,
    spriteAtlas: SpriteAtlas? = null,
    showContactShadow: Boolean = false
) {
    val puffScale = if (bakeStage == BakeStage.GOLDEN_BAKED) 1.0f else 0.90f
    val breath = sin(breathPhase) * 0.025f
    val claySprite = spriteAtlas?.pastryFor(type, bakeStage)

    if (showContactShadow) {
        drawOval(
            color = Color(0x45261308),
            topLeft = Offset(centerX - radius * 0.72f * squashX, centerY + radius * 0.76f),
            size = Size(radius * 1.44f * squashX, radius * 0.30f)
        )
    }

    translate(left = centerX, top = centerY) {
        rotate(degrees = (rotationRad * 180f / PI.toFloat()), pivot = Offset.Zero) {
            scale(scaleX = (squashX - breath) * puffScale, scaleY = (squashY + breath) * puffScale, pivot = Offset.Zero) {
                if (claySprite != null) {
                    // Draw 3D sculpted clay pastry keeping its painted face 100% crisp and clean!
                    val boxSize = radius * 2.18f
                    drawSpriteFit(
                        image = claySprite,
                        center = Offset.Zero,
                        maxWidth = boxSize,
                        maxHeight = boxSize
                    )
                    // Non-obscuring translucent glaze shimmer + tiny outer upper-edge drips only
                    if (showFrosting) {
                        drawClayGlazeEdgeOverlay(radius, frosting)
                    }
                    // Crisp top-arc toppings positioned cleanly above the clay face
                    if (toppings.isNotEmpty()) {
                        drawAttachedToppingsForClay(toppings, radius)
                    }
                } else {
                    when (type) {
                        CharacterType.GINGERBREAD -> drawGingerbread(radius, lookDirX, lookDirY, isBlinking, isExcited, frosting, showFrosting, bakeStage)
                        CharacterType.DONUT -> drawDonut(radius, lookDirX, lookDirY, isBlinking, isExcited, frosting, showFrosting, bakeStage)
                        CharacterType.PIGLET -> drawPiglet(radius, lookDirX, lookDirY, isBlinking, isExcited, frosting, showFrosting, bakeStage)
                        CharacterType.CUPCAKE -> drawCupcake(radius, lookDirX, lookDirY, isBlinking, isExcited, frosting, showFrosting, bakeStage)
                    }
                    if (toppings.isNotEmpty()) {
                        drawAttachedToppings(type, toppings, radius)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawClayGlazeEdgeOverlay(r: Float, frosting: FrostingColor) {
    // Soft translucent glossy sheen strictly across the upper rim — never covers eyes or mouth!
    drawArc(
        brush = Brush.verticalGradient(
            colors = listOf(frosting.color.copy(alpha = 0.56f), frosting.highlightColor.copy(alpha = 0.24f), Color.Transparent),
            startY = -r * 1.02f,
            endY = -r * 0.42f
        ),
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(-r * 0.84f, -r * 0.94f),
        size = Size(r * 1.68f, r * 1.12f),
        style = Stroke(width = r * 0.16f, cap = StrokeCap.Round)
    )
    // Bright thin top specular gloss arc
    drawArc(
        color = FrostingWhite.copy(alpha = 0.62f),
        startAngle = 216f,
        sweepAngle = 56f,
        useCenter = false,
        topLeft = Offset(-r * 0.74f, -r * 0.92f),
        size = Size(r * 1.48f, r * 0.92f),
        style = Stroke(width = r * 0.065f, cap = StrokeCap.Round)
    )
    // Tiny glossy edge drips tucked strictly on the upper outer shoulders
    val drips = listOf(
        Triple(-0.62f, -0.56f, 0.12f),
        Triple(-0.48f, -0.74f, 0.09f),
        Triple(0.50f, -0.72f, 0.10f),
        Triple(0.64f, -0.54f, 0.11f)
    )
    drips.forEach { (dx, dy, sizeFrac) ->
        val dr = r * sizeFrac
        drawOval(
            color = frosting.color.copy(alpha = 0.78f),
            topLeft = Offset(dx * r - dr * 0.55f, dy * r - dr * 0.6f),
            size = Size(dr * 1.1f, dr * 1.65f)
        )
        drawCircle(
            color = FrostingWhite.copy(alpha = 0.72f),
            radius = dr * 0.24f,
            center = Offset(dx * r - dr * 0.16f, dy * r - dr * 0.18f)
        )
    }
}

private fun DrawScope.drawAttachedToppingsForClay(toppings: List<ToppingType>, r: Float) {
    val crownY = -r * 0.90f
    toppings.forEachIndexed { index, topping ->
        val xShift = if (toppings.size >= 2) (if (index == 0) -r * 0.30f else r * 0.30f) else 0f
        when (topping) {
            ToppingType.PURPLE_SPRINKLES -> {
                val arcPts = listOf(
                    Triple(-0.56f, 0.16f, -32f),
                    Triple(-0.34f, -0.02f, -14f),
                    Triple(-0.10f, -0.10f, 18f),
                    Triple(0.14f, -0.08f, -24f),
                    Triple(0.38f, 0.02f, 28f),
                    Triple(0.58f, 0.18f, -20f)
                )
                arcPts.forEachIndexed { i, (sx, sy, deg) ->
                    val c = when (i % 3) {
                        0 -> Color(0xFFB388FF)
                        1 -> Color(0xFFFF85C0)
                        else -> HoneyGold
                    }
                    rotate(degrees = deg, pivot = Offset(sx * r, crownY + sy * r)) {
                        drawRoundRect(
                            color = c,
                            topLeft = Offset(sx * r - r * 0.095f, crownY + sy * r - r * 0.042f),
                            size = Size(r * 0.19f, r * 0.084f),
                            cornerRadius = CornerRadius(r * 0.042f, r * 0.042f)
                        )
                    }
                }
            }
            ToppingType.STRAWBERRY -> drawStrawberryTopping(Offset(xShift, crownY - r * 0.06f), r * 0.28f)
            ToppingType.STAR_CANDY -> drawCandyStar(Offset(xShift, crownY - r * 0.10f), r * 0.24f, HoneyGold, HoneyGoldDeep)
            ToppingType.WHIPPED_CREAM -> drawWhippedCreamSwirl(Offset(xShift, crownY - r * 0.04f), r * 0.28f)
            ToppingType.ICING_DRIZZLE -> {
                val drizzle = Path().apply {
                    moveTo(-r * 0.54f, crownY + r * 0.16f)
                    cubicTo(-r * 0.30f, crownY - r * 0.14f, -r * 0.10f, crownY + r * 0.06f, 0f, crownY - r * 0.04f)
                    cubicTo(r * 0.14f, crownY - r * 0.16f, r * 0.34f, crownY + r * 0.04f, r * 0.56f, crownY + r * 0.14f)
                }
                drawPath(drizzle, color = Color(0xFFFFC9DD).copy(alpha = 0.9f), style = Stroke(width = r * 0.11f, cap = StrokeCap.Round))
                drawPath(drizzle, color = FrostingWhite.copy(alpha = 0.95f), style = Stroke(width = r * 0.06f, cap = StrokeCap.Round))
            }
        }
    }
}

private fun DrawScope.drawGingerbread(
    r: Float,
    lookX: Float,
    lookY: Float,
    blinking: Boolean,
    excited: Boolean,
    frosting: FrostingColor,
    showFrosting: Boolean,
    bakeStage: BakeStage
) {
    val outline = Stroke(width = r * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val baseFill = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFF8E6C9) else CookieBrown
    val baseLight = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFFFF5E4) else Color(0xFFE5A46B)
    val rimDark = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFD1B38A) else CookieBrownDark

    // Arms with warm rounded cuffs
    drawLine(rimDark, Offset(-r * 0.88f, r * 0.04f), Offset(r * 0.88f, r * 0.04f), strokeWidth = r * 0.50f, cap = StrokeCap.Round)
    drawLine(baseFill, Offset(-r * 0.88f, r * 0.04f), Offset(r * 0.88f, r * 0.04f), strokeWidth = r * 0.37f, cap = StrokeCap.Round)
    drawLine(baseLight.copy(alpha = 0.65f), Offset(-r * 0.82f, -r * 0.03f), Offset(r * 0.82f, -r * 0.03f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)

    // Legs
    drawLine(rimDark, Offset(-r * 0.34f, r * 0.45f), Offset(-r * 0.42f, r * 0.84f), strokeWidth = r * 0.44f, cap = StrokeCap.Round)
    drawLine(rimDark, Offset(r * 0.34f, r * 0.45f), Offset(r * 0.42f, r * 0.84f), strokeWidth = r * 0.44f, cap = StrokeCap.Round)
    drawLine(baseFill, Offset(-r * 0.34f, r * 0.45f), Offset(-r * 0.42f, r * 0.84f), strokeWidth = r * 0.31f, cap = StrokeCap.Round)
    drawLine(baseFill, Offset(r * 0.34f, r * 0.45f), Offset(r * 0.42f, r * 0.84f), strokeWidth = r * 0.31f, cap = StrokeCap.Round)

    // Plump shaded body oval
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(baseLight, baseFill, if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFEED3AB) else Color(0xFFB36830)),
            center = Offset(-r * 0.16f, r * 0.12f),
            radius = r * 0.78f
        ),
        topLeft = Offset(-r * 0.56f, -r * 0.10f),
        size = Size(r * 1.12f, r * 0.88f)
    )
    drawOval(rimDark, Offset(-r * 0.56f, -r * 0.10f), Size(r * 1.12f, r * 0.88f), style = outline)

    if (showFrosting) {
        // Wavy royal icing cuffs
        drawLine(frosting.highlightColor, Offset(-r * 0.72f, -r * 0.11f), Offset(-r * 0.72f, r * 0.19f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
        drawLine(frosting.highlightColor, Offset(r * 0.72f, -r * 0.11f), Offset(r * 0.72f, r * 0.19f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
        drawLine(frosting.highlightColor, Offset(-r * 0.52f, r * 0.68f), Offset(-r * 0.28f, r * 0.72f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
        drawLine(frosting.highlightColor, Offset(r * 0.28f, r * 0.72f), Offset(r * 0.52f, r * 0.68f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)

        // Cute frosting bowtie right beneath head!
        val bowY = r * 0.04f
        drawOval(frosting.color, Offset(-r * 0.26f, bowY - r * 0.09f), Size(r * 0.24f, r * 0.18f))
        drawOval(frosting.color, Offset(r * 0.02f, bowY - r * 0.09f), Size(r * 0.24f, r * 0.18f))
        drawOval(frosting.darkColor, Offset(-r * 0.26f, bowY - r * 0.09f), Size(r * 0.24f, r * 0.18f), style = Stroke(r * 0.03f))
        drawOval(frosting.darkColor, Offset(r * 0.02f, bowY - r * 0.09f), Size(r * 0.24f, r * 0.18f), style = Stroke(r * 0.03f))
        drawCircle(frosting.highlightColor, radius = r * 0.075f, center = Offset(0f, bowY))
        drawCircle(frosting.darkColor, radius = r * 0.075f, center = Offset(0f, bowY), style = Stroke(r * 0.03f))

        // Glossy gumdrop buttons with highlight glints
        drawCircle(frosting.color, radius = r * 0.115f, center = Offset(0f, r * 0.30f))
        drawCircle(frosting.darkColor, radius = r * 0.115f, center = Offset(0f, r * 0.30f), style = Stroke(r * 0.035f))
        drawCircle(FrostingWhite.copy(alpha = 0.78f), radius = r * 0.038f, center = Offset(-r * 0.04f, r * 0.26f))
        drawCircle(MintSecondary, radius = r * 0.115f, center = Offset(0f, r * 0.56f))
        drawCircle(CocoaInk, radius = r * 0.115f, center = Offset(0f, r * 0.56f), style = Stroke(r * 0.035f))
        drawCircle(FrostingWhite.copy(alpha = 0.78f), radius = r * 0.038f, center = Offset(-r * 0.04f, r * 0.52f))
    }

    // Round shaded cookie head
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(baseLight, baseFill, if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFEED3AB) else Color(0xFFB36830)),
            center = Offset(-r * 0.20f, -r * 0.54f),
            radius = r * 0.85f
        ),
        radius = r * 0.60f,
        center = Offset(0f, -r * 0.34f)
    )
    drawCircle(rimDark, radius = r * 0.60f, center = Offset(0f, -r * 0.34f), style = outline)
    // Soft toasted top-left sheen
    drawArc(
        color = FrostingWhite.copy(alpha = 0.28f),
        startAngle = 205f,
        sweepAngle = 60f,
        useCenter = false,
        topLeft = Offset(-r * 0.50f, -r * 0.84f),
        size = Size(r * 1.0f, r * 1.0f),
        style = Stroke(width = r * 0.08f, cap = StrokeCap.Round)
    )

    if (showFrosting) {
        // Cute frosted hair wave across forehead!
        val crown = Path().apply {
            moveTo(-r * 0.48f, -r * 0.64f)
            quadraticTo(-r * 0.18f, -r * 0.98f, 0f, -r * 0.80f)
            quadraticTo(r * 0.22f, -r * 0.98f, r * 0.48f, -r * 0.64f)
            quadraticTo(r * 0.20f, -r * 0.55f, 0f, -r * 0.64f)
            quadraticTo(-r * 0.20f, -r * 0.55f, -r * 0.48f, -r * 0.64f)
            close()
        }
        drawPath(crown, frosting.color)
        drawPath(crown, frosting.highlightColor.copy(alpha = 0.55f), style = Stroke(r * 0.055f, cap = StrokeCap.Round))
        drawPath(crown, frosting.darkColor, style = Stroke(r * 0.045f))
    }

    drawCheeksAndFace(
        eyeY = -r * 0.40f,
        eyeSpacing = r * 0.23f,
        eyeRadius = r * 0.125f,
        mouthY = -r * 0.17f,
        lookX = lookX,
        lookY = lookY,
        blinking = blinking,
        excited = excited,
        cheekColor = Color(0xFFFF92AA)
    )
}

private fun DrawScope.drawDonut(
    r: Float,
    lookX: Float,
    lookY: Float,
    blinking: Boolean,
    excited: Boolean,
    frosting: FrostingColor,
    showFrosting: Boolean,
    bakeStage: BakeStage
) {
    val outline = Stroke(width = r * 0.085f)
    val doughLight = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFFFF8E8) else Color(0xFFFFDAA0)
    val doughColor = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFFFEBC6) else WaffleTan
    val doughDark = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFDFBE8C) else Color(0xFFD18E3C)

    // Plump shaded golden dough ring
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(doughLight, doughColor, doughDark),
            center = Offset(-r * 0.26f, -r * 0.30f),
            radius = r * 1.32f
        ),
        radius = r * 0.96f,
        center = Offset.Zero
    )
    drawCircle(color = CocoaInk, radius = r * 0.96f, center = Offset.Zero, style = outline)

    if (showFrosting) {
        // Wavy thick glossy frosting layer with soft drop shadow beneath drips
        val icingPath = Path().apply {
            val waves = 10
            for (i in 0..waves * 4) {
                val angle = (i.toFloat() / (waves * 4)) * (2f * PI.toFloat())
                val wave = if (sin(angle * 0.5f) > 0.1f) {
                    r * 0.72f + sin(angle * waves) * r * 0.08f
                } else {
                    r * 0.88f + sin(angle * 6f) * r * 0.06f
                }
                val x = cos(angle) * wave
                val y = sin(angle) * wave
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        // Subtle drip shadow
        translate(left = 0f, top = r * 0.06f) {
            drawPath(icingPath, color = CocoaInk.copy(alpha = 0.18f))
        }
        drawPath(
            path = icingPath,
            brush = Brush.radialGradient(
                colors = listOf(frosting.highlightColor, frosting.color, frosting.darkColor.copy(alpha = 0.90f)),
                center = Offset(-r * 0.28f, -r * 0.34f),
                radius = r * 1.25f
            )
        )
        drawPath(icingPath, color = frosting.darkColor, style = Stroke(width = r * 0.058f))

        // Crisp double glossy icing specular highlight arcs!
        drawArc(
            color = FrostingWhite.copy(alpha = 0.76f),
            startAngle = 195f,
            sweepAngle = 58f,
            useCenter = false,
            topLeft = Offset(-r * 0.72f, -r * 0.72f),
            size = Size(r * 1.44f, r * 1.44f),
            style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
        )
        drawCircle(FrostingWhite.copy(alpha = 0.85f), radius = r * 0.065f, center = Offset(-r * 0.20f, -r * 0.69f))
    } else {
        // Plain warm baked dough highlight ring before frosting shower!
        drawArc(
            color = Color(0xFFFFF2D4).copy(alpha = 0.78f),
            startAngle = 195f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(-r * 0.68f, -r * 0.68f),
            size = Size(r * 1.36f, r * 1.36f),
            style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
        )
    }

    // Donut hole with soft inner depth bevel
    drawCircle(color = doughDark.copy(alpha = 0.7f), radius = r * 0.31f, center = Offset(0f, r * 0.12f))
    drawCircle(color = Color(0xFFFFF4E8), radius = r * 0.22f, center = Offset(0f, r * 0.12f))
    drawArc(
        color = CocoaInk.copy(alpha = 0.18f),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(-r * 0.22f, -r * 0.08f),
        size = Size(r * 0.44f, r * 0.44f),
        style = Stroke(r * 0.06f)
    )
    drawCircle(color = CocoaInk, radius = r * 0.22f, center = Offset(0f, r * 0.12f), style = Stroke(r * 0.065f))

    drawCheeksAndFace(
        eyeY = -r * 0.38f,
        eyeSpacing = r * 0.28f,
        eyeRadius = r * 0.142f,
        mouthY = -r * 0.22f,
        lookX = lookX,
        lookY = lookY,
        blinking = blinking,
        excited = excited,
        cheekColor = Color(0xFFFF8CB2)
    )
}

private fun DrawScope.drawPiglet(
    r: Float,
    lookX: Float,
    lookY: Float,
    blinking: Boolean,
    excited: Boolean,
    frosting: FrostingColor,
    showFrosting: Boolean,
    bakeStage: BakeStage
) {
    val outline = Stroke(width = r * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val bodyPink = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFFFE5EE) else PigletPink
    val lightPink = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFFFF6FA) else Color(0xFFFFD6E3)
    val darkPink = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFDFB0C1) else PigletPinkDark

    // Curly tail
    val tail = Path().apply {
        moveTo(-r * 0.66f, r * 0.34f)
        cubicTo(-r * 0.96f, r * 0.26f, -r * 0.98f, r * 0.04f, -r * 0.78f, r * 0.10f)
        cubicTo(-r * 0.66f, r * 0.14f, -r * 0.76f, r * 0.30f, -r * 0.92f, r * 0.24f)
    }
    drawPath(tail, color = darkPink, style = Stroke(width = r * 0.10f, cap = StrokeCap.Round))

    // Little rounded legs & tiny dark-cocoa hoof shoes
    drawLine(CocoaInk, Offset(-r * 0.25f, r * 0.72f), Offset(-r * 0.25f, r * 0.90f), strokeWidth = r * 0.19f, cap = StrokeCap.Round)
    drawLine(CocoaInk, Offset(r * 0.25f, r * 0.72f), Offset(r * 0.25f, r * 0.90f), strokeWidth = r * 0.19f, cap = StrokeCap.Round)
    drawLine(bodyPink, Offset(-r * 0.25f, r * 0.72f), Offset(-r * 0.25f, r * 0.85f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
    drawLine(bodyPink, Offset(r * 0.25f, r * 0.72f), Offset(r * 0.25f, r * 0.85f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)

    // Cute little shaded red dress with lace dots
    val dressPath = Path().apply {
        moveTo(-r * 0.48f, r * 0.02f)
        lineTo(r * 0.48f, r * 0.02f)
        quadraticTo(r * 0.74f, r * 0.56f, r * 0.70f, r * 0.76f)
        quadraticTo(0f, r * 0.86f, -r * 0.70f, r * 0.76f)
        quadraticTo(-r * 0.74f, r * 0.56f, -r * 0.48f, r * 0.02f)
        close()
    }
    drawPath(
        path = dressPath,
        brush = Brush.verticalGradient(listOf(Color(0xFFFF6B7A), RedDress, RedDressDark.copy(alpha = 0.92f)))
    )
    drawPath(dressPath, color = RedDressDark, style = outline)
    // Scalloped white lace trim across hem
    listOf(-0.46f, -0.23f, 0f, 0.23f, 0.46f).forEach { dx ->
        drawCircle(FrostingWhite.copy(alpha = 0.90f), radius = r * 0.068f, center = Offset(dx * r, r * (0.71f - kotlin.math.abs(dx) * 0.08f)))
    }
    // Dainty collar bow
    drawOval(FrostingWhite.copy(alpha = 0.95f), Offset(-r * 0.18f, r * 0.14f), Size(r * 0.16f, r * 0.12f))
    drawOval(FrostingWhite.copy(alpha = 0.95f), Offset(r * 0.02f, r * 0.14f), Size(r * 0.16f, r * 0.12f))
    drawCircle(HoneyGold, radius = r * 0.055f, center = Offset(0f, r * 0.20f))

    // Arms
    drawLine(darkPink, Offset(-r * 0.45f, r * 0.16f), Offset(-r * 0.78f, r * 0.28f), strokeWidth = r * 0.22f, cap = StrokeCap.Round)
    drawLine(darkPink, Offset(r * 0.45f, r * 0.16f), Offset(r * 0.78f, r * 0.28f), strokeWidth = r * 0.22f, cap = StrokeCap.Round)
    drawLine(bodyPink, Offset(-r * 0.45f, r * 0.16f), Offset(-r * 0.78f, r * 0.28f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    drawLine(bodyPink, Offset(r * 0.45f, r * 0.16f), Offset(r * 0.78f, r * 0.28f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)

    // Ears with soft inner pink triangles
    val leftEar = Path().apply {
        moveTo(-r * 0.48f, -r * 0.56f)
        quadraticTo(-r * 0.64f, -r * 1.04f, -r * 0.20f, -r * 0.78f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(r * 0.48f, -r * 0.56f)
        quadraticTo(r * 0.64f, -r * 1.04f, r * 0.20f, -r * 0.78f)
        close()
    }
    drawPath(leftEar, color = bodyPink)
    drawPath(leftEar, color = darkPink, style = outline)
    drawPath(rightEar, color = bodyPink)
    drawPath(rightEar, color = darkPink, style = outline)
    drawCircle(Color(0xFFFF8DB0), radius = r * 0.10f, center = Offset(-r * 0.38f, -r * 0.76f))
    drawCircle(Color(0xFFFF8DB0), radius = r * 0.10f, center = Offset(r * 0.38f, -r * 0.76f))

    // Velvety shaded round head
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(lightPink, bodyPink, Color(0xFFF299B6)),
            center = Offset(-r * 0.22f, -r * 0.52f),
            radius = r * 0.96f
        ),
        topLeft = Offset(-r * 0.68f, -r * 0.80f),
        size = Size(r * 1.36f, r * 1.02f)
    )
    drawOval(darkPink, Offset(-r * 0.68f, -r * 0.80f), Size(r * 1.36f, r * 1.02f), style = outline)

    // Cute frosting headband ribbon once frosted!
    if (showFrosting) {
        drawArc(
            color = frosting.color,
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(-r * 0.54f, -r * 0.82f),
            size = Size(r * 1.08f, r * 0.58f),
            style = Stroke(width = r * 0.14f, cap = StrokeCap.Round)
        )
        drawArc(
            color = frosting.highlightColor.copy(alpha = 0.7f),
            startAngle = 215f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = Offset(-r * 0.50f, -r * 0.82f),
            size = Size(r * 1.0f, r * 0.52f),
            style = Stroke(width = r * 0.06f, cap = StrokeCap.Round)
        )
    }

    // Glossy plump snout
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFB0C8), Color(0xFFFF86AA))),
        topLeft = Offset(-r * 0.28f, -r * 0.30f),
        size = Size(r * 0.56f, r * 0.34f)
    )
    drawOval(darkPink, Offset(-r * 0.28f, -r * 0.30f), Size(r * 0.56f, r * 0.34f), style = Stroke(r * 0.055f))
    drawOval(CocoaInk, Offset(-r * 0.14f, -r * 0.20f), Size(r * 0.09f, r * 0.13f))
    drawOval(CocoaInk, Offset(r * 0.05f, -r * 0.20f), Size(r * 0.09f, r * 0.13f))
    drawCircle(FrostingWhite.copy(alpha = 0.75f), radius = r * 0.045f, center = Offset(-r * 0.14f, -r * 0.23f))

    drawCheeksAndFace(
        eyeY = -r * 0.44f,
        eyeSpacing = r * 0.28f,
        eyeRadius = r * 0.128f,
        mouthY = r * 0.10f,
        lookX = lookX,
        lookY = lookY,
        blinking = blinking,
        excited = excited,
        cheekColor = Color(0xFFFF7AA2)
    )
}

private fun DrawScope.drawCupcake(
    r: Float,
    lookX: Float,
    lookY: Float,
    blinking: Boolean,
    excited: Boolean,
    frosting: FrostingColor,
    showFrosting: Boolean,
    bakeStage: BakeStage
) {
    val outline = Stroke(width = r * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val spongeLight = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFFFFBF0) else Color(0xFFFFECC9)
    val spongeColor = if (bakeStage == BakeStage.RAW_DOUGH) Color(0xFFFFF0D2) else CupcakeSponge

    // Fluted shaded mint cupcake wrapper
    val wrapper = Path().apply {
        moveTo(-r * 0.72f, r * 0.04f)
        lineTo(r * 0.72f, r * 0.04f)
        lineTo(r * 0.52f, r * 0.86f)
        quadraticTo(0f, r * 0.96f, -r * 0.52f, r * 0.86f)
        close()
    }
    drawPath(
        path = wrapper,
        brush = Brush.verticalGradient(listOf(Color(0xFFC4F7E8), CupcakeWrapper, Color(0xFF72CBB3)))
    )
    drawPath(wrapper, color = MintSecondary, style = outline)
    drawLine(MintSecondary.copy(alpha = 0.55f), Offset(-r * 0.36f, r * 0.10f), Offset(-r * 0.26f, r * 0.82f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
    drawLine(MintSecondary.copy(alpha = 0.55f), Offset(0f, r * 0.10f), Offset(0f, r * 0.86f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
    drawLine(MintSecondary.copy(alpha = 0.55f), Offset(r * 0.36f, r * 0.10f), Offset(r * 0.26f, r * 0.82f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)

    // Golden sponge mound
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(spongeLight, spongeColor)),
        topLeft = Offset(-r * 0.78f, -r * 0.10f),
        size = Size(r * 1.56f, r * 0.28f),
        cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
    )

    if (showFrosting) {
        // Fluffy swirled shaded frosting crown!
        val swirlPath = Path().apply {
            moveTo(-r * 0.82f, -r * 0.06f)
            quadraticTo(-r * 0.88f, -r * 0.44f, -r * 0.48f, -r * 0.52f)
            quadraticTo(-r * 0.34f, -r * 0.94f, r * 0.04f, -r * 0.92f)
            quadraticTo(r * 0.38f, -r * 0.88f, r * 0.48f, -r * 0.52f)
            quadraticTo(r * 0.88f, -r * 0.44f, r * 0.82f, -r * 0.06f)
            quadraticTo(r * 0.40f, r * 0.14f, 0f, r * 0.08f)
            quadraticTo(-r * 0.40f, r * 0.14f, -r * 0.82f, -r * 0.06f)
            close()
        }
        drawPath(
            path = swirlPath,
            brush = Brush.verticalGradient(listOf(frosting.highlightColor, frosting.color, frosting.darkColor.copy(alpha = 0.88f)))
        )
        drawPath(swirlPath, color = frosting.darkColor, style = outline)
        drawArc(
            color = FrostingWhite.copy(alpha = 0.76f),
            startAngle = 200f,
            sweepAngle = 68f,
            useCenter = false,
            topLeft = Offset(-r * 0.44f, -r * 0.76f),
            size = Size(r * 0.88f, r * 0.62f),
            style = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
        )
    } else {
        // Plain pale raw dough or golden baked muffin dome before frosting!
        drawOval(
            brush = Brush.radialGradient(listOf(spongeLight, spongeColor), Offset(-r * 0.2f, -r * 0.4f), r * 0.9f),
            topLeft = Offset(-r * 0.76f, -r * 0.64f),
            size = Size(r * 1.52f, r * 0.84f)
        )
        drawOval(CookieBrownDark.copy(alpha = 0.65f), Offset(-r * 0.76f, -r * 0.64f), Size(r * 1.52f, r * 0.84f), style = outline)
    }

    drawCheeksAndFace(
        eyeY = r * 0.28f,
        eyeSpacing = r * 0.26f,
        eyeRadius = r * 0.128f,
        mouthY = r * 0.52f,
        lookX = lookX,
        lookY = lookY,
        blinking = blinking,
        excited = excited,
        cheekColor = Color(0xFFFF8CB0)
    )
}

private fun DrawScope.drawCheeksAndFace(
    eyeY: Float,
    eyeSpacing: Float,
    eyeRadius: Float,
    mouthY: Float,
    lookX: Float,
    lookY: Float,
    blinking: Boolean,
    excited: Boolean,
    cheekColor: Color
) {
    // Soft glowing rosy cheeks
    drawOval(cheekColor.copy(alpha = 0.35f), Offset(-eyeSpacing - eyeRadius * 1.65f, eyeY + eyeRadius * 0.35f), Size(eyeRadius * 1.75f, eyeRadius * 1.02f))
    drawOval(cheekColor.copy(alpha = 0.72f), Offset(-eyeSpacing - eyeRadius * 1.40f, eyeY + eyeRadius * 0.48f), Size(eyeRadius * 1.25f, eyeRadius * 0.72f))
    drawOval(cheekColor.copy(alpha = 0.35f), Offset(eyeSpacing - eyeRadius * 0.10f, eyeY + eyeRadius * 0.35f), Size(eyeRadius * 1.75f, eyeRadius * 1.02f))
    drawOval(cheekColor.copy(alpha = 0.72f), Offset(eyeSpacing + eyeRadius * 0.15f, eyeY + eyeRadius * 0.48f), Size(eyeRadius * 1.25f, eyeRadius * 0.72f))

    val pupilOffset = Offset(lookX * eyeRadius * 0.30f, lookY * eyeRadius * 0.26f)
    listOf(-eyeSpacing, eyeSpacing).forEach { ex ->
        if (blinking) {
            drawArc(CocoaInk, 10f, 160f, false, Offset(ex - eyeRadius, eyeY - eyeRadius * 0.4f), Size(eyeRadius * 2f, eyeRadius * 1.1f), style = Stroke(eyeRadius * 0.44f, cap = StrokeCap.Round))
        } else {
            // Subtle eyebrow lift when excited!
            if (excited) {
                drawArc(
                    CocoaInk.copy(alpha = 0.75f),
                    205f,
                    130f,
                    false,
                    Offset(ex - eyeRadius * 0.85f, eyeY - eyeRadius * 1.68f),
                    Size(eyeRadius * 1.70f, eyeRadius * 0.85f),
                    style = Stroke(eyeRadius * 0.24f, cap = StrokeCap.Round)
                )
            }
            drawCircle(FrostingWhite, radius = eyeRadius * 1.10f, center = Offset(ex, eyeY))
            drawCircle(CocoaInk, radius = eyeRadius * (if (excited) 0.80f else 0.73f), center = Offset(ex, eyeY) + pupilOffset)
            // Twin glossy catchlights for storybook charm
            drawCircle(FrostingWhite, radius = eyeRadius * 0.30f, center = Offset(ex - eyeRadius * 0.24f, eyeY - eyeRadius * 0.28f) + pupilOffset * 0.35f)
            drawCircle(FrostingWhite, radius = eyeRadius * 0.15f, center = Offset(ex + eyeRadius * 0.24f, eyeY + eyeRadius * 0.22f) + pupilOffset * 0.35f)
        }
    }

    if (excited) {
        val mouthPath = Path().apply {
            moveTo(-eyeSpacing * 0.44f, mouthY - eyeRadius * 0.15f)
            quadraticTo(0f, mouthY + eyeRadius * 1.25f, eyeSpacing * 0.44f, mouthY - eyeRadius * 0.15f)
            close()
        }
        drawPath(mouthPath, color = CocoaInk)
        drawArc(StrawberryTertiary, 10f, 160f, true, Offset(-eyeSpacing * 0.25f, mouthY + eyeRadius * 0.1f), Size(eyeSpacing * 0.50f, eyeRadius * 0.52f))
    } else {
        drawArc(CocoaInk, 18f, 144f, false, Offset(-eyeSpacing * 0.48f, mouthY - eyeRadius * 0.58f), Size(eyeSpacing * 0.96f, eyeRadius * 0.96f), style = Stroke(eyeRadius * 0.36f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawAttachedToppings(
    type: CharacterType,
    toppings: List<ToppingType>,
    r: Float
) {
    val crownY = when (type) {
        CharacterType.GINGERBREAD -> -r * 0.88f
        CharacterType.DONUT -> -r * 0.82f
        CharacterType.PIGLET -> -r * 0.78f
        CharacterType.CUPCAKE -> -r * 0.86f
    }

    toppings.forEachIndexed { index, topping ->
        val xShift = if (toppings.size == 2) (if (index == 0) -r * 0.24f else r * 0.24f) else 0f
        when (topping) {
            ToppingType.PURPLE_SPRINKLES -> {
                val sprinkles = listOf(
                    Triple(-0.42f, 0.16f, -25f),
                    Triple(-0.18f, 0.06f, 20f),
                    Triple(0.08f, 0.04f, -35f),
                    Triple(0.30f, 0.12f, 30f),
                    Triple(0.46f, 0.24f, -15f),
                    Triple(-0.04f, 0.20f, 65f)
                )
                sprinkles.forEachIndexed { i, (sx, sy, angle) ->
                    val c = when (i % 3) {
                        0 -> Color(0xFF9C6BE8)
                        1 -> Color(0xFFFF78C4)
                        else -> Color(0xFFCFA8FF)
                    }
                    rotate(degrees = angle, pivot = Offset(sx * r, crownY + sy * r)) {
                        drawRoundRect(
                            color = c,
                            topLeft = Offset(sx * r - r * 0.11f, crownY + sy * r - r * 0.045f),
                            size = Size(r * 0.22f, r * 0.09f),
                            cornerRadius = CornerRadius(r * 0.05f, r * 0.05f)
                        )
                    }
                }
            }
            ToppingType.STRAWBERRY -> drawStrawberryTopping(Offset(xShift, crownY - r * 0.08f), r * 0.34f)
            ToppingType.STAR_CANDY -> drawCandyStar(Offset(xShift, crownY - r * 0.12f), r * 0.30f, HoneyGold, HoneyGoldDeep)
            ToppingType.WHIPPED_CREAM -> drawWhippedCreamSwirl(Offset(xShift, crownY - r * 0.08f), r * 0.36f)
            ToppingType.ICING_DRIZZLE -> {
                val drizzle = Path().apply {
                    moveTo(-r * 0.50f, crownY + r * 0.24f)
                    cubicTo(-r * 0.28f, crownY - r * 0.04f, -r * 0.10f, crownY + r * 0.36f, 0f, crownY + r * 0.14f)
                    cubicTo(r * 0.12f, crownY - r * 0.04f, r * 0.26f, crownY + r * 0.34f, r * 0.50f, crownY + r * 0.18f)
                }
                drawPath(drizzle, color = Color(0xFFFFC9DD), style = Stroke(width = r * 0.15f, cap = StrokeCap.Round))
                drawPath(drizzle, color = FrostingWhite, style = Stroke(width = r * 0.09f, cap = StrokeCap.Round))
                drawCircle(Color(0xFFFFA8C2), radius = r * 0.06f, center = Offset(-r * 0.24f, crownY + r * 0.10f))
                drawCircle(Color(0xFF7BE0C3), radius = r * 0.06f, center = Offset(r * 0.22f, crownY + r * 0.12f))
            }
        }
    }
}

fun DrawScope.drawStrawberryTopping(center: Offset, size: Float) {
    val body = Path().apply {
        moveTo(center.x, center.y + size * 0.92f)
        cubicTo(center.x - size * 0.95f, center.y + size * 0.25f, center.x - size * 0.85f, center.y - size * 0.75f, center.x, center.y - size * 0.58f)
        cubicTo(center.x + size * 0.85f, center.y - size * 0.75f, center.x + size * 0.95f, center.y + size * 0.25f, center.x, center.y + size * 0.92f)
        close()
    }
    drawPath(body, color = RedDress)
    drawPath(body, color = RedDressDark, style = Stroke(width = size * 0.12f))
    drawCircle(HoneyGold, radius = size * 0.075f, center = Offset(center.x - size * 0.28f, center.y + size * 0.02f))
    drawCircle(HoneyGold, radius = size * 0.075f, center = Offset(center.x + size * 0.26f, center.y - size * 0.02f))
    drawCircle(HoneyGold, radius = size * 0.075f, center = Offset(center.x, center.y + size * 0.34f))
    drawOval(MintSecondary, topLeft = Offset(center.x - size * 0.55f, center.y - size * 0.88f), size = Size(size * 0.56f, size * 0.36f))
    drawOval(MintSecondary, topLeft = Offset(center.x - size * 0.02f, center.y - size * 0.88f), size = Size(size * 0.56f, size * 0.36f))
    drawOval(Color(0xFF2A8B74), topLeft = Offset(center.x - size * 0.14f, center.y - size * 1.02f), size = Size(size * 0.28f, size * 0.38f))
}

fun DrawScope.drawCandyStar(
    center: Offset,
    outerRadius: Float,
    fillColor: Color = HoneyGold,
    strokeColor: Color = HoneyGoldDeep,
    rotationDeg: Float = 0f
) {
    val path = Path()
    val innerRadius = outerRadius * 0.48f
    val points = 5
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (i * PI / points - PI / 2.0 + rotationDeg * PI / 180.0)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = fillColor)
    drawPath(path, color = strokeColor, style = Stroke(width = outerRadius * 0.14f, join = StrokeJoin.Round))
    drawCircle(FrostingWhite.copy(alpha = 0.8f), radius = outerRadius * 0.16f, center = Offset(center.x - outerRadius * 0.20f, center.y - outerRadius * 0.20f))
}

fun DrawScope.drawToppingBadgeIcon(topping: ToppingType, center: Offset, radius: Float) {
    when (topping) {
        ToppingType.PURPLE_SPRINKLES -> {
            val pts = listOf(
                Triple(-0.42f, -0.35f, -30f),
                Triple(0.28f, -0.30f, 35f),
                Triple(-0.08f, 0.02f, -15f),
                Triple(-0.35f, 0.38f, 45f),
                Triple(0.32f, 0.36f, -40f)
            )
            pts.forEachIndexed { idx, (px, py, deg) ->
                val color = when (idx % 3) {
                    0 -> Color(0xFF9C6BE8)
                    1 -> Color(0xFFFF78C4)
                    else -> MintSecondary
                }
                rotate(degrees = deg, pivot = Offset(center.x + px * radius, center.y + py * radius)) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(center.x + px * radius - radius * 0.28f, center.y + py * radius - radius * 0.11f),
                        size = Size(radius * 0.56f, radius * 0.22f),
                        cornerRadius = CornerRadius(radius * 0.12f, radius * 0.12f)
                    )
                }
            }
        }
        ToppingType.STRAWBERRY -> drawStrawberryTopping(Offset(center.x, center.y + radius * 0.10f), radius * 0.82f)
        ToppingType.STAR_CANDY -> drawCandyStar(center, radius * 0.88f, HoneyGold, HoneyGoldDeep)
        ToppingType.WHIPPED_CREAM -> drawWhippedCreamSwirl(Offset(center.x, center.y + radius * 0.12f), radius * 0.88f)
        ToppingType.ICING_DRIZZLE -> {
            val p = Path().apply {
                moveTo(center.x - radius * 0.72f, center.y + radius * 0.16f)
                cubicTo(center.x - radius * 0.34f, center.y - radius * 0.66f, center.x - radius * 0.04f, center.y + radius * 0.66f, center.x + radius * 0.18f, center.y - radius * 0.14f)
                cubicTo(center.x + radius * 0.36f, center.y - radius * 0.62f, center.x + radius * 0.58f, center.y + radius * 0.38f, center.x + radius * 0.72f, center.y - radius * 0.04f)
            }
            drawPath(p, color = StrawberryTertiary, style = Stroke(width = radius * 0.34f, cap = StrokeCap.Round))
            drawPath(p, color = FrostingWhite, style = Stroke(width = radius * 0.20f, cap = StrokeCap.Round))
            drawCircle(LavenderBright, radius = radius * 0.14f, center = Offset(center.x - radius * 0.32f, center.y - radius * 0.28f))
            drawCircle(HoneyGold, radius = radius * 0.13f, center = Offset(center.x + radius * 0.24f, center.y + radius * 0.24f))
        }
    }
}

fun DrawScope.drawWhippedCreamSwirl(center: Offset, size: Float) {
    drawOval(FrostingWhite, Offset(center.x - size * 0.90f, center.y - size * 0.10f), Size(size * 1.80f, size * 0.62f))
    drawOval(Color(0xFFD6C2FA), Offset(center.x - size * 0.90f, center.y - size * 0.10f), Size(size * 1.80f, size * 0.62f), style = Stroke(size * 0.12f))
    drawOval(FrostingWhite, Offset(center.x - size * 0.62f, center.y - size * 0.50f), Size(size * 1.24f, size * 0.54f))
    drawOval(Color(0xFFD6C2FA), Offset(center.x - size * 0.62f, center.y - size * 0.50f), Size(size * 1.24f, size * 0.54f), style = Stroke(size * 0.10f))
    val tip = Path().apply {
        moveTo(center.x - size * 0.32f, center.y - size * 0.42f)
        quadraticTo(center.x - size * 0.10f, center.y - size * 1.04f, center.x + size * 0.26f, center.y - size * 0.88f)
        quadraticTo(center.x + size * 0.18f, center.y - size * 0.56f, center.x + size * 0.32f, center.y - size * 0.42f)
        close()
    }
    drawPath(tip, FrostingWhite)
    drawPath(tip, Color(0xFFD6C2FA), style = Stroke(size * 0.09f))
}
