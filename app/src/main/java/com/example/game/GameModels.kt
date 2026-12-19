package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

// Act 2 multi-room continuous factory world size
const val FACTORY_WORLD_WIDTH = 3600f
const val FACTORY_WORLD_HEIGHT = 1400f

// Act 1 & Act 3 cozy storefront virtual canvas size
const val STOREFRONT_WIDTH = 1280f
const val STOREFRONT_HEIGHT = 720f

const val CHARACTER_RADIUS = 38f

enum class BakeStage {
    RAW_DOUGH,
    GOLDEN_BAKED
}

enum class LevelTheme(
    val displayName: String,
    val badgeColor: Color,
    val isCandyCanePipes: Boolean = false,
    val isSpaceTheme: Boolean = false,
    val isRoyalTheme: Boolean = false,
    val isGardenTheme: Boolean = false
) {
    PATISSERIE("Patisserie", Color(0xFF9C6BE8)),
    GARDEN("Garden", Color(0xFF63D6B8), isGardenTheme = true),
    GINGERBREAD("Workshop", Color(0xFFEB4E5E), isCandyCanePipes = true),
    SPACE("Space", Color(0xFF7A63FF), isSpaceTheme = true),
    ROYAL("Royal", Color(0xFF7C43BD), isRoyalTheme = true)
}

enum class CharacterType(
    val displayName: String,
    val accentColor: Color
) {
    GINGERBREAD("Cookie", Color(0xFFD99C63)),
    DONUT("Donut", Color(0xFFA97CF5)),
    PIGLET("Piglet", Color(0xFFFFA8C2)),
    CUPCAKE("Cupcake", Color(0xFF7BE0C3))
}

enum class FrostingColor(
    val displayName: String,
    val color: Color,
    val darkColor: Color,
    val highlightColor: Color
) {
    LAVENDER("Lavender", Color(0xFF9C6BE8), Color(0xFF5D34A8), Color(0xFFE0CCFF)),
    STRAWBERRY("Berry", Color(0xFFFF86AA), Color(0xFFC2466F), Color(0xFFFFD8E5)),
    CHOCOLATE("Cocoa", Color(0xFF7A4832), Color(0xFF4A281A), Color(0xFFB58064)),
    MINT("Mint", Color(0xFF63D6B8), Color(0xFF26826A), Color(0xFFD2FAF0)),
    STAR_GLAZE("Star Glaze", Color(0xFF6E5AF7), Color(0xFF3A28A8), Color(0xFFD6E4FF)),
    VANILLA("Vanilla", Color(0xFFFFF4DE), Color(0xFFD1B38A), Color(0xFFFFFFFF))
}

enum class ToppingType(
    val displayName: String,
    val accentColor: Color
) {
    PURPLE_SPRINKLES("Sprinkles", Color(0xFFA97CF5)),
    STRAWBERRY("Berry", Color(0xFFEB4E5E)),
    STAR_CANDY("Star", Color(0xFFFFCF40)),
    WHIPPED_CREAM("Cream", Color(0xFFFFFBFE)),
    ICING_DRIZZLE("Icing", Color(0xFFFFF0F6))
}

enum class CustomerType(
    val displayName: String,
    val primaryColor: Color
) {
    PIGLET("Piglet", Color(0xFFFFB2C8)),
    BUNNY("Bunny", Color(0xFFF3ECFF)),
    BEAR("Bear", Color(0xFFD9A773)),
    FOX("Fox", Color(0xFFFFA970))
}

data class OrderDef(
    val customer: CustomerType,
    val character: CharacterType,
    val frosting: FrostingColor,
    val topping: ToppingType,
    val levelIndex: Int
)

data class PlatformDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float = 360f,
    val isMintCounter: Boolean = true
)

data class RampDef(
    val id: String,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val thickness: Float = 30f
) {
    fun surfaceYAt(worldX: Float): Float {
        val t = ((worldX - startX) / (endX - startX)).coerceIn(0f, 1f)
        return startY + (endY - startY) * t
    }
}

data class TrampolineDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val launchVx: Float = 220f,
    val launchVy: Float = -650f,
    val isMarshmallowCushion: Boolean = false
)

enum class ToggleTargetType {
    GATE,
    BRIDGE
}

data class ButtonDef(
    val id: String,
    val centerX: Float,
    val centerY: Float,
    val radius: Float = 48f,
    val targetId: String,
    val targetType: ToggleTargetType,
    val wirePoints: List<Pair<Float, Float>> = emptyList()
)

