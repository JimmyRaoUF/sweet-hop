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
import com.example.ui.theme.FrostingWhite
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LavenderBright
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.MintBright
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.PigletPink
import com.example.ui.theme.PigletPinkDark
import com.example.ui.theme.RedDress
import com.example.ui.theme.RedDressDark
import com.example.ui.theme.StrawberryTertiary
import kotlin.math.sin

/**
 * Draws the 4 adorable animal customers behind the bakery storefront counter:
 * 1. Cheerful pink piglet in a red dress
 * 2. Lavender-bow bunny
 * 3. Friendly little bear
 * 4. Fluffy fox
 */
fun DrawScope.drawCustomer(
    type: CustomerType,
    centerX: Float,
    centerY: Float,
    sizeRadius: Float,
    wavePhase: Float = 0f,
    happyJump: Float = 0f,
    isBlinking: Boolean = false,
    isExcited: Boolean = false,
    lookDirX: Float = 0f,
    lookDirY: Float = 0f,
    breathPhase: Float = 0f
) {
    val jumpOffset = -happyJump * sizeRadius * 0.42f
    val breath = sin(breathPhase) * 0.025f
    val squashX = 1f - breath + (if (happyJump > 0.6f) -0.08f else 0.045f * happyJump)
    val squashY = 1f + breath + (if (happyJump > 0.6f) 0.10f else -0.045f * happyJump)

    translate(left = centerX, top = centerY + jumpOffset) {
        scale(scaleX = squashX, scaleY = squashY, pivot = Offset(0f, sizeRadius * 0.8f)) {
            when (type) {
                CustomerType.PIGLET -> drawPigletCustomer(sizeRadius, wavePhase, isBlinking, isExcited, lookDirX, lookDirY)
                CustomerType.BUNNY -> drawBunnyCustomer(sizeRadius, wavePhase, isBlinking, isExcited, lookDirX, lookDirY)
                CustomerType.BEAR -> drawBearCustomer(sizeRadius, wavePhase, isBlinking, isExcited, lookDirX, lookDirY)
                CustomerType.FOX -> drawFoxCustomer(sizeRadius, wavePhase, isBlinking, isExcited, lookDirX, lookDirY)
            }
        }
    }
}

