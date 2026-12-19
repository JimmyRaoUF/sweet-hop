package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.example.ui.theme.CaramelWood
import com.example.ui.theme.CaramelWoodDark
import com.example.ui.theme.CaramelWoodLight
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
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PigletPink
import com.example.ui.theme.StrawberryBright
import com.example.ui.theme.StrawberryDeep
import com.example.ui.theme.StrawberryTertiary
import com.example.ui.theme.WaffleBrown
import com.example.ui.theme.WaffleTan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawFactoryWorld(engine: GameEngine) {
    val level = engine.level
    val time = engine.elapsedTime

    // 1. Multi-room themed storybook layered backdrops with subtle parallax!
    drawFactoryRooms(level, time, engine.camera.x)

    // 2. Entry glass baking chute descending into Room 1
    drawEntryGlassChute(level.entryChuteX, level.entryChuteTopY, level.spawnY - 10f, time)

    // 3. Dashed candy wires connecting buttons to gates & bridges
    engine.buttons.forEach { drawCandyWire(it) }

    // 4. Elevator shafts (with meshing brass gears!) & Ferris Wheels
    engine.elevators.forEach { drawElevatorShaft(it, time) }
    engine.ferrisWheels.forEach { drawFerrisWheel(it, time) }

    // 5. Rolling ramps & 3D-beveled countertops
    level.ramps.forEach { drawRamp(it, time) }
    level.platforms.forEach { drawPlatform(it) }

    // 6. Reversible Conveyor Belts & Cookie Seesaws
    engine.conveyors.forEach { drawConveyor(it, time) }
    engine.seesaws.forEach { drawSeesaw(it, time) }

    // 7. Bridges, Airlock Gates, Elevators, Rippling Jelly Trampolines, Spring Plungers, Bumpers
    engine.bridges.forEach { drawBridge(it, time) }
    engine.gates.forEach { drawGate(it) }
    engine.elevators.forEach { drawElevatorPlatform(it, time) }
    engine.trampolines.forEach { drawTrampoline(it, time) }
    engine.springPlungers.forEach { drawSpringPlunger(it, time) }
    engine.bumpers.forEach { drawBumper(it) }

    // 8. Interactive Station BACK layers (Oven interior, Press tank, Carousel umbrella)
    engine.stations.forEach { drawStationBack(it, engine.appliedFrosting, time) }

    // 9. Arcade Push-Buttons & Floating Stars
    engine.buttons.forEach { drawGlowingButton(it) }
    engine.stars.forEach { drawFloatingStar(it, time) }

    // 10. Pneumatic Vacuum Pipe GLASS BACK
    engine.pipes.forEach { drawVacuumPipeGlassBack(it, time) }

    // 11. Playable pastry transforming live (RAW_DOUGH -> GOLDEN_BAKED -> FROSTED -> TOPPED!)
    drawBakeryCharacter(
        type = engine.characterType,
        toppings = engine.appliedToppings,
        centerX = engine.charX,
        centerY = engine.charY,
        radius = CHARACTER_RADIUS,
        rotationRad = engine.charRotation,
        squashX = engine.squashX,
        squashY = engine.squashY,
        lookDirX = engine.lookDirX,
        lookDirY = engine.lookDirY,
        isBlinking = engine.isBlinking,
        isExcited = engine.excitedTimer > 0f,
        frosting = engine.appliedFrosting,
        showFrosting = engine.hasFrostingApplied,
        bakeStage = engine.bakeStage,
        breathPhase = engine.elapsedTime * 3.8f
    )

    // 12. Interactive Station FRONT layers (Oven glass door + dial, Press lever, Carousel halo)
    engine.stations.forEach { drawStationFront(it, engine.appliedFrosting, time) }

    // 13. Pneumatic Vacuum Pipe GLASS FRONT (gloss sheen, brass joints, traveling bulge!)
    engine.pipes.forEach { drawVacuumPipeGlassFront(it, time) }

    // 14. Overhead cranes / claws
    engine.cranes.forEach { drawCrane(it, time) }

    // 15. Sparkles, flour puffs, frosting droplets, steam wisps, clouds
    drawParticles(engine.particles)
}