data class GateDef(
    val id: String,
    val x: Float,
    val baseY: Float,
    val width: Float = 36f,
    val height: Float = 165f,
    val isAirlock: Boolean = true
)

data class BridgeDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val thickness: Float = 30f
)

data class ElevatorDef(
    val id: String,
    val x: Float,
    val width: Float,
    val bottomY: Float,
    val topY: Float,
    val thickness: Float = 32f,
    val startAtTop: Boolean = false
)

data class CraneDef(
    val id: String,
    val railMinX: Float,
    val railMaxX: Float,
    val railY: Float,
    val cableLength: Float,
    val speed: Float = 145f,
    val grabRadius: Float = 94f
)

data class ConveyorDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float = 38f,
    val speed: Float = 195f,
    val startsRight: Boolean = true
)

data class FerrisWheelDef(
    val id: String,
    val centerX: Float,
    val centerY: Float,
    val radius: Float = 145f,
    val angularSpeed: Float = 0.72f, // rad/s counter-clockwise/clockwise lift
    val exitTopLeft: Boolean = false
)

data class SpringPlungerDef(
    val id: String,
    val x: Float,
    val y: Float, // resting pad top
    val width: Float = 112f,
    val launchVx: Float = 310f,
    val launchVy: Float = -690f
)

data class SeesawDef(
    val id: String,
    val pivotX: Float,
    val pivotY: Float,
    val halfLength: Float = 135f,
    val maxAngleDeg: Float = 18f,
    val initialTiltRight: Boolean = true
)

data class BumperDef(
    val id: String,
    val centerX: Float,
    val centerY: Float,
    val radius: Float = 28f,
    val bounceStrength: Float = 400f
)

data class StarDef(
    val id: String,
    val x: Float,
    val y: Float,
    val radius: Float = 30f
)

enum class StationType {
    OVEN,
    FROSTING_PRESS,
    TOPPING_CAROUSEL
}

data class StationDef(
    val id: String,
    val x: Float,
    val topY: Float,
    val floorY: Float,
    val type: StationType,
    val frostingColor: FrostingColor? = null,
    val toppingType: ToppingType? = null
)

data class RoomBackgroundDef(
    val startX: Float,
    val endX: Float,
    val topColor: Color,
    val bottomColor: Color,
    val roomNumber: Int
)

data class VacuumPipeDef(
    val id: String,
    val controlPoints: List<Offset>,
    val intakeRadius: Float = 76f,
    val tubeRadius: Float = 52f,
    val travelDuration: Float = 1.05f,
    val exitVx: Float = 190f,
    val exitVy: Float = -140f,
    val isShopDelivery: Boolean = false,
    val isBubbleTube: Boolean = false,
    val isCandyCane: Boolean = false,
    val targetRoomIndex: Int = 1
)

data class LevelDef(
    val index: Int,
    val title: String,
    val theme: LevelTheme,
    val gravityScale: Float = 1f,
    val worldWidth: Float = FACTORY_WORLD_WIDTH,
    val worldHeight: Float = FACTORY_WORLD_HEIGHT,
    val rooms: List<RoomBackgroundDef>,
    val spawnX: Float,
    val spawnY: Float,
    val entryChuteX: Float = spawnX,
    val entryChuteTopY: Float = spawnY - 260f,
    val platforms: List<PlatformDef> = emptyList(),
    val ramps: List<RampDef> = emptyList(),
    val trampolines: List<TrampolineDef> = emptyList(),
    val conveyors: List<ConveyorDef> = emptyList(),
    val ferrisWheels: List<FerrisWheelDef> = emptyList(),
    val springPlungers: List<SpringPlungerDef> = emptyList(),
    val seesaws: List<SeesawDef> = emptyList(),
    val buttons: List<ButtonDef> = emptyList(),
    val gates: List<GateDef> = emptyList(),
    val bridges: List<BridgeDef> = emptyList(),
    val elevators: List<ElevatorDef> = emptyList(),
    val cranes: List<CraneDef> = emptyList(),
    val bumpers: List<BumperDef> = emptyList(),
    val stations: List<StationDef> = emptyList(),
    val vacuumPipes: List<VacuumPipeDef> = emptyList(),
    val stars: List<StarDef> = emptyList(),
    val minSafeY: Float = 1350f
)
