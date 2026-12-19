package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BakeStage
import com.example.game.CharacterType
import com.example.game.FrostingColor
import com.example.game.LevelData
import com.example.game.OrderDef
import com.example.game.Particle
import com.example.game.STOREFRONT_HEIGHT
import com.example.game.STOREFRONT_WIDTH
import com.example.game.SpriteAtlas
import com.example.game.ToppingType
import com.example.game.drawBackdropCoverParallax
import com.example.game.drawBakeryCharacter
import com.example.game.drawCandyStar
import com.example.game.drawCustomer
import com.example.game.drawSpriteFit
import com.example.game.drawToppingBadgeIcon
import com.example.ui.theme.BakeryCream
import com.example.ui.theme.BakeryCreamWarm
import com.example.ui.theme.BakeryVanillaCard
import com.example.ui.theme.CaramelWood
import com.example.ui.theme.CaramelWoodDark
import com.example.ui.theme.CaramelWoodLight
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.ConfettiColors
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
import com.example.ui.theme.StrawberryBright
import com.example.ui.theme.StrawberryTertiary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class FlyingCoin(
    val startX: Float,
    val startY: Float,
    var progress: Float = 0f
)

private data class FloatingHeart(
    var x: Float,
    var y: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    var maxLife: Float,
    var swayPhase: Float
)

/**
 * Shared cozy pastel bakery storefront serving BOTH:
 * - Act 1 (isDeliveryAct = false): Customer walks in, waves, displays visual order bubble; child picks
 *   character/frosting/topping and taps pulsing Bake button to drop raw pastry down the glass chute.
 * - Act 3 (isDeliveryAct = true): Finished pastry shoots out of the ceiling glass delivery pipe onto
 *   the dome plate; customer celebrates with hearts and puts 3 shiny gold coins on the counter; child
 *   taps coins or the vintage purple-and-brass Cash Register to trigger Cha-Ching!, drawer pop, receipt,
 *   confetti, and Replay / Next Customer buttons.
 */
