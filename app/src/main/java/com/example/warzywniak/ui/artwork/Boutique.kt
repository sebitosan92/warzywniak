package com.example.warzywniak.ui.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.warzywniak.R
import kotlin.math.roundToInt

private val LocalSigns = staticCompositionLocalOf<ImageBitmap?> { null }
private val LocalIcons = staticCompositionLocalOf<ImageBitmap?> { null }
private val LocalFlowers = staticCompositionLocalOf<ImageBitmap?> { null }

@Composable
fun BoutiqueArt(content: @Composable () -> Unit) {
    // A single decode per sheet, shared by every tile and dialog.
    CompositionLocalProvider(
        LocalSigns provides ImageBitmap.imageResource(R.drawable.boutique_signs),
        LocalIcons provides ImageBitmap.imageResource(R.drawable.boutique_icons),
        LocalFlowers provides ImageBitmap.imageResource(R.drawable.boutique_flowers),
        content = content
    )
}

val LocalNight = staticCompositionLocalOf { false }
val LocalRoom = staticCompositionLocalOf { emptySet<String>() }

// Authored sprite boundaries in source pixels. The two sheets have different gutters.
private val iconRows = intArrayOf(0,259,530,758,996,1263)
private val iconCols = intArrayOf(0,248,497,744,982,1246)
private val flowerRows = intArrayOf(0,260,503,750,992,1254)
private val flowerCols = intArrayOf(0,256,498,750,989,1254)

@Composable
fun BoutiqueSprite(index: Int, modifier: Modifier = Modifier, tint: ColorFilter? = null) {
    if (index == 37 && LocalCafe.current) return CafeSprite(15,modifier,tint)
    if (index == 37 && LocalMarket.current) return MarketSprite(1,modifier,tint)
    val flower = index >= 25
    val image = (if (flower) LocalFlowers.current else LocalIcons.current)
        ?: ImageBitmap.imageResource(if (flower) R.drawable.boutique_flowers else R.drawable.boutique_icons)
    val x = index % 5
    val y = index % 25 / 5
    val cols = if (flower) flowerCols else iconCols
    val rows = if (flower) flowerRows else iconRows
    val pos = IntOffset(cols[x]+1,rows[y]+1)
    val area = IntSize(cols[x+1]-pos.x-1,rows[y+1]-pos.y-1)
    Canvas(modifier.fillMaxSize()) {
        val scale = minOf(size.width / area.width, size.height / area.height)
        val dst = IntSize((area.width*scale).roundToInt(),(area.height*scale).roundToInt())
        drawImage(image, pos, area,
            IntOffset(((size.width-dst.width)/2).roundToInt(),((size.height-dst.height)/2).roundToInt()),
            dst, colorFilter = tint, filterQuality = FilterQuality.Medium)
    }
}

@Composable
fun ShopInterior(modifier: Modifier = Modifier) {
    val night = LocalNight.current
    val image = ImageBitmap.imageResource(R.drawable.boutique_room)
    Canvas(modifier.fillMaxSize()) {
        drawImage(image, IntOffset(if (night) 630 else 0,0), IntSize(624,1254),
            IntOffset.Zero, IntSize(size.width.toInt(),size.height.toInt()),filterQuality = FilterQuality.Medium)
    }
}

@Composable
fun CarvedSign(modifier: Modifier, floral: Boolean = true) {
    val cafe = LocalCafe.current
    if (LocalMarket.current || cafe) {
        val night = LocalNight.current
        Canvas(modifier) {
            val r = androidx.compose.ui.geometry.CornerRadius(size.height*.38f)
            drawRoundRect(Brush.verticalGradient(if (cafe) listOf(Color(0xFF925734),Color(0xFF51291E),Color(0xFF301B18)) else if (floral) listOf(Color(0xFF689932),
                Color(0xFF235530),Color(0xFF163927)) else if (night) listOf(Color(0xFF24604C),Color(0xFF102E2E))
                else listOf(Color(0xFF98703A),Color(0xFF57280D))),cornerRadius=r)
            drawRoundRect(Color(0xFFFFCE60),cornerRadius=r,style=androidx.compose.ui.graphics.drawscope.Stroke(4f))
        }
        return
    }
    val signs = LocalSigns.current ?: ImageBitmap.imageResource(R.drawable.boutique_signs)
    val night = LocalNight.current
    val top = if (floral) { if (night) 358 else 76 } else if (night) 936 else 650
    Canvas(modifier) {
        drawImage(signs, IntOffset(0,top), IntSize(1254,250), IntOffset.Zero,
            IntSize(size.width.toInt(),size.height.toInt()),filterQuality = FilterQuality.Medium)
    }
}