private fun DrawScope.drawFactoryRooms(level: LevelDef, time: Float, cameraX: Float) {
    val parallaxShift = cameraX * 0.14f

    level.rooms.forEachIndexed { idx, room ->
        val w = room.endX - room.startX
        drawRect(
            brush = Brush.verticalGradient(listOf(room.topColor, room.bottomColor)),
            topLeft = Offset(room.startX, 0f),
            size = Size(w + 2f, level.worldHeight)
        )

        // Subtle wallpaper pattern (Space twinkling stars or cozy bakery vertical damask stripes)
        if (level.theme.isSpaceTheme) {
            for (i in 0..22) {
                val sx = room.startX + (((i * 197f) + parallaxShift * 0.4f) % w)
                val sy = ((i * 131 + idx * 70) % 900).toFloat() + 180f
                val pulse = (sin(time * 2.5f + i) + 1f) * 0.5f
                if (i % 5 == 0) {
                    drawCandyStar(Offset(sx, sy), 10f + pulse * 4f, HoneyGold.copy(alpha = 0.65f), FrostingWhite.copy(alpha = 0.4f))
                } else {
                    drawCircle(
                        color = FrostingWhite.copy(alpha = 0.42f + pulse * 0.46f),
                        radius = 4f + (i % 3) * 2.5f,
                        center = Offset(sx, sy)
                    )
                }
            }
            // Distant ringed pastel planet
            val px = room.startX + w * 0.72f + (parallaxShift - 180f) * 0.08f
            val py = 460f
            drawCircle(Color(0xFFBFA8FF).copy(alpha = 0.35f), radius = 64f, center = Offset(px, py))
            drawOval(HoneyGold.copy(alpha = 0.32f), Offset(px - 102f, py - 16f), Size(204f, 32f), style = Stroke(8f))
        } else {
            val stripeW = 92f
            var sx = room.startX
            var sIdx = 0
            while (sx < room.endX) {
                if (sIdx % 2 == 0) {
                    drawRect(FrostingWhite.copy(alpha = 0.24f), Offset(sx, 0f), Size(stripeW, level.worldHeight))
                }
                sx += stripeW
                sIdx++
            }
        }

        // Cozy wainscoting lower wall paneling
        val wainscotY = 920f
        drawRect(
            color = if (level.theme.isSpaceTheme) Color(0xFF2B2252).copy(alpha = 0.32f) else FrostingWhite.copy(alpha = 0.28f),
            topLeft = Offset(room.startX, wainscotY),
            size = Size(w, level.worldHeight - wainscotY)
        )
        drawLine(
            color = if (level.theme.isSpaceTheme) LavenderBright.copy(alpha = 0.25f) else CaramelWoodLight.copy(alpha = 0.45f),
            start = Offset(room.startX, wainscotY),
            end = Offset(room.endX, wainscotY),
            strokeWidth = 10f
        )

        // Slowly rotating antique interlocking brass gears in the background!
        val g1x = room.startX + w * 0.16f + (parallaxShift * 0.06f)
        val g1y = 560f + (idx % 2) * 55f
        drawBrassGear(Offset(g1x, g1y), 68f, 10, time * 14f, Color(0xFFE8BE68).copy(alpha = if (level.theme.isSpaceTheme) 0.28f else 0.30f))
        drawBrassGear(Offset(g1x + 104f, g1y + 42f), 46f, 8, -time * 18f + 16f, Color(0xFFD9A64C).copy(alpha = if (level.theme.isSpaceTheme) 0.24f else 0.26f))

        // Sunlit arched bakery window per room with soft diagonal golden sunbeams!
        val winX = room.startX + w * 0.42f
        val winY = 470f + (idx % 2) * 35f
        val winColor = when {
            level.theme.isSpaceTheme -> Color(0xFF42367A).copy(alpha = 0.72f)
            level.theme.isGardenTheme -> Color(0xFFD8F7E8)
            else -> Color(0xFFDFF4FF).copy(alpha = 0.88f)
        }
        drawRoundRect(winColor, Offset(winX, winY), Size(240f, 240f), CornerRadius(120f, 120f))
        if (level.theme.isSpaceTheme) {
            drawCircle(HoneyGold.copy(alpha = 0.88f), radius = 34f, center = Offset(winX + 120f, winY + 100f))
            drawCircle(winColor, radius = 26f, center = Offset(winX + 135f, winY + 90f))
        } else {
            // Soft warm diagonal sunbeam streaming inside the bakery!
            val beam = Path().apply {
                moveTo(winX + 24f, winY + 120f)
                lineTo(winX + 218f, winY + 120f)
                lineTo(winX + 410f, winY + 560f)
                lineTo(winX + 115f, winY + 560f)
                close()
            }
            drawPath(
                path = beam,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF8DC).copy(alpha = 0.30f), Color(0xFFFFF8DC).copy(alpha = 0.0f)))
            )
            val cloudDrift = sin(time * 0.25f + idx) * 20f
            drawCircle(FrostingWhite.copy(alpha = 0.85f), radius = 24f, center = Offset(winX + 90f + cloudDrift, winY + 95f))
            drawCircle(FrostingWhite.copy(alpha = 0.85f), radius = 30f, center = Offset(winX + 120f + cloudDrift, winY + 88f))
        }
        drawLine(FrostingWhite, Offset(winX + 120f, winY), Offset(winX + 120f, winY + 240f), strokeWidth = 10f)
        drawLine(FrostingWhite, Offset(winX, winY + 135f), Offset(winX + 240f, winY + 135f), strokeWidth = 10f)
        drawRoundRect(FrostingWhite, Offset(winX, winY), Size(240f, 240f), CornerRadius(120f, 120f), style = Stroke(14f))

        // Cozy wooden wall shelves stocked with jam jars, flour sacks, and hanging whisks!
        drawBakeryWallShelf(room.startX + w * 0.72f, 540f, idx, level.theme.isSpaceTheme)
        drawBakeryWallShelf(room.startX + w * 0.14f, 760f, idx + 1, level.theme.isSpaceTheme)

        // Garden decorative flower bushes for Level 2!
        if (level.theme.isGardenTheme) {
            drawCircle(MintBright.copy(alpha = 0.55f), radius = 56f, center = Offset(room.startX + 180f, 1080f))
            drawCircle(MintSecondary.copy(alpha = 0.35f), radius = 44f, center = Offset(room.startX + 230f, 1095f))
            drawCircle(StrawberryBright.copy(alpha = 0.78f), radius = 12f, center = Offset(room.startX + 160f, 1055f))
            drawCircle(HoneyGold.copy(alpha = 0.85f), radius = 10f, center = Offset(room.startX + 205f, 1065f))
            drawCircle(LavenderBright.copy(alpha = 0.80f), radius = 11f, center = Offset(room.startX + 242f, 1078f))
        }

        // Bunting flags gently swaying in breeze
        val buntingY = 390f + (idx % 2) * 30f
        val flagColors = when {
            level.theme.isRoyalTheme -> listOf(LavenderPrimary, HoneyGold, LavenderBright, FrostingWhite)
            level.theme.isCandyCanePipes -> listOf(StrawberryTertiary, FrostingWhite, MintSecondary, HoneyGold)
            else -> listOf(LavenderBright, MintBright, StrawberryBright, HoneyGold)
        }
        val count = 10
        val fw = w / count
        for (i in 0 until count) {
            val fx = room.startX + i * fw
            val p = Path().apply {
                moveTo(fx + 4f, buntingY)
                lineTo(fx + fw - 4f, buntingY)
                lineTo(fx + fw * 0.5f, buntingY + 40f + sin(time * 1.4f + i) * 3.5f)
                close()
            }
            drawPath(p, flagColors[(i + idx) % flagColors.size].copy(alpha = 0.70f))
        }

        // Subtle room archway divider pillar
        if (idx > 0) {
            drawRect(FrostingWhite.copy(alpha = 0.72f), Offset(room.startX - 20f, 0f), Size(40f, level.worldHeight))
            drawRect(LavenderSoft, Offset(room.startX - 6f, 0f), Size(12f, level.worldHeight))
        }
    }
}

