package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameEngine
import com.example.game.SpriteAtlas
import com.example.game.drawBackdropCoverParallax
import com.example.game.drawCandyStar
import com.example.game.drawFactoryWorld
import com.example.ui.theme.BakeryCream
import com.example.ui.theme.BakeryVanillaCard
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.FrostingWhite
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDeep
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.StrawberryTertiary
import kotlin.math.max
import kotlin.math.sin

/**
 * Act 2 — Multi-room scrolling bakery factory world with damped 2D FactoryCamera,
 * transparent glass Pneumatic Vacuum Pipes, frosting/topping stations, and a mini room progress bar.
 */
@Composable
fun GameScreen(
    uiState: GameUiState,
    engine: GameEngine,
    spriteAtlas: SpriteAtlas,
    onHome: () -> Unit,
    onRestart: () -> Unit,
    onHelp: () -> Unit,
    onToggleMute: () -> Unit
) {
    BackHandler(onBack = onHome)

    var frameTick by remember { mutableLongStateOf(0L) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    engine.update(dt)
                }
                lastNanos = frameNanos
                frameTick = frameNanos
            }
        }
    }

    val gameWorldCd = stringResource(R.string.cd_game_world)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BakeryCream)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    canvasSize = size
                    engine.camera.updateViewport(size.width.toFloat(), size.height.toFloat())
                    engine.camera.snapTo(engine.charX, engine.charY)
                }
                .testTag("factory_game_canvas")
                .semantics { contentDescription = gameWorldCd }
                .pointerInput(engine, canvasSize) {
                    detectTapGestures { tapOffset ->
                        val worldX = engine.camera.screenToWorldX(tapOffset.x)
                        val worldY = engine.camera.screenToWorldY(tapOffset.y)
                        engine.handleTap(worldX, worldY)
                    }
                }
        ) {
            @Suppress("UNUSED_EXPRESSION")
            frameTick

            val cam = engine.camera
            if (cam.scaleFactor <= 0.001f) {
                cam.updateViewport(size.width, size.height)
            }
            val s = cam.scaleFactor

            // 3D Diorama backdrop with subtle 0.25f horizontal parallax!
            val backdrop = spriteAtlas.backdropForLevel(engine.level)
            if (backdrop != null) {
                drawBackdropCoverParallax(
                    image = backdrop,
                    targetWidth = size.width,
                    targetHeight = size.height,
                    parallaxOffsetPx = -cam.x * 0.25f * s
                )
                // Level 5 royal purple tint + drifting golden sparkles over plum bakery backdrop
                if (engine.level.theme.isRoyalTheme) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF4A1D7A).copy(alpha = 0.28f),
                                Color(0xFF6B32A8).copy(alpha = 0.20f),
                                Color(0xFFD49A2A).copy(alpha = 0.14f)
                            )
                        )
                    )
                    val t = engine.elapsedTime
                    for (i in 0..16) {
                        val px = ((i * 193f + t * (16f + (i % 4) * 5f)) % (size.width + 60f)) - 30f
                        val py = ((i * 127f + sin(t * 1.1f + i) * 36f) % size.height)
                        val twinkle = (sin(t * 2.8f + i * 1.3f) + 1f) * 0.5f
                        drawCandyStar(
                            center = Offset(px, py),
                            outerRadius = (6f + twinkle * 7f) * (s * 0.65f).coerceIn(0.8f, 1.5f),
                            fillColor = HoneyGold.copy(alpha = 0.30f + twinkle * 0.55f),
                            strokeColor = FrostingWhite.copy(alpha = 0.25f + twinkle * 0.40f),
                            rotationDeg = t * 22f + i * 28f
                        )
                    }
                }
                // Soft warm perimeter vignette keeping full diorama clarity at the center
                val vigR = max(size.width, size.height) * 0.78f
                drawRect(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1.0f to Color(0x563A1D0D)
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.48f),
                        radius = vigR
                    )
                )
            } else {
                drawRect(color = BakeryCream)
            }

            scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
                translate(left = -cam.x, top = -cam.y) {
                    drawFactoryWorld(engine, spriteAtlas)
                }
            }
        }

        // Top HUD: Home / Restart / Smart Help Lightbulb on left, compact progress pill centered, Stars + Mute on right
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        val rescueArmed = engine.isRescueArmed
        val infiniteTransition = rememberInfiniteTransition(label = "hud_help_pulse")
        val helpPulse by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.11f,
            animationSpec = infiniteRepeatable(tween(620), RepeatMode.Reverse),
            label = "help_pulse_scale"
        )
        val glowPulse by infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.62f,
            animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
            label = "help_glow_alpha"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BouncyHudButton(
                    icon = Icons.Rounded.Home,
                    contentDesc = stringResource(R.string.cd_home),
                    testTag = "game_home_button",
                    buttonSize = 56.dp,
                    iconSize = 30.dp,
                    containerColor = BakeryVanillaCard.copy(alpha = 0.96f),
                    borderColor = LavenderSoft,
                    iconTint = LavenderDeep,
                    onClick = onHome
                )

                BouncyHudButton(
                    icon = Icons.Rounded.Refresh,
                    contentDesc = stringResource(R.string.cd_restart_level),
                    testTag = "game_respawn_button",
                    buttonSize = 56.dp,
                    iconSize = 30.dp,
                    containerColor = BakeryVanillaCard.copy(alpha = 0.96f),
                    borderColor = LavenderSoft,
                    iconTint = LavenderPrimary,
                    onClick = onRestart
                )

                // Slightly larger glowing warm-gold Smart Help & Magic Rescue button!
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    // Warm golden aura halo behind lightbulb (intensifies when hint/rescue is armed)
                    Box(
                        modifier = Modifier
                            .size(if (rescueArmed) 72.dp else 66.dp)
                            .scale(if (rescueArmed) helpPulse else 1f)
                            .clip(CircleShape)
                            .background(
                                HoneyGold.copy(alpha = if (rescueArmed) glowPulse else 0.24f)
                            )
                    )
                    BouncyHudButton(
                        icon = if (rescueArmed) Icons.Rounded.Cloud else Icons.Rounded.Lightbulb,
                        badgeIcon = if (rescueArmed) Icons.Rounded.AutoAwesome else null,
                        contentDesc = stringResource(if (rescueArmed) R.string.cd_magic_rescue else R.string.cd_help_hint),
                        testTag = "game_help_button",
                        buttonSize = 64.dp,
                        iconSize = 34.dp,
                        containerColor = if (rescueArmed) Color(0xFFFFF4C2) else Color(0xFFFFE06B),
                        borderColor = if (rescueArmed) FrostingWhite else HoneyGoldDeep,
                        borderWidth = if (rescueArmed) 3.5.dp else 3.dp,
                        iconTint = if (rescueArmed) LavenderDeep else CocoaInk,
                        extraScale = if (rescueArmed) helpPulse else 1f,
                        onClick = onHelp
                    )
                }
            }

            // Compact Mini Room Progress Bar (1 -> 2 -> 3 -> Shop)
            FactoryProgressPill(
                progress01 = engine.factoryProgress01
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val starsCd = stringResource(R.string.cd_stars_collected)
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = BakeryVanillaCard.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, LavenderSoft),
                    shadowElevation = 4.dp,
                    modifier = Modifier.semantics { contentDescription = "$starsCd ${uiState.starsCollected} / ${uiState.totalStars}" }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(uiState.totalStars.coerceAtLeast(3)) { idx ->
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (idx < uiState.starsCollected) HoneyGold else LavenderSoft,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                BouncyHudButton(
                    icon = if (uiState.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDesc = stringResource(if (uiState.isMuted) R.string.cd_unmute else R.string.cd_mute),
                    testTag = "game_mute_button",
                    buttonSize = 56.dp,
                    iconSize = 30.dp,
                    containerColor = BakeryVanillaCard.copy(alpha = 0.96f),
                    borderColor = if (uiState.isMuted) StrawberryTertiary else MintSecondary,
                    iconTint = if (uiState.isMuted) StrawberryTertiary else MintDeep,
                    onClick = onToggleMute
                )
            }
        }
    }
}