private fun DrawScope.drawPigletCustomer(
    r: Float,
    wavePhase: Float,
    blinking: Boolean,
    excited: Boolean,
    lookX: Float,
    lookY: Float
) {
    val outline = Stroke(width = r * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val waveDeg = sin(wavePhase) * 24f - 28f

    // Waving right arm!
    rotate(degrees = waveDeg, pivot = Offset(r * 0.44f, r * 0.34f)) {
        drawLine(PigletPinkDark, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.88f, -r * 0.08f), strokeWidth = r * 0.28f, cap = StrokeCap.Round)
        drawLine(PigletPink, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.88f, -r * 0.08f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
    }
    // Resting left arm
    drawLine(PigletPinkDark, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.26f, cap = StrokeCap.Round)
    drawLine(PigletPink, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.17f, cap = StrokeCap.Round)

    // Shaded Red A-line dress torso
    val dress = Path().apply {
        moveTo(-r * 0.48f, r * 0.16f)
        lineTo(r * 0.48f, r * 0.16f)
        quadraticTo(r * 0.78f, r * 0.72f, r * 0.74f, r * 1.02f)
        lineTo(-r * 0.74f, r * 1.02f)
        quadraticTo(-r * 0.78f, r * 0.72f, -r * 0.48f, r * 0.16f)
        close()
    }
    drawPath(dress, Brush.verticalGradient(listOf(Color(0xFFFF6D7D), RedDress, RedDressDark.copy(alpha = 0.90f))))
    drawPath(dress, RedDressDark, style = outline)
    // Cute white collar & gold button
    drawCircle(FrostingWhite.copy(alpha = 0.9f), radius = r * 0.08f, center = Offset(-r * 0.16f, r * 0.28f))
    drawCircle(FrostingWhite.copy(alpha = 0.9f), radius = r * 0.08f, center = Offset(r * 0.16f, r * 0.28f))
    drawCircle(HoneyGold, radius = r * 0.055f, center = Offset(0f, r * 0.34f))

    // Floppy ears with inner pink
    val leftEar = Path().apply {
        moveTo(-r * 0.46f, -r * 0.42f)
        quadraticTo(-r * 0.78f, -r * 0.94f, -r * 0.16f, -r * 0.68f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(r * 0.46f, -r * 0.42f)
        quadraticTo(r * 0.78f, -r * 0.94f, r * 0.16f, -r * 0.68f)
        close()
    }
    drawPath(leftEar, PigletPink); drawPath(leftEar, PigletPinkDark, style = outline)
    drawPath(rightEar, PigletPink); drawPath(rightEar, PigletPinkDark, style = outline)
    drawCircle(Color(0xFFFF8DB0), radius = r * 0.10f, center = Offset(-r * 0.40f, -r * 0.64f))
    drawCircle(Color(0xFFFF8DB0), radius = r * 0.10f, center = Offset(r * 0.40f, -r * 0.64f))

    // Shaded plump pink head
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFFFFD6E3), PigletPink, Color(0xFFF296B5)), Offset(-r * 0.22f, -r * 0.46f), r * 0.96f),
        topLeft = Offset(-r * 0.68f, -r * 0.72f),
        size = Size(r * 1.36f, r * 1.00f)
    )
    drawOval(PigletPinkDark, Offset(-r * 0.68f, -r * 0.72f), Size(r * 1.36f, r * 1.00f), style = outline)

    // Glossy snout
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFFB2C8), Color(0xFFFF84AA))), Offset(-r * 0.25f, -r * 0.24f), Size(r * 0.50f, r * 0.30f))
    drawOval(PigletPinkDark, Offset(-r * 0.25f, -r * 0.24f), Size(r * 0.50f, r * 0.30f), style = Stroke(r * 0.045f))
    drawOval(CocoaInk, Offset(-r * 0.13f, -r * 0.15f), Size(r * 0.08f, r * 0.12f))
    drawOval(CocoaInk, Offset(r * 0.05f, -r * 0.15f), Size(r * 0.08f, r * 0.12f))

    drawCustomerEyesAndCheeks(r, eyeY = -r * 0.38f, spacing = r * 0.27f, blinking = blinking, excited = excited, mouthY = r * 0.12f, lookX = lookX, lookY = lookY)
}

private fun DrawScope.drawBunnyCustomer(
    r: Float,
    wavePhase: Float,
    blinking: Boolean,
    excited: Boolean,
    lookX: Float,
    lookY: Float
) {
    val fur = Color(0xFFFFF8FF)
    val furShade = Color(0xFFEBE0FA)
    val furOutline = Color(0xFFB398DC)
    val outline = Stroke(width = r * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val waveDeg = sin(wavePhase) * 24f - 28f

    // Waving right paw
    rotate(degrees = waveDeg, pivot = Offset(r * 0.44f, r * 0.34f)) {
        drawLine(furOutline, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.86f, -r * 0.10f), strokeWidth = r * 0.28f, cap = StrokeCap.Round)
        drawLine(fur, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.86f, -r * 0.10f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
    }
    drawLine(furOutline, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.26f, cap = StrokeCap.Round)
    drawLine(fur, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.17f, cap = StrokeCap.Round)

    // Lavender apron cardigan body
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(LavenderBright, LavenderPrimary)),
        topLeft = Offset(-r * 0.54f, r * 0.16f),
        size = Size(r * 1.08f, r * 0.88f),
        cornerRadius = CornerRadius(r * 0.34f, r * 0.34f)
    )
    drawRoundRect(LavenderDeep, Offset(-r * 0.54f, r * 0.16f), Size(r * 1.08f, r * 0.88f), CornerRadius(r * 0.34f, r * 0.34f), style = outline)

    // Tall bunny ears with gentle sway
    listOf(-r * 0.32f, r * 0.32f).forEachIndexed { idx, ex ->
        val earTilt = sin(wavePhase * 0.5f + idx) * 4f
        rotate(degrees = earTilt, pivot = Offset(ex, -r * 0.60f)) {
            drawOval(fur, Offset(ex - r * 0.18f, -r * 1.38f), Size(r * 0.36f, r * 0.86f))
            drawOval(furOutline, Offset(ex - r * 0.18f, -r * 1.38f), Size(r * 0.36f, r * 0.86f), style = outline)
            drawOval(Color(0xFFFFCCE0), Offset(ex - r * 0.09f, -r * 1.24f), Size(r * 0.18f, r * 0.56f))
        }
    }

    // Round fluffy shaded bunny head
    drawOval(
        brush = Brush.radialGradient(listOf(FrostingWhite, fur, furShade), Offset(-r * 0.2f, -r * 0.45f), r * 0.92f),
        topLeft = Offset(-r * 0.66f, -r * 0.70f),
        size = Size(r * 1.32f, r * 0.98f)
    )
    drawOval(furOutline, Offset(-r * 0.66f, -r * 0.70f), Size(r * 1.32f, r * 0.98f), style = outline)

    // Cute lavender bow by left ear!
    val bx = -r * 0.30f
    val by = -r * 0.68f
    drawOval(LavenderPrimary, Offset(bx - r * 0.28f, by - r * 0.15f), Size(r * 0.28f, r * 0.24f))
    drawOval(LavenderPrimary, Offset(bx, by - r * 0.15f), Size(r * 0.28f, r * 0.24f))
    drawOval(LavenderDeep, Offset(bx - r * 0.28f, by - r * 0.15f), Size(r * 0.28f, r * 0.24f), style = Stroke(r * 0.03f))
    drawOval(LavenderDeep, Offset(bx, by - r * 0.15f), Size(r * 0.28f, r * 0.24f), style = Stroke(r * 0.03f))
    drawCircle(LavenderDeep, radius = r * 0.09f, center = Offset(bx, by - r * 0.03f))
    drawCircle(FrostingWhite.copy(alpha = 0.7f), radius = r * 0.035f, center = Offset(bx - r * 0.03f, by - r * 0.06f))

    // Tiny pink button nose
    drawOval(StrawberryTertiary, Offset(-r * 0.10f, -r * 0.18f), Size(r * 0.20f, r * 0.13f))

    drawCustomerEyesAndCheeks(r, eyeY = -r * 0.34f, spacing = r * 0.26f, blinking = blinking, excited = excited, mouthY = r * 0.02f, lookX = lookX, lookY = lookY)
}