private fun DrawScope.drawBakeryWallShelf(x: Float, y: Float, seed: Int, isSpace: Boolean) {
    val shelfW = 210f
    // Shelf shadow
    drawRoundRect(CocoaInk.copy(alpha = 0.12f), Offset(x + 4f, y + 6f), Size(shelfW, 18f), CornerRadius(9f, 9f))
    // Wooden shelf plank
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(CaramelWoodLight, CaramelWood, CaramelWoodDark)),
        topLeft = Offset(x, y),
        size = Size(shelfW, 16f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Little brackets underneath
    listOf(x + 26f, x + shelfW - 38f).forEach { bx ->
        drawRoundRect(CaramelWoodDark.copy(alpha = 0.65f), Offset(bx, y + 14f), Size(12f, 22f), CornerRadius(4f, 4f))
    }

    // Jam jars & flour sack resting on shelf!
    val jarColor1 = if (isSpace) Color(0xFF8C73FF) else Color(0xFFFFB2C8)
    val jarColor2 = if (isSpace) Color(0xFF5CE1C6) else Color(0xFFC4B0F8)
    // Flour sack
    drawRoundRect(Color(0xFFFFF5E6).copy(alpha = 0.88f), Offset(x + 18f, y - 54f), Size(46f, 54f), CornerRadius(14f, 14f))
    drawRoundRect(CaramelWoodDark.copy(alpha = 0.35f), Offset(x + 18f, y - 54f), Size(46f, 54f), CornerRadius(14f, 14f), style = Stroke(3f))
    drawLine(LavenderPrimary.copy(alpha = 0.65f), Offset(x + 22f, y - 38f), Offset(x + 60f, y - 38f), strokeWidth = 5f, cap = StrokeCap.Round)
    // Jam Jar 1
    drawRoundRect(jarColor1.copy(alpha = 0.85f), Offset(x + 82f, y - 42f), Size(38f, 42f), CornerRadius(12f, 12f))
    drawRoundRect(HoneyGold, Offset(x + 86f, y - 52f), Size(30f, 11f), CornerRadius(5f, 5f))
    drawCircle(FrostingWhite.copy(alpha = 0.7f), radius = 5f, center = Offset(x + 93f, y - 28f))
    // Jam Jar 2
    drawRoundRect(jarColor2.copy(alpha = 0.85f), Offset(x + 138f, y - 36f), Size(36f, 36f), CornerRadius(12f, 12f))
    drawRoundRect(FrostingWhite, Offset(x + 142f, y - 45f), Size(28f, 10f), CornerRadius(5f, 5f))
    drawCircle(FrostingWhite.copy(alpha = 0.7f), radius = 4.5f, center = Offset(x + 149f, y - 24f))

    // Cute hanging baking whisk below every other shelf!
    if (seed % 2 == 0) {
        val wx = x + shelfW * 0.5f
        drawLine(CaramelWoodDark, Offset(wx, y + 18f), Offset(wx, y + 48f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawOval(Color(0xFFE0E5EC).copy(alpha = 0.9f), Offset(wx - 11f, y + 46f), Size(22f, 32f), style = Stroke(3.5f))
        drawLine(Color(0xFFE0E5EC).copy(alpha = 0.9f), Offset(wx, y + 46f), Offset(wx, y + 78f), strokeWidth = 3f)
    }
}

private fun DrawScope.drawBrassGear(
    center: Offset,
    radius: Float,
    teeth: Int,
    rotationDeg: Float,
    color: Color
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val toothW = radius * 0.34f
        val toothH = radius * 0.38f
        for (i in 0 until teeth) {
            val angleDeg = i * (360f / teeth)
            rotate(degrees = angleDeg, pivot = center) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(center.x - toothW * 0.5f, center.y - radius - toothH * 0.45f),
                    size = Size(toothW, toothH),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
        }
        drawCircle(color = color, radius = radius * 0.90f, center = center)
        drawCircle(color = FrostingWhite.copy(alpha = 0.25f), radius = radius * 0.52f, center = center)
        drawCircle(color = CocoaInk.copy(alpha = 0.14f), radius = radius * 0.24f, center = center)
    }
}

private fun DrawScope.drawEntryGlassChute(x: Float, topY: Float, bottomY: Float, time: Float) {
    val w = 112f
    drawRoundRect(CocoaInk.copy(alpha = 0.10f), Offset(x - w * 0.5f + 5f, topY + 6f), Size(w, bottomY - topY), CornerRadius(24f, 24f))
    drawRoundRect(Color(0xFFD6F7FF).copy(alpha = 0.58f), Offset(x - w * 0.5f, topY), Size(w, bottomY - topY), CornerRadius(24f, 24f))
    drawRoundRect(MintSecondary.copy(alpha = 0.72f), Offset(x - w * 0.5f, topY), Size(w, bottomY - topY), CornerRadius(24f, 24f), style = Stroke(6f))
    // Crisp glass specular streak
    drawLine(FrostingWhite.copy(alpha = 0.72f), Offset(x - w * 0.26f, topY + 18f), Offset(x - w * 0.26f, bottomY - 18f), strokeWidth = 10f, cap = StrokeCap.Round)
    drawLine(FrostingWhite.copy(alpha = 0.42f), Offset(x + w * 0.26f, topY + 24f), Offset(x + w * 0.26f, bottomY - 32f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFEE9C), HoneyGold, HoneyGoldDeep)),
        topLeft = Offset(x - w * 0.58f, bottomY - 16f),
        size = Size(w * 1.16f, 24f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(HoneyGoldDeep, Offset(x - w * 0.58f, bottomY - 16f), Size(w * 1.16f, 24f), CornerRadius(10f, 10f), style = Stroke(4f))
    val drift = ((time * 80f) % 120f)
    drawDownChevron(Offset(x, topY + 55f + drift), 14f, FrostingWhite.copy(alpha = 0.78f))
}

private fun DrawScope.drawPlatform(plat: PlatformDef) {
    val bodyLight = if (plat.isMintCounter) Color(0xFFE7FCF5) else Color(0xFFF3ECFF)
    val bodyColor = if (plat.isMintCounter) MintSoft else LavenderSoft
    val bodyDeep = if (plat.isMintCounter) Color(0xFFADE5D5) else Color(0xFFCBB6F2)
    val trimColor = if (plat.isMintCounter) MintSecondary else LavenderPrimary
    val trimDeep = if (plat.isMintCounter) MintDeep else LavenderDeep

    // Soft cast shadow beneath countertop lip
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(plat.x - 4f, plat.y + 10f), Size(plat.width + 12f, 34f), CornerRadius(14f, 14f))

    // Cabinet body with vertical shading
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(bodyLight, bodyColor, bodyDeep)),
        topLeft = Offset(plat.x, plat.y + 18f),
        size = Size(plat.width, plat.height),
        cornerRadius = CornerRadius(14f, 14f)
    )
    val panelCount = (plat.width / 115f).toInt().coerceAtLeast(1)
    val pw = plat.width / panelCount
    for (i in 0 until panelCount) {
        val px = plat.x + i * pw + 14f
        val pWidth = (pw - 28f).coerceAtLeast(16f)
        if (plat.height > 70f) {
            val ph = (plat.height - 90f).coerceAtLeast(40f).coerceAtMost(220f)
            drawRoundRect(trimDeep.copy(alpha = 0.12f), Offset(px + 2f, plat.y + 52f), Size(pWidth, ph), CornerRadius(16f, 16f))
            drawRoundRect(FrostingWhite.copy(alpha = 0.52f), Offset(px, plat.y + 48f), Size(pWidth, ph), CornerRadius(16f, 16f))
            drawRoundRect(trimColor.copy(alpha = 0.35f), Offset(px, plat.y + 48f), Size(pWidth, ph), CornerRadius(16f, 16f), style = Stroke(3f))
            // Brass cabinet knob
            drawCircle(HoneyGoldDeep, radius = 8f, center = Offset(px + pWidth * 0.5f, plat.y + 76f))
            drawCircle(HoneyGold, radius = 7f, center = Offset(px + pWidth * 0.5f, plat.y + 74f))
        }
    }

    // 3D-beveled glossy countertop slab
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(FrostingWhite, trimColor, trimDeep)),
        topLeft = Offset(plat.x - 6f, plat.y),
        size = Size(plat.width + 12f, 30f),
        cornerRadius = CornerRadius(15f, 15f)
    )
    drawRoundRect(FrostingWhite.copy(alpha = 0.88f), Offset(plat.x + 2f, plat.y + 3f), Size(plat.width - 4f, 9f), CornerRadius(5f, 5f))
    // Scalloped frosting icing trim along front edge!
    var scX = plat.x + 14f
    while (scX < plat.x + plat.width - 10f) {
        drawCircle(trimDeep.copy(alpha = 0.25f), radius = 12f, center = Offset(scX, plat.y + 27f))
        drawCircle(trimColor, radius = 11.5f, center = Offset(scX, plat.y + 24f))
        scX += 36f
    }
}

