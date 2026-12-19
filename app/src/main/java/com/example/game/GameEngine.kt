package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundManager
import com.example.ui.theme.ConfettiColors
import com.example.ui.theme.FrostingWhite
import com.example.ui.theme.HoneyGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class ButtonRuntime(val def: ButtonDef) {
    var isActive: Boolean = false
    var pressAnim: Float = 0f
    var pulsePhase: Float = 0f
}

class GateRuntime(val def: GateDef) {
    var openProgress: Float = 0f
}

class BridgeRuntime(val def: BridgeDef) {
    var raisedProgress: Float = 0f
}

class ElevatorRuntime(val def: ElevatorDef) {
    var progress: Float = if (def.startAtTop) 1f else 0f
    var targetProgress: Float = if (def.startAtTop) 1f else 0f
    var currentY: Float = if (def.startAtTop) def.topY else def.bottomY
    var previousY: Float = currentY
}

class CraneRuntime(val def: CraneDef) {
    var trolleyX: Float = (def.railMinX + def.railMaxX) * 0.42f
    var direction: Float = 1f
    var holdCharacter: Boolean = false
    var grabCooldown: Float = 0f
    var swayAngle: Float = 0f
    var clawOpenAnim: Float = 1f
    val hookY: Float get() = def.railY + def.cableLength
}

class TrampolineRuntime(val def: TrampolineDef) {
    var bounceAnim: Float = 0f
}

class BumperRuntime(val def: BumperDef) {
    var wobbleAnim: Float = 0f
}

class StarRuntime(val def: StarDef) {
    var collected: Boolean = false
    var collectAnim: Float = 0f
}

class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var color: Color,
    var life: Float,
    var maxLife: Float,
    var rotation: Float = 0f,
    var vRot: Float = 0f,
    var isCircle: Boolean = false,
    var isStar: Boolean = false,
    var gravityScale: Float = 1f
)

data class HintTarget(
    val x: Float,
    val y: Float,
    val ringRadius: Float,
    val isStationOrLever: Boolean = false
)

class CloudRescueState(
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val duration: Float = 1.35f,
    var progress: Float = 0f,
    var sparkleTimer: Float = 0f
)