private fun DrawScope.drawBearCustomer(
    r: Float,
    wavePhase: Float,
    blinking: Boolean,
    excited: Boolean,
    lookX: Float,
    lookY: Float
) {
    val furLight = Color(0xFFEBC091)
    val fur = Color(0xFFD9A673)
    val furDark = Color(0xFF966335)
    val muzzle = Color(0xFFFFE7C8)
    val outline = Stroke(width = r * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val waveDeg = sin(wavePhase) * 24f - 28f

    // Waving right paw
    rotate(degrees = waveDeg, pivot = Offset(r * 0.44f, r * 0.34f)) {
        drawLine(furDark, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.86f, -r * 0.08f), strokeWidth = r * 0.30f, cap = StrokeCap.Round)
        drawLine(fur, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.86f, -r * 0.08f), strokeWidth = r * 0.20f, cap = StrokeCap.Round)
    }
    drawLine(furDark, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.28f, cap = StrokeCap.Round)
    drawLine(fur, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.19f, cap = StrokeCap.Round)

    // Cozy shaded mint sweater
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(MintBright, MintSecondary)),
        topLeft = Offset(-r * 0.56f, r * 0.16f),
        size = Size(r * 1.12f, r * 0.88f),
        cornerRadius = CornerRadius(r * 0.34f, r * 0.34f)
    )
    drawRoundRect(MintDeep, Offset(-r * 0.56f, r * 0.16f), Size(r * 1.12f, r * 0.88f), CornerRadius(r * 0.34f, r * 0.34f), style = outline)
    // Little scarf bow
    drawRoundRect(MintSecondary, Offset(-r * 0.52f, r * 0.12f), Size(r * 1.04f, r * 0.18f), CornerRadius(r * 0.1f, r * 0.1f))

    // Round bear ears
    listOf(-r * 0.48f, r * 0.48f).forEach { ex ->
        drawCircle(fur, radius = r * 0.24f, center = Offset(ex, -r * 0.62f))
        drawCircle(furDark, radius = r * 0.24f, center = Offset(ex, -r * 0.62f), style = outline)
        drawCircle(muzzle, radius = r * 0.12f, center = Offset(ex, -r * 0.62f))
    }

    // Round shaded bear head
    drawOval(
        brush = Brush.radialGradient(listOf(furLight, fur, Color(0xFFC28B55)), Offset(-r * 0.2f, -r * 0.46f), r * 0.94f),
        topLeft = Offset(-r * 0.66f, -r * 0.72f),
        size = Size(r * 1.32f, r * 1.00f)
    )
    drawOval(furDark, Offset(-r * 0.66f, -r * 0.72f), Size(r * 1.32f, r * 1.00f), style = outline)

    // Cream muzzle patch + glossy cocoa nose
    drawOval(muzzle, Offset(-r * 0.28f, -r * 0.22f), Size(r * 0.56f, r * 0.36f))
    drawOval(CocoaInk, Offset(-r * 0.12f, -r * 0.16f), Size(r * 0.24f, r * 0.16f))
    drawCircle(FrostingWhite.copy(alpha = 0.7f), radius = r * 0.04f, center = Offset(-r * 0.04f, -r * 0.12f))

    drawCustomerEyesAndCheeks(r, eyeY = -r * 0.36f, spacing = r * 0.28f, blinking = blinking, excited = excited, mouthY = r * 0.06f, lookX = lookX, lookY = lookY)
}