private fun DrawScope.drawRamp(ramp: RampDef, time: Float) {
    val rampShadow = Path().apply {
        moveTo(ramp.startX, ramp.startY + 8f); lineTo(ramp.endX, ramp.endY + 8f)
        lineTo(ramp.endX, ramp.endY + ramp.thickness + 8f); lineTo(ramp.startX, ramp.startY + ramp.thickness + 8f); close()
    }
    drawPath(rampShadow, CocoaInk.copy(alpha = 0.14f))

    val rampPath = Path().apply {
        moveTo(ramp.startX, ramp.startY); lineTo(ramp.endX, ramp.endY)
        lineTo(ramp.endX, ramp.endY + ramp.thickness); lineTo(ramp.startX, ramp.startY + ramp.thickness); close()
    }
    drawPath(rampPath, Brush.verticalGradient(listOf(CaramelWoodLight, CaramelWood, CaramelWoodDark)))
    drawPath(rampPath, CaramelWoodDark, style = Stroke(5f, join = StrokeJoin.Round))
    drawLine(FrostingWhite.copy(alpha = 0.90f), Offset(ramp.startX, ramp.startY + 4f), Offset(ramp.endX, ramp.endY + 4f), strokeWidth = 9f, cap = StrokeCap.Round)
    val drift = (time * 0.7f) % 1f
    for (i in 0 until 4) {
        val t = ((i.toFloat() / 4) + drift * 0.25f).coerceIn(0.08f, 0.92f)
        drawCircle(HoneyGold.copy(alpha = 0.90f), radius = 6f, center = Offset(ramp.startX + (ramp.endX - ramp.startX) * t, ramp.startY + (ramp.endY - ramp.startY) * t + ramp.thickness * 0.56f))
    }
}