@Composable
fun StorefrontScene(
    isDeliveryAct: Boolean,
    order: OrderDef,
    selectedLevelIndex: Int,
    selectedCharacter: CharacterType,
    deliveredFrosting: FrostingColor,
    deliveredToppings: List<ToppingType>,
    deliveredBakeStage: BakeStage,
    starsCollected: Int,
    totalStars: Int,
    isMuted: Boolean,
    spriteAtlas: SpriteAtlas? = null,
    onSelectCharacter: (CharacterType) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onChuteAnimationFinished: () -> Unit,
    onCustomerWaveSound: () -> Unit,
    onChuteDropSound: () -> Unit,
    onPipeWhooshSound: () -> Unit,
    onCoinClinkSound: (Int) -> Unit,
    onChaChingSound: () -> Unit,
    onReceiptZipSound: () -> Unit,
    onEatBiteSound: (Int) -> Unit = {},
    onYummyGiggleSound: () -> Unit = {},
    onToggleMute: () -> Unit,
    onReplayOrder: () -> Unit,
    onNextCustomer: () -> Unit
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var sceneTime by remember { mutableFloatStateOf(0f) }

    // Act 1 customer walk-in & chute drop animation state
    var customerWalkProgress by remember(isDeliveryAct, order) { mutableFloatStateOf(if (isDeliveryAct) 1f else 0f) }
    var wavedOnce by remember(isDeliveryAct, order) { mutableStateOf(false) }
    var isDroppingInChute by remember(isDeliveryAct, order) { mutableStateOf(false) }
    var chuteDropProgress by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var chuteCompleted by remember(isDeliveryAct, order) { mutableStateOf(false) }

    // Act 3 delivery pipe shoot-out & interactive cash register checkout state
    var deliveryProgress by remember(isDeliveryAct, order) { mutableFloatStateOf(if (isDeliveryAct) 0f else 1f) }
    var deliveryLanded by remember(isDeliveryAct, order) { mutableStateOf(false) }
    var pipeSoundPlayed by remember(isDeliveryAct, order) { mutableStateOf(false) }
    var coinsPaidCount by remember(isDeliveryAct, order) { mutableIntStateOf(0) }
    var isCheckoutComplete by remember(isDeliveryAct, order) { mutableStateOf(false) }
    var registerOpenAnim by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var receiptAnim by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var registerBounceAnim by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var chimeArcAnim by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var heartSpawnTimer by remember { mutableFloatStateOf(0f) }
    var confettiTimer by remember { mutableFloatStateOf(0f) }

    // Act 3 joyful 3-bite customer eating animation state
    var isEating by remember(isDeliveryAct, order) { mutableStateOf(false) }
    var eatTimer by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var bitesTaken by remember(isDeliveryAct, order) { mutableIntStateOf(0) }
    var biteBounceAnim by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var pastryDisplayScale by remember(isDeliveryAct, order) { mutableFloatStateOf(1f) }
    var pastryRegenTimer by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }
    var autoAteOnce by remember(isDeliveryAct, order) { mutableStateOf(false) }
    var postLandTimer by remember(isDeliveryAct, order) { mutableFloatStateOf(0f) }

    val flyingCoins = remember(isDeliveryAct, order) { mutableStateListOf<FlyingCoin>() }
    val hearts = remember(isDeliveryAct, order) { mutableStateListOf<FloatingHeart>() }
    val particles = remember(isDeliveryAct, order) { mutableStateListOf<Particle>() }

    // Coin resting slots on the counter (3 big shiny coins!)
    val coinSlots = remember {
        listOf(
            Offset(635f, 412f),
            Offset(728f, 412f),
            Offset(821f, 412f)
        )
    }
    val registerCenter = remember { Offset(1005f, 368f) }
    var coinsDispatched by remember(isDeliveryAct, order) { mutableIntStateOf(0) }

    // Trigger checkout sound & receipt when all 3 coins reach the register
    fun triggerCheckoutComplete() {
        if (!isCheckoutComplete) {
            isCheckoutComplete = true
            registerBounceAnim = 1f
            chimeArcAnim = 1f
            onChaChingSound()
            onReceiptZipSound()
            repeat(42) {
                particles.add(
                    Particle(
                        x = 180f + Random.nextFloat() * 920f,
                        y = -20f,
                        vx = (Random.nextFloat() - 0.5f) * 260f,
                        vy = Random.nextFloat() * 160f + 40f,
                        size = 10f + Random.nextFloat() * 10f,
                        color = ConfettiColors[Random.nextInt(ConfettiColors.size)],
                        life = 2.0f + Random.nextFloat() * 1.4f,
                        maxLife = 3.4f,
                        rotation = Random.nextFloat() * 6.28f,
                        vRot = (Random.nextFloat() - 0.5f) * 10f,
                        isStar = Random.nextFloat() < 0.25f,
                        isCircle = Random.nextFloat() < 0.2f,
                        gravityScale = 0.35f
                    )
                )
            }
        }
    }

    fun spawnPastryCrumbs(originX: Float, originY: Float, count: Int) {
        val crumbColors = listOf(Color(0xFFD9A36B), Color(0xFFB87846), deliveredFrosting.color, HoneyGold, FrostingWhite)
        repeat(count) { i ->
            val ang = -PI.toFloat() * (0.15f + Random.nextFloat() * 0.70f)
            val spd = 110f + Random.nextFloat() * 140f
            particles.add(
                Particle(
                    x = originX + (Random.nextFloat() - 0.5f) * 34f,
                    y = originY + (Random.nextFloat() - 0.5f) * 20f,
                    vx = cos(ang) * spd + (if (i % 2 == 0) 45f else -25f),
                    vy = sin(ang) * spd - 45f,
                    size = 6f + Random.nextFloat() * 6f,
                    color = crumbColors[i % crumbColors.size],
                    life = 0.55f + Random.nextFloat() * 0.35f,
                    maxLife = 0.9f,
                    isCircle = true,
                    gravityScale = 0.95f
                )
            )
        }
    }

    fun startEatingSequence() {
        if (!isDeliveryAct || !deliveryLanded) return
        isEating = true
        eatTimer = 0f
        bitesTaken = 0
        pastryRegenTimer = 0f
        biteBounceAnim = 0.6f
        pastryDisplayScale = 1f
    }

    fun payNextCoin() {
        if (!isDeliveryAct || !deliveryLanded || coinsDispatched >= 3) return
        val slot = coinSlots[coinsDispatched]
        coinsDispatched++
        flyingCoins.add(FlyingCoin(startX = slot.x, startY = slot.y, progress = 0f))
        onCoinClinkSound(coinsDispatched - 1)
    }

    LaunchedEffect(isDeliveryAct, order) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastNanos = nanos
                sceneTime += dt
                frameTick = nanos

                // Act 1 walk-in & wave
                if (!isDeliveryAct) {
                    if (customerWalkProgress < 1f) {
                        customerWalkProgress = (customerWalkProgress + dt * 1.35f).coerceAtMost(1f)
                        if (customerWalkProgress >= 0.85f && !wavedOnce) {
                            wavedOnce = true
                            onCustomerWaveSound()
                        }
                    }
                    if (isDroppingInChute && !chuteCompleted) {
                        chuteDropProgress += dt * 1.15f
                        if (chuteDropProgress >= 1f) {
                            chuteCompleted = true
                            onChuteAnimationFinished()
                        }
                    }
                } else {
                    // Act 3 pastry shoots down ceiling glass pipe!
                    if (!pipeSoundPlayed) {
                        pipeSoundPlayed = true
                        onPipeWhooshSound()
                    }
                    if (deliveryProgress < 1f) {
                        deliveryProgress = (deliveryProgress + dt * 1.05f).coerceAtMost(1f)
                        if (deliveryProgress >= 1f && !deliveryLanded) {
                            deliveryLanded = true
                            // Celebrate landing with happy sparkles!
                            repeat(18) { i ->
                                val ang = (i.toFloat() / 18f) * 2f * PI.toFloat()
                                val spd = 90f + Random.nextFloat() * 140f
                                particles.add(
                                    Particle(
                                        x = 278f,
                                        y = 370f,
                                        vx = cos(ang) * spd,
                                        vy = sin(ang) * spd - 60f,
                                        size = 9f + Random.nextFloat() * 8f,
                                        color = if (i % 2 == 0) HoneyGold else ConfettiColors[i % ConfettiColors.size],
                                        life = 0.7f + Random.nextFloat() * 0.4f,
                                        maxLife = 1.1f,
                                        isStar = true,
                                        gravityScale = 0.35f
                                    )
                                )
                            }
                        }
                    }

                    // Auto-trigger joyful 3-bite eating show shortly after landing + handle tap-to-feed!
                    if (deliveryLanded) {
                        postLandTimer += dt
                        if (!autoAteOnce && postLandTimer >= 0.78f) {
                            autoAteOnce = true
                            startEatingSequence()
                        }

                        if (isEating) {
                            eatTimer += dt
                            val nextBiteAt = when (bitesTaken) {
                                0 -> 0.12f
                                1 -> 0.56f
                                2 -> 1.00f
                                else -> 999f
                            }
                            if (bitesTaken < 3 && eatTimer >= nextBiteAt) {
                                val currentBite = bitesTaken
                                bitesTaken++
                                biteBounceAnim = 1f
                                onEatBiteSound(currentBite)
                                spawnPastryCrumbs(288f, 360f, 10)
                                // Also pop a happy mini heart on each bite
                                hearts.add(
                                    FloatingHeart(
                                        x = 475f + (Random.nextFloat() - 0.5f) * 110f,
                                        y = 232f,
                                        vy = -78f,
                                        size = 22f,
                                        life = 1.4f,
                                        maxLife = 1.4f,
                                        swayPhase = Random.nextFloat() * 6.28f
                                    )
                                )
                            }
                            if (bitesTaken >= 3 && eatTimer >= 1.38f) {
                                isEating = false
                                pastryRegenTimer = 1.05f
                                onYummyGiggleSound()
                                repeat(4) { i ->
                                    hearts.add(
                                        FloatingHeart(
                                            x = 450f + (i - 1.5f) * 44f,
                                            y = 216f - (i % 2) * 24f,
                                            vy = -88f - Random.nextFloat() * 30f,
                                            size = 24f + Random.nextFloat() * 10f,
                                            life = 1.65f,
                                            maxLife = 1.65f,
                                            swayPhase = i * 1.4f
                                        )
                                    )
                                }
                                repeat(14) { i ->
                                    val ang = (i.toFloat() / 14f) * 2f * PI.toFloat()
                                    particles.add(
                                        Particle(
                                            x = 485f,
                                            y = 250f,
                                            vx = cos(ang) * 120f,
                                            vy = sin(ang) * 120f - 45f,
                                            size = 9f,
                                            color = if (i % 2 == 0) HoneyGold else ConfettiColors[i % ConfettiColors.size],
                                            life = 0.72f,
                                            maxLife = 0.72f,
                                            isStar = true,
                                            gravityScale = 0.25f
                                        )
                                    )
                                }
                            }
                        }

                        // Gently pop the finished pastry back after the "yummy!" celebration so the child can feed again
                        if (pastryRegenTimer > 0f) {
                            pastryRegenTimer = (pastryRegenTimer - dt).coerceAtLeast(0f)
                            if (pastryRegenTimer == 0f) {
                                bitesTaken = 0
                                biteBounceAnim = 0.9f
                                repeat(10) { i ->
                                    val ang = (i.toFloat() / 10f) * 2f * PI.toFloat()
                                    particles.add(
                                        Particle(
                                            x = 278f,
                                            y = 365f,
                                            vx = cos(ang) * 90f,
                                            vy = sin(ang) * 90f - 25f,
                                            size = 8f,
                                            color = FrostingWhite,
                                            life = 0.55f,
                                            maxLife = 0.55f,
                                            isStar = i % 2 == 0,
                                            isCircle = i % 2 != 0,
                                            gravityScale = 0.1f
                                        )
                                    )
                                }
                            }
                        }

                        if (biteBounceAnim > 0f) {
                            biteBounceAnim = (biteBounceAnim - dt * 3.8f).coerceAtLeast(0f)
                        }
                        val targetScale = when (bitesTaken) {
                            0 -> 1.0f
                            1 -> 0.80f
                            2 -> 0.58f
                            else -> 0.36f
                        }
                        pastryDisplayScale += (targetScale - pastryDisplayScale) * (dt * 12f).coerceAtMost(1f)

                        // Floating hearts around happy customer!
                        heartSpawnTimer -= dt
                        if (heartSpawnTimer <= 0f) {
                            heartSpawnTimer = if (isCheckoutComplete || isEating) 0.28f else 0.55f
                            hearts.add(
                                FloatingHeart(
                                    x = 465f + (Random.nextFloat() - 0.5f) * 160f,
                                    y = 240f,
                                    vy = -65f - Random.nextFloat() * 35f,
                                    size = 18f + Random.nextFloat() * 12f,
                                    life = 1.6f,
                                    maxLife = 1.6f,
                                    swayPhase = Random.nextFloat() * 6.28f
                                )
                            )
                        }
                    }

                    // Update flying coins curving smoothly into the Cash Register
                    val coinIt = flyingCoins.iterator()
                    while (coinIt.hasNext()) {
                        val fc = coinIt.next()
                        fc.progress += dt * 1.95f
                        if (fc.progress >= 1f) {
                            coinIt.remove()
                            coinsPaidCount++
                            registerBounceAnim = 1f
                            chimeArcAnim = 1f
                            // Burst tiny gold sparkles at register slot
                            repeat(8) { i ->
                                val ang = (i.toFloat() / 8f) * 2f * PI.toFloat()
                                particles.add(
                                    Particle(
                                        x = registerCenter.x,
                                        y = registerCenter.y - 35f,
                                        vx = cos(ang) * 110f,
                                        vy = sin(ang) * 110f - 40f,
                                        size = 8f,
                                        color = HoneyGold,
                                        life = 0.45f,
                                        maxLife = 0.45f,
                                        isStar = true,
                                        gravityScale = 0.25f
                                    )
                                )
                            }
                            if (coinsPaidCount >= 3) {
                                triggerCheckoutComplete()
                            }
                        }
                    }

                    // Decay cash register bounce and brass bell chime arcs smoothly
                    if (registerBounceAnim > 0f) {
                        registerBounceAnim = (registerBounceAnim - dt * 3.4f).coerceAtLeast(0f)
                    }
                    if (chimeArcAnim > 0f) {
                        chimeArcAnim = (chimeArcAnim - dt * 1.85f).coerceAtLeast(0f)
                    }

                    // Cash drawer spring open + curly receipt unroll!
                    if (isCheckoutComplete) {
                        registerOpenAnim = (registerOpenAnim + dt * 4.5f).coerceAtMost(1f)
                        receiptAnim = (receiptAnim + dt * 2.2f).coerceAtMost(1f)
                        confettiTimer -= dt
                        if (confettiTimer <= 0f) {
                            confettiTimer = 0.22f
                            particles.add(
                                Particle(
                                    x = 120f + Random.nextFloat() * 1040f,
                                    y = -15f,
                                    vx = (Random.nextFloat() - 0.5f) * 120f,
                                    vy = 90f + Random.nextFloat() * 80f,
                                    size = 10f + Random.nextFloat() * 8f,
                                    color = ConfettiColors[Random.nextInt(ConfettiColors.size)],
                                    life = 2.4f,
                                    maxLife = 2.4f,
                                    rotation = Random.nextFloat() * 6.28f,
                                    vRot = (Random.nextFloat() - 0.5f) * 9f,
                                    isStar = Random.nextFloat() < 0.2f,
                                    gravityScale = 0.25f
                                )
                            )
                        }
                    }
                }

                // Update floating hearts
                val heartIt = hearts.iterator()
                while (heartIt.hasNext()) {
                    val h = heartIt.next()
                    h.life -= dt
                    if (h.life <= 0f) heartIt.remove() else {
                        h.y += h.vy * dt
                        h.swayPhase += dt * 3.5f
                    }
                }

                // Update particles
                val pIt = particles.iterator()
                while (pIt.hasNext()) {
                    val p = pIt.next()
                    p.life -= dt
                    if (p.life <= 0f) pIt.remove() else {
                        p.vy += 420f * p.gravityScale * dt
                        p.x += p.vx * dt
                        p.y += p.vy * dt
                        p.rotation += p.vRot * dt
                    }
                }
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "storefront_pulse")
    val bakePulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "bake_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3ECFF))
    ) {
        // Full-bleed Storefront Canvas!
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .testTag(if (isDeliveryAct) "storefront_delivery_canvas" else "storefront_order_canvas")
                .pointerInput(isDeliveryAct, deliveryLanded, coinsDispatched, canvasSize) {
                    detectTapGestures { tapOffset ->
                        val w = canvasSize.width.toFloat()
                        val h = canvasSize.height.toFloat()
                        if (w <= 0f || h <= 0f) return@detectTapGestures
                        val scaleFactor = min(w / STOREFRONT_WIDTH, h / STOREFRONT_HEIGHT)
                        val offsetX = (w - STOREFRONT_WIDTH * scaleFactor) * 0.5f
                        val offsetY = (h - STOREFRONT_HEIGHT * scaleFactor) * 0.5f
                        val wx = (tapOffset.x - offsetX) / scaleFactor
                        val wy = (tapOffset.y - offsetY) / scaleFactor

                        if (isDeliveryAct && deliveryLanded) {
                            // Generous tap on ANY remaining gold coin OR the cash register!
                            val tappedCoin = coinsDispatched < 3 && coinSlots.drop(coinsDispatched).any { slot ->
                                hypot(wx - slot.x, wy - slot.y) <= 68f
                            }
                            val tappedRegister = coinsDispatched < 3 && hypot(wx - registerCenter.x, wy - registerCenter.y) <= 135f
                            if (tappedCoin || tappedRegister) {
                                payNextCoin()
                            } else {
                                // Tapping the delivered pastry OR the animal customer triggers the joyful eating show!
                                val tappedPastry = hypot(wx - 278f, wy - 365f) <= 108f
                                val tappedCustomer = hypot(wx - 485f, wy - 320f) <= 138f
                                if (tappedPastry || tappedCustomer) {
                                    startEatingSequence()
                                }
                            }
                        }
                    }
                }
        ) {
            @Suppress("UNUSED_EXPRESSION")
            frameTick

            val scaleFactor = min(size.width / STOREFRONT_WIDTH, size.height / STOREFRONT_HEIGHT)
            val offsetX = (size.width - STOREFRONT_WIDTH * scaleFactor) * 0.5f
            val offsetY = (size.height - STOREFRONT_HEIGHT * scaleFactor) * 0.5f

            val plumBackdrop = spriteAtlas?.bgBakeryPlum
            if (plumBackdrop != null) {
                drawBackdropCoverParallax(
                    image = plumBackdrop,
                    targetWidth = size.width,
                    targetHeight = size.height,
                    parallaxOffsetPx = 0f
                )
                // Soft warm perimeter vignette keeping full diorama clarity at center
                val vigRadius = max(size.width, size.height) * 0.72f
                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to Color.Transparent,
                        0.60f to Color.Transparent,
                        1.0f to Color(0x5E1F1020),
                        center = Offset(size.width * 0.5f, size.height * 0.46f),
                        radius = vigRadius
                    )
                )
            } else {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFF2E9FF), BakeryCream, BakeryCreamWarm))
                )
            }

            translate(left = offsetX, top = offsetY) {
                scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero) {
                    // 1. Cozy Bakery Interior Background & Shelves (vector fallback when no diorama)
                    if (plumBackdrop == null) {
                        drawStorefrontBackdrop(sceneTime)
                    }

                    // 2. Waiting Animal Customer behind counter!
                    val easeWalk = 1f - (1f - customerWalkProgress) * (1f - customerWalkProgress)
                    val custX = -120f + easeWalk * 605f // walks in gracefully to x = 485
                    val eatJumpBoost = if (isDeliveryAct && isEating) abs(sin(sceneTime * 11.5f)) * 0.9f else 0f
                    val happyJump = when {
                        isDeliveryAct && isCheckoutComplete -> abs(sin(sceneTime * 7.2f)) + eatJumpBoost * 0.3f
                        isDeliveryAct && deliveryLanded -> max(abs(sin(sceneTime * 5.0f)) * 0.72f, eatJumpBoost)
                        else -> abs(sin(sceneTime * 2.5f)) * 0.14f
                    }
                    val eatLeanX = if (isDeliveryAct && isEating) -28f * sin(sceneTime * 7.5f).let { abs(it) } else 0f
                    val clayCustomer = spriteAtlas?.customerFor(order.customer)
                    if (clayCustomer != null) {
                        val isWalking = !isDeliveryAct && customerWalkProgress < 0.99f
                        val walkBob = if (isWalking) abs(sin(customerWalkProgress * PI.toFloat() * 6f)) * 16f else 0f
                        val jumpHeight = happyJump * (if (isDeliveryAct && isCheckoutComplete) 42f else 28f)
                        val breath = sin(sceneTime * 3.0f) * 0.025f
                        val chewSquash = if (isDeliveryAct && isEating) sin(sceneTime * 18.5f) * 0.07f else 0f
                        val bounceSquash = when {
                            isDeliveryAct && deliveryLanded -> sin(sceneTime * (if (isCheckoutComplete) 14.4f else 10f)) * 0.045f + chewSquash
                            else -> 0f
                        }
                        val waveTilt = when {
                            isDeliveryAct && isEating -> -6.5f * abs(sin(sceneTime * 8.2f))
                            isDeliveryAct && isCheckoutComplete -> sin(sceneTime * 7.5f) * 4.5f
                            !isDeliveryAct && customerWalkProgress > 0.8f -> sin(sceneTime * 4.2f) * 2.6f
                            else -> sin(sceneTime * 2.2f) * 1.2f
                        }
                        val pivotY = 446f - jumpHeight - walkBob
                        // Soft contact shadow on countertop behind display rail
                        drawOval(
                            color = Color(0x40261308),
                            topLeft = Offset(custX + eatLeanX - 96f, 434f),
                            size = Size(192f, 26f)
                        )
                        translate(left = custX + eatLeanX, top = pivotY) {
                            rotate(degrees = waveTilt, pivot = Offset.Zero) {
                                scale(
                                    scaleX = 1f - breath - bounceSquash,
                                    scaleY = 1f + breath + bounceSquash,
                                    pivot = Offset.Zero
                                ) {
                                    // Crisp 3D clay customer keeping painted face 100% clean
                                    drawSpriteFit(
                                        image = clayCustomer,
                                        center = Offset.Zero,
                                        maxWidth = 282f,
                                        maxHeight = 282f,
                                        bottomAlignY = 0f
                                    )
                                }
                            }
                        }
                    } else {
                        val custLookX: Float
                        val custLookY: Float
                        when {
                            !isDeliveryAct && isDroppingInChute -> { custLookX = 0.9f; custLookY = -0.1f }
                            !isDeliveryAct && customerWalkProgress > 0.8f -> { custLookX = 0.72f; custLookY = -0.35f }
                            !isDeliveryAct -> { custLookX = 0.5f; custLookY = 0f }
                            isDeliveryAct && !deliveryLanded -> { custLookX = -0.68f; custLookY = -0.62f }
                            isDeliveryAct && coinsDispatched > 0 && !isCheckoutComplete -> { custLookX = 0.78f; custLookY = 0.1f }
                            isDeliveryAct && isCheckoutComplete -> { custLookX = 0.15f; custLookY = -0.1f }
                            else -> { custLookX = -0.58f; custLookY = 0.25f }
                        }
                        drawCustomer(
                            type = order.customer,
                            centerX = custX,
                            centerY = 342f,
                            sizeRadius = 92f,
                            wavePhase = sceneTime * (if (isDeliveryAct) 7.5f else 4.2f),
                            happyJump = happyJump,
                            isBlinking = (sin(sceneTime * 0.85f) > 0.96f),
                            isExcited = isDeliveryAct && deliveryLanded,
                            lookDirX = custLookX,
                            lookDirY = custLookY,
                            breathPhase = sceneTime * 3.0f
                        )
                    }

                    // 2b. Optional Little Baker Host behind opposite side of counter (skipped cleanly if absent)
                    val bakerChef = spriteAtlas?.bakerChef
                    if (bakerChef != null) {
                        val bakerX = 775f
                        val bakerExcited = isDroppingInChute || coinsDispatched > 0 || isCheckoutComplete
                        val bakerJump = if (bakerExcited) abs(sin(sceneTime * 7.8f)) * 22f else 0f
                        val bakerBreath = sin(sceneTime * 2.8f + 1.1f) * 0.025f
                        val bakerTilt = if (bakerExcited) sin(sceneTime * 7.2f) * 4.5f else sin(sceneTime * 1.9f) * 1.4f
                        val bakerBaseY = 446f - bakerJump
                        drawOval(
                            color = Color(0x3C261308),
                            topLeft = Offset(bakerX - 78f, 434f),
                            size = Size(156f, 22f)
                        )
                        translate(left = bakerX, top = bakerBaseY) {
                            rotate(degrees = bakerTilt, pivot = Offset.Zero) {
                                scale(
                                    scaleX = 1f - bakerBreath,
                                    scaleY = 1f + bakerBreath,
                                    pivot = Offset.Zero
                                ) {
                                    drawSpriteFit(
                                        image = bakerChef,
                                        center = Offset.Zero,
                                        maxWidth = 235f,
                                        maxHeight = 235f,
                                        bottomAlignY = 0f
                                    )
                                }
                            }
                        }
                    }

                    // 3. Act 1 Visual Order Bubble (zero reading needed!)
                    if (!isDeliveryAct && customerWalkProgress > 0.8f && !isDroppingInChute) {
                        drawOrderBubble(order, sceneTime, spriteAtlas)
                    }

                    // 4. Ceiling Glass Delivery Pipe (left side of counter)
                    drawCeilingDeliveryPipe(sceneTime, isDeliveryAct && !deliveryLanded)

                    // 5. Right Side Glass Baking Chute (Act 1 drop chute!)
                    if (!isDeliveryAct) {
                        drawSideBakingChute(sceneTime, isDroppingInChute)
                    }

                    // 6. Glass Pastry Display Counter & Walnut Countertop
                    drawStorefrontCounter(useWalnutStyle = plumBackdrop != null)

                    // 7. Fancy Serving Plate / Glass Dome on Left Counter (Act 3!)
                    drawServingPlateAndDome(
                        centerX = 278f,
                        counterY = 428f,
                        showDome = isDeliveryAct && deliveryLanded,
                        time = sceneTime
                    )

                    // 8. Act 1 Raw Pastry Dropping Down the Glass Chute!
                    if (!isDeliveryAct && isDroppingInChute) {
                        val t = chuteDropProgress.coerceIn(0f, 1f)
                        val px: Float
                        val py: Float
                        if (t < 0.45f) {
                            val u = t / 0.45f
                            px = 960f + u * 185f
                            py = 520f - sin(u * PI.toFloat()) * 170f - u * 150f
                        } else {
                            val u = (t - 0.45f) / 0.55f
                            px = 1145f
                            py = 370f + u * u * 310f
                        }
                        drawBakeryCharacter(
                            type = selectedCharacter,
                            toppings = emptyList(),
                            centerX = px,
                            centerY = py,
                            radius = if (spriteAtlas?.pastryRawDough != null) 56f else 48f,
                            rotationRad = t * 5f,
                            squashX = 0.88f,
                            squashY = 1.16f,
                            isExcited = true,
                            frosting = order.frosting,
                            showFrosting = false,
                            bakeStage = BakeStage.RAW_DOUGH,
                            spriteAtlas = spriteAtlas
                        )
                    }

                    // 9. Act 3 Finished Pastry Shooting Out Ceiling Pipe onto Dome Plate!
                    if (isDeliveryAct) {
                        val hasBakedClay = spriteAtlas?.bakedPastryFor(selectedCharacter) != null
                        val t = deliveryProgress.coerceIn(0f, 1f)
                        val px = 278f
                        val landY = if (hasBakedClay) 365f else 377f
                        val biteHop = sin(biteBounceAnim * PI.toFloat()) * 16f
                        val biteScale = if (t < 1f) 1f else pastryDisplayScale
                        val biteSquash = sin(biteBounceAnim * PI.toFloat() * 2f) * biteBounceAnim * 0.14f
                        val py = if (t < 1f) {
                            95f + t * t * (landY - 95f)
                        } else {
                            landY + (1f - biteScale) * 26f - biteHop - abs(sin(sceneTime * 3.8f)) * (if (isCheckoutComplete) 12f else 6f)
                        }
                        drawBakeryCharacter(
                            type = selectedCharacter,
                            toppings = deliveredToppings,
                            centerX = px,
                            centerY = py,
                            radius = (if (hasBakedClay) 58f else 50f) * biteScale,
                            squashX = if (t < 1f) 0.86f else (1f + biteSquash),
                            squashY = if (t < 1f) 1.18f else (1f - biteSquash),
                            isExcited = deliveryLanded,
                            frosting = deliveredFrosting,
                            showFrosting = true,
                            bakeStage = deliveredBakeStage,
                            breathPhase = sceneTime * 3.8f,
                            spriteAtlas = spriteAtlas,
                            showContactShadow = deliveryLanded && hasBakedClay
                        )
                    }

                    // 10. Vintage Purple-and-Brass Cash Register on Right Counter!
                    drawVintageCashRegister(
                        centerX = registerCenter.x,
                        counterY = 432f,
                        coinsRemaining = (3 - coinsPaidCount).coerceAtLeast(0),
                        drawerOpen = registerOpenAnim,
                        receiptAnim = receiptAnim,
                        pulseAttention = isDeliveryAct && deliveryLanded && coinsDispatched < 3,
                        time = sceneTime,
                        spriteAtlas = spriteAtlas,
                        bounceAnim = registerBounceAnim,
                        chimeArcAnim = chimeArcAnim
                    )

                    // 11. 3 Big Shiny Gold Coins on Counter (Act 3 interactive checkout!)
                    if (isDeliveryAct && deliveryLanded) {
                        val pulse = (sin(sceneTime * 5.2f) + 1f) * 0.5f
                        coinSlots.forEachIndexed { idx, slot ->
                            if (idx >= coinsDispatched) {
                                val cy = slot.y - sin(sceneTime * 4f + idx) * 4f
                                drawGoldCoin(
                                    center = Offset(slot.x, cy),
                                    radius = 30f + pulse * 3f,
                                    showGlow = true
                                )
                                // Shimmering mini sparkle star orbiting each waiting coin
                                val sx = slot.x + cos(sceneTime * 2.4f + idx * 2.1f) * 32f
                                val sy = cy - 22f + sin(sceneTime * 3.6f + idx) * 6f
                                drawCandyStar(Offset(sx, sy), 6f + pulse * 3f, FrostingWhite.copy(alpha = 0.9f), HoneyGold)
                            }
                        }
                        // Flying coins curving into the register!
                        flyingCoins.forEach { fc ->
                            val u = fc.progress.coerceIn(0f, 1f)
                            val cx = fc.startX + (registerCenter.x - fc.startX) * u
                            val cy = fc.startY + (registerCenter.y - 36f - fc.startY) * u - sin(u * PI.toFloat()) * 145f
                            drawGoldCoin(Offset(cx, cy), radius = 28f * (1f - u * 0.25f), showGlow = true)
                        }
                    }

                    // 12. Floating Hearts & Confetti / Sparkles
                    drawFloatingHearts(hearts)
                    drawStorefrontParticles(particles)

                    // 13. Top Scalloped Lavender/Cream Striped Awning (vector fallback only)
                    if (plumBackdrop == null) {
                        drawStripedAwning(sceneTime)
                    }
                }
            }
        }

        // Top-left Title / Stars Badge & Top-right Mute Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BakeryVanillaCard.copy(alpha = 0.92f),
                border = BorderStroke(2.5.dp, LavenderSoft),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.title_sweet_hop),
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = LavenderDeep,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (isDeliveryAct) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(totalStars.coerceAtLeast(3)) { i ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (i < starsCollected) HoneyGold else LavenderSoft,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Clean 1–5 Themed Kitchen Selector (Act 1 only!)
            if (!isDeliveryAct && !isDroppingInChute) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LevelData.Levels.forEachIndexed { idx, lvl ->
                        val active = selectedLevelIndex == idx
                        Surface(
                            onClick = { onSelectLevel(idx) },
                            shape = CircleShape,
                            color = if (active) lvl.theme.badgeColor else BakeryVanillaCard.copy(alpha = 0.92f),
                            border = BorderStroke(
                                width = if (active) 3.dp else 2.dp,
                                color = if (active) FrostingWhite else LavenderSoft
                            ),
                            shadowElevation = if (active) 6.dp else 2.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("kitchen_level_${lvl.index}")
                                .semantics { contentDescription = lvl.title }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${lvl.index}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = if (active) FrostingWhite else CocoaInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            val muteCd = stringResource(if (isMuted) R.string.cd_unmute else R.string.cd_mute)
            Surface(
                onClick = onToggleMute,
                shape = CircleShape,
                color = BakeryVanillaCard.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, if (isMuted) StrawberryTertiary else MintSecondary),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("storefront_mute_button")
                    .semantics { contentDescription = muteCd }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = if (isMuted) StrawberryTertiary else MintDeep,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        // Act 1 Bottom Order Confirmation Dock: Base raw pastry selector + big pulsing Bake! button!
        // (Frosting & toppings are applied interactively INSIDE the factory production line!)
        AnimatedVisibility(
            visible = !isDeliveryAct && !isDroppingInChute,
            enter = fadeIn() + slideInVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = BakeryVanillaCard.copy(alpha = 0.94f),
                border = BorderStroke(3.dp, LavenderSoft),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CharacterType.entries.forEach { type ->
                            val selected = selectedCharacter == type
                            Surface(
                                onClick = { onSelectCharacter(type) },
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) type.accentColor.copy(alpha = 0.28f) else BakeryCream,
                                border = BorderStroke(
                                    width = if (selected) 3.5.dp else 1.5.dp,
                                    color = if (selected) LavenderPrimary else LavenderSoft
                                ),
                                modifier = Modifier
                                    .size(68.dp)
                                    .testTag("order_char_${type.name.lowercase()}")
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                    val useClay = spriteAtlas?.bakedPastryFor(type) != null
                                    drawBakeryCharacter(
                                        type = type,
                                        toppings = emptyList(),
                                        centerX = size.width * 0.5f,
                                        centerY = size.height * 0.52f,
                                        radius = size.minDimension * (if (useClay) 0.45f else 0.42f),
                                        frosting = order.frosting,
                                        showFrosting = false,
                                        bakeStage = BakeStage.GOLDEN_BAKED,
                                        spriteAtlas = spriteAtlas
                                    )
                                }
                            }
                        }
                    }

                    // Big Pulsing BAKE! Button
                    Button(
                        onClick = {
                            if (!isDroppingInChute) {
                                isDroppingInChute = true
                                onChuteDropSound()
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintSecondary,
                            contentColor = FrostingWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(72.dp)
                            .scale(bakePulse)
                            .testTag("bake_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.label_bake),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = FrostingWhite,
                                fontSize = 26.sp
                            )
                        )
                    }
                }
            }
        }

        // Act 3 Bottom Friendly Replay / Next Customer buttons (NEVER hides the customer celebration!)
        AnimatedVisibility(
            visible = isDeliveryAct && isCheckoutComplete,
            enter = fadeIn() + slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val replayCd = stringResource(R.string.cd_replay)
                Button(
                    onClick = onReplayOrder,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LavenderPrimary, contentColor = FrostingWhite),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .size(76.dp)
                        .testTag("checkout_replay_button")
                        .semantics { contentDescription = replayCd }
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(40.dp))
                }

                val nextCd = stringResource(R.string.cd_next_customer)
                Button(
                    onClick = onNextCustomer,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintSecondary, contentColor = FrostingWhite),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .size(84.dp)
                        .scale(bakePulse)
                        .testTag("checkout_next_customer_button")
                        .semantics { contentDescription = nextCd }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(46.dp))
                }
            }
        }
    }
}