private fun DrawScope.drawFoxCustomer(
    r: Float,
    wavePhase: Float,
    blinking: Boolean,
    excited: Boolean,
    lookX: Float,
    lookY: Float
) {
    val furLight = Color(0xFFFFBC8A)
    val fur = Color(0xFFFF9F61)
    val furDark = Color(0xFFC45C29)
    val cream = Color(0xFFFFF8EE)
    val outline = Stroke(width = r * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val waveDeg = sin(wavePhase) * 24f - 28f

    // Waving right paw
    rotate(degrees = waveDeg, pivot = Offset(r * 0.44f, r * 0.34f)) {
        drawLine(furDark, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.86f, -r * 0.08f), strokeWidth = r * 0.26f, cap = StrokeCap.Round)
        drawLine(fur, Offset(r * 0.44f, r * 0.34f), Offset(r * 0.86f, -r * 0.08f), strokeWidth = r * 0.17f, cap = StrokeCap.Round)
    }
    drawLine(furDark, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.25f, cap = StrokeCap.Round)
    drawLine(fur, Offset(-r * 0.46f, r * 0.34f), Offset(-r * 0.72f, r * 0.62f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)

    // Fluffy peach tail peeking out side with gentle wag
    rotate(degrees = sin(wavePhase * 0.65f) * 6f, pivot = Offset(-r * 0.48f, r * 0.66f)) {
        val tail = Path().apply {
            moveTo(-r * 0.42f, r * 0.72f)
            quadraticTo(-r * 1.15f, r * 0.64f, -r * 1.06f, r * 0.14f)
            quadraticTo(-r * 0.76f, r * 0.26f, -r * 0.56f, r * 0.54f)
            close()
        }
        drawPath(tail, fur); drawPath(tail, furDark, style = outline)
        drawCircle(cream, radius = r * 0.16f, center = Offset(-r * 0.99f, r * 0.26f))
    }

    // Lavender scarf/vest torso
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(LavenderBright, LavenderPrimary)),
        topLeft = Offset(-r * 0.52f, r * 0.16f),
        size = Size(r * 1.04f, r * 0.88f),
        cornerRadius = CornerRadius(r * 0.32f, r * 0.32f)
    )
    drawRoundRect(LavenderDeep, Offset(-r * 0.52f, r * 0.16f), Size(r * 1.04f, r * 0.88f), CornerRadius(r * 0.32f, r * 0.32f), style = outline)

    // Pointy fox ears
    val leftEar = Path().apply {
        moveTo(-r * 0.52f, -r * 0.34f)
        lineTo(-r * 0.64f, -r * 1.02f)
        lineTo(-r * 0.16f, -r * 0.66f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(r * 0.52f, -r * 0.34f)
        lineTo(r * 0.64f, -r * 1.02f)
        lineTo(r * 0.16f, -r * 0.66f)
        close()
    }
    drawPath(leftEar, fur); drawPath(leftEar, furDark, style = outline)
    drawPath(rightEar, fur); drawPath(rightEar, furDark, style = outline)

    // Fluffy shaded wide fox head
    drawOval(
        brush = Brush.radialGradient(listOf(furLight, fur, Color(0xFFEC8444)), Offset(-r * 0.2f, -r * 0.48f), r * 0.98f),
        topLeft = Offset(-r * 0.70f, -r * 0.70f),
        size = Size(r * 1.40f, r * 0.98f)
    )
    // White fluffy cheeks lower half
    drawOval(cream, Offset(-r * 0.62f, -r * 0.22f), Size(r * 1.24f, r * 0.48f))
    drawOval(furDark, Offset(-r * 0.70f, -r * 0.70f), Size(r * 1.40f, r * 0.98f), style = outline)

    // Cute glossy nose button
    drawOval(CocoaInk, Offset(-r * 0.10f, -r * 0.16f), Size(r * 0.20f, r * 0.14f))
    drawCircle(FrostingWhite.copy(alpha = 0.7f), radius = r * 0.035f, center = Offset(-r * 0.03f, -r * 0.12f))

    drawCustomerEyesAndCheeks(r, eyeY = -r * 0.34f, spacing = r * 0.28f, blinking = blinking, excited = excited, mouthY = r * 0.06f, lookX = lookX, lookY = lookY)
}