private fun DrawScope.drawTrampoline(tramp: TrampolineRuntime, time: Float) {
    val def = tramp.def
    val bounceWave = sin(tramp.bounceAnim * PI.toFloat() * 3f) * tramp.bounceAnim
    val squish = sin(tramp.bounceAnim * PI.toFloat()) * 14f + bounceWave * 5f
    val padY = def.y + squish - sin(time * 3.5f) * 2f

    if (def.isMarshmallowCushion) {
        val h = 44f - squish * 0.42f
        drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(def.x + 2f, padY + 8f), Size(def.width, h), CornerRadius(24f, 24f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFD0DF), StrawberryBright, StrawberryTertiary)),
            topLeft = Offset(def.x, padY),
            size = Size(def.width, h),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(FrostingWhite.copy(alpha = 0.62f), Offset(def.x + 12f, padY + 5f), Size(def.width - 24f, h * 0.36f), CornerRadius(14f, 14f))
        drawRoundRect(StrawberryDeep, Offset(def.x, padY), Size(def.width, h), CornerRadius(24f, 24f), style = Stroke(4.5f))
        drawUpChevron(Offset(def.x + def.width * 0.5f, padY - 12f + sin(time * 5f) * 4f), 12f, StrawberryTertiary)
        return
    }

    // Coiled metal springs beneath jelly waffle pad
    listOf(def.x + 28f, def.x + def.width - 28f).forEach { sx ->
        drawLine(LavenderDeep, Offset(sx, padY + 20f), Offset(sx, def.y + 32f), strokeWidth = 11f, cap = StrokeCap.Round)
        drawLine(HoneyGold, Offset(sx, padY + 20f), Offset(sx, def.y + 32f), strokeWidth = 5f, cap = StrokeCap.Round)
    }

    // Rippling jelly waffle pad with woven golden waffle grid & glossy syrup sheen!
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(def.x + 2f, padY + 8f), Size(def.width, 30f), CornerRadius(14f, 14f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE5A6), WaffleTan, WaffleBrown)),
        topLeft = Offset(def.x, padY),
        size = Size(def.width, 30f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Waffle grid grooves that visibly ripple horizontally with bounceAnim
    val cols = (def.width / 22f).toInt().coerceAtLeast(3)
    for (c in 1 until cols) {
        val gx = def.x + c * (def.width / cols)
        val rippleOffset = sin(c * 1.1f + time * 14f) * tramp.bounceAnim * 4f
        drawLine(WaffleBrown.copy(alpha = 0.55f), Offset(gx, padY + 5f + rippleOffset), Offset(gx, padY + 25f + rippleOffset), strokeWidth = 3f)
    }
    drawLine(FrostingWhite.copy(alpha = 0.65f), Offset(def.x + 10f, padY + 5f), Offset(def.x + def.width - 10f, padY + 5f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawRoundRect(WaffleBrown, Offset(def.x, padY), Size(def.width, 30f), CornerRadius(14f, 14f), style = Stroke(4.5f))

    // Ripple shockwave ring on bounce!
    if (tramp.bounceAnim > 0.08f) {
        drawOval(
            color = HoneyGold.copy(alpha = tramp.bounceAnim * 0.6f),
            topLeft = Offset(def.x - (1f - tramp.bounceAnim) * 28f, padY - 12f),
            size = Size(def.width + (1f - tramp.bounceAnim) * 56f, 22f),
            style = Stroke(width = 4f)
        )
    }
    drawUpChevron(Offset(def.x + def.width * 0.5f, padY - 18f - sin(time * 5.2f) * 6f), 15f, HoneyGoldDeep)
}

private fun DrawScope.drawCandyWire(btn: ButtonRuntime) {
    val pts = btn.def.wirePoints
    if (pts.size < 2) return
    val path = Path().apply {
        moveTo(pts[0].first, pts[0].second)
        for (i in 1 until pts.size) lineTo(pts[i].first, pts[i].second)
    }
    drawPath(path, if (btn.isActive) MintSecondary else LavenderPrimary.copy(alpha = 0.68f), style = Stroke(8f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f), if (btn.isActive) 0f else -btn.pulsePhase * 12f)))
}

