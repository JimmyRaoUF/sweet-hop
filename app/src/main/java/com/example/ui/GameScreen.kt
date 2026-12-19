package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameEngine
import com.example.game.drawFactoryWorld
import com.example.ui.theme.BakeryCream
import com.example.ui.theme.BakeryVanillaCard
import com.example.ui.theme.FrostingWhite
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderPrimary
import com.example.ui.theme.LavenderSoft
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.StrawberryTertiary

/**
 * Act 2 — Multi-room scrolling bakery factory world with damped 2D FactoryCamera,
 * transparent glass Pneumatic Vacuum Pipes, frosting/topping stations, and a mini room progress bar.
 */
@Composable
fun GameScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onHome: () -> Unit,
    onRespawn: () -> Unit,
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

            // Seamless warm bakery background behind world bounds
            drawRect(color = BakeryCream)

            scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
                translate(left = -cam.x, top = -cam.y) {
                    drawFactoryWorld(engine)
                }
            }
        }

        // Top HUD: Home/Respawn on left, Mini Room Progress Bar (1 -> 2 -> 3 -> Shop) in center, Stars + Mute on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val homeCd = stringResource(R.string.cd_home)
                Surface(
                    onClick = onHome,
                    shape = CircleShape,
                    color = BakeryVanillaCard.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, LavenderSoft),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("game_home_button")
                        .semantics { contentDescription = homeCd }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Home, contentDescription = null, tint = LavenderDeep, modifier = Modifier.size(28.dp))
                    }
                }

                val respawnCd = stringResource(R.string.cd_respawn)
                Surface(
                    onClick = onRespawn,
                    shape = CircleShape,
                    color = BakeryVanillaCard.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, LavenderSoft),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("game_respawn_button")
                        .semantics { contentDescription = respawnCd }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = LavenderPrimary, modifier = Modifier.size(28.dp))
                    }
                }
            }

            // Mini Room Progress Bar: Room 1 -> Room 2 -> Room 3 -> Shop
            @Suppress("UNUSED_EXPRESSION")
            frameTick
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

                val muteCd = stringResource(if (uiState.isMuted) R.string.cd_unmute else R.string.cd_mute)
                Surface(
                    onClick = onToggleMute,
                    shape = CircleShape,
                    color = BakeryVanillaCard.copy(alpha = 0.94f),
                    border = BorderStroke(2.5.dp, if (uiState.isMuted) StrawberryTertiary else MintSecondary),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("game_mute_button")
                        .semantics { contentDescription = muteCd }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (uiState.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (uiState.isMuted) StrawberryTertiary else MintDeep,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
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