/**
 * Pure iconic toddler-friendly HUD button with generous 56dp+ touch target
 * and playful spring squash-and-bounce press feedback.
 */
@Composable
private fun BouncyHudButton(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    buttonSize: Dp,
    iconSize: Dp,
    containerColor: Color,
    borderColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    borderWidth: Dp = 2.5.dp,
    badgeIcon: ImageVector? = null,
    extraScale: Float = 1f
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.86f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "hud_btn_bounce"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (isPressed) 2.dp else 6.dp,
        modifier = Modifier
            .size(buttonSize)
            .scale(pressScale * extraScale)
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            if (badgeIcon != null) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = HoneyGoldDeep,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 7.dp, end = 7.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FactoryProgressPill(
    progress01: Float
) {
    val progressCd = stringResource(R.string.cd_room_progress)
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = BakeryVanillaCard.copy(alpha = 0.92f),
        border = BorderStroke(2.5.dp, LavenderSoft),
        shadowElevation = 4.dp,
        modifier = Modifier
            .height(48.dp)
            .semantics { contentDescription = progressCd }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Room 1, 2, 3 indicator dots
            val rooms = listOf(0.05f, 0.35f, 0.68f)
            rooms.forEachIndexed { idx, threshold ->
                val active = progress01 >= threshold
                Box(
                    modifier = Modifier
                        .size(if (active) 22.dp else 18.dp)
                        .clip(CircleShape)
                        .background(if (active) MintSecondary else LavenderSoft)
                )
                if (idx < rooms.lastIndex) {
                    val segFill = ((progress01 - threshold) / 0.30f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(LavenderSoft)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(segFill)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MintSecondary)
                        )
                    }
                }
            }
            // Final shop delivery connector + Shop icon
            val finalSeg = ((progress01 - 0.68f) / 0.28f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(LavenderSoft)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(finalSeg)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(LavenderPrimary)
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (progress01 >= 0.94f) LavenderPrimary else LavenderSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = if (progress01 >= 0.94f) FrostingWhite else LavenderDeep,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