private fun DrawScope.drawGlowingButton(btn: ButtonRuntime) {
    val cx = btn.def.centerX; val cy = btn.def.centerY; val r = btn.def.radius
    val pressOffset = btn.pressAnim * 11f
    val pulse = (sin(btn.pulsePhase) + 1f) * 0.5f

    // Dual radiating glowing pulse rings when waiting for a child's tap!
    if (!btn.isActive) {
        drawCircle(HoneyGold.copy(alpha = 0.28f + pulse * 0.24f), radius = r + 14f + pulse * 14f, center = Offset(cx, cy))
        drawCircle(HoneyGold.copy(alpha = 0.55f * (1f - pulse)), radius = r + 8f + pulse * 30f, center = Offset(cx, cy), style = Stroke(width = 5f))
    } else {
        drawCircle(MintBright.copy(alpha = 0.24f), radius = r + 14f, center = Offset(cx, cy))
    }

    // Thick metallic arcade push-button bezel & cast shadow
    drawCircle(CocoaInk.copy(alpha = 0.16f), radius = r + 12f, center = Offset(cx, cy + 7f))
    drawCircle(FrostingWhite, radius = r + 11f, center = Offset(cx, cy))
    drawCircle(LavenderDeep.copy(alpha = 0.35f), radius = r + 11f, center = Offset(cx, cy), style = Stroke(3.5f))

    // Physically depressing dome shaft + cap
    drawCircle(if (btn.isActive) MintDeep else StrawberryDeep, radius = r, center = Offset(cx, cy + 9f))
    val capBrush = if (btn.isActive) {
        Brush.radialGradient(listOf(MintBright, MintSecondary, MintDeep), Offset(cx - r * 0.25f, cy - r * 0.3f + pressOffset), r * 1.4f)
    } else {
        Brush.radialGradient(listOf(Color(0xFFFFB2C8), StrawberryTertiary, StrawberryDeep), Offset(cx - r * 0.25f, cy - r * 0.3f + pressOffset), r * 1.4f)
    }
    drawCircle(capBrush, radius = r, center = Offset(cx, cy + pressOffset))
    // Crisp glossy arcade cap arc
    drawArc(
        color = FrostingWhite.copy(alpha = 0.65f),
        startAngle = 205f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.72f, cy - r * 0.72f + pressOffset),
        size = Size(r * 1.44f, r * 1.44f),
        style = Stroke(width = r * 0.16f, cap = StrokeCap.Round)
    )

    if (btn.isActive) {
        val check = Path().apply { moveTo(cx - r * 0.36f, cy + pressOffset + 2f); lineTo(cx - r * 0.08f, cy + pressOffset + r * 0.28f); lineTo(cx + r * 0.38f, cy + pressOffset - r * 0.24f) }
        drawPath(check, FrostingWhite, style = Stroke(10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    } else {
        drawCircle(FrostingWhite, radius = r * 0.30f, center = Offset(cx, cy + pressOffset))
        drawCircle(HoneyGold, radius = r * 0.16f, center = Offset(cx, cy + pressOffset))
    }
}

private fun DrawScope.drawGate(gate: GateRuntime) {
    val def = gate.def
    val lift = gate.openProgress * (def.height - 20f)
    val visibleBottom = (def.baseY - def.height - lift + def.height).coerceAtLeast(def.baseY - def.height)
    val visibleTop = (def.baseY - def.height).coerceAtMost(visibleBottom)
    val h = (visibleBottom - visibleTop).coerceAtLeast(0f)

    // Sliding Airlock housing hood with porthole indicator light!
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(def.x - 8f, def.baseY - def.height - 24f), Size(def.width + 20f, 36f), CornerRadius(14f, 14f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(LavenderPrimary, LavenderDeep)),
        topLeft = Offset(def.x - 10f, def.baseY - def.height - 30f),
        size = Size(def.width + 20f, 36f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    val lightColor = if (gate.openProgress > 0.6f) MintBright else StrawberryBright
    drawCircle(lightColor.copy(alpha = 0.35f), radius = 13f, center = Offset(def.x + def.width * 0.5f, def.baseY - def.height - 12f))
    drawCircle(lightColor, radius = 8f, center = Offset(def.x + def.width * 0.5f, def.baseY - def.height - 12f))

    if (h > 4f) {
        drawRoundRect(FrostingWhite, Offset(def.x, visibleTop), Size(def.width, h), CornerRadius(10f, 10f))
        var sy = visibleTop + 12f
        while (sy < visibleBottom - 6f) {
            drawLine(StrawberryTertiary, Offset(def.x + 5f, sy), Offset(def.x + def.width - 5f, (sy - 12f).coerceAtLeast(visibleTop + 4f)), strokeWidth = 9f, cap = StrokeCap.Round)
            sy += 26f
        }
        drawRoundRect(StrawberryDeep, Offset(def.x, visibleTop), Size(def.width, h), CornerRadius(10f, 10f), style = Stroke(4f))
    }
}

private fun DrawScope.drawBridge(bridge: BridgeRuntime, time: Float) {
    val def = bridge.def
    if (bridge.raisedProgress < 0.08f) {
        drawRoundRect(LavenderPrimary.copy(alpha = 0.45f + sin(time * 4f) * 0.15f), Offset(def.x + 4f, def.y + 2f), Size(def.width - 8f, def.thickness - 4f), CornerRadius(12f, 12f), style = Stroke(5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))))
        return
    }
    val drawY = def.y + (1f - bridge.raisedProgress) * 115f
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(def.x + 2f, drawY + 6f), Size(def.width, def.thickness), CornerRadius(12f, 12f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD0DF), StrawberryBright, StrawberryTertiary)),
        topLeft = Offset(def.x, drawY),
        size = Size(def.width, def.thickness),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(FrostingWhite.copy(alpha = 0.65f), Offset(def.x + 8f, drawY + 3f), Size(def.width - 16f, 7f), CornerRadius(4f, 4f))
    drawRoundRect(StrawberryDeep, Offset(def.x, drawY), Size(def.width, def.thickness), CornerRadius(12f, 12f), style = Stroke(4f))
}

