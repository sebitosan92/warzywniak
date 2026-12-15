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

val LocalMarket = staticCompositionLocalOf { false }
private val LocalProduce = staticCompositionLocalOf<ImageBitmap?> { null }
private val LocalFixtures = staticCompositionLocalOf<ImageBitmap?> { null }

@Composable
fun MarketArt(enabled: Boolean, content: @Composable () -> Unit) {
    if (!enabled) return content()
    CompositionLocalProvider(
        LocalMarket provides true,
        LocalProduce provides ImageBitmap.imageResource(R.drawable.market_sprites),
        LocalFixtures provides ImageBitmap.imageResource(R.drawable.market_decor),
        content = content
    )
}

// Cut along the transparent gutters. The cart handles extend beyond the nominal grid.
private val fixtureRows = intArrayOf(19,395,704,1120,1390)
private val fixtureColumns = listOf(intArrayOf(21,372,718,1075), intArrayOf(12,363,721,1085))
private val produceEdges = intArrayOf(0,313,625,937,1254)

@Composable
fun MarketSprite(index: Int, modifier: Modifier = Modifier, tint: ColorFilter? = null, fixture: Boolean = false) {
    val bitmap = if (fixture) LocalFixtures.current ?: ImageBitmap.imageResource(R.drawable.market_decor)
        else LocalProduce.current ?: ImageBitmap.imageResource(R.drawable.market_sprites)
    val count = if (fixture) 3 else 4
    val row = index / count
    val col = index % count
    val x = if (fixture) fixtureColumns[if (row == 0) 0 else 1] else produceEdges
    val y = if (fixture) fixtureRows else produceEdges
    val origin = IntOffset(x[col],y[row])
    val area = IntSize(x[col+1]-x[col],y[row+1]-y[row])
    Canvas(modifier.fillMaxSize()) {
        val scale = minOf(size.width/area.width,size.height/area.height)
        val out = IntSize((area.width*scale).roundToInt(),(area.height*scale).roundToInt())
        drawImage(bitmap,origin,area,
            IntOffset(((size.width-out.width)/2).roundToInt(),((size.height-out.height)/2).roundToInt()),
            out,colorFilter=tint,filterQuality=FilterQuality.Medium)
    }
}

@Composable
fun MarketSquare(modifier: Modifier = Modifier) {
    val bitmap = ImageBitmap.imageResource(R.drawable.market_bg)
    val night = LocalNight.current
    Canvas(modifier.fillMaxSize()) {
        drawImage(bitmap, IntOffset(if(night) 446 else 0, 100), IntSize(441,1130),
            IntOffset.Zero,IntSize(size.width.toInt(),size.height.toInt()),filterQuality=FilterQuality.Medium)
    }
}
