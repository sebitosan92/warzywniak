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

import com.example.warzywniak.data.CafeRoom

val LocalCafe = staticCompositionLocalOf { false }
val LocalJazz = staticCompositionLocalOf { 0 }
private val LocalDrinks = staticCompositionLocalOf<ImageBitmap?> { null }
private val LocalFurniture = staticCompositionLocalOf<ImageBitmap?> { null }

@Composable
fun CafeArt(enabled: Boolean, remaining: Int, content: @Composable () -> Unit) {
    if (!enabled) return content()
    CompositionLocalProvider(
        LocalCafe provides true, LocalJazz provides remaining,
        LocalDrinks provides ImageBitmap.imageResource(R.drawable.cafe_prod),
        LocalFurniture provides ImageBitmap.imageResource(R.drawable.cafe_dec),
        content=content
    )
}

@Composable
fun CafeSprite(index: Int, modifier: Modifier = Modifier, tint: ColorFilter? = null, fixture: Boolean = false) {
    val bitmap = if (fixture) LocalFurniture.current ?: ImageBitmap.imageResource(R.drawable.cafe_dec)
        else LocalDrinks.current ?: ImageBitmap.imageResource(R.drawable.cafe_prod)
    val count = if (fixture) 3 else 4
    val row = index/count
    val col = index%count
    val origin = IntOffset(bitmap.width*col/count, bitmap.height*row/4)
    val area = IntSize(bitmap.width/count,bitmap.height/4)
    Canvas(modifier.fillMaxSize()) {
        val scale = minOf(size.width/area.width,size.height/area.height)
        val out = IntSize((area.width*scale).roundToInt(),(area.height*scale).roundToInt())
        drawImage(bitmap,origin,area,
            IntOffset(((size.width-out.width)/2).roundToInt(),((size.height-out.height)/2).roundToInt()),
            out,colorFilter=tint,filterQuality=FilterQuality.Medium)
    }
}

@Composable
fun CafeInterior(modifier: Modifier = Modifier) {
    val night = LocalNight.current
    val bitmap = ImageBitmap.imageResource(R.drawable.cafe_bg)
    Canvas(modifier.fillMaxSize()) {
        drawImage(bitmap, IntOffset(if(night) 726 else 0,0), IntSize(722,1086),
            IntOffset.Zero,IntSize(size.width.toInt(),size.height.toInt()),filterQuality=FilterQuality.Medium)
    }
}

@Composable
fun EspressoMachine(modifier: Modifier) {
    CafeSprite(CafeRoom.index(LocalRoom.current,0),modifier,fixture=true)
}