private fun DrawScope.drawElevatorShaft(elev: ElevatorRuntime, time: Float) {
    val def = elev.def
    drawRoundRect(LavenderSoft.copy(alpha = 0.55f), Offset(def.x + 6f, def.topY - 20f), Size(def.width - 12f, def.bottomY - def.topY + 60f), CornerRadius(18f, 18f))
    listOf(def.x + 18f, def.x + def.width - 18f).forEach { rx ->
        drawLine(LavenderPrimary.copy(alpha = 0.55f), Offset(rx, def.topY - 12f), Offset(rx, def.bottomY + 34f), strokeWidth = 10f, cap = StrokeCap.Round)
    }

    // Meshing rotating brass gears driving the elevator cable!
    val gearAngle = elev.progress * 360f + time * 12f
    val topGearX = def.x + def.width * 0.5f - 18f
    val topGearY = def.topY - 18f
    drawBrassGear(Offset(topGearX, topGearY), 24f, 8, gearAngle, HoneyGold)
    drawBrassGear(Offset(topGearX + 38f, topGearY), 18f, 6, -gearAngle * 1.33f + 22f, HoneyGoldDeep)

    val bob = sin(time * 4.5f) * 6f
    val iy = (def.topY + def.bottomY) * 0.5f + (if (elev.targetProgress < 0.5f) -bob else bob)
    if (elev.targetProgress < 0.5f) drawUpChevron(Offset(def.x + def.width * 0.5f, iy), 22f, LavenderPrimary.copy(alpha = 0.85f))
    else drawDownChevron(Offset(def.x + def.width * 0.5f, iy), 22f, LavenderPrimary.copy(alpha = 0.85f))
}