class GameEngine(
    private val soundManager: SoundManager
) {
    val camera = FactoryCamera()

    // Active level & pastry visual state (permanently transforms DURING the course!)
    var level: LevelDef = LevelData.Levels.first()
        private set
    var characterType: CharacterType = CharacterType.DONUT
    var bakeStage: BakeStage = BakeStage.RAW_DOUGH
        private set
    var appliedFrosting: FrostingColor = FrostingColor.LAVENDER
        private set
    var hasFrostingApplied: Boolean = false
        private set
    val appliedToppings = mutableListOf<ToppingType>()

    // Character physics state
    var charX: Float = 125f
    var charY: Float = 760f
    var charVx: Float = 0f
    var charVy: Float = 0f
    var charRotation: Float = 0f
    var isGrounded: Boolean = false
    var isWaiting: Boolean = false
    var lookDirX: Float = 1f
    var lookDirY: Float = 0f
    var squashX: Float = 1f
    var squashY: Float = 1f
    var blinkTimer: Float = 2.4f
    var isBlinking: Boolean = false
    var excitedTimer: Float = 0f
    var rideElevatorId: String? = null
    var stuckTimer: Float = 0f
    var lastCheckX: Float = 0f
    var lastCheckY: Float = 0f

    private var checkpointX: Float = 125f
    private var checkpointY: Float = 760f

    // Vacuum pipe & interactive station holding state
    var activePipe: VacuumPipeRuntime? = null
        private set
    private var activeStation: StationRuntime? = null
    private var activePlunger: SpringPlungerRuntime? = null
    private var pipeCooldown: Float = 0f
    private var pipeSparkleTimer: Float = 0f

    var isFinished: Boolean = false
        private set
    var starsCollectedCount: Int = 0
        private set
    var totalStars: Int = 3
        private set
    var elapsedTime: Float = 0f
    var frameCounter: Long = 0L

    // Smart Help Hint & Magic Cloud Rescue state (toddler-friendly solo assist)
    var activeHintTarget: HintTarget? = null
        private set
    var rescueWindowTimer: Float = 0f
        private set
    var hintTriggeredAutomatically: Boolean = false
        private set
    var cloudRescue: CloudRescueState? = null
        private set
    val isRescueArmed: Boolean
        get() = activeHintTarget != null && (rescueWindowTimer > 0f || hintTriggeredAutomatically)
    private var idleHintTimer: Float = 0f
    private var hintProgressMaxX: Float = 0f
    private var hintAnchorX: Float = 0f
    private var hintAnchorY: Float = 0f
    private var lastAutoHintAnchorX: Float = -999f

    val factoryProgress01: Float
        get() = (charX / level.worldWidth).coerceIn(0f, 1f)

    // Runtime contraptions
    val buttons = mutableListOf<ButtonRuntime>()
    val gates = mutableListOf<GateRuntime>()
    val bridges = mutableListOf<BridgeRuntime>()
    val elevators = mutableListOf<ElevatorRuntime>()
    val cranes = mutableListOf<CraneRuntime>()
    val conveyors = mutableListOf<ConveyorRuntime>()
    val ferrisWheels = mutableListOf<FerrisWheelRuntime>()
    val springPlungers = mutableListOf<SpringPlungerRuntime>()
    val seesaws = mutableListOf<SeesawRuntime>()
    val trampolines = mutableListOf<TrampolineRuntime>()
    val bumpers = mutableListOf<BumperRuntime>()
    val stations = mutableListOf<StationRuntime>()
    val pipes = mutableListOf<VacuumPipeRuntime>()
    val stars = mutableListOf<StarRuntime>()
    val particles = mutableListOf<Particle>()

    var onFactoryFinishedCallback: ((starsCollected: Int, totalStars: Int, frosting: FrostingColor, toppings: List<ToppingType>, bakeStage: BakeStage) -> Unit)? = null
    var onStarsChangedCallback: ((starsCollected: Int, totalStars: Int) -> Unit)? = null

    private var lastBumperCooldown = 0f
    private var lastTrampCooldown = 0f
    private var bounceComboCount: Int = 0
    private var bounceComboTimer: Float = 0f
    private var groundedCalmTimer: Float = 0f
    private var ovenTickTimer: Float = 0f
    private var steamAfterBakeTimer: Float = 0f
    private var steamEmitTimer: Float = 0f
    private var flourPuffTimer: Float = 0f
    private var ambientDripTimer: Float = 0f
    private val baseGravity = 980f
    private val baseRollSpeed = 172f

    fun loadLevel(
        levelDef: LevelDef,
        character: CharacterType,
        defaultFrosting: FrostingColor
    ) {
        level = levelDef
        characterType = character
        bakeStage = BakeStage.RAW_DOUGH
        appliedFrosting = defaultFrosting
        hasFrostingApplied = false
        appliedToppings.clear()

        camera.worldWidth = levelDef.worldWidth
        camera.worldHeight = levelDef.worldHeight

        buttons.clear(); gates.clear(); bridges.clear(); elevators.clear(); cranes.clear()
        conveyors.clear(); ferrisWheels.clear(); springPlungers.clear(); seesaws.clear()
        trampolines.clear(); bumpers.clear(); stations.clear(); pipes.clear(); stars.clear(); particles.clear()

        levelDef.buttons.forEach { buttons.add(ButtonRuntime(it)) }
        levelDef.gates.forEach { gates.add(GateRuntime(it)) }
        levelDef.bridges.forEach { bridges.add(BridgeRuntime(it)) }
        levelDef.elevators.forEach { elevators.add(ElevatorRuntime(it)) }
        levelDef.cranes.forEach { cranes.add(CraneRuntime(it)) }
        levelDef.conveyors.forEach { conveyors.add(ConveyorRuntime(it)) }
        levelDef.ferrisWheels.forEach { ferrisWheels.add(FerrisWheelRuntime(it)) }
        levelDef.springPlungers.forEach { springPlungers.add(SpringPlungerRuntime(it)) }
        levelDef.seesaws.forEach { seesaws.add(SeesawRuntime(it)) }
        levelDef.trampolines.forEach { trampolines.add(TrampolineRuntime(it)) }
        levelDef.bumpers.forEach { bumpers.add(BumperRuntime(it)) }
        levelDef.stations.forEach { stations.add(StationRuntime(it)) }
        levelDef.vacuumPipes.forEach { pipes.add(VacuumPipeRuntime(it)) }
        levelDef.stars.forEach { stars.add(StarRuntime(it)) }

        activePipe = null
        activeStation = null
        activePlunger = null
        pipeCooldown = 0f

        checkpointX = levelDef.spawnX
        checkpointY = levelDef.spawnY
        totalStars = stars.size
        starsCollectedCount = 0
        isFinished = false
        elapsedTime = 0f
        bounceComboCount = 0
        bounceComboTimer = 0f
        groundedCalmTimer = 0f
        ovenTickTimer = 0f
        steamAfterBakeTimer = 0f
        steamEmitTimer = 0f
        flourPuffTimer = 0f
        ambientDripTimer = 0f
        activeHintTarget = null
        rescueWindowTimer = 0f
        hintTriggeredAutomatically = false
        cloudRescue = null
        idleHintTimer = 0f
        hintProgressMaxX = levelDef.spawnX
        hintAnchorX = levelDef.spawnX
        hintAnchorY = levelDef.spawnY
        lastAutoHintAnchorX = -999f

        resetCharacterToCheckpoint(playSound = false, fromLevelStart = true)
        camera.snapTo(charX, charY)
        onStarsChangedCallback?.invoke(0, totalStars)
    }

    /**
     * Instantly resets the current level's contraptions and pops the pastry back to the level start
     * with a playful cloud puff and chime (no harsh screen flash).
     */
    fun restartLevelFromStart() {
        loadLevel(
            levelDef = level,
            character = characterType,
            defaultFrosting = appliedFrosting
        )
        soundManager.playWheelChime()
        soundManager.playGiggle()
        spawnCloudPuff(charX, charY)
        spawnSparkles(charX, charY, HoneyGold, 12)
    }

    /**
     * Smart Help & Magic Rescue button action:
     * - First tap: highlights next relevant contraption with pulsing golden ring + pointing hand
     *   and opens a 4-second Magic Rescue window.
     * - Second tap within 4 seconds (or tap while auto-hint is active): summons a smiling fluffy
     *   cloud to gently lift the pastry to the next safe platform, contraption, or checkpoint!
     */
    fun triggerSmartHelp() {
        if (isFinished || cloudRescue != null || activePipe != null) return

        // If waiting in an oven, let it finish baking right away with a happy ding!
        activeStation?.let { st ->
            if (st.def.type == StationType.OVEN) {
                finishOvenBake(st)
                clearHint()
                return
            }
        }

        val secondTapReady = activeHintTarget != null &&
            (rescueWindowTimer > 0f || hintTriggeredAutomatically)
        if (secondTapReady) {
            summonMagicCloudRescue()
            return
        }

        val target = findNextHintTarget()
        activeHintTarget = target
        hintTriggeredAutomatically = false
        rescueWindowTimer = 4.0f
        soundManager.playWheelChime()
        spawnSparkles(target.x, target.y, HoneyGold, 10)
    }

    private fun clearHint() {
        activeHintTarget = null
        rescueWindowTimer = 0f
        hintTriggeredAutomatically = false
    }

    private fun notifyPlayerActivity() {
        idleHintTimer = 0f
        lastAutoHintAnchorX = -999f
        hintAnchorX = charX
        hintAnchorY = charY
        if (activeHintTarget != null) {
            clearHint()
        }
    }

    private fun findNextHintTarget(): HintTarget {
        // 1. Inside an interactive station awaiting a tap
        activeStation?.let { st ->
            return HintTarget(
                x = st.def.x,
                y = st.def.topY + (if (st.def.type == StationType.FROSTING_PRESS) 138f else 98f),
                ringRadius = 90f,
                isStationOrLever = true
            )
        }

        // 2. Held by an overhead crane
        cranes.firstOrNull { it.holdCharacter }?.let { crane ->
            return HintTarget(crane.trolleyX, crane.hookY, 76f)
        }

        // 3. Ready on a spring plunger
        activePlunger?.let { sp ->
            return HintTarget(sp.def.x + sp.def.width * 0.5f, sp.def.y, 82f)
        }

        // 4. Blocked by a closed gate or lowered bridge -> highlight its button!
        val blockingGate = gates.firstOrNull {
            it.openProgress < 0.7f && it.def.x >= charX - 80f && it.def.x <= charX + 520f
        }
        if (blockingGate != null) {
            buttons.find { it.def.targetId == blockingGate.def.id }?.let { btn ->
                return HintTarget(btn.def.centerX, btn.def.centerY, btn.def.radius + 26f)
            }
        }
        val loweredBridge = bridges.firstOrNull {
            it.raisedProgress < 0.7f && it.def.x >= charX - 120f && it.def.x <= charX + 560f
        }
        if (loweredBridge != null) {
            buttons.find { it.def.targetId == loweredBridge.def.id }?.let { btn ->
                return HintTarget(btn.def.centerX, btn.def.centerY, btn.def.radius + 26f)
            }
        }

        // 5. Gather nearby interactive contraptions along the route and pick the closest ahead!
        val candidates = mutableListOf<Pair<Float, HintTarget>>()

        buttons.forEach { btn ->
            if (!btn.isActive && btn.def.centerX in (charX - 240f)..(charX + 820f)) {
                candidates.add(abs(btn.def.centerX - charX) to HintTarget(btn.def.centerX, btn.def.centerY, btn.def.radius + 24f))
            }
        }
        stations.forEach { st ->
            if (!st.completed && st.def.type != StationType.OVEN && st.def.x in (charX - 120f)..(charX + 760f)) {
                val ty = st.def.topY + (if (st.def.type == StationType.FROSTING_PRESS) 138f else 98f)
                candidates.add(abs(st.def.x - charX) to HintTarget(st.def.x, ty, 88f, isStationOrLever = true))
            }
        }
        conveyors.forEach { conv ->
            val cx = conv.def.x + conv.def.width * 0.5f
            if (!conv.movingRight && cx in (charX - 240f)..(charX + 680f)) {
                candidates.add(abs(cx - charX) to HintTarget(cx, conv.def.y, 82f))
            }
        }
        seesaws.forEach { ss ->
            if (!ss.tiltRight && ss.def.pivotX in (charX - 180f)..(charX + 680f)) {
                candidates.add(abs(ss.def.pivotX - charX) to HintTarget(ss.def.pivotX, ss.def.pivotY, 82f))
            }
        }
        elevators.forEach { elev ->
            val ex = elev.def.x + elev.def.width * 0.5f
            if (elev.progress < 0.85f && ex in (charX - 180f)..(charX + 680f)) {
                candidates.add(abs(ex - charX) to HintTarget(ex, elev.currentY, 76f))
            }
        }
        springPlungers.forEach { sp ->
            val sx = sp.def.x + sp.def.width * 0.5f
            if (sx in (charX - 140f)..(charX + 680f)) {
                candidates.add(abs(sx - charX) to HintTarget(sx, sp.def.y, 80f))
            }
        }
        trampolines.forEach { tr ->
            val tx = tr.def.x + tr.def.width * 0.5f
            if (tx in (charX - 120f)..(charX + 620f)) {
                candidates.add(abs(tx - charX) to HintTarget(tx, tr.def.y, 74f))
            }
        }
        ferrisWheels.forEach { fw ->
            if (fw.def.centerX in (charX - 140f)..(charX + 700f)) {
                candidates.add(abs(fw.def.centerX - charX) to HintTarget(fw.def.centerX, fw.def.centerY, 88f))
            }
        }

        val nearest = candidates.minByOrNull { it.first }?.second
        if (nearest != null) return nearest

        // Fallback: highlight the pastry itself so the child can tap to hop happily
        return HintTarget(charX, charY, 68f)
    }

    private fun summonMagicCloudRescue() {
        clearHint()
        idleHintTimer = 0f

        // If politely waiting at a frosting press or topping carousel, apply the yummy decoration first!
        activeStation?.let { st ->
            if (st.def.type != StationType.OVEN) {
                triggerStationAction(st)
                spawnCloudPuff(charX, charY)
                return
            }
        }

        val (targetX, targetY) = findNextSafeRescueTarget()
        activeStation?.isHoldingPastry = false
        activeStation = null
        activePlunger?.isReadyWithPastry = false
        activePlunger = null
        rideElevatorId = null
        cranes.forEach { it.holdCharacter = false; it.grabCooldown = 0.8f }
        ferrisWheels.forEach { it.heldCupIndex = -1; it.dropCooldown = 0.8f }
        isWaiting = false
        isGrounded = false
        charVx = 0f
        charVy = 0f

        cloudRescue = CloudRescueState(
            startX = charX,
            startY = charY,
            targetX = targetX,
            targetY = targetY,
            duration = 1.35f
        )
        excitedTimer = 1.5f
        soundManager.playGiggle()
        soundManager.playWheelChime()
        spawnCloudPuff(charX, charY)
        spawnSparkles(charX, charY, HoneyGold, 12)
    }

    private fun findNextSafeRescueTarget(): Pair<Float, Float> {
        val minAheadX = charX + 110f
        val maxX = level.worldWidth - 110f

        // 1. Next uncompleted baking/decorating station ahead
        stations.filter { !it.completed && it.def.x >= minAheadX }
            .minByOrNull { it.def.x }?.let { st ->
                return st.def.x.coerceAtMost(maxX) to (st.def.floorY - CHARACTER_RADIUS - 14f)
            }

        // 2. Gather safe landing points ahead (platforms, ramps, raised bridges, elevators, vacuum pipes)
        val spots = mutableListOf<Pair<Float, Float>>()

        level.platforms.forEach { plat ->
            val lx = (plat.x + 110f).coerceAtMost(plat.x + plat.width * 0.5f)
            if (lx >= minAheadX) {
                spots.add(lx to (plat.y - CHARACTER_RADIUS - 14f))
            } else if (plat.x + plat.width - 70f >= minAheadX + 80f) {
                spots.add((charX + 260f).coerceAtMost(plat.x + plat.width - 70f) to (plat.y - CHARACTER_RADIUS - 14f))
            }
        }
        level.ramps.forEach { ramp ->
            val lx = ramp.startX + 48f
            if (lx >= minAheadX) {
                spots.add(lx to (ramp.surfaceYAt(lx) - CHARACTER_RADIUS - 14f))
            }
        }
        bridges.forEach { br ->
            val lx = br.def.x + br.def.width * 0.5f
            if (br.raisedProgress >= 0.7f && lx >= minAheadX) {
                spots.add(lx to (br.def.y - CHARACTER_RADIUS - 14f))
            }
        }
        pipes.forEach { pipe ->
            if (pipe.intakePos.x >= minAheadX) {
                spots.add(pipe.intakePos.x to pipe.intakePos.y)
            }
        }

        spots.minByOrNull { it.first }?.let { (tx, ty) ->
            return tx.coerceIn(90f, maxX) to ty.coerceIn(180f, level.minSafeY - 120f)
        }

        // Final fallback: nudge gently forward onto the delivery pipe or next ledge
        val shopPipe = pipes.firstOrNull { it.def.isShopDelivery }
        if (shopPipe != null && shopPipe.intakePos.x > charX) {
            return shopPipe.intakePos.x to shopPipe.intakePos.y
        }
        return (charX + 240f).coerceIn(90f, maxX) to (checkpointY - 24f)
    }

    fun resetCharacterToCheckpoint(playSound: Boolean = true, fromLevelStart: Boolean = false) {
        charX = if (fromLevelStart) level.spawnX else checkpointX
        charY = if (fromLevelStart) level.spawnY - 120f else checkpointY
        charVx = baseRollSpeed * 0.45f
        charVy = if (fromLevelStart) 110f else -140f
        charRotation = 0f
        isGrounded = false
        isWaiting = false
        rideElevatorId = null
        activePipe?.isActive = false
        activePipe = null
        activeStation?.isHoldingPastry = false
        activeStation = null
        activePlunger?.isReadyWithPastry = false
        activePlunger = null
        ferrisWheels.forEach { it.heldCupIndex = -1; it.dropCooldown = 0.4f }
        cranes.forEach { it.holdCharacter = false; it.grabCooldown = 0.4f }
        pipeCooldown = 0.5f
        squashX = if (fromLevelStart) 0.85f else 1.16f
        squashY = if (fromLevelStart) 1.18f else 0.84f
        stuckTimer = 0f
        lastCheckX = charX
        lastCheckY = charY
        lastBumperCooldown = 0f
        lastTrampCooldown = 0f

        if (playSound) {
            soundManager.playGiggle()
            spawnCloudPuff(charX, charY)
        }
    }

    fun update(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.04f)
        if (dt <= 0f) return
        elapsedTime += dt
        frameCounter++

        if (lastBumperCooldown > 0f) lastBumperCooldown -= dt
        if (lastTrampCooldown > 0f) lastTrampCooldown -= dt
        if (pipeCooldown > 0f) pipeCooldown -= dt
        if (excitedTimer > 0f) excitedTimer -= dt
        if (bounceComboTimer > 0f) {
            bounceComboTimer -= dt
            if (bounceComboTimer <= 0f) bounceComboCount = 0
        }
        if (isGrounded && !isWaiting) {
            groundedCalmTimer += dt
            if (groundedCalmTimer > 0.7f) bounceComboCount = 0
        } else {
            groundedCalmTimer = 0f
        }
        // Ambient frosting droplets beneath uncompleted frosting presses
        ambientDripTimer -= dt
        if (ambientDripTimer <= 0f) {
            ambientDripTimer = 0.42f
            stations.forEach { st ->
                if (st.def.type == StationType.FROSTING_PRESS && !st.completed) {
                    val col = st.def.frostingColor?.color ?: appliedFrosting.color
                    particles.add(
                        Particle(
                            x = st.def.x + (Random.nextFloat() - 0.5f) * 20f,
                            y = st.def.topY + 126f,
                            vx = (Random.nextFloat() - 0.5f) * 14f,
                            vy = 55f + Random.nextFloat() * 35f,
                            size = 6f + Random.nextFloat() * 4f,
                            color = col,
                            life = 0.55f,
                            maxLife = 0.55f,
                            isCircle = true,
                            gravityScale = 0.75f
                        )
                    )
                }
            }
        }
        // Warm rising steam wisps after baking!
        if (steamAfterBakeTimer > 0f) {
            steamAfterBakeTimer -= dt
            steamEmitTimer -= dt
            if (steamEmitTimer <= 0f) {
                steamEmitTimer = 0.16f
                spawnSteamWisp(
                    x = charX + (Random.nextFloat() - 0.5f) * 30f,
                    y = charY - CHARACTER_RADIUS * 0.7f
                )
            }
        }

        // Blink
        blinkTimer -= dt
        if (blinkTimer <= 0f) {
            isBlinking = !isBlinking
            blinkTimer = if (isBlinking) 0.13f else Random.nextFloat() * 2.4f + 2.0f
        }

        // Squash-and-stretch spring
        val springRate = 9.5f * dt
        squashX += (1f - squashX) * springRate
        squashY += (1f - squashY) * springRate

        // Animate contraptions & stations
        buttons.forEach {
            it.pulsePhase += dt * 3.4f
            it.pressAnim = (it.pressAnim - dt * 4.5f).coerceAtLeast(0f)
        }
        gates.forEach { gate ->
            val target = if (buttons.find { it.def.targetId == gate.def.id }?.isActive == true) 1f else 0f
            gate.openProgress += (target - gate.openProgress) * (dt * 6.5f).coerceAtMost(1f)
        }
        bridges.forEach { bridge ->
            val target = if (buttons.find { it.def.targetId == bridge.def.id }?.isActive == true) 1f else 0f
            bridge.raisedProgress += (target - bridge.raisedProgress) * (dt * 6.5f).coerceAtMost(1f)
        }
        trampolines.forEach { it.bounceAnim = (it.bounceAnim - dt * 3.8f).coerceAtLeast(0f) }
        bumpers.forEach { it.wobbleAnim = (it.wobbleAnim - dt * 4.0f).coerceAtLeast(0f) }
        conveyors.forEach {
            it.scrollPhase += dt * 3.2f
            it.flipFlashAnim = (it.flipFlashAnim - dt * 4.5f).coerceAtLeast(0f)
        }
        springPlungers.forEach {
            it.pulsePhase += dt * 4.2f
            it.compressAnim = (it.compressAnim - dt * 3.8f).coerceAtLeast(0f)
        }
        seesaws.forEach { ss ->
            val targetDeg = if (ss.tiltRight) ss.def.maxAngleDeg else -ss.def.maxAngleDeg
            ss.currentAngleDeg += (targetDeg - ss.currentAngleDeg) * (dt * 6.5f).coerceAtMost(1f)
        }
        stations.forEach { st ->
            st.pulsePhase += dt * 3.8f
            st.carouselAngle += dt * (if (st.sprayTimer > 0f) 4.2f else 1.25f)
            if (st.sprayTimer > 0f) st.sprayTimer -= dt
            st.nozzleBounce = (st.nozzleBounce - dt * 4f).coerceAtLeast(0f)
            st.leverPullAnim = (st.leverPullAnim - dt * 2.8f).coerceAtLeast(0f)
        }
        pipes.forEach { pipe ->
            pipe.suctionPhase += dt * (if (pipe.isActive) 3.8f else 1.8f)
        }
        stars.forEach {
            if (it.collected && it.collectAnim < 1f) {
                it.collectAnim = (it.collectAnim + dt * 4.5f).coerceAtMost(1f)
            }
        }

        // Elevators
        elevators.forEach { elev ->
            elev.previousY = elev.currentY
            val speed = 240f
            val delta = elev.targetProgress - elev.progress
            val wasMoving = abs(delta) > 0.002f
            if (wasMoving) {
                val maxStep = (speed / max(1f, abs(elev.def.bottomY - elev.def.topY))) * dt
                elev.progress = if (abs(delta) <= maxStep) elev.targetProgress else elev.progress + maxStep * if (delta > 0f) 1f else -1f
                if (abs(elev.targetProgress - elev.progress) <= 0.002f) {
                    elev.progress = elev.targetProgress
                    soundManager.playElevatorDing()
                }
            } else {
                elev.progress = elev.targetProgress
            }
            val eased = elev.progress * elev.progress * (3f - 2f * elev.progress)
            elev.currentY = elev.def.bottomY + (elev.def.topY - elev.def.bottomY) * eased
        }

        // Ferris Wheels (rotate counter-clockwise so bottom lifts upward smoothly!)
        ferrisWheels.forEach { fw ->
            if (fw.dropCooldown > 0f) fw.dropCooldown -= dt
            if (fw.boostTimer > 0f) fw.boostTimer -= dt
            val boost = if (fw.boostTimer > 0f) 1.65f else 1f
            fw.angleRad -= fw.def.angularSpeed * boost * dt
        }

        // Cranes
        cranes.forEach { crane ->
            if (crane.grabCooldown > 0f) crane.grabCooldown -= dt
            val prevX = crane.trolleyX
            crane.trolleyX += crane.direction * crane.def.speed * dt
            if (crane.trolleyX >= crane.def.railMaxX) {
                crane.trolleyX = crane.def.railMaxX; crane.direction = -1f
            } else if (crane.trolleyX <= crane.def.railMinX) {
                crane.trolleyX = crane.def.railMinX; crane.direction = 1f
            }
            val targetSway = (-(crane.trolleyX - prevX) * 0.055f).coerceIn(-0.18f, 0.18f)
            crane.swayAngle += (targetSway - crane.swayAngle) * (dt * 6f).coerceAtMost(1f)
            val targetClawOpen = if (crane.holdCharacter) 0f else 1f
            crane.clawOpenAnim += (targetClawOpen - crane.clawOpenAnim) * (dt * 12f).coerceAtMost(1f)
        }

        if (isFinished) {
            updateParticles(dt)
            return
        }

        // Update 4-second Magic Rescue window & keep hint anchored cleanly to moving contraptions
        if (rescueWindowTimer > 0f) {
            rescueWindowTimer = (rescueWindowTimer - dt).coerceAtLeast(0f)
        }
        if (activeHintTarget != null) {
            activeHintTarget = findNextHintTarget()
        }

        // 0. Magic Cloud Rescue gentle sky-carry!
        cloudRescue?.let { rescue ->
            rescue.progress = (rescue.progress + dt / rescue.duration).coerceAtMost(1f)
            val t = rescue.progress
            // Smooth cubic ease-in-out
            val eased = if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).let { it * it * it } * 0.5f
            val arcLift = sin(t * PI.toFloat()) * 165f
            val prevX = charX
            val prevY = charY
            charX = rescue.startX + (rescue.targetX - rescue.startX) * eased
            charY = rescue.startY + (rescue.targetY - rescue.startY) * eased - arcLift
            charVx = (charX - prevX) / dt.coerceAtLeast(0.001f)
            charVy = (charY - prevY) / dt.coerceAtLeast(0.001f)
            charRotation = sin(elapsedTime * 5.2f) * 0.08f
            squashX = 1.0f + sin(elapsedTime * 6f) * 0.05f
            squashY = 1.0f - sin(elapsedTime * 6f) * 0.05f
            excitedTimer = 0.6f
            lookDirX = 0.6f
            lookDirY = -0.15f

            rescue.sparkleTimer -= dt
            if (rescue.sparkleTimer <= 0f) {
                rescue.sparkleTimer = 0.06f
                spawnSparkles(
                    charX + (Random.nextFloat() - 0.5f) * 44f,
                    charY + CHARACTER_RADIUS + 20f,
                    if (Random.nextBoolean()) HoneyGold else Color(0xFFD6C2FA),
                    2
                )
            }
            camera.follow(charX, charY, charVx, charVy, dt)

            if (rescue.progress >= 1f) {
                cloudRescue = null
                charX = rescue.targetX
                charY = rescue.targetY
                charVx = baseRollSpeed * 0.45f
                charVy = -70f
                checkpointX = charX
                checkpointY = charY
                hintProgressMaxX = max(hintProgressMaxX, charX)
                hintAnchorX = charX
                hintAnchorY = charY
                lastAutoHintAnchorX = -999f
                idleHintTimer = 0f
                squashX = 0.84f
                squashY = 1.18f
                soundManager.playBoing()
                spawnCloudPuff(charX, charY + 12f)
                spawnSparkles(charX, charY, HoneyGold, 10)
            }
            updateParticles(dt)
            return
        }

        // Track toddler idle/stuck time (~10s) to offer automatic glowing golden hint!
        val insideOven = activeStation?.def?.type == StationType.OVEN
        if (charX > hintProgressMaxX + 90f) {
            hintProgressMaxX = charX
            hintAnchorX = charX
            hintAnchorY = charY
            idleHintTimer = 0f
            lastAutoHintAnchorX = -999f
            if (activeHintTarget != null) clearHint()
        } else if (activePipe == null && !insideOven) {
            if (hypot(charX - hintAnchorX, charY - hintAnchorY) < 68f || isWaiting) {
                idleHintTimer += dt
                if (idleHintTimer >= 10.0f && activeHintTarget == null && abs(charX - lastAutoHintAnchorX) > 40f) {
                    activeHintTarget = findNextHintTarget()
                    hintTriggeredAutomatically = true
                    lastAutoHintAnchorX = charX
                    soundManager.playWheelChime()
                    activeHintTarget?.let { spawnSparkles(it.x, it.y, HoneyGold, 8) }
                }
            } else {
                hintAnchorX = charX
                hintAnchorY = charY
                idleHintTimer = 0f
            }
        } else {
            idleHintTimer = 0f
        }

        // 1. Inside Pneumatic Vacuum Pipe
        activePipe?.let { pipe ->
            val prevPos = pipe.sampleAt(pipe.travelProgress).position
            pipe.travelProgress += dt / pipe.def.travelDuration.coerceAtLeast(0.4f)
            val eased = (-(cos(PI.toFloat() * pipe.travelProgress.coerceIn(0f, 1f)) - 1f) * 0.5f)
            val sample = pipe.sampleAt(eased)
            charX = sample.position.x
            charY = sample.position.y
            charVx = (sample.position.x - prevPos.x) / dt.coerceAtLeast(0.001f)
            charVy = (sample.position.y - prevPos.y) / dt.coerceAtLeast(0.001f)
            charRotation += dt * 10f
            squashX = 1.24f; squashY = 0.78f; excitedTimer = 0.5f

            pipeSparkleTimer -= dt
            if (pipeSparkleTimer <= 0f) {
                pipeSparkleTimer = 0.055f
                spawnSparkles(charX, charY, if (pipe.def.isShopDelivery) HoneyGold else Color(0xFF7BE0C3), 3)
            }
            camera.follow(charX, charY, charVx, charVy, dt, inPipe = true)

            if (pipe.travelProgress >= 1f) {
                pipe.isActive = false; pipe.travelProgress = 0f; activePipe = null; pipeCooldown = 0.75f
                if (pipe.def.isShopDelivery) {
                    isFinished = true
                    soundManager.playCelebration()
                    onFactoryFinishedCallback?.invoke(
                        starsCollectedCount,
                        totalStars,
                        appliedFrosting,
                        appliedToppings.toList(),
                        bakeStage
                    )
                } else {
                    charX = pipe.exitPos.x; charY = pipe.exitPos.y
                    charVx = pipe.def.exitVx; charVy = pipe.def.exitVy
                    checkpointX = charX; checkpointY = charY
                    squashX = 0.76f; squashY = 1.28f
                    soundManager.playBoing()
                    spawnFrostingPuff(charX, charY)
                }
            }
            updateParticles(dt)
            return
        }

        // 2. Inside Interactive Station (Oven / Frosting Press / Topping Carousel)
        activeStation?.let { st ->
            charX += (st.def.x - charX) * (dt * 10f).coerceAtMost(1f)
            charY = st.def.floorY - CHARACTER_RADIUS
            charVx = 0f; charVy = 0f
            isWaiting = true

            if (st.def.type == StationType.OVEN) {
                st.ovenTimer += dt
                ovenTickTimer -= dt
                if (ovenTickTimer <= 0f && st.ovenTimer < 1.32f) {
                    ovenTickTimer = 0.28f
                    soundManager.playOvenTick()
                    spawnSteamWisp(
                        x = st.def.x + (Random.nextFloat() - 0.5f) * 76f,
                        y = st.def.topY + 26f
                    )
                }
                st.doorOpenProgress = (st.doorOpenProgress - dt * 5f).coerceAtLeast(0f)
                st.dialAngleDeg = -120f + (st.ovenTimer / 1.4f).coerceIn(0f, 1f) * 240f
                lookDirX = 0f; lookDirY = 0f
                if (st.ovenTimer >= 1.4f) {
                    finishOvenBake(st)
                }
            } else {
                // Waiting politely beneath Frosting Press lever or Topping Carousel for tap!
                lookDirX = 0.55f; lookDirY = -0.82f
                if (sin(elapsedTime * 5f) > 0.92f) {
                    squashX = 1.08f; squashY = 0.93f
                }
            }
            camera.follow(charX, charY, 0f, 0f, dt)
            updateParticles(dt)
            return
        }

        // 3. Riding inside a Ferris Wheel scooping cup!
        ferrisWheels.firstOrNull { it.heldCupIndex >= 0 }?.let { fw ->
            val cup = fw.cupPosition(fw.heldCupIndex)
            charX = cup.x
            charY = cup.y - CHARACTER_RADIUS * 0.78f
            charVx = 120f; charVy = -90f
            isGrounded = false; isWaiting = false; excitedTimer = 0.4f
            charRotation = sin(elapsedTime * 4f) * 0.1f
            checkStars()
            camera.follow(charX, charY, charVx, charVy, dt)
            // Release gently onto the upper balcony!
            if (cup.y < fw.def.centerY - fw.def.radius * 0.65f && cup.x >= fw.def.centerX - 18f) {
                fw.heldCupIndex = -1
                fw.dropCooldown = 1.1f
                charVx = 215f
                charVy = -180f
                squashX = 0.8f; squashY = 1.24f
                soundManager.playBoing()
                spawnSparkles(charX, charY, HoneyGold, 10)
            }
            updateParticles(dt)
            return
        }

        // 4. Waiting on a Cushioned Spring Plunger ready to launch on tap!
        activePlunger?.let { sp ->
            val targetX = sp.def.x + sp.def.width * 0.5f
            charX += (targetX - charX) * (dt * 10f).coerceAtMost(1f)
            charY = sp.def.y - CHARACTER_RADIUS
            charVx = 0f; charVy = 0f
            isGrounded = true; isWaiting = true
            lookDirX = 0.5f; lookDirY = -0.8f
            if (sin(elapsedTime * 5.2f) > 0.9f) {
                squashX = 1.1f; squashY = 0.9f
            }
            camera.follow(charX, charY, 80f, -60f, dt)
            updateParticles(dt)
            return
        }

        // 5. Carried by Overhead Crane Claw
        cranes.firstOrNull { it.holdCharacter }?.let { crane ->
            val swingOffsetX = sin(crane.swayAngle) * crane.def.cableLength * 0.35f
            charX = crane.trolleyX + swingOffsetX
            charY = crane.hookY + CHARACTER_RADIUS * 0.92f
            charVx = crane.direction * crane.def.speed; charVy = 0f
            isGrounded = false; isWaiting = false; excitedTimer = 0.3f
            lookDirX = crane.direction * 0.8f; lookDirY = 0.4f
            charRotation = crane.swayAngle * 1.4f
            checkStars()
            camera.follow(charX, charY, charVx, charVy, dt)
            updateParticles(dt)
            return
        }

        // 6. Standard joyful physics step (with level gravityScale for Space low-gravity!)
        updateCharacterPhysics(dt)
        checkStations()
        checkFerrisWheelScoop()
        checkCraneGrab()
        checkBumpers()
        checkStars()
        checkPipeIntakes()
        checkSafetyRespawn(dt)
        camera.follow(charX, charY, charVx, charVy, dt)
        updateParticles(dt)
    }

    private fun finishOvenBake(st: StationRuntime) {
        st.isHoldingPastry = false
        st.completed = true
        st.doorOpenProgress = 1f
        st.sprayTimer = 0.7f
        activeStation = null
        bakeStage = BakeStage.GOLDEN_BAKED
        steamAfterBakeTimer = 3.4f
        steamEmitTimer = 0.08f
        charVx = baseRollSpeed * 1.18f
        charVy = -260f
        excitedTimer = 0.95f
        squashX = 1.28f; squashY = 0.76f
        soundManager.playOvenDing()
        spawnSparkles(st.def.x, st.def.floorY - 80f, HoneyGold, 16)
        spawnFrostingPuff(st.def.x, st.def.floorY - 50f)
    }

    private fun triggerStationAction(st: StationRuntime) {
        if (st.completed) return
        when (st.def.type) {
            StationType.OVEN -> {
                // Tapping oven speeds up bake happily!
                if (st.isHoldingPastry) finishOvenBake(st)
            }
            StationType.FROSTING_PRESS -> {
                st.leverPullAnim = 1f
                st.nozzleBounce = 1f
                st.sprayTimer = 0.95f
                st.completed = true
                st.isHoldingPastry = false
                activeStation = null
                hasFrostingApplied = true
                st.def.frostingColor?.let { appliedFrosting = it }
                charVx = baseRollSpeed * 1.05f
                charVy = -210f
                excitedTimer = 0.9f
                squashX = 1.24f; squashY = 0.80f
                soundManager.playFrostingSplash()
                spawnSparkles(st.def.x, charY - 24f, appliedFrosting.color, 16)
                spawnFrostingPuff(st.def.x, charY - 28f)
            }
            StationType.TOPPING_CAROUSEL -> {
                st.sprayTimer = 0.95f
                st.completed = true
                st.isHoldingPastry = false
                activeStation = null
                val newTop = st.def.toppingType ?: ToppingType.PURPLE_SPRINKLES
                if (newTop !in appliedToppings) {
                    appliedToppings.add(newTop)
                    if (appliedToppings.size > 2) appliedToppings.removeAt(0)
                }
                charVx = baseRollSpeed * 1.05f
                charVy = -210f
                excitedTimer = 0.9f
                squashX = 1.22f; squashY = 0.82f
                soundManager.playToppingPop()
                spawnSparkles(st.def.x, charY - 26f, HoneyGold, 16)
            }
        }
    }

    private fun updateCharacterPhysics(dt: Float) {
        val wasGrounded = isGrounded
        val prevY = charY
        isGrounded = false
        isWaiting = false

        // Riding elevator
        val ridingElev = rideElevatorId?.let { id -> elevators.find { it.def.id == id } }
        if (ridingElev != null && charX >= ridingElev.def.x - 10f && charX <= ridingElev.def.x + ridingElev.def.width + 10f) {
            if (ridingElev.progress < 0.96f) {
                val centerX = ridingElev.def.x + ridingElev.def.width * 0.5f
                charX += (centerX - charX) * (dt * 6f).coerceAtMost(1f)
                charY = ridingElev.currentY - CHARACTER_RADIUS
                charVx = 0f; charVy = 0f
                isGrounded = true; isWaiting = true
                lookDirX = 0f; lookDirY = -0.8f
                return
            } else {
                rideElevatorId = null
                charY = ridingElev.currentY - CHARACTER_RADIUS
                isGrounded = true
                charVx = max(charVx, baseRollSpeed)
            }
        } else {
            rideElevatorId = null
        }

        // Gate & bridge polite wait
        var blocked = false
        gates.forEach { gate ->
            if (gate.openProgress < 0.65f) {
                val waitX = gate.def.x - CHARACTER_RADIUS - 14f
                if (charX >= waitX - 28f && charX <= gate.def.x + 8f && charY > gate.def.baseY - gate.def.height) {
                    blocked = true; charX = charX.coerceAtMost(waitX); charVx = 0f; isWaiting = true
                    buttons.find { it.def.targetId == gate.def.id }?.let { btn ->
                        val dx = btn.def.centerX - charX; val dy = btn.def.centerY - charY
                        val d = max(1f, hypot(dx, dy)); lookDirX = dx / d; lookDirY = dy / d
                    }
                }
            }
        }
        bridges.forEach { bridge ->
            if (bridge.raisedProgress < 0.72f) {
                val waitX = bridge.def.x - CHARACTER_RADIUS - 8f
                if ((isGrounded || abs(charY + CHARACTER_RADIUS - bridge.def.y) < 32f) && charX >= waitX - 24f && charX <= bridge.def.x + 18f) {
                    blocked = true; charX = charX.coerceAtMost(waitX); charVx = 0f; isWaiting = true
                }
            }
        }

        val effGravity = baseGravity * level.gravityScale
        charVy += effGravity * dt
        if (!blocked) charX += charVx * dt
        charY += charVy * dt

        if (charX < CHARACTER_RADIUS + 14f) {
            charX = CHARACTER_RADIUS + 14f; charVx = abs(charVx).coerceAtLeast(baseRollSpeed * 0.75f)
        } else if (charX > level.worldWidth - CHARACTER_RADIUS - 14f) {
            charX = level.worldWidth - CHARACTER_RADIUS - 14f; charVx = -abs(charVx) * 0.5f
        }
        if (charY < CHARACTER_RADIUS + 40f) {
            charY = CHARACTER_RADIUS + 40f; if (charVy < 0f) charVy = abs(charVy) * 0.25f
        }

        val charBottom = charY + CHARACTER_RADIUS
        val prevBottom = prevY + CHARACTER_RADIUS

        // Cushioned Spring Plunger landing check!
        for (sp in springPlungers) {
            if (charX in (sp.def.x - 10f)..(sp.def.x + sp.def.width + 10f) &&
                charBottom >= sp.def.y - 8f && prevBottom <= sp.def.y + 42f && charVy >= -20f
            ) {
                sp.isReadyWithPastry = true
                activePlunger = sp
                charY = sp.def.y - CHARACTER_RADIUS
                charVx = 0f; charVy = 0f
                return
            }
        }

        // Trampolines
        if (lastTrampCooldown <= 0f && charVy >= -40f) {
            for (tramp in trampolines) {
                if (charX in (tramp.def.x - 16f)..(tramp.def.x + tramp.def.width + 16f) &&
                    charBottom >= tramp.def.y - 6f && prevBottom <= tramp.def.y + 46f
                ) {
                    launchFromTrampoline(tramp)
                    return
                }
            }
        }

        // Cookie Seesaws
        for (ss in seesaws) {
            val left = ss.def.pivotX - ss.def.halfLength - 12f
            val right = ss.def.pivotX + ss.def.halfLength + 12f
            if (charX in left..right && charVy >= -20f) {
                val surfY = ss.surfaceYAt(charX)
                if (charBottom >= surfY - 12f && prevBottom <= surfY + 42f) {
                    applyLandingSquash(wasGrounded, charVy, charX, surfY)
                    charY = surfY - CHARACTER_RADIUS
                    charVy = 0f; isGrounded = true
                    val targetVx = if (ss.tiltRight) baseRollSpeed * 1.28f else -baseRollSpeed * 0.9f
                    charVx += (targetVx - charVx) * (dt * 4.5f).coerceAtMost(1f)
                    break
                }
            }
        }

        // Reversible Conveyor Belts
        if (!isGrounded) {
            for (conv in conveyors) {
                if (charX in (conv.def.x - 12f)..(conv.def.x + conv.def.width + 12f) &&
                    charBottom >= conv.def.y - 6f && prevBottom <= conv.def.y + 44f && charVy >= 0f
                ) {
                    applyLandingSquash(wasGrounded, charVy, charX, conv.def.y)
                    charY = conv.def.y - CHARACTER_RADIUS
                    charVy = 0f; isGrounded = true
                    val target = conv.currentVelocityX
                    charVx += (target - charVx) * (dt * 6f).coerceAtMost(1f)
                    break
                }
            }
        }

        // Ramps
        if (!isGrounded) {
            for (ramp in level.ramps) {
                if (charX >= ramp.startX - 18f && charX <= ramp.endX + 18f) {
                    val surfY = ramp.surfaceYAt(charX)
                    if (charBottom >= surfY - 8f && prevBottom <= surfY + 36f && charVy >= -40f) {
                        applyLandingSquash(wasGrounded, charVy, charX, surfY)
                        charY = surfY - CHARACTER_RADIUS
                        charVy = 0f; isGrounded = true
                        val slope = atan2(ramp.endY - ramp.startY, ramp.endX - ramp.startX)
                        charVx += ((baseRollSpeed + sin(slope) * 145f) - charVx) * (dt * 4.5f).coerceAtMost(1f)
                        break
                    }
                }
            }
        }

        // Solid platforms
        if (!isGrounded) {
            for (plat in level.platforms) {
                if (charX in (plat.x - 12f)..(plat.x + plat.width + 12f) &&
                    charBottom >= plat.y && prevBottom <= plat.y + 44f && charVy >= 0f
                ) {
                    applyLandingSquash(wasGrounded, charVy, charX, plat.y)
                    charY = plat.y - CHARACTER_RADIUS
                    charVy = 0f; isGrounded = true
                    break
                }
            }
        }

        // Bridges & Elevators
        if (!isGrounded) {
            for (bridge in bridges) {
                if (bridge.raisedProgress >= 0.72f && charX in (bridge.def.x - 14f)..(bridge.def.x + bridge.def.width + 14f) &&
                    charBottom >= bridge.def.y && prevBottom <= bridge.def.y + 44f && charVy >= 0f
                ) {
                    applyLandingSquash(wasGrounded, charVy, charX, bridge.def.y)
                    charY = bridge.def.y - CHARACTER_RADIUS; charVy = 0f; isGrounded = true; break
                }
            }
        }
        if (!isGrounded) {
            for (elev in elevators) {
                if (charX in (elev.def.x - 10f)..(elev.def.x + elev.def.width + 10f) &&
                    charBottom >= elev.currentY - 4f && prevBottom <= elev.currentY + 46f && charVy >= 0f
                ) {
                    applyLandingSquash(wasGrounded, charVy, charX, elev.currentY)
                    charY = elev.currentY - CHARACTER_RADIUS; charVy = 0f; isGrounded = true
                    if (elev.progress < 0.94f && !blocked) rideElevatorId = elev.def.id
                    break
                }
            }
        }

        // Keep gentle forward roll when not on a conveyor/seesaw/waiting
        val onConveyor = conveyors.any { charX in it.def.x..(it.def.x + it.def.width) && abs(charY + CHARACTER_RADIUS - it.def.y) < 12f }
        val onSeesaw = seesaws.any { charX in (it.def.pivotX - it.def.halfLength)..(it.def.pivotX + it.def.halfLength) }
        if (isGrounded && !blocked && rideElevatorId == null && !onConveyor && !onSeesaw) {
            if (charVx < baseRollSpeed * 0.85f) {
                charVx += (baseRollSpeed - charVx) * (dt * 4.5f).coerceAtMost(1f)
            } else if (charVx > baseRollSpeed * 1.45f) {
                charVx += (baseRollSpeed * 1.1f - charVx) * (dt * 2.5f).coerceAtMost(1f)
            }
        }

        if (characterType == CharacterType.DONUT) {
            charRotation += (charVx / CHARACTER_RADIUS) * dt * 0.65f
        } else if (isGrounded && !isWaiting) {
            charRotation = sin(elapsedTime * 8.5f) * 0.14f
        } else {
            charRotation += (charVx * 0.002f - charRotation) * (dt * 4f).coerceAtMost(1f)
        }
        if (!isWaiting) {
            lookDirX = (charVx / 220f).coerceIn(-0.8f, 0.9f)
            lookDirY = (charVy / 500f).coerceIn(-0.7f, 0.7f)
        }

        // Gentle flour puff trail while raw dough rolls toward an oven!
        if (bakeStage == BakeStage.RAW_DOUGH && isGrounded && abs(charVx) > 40f) {
            val nearOven = stations.any {
                it.def.type == StationType.OVEN && !it.completed && abs(it.def.x - charX) <= 280f
            }
            flourPuffTimer -= dt
            if (nearOven && flourPuffTimer <= 0f) {
                flourPuffTimer = 0.14f
                spawnFlourPuff(charX - (if (charVx >= 0f) 18f else -18f), charY + CHARACTER_RADIUS - 4f)
            }
        }
    }

    private fun applyLandingSquash(wasGrounded: Boolean, impactVy: Float, surfaceX: Float, surfaceY: Float) {
        if (!wasGrounded && impactVy > 160f) {
            val impact = ((impactVy - 160f) / 520f).coerceIn(0f, 1f)
            squashX = 1f + 0.28f * impact
            squashY = 1f - 0.26f * impact
            if (impact > 0.2f) {
                if (bakeStage == BakeStage.RAW_DOUGH) {
                    spawnFlourPuff(surfaceX, surfaceY)
                } else {
                    spawnFrostingPuff(surfaceX, surfaceY)
                }
            }
        }
    }

    private fun checkStations() {
        if (activeStation != null) return
        for (st in stations) {
            if (st.completed) continue
            if (abs(charX - st.def.x) <= 48f && abs((charY + CHARACTER_RADIUS) - st.def.floorY) <= 56f) {
                activeStation = st
                st.isHoldingPastry = true
                st.ovenTimer = 0f
                ovenTickTimer = 0.12f
                charX = st.def.x
                charY = st.def.floorY - CHARACTER_RADIUS
                charVx = 0f; charVy = 0f
                break
            }
        }
    }

    private fun checkFerrisWheelScoop() {
        for (fw in ferrisWheels) {
            if (fw.dropCooldown > 0f || fw.heldCupIndex >= 0) continue
            for (i in 0 until 4) {
                val cup = fw.cupPosition(i)
                if (cup.y >= fw.def.centerY + 15f && hypot(charX - cup.x, charY - cup.y) <= 78f) {
                    fw.heldCupIndex = i
                    soundManager.playWheelChime()
                    spawnSparkles(cup.x, cup.y, HoneyGold, 8)
                    return
                }
            }
        }
    }

    private fun checkPipeIntakes() {
        if (pipeCooldown > 0f || activePipe != null) return
        for (pipe in pipes) {
            val intake = pipe.intakePos
            if (hypot(charX - intake.x, charY - intake.y) <= pipe.def.intakeRadius) {
                activePipe = pipe; pipe.isActive = true; pipe.travelProgress = 0f
                rideElevatorId = null
                cranes.forEach { it.holdCharacter = false }
                soundManager.playPipeWhoosh()
                spawnSparkles(intake.x, intake.y, if (pipe.def.isShopDelivery) HoneyGold else Color(0xFF7BE0C3), 12)
                break
            }
        }
    }

    private fun launchFromTrampoline(tramp: TrampolineRuntime) {
        tramp.bounceAnim = 1f; lastTrampCooldown = 0.25f
        charY = tramp.def.y - CHARACTER_RADIUS - 2f
        charVx = tramp.def.launchVx; charVy = tramp.def.launchVy
        isGrounded = false; excitedTimer = 0.85f
        squashX = 0.72f; squashY = 1.32f
        soundManager.playBounce(bounceComboCount)
        bounceComboCount = (bounceComboCount + 1).coerceAtMost(3)
        bounceComboTimer = 2.4f
        spawnSparkles(charX, tramp.def.y, if (tramp.def.isMarshmallowCushion) Color(0xFFFFB2C8) else HoneyGold, 10)
    }

    private fun checkCraneGrab() {
        for (crane in cranes) {
            if (crane.grabCooldown > 0f || crane.holdCharacter) continue
            if (hypot(charX - crane.trolleyX, charY - crane.hookY) <= crane.def.grabRadius) {
                crane.holdCharacter = true; rideElevatorId = null; excitedTimer = 0.6f
                squashX = 0.82f; squashY = 1.2f
                soundManager.playCraneGrab()
                spawnSparkles(crane.trolleyX, crane.hookY, Color(0xFFA97CF5), 8)
                break
            }
        }
    }

    private fun checkBumpers() {
        if (lastBumperCooldown > 0f) return
        for (bumper in bumpers) {
            val dx = charX - bumper.def.centerX; val dy = charY - bumper.def.centerY
            val dist = hypot(dx, dy); val minDist = CHARACTER_RADIUS + bumper.def.radius
            if (dist < minDist) {
                val nx = if (dist > 0.01f) dx / dist else 0.5f
                val ny = if (dist > 0.01f) dy / dist else -0.86f
                charX = bumper.def.centerX + nx * (minDist + 2f)
                charY = bumper.def.centerY + ny * (minDist + 2f)
                charVx = max(baseRollSpeed * 1.15f, abs(nx) * bumper.def.bounceStrength * 0.72f)
                charVy = min(-320f, ny * bumper.def.bounceStrength)
                isGrounded = false; bumper.wobbleAnim = 1f; lastBumperCooldown = 0.22f
                soundManager.playBounce(bounceComboCount)
                bounceComboCount = (bounceComboCount + 1).coerceAtMost(3)
                bounceComboTimer = 2.4f
                spawnFrostingPuff(bumper.def.centerX, bumper.def.centerY)
                break
            }
        }
    }

    private fun checkStars() {
        for (star in stars) {
            if (star.collected) continue
            if (hypot(charX - star.def.x, charY - star.def.y) <= CHARACTER_RADIUS + star.def.radius + 16f) {
                star.collected = true; starsCollectedCount++
                soundManager.playStarChime(starsCollectedCount - 1)
                spawnSparkles(star.def.x, star.def.y, HoneyGold, 14)
                excitedTimer = 0.5f
                onStarsChangedCallback?.invoke(starsCollectedCount, totalStars)
            }
        }
    }

    private fun checkSafetyRespawn(dt: Float) {
        if (charY > level.minSafeY) {
            resetCharacterToCheckpoint(playSound = true); return
        }
        if (isWaiting || isFinished || activePipe != null) {
            stuckTimer = 0f; lastCheckX = charX; lastCheckY = charY; return
        }
        if (hypot(charX - lastCheckX, charY - lastCheckY) < 18f) {
            stuckTimer += dt
            if (stuckTimer > 5.0f) resetCharacterToCheckpoint(playSound = true)
        } else {
            stuckTimer = 0f; lastCheckX = charX; lastCheckY = charY
        }
    }

    fun handleTap(worldX: Float, worldY: Float) {
        if (isFinished || cloudRescue != null) return
        if (activePipe != null) {
            spawnSparkles(worldX, worldY, HoneyGold, 6); return
        }

        // 1. Tap active Station (Oven speed-up, Frosting Press lever, Topping Carousel spin!)
        activeStation?.let { st ->
            if (hypot(worldX - st.def.x, worldY - (st.def.topY + 120f)) <= 190f) {
                notifyPlayerActivity()
                triggerStationAction(st); return
            }
        }

        // 2. Tap Cushioned Spring Plunger to LAUNCH!
        for (sp in springPlungers) {
            if (worldX in (sp.def.x - 45f)..(sp.def.x + sp.def.width + 45f) &&
                worldY in (sp.def.y - 110f)..(sp.def.y + 90f)
            ) {
                notifyPlayerActivity()
                sp.compressAnim = 1f
                soundManager.playPlungerLaunch()
                spawnSparkles(sp.def.x + sp.def.width * 0.5f, sp.def.y, HoneyGold, 12)
                if (activePlunger == sp || hypot(charX - (sp.def.x + sp.def.width * 0.5f), charY - sp.def.y) < 145f) {
                    activePlunger = null; sp.isReadyWithPastry = false
                    charVx = sp.def.launchVx; charVy = sp.def.launchVy
                    isGrounded = false; excitedTimer = 0.9f
                    squashX = 0.72f; squashY = 1.32f
                }
                return
            }
        }

        // 3. Crane drop
        cranes.firstOrNull { it.holdCharacter }?.let { crane ->
            notifyPlayerActivity()
            crane.holdCharacter = false; crane.grabCooldown = 0.85f
            charVx = crane.direction * 35f; charVy = 40f
            soundManager.playCraneDrop()
            spawnSparkles(crane.trolleyX, crane.hookY, Color(0xFF7BE0C3), 8)
            return
        }

        // 4. Reversible Conveyor Belt flip!
        for (conv in conveyors) {
            if (worldX in (conv.def.x - 24f)..(conv.def.x + conv.def.width + 24f) &&
                worldY in (conv.def.y - 54f)..(conv.def.y + conv.def.height + 54f)
            ) {
                notifyPlayerActivity()
                conv.movingRight = !conv.movingRight
                conv.flipFlashAnim = 1f
                soundManager.playConveyorFlip()
                spawnSparkles(worldX, conv.def.y, HoneyGold, 8)
                return
            }
        }

        // 5. Cookie Seesaw tilt flip!
        for (ss in seesaws) {
            if (worldX in (ss.def.pivotX - ss.def.halfLength - 28f)..(ss.def.pivotX + ss.def.halfLength + 28f) &&
                worldY in (ss.def.pivotY - 90f)..(ss.def.pivotY + 90f)
            ) {
                notifyPlayerActivity()
                ss.tiltRight = !ss.tiltRight
                soundManager.playSeesawClack()
                spawnSparkles(ss.def.pivotX, ss.def.pivotY, HoneyGold, 8)
                return
            }
        }

        // 6. Ferris Wheel happy spin boost!
        for (fw in ferrisWheels) {
            if (hypot(worldX - fw.def.centerX, worldY - fw.def.centerY) <= fw.def.radius + 45f) {
                notifyPlayerActivity()
                fw.boostTimer = 1.4f
                soundManager.playWheelChime()
                spawnSparkles(fw.def.centerX, fw.def.centerY, HoneyGold, 10)
                return
            }
        }

        // 7. Buttons, Gates, Bridges
        for (btn in buttons) {
            if (hypot(worldX - btn.def.centerX, worldY - btn.def.centerY) <= btn.def.radius + 44f) {
                notifyPlayerActivity()
                btn.isActive = !btn.isActive; btn.pressAnim = 1f
                soundManager.playButtonClick()
                spawnSparkles(btn.def.centerX, btn.def.centerY, HoneyGold, 12)
                return
            }
        }
        for (gate in gates) {
            if (worldX in (gate.def.x - 36f)..(gate.def.x + gate.def.width + 36f) &&
                worldY in (gate.def.baseY - gate.def.height - 40f)..(gate.def.baseY + 20f)
            ) {
                buttons.find { it.def.targetId == gate.def.id }?.let { btn ->
                    notifyPlayerActivity()
                    btn.isActive = !btn.isActive; btn.pressAnim = 1f
                    soundManager.playButtonClick(); return
                }
            }
        }

        // 8. Elevators
        for (elev in elevators) {
            if (worldX in (elev.def.x - 34f)..(elev.def.x + elev.def.width + 34f) &&
                worldY in (elev.def.topY - 60f)..(elev.def.bottomY + 60f)
            ) {
                notifyPlayerActivity()
                val goUp = elev.targetProgress < 0.5f
                elev.targetProgress = if (goUp) 1f else 0f
                soundManager.playElevator(goingUp = goUp)
                spawnSparkles(elev.def.x + elev.def.width * 0.5f, elev.currentY, Color(0xFF7BE0C3), 8)
                return
            }
        }

        // 9. Trampolines
        for (tramp in trampolines) {
            if (worldX in (tramp.def.x - 28f)..(tramp.def.x + tramp.def.width + 28f) &&
                worldY in (tramp.def.y - 64f)..(tramp.def.y + 56f)
            ) {
                notifyPlayerActivity()
                tramp.bounceAnim = 1f
                if (hypot(charX - (tramp.def.x + tramp.def.width * 0.5f), charY - tramp.def.y) < 155f) {
                    launchFromTrampoline(tramp)
                } else {
                    soundManager.playBounce(bounceComboCount)
                    bounceComboCount = (bounceComboCount + 1).coerceAtMost(3)
                    bounceComboTimer = 2.4f
                }
                return
            }
        }

        // 10. Bumpers & playful character hop
        for (bumper in bumpers) {
            if (hypot(worldX - bumper.def.centerX, worldY - bumper.def.centerY) <= bumper.def.radius + 32f) {
                bumper.wobbleAnim = 1f; soundManager.playBumper(); return
            }
        }
        if (hypot(worldX - charX, worldY - charY) <= CHARACTER_RADIUS * 2.6f && (isGrounded || charVy > -80f)) {
            notifyPlayerActivity()
            charVy = -455f * (if (level.gravityScale < 0.85f) 0.9f else 1f)
            isGrounded = false; excitedTimer = 0.55f
            squashX = 0.78f; squashY = 1.24f
            soundManager.playBounce(bounceComboCount)
            bounceComboCount = (bounceComboCount + 1).coerceAtMost(3)
            bounceComboTimer = 2.4f
            spawnSparkles(charX, charY + CHARACTER_RADIUS, Color(0xFFFFA8C2), 6)
            return
        }

        spawnSparkles(worldX, worldY, Color(0xFFD6C2FA), 5)
    }

    private fun updateParticles(dt: Float) {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.life -= dt
            if (p.life <= 0f) it.remove() else {
                p.vy += baseGravity * 0.42f * p.gravityScale * dt
                p.x += p.vx * dt; p.y += p.vy * dt; p.rotation += p.vRot * dt
            }
        }
        // Keep particle count bounded for steady 60fps performance
        val maxParticles = 140
        if (particles.size > maxParticles) {
            particles.subList(0, particles.size - maxParticles).clear()
        }
    }

    private fun spawnSteamWisp(x: Float, y: Float) {
        repeat(2) {
            particles.add(
                Particle(
                    x = x + (Random.nextFloat() - 0.5f) * 14f,
                    y = y,
                    vx = (Random.nextFloat() - 0.5f) * 28f,
                    vy = -48f - Random.nextFloat() * 34f,
                    size = 9f + Random.nextFloat() * 7f,
                    color = FrostingWhite.copy(alpha = 0.85f),
                    life = 0.7f + Random.nextFloat() * 0.35f,
                    maxLife = 1.05f,
                    isCircle = true,
                    gravityScale = -0.14f
                )
            )
        }
    }

    private fun spawnFlourPuff(x: Float, y: Float) {
        repeat(4) {
            particles.add(
                Particle(
                    x = x + (Random.nextFloat() - 0.5f) * 18f,
                    y = y + (Random.nextFloat() - 0.5f) * 6f,
                    vx = (Random.nextFloat() - 0.5f) * 58f,
                    vy = -28f - Random.nextFloat() * 38f,
                    size = 7f + Random.nextFloat() * 7f,
                    color = Color(0xFFFFFBF2),
                    life = 0.45f + Random.nextFloat() * 0.2f,
                    maxLife = 0.65f,
                    isCircle = true,
                    gravityScale = -0.06f
                )
            )
        }
    }

    private fun spawnSparkles(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) { i ->
            val angle = (i.toFloat() / count) * (PI.toFloat() * 2f) + Random.nextFloat() * 0.4f
            val speed = 80f + Random.nextFloat() * 160f
            particles.add(
                Particle(x, y, cos(angle) * speed, sin(angle) * speed - 60f, 7f + Random.nextFloat() * 7f, color, 0.45f + Random.nextFloat() * 0.35f, 0.8f, Random.nextFloat() * 6.28f, (Random.nextFloat() - 0.5f) * 8f, isCircle = i % 2 != 0, isStar = i % 2 == 0, gravityScale = 0.35f)
            )
        }
    }

    private fun spawnFrostingPuff(x: Float, y: Float) {
        repeat(9) {
            val angle = Random.nextFloat() * PI.toFloat() * 2f
            val speed = 50f + Random.nextFloat() * 110f
            particles.add(
                Particle(x, y, cos(angle) * speed, sin(angle) * speed - 40f, 10f + Random.nextFloat() * 10f, if (it % 2 == 0) FrostingWhite else ConfettiColors[it % ConfettiColors.size], 0.42f + Random.nextFloat() * 0.25f, 0.67f, isCircle = true, gravityScale = -0.1f)
            )
        }
    }

    private fun spawnCloudPuff(x: Float, y: Float) {
        repeat(12) { i ->
            val angle = (i.toFloat() / 12f) * PI.toFloat() * 2f
            val speed = 70f + Random.nextFloat() * 90f
            particles.add(
                Particle(x, y, cos(angle) * speed, sin(angle) * speed, 16f + Random.nextFloat() * 12f, if (i % 3 == 0) Color(0xFFE6DBFB) else FrostingWhite, 0.5f + Random.nextFloat() * 0.2f, 0.7f, isCircle = true, gravityScale = -0.05f)
            )
        }
    }
}