private fun DrawScope.drawStorefrontBackdrop(time: Float) {
    // Cozy pastel striped bakery shop wall
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF3EBFF), BakeryCream, Color(0xFFFFEED9))),
        topLeft = Offset.Zero,
        size = Size(STOREFRONT_WIDTH, STOREFRONT_HEIGHT)
    )
    var sx = 0f
    var idx = 0
    while (sx < STOREFRONT_WIDTH) {
        if (idx % 2 == 0) {
            drawRect(FrostingWhite.copy(alpha = 0.36f), Offset(sx, 0f), Size(72f, 450f))
        }
        sx += 72f
        idx++
    }
    // Lower subtle beadboard wainscoting trim
    drawRect(Color(0xFFF7ECE0), Offset(0f, 360f), Size(STOREFRONT_WIDTH, 92f))
    drawLine(CaramelWoodLight.copy(alpha = 0.45f), Offset(0f, 360f), Offset(STOREFRONT_WIDTH, 360f), strokeWidth = 5f)

    // Slowly rotating decorative brass gear nestled near the side baking chute
    val gearCenter = Offset(1152f, 250f)
    rotate(degrees = time * 10f, pivot = gearCenter) {
        val teeth = 10
        for (i in 0 until teeth) {
            rotate(degrees = i * (360f / teeth), pivot = gearCenter) {
                drawRoundRect(
                    color = HoneyGold.copy(alpha = 0.42f),
                    topLeft = Offset(gearCenter.x - 10f, gearCenter.y - 66f),
                    size = Size(20f, 24f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
        }
        drawCircle(HoneyGold.copy(alpha = 0.36f), radius = 50f, center = gearCenter)
        drawCircle(HoneyGoldDeep.copy(alpha = 0.28f), radius = 50f, center = gearCenter, style = Stroke(5f))
        drawCircle(BakeryCream, radius = 22f, center = gearCenter)
        drawCircle(HoneyGoldDeep.copy(alpha = 0.28f), radius = 22f, center = gearCenter, style = Stroke(4f))
    }

    // Two cozy wooden wall shelves filled with jam jars, flour sack, & hanging whisk!
    listOf(210f, 325f).forEachIndexed { row, sy ->
        drawRoundRect(Color(0x403D2314), Offset(48f, sy + 5f), Size(184f, 16f), CornerRadius(8f, 8f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(CaramelWoodLight, CaramelWood)),
            topLeft = Offset(44f, sy),
            size = Size(184f, 16f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(CaramelWoodDark.copy(alpha = 0.35f), Offset(44f, sy), Size(184f, 16f), CornerRadius(8f, 8f), style = Stroke(3f))
        if (row == 0) {
            // Jam jars with gingham lids
            val jarColors = listOf(MintSoft, Color(0xFFFFC9DA), LavenderSoft)
            jarColors.forEachIndexed { i, c ->
                val jx = 64f + i * 52f
                val jh = if (i % 2 == 0) 48f else 38f
                drawRoundRect(c, Offset(jx, sy - jh), Size(36f, jh), CornerRadius(12f, 12f))
                drawRoundRect(FrostingWhite.copy(alpha = 0.8f), Offset(jx + 4f, sy - jh * 0.62f), Size(28f, 14f), CornerRadius(4f, 4f))
                drawRoundRect(HoneyGold, Offset(jx + 4f, sy - jh - 10f), Size(28f, 12f), CornerRadius(5f, 5f))
                drawLine(FrostingWhite.copy(alpha = 0.72f), Offset(jx + 9f, sy - jh + 8f), Offset(jx + 9f, sy - 8f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
            // Cute hanging brass whisk underneath top shelf
            val wx = 196f
            drawLine(CaramelWoodDark.copy(alpha = 0.55f), Offset(wx, sy + 16f), Offset(wx, sy + 42f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawOval(HoneyGoldDeep.copy(alpha = 0.65f), Offset(wx - 9f, sy + 40f), Size(18f, 30f), style = Stroke(3f))
            drawLine(HoneyGoldDeep.copy(alpha = 0.65f), Offset(wx, sy + 40f), Offset(wx, sy + 70f), strokeWidth = 2.5f)
        } else {
            // Cozy flour sack + pastel jar + sugar canister
            drawRoundRect(Color(0xFFFFF8EC), Offset(56f, sy - 54f), Size(56f, 54f), CornerRadius(18f, 18f))
            drawRoundRect(CaramelWoodDark.copy(alpha = 0.35f), Offset(56f, sy - 54f), Size(56f, 54f), CornerRadius(18f, 18f), style = Stroke(3f))
            drawRoundRect(StrawberryBright.copy(alpha = 0.8f), Offset(68f, sy - 60f), Size(32f, 10f), CornerRadius(5f, 5f))
            drawCircle(LavenderSoft, radius = 9f, center = Offset(84f, sy - 27f))
            // Sugar canister & mint jar
            drawRoundRect(LavenderSoft, Offset(124f, sy - 44f), Size(38f, 44f), CornerRadius(12f, 12f))
            drawRoundRect(HoneyGold, Offset(128f, sy - 54f), Size(30f, 12f), CornerRadius(5f, 5f))
            drawCircle(FrostingWhite.copy(alpha = 0.72f), radius = 5f, center = Offset(135f, sy - 30f))
            drawRoundRect(MintSoft, Offset(172f, sy - 36f), Size(36f, 36f), CornerRadius(10f, 10f))
            drawRoundRect(HoneyGold, Offset(176f, sy - 46f), Size(28f, 12f), CornerRadius(5f, 5f))
        }
    }

    // Cute round brass bakery wall clock with ticking hands
    val clockCenter = Offset(980f, 165f)
    drawCircle(Color(0x283D2314), radius = 44f, center = Offset(clockCenter.x, clockCenter.y + 5f))
    drawCircle(FrostingWhite, radius = 42f, center = clockCenter)
    drawCircle(HoneyGold, radius = 42f, center = clockCenter, style = Stroke(8f))
    drawCircle(HoneyGoldDeep, radius = 46f, center = clockCenter, style = Stroke(3f))
    repeat(12) { i ->
        val ang = i * (PI.toFloat() / 6f)
        drawCircle(
            LavenderDeep.copy(alpha = 0.5f),
            radius = if (i % 3 == 0) 3.5f else 2f,
            center = Offset(clockCenter.x + cos(ang) * 30f, clockCenter.y + sin(ang) * 30f)
        )
    }
    val minAng = time * 0.45f - PI.toFloat() * 0.5f
    val hrAng = time * 0.05f - PI.toFloat() * 0.25f
    drawLine(CocoaInk, clockCenter, Offset(clockCenter.x + cos(hrAng) * 18f, clockCenter.y + sin(hrAng) * 18f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    drawLine(StrawberryTertiary, clockCenter, Offset(clockCenter.x + cos(minAng) * 26f, clockCenter.y + sin(minAng) * 26f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawCircle(HoneyGoldDeep, radius = 4.5f, center = clockCenter)

    // Arched bakery window behind customer with sunlit diagonal beam!
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFCDEEFF), Color(0xFFEBF9FF))),
        topLeft = Offset(620f, 108f),
        size = Size(240f, 240f),
        cornerRadius = CornerRadius(120f, 120f)
    )
    val drift = sin(time * 0.25f) * 20f
    drawCircle(FrostingWhite.copy(alpha = 0.88f), radius = 22f, center = Offset(710f + drift, 185f))
    drawCircle(FrostingWhite.copy(alpha = 0.88f), radius = 28f, center = Offset(736f + drift, 178f))
    drawLine(FrostingWhite, Offset(740f, 108f), Offset(740f, 348f), strokeWidth = 9f)
    drawLine(FrostingWhite, Offset(620f, 232f), Offset(860f, 232f), strokeWidth = 9f)
    drawRoundRect(FrostingWhite, Offset(620f, 108f), Size(240f, 240f), CornerRadius(120f, 120f), style = Stroke(12f))
    // Soft diagonal golden sunbeams spilling into the shop
    val beam = Path().apply {
        moveTo(645f, 160f)
        lineTo(835f, 145f)
        lineTo(665f, 445f)
        lineTo(435f, 445f)
        close()
    }
    drawPath(beam, Brush.verticalGradient(listOf(Color(0x28FFF7D1), Color(0x05FFF7D1))))
}

private fun DrawScope.drawStripedAwning(time: Float) {
    val stripeCount = 12
    val sw = STOREFRONT_WIDTH / stripeCount
    val sway = sin(time * 1.4f) * 2f
    for (i in 0 until stripeCount) {
        val x = i * sw
        val color = if (i % 2 == 0) LavenderPrimary else FrostingWhite
        drawRect(color, Offset(x, 0f), Size(sw + 1f, 64f))
        drawCircle(color, radius = sw * 0.50f, center = Offset(x + sw * 0.5f, 64f + sway))
    }
    drawLine(LavenderDeep.copy(alpha = 0.25f), Offset(0f, 64f), Offset(STOREFRONT_WIDTH, 64f), strokeWidth = 4f)
}

private fun DrawScope.drawOrderBubble(order: OrderDef, time: Float, spriteAtlas: SpriteAtlas? = null) {
    val bx = 768f
    val by = 212f + sin(time * 2.8f) * 6f
    val bw = 270f
    val bh = 166f

    // Bubble tail pointing cheerfully to the waiting customer!
    val tail = Path().apply {
        moveTo(bx - bw * 0.44f, by + 26f)
        lineTo(bx - bw * 0.62f, by + 62f)
        lineTo(bx - bw * 0.28f, by + 44f)
        close()
    }
    drawPath(tail, FrostingWhite)
    drawPath(tail, LavenderPrimary, style = Stroke(6f, join = StrokeJoin.Round))

    // Cloud-rounded order bubble
    drawRoundRect(FrostingWhite, Offset(bx - bw * 0.5f, by - bh * 0.5f), Size(bw, bh), CornerRadius(52f, 52f))
    drawRoundRect(LavenderPrimary, Offset(bx - bw * 0.5f, by - bh * 0.5f), Size(bw, bh), CornerRadius(52f, 52f), style = Stroke(6f))

    // Target decorated 3D clay pastry inside bubble (zero reading required!)
    val hasClay = spriteAtlas?.bakedPastryFor(order.character) != null
    drawBakeryCharacter(
        type = order.character,
        toppings = listOf(order.topping),
        centerX = bx - 52f,
        centerY = by + 6f,
        radius = if (hasClay) 52f else 48f,
        frosting = order.frosting,
        showFrosting = true,
        bakeStage = BakeStage.GOLDEN_BAKED,
        spriteAtlas = spriteAtlas
    )

    // Visual frosting color swatch + topping badge side-by-side
    drawCircle(order.frosting.color, radius = 28f, center = Offset(bx + 54f, by - 32f))
    drawCircle(order.frosting.darkColor, radius = 28f, center = Offset(bx + 54f, by - 32f), style = Stroke(4f))

    drawCircle(MintSoft, radius = 28f, center = Offset(bx + 54f, by + 34f))
    drawCircle(MintSecondary, radius = 28f, center = Offset(bx + 54f, by + 34f), style = Stroke(4f))
    drawToppingBadgeIcon(order.topping, Offset(bx + 54f, by + 34f), 22f)
}

private fun DrawScope.drawCeilingDeliveryPipe(time: Float, isActive: Boolean) {
    val px = 278f
    val pw = 108f
    val bottomY = 235f

    drawRoundRect(Color(0xFFD6F7FF).copy(alpha = 0.55f), Offset(px - pw * 0.5f, 0f), Size(pw, bottomY), CornerRadius(18f, 18f))
    // White specular glass reflection streaks
    drawLine(FrostingWhite.copy(alpha = 0.72f), Offset(px - pw * 0.30f, 14f), Offset(px - pw * 0.30f, bottomY - 26f), strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(FrostingWhite.copy(alpha = 0.42f), Offset(px + pw * 0.24f, 28f), Offset(px + pw * 0.24f, bottomY - 38f), strokeWidth = 4f, cap = StrokeCap.Round)
    // Animated suction rings
    for (i in 0..2) {
        val t = ((time * (if (isActive) 2.5f else 0.9f) + i * 0.33f) % 1f)
        val ry = 70f + t * (bottomY - 90f)
        drawLine(FrostingWhite.copy(alpha = 0.78f), Offset(px - pw * 0.35f, ry), Offset(px + pw * 0.35f, ry), strokeWidth = 6f, cap = StrokeCap.Round)
    }
    drawRoundRect(LavenderPrimary.copy(alpha = 0.78f), Offset(px - pw * 0.5f, 0f), Size(pw, bottomY), CornerRadius(18f, 18f), style = Stroke(6f))
    // Brass flared exit rim with gradient sheen
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFEC9E), HoneyGold, HoneyGoldDeep)),
        topLeft = Offset(px - pw * 0.60f, bottomY - 22f),
        size = Size(pw * 1.20f, 28f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(HoneyGoldDeep, Offset(px - pw * 0.60f, bottomY - 22f), Size(pw * 1.20f, 28f), CornerRadius(12f, 12f), style = Stroke(4f))
}

private fun DrawScope.drawSideBakingChute(time: Float, active: Boolean) {
    val cx = 1152f
    val topY = 345f
    val pulse = (sin(time * 4.5f) + 1f) * 0.5f

    drawCircle(MintBright.copy(alpha = 0.22f + pulse * 0.22f), radius = 66f + pulse * 12f, center = Offset(cx, topY + 28f))
    drawRoundRect(Color(0xFFD6F7FF).copy(alpha = 0.62f), Offset(cx - 56f, topY), Size(112f, 145f), CornerRadius(24f, 24f))
    // White specular reflection streaks along chute glass
    drawLine(FrostingWhite.copy(alpha = 0.78f), Offset(cx - 34f, topY + 22f), Offset(cx - 34f, topY + 126f), strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(FrostingWhite.copy(alpha = 0.45f), Offset(cx + 28f, topY + 32f), Offset(cx + 28f, topY + 114f), strokeWidth = 4f, cap = StrokeCap.Round)
    drawRoundRect(MintSecondary, Offset(cx - 56f, topY), Size(112f, 145f), CornerRadius(24f, 24f), style = Stroke(6f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFEC9E), HoneyGold, HoneyGoldDeep)),
        topLeft = Offset(cx - 66f, topY - 12f),
        size = Size(132f, 26f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(HoneyGoldDeep, Offset(cx - 66f, topY - 12f), Size(132f, 26f), CornerRadius(12f, 12f), style = Stroke(4f))
    // Downward arrow
    val dy = sin(time * 5.2f) * 7f
    val path = Path().apply {
        moveTo(cx - 18f, topY + 42f + dy)
        lineTo(cx, topY + 62f + dy)
        lineTo(cx + 18f, topY + 42f + dy)
    }
    drawPath(path, if (active) HoneyGold else MintDeep, style = Stroke(7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawStorefrontCounter(useWalnutStyle: Boolean = false) {
    if (useWalnutStyle) {
        // Deep warm cocoa lower cabinet harmonizing with the 3D plum bakery diorama
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF4B2D20), Color(0xFF2D1912))),
            topLeft = Offset(0f, 445f),
            size = Size(STOREFRONT_WIDTH, 275f)
        )
        // Subtle recessed walnut wood grain paneling
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF3E2318), Color(0xFF2B1710))),
            topLeft = Offset(32f, 480f),
            size = Size(1216f, 204f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(HoneyGold.copy(alpha = 0.52f), Offset(32f, 480f), Size(1216f, 204f), CornerRadius(24f, 24f), style = Stroke(4.5f))
        // Tinted showcase glass reflections
        listOf(220f, 480f, 760f, 1020f).forEach { gx ->
            drawLine(FrostingWhite.copy(alpha = 0.14f), Offset(gx, 496f), Offset(gx - 55f, 666f), strokeWidth = 14f, cap = StrokeCap.Round)
        }
        // Decorative warm pastries gleaming behind antique glass
        listOf(165f, 255f, 345f, 940f, 1030f, 1120f).forEachIndexed { idx, mx ->
            val plateY = 582f
            drawOval(Color(0x45160A05), Offset(mx - 28f, plateY + 2f), Size(56f, 12f))
            drawOval(FrostingWhite.copy(alpha = 0.90f), Offset(mx - 28f, plateY - 4f), Size(56f, 14f))
            drawOval(HoneyGold.copy(alpha = 0.55f), Offset(mx - 28f, plateY - 4f), Size(56f, 14f), style = Stroke(2f))
            when (idx % 3) {
                0 -> {
                    drawRoundRect(CaramelWoodLight, Offset(mx - 15f, plateY - 22f), Size(30f, 20f), CornerRadius(6f, 6f))
                    drawCircle(LavenderBright, radius = 16f, center = Offset(mx, plateY - 28f))
                    drawCircle(StrawberryTertiary, radius = 5.5f, center = Offset(mx, plateY - 44f))
                }
                1 -> {
                    drawCircle(StrawberryBright, radius = 18f, center = Offset(mx, plateY - 20f))
                    drawCircle(Color(0xFF3E2318), radius = 6.5f, center = Offset(mx, plateY - 20f))
                    drawCircle(FrostingWhite.copy(alpha = 0.72f), radius = 3.5f, center = Offset(mx - 7f, plateY - 27f))
                }
                else -> {
                    drawRoundRect(CaramelWoodLight, Offset(mx - 18f, plateY - 16f), Size(36f, 14f), CornerRadius(5f, 5f))
                    drawRoundRect(MintBright, Offset(mx - 15f, plateY - 26f), Size(30f, 12f), CornerRadius(6f, 6f))
                    drawCircle(StrawberryBright, radius = 5f, center = Offset(mx - 5f, plateY - 30f))
                    drawCircle(LavenderPrimary, radius = 5f, center = Offset(mx + 6f, plateY - 30f))
                }
            }
        }
        // Soft cast shadow beneath dark walnut countertop overhang
        drawRect(Color(0x58120704), Offset(0f, 456f), Size(STOREFRONT_WIDTH, 18f))
        // Chunky 2.5D dark walnut wood countertop plank
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF8C5A3C), Color(0xFF633B25), Color(0xFF3F2316))),
            topLeft = Offset(-8f, 420f),
            size = Size(STOREFRONT_WIDTH + 16f, 40f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Subtle warm wood grain streaks
        listOf(433f, 444f, 452f).forEachIndexed { idx, gy ->
            val ox = idx * 80f
            drawLine(
                color = Color(0x28F6D5B0),
                start = Offset(30f + ox, gy),
                end = Offset(STOREFRONT_WIDTH - 40f - ox * 0.5f, gy),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
        }
        // Beveled warm top highlight & antique brass edge trim
        drawRoundRect(Color(0x50FFE2C2), Offset(0f, 424f), Size(STOREFRONT_WIDTH, 9f), CornerRadius(5f, 5f))
        drawLine(Color(0xFF28140C), Offset(0f, 460f), Offset(STOREFRONT_WIDTH, 460f), strokeWidth = 5f)
        drawLine(HoneyGold.copy(alpha = 0.72f), Offset(0f, 466f), Offset(STOREFRONT_WIDTH, 466f), strokeWidth = 2.5f)
        return
    }

    // Lower pastel mint & cream front cabinet with subtle vertical shading (fallback)
    drawRect(
        brush = Brush.verticalGradient(listOf(MintSoft, Color(0xFFD5F3E9))),
        topLeft = Offset(0f, 445f),
        size = Size(STOREFRONT_WIDTH, 275f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFECFCF6), Color(0xFFDCF6EE))),
        topLeft = Offset(32f, 480f),
        size = Size(1216f, 200f),
        cornerRadius = CornerRadius(28f, 28f)
    )
    drawRoundRect(MintSecondary.copy(alpha = 0.45f), Offset(32f, 480f), Size(1216f, 200f), CornerRadius(28f, 28f), style = Stroke(5f))
    // Glossy diagonal glass sheen lines inside showcase window
    listOf(220f, 480f, 760f, 1020f).forEach { gx ->
        drawLine(FrostingWhite.copy(alpha = 0.65f), Offset(gx, 495f), Offset(gx - 55f, 665f), strokeWidth = 14f, cap = StrokeCap.Round)
    }
    // Richer decorative mini pastel pastries inside display glass (cupcake, frosted donut, berry tart!)
    listOf(165f, 255f, 345f, 940f, 1030f, 1120f).forEachIndexed { idx, mx ->
        val plateY = 582f
        drawOval(Color(0x283D2314), Offset(mx - 28f, plateY + 2f), Size(56f, 12f))
        drawOval(FrostingWhite, Offset(mx - 28f, plateY - 4f), Size(56f, 14f))
        drawOval(LavenderSoft, Offset(mx - 28f, plateY - 4f), Size(56f, 14f), style = Stroke(2.5f))
        when (idx % 3) {
            0 -> {
                // Mini frosted cupcake
                drawRoundRect(CaramelWoodLight, Offset(mx - 15f, plateY - 22f), Size(30f, 20f), CornerRadius(6f, 6f))
                drawCircle(LavenderBright, radius = 16f, center = Offset(mx, plateY - 28f))
                drawCircle(StrawberryTertiary, radius = 5.5f, center = Offset(mx, plateY - 44f))
            }
            1 -> {
                // Mini pink frosted donut
                drawCircle(StrawberryBright, radius = 18f, center = Offset(mx, plateY - 20f))
                drawCircle(Color(0xFFECFCF6), radius = 6.5f, center = Offset(mx, plateY - 20f))
                drawCircle(FrostingWhite.copy(alpha = 0.7f), radius = 3.5f, center = Offset(mx - 7f, plateY - 27f))
            }
            else -> {
                // Mini mint berry tart
                drawRoundRect(CaramelWoodLight, Offset(mx - 18f, plateY - 16f), Size(36f, 14f), CornerRadius(5f, 5f))
                drawRoundRect(MintBright, Offset(mx - 15f, plateY - 26f), Size(30f, 12f), CornerRadius(6f, 6f))
                drawCircle(StrawberryBright, radius = 5f, center = Offset(mx - 5f, plateY - 30f))
                drawCircle(LavenderPrimary, radius = 5f, center = Offset(mx + 6f, plateY - 30f))
            }
        }
    }

    // Soft cast shadow beneath countertop overhang
    drawRect(Color(0x283D2314), Offset(0f, 456f), Size(STOREFRONT_WIDTH, 14f))
    // Thick 3D-beveled warm wooden countertop surface
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(CaramelWoodLight, CaramelWood, CaramelWoodDark)),
        topLeft = Offset(-8f, 422f),
        size = Size(STOREFRONT_WIDTH + 16f, 36f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(FrostingWhite.copy(alpha = 0.35f), Offset(0f, 425f), Size(STOREFRONT_WIDTH, 9f), CornerRadius(5f, 5f))
    drawLine(CaramelWoodDark, Offset(0f, 458f), Offset(STOREFRONT_WIDTH, 458f), strokeWidth = 5f)
}

private fun DrawScope.drawServingPlateAndDome(centerX: Float, counterY: Float, showDome: Boolean, time: Float) {
    // Fancy porcelain serving pedestal plate
    drawRoundRect(FrostingWhite, Offset(centerX - 88f, counterY - 16f), Size(176f, 22f), CornerRadius(14f, 14f))
    drawRoundRect(LavenderBright, Offset(centerX - 78f, counterY - 11f), Size(156f, 8f), CornerRadius(6f, 6f))
    drawRoundRect(LavenderDeep, Offset(centerX - 88f, counterY - 16f), Size(176f, 22f), CornerRadius(14f, 14f), style = Stroke(4f))

    if (showDome) {
        // Transparent glass cloche dome gleaming over the delivered pastry!
        val domeRect = Size(164f, 168f)
        val topLeft = Offset(centerX - 82f, counterY - 122f)
        drawArc(
            color = Color(0xFFD6F7FF).copy(alpha = 0.30f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = topLeft,
            size = domeRect
        )
        drawArc(
            color = FrostingWhite.copy(alpha = 0.85f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = domeRect,
            style = Stroke(5f)
        )
        // Gloss highlight on glass dome
        drawArc(
            color = FrostingWhite.copy(alpha = 0.72f),
            startAngle = 200f,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = Offset(centerX - 66f, counterY - 108f),
            size = Size(132f, 136f),
            style = Stroke(8f, cap = StrokeCap.Round)
        )
        // Cute brass knob on top of cloche dome
        drawCircle(HoneyGold, radius = 12f, center = Offset(centerX, counterY - 128f))
        drawCircle(HoneyGoldDeep, radius = 12f, center = Offset(centerX, counterY - 128f), style = Stroke(3.5f))
        // Subtle sparkle glint
        val pulse = (sin(time * 5f) + 1f) * 0.5f
        drawCandyStar(Offset(centerX + 58f, counterY - 118f), 11f + pulse * 4f, HoneyGold, HoneyGoldDeep)
    }
}

private fun DrawScope.drawVintageCashRegister(
    centerX: Float,
    counterY: Float,
    coinsRemaining: Int,
    drawerOpen: Float,
    receiptAnim: Float,
    pulseAttention: Boolean,
    time: Float,
    spriteAtlas: SpriteAtlas? = null,
    bounceAnim: Float = 0f,
    chimeArcAnim: Float = 0f
) {
    // Attention halo when coins are ready to tap!
    if (pulseAttention) {
        val pulse = (sin(time * 5.2f) + 1f) * 0.5f
        drawCircle(HoneyGold.copy(alpha = 0.22f + pulse * 0.24f), radius = 110f + pulse * 14f, center = Offset(centerX, counterY - 78f))
    }

    val clayRegister = spriteAtlas?.propCashRegister
    if (clayRegister != null) {
        // Grounded contact shadow on walnut counter
        drawOval(
            color = Color(0x521F0E06),
            topLeft = Offset(centerX - 108f, counterY - 12f),
            size = Size(216f, 28f)
        )

        // Curly paper receipt emerging smoothly from the top-left receipt slot!
        if (receiptAnim > 0.02f) {
            val rh = 94f * receiptAnim
            val rx = centerX - 84f
            val ry = counterY - 178f - rh
            val curl = sin(time * 4.2f) * 5f
            drawRoundRect(
                color = FrostingWhite,
                topLeft = Offset(rx + curl * 0.35f, ry),
                size = Size(48f, rh + 16f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = CocoaInk.copy(alpha = 0.26f),
                topLeft = Offset(rx + curl * 0.35f, ry),
                size = Size(48f, rh + 16f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(2.5f)
            )
            if (rh > 26f) {
                drawLine(LavenderSoft, Offset(rx + 9f + curl * 0.35f, ry + 16f), Offset(rx + 39f + curl * 0.35f, ry + 16f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(LavenderSoft, Offset(rx + 9f + curl * 0.35f, ry + 30f), Offset(rx + 34f + curl * 0.35f, ry + 30f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawHeart(Offset(rx + 24f + curl * 0.35f, ry + 56f.coerceAtMost(rh - 6f)), 10f, StrawberryTertiary)
            }
        }

        // Snappy squash-and-stretch bounce anchored at the register base
        val springWave = sin(bounceAnim * PI.toFloat() * 2.5f) * bounceAnim
        val sx = 1f + springWave * 0.14f
        val sy = 1f - springWave * 0.14f
        translate(left = centerX, top = counterY + 2f) {
            scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
                drawSpriteFit(
                    image = clayRegister,
                    center = Offset.Zero,
                    maxWidth = 236f,
                    maxHeight = 224f,
                    bottomAlignY = 0f
                )
            }
        }

        // Golden chime arcs radiating from the right-side brass bell on coin collection & checkout!
        if (chimeArcAnim > 0.02f) {
            val bellCenter = Offset(centerX + 76f, counterY - 148f)
            val expand = 1f - chimeArcAnim
            val alpha = chimeArcAnim.coerceIn(0f, 1f)
            for (ring in 0..1) {
                val r = 24f + expand * 52f + ring * 18f
                drawArc(
                    color = HoneyGold.copy(alpha = alpha * (1f - ring * 0.32f)),
                    startAngle = -58f,
                    sweepAngle = 76f,
                    useCenter = false,
                    topLeft = Offset(bellCenter.x - r, bellCenter.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 6f - ring * 2f, cap = StrokeCap.Round)
                )
            }
            drawCandyStar(
                Offset(bellCenter.x + 28f + expand * 24f, bellCenter.y - 26f - expand * 16f),
                12f * alpha + 4f,
                FrostingWhite.copy(alpha = alpha),
                HoneyGold.copy(alpha = alpha)
            )
        }
        return
    }

    // Curly paper receipt emerging out the top slot when checkout completes! (vector fallback)
    if (receiptAnim > 0.02f) {
        val rh = 96f * receiptAnim
        val rx = centerX + 26f
        val ry = counterY - 156f - rh
        val curl = sin(time * 4f) * 4f
        drawRoundRect(FrostingWhite, Offset(rx + curl * 0.4f, ry), Size(48f, rh + 12f), CornerRadius(6f, 6f))
        drawRoundRect(CocoaInk.copy(alpha = 0.25f), Offset(rx + curl * 0.4f, ry), Size(48f, rh + 12f), CornerRadius(6f, 6f), style = Stroke(2.5f))
        if (rh > 26f) {
            drawLine(LavenderSoft, Offset(rx + 9f, ry + 16f), Offset(rx + 39f, ry + 16f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(LavenderSoft, Offset(rx + 9f, ry + 30f), Offset(rx + 34f, ry + 30f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawHeart(Offset(rx + 24f, ry + 56f.coerceAtMost(rh - 6f)), 10f, StrawberryTertiary)
        }
    }

    // Vintage brass top flag / display sign
    drawRect(HoneyGoldDeep, Offset(centerX - 36f, counterY - 166f), Size(8f, 38f))
    drawRoundRect(HoneyGold, Offset(centerX - 66f, counterY - 202f), Size(68f, 44f), CornerRadius(12f, 12f))
    drawRoundRect(HoneyGoldDeep, Offset(centerX - 66f, counterY - 202f), Size(68f, 44f), CornerRadius(12f, 12f), style = Stroke(4f))
    if (coinsRemaining == 0) {
        drawCandyStar(Offset(centerX - 32f, counterY - 180f), 14f, LavenderPrimary, LavenderDeep)
    } else {
        // Show glowing mini gold coin dots remaining inside display!
        repeat(coinsRemaining) { i ->
            drawCircle(FrostingWhite, radius = 7f, center = Offset(centerX - 50f + i * 18f, counterY - 180f))
        }
    }

    // Curved purple vintage register body
    drawRoundRect(LavenderPrimary, Offset(centerX - 78f, counterY - 134f), Size(156f, 88f), CornerRadius(26f, 26f))
    drawRoundRect(LavenderDeep, Offset(centerX - 78f, counterY - 134f), Size(156f, 88f), CornerRadius(26f, 26f), style = Stroke(5f))
    // Gloss highlight
    drawRoundRect(LavenderBright.copy(alpha = 0.6f), Offset(centerX - 64f, counterY - 124f), Size(128f, 16f), CornerRadius(8f, 8f))

    // Little brass round keys
    for (r in 0..1) {
        for (c in 0..3) {
            drawCircle(HoneyGold, radius = 8f, center = Offset(centerX - 42f + c * 28f, counterY - 94f + r * 22f))
            drawCircle(HoneyGoldDeep, radius = 8f, center = Offset(centerX - 42f + c * 28f, counterY - 94f + r * 22f), style = Stroke(2.5f))
        }
    }

    // Bottom base drawer (pops forward & reveals gleaming gold coins when open!)
    val popOut = drawerOpen * 22f
    drawRoundRect(LavenderDeep, Offset(centerX - 92f, counterY - 46f), Size(184f, 44f), CornerRadius(12f, 12f))
    if (drawerOpen > 0.05f) {
        // Open drawer interior filled with gold!
        drawRoundRect(Color(0xFF3E2269), Offset(centerX - 78f, counterY - 38f + popOut * 0.4f), Size(156f, 28f), CornerRadius(8f, 8f))
        listOf(-46f, -14f, 18f, 48f).forEach { ox ->
            drawCircle(HoneyGold, radius = 14f, center = Offset(centerX + ox, counterY - 22f + popOut * 0.6f))
            drawCircle(HoneyGoldDeep, radius = 14f, center = Offset(centerX + ox, counterY - 22f + popOut * 0.6f), style = Stroke(3f))
        }
    }
    // Drawer front panel
    drawRoundRect(HoneyGold, Offset(centerX - 90f, counterY - 42f + popOut), Size(180f, 38f), CornerRadius(12f, 12f))
    drawRoundRect(HoneyGoldDeep, Offset(centerX - 90f, counterY - 42f + popOut), Size(180f, 38f), CornerRadius(12f, 12f), style = Stroke(4f))
    drawCircle(FrostingWhite, radius = 9f, center = Offset(centerX, counterY - 23f + popOut))
}

private fun DrawScope.drawGoldCoin(center: Offset, radius: Float, showGlow: Boolean) {
    if (showGlow) {
        drawCircle(HoneyGold.copy(alpha = 0.28f), radius = radius * 1.38f, center = center)
    }
    drawCircle(HoneyGoldDeep, radius = radius, center = Offset(center.x, center.y + 4f))
    drawCircle(HoneyGold, radius = radius, center = center)
    drawCircle(HoneyGoldDeep, radius = radius, center = center, style = Stroke(3.5f))
    drawCircle(Color(0xFFFFE98A), radius = radius * 0.72f, center = center, style = Stroke(3.5f))
    drawCandyStar(center, radius * 0.44f, FrostingWhite.copy(alpha = 0.85f), HoneyGoldDeep)
}

private fun DrawScope.drawHeart(center: Offset, size: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y + size * 0.75f)
        cubicTo(center.x - size * 1.1f, center.y + size * 0.1f, center.x - size * 1.0f, center.y - size * 0.85f, center.x, center.y - size * 0.25f)
        cubicTo(center.x + size * 1.0f, center.y - size * 0.85f, center.x + size * 1.1f, center.y + size * 0.1f, center.x, center.y + size * 0.75f)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawFloatingHearts(hearts: List<FloatingHeart>) {
    hearts.forEach { h ->
        val alpha = (h.life / h.maxLife).coerceIn(0f, 1f)
        drawHeart(
            center = Offset(h.x + sin(h.swayPhase) * 14f, h.y),
            size = h.size,
            color = StrawberryTertiary.copy(alpha = alpha * 0.9f)
        )
    }
}

private fun DrawScope.drawStorefrontParticles(particles: List<Particle>) {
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