private fun DrawScope.drawElevatorPlatform(elev: ElevatorRuntime, time: Float) {
    val def = elev.def; val y = elev.currentY
    drawRoundRect(CocoaInk.copy(alpha = 0.14f), Offset(def.x + 2f, y + 6f), Size(def.width, def.thickness), CornerRadius(14f, 14f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(LavenderBright, LavenderPrimary, LavenderDeep)),
        topLeft = Offset(def.x, y),
        size = Size(def.width, def.thickness),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(FrostingWhite.copy(alpha = 0.85f), Offset(def.x + 8f, y + 4f), Size(def.width - 16f, 8f), CornerRadius(5f, 5f))
    drawRoundRect(LavenderDeep, Offset(def.x, y), Size(def.width, def.thickness), CornerRadius(14f, 14f), style = Stroke(4f))
}

private fun DrawScope.drawCrane(crane: CraneRuntime, time: Float) {
    val def = crane.def
    drawLine(LavenderDeep, Offset(def.railMinX - 28f, def.railY), Offset(def.railMaxX + 28f, def.railY), strokeWidth = 21f, cap = StrokeCap.Round)
    drawLine(LavenderBright, Offset(def.railMinX - 22f, def.railY - 2f), Offset(def.railMaxX + 22f, def.railY - 2f), strokeWidth = 10f, cap = StrokeCap.Round)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(MintBright, MintSecondary, MintDeep)),
        topLeft = Offset(crane.trolleyX - 30f, def.railY - 18f),
        size = Size(60f, 36f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(MintDeep, Offset(crane.trolleyX - 30f, def.railY - 18f), Size(60f, 36f), CornerRadius(14f, 14f), style = Stroke(4f))
    rotate(degrees = crane.swayAngle * 180f / PI.toFloat(), pivot = Offset(crane.trolleyX, def.railY + 12f)) {
        drawLine(CocoaInk.copy(alpha = 0.72f), Offset(crane.trolleyX, def.railY + 14f), Offset(crane.trolleyX, crane.hookY - 16f), strokeWidth = 7f, cap = StrokeCap.Round)
        if (crane.holdCharacter) {
            val pulse = (sin(time * 6f) + 1f) * 0.5f
            drawCircle(HoneyGold.copy(alpha = 0.28f + pulse * 0.30f), radius = 58f + pulse * 18f, center = Offset(crane.trolleyX, crane.hookY + 18f), style = Stroke(6f))
            drawDownChevron(Offset(crane.trolleyX, crane.hookY + 86f + pulse * 8f), 18f, HoneyGoldDeep)
        }
        val spread = 14f + crane.clawOpenAnim * 20f
        val topY = crane.hookY - 16f
        val leftClaw = Path().apply { moveTo(crane.trolleyX - 6f, topY); quadraticTo(crane.trolleyX - spread - 18f, crane.hookY + 10f, crane.trolleyX - spread + 8f, crane.hookY + 34f) }
        val rightClaw = Path().apply { moveTo(crane.trolleyX + 6f, topY); quadraticTo(crane.trolleyX + spread + 18f, crane.hookY + 10f, crane.trolleyX + spread - 8f, crane.hookY + 34f) }
        drawPath(leftClaw, StrawberryDeep, style = Stroke(13f, cap = StrokeCap.Round))
        drawPath(rightClaw, StrawberryDeep, style = Stroke(13f, cap = StrokeCap.Round))
        drawPath(leftClaw, StrawberryBright, style = Stroke(7f, cap = StrokeCap.Round))
        drawPath(rightClaw, StrawberryBright, style = Stroke(7f, cap = StrokeCap.Round))
        drawCircle(HoneyGold, radius = 11f, center = Offset(crane.trolleyX, topY))
        drawCircle(HoneyGoldDeep, radius = 11f, center = Offset(crane.trolleyX, topY), style = Stroke(2.5f))
    }
}

private fun DrawScope.drawBumper(bumper: BumperRuntime) {
    val cx = bumper.def.centerX; val cy = bumper.def.centerY
    val r = bumper.def.radius * (1f + sin(bumper.wobbleAnim * PI.toFloat() * 3f) * 0.16f * bumper.wobbleAnim)
    drawCircle(CocoaInk.copy(alpha = 0.14f), radius = r * 1.05f, center = Offset(cx, cy + 5f))
    drawCircle(FrostingWhite, radius = r, center = Offset(cx, cy))
    for (i in 0 until 8) {
        val a = (i.toFloat() / 8f) * 2f * PI.toFloat()
        drawCircle(FrostingWhite, radius = r * 0.36f, center = Offset(cx + cos(a) * r * 0.72f, cy + sin(a) * r * 0.72f))
    }
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFD0DF), StrawberryBright, StrawberryDeep.copy(alpha = 0.85f)), Offset(cx - r * 0.15f, cy - r * 0.15f), r * 0.75f),
        radius = r * 0.56f,
        center = Offset(cx, cy)
    )
    drawCircle(FrostingWhite.copy(alpha = 0.9f), radius = r * 0.22f, center = Offset(cx - r * 0.08f, cy - r * 0.08f))
}

private fun DrawScope.drawFloatingStar(star: StarRuntime, time: Float) {
    if (star.collected && star.collectAnim >= 1f) return
    val bob = sin(time * 3.8f + star.def.x * 0.02f) * 9f
    val alpha = if (star.collected) 1f - star.collectAnim else 1f
    scale(scale = if (star.collected) 1f + star.collectAnim * 0.8f else 1f, pivot = Offset(star.def.x, star.def.y + bob)) {
        drawCircle(HoneyGold.copy(alpha = 0.26f * alpha), radius = star.def.radius * 1.38f, center = Offset(star.def.x, star.def.y + bob))
        drawCandyStar(Offset(star.def.x, star.def.y + bob), star.def.radius, HoneyGold.copy(alpha = alpha), HoneyGoldDeep.copy(alpha = alpha), sin(time * 1.8f) * 14f)
    }
}

private fun DrawScope.drawParticles(particles: List<Particle>) {
    for (p in particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        when {
            p.isStar -> drawCandyStar(Offset(p.x, p.y), p.size, p.color.copy(alpha = alpha), FrostingWhite.copy(alpha = alpha * 0.6f), p.rotation * 57f)
            p.isCircle -> drawCircle(p.color.copy(alpha = alpha), radius = p.size * 0.65f, center = Offset(p.x, p.y))
            else -> rotate(degrees = p.rotation * 57f, pivot = Offset(p.x, p.y)) {
                drawRoundRect(p.color.copy(alpha = alpha), Offset(p.x - p.size * 0.65f, p.y - p.size * 0.35f), Size(p.size * 1.3f, p.size * 0.7f), CornerRadius(3f, 3f))
            }
        }
    }
}

private fun DrawScope.drawUpChevron(center: Offset, size: Float, color: Color) {
    val path = Path().apply { moveTo(center.x - size, center.y + size * 0.45f); lineTo(center.x, center.y - size * 0.45f); lineTo(center.x + size, center.y + size * 0.45f) }
    drawPath(path, color = color, style = Stroke(width = size * 0.34f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawDownChevron(center: Offset, size: Float, color: Color) {
    val path = Path().apply { moveTo(center.x - size, center.y - size * 0.45f); lineTo(center.x, center.y + size * 0.45f); lineTo(center.x + size, center.y - size * 0.45f) }
    drawPath(path, color = color, style = Stroke(width = size * 0.34f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
