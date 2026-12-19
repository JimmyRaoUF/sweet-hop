package com.example.game

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Safely decodes and caches all 3D clay sprites and diorama backdrops from assets/sprites/.
 * Loaded once via remember(context) — never decoded inside the 60fps DrawScope loop.
 * Missing or optional assets cleanly resolve to null so renderers fall back gracefully.
 */
class SpriteAtlas(
    val pastryRawDough: ImageBitmap?,
    val pastryGingerbread: ImageBitmap?,
    val pastryPurpleDonut: ImageBitmap?,
    val pastryPinkPiglet: ImageBitmap?,
    val pastryBerryCupcake: ImageBitmap?,
    val customerPiglet: ImageBitmap?,
    val customerBunny: ImageBitmap?,
    val customerBear: ImageBitmap?,
    val customerFox: ImageBitmap?,
    val bakerChef: ImageBitmap?,
    val propBakingOven: ImageBitmap?,
    val propCashRegister: ImageBitmap?,
    val bgBakeryPlum: ImageBitmap?,
    val bgBunnyGarden: ImageBitmap?,
    val bgGingerbreadWorkshop: ImageBitmap?,
    val bgSpaceChocolate: ImageBitmap?
) {
    fun pastryFor(type: CharacterType, bakeStage: BakeStage): ImageBitmap? {
        if (bakeStage == BakeStage.RAW_DOUGH) return pastryRawDough
        return bakedPastryFor(type)
    }

    fun bakedPastryFor(type: CharacterType): ImageBitmap? = when (type) {
        CharacterType.GINGERBREAD -> pastryGingerbread
        CharacterType.DONUT -> pastryPurpleDonut
        CharacterType.PIGLET -> pastryPinkPiglet
        CharacterType.CUPCAKE -> pastryBerryCupcake
    }

    fun customerFor(type: CustomerType): ImageBitmap? = when (type) {
        CustomerType.PIGLET -> customerPiglet
        CustomerType.BUNNY -> customerBunny
        CustomerType.BEAR -> customerBear
        CustomerType.FOX -> customerFox
    }

    fun backdropForLevel(level: LevelDef): ImageBitmap? = when (level.theme) {
        LevelTheme.PATISSERIE, LevelTheme.ROYAL -> bgBakeryPlum
        LevelTheme.GARDEN -> bgBunnyGarden
        LevelTheme.GINGERBREAD -> bgGingerbreadWorkshop
        LevelTheme.SPACE -> bgSpaceChocolate
    }
}

private fun loadSpriteOrNull(context: Context, fileName: String): ImageBitmap? =
    runCatching {
        context.assets.open("sprites/$fileName").use { stream ->
            BitmapFactory.decodeStream(stream)?.asImageBitmap()
        }
    }.getOrNull()

@Composable
fun rememberSpriteAtlas(): SpriteAtlas {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        SpriteAtlas(
            pastryRawDough = loadSpriteOrNull(context, "pastry_raw_dough.png"),
            pastryGingerbread = loadSpriteOrNull(context, "pastry_gingerbread.png"),
            pastryPurpleDonut = loadSpriteOrNull(context, "pastry_purple_donut.png"),
            pastryPinkPiglet = loadSpriteOrNull(context, "pastry_pink_piglet.png"),
            pastryBerryCupcake = loadSpriteOrNull(context, "pastry_berry_cupcake.png"),
            customerPiglet = loadSpriteOrNull(context, "customer_piglet.png"),
            customerBunny = loadSpriteOrNull(context, "customer_bunny.png"),
            customerBear = loadSpriteOrNull(context, "customer_bear.png"),
            customerFox = loadSpriteOrNull(context, "customer_fox.png"),
            bakerChef = loadSpriteOrNull(context, "baker_chef.png"),
            propBakingOven = loadSpriteOrNull(context, "prop_baking_oven.png"),
            propCashRegister = loadSpriteOrNull(context, "prop_cash_register.png"),
            bgBakeryPlum = loadSpriteOrNull(context, "bg_bakery_plum.jpg"),
            bgBunnyGarden = loadSpriteOrNull(context, "bg_bunny_garden.jpg"),
            bgGingerbreadWorkshop = loadSpriteOrNull(context, "bg_gingerbread_workshop.jpg"),
            bgSpaceChocolate = loadSpriteOrNull(context, "bg_space_chocolate.jpg")
        )
    }
}

/**
 * Draws a sprite fitted inside the given bounding box preserving its native aspect ratio.
 * Returns the actually drawn Size so callers can align shadows or glows accurately.
 */
fun DrawScope.drawSpriteFit(
    image: ImageBitmap,
    center: Offset,
    maxWidth: Float,
    maxHeight: Float,
    alpha: Float = 1f,
    bottomAlignY: Float? = null
): Pair<Offset, Offset> {
    val imgW = image.width.toFloat().coerceAtLeast(1f)
    val imgH = image.height.toFloat().coerceAtLeast(1f)
    val scale = kotlin.math.min(maxWidth / imgW, maxHeight / imgH)
    val drawW = imgW * scale
    val drawH = imgH * scale
    val topLeftX = center.x - drawW * 0.5f
    val topLeftY = if (bottomAlignY != null) bottomAlignY - drawH else center.y - drawH * 0.5f
    drawImage(
        image = image,
        dstOffset = IntOffset(topLeftX.roundToInt(), topLeftY.roundToInt()),
        dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
        alpha = alpha,
        filterQuality = FilterQuality.Medium
    )
    return Offset(topLeftX, topLeftY) to Offset(drawW, drawH)
}

/**
 * Draws a diorama backdrop covering the target rectangle with optional horizontal parallax shift.
 * Ensures smooth seamless coverage across wide scrolling worlds without black seams.
 */
fun DrawScope.drawBackdropCoverParallax(
    image: ImageBitmap,
    targetWidth: Float,
    targetHeight: Float,
    parallaxOffsetPx: Float,
    alpha: Float = 1f
) {
    val imgW = image.width.toFloat().coerceAtLeast(1f)
    val imgH = image.height.toFloat().coerceAtLeast(1f)
    val scale = max(targetWidth / imgW, targetHeight / imgH) * 1.04f
    val drawW = (imgW * scale).coerceAtLeast(targetWidth)
    val drawH = (imgH * scale).coerceAtLeast(targetHeight)
    val topY = (targetHeight - drawH) * 0.5f

    // Seamless periodic horizontal wrap across tiles so 0.25f parallax never hits an edge
    val tileW = drawW.roundToInt().coerceAtLeast(1)
    val tileH = drawH.roundToInt().coerceAtLeast(1)
    val rawShift = (parallaxOffsetPx % drawW)
    val startX = if (rawShift > 0f) rawShift - drawW else rawShift

    var x = startX
    var tileIdx = 0
    while (x < targetWidth + 2f && tileIdx < 6) {
        drawImage(
            image = image,
            dstOffset = IntOffset(x.roundToInt(), topY.roundToInt()),
            dstSize = IntSize(tileW + 2, tileH),
            alpha = alpha,
            filterQuality = FilterQuality.Low
        )
        x += drawW
        tileIdx++
    }
}