private fun DrawScope.drawCustomerEyesAndCheeks(
    r: Float,
    eyeY: Float,
    spacing: Float,
    blinking: Boolean,
    excited: Boolean,
    mouthY: Float,
    lookX: Float,
    lookY: Float
) {
    val eyeR = r * 0.115f
    // Soft glowing rosy cheeks
    drawOval(Color(0xFFFF8EB0).copy(alpha = 0.34f), Offset(-spacing - eyeR * 1.8f, eyeY + eyeR * 0.38f), Size(eyeR * 1.85f, eyeR * 1.08f))
    drawOval(Color(0xFFFF8EB0).copy(alpha = 0.68f), Offset(-spacing - eyeR * 1.55f, eyeY + eyeR * 0.52f), Size(eyeR * 1.38f, eyeR * 0.78f))
    drawOval(Color(0xFFFF8EB0).copy(alpha = 0.34f), Offset(spacing - eyeR * 0.05f, eyeY + eyeR * 0.38f), Size(eyeR * 1.85f, eyeR * 1.08f))
    drawOval(Color(0xFFFF8EB0).copy(alpha = 0.68f), Offset(spacing + eyeR * 0.17f, eyeY + eyeR * 0.52f), Size(eyeR * 1.38f, eyeR * 0.78f))

    val pupilShift = Offset(lookX.coerceIn(-1f, 1f) * eyeR * 0.28f, lookY.coerceIn(-1f, 1f) * eyeR * 0.22f)
    listOf(-spacing, spacing).forEach { ex ->
        if (blinking) {
            drawArc(
                CocoaInk,
                15f,
                150f,
                false,
                Offset(ex - eyeR, eyeY - eyeR * 0.35f),
                Size(eyeR * 2f, eyeR * 1.0f),
                style = Stroke(eyeR * 0.42f, cap = StrokeCap.Round)
            )
        } else {
            drawCircle(FrostingWhite, radius = eyeR * 1.18f, center = Offset(ex, eyeY))
            drawCircle(CocoaInk, radius = eyeR * (if (excited) 0.96f else 0.88f), center = Offset(ex, eyeY) + pupilShift)
            // Twin sparkle catchlights
            drawCircle(FrostingWhite, radius = eyeR * 0.34f, center = Offset(ex - eyeR * 0.26f, eyeY - eyeR * 0.30f) + pupilShift * 0.35f)
            drawCircle(FrostingWhite, radius = eyeR * 0.17f, center = Offset(ex + eyeR * 0.24f, eyeY + eyeR * 0.20f) + pupilShift * 0.35f)
        }
    }

    if (excited) {
        val m = Path().apply {
            moveTo(-r * 0.16f, mouthY - r * 0.03f)
            quadraticTo(0f, mouthY + r * 0.24f, r * 0.16f, mouthY - r * 0.03f)
            close()
        }
        drawPath(m, CocoaInk)
        drawArc(StrawberryTertiary, 10f, 160f, true, Offset(-r * 0.09f, mouthY + r * 0.02f), Size(r * 0.18f, r * 0.11f))
    } else {
        drawArc(
            CocoaInk,
            18f,
            144f,
            false,
            Offset(-r * 0.16f, mouthY - r * 0.10f),
            Size(r * 0.32f, r * 0.18f),
            style = Stroke(r * 0.055f, cap = StrokeCap.Round)
        )
    }
}
