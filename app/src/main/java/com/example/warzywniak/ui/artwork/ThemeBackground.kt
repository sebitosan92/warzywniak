package com.example.warzywniak.ui.artwork

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
import androidx.compose.ui.input.pointer.pointerInput
import com.example.warzywniak.data.ThemeCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThemeSceneBackground(
    themeId: String,
    activeDecorations: Set<String> = emptySet(),
    isGreenhouseStage: Boolean = false,
    modifier: Modifier = Modifier,
    onDecorationTap: ((String) -> Unit)? = null
) {
    if (themeId == ThemeCatalog.KAWIARNIA_ID) return CafeInterior(modifier)
    if (themeId == ThemeCatalog.WARZYWNIAK_ID && !isGreenhouseStage) return MarketSquare(modifier)
    if (themeId == ThemeCatalog.KWIACIARNIA_ID) {
        ShopInterior(modifier)
        return
    }
    val night = LocalNight.current
    val needsAnimation = isGreenhouseStage ||
        themeId == ThemeCatalog.SWIATECZNA_ID ||
        themeId == "swiateczny" ||
        themeId == ThemeCatalog.KAWIARNIA_ID ||
        themeId == "kawiarnia" ||
        themeId == ThemeCatalog.KWIACIARNIA_ID ||
        themeId == "kwiaciarnia" ||
        "decor_lights" in activeDecorations ||
        "decor_cat" in activeDecorations ||
        "decor_gramophone" in activeDecorations

    // Oszczędność baterii: nie uruchamiaj nieskończonej animacji, gdy scena jest statyczna.
    val animState: State<Float>? = if (needsAnimation) {
        val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "snow_and_lights"
        )
    } else {
        null
    }

    val tapModifier = if (onDecorationTap != null) {
        Modifier.pointerInput(activeDecorations, onDecorationTap) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val w = size.width.toFloat()
                val h = size.height.toFloat()
                if (w > 0f && h > 0f) {
                    val nx = down.position.x / w
                    val ny = down.position.y / h
                    val hitId = if (ny in 0.78f..0.86f) {
                        when {
                            nx < 0.36f && "decor_cat" in activeDecorations -> "decor_cat"
                            nx > 0.64f && "decor_gramophone" in activeDecorations -> "decor_gramophone"
                            nx in 0.36f..0.64f && "decor_flowers" in activeDecorations -> "decor_flowers"
                            else -> null
                        }
                    } else {
                        null
                    }
                    if (hitId != null) {
                        val up = waitForUpOrCancellation()
                        if (up != null) {
                            val ux = up.position.x / w
                            val uy = up.position.y / h
                            val stillInTarget = uy in 0.78f..0.86f && when (hitId) {
                                "decor_cat" -> ux < 0.36f
                                "decor_gramophone" -> ux > 0.64f
                                "decor_flowers" -> ux in 0.36f..0.64f
                                else -> false
                            }
                            if (stillInTarget) {
                                up.consume()
                                onDecorationTap(hitId)
                            }
                        }
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(tapModifier)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val cache = buildSceneDrawCache(w, h, themeId, isGreenhouseStage, activeDecorations)
                onDrawBehind {
                    val anim = animState?.value ?: 0f
                    when {
                        themeId == ThemeCatalog.WARZYWNIAK_ID && isGreenhouseStage ->
                            drawGreenhouseBackground(anim, cache)
                        themeId == ThemeCatalog.WARZYWNIAK_ID ->
                            drawMarketStallBackground()
                        themeId == ThemeCatalog.SWIATECZNA_ID || themeId == "swiateczny" ->
                            drawChristmasWorkshopBackground(anim, cache)
                        themeId == ThemeCatalog.KAWIARNIA_ID || themeId == "kawiarnia" ->
                            drawCatCafeBackground(anim, cache)
                        themeId == ThemeCatalog.KWIACIARNIA_ID || themeId == "kwiaciarnia" ->
                            drawFlowerShopBackground(anim, cache)
                        else ->
                            drawMarketStallBackground()
                    }
                    if (isGreenhouseStage && themeId != ThemeCatalog.WARZYWNIAK_ID) {
                        drawGreenhouseGlassOverlay(themeId, anim, cache)
                    }
                    if (night) drawRect(Color(0x7730235C))
                    if (activeDecorations.isNotEmpty()) {
                        drawDecorationsOverlay(activeDecorations, anim, cache)
                    }
                }
            }
    )
}

private class SceneDrawCache(
    val bgBrush: Brush,
    val greenhousePaneSheen: Path?,
    val greenhouseArches: List<Path>,
    val greenhouseBeam1: Path?,
    val greenhouseBeam2: Path?,
    val buntingRope: Path?,
    val buntingFlags: List<Pair<Path, Int>>,
    val buntingCharm: Path?,
    val lightsCord: Path?,
    val lightsCordPoints: List<Offset>,
    val gramophoneHorn: Path?,
    val gramophoneHornBrush: Brush?,
    val shelfWoodBrush: Brush?
)

private fun buildSceneDrawCache(
    w: Float,
    h: Float,
    themeId: String,
    isGreenhouseStage: Boolean,
    activeDecorations: Set<String>
): SceneDrawCache {
    val bgBrush = when {
        themeId == ThemeCatalog.WARZYWNIAK_ID && isGreenhouseStage -> Brush.verticalGradient(
            0.0f to Color(0xFFB5EAFF),
            0.22f to Color(0xFFDCF9FF),
            0.44f to Color(0xFFEBFCEB),
            0.72f to Color(0xFFD9C7A3),
            1.0f to Color(0xFF6B3A18)
        )
        themeId == ThemeCatalog.SWIATECZNA_ID || themeId == "swiateczny" -> Brush.verticalGradient(
            0.0f to Color(0xFF3E2216),
            0.55f to Color(0xFF5D3321),
            1.0f to Color(0xFF471A1A)
        )
        themeId == ThemeCatalog.KAWIARNIA_ID || themeId == "kawiarnia" -> Brush.verticalGradient(
            0.0f to Color(0xFFFFF8F0),
            0.55f to Color(0xFFF3E2D0),
            1.0f to Color(0xFF6D4C41)
        )
        themeId == ThemeCatalog.KWIACIARNIA_ID || themeId == "kwiaciarnia" -> Brush.verticalGradient(
            0.0f to Color(0xFFFFE6EE),
            0.22f to Color(0xFFE5FFF4),
            0.46f to Color(0xFFFFF8EC),
            0.72f to Color(0xFFECC6A8),
            1.0f to Color(0xFF6B363C)
        )
        else -> Brush.verticalGradient(
            0.0f to Color(0xFFFFF4DE),
            0.22f to Color(0xFFF6E4C5),
            0.52f to Color(0xFFE7C89E),
            0.76f to Color(0xFFD6A874),
            1.0f to Color(0xFF6B3A18)
        )
    }

    val greenhousePaneSheen: Path?
    val greenhouseArches: List<Path>
    val greenhouseBeam1: Path?
    val greenhouseBeam2: Path?
    if (isGreenhouseStage) {
        val roofBaseY = h * 0.26f
        greenhousePaneSheen = Path().apply {
            moveTo(w * 0.08f, h * 0.02f)
            lineTo(w * 0.24f, h * 0.02f)
            lineTo(w * 0.14f, h * 0.32f)
            lineTo(0f, h * 0.32f)
            close()
        }
        greenhouseArches = listOf(0.06f, 0.13f, 0.21f).mapIndexed { idx, peakY ->
            Path().apply {
                moveTo(0f, roofBaseY + idx * h * 0.02f)
                cubicTo(w * 0.24f, h * peakY, w * 0.76f, h * peakY, w, roofBaseY + idx * h * 0.02f)
            }
        }
        greenhouseBeam1 = Path().apply {
            moveTo(w * 0.18f, 0f)
            lineTo(w * 0.40f, 0f)
            lineTo(w * 0.66f, h * 0.66f)
            lineTo(w * 0.34f, h * 0.66f)
            close()
        }
        greenhouseBeam2 = Path().apply {
            moveTo(w * 0.54f, 0f)
            lineTo(w * 0.74f, 0f)
            lineTo(w * 0.96f, h * 0.60f)
            lineTo(w * 0.68f, h * 0.60f)
            close()
        }
    } else {
        greenhousePaneSheen = null
        greenhouseArches = emptyList()
        greenhouseBeam1 = null
        greenhouseBeam2 = null
    }

    val buntingRope: Path?
    val buntingFlags: List<Pair<Path, Int>>
    val buntingCharm: Path?
    if ("decor_bunting" in activeDecorations) {
        buntingRope = Path().apply {
            moveTo(0f, h * 0.256f)
            quadraticTo(w * 0.25f, h * 0.276f, w * 0.50f, h * 0.258f)
            quadraticTo(w * 0.75f, h * 0.276f, w, h * 0.256f)
        }
        val flagCount = 10
        buntingFlags = (0 until flagCount).map { i ->
            val t = (i + 0.5f) / flagCount.toFloat()
            val fx = w * (0.04f + t * 0.92f)
            val halfSpan = if (t < 0.5f) t * 2f else (t - 0.5f) * 2f
            val sag = 4f * halfSpan * (1f - halfSpan)
            val fy = h * (0.257f + sag * 0.010f)
            val flagPath = Path().apply {
                moveTo(fx - w * 0.024f, fy)
                lineTo(fx + w * 0.024f, fy)
                lineTo(fx, fy + h * 0.023f)
                close()
            }
            flagPath to i
        }
        val charmCenter = Offset(w * 0.50f, h * 0.283f)
        buntingCharm = Path().apply {
            moveTo(charmCenter.x, charmCenter.y + w * 0.015f)
            cubicTo(
                charmCenter.x - w * 0.020f, charmCenter.y + w * 0.002f,
                charmCenter.x - w * 0.018f, charmCenter.y - w * 0.013f,
                charmCenter.x, charmCenter.y - w * 0.003f
            )
            cubicTo(
                charmCenter.x + w * 0.018f, charmCenter.y - w * 0.013f,
                charmCenter.x + w * 0.020f, charmCenter.y + w * 0.002f,
                charmCenter.x, charmCenter.y + w * 0.015f
            )
            close()
        }
    } else {
        buntingRope = null
        buntingFlags = emptyList()
        buntingCharm = null
    }

    val lightsCord: Path?
    val lightsCordPoints: List<Offset>
    if ("decor_lights" in activeDecorations) {
        lightsCord = Path().apply {
            moveTo(0f, h * 0.281f)
            quadraticTo(w * 0.25f, h * 0.300f, w * 0.50f, h * 0.282f)
            quadraticTo(w * 0.75f, h * 0.300f, w, h * 0.281f)
        }
        lightsCordPoints = (0..10).map { i ->
            val t = i / 10f
            val bx = w * (0.04f + t * 0.92f)
            val halfSpan = if (t < 0.5f) t * 2f else (t - 0.5f) * 2f
            val sag = 4f * halfSpan * (1f - halfSpan)
            val by = h * (0.282f + sag * 0.009f)
            Offset(bx, by)
        }
    } else {
        lightsCord = null
        lightsCordPoints = emptyList()
    }

    val gramophoneHorn: Path?
    val gramophoneHornBrush: Brush?
    if ("decor_gramophone" in activeDecorations) {
        val gx = w * 0.83f
        val gy = h * 0.824f
        gramophoneHorn = Path().apply {
            moveTo(gx + w * 0.014f, gy)
            quadraticTo(gx + w * 0.022f, gy - h * 0.015f, gx - w * 0.004f, gy - h * 0.018f)
            lineTo(gx - w * 0.042f, gy - h * 0.025f)
            lineTo(gx - w * 0.045f, gy - h * 0.008f)
            lineTo(gx - w * 0.004f, gy - h * 0.013f)
            quadraticTo(gx + w * 0.008f, gy - h * 0.010f, gx + w * 0.004f, gy)
            close()
        }
        gramophoneHornBrush = Brush.linearGradient(
            listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309)),
            start = Offset(gx - w * 0.045f, gy - h * 0.025f),
            end = Offset(gx + w * 0.02f, gy)
        )
    } else {
        gramophoneHorn = null
        gramophoneHornBrush = null
    }

    val hasShelfDecor = "decor_cat" in activeDecorations ||
        "decor_flowers" in activeDecorations ||
        "decor_gramophone" in activeDecorations
    val shelfWoodBrush = if (hasShelfDecor) {
        Brush.verticalGradient(listOf(Color(0xFFD69352), Color(0xFF9C5923)))
    } else {
        null
    }

    return SceneDrawCache(
        bgBrush = bgBrush,
        greenhousePaneSheen = greenhousePaneSheen,
        greenhouseArches = greenhouseArches,
        greenhouseBeam1 = greenhouseBeam1,
        greenhouseBeam2 = greenhouseBeam2,
        buntingRope = buntingRope,
        buntingFlags = buntingFlags,
        buntingCharm = buntingCharm,
        lightsCord = lightsCord,
        lightsCordPoints = lightsCordPoints,
        gramophoneHorn = gramophoneHorn,
        gramophoneHornBrush = gramophoneHornBrush,
        shelfWoodBrush = shelfWoodBrush
    )
}

private fun DrawScope.drawMarketStallBackground() {
    val w = size.width
    val h = size.height

    // 1. Bazowe ściany i jasny sufit przytulnego warzywniaka/supermarketu
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFFFF4DE),
            0.22f to Color(0xFFF6E4C5),
            0.52f to Color(0xFFE7C89E),
            0.76f to Color(0xFFD6A874),
            1.0f to Color(0xFF6B3A18)
        )
    )

    // 2. Centralne panoramiczne okna witryny z miękkim niebem i słoneczną zielenią na zewnątrz
    val winLeft = w * 0.16f
    val winTop = h * 0.055f
    val winW = w * 0.68f
    val winH = h * 0.34f

    drawRoundRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFAEE6FF),
            0.48f to Color(0xFFE4F8FF),
            1.0f to Color(0xFFFFF7D6)
        ),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // Miękkie chmurki za oknem
    drawCircle(Color(0xBBFFFFFF), w * 0.11f, Offset(winLeft + winW * 0.24f, winTop + winH * 0.26f))
    drawCircle(Color(0xBBFFFFFF), w * 0.08f, Offset(winLeft + winW * 0.36f, winTop + winH * 0.28f))
    drawCircle(Color(0xAAFFFFFF), w * 0.10f, Offset(winLeft + winW * 0.74f, winTop + winH * 0.24f))

    // Rozmyte, nasłonecznione korony drzew i krzewów za witryną (soft-focus)
    val treeBaseY = winTop + winH * 0.78f
    drawCircle(Color(0xFF81CE59), w * 0.15f, Offset(winLeft + winW * 0.18f, treeBaseY - h * 0.03f))
    drawCircle(Color(0xFF9BE06C), w * 0.13f, Offset(winLeft + winW * 0.34f, treeBaseY - h * 0.05f))
    drawCircle(Color(0xFF6AB846), w * 0.16f, Offset(winLeft + winW * 0.56f, treeBaseY - h * 0.04f))
    drawCircle(Color(0xFFA4E572), w * 0.14f, Offset(winLeft + winW * 0.80f, treeBaseY - h * 0.03f))
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF79C450), Color(0xFF539B35))),
        topLeft = Offset(winLeft, treeBaseY - h * 0.01f),
        size = Size(winW, (winTop + winH) - (treeBaseY - h * 0.01f))
    )

    // Ciepłe promienie słońca wpadające przez witrynę do wnętrza sklepu
    val sunRay1 = Path().apply {
        moveTo(winLeft + winW * 0.12f, winTop)
        lineTo(winLeft + winW * 0.34f, winTop)
        lineTo(w * 0.64f, h * 0.68f)
        lineTo(w * 0.34f, h * 0.68f)
        close()
    }
    val sunRay2 = Path().apply {
        moveTo(winLeft + winW * 0.52f, winTop)
        lineTo(winLeft + winW * 0.74f, winTop)
        lineTo(w * 0.96f, h * 0.62f)
        lineTo(w * 0.68f, h * 0.62f)
        close()
    }
    drawPath(
        sunRay1,
        brush = Brush.verticalGradient(listOf(Color(0x38FFF8D6), Color(0x00FFF8D6)))
    )
    drawPath(
        sunRay2,
        brush = Brush.verticalGradient(listOf(Color(0x2EFFF8D6), Color(0x00FFF8D6)))
    )

    // Kremowo-drewniane ramy i szprosy witryny
    val frameColor = Color(0xFFDFC197)
    drawRoundRect(
        color = frameColor,
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(width = 10f)
    )
    drawLine(frameColor, Offset(winLeft + winW * 0.33f, winTop), Offset(winLeft + winW * 0.33f, winTop + winH), 7f)
    drawLine(frameColor, Offset(winLeft + winW * 0.67f, winTop), Offset(winLeft + winW * 0.67f, winTop + winH), 7f)
    drawLine(frameColor, Offset(winLeft, winTop + winH * 0.56f), Offset(winLeft + winW, winTop + winH * 0.56f), 6f)

    // Ciepłe wiszące lampki sufitowe (delikatny klimat przytulnego sklepu)
    listOf(0.28f, 0.50f, 0.72f).forEach { lx ->
        val cx = w * lx
        val cy = h * 0.052f
        drawLine(Color(0xFF7B502B), Offset(cx, 0f), Offset(cx, cy), 3f)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x55FFF2A6), Color.Transparent), center = Offset(cx, cy + 12f), radius = w * 0.11f),
            radius = w * 0.11f,
            center = Offset(cx, cy + 12f)
        )
        drawArc(
            color = Color(0xFF3E7D44),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - w * 0.045f, cy - h * 0.012f),
            size = Size(w * 0.09f, h * 0.032f)
        )
    }

    // 3. Ciepła podłoga w perspektywie (płytki beżowo-terakotowe)
    val floorTop = h * 0.44f
    val floorBottom = h * 0.74f
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF3DEC0), Color(0xFFE0BA8B))),
        topLeft = Offset(0f, floorTop),
        size = Size(w, floorBottom - floorTop)
    )
    // Linie perspektywiczne płytek zbiegające się ku centrum witryny
    val vanishX = w * 0.50f
    val vanishY = h * 0.24f
    for (i in -4..4) {
        val bottomX = w * (0.50f + i * 0.18f)
        val t = (floorTop - vanishY) / (floorBottom - vanishY)
        val topX = vanishX + (bottomX - vanishX) * t
        drawLine(Color(0x30A67442), Offset(topX, floorTop), Offset(bottomX, floorBottom), 2.2f)
    }
    listOf(0.49f, 0.55f, 0.62f, 0.70f).forEach { ty ->
        drawLine(Color(0x2AA67442), Offset(0f, h * ty), Offset(w, h * ty), 2f)
    }

    // 4. LEWA STRONA: Regał sklepowy w głębi + drewniane stoisko z zielonymi jabłkami
    // Tylne półki sklepowe po lewej
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFAE6E36), Color(0xFFC98B4D))),
        topLeft = Offset(0f, h * 0.13f),
        size = Size(w * 0.19f, h * 0.36f)
    )
    listOf(0.20f, 0.29f, 0.38f).forEach { sy ->
        drawRect(Color(0xFF8C5120), Offset(0f, h * sy), Size(w * 0.19f, h * 0.015f))
        // Kolorowe produkty na półkach (soft-focus)
        drawRoundRect(Color(0xCCEF5350), Offset(w * 0.02f, h * (sy - 0.055f)), Size(w * 0.05f, h * 0.055f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xCCFFA726), Offset(w * 0.08f, h * (sy - 0.048f)), Size(w * 0.045f, h * 0.048f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xCC66BB6A), Offset(w * 0.135f, h * (sy - 0.052f)), Size(w * 0.045f, h * 0.052f), CornerRadius(6f, 6f))
    }

    // Drewniany stragan/skrzynia po lewej na pierwszym planie wypełniona błyszczącymi zielonymi jabłkami
    val leftStand = Path().apply {
        moveTo(0f, h * 0.44f)
        lineTo(w * 0.29f, h * 0.48f)
        lineTo(w * 0.25f, h * 0.72f)
        lineTo(0f, h * 0.72f)
        close()
    }
    drawPath(leftStand, brush = Brush.verticalGradient(listOf(Color(0xFFC98340), Color(0xFF8B4F1E))))
    drawPath(leftStand, color = Color(0xFF6B3912), style = Stroke(3f))

    // Kopczyk błyszczących zielonych jabłek na drewnianym stoisku
    val applePositions = listOf(
        Offset(w * 0.05f, h * 0.43f),
        Offset(w * 0.12f, h * 0.44f),
        Offset(w * 0.19f, h * 0.46f),
        Offset(w * 0.08f, h * 0.47f),
        Offset(w * 0.15f, h * 0.48f),
        Offset(w * 0.23f, h * 0.49f),
        Offset(w * 0.04f, h * 0.50f),
        Offset(w * 0.11f, h * 0.51f),
        Offset(w * 0.18f, h * 0.52f)
    )
    applePositions.forEach { pos ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFC5F266), Color(0xFF5DB82E), Color(0xFF2E7D1E)),
                center = Offset(pos.x - w * 0.012f, pos.y - w * 0.012f),
                radius = w * 0.045f
            ),
            radius = w * 0.036f,
            center = pos
        )
        drawCircle(Color(0x99FFFFFF), w * 0.009f, Offset(pos.x - w * 0.012f, pos.y - w * 0.012f))
    }

    // 5. PRAWA STRONA: Zaopatrzone półki + zielono-drewniana lada kasowa
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFC98B4D), Color(0xFFA66630))),
        topLeft = Offset(w * 0.81f, h * 0.13f),
        size = Size(w * 0.19f, h * 0.36f)
    )
    listOf(0.20f, 0.29f, 0.38f).forEach { sy ->
        drawRect(Color(0xFF8C5120), Offset(w * 0.81f, h * sy), Size(w * 0.19f, h * 0.015f))
        drawRoundRect(Color(0xCCFFD54F), Offset(w * 0.825f, h * (sy - 0.052f)), Size(w * 0.048f, h * 0.052f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xCC4FC3F7), Offset(w * 0.885f, h * (sy - 0.048f)), Size(w * 0.045f, h * 0.048f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xCCEF5350), Offset(w * 0.94f, h * (sy - 0.055f)), Size(w * 0.045f, h * 0.055f), CornerRadius(6f, 6f))
    }

    // Zielono-drewniana lada kasowa po prawej
    val checkoutBody = Path().apply {
        moveTo(w * 0.72f, h * 0.48f)
        lineTo(w, h * 0.44f)
        lineTo(w, h * 0.72f)
        lineTo(w * 0.74f, h * 0.72f)
        close()
    }
    drawPath(checkoutBody, brush = Brush.verticalGradient(listOf(Color(0xFF3E9C52), Color(0xFF246B34))))
    // Drewniany blat lady kasowej
    val counterTop = Path().apply {
        moveTo(w * 0.70f, h * 0.47f)
        lineTo(w, h * 0.43f)
        lineTo(w, h * 0.47f)
        lineTo(w * 0.71f, h * 0.505f)
        close()
    }
    drawPath(counterTop, brush = Brush.verticalGradient(listOf(Color(0xFFE6AC6C), Color(0xFFB57232))))
    // Sylwetka monitora kasy
    drawRoundRect(Color(0xFF425449), Offset(w * 0.80f, h * 0.39f), Size(w * 0.09f, h * 0.06f), CornerRadius(6f, 6f))
    drawRect(Color(0xFF2D3A32), Offset(w * 0.835f, h * 0.445f), Size(w * 0.022f, h * 0.025f))

    // 6. DOLNY CIEPŁY PANEL DREWNIANY Z SUBTELNYM WZOREM ZNAKÓW WODNYCH (MARCHEWKI I LISTKI)
    drawWarmWoodenLowerPanel(lowerPanelTop = h * 0.72f)
}

private fun DrawScope.drawWarmWoodenLowerPanel(lowerPanelTop: Float) {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFA9652C),
            0.08f to Color(0xFF8C4E1F),
            0.55f to Color(0xFF703B14),
            1.0f to Color(0xFF53290B)
        ),
        topLeft = Offset(0f, lowerPanelTop),
        size = Size(w, h - lowerPanelTop)
    )
    // Górna listwa fazowana blatu
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFD69352), Color(0xFF9C5923))),
        topLeft = Offset(0f, lowerPanelTop - h * 0.012f),
        size = Size(w, h * 0.022f)
    )
    drawLine(Color(0x55FFE8C2), Offset(0f, lowerPanelTop - h * 0.011f), Offset(w, lowerPanelTop - h * 0.011f), 2.5f)
    drawLine(Color(0x442A1205), Offset(0f, lowerPanelTop + h * 0.010f), Offset(w, lowerPanelTop + h * 0.010f), 3f)

    // Subtelny powtarzalny wzór sylwetek marchewek i listków na dolnym brązowym panelu
    val watermarkColor = Color(0x16FFF3DC)
    val cols = 6
    val rows = 3
    val cellW = w / cols
    val cellH = (h - lowerPanelTop) / rows
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val cx = (col + if (row % 2 == 0) 0.35f else 0.78f) * cellW
            val cy = lowerPanelTop + (row + 0.55f) * cellH
            if ((row + col) % 2 == 0) {
                // Sylwetka małej marchewki
                rotate(25f, pivot = Offset(cx, cy)) {
                    val cPath = Path().apply {
                        moveTo(cx - cellW * 0.09f, cy - cellH * 0.14f)
                        lineTo(cx + cellW * 0.09f, cy - cellH * 0.14f)
                        lineTo(cx, cy + cellH * 0.22f)
                        close()
                    }
                    drawPath(cPath, color = watermarkColor)
                    drawCircle(watermarkColor, cellW * 0.055f, Offset(cx - cellW * 0.04f, cy - cellH * 0.20f))
                    drawCircle(watermarkColor, cellW * 0.055f, Offset(cx + cellW * 0.04f, cy - cellH * 0.20f))
                }
            } else {
                // Sylwetka listka
                rotate(-20f, pivot = Offset(cx, cy)) {
                    val lPath = Path().apply {
                        moveTo(cx, cy - cellH * 0.20f)
                        cubicTo(cx + cellW * 0.16f, cy - cellH * 0.06f, cx + cellW * 0.14f, cy + cellH * 0.14f, cx, cy + cellH * 0.20f)
                        cubicTo(cx - cellW * 0.14f, cy + cellH * 0.14f, cx - cellW * 0.16f, cy - cellH * 0.06f, cx, cy - cellH * 0.20f)
                        close()
                    }
                    drawPath(lPath, color = watermarkColor)
                }
            }
        }
    }
}

private fun DrawScope.drawGreenhouseBackground(anim: Float, cache: SceneDrawCache) {
    val w = size.width
    val h = size.height
    val outline = Color(0xFF4A2511)

    // 1. Słoneczne niebo i jasna szklarnia w tle
    drawRect(brush = cache.bgBrush)

    // Miękkie słoneczne chmurki za przeszklonym dachem
    drawCircle(Color(0xAAFFFFFF), w * 0.14f, Offset(w * 0.22f, h * 0.09f))
    drawCircle(Color(0x99FFFFFF), w * 0.11f, Offset(w * 0.34f, h * 0.11f))
    drawCircle(Color(0xAAFFFFFF), w * 0.13f, Offset(w * 0.78f, h * 0.08f))

    // Rozmyty ogród za szybami szklarni
    val gardenHorizon = h * 0.38f
    drawCircle(Color(0xFF7FD05B), w * 0.18f, Offset(w * 0.16f, gardenHorizon - h * 0.02f))
    drawCircle(Color(0xFF9BE46C), w * 0.16f, Offset(w * 0.36f, gardenHorizon - h * 0.04f))
    drawCircle(Color(0xFF64B645), w * 0.19f, Offset(w * 0.58f, gardenHorizon - h * 0.03f))
    drawCircle(Color(0xFFA7EA72), w * 0.17f, Offset(w * 0.84f, gardenHorizon - h * 0.02f))
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF72BF4D), Color(0xFF4A9330))),
        topLeft = Offset(0f, gardenHorizon - h * 0.01f),
        size = Size(w, h * 0.07f)
    )

    // 2-3. Szklany dach, promienie i wiszące doniczki
    drawGreenhouseGlassOverlay(ThemeCatalog.WARZYWNIAK_ID, anim, cache)

    // 4. Ciepła podłoga szklarni z kamienno-terakotowych płytek w perspektywie
    val floorTop = h * 0.44f
    val floorBottom = h * 0.72f
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF3E4CA), Color(0xFFD5B184))),
        topLeft = Offset(0f, floorTop),
        size = Size(w, floorBottom - floorTop)
    )
    val vanishX = w * 0.50f
    val vanishY = h * 0.22f
    for (i in -4..4) {
        val bottomX = w * (0.50f + i * 0.18f)
        val t = (floorTop - vanishY) / (floorBottom - vanishY)
        val topX = vanishX + (bottomX - vanishX) * t
        drawLine(Color(0x308A623C), Offset(topX, floorTop), Offset(bottomX, floorBottom), 2.2f)
    }
    listOf(0.49f, 0.55f, 0.62f, 0.69f).forEach { ty ->
        drawLine(Color(0x288A623C), Offset(0f, h * ty), Offset(w, h * ty), 2f)
    }

    // 5. Kwitnące grządki zieleni i drewniane skrzynki targowe po bokach
    fun drawSidePlanterGreenery(isLeft: Boolean) {
        val baseX = if (isLeft) w * 0.09f else w * 0.91f
        // Krzaczki liści i kwiatków
        drawCircle(Color(0xFF388E3C), w * 0.11f, Offset(baseX, h * 0.44f))
        drawCircle(Color(0xFF56B830), w * 0.09f, Offset(baseX + (if (isLeft) w * 0.06f else -w * 0.06f), h * 0.47f))
        drawCircle(Color(0xFF7ED945), w * 0.07f, Offset(baseX - (if (isLeft) w * 0.03f else -w * 0.03f), h * 0.40f))
        // Drobne kwiatki i pomidorki
        drawCircle(Color(0xFFFFD54F), w * 0.018f, Offset(baseX + (if (isLeft) w * 0.04f else -w * 0.04f), h * 0.42f))
        drawCircle(Color(0xFFE53935), w * 0.020f, Offset(baseX, h * 0.46f))
        drawCircle(Color(0xFFFF80AB), w * 0.016f, Offset(baseX + (if (isLeft) w * 0.08f else -w * 0.08f), h * 0.48f))
    }
    drawSidePlanterGreenery(isLeft = true)
    drawSidePlanterGreenery(isLeft = false)

    // Drewniana skrzynka targowa po lewej z dojrzałymi warzywami
    val leftCrate = Path().apply {
        moveTo(0f, h * 0.50f)
        lineTo(w * 0.25f, h * 0.53f)
        lineTo(w * 0.22f, h * 0.72f)
        lineTo(0f, h * 0.72f)
        close()
    }
    drawPath(leftCrate, brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF8B4F1E))))
    drawPath(leftCrate, color = outline, style = Stroke(2.8f, join = StrokeJoin.Round))
    drawLine(Color(0xFF6B3912), Offset(0f, h * 0.60f), Offset(w * 0.235f, h * 0.61f), 2.5f)
    // Pomidory i sałata w lewej skrzynce
    drawCircle(Color(0xFF7ED945), w * 0.036f, Offset(w * 0.06f, h * 0.50f))
    drawCircle(Color(0xFFE53935), w * 0.032f, Offset(w * 0.13f, h * 0.51f))
    drawCircle(Color(0xFFFF9800), w * 0.030f, Offset(w * 0.19f, h * 0.52f))

    // Drewniana skrzynka targowa po prawej
    val rightCrate = Path().apply {
        moveTo(w * 0.75f, h * 0.53f)
        lineTo(w, h * 0.50f)
        lineTo(w, h * 0.72f)
        lineTo(w * 0.78f, h * 0.72f)
        close()
    }
    drawPath(rightCrate, brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF8B4F1E))))
    drawPath(rightCrate, color = outline, style = Stroke(2.8f, join = StrokeJoin.Round))
    drawLine(Color(0xFF6B3912), Offset(w * 0.765f, h * 0.61f), Offset(w, h * 0.60f), 2.5f)
    // Warzywa w prawej skrzynce
    drawCircle(Color(0xFF9C27B0), w * 0.030f, Offset(w * 0.81f, h * 0.52f))
    drawCircle(Color(0xFFFFD54F), w * 0.032f, Offset(w * 0.87f, h * 0.51f))
    drawCircle(Color(0xFF56B830), w * 0.036f, Offset(w * 0.94f, h * 0.50f))

    // 6. Dolny ciepły panel drewniany ze znakami wodnymi marchewek i listków
    drawWarmWoodenLowerPanel(lowerPanelTop = h * 0.72f)
}

private fun DrawScope.drawGreenhouseGlassOverlay(
    themeId: String,
    anim: Float,
    cache: SceneDrawCache
) {
    val w = size.width
    val h = size.height
    val isWarzywniak = themeId == ThemeCatalog.WARZYWNIAK_ID
    val ribColor = when (themeId) {
        ThemeCatalog.SWIATECZNA_ID, "swiateczny" -> Color(0xFF4B756D)
        ThemeCatalog.KAWIARNIA_ID, "kawiarnia" -> Color(0xFF7B5D4A)
        ThemeCatalog.KWIACIARNIA_ID, "kwiaciarnia" -> Color(0xFF568B78)
        else -> Color(0xFF4E7D6B)
    }
    val ribHighlight = when (themeId) {
        ThemeCatalog.KAWIARNIA_ID, "kawiarnia" -> Color(0x88FFE6C7)
        else -> Color(0x88BCE5D4)
    }

    // Przeszklone panele z delikatnym połyskiem szyby
    cache.greenhousePaneSheen?.let { paneSheen ->
        drawPath(paneSheen, color = Color(if (isWarzywniak) 0x28FFFFFF else 0x1EFFFFFF))
    }

    // Łukowate żebra konstrukcji dachu szklarni
    cache.greenhouseArches.forEachIndexed { idx, arch ->
        val alphaFactor = if (isWarzywniak) 1f else 0.78f
        drawPath(arch, color = ribColor.copy(alpha = alphaFactor), style = Stroke(width = 9f - idx * 1.5f, cap = StrokeCap.Round))
        drawPath(arch, color = ribHighlight, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    }

    // Pionowe i ukośne szprosy szklanych ścian
    val strutAlpha = if (isWarzywniak) 1f else 0.72f
    listOf(0.16f, 0.33f, 0.50f, 0.67f, 0.84f).forEach { rx ->
        val xTop = w * (0.50f + (rx - 0.50f) * 0.78f)
        drawLine(ribColor.copy(alpha = strutAlpha), Offset(xTop, h * 0.02f), Offset(w * rx, h * 0.45f), 5.0f)
        drawLine(ribHighlight, Offset(xTop + 2f, h * 0.02f), Offset(w * rx + 2f, h * 0.45f), 1.6f)
    }
    drawLine(ribColor.copy(alpha = strutAlpha), Offset(0f, h * 0.44f), Offset(w, h * 0.44f), if (isWarzywniak) 8f else 5.5f)

    // Miękkie złote promienie słońca wpadające przez szklany dach
    val rayShimmer = 0.88f + 0.12f * sin(anim * 2f * PI.toFloat())
    val rayBaseAlpha1 = if (isWarzywniak) 0.25f else 0.19f
    val rayBaseAlpha2 = if (isWarzywniak) 0.20f else 0.15f
    cache.greenhouseBeam1?.let { beam1 ->
        drawPath(
            beam1,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF8C8).copy(alpha = rayBaseAlpha1 * rayShimmer), Color(0x00FFF8C8)))
        )
    }
    cache.greenhouseBeam2?.let { beam2 ->
        drawPath(
            beam2,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF8C8).copy(alpha = rayBaseAlpha2 * rayShimmer), Color(0x00FFF8C8)))
        )
    }

    // Wiszące terakotowe doniczki z paprociami i akcentami roślinnymi kołyszące się na wietrze
    val accentRed = themeId == ThemeCatalog.WARZYWNIAK_ID || themeId == ThemeCatalog.SWIATECZNA_ID || themeId == "swiateczny"
    drawHangingGreenhousePot(w * 0.19f, h * 0.09f, h * 0.075f, anim = anim, phase = 0f, withAccents = true, pinkBlooms = !accentRed)
    drawHangingGreenhousePot(w * 0.50f, h * 0.06f, h * 0.070f, anim = anim, phase = 2.1f, withAccents = !isWarzywniak, pinkBlooms = !accentRed)
    drawHangingGreenhousePot(w * 0.81f, h * 0.09f, h * 0.075f, anim = anim, phase = 4.2f, withAccents = true, pinkBlooms = !accentRed)
}

private fun DrawScope.drawHangingGreenhousePot(
    anchorX: Float,
    anchorY: Float,
    cordLen: Float,
    anim: Float,
    phase: Float,
    withAccents: Boolean,
    pinkBlooms: Boolean
) {
    val w = size.width
    val h = size.height
    val outline = Color(0xFF4A2511)
    val swayDeg = sin(anim * 2f * PI.toFloat() + phase) * 3.2f
    val pivot = Offset(anchorX, anchorY)
    rotate(swayDeg, pivot = pivot) {
        val potTopY = anchorY + cordLen
        val potW = w * 0.11f
        val potH = h * 0.044f

        // Linki zawieszenia
        drawLine(Color(0xFF6D4C41), pivot, Offset(anchorX - potW * 0.42f, potTopY), 2.2f)
        drawLine(Color(0xFF6D4C41), pivot, Offset(anchorX + potW * 0.42f, potTopY), 2.2f)

        // Bujne liście paproci / pędów
        drawCircle(Color(0xFF388E3C), w * 0.045f, Offset(anchorX - w * 0.036f, potTopY - h * 0.004f))
        drawCircle(Color(0xFF66BB6A), w * 0.042f, Offset(anchorX + w * 0.036f, potTopY - h * 0.004f))
        drawCircle(Color(0xFF4CAF50), w * 0.048f, Offset(anchorX, potTopY - h * 0.014f))

        // Opadające pędy zieleni
        val vineL = Path().apply {
            moveTo(anchorX - potW * 0.35f, potTopY)
            quadraticTo(anchorX - potW * 0.65f, potTopY + h * 0.03f, anchorX - potW * 0.48f, potTopY + h * 0.055f)
        }
        val vineR = Path().apply {
            moveTo(anchorX + potW * 0.35f, potTopY)
            quadraticTo(anchorX + potW * 0.65f, potTopY + h * 0.03f, anchorX + potW * 0.48f, potTopY + h * 0.055f)
        }
        drawPath(vineL, Color(0xFF43A047), style = Stroke(4f, cap = StrokeCap.Round))
        drawPath(vineR, Color(0xFF43A047), style = Stroke(4f, cap = StrokeCap.Round))

        if (withAccents) {
            val dotColor = if (pinkBlooms) Color(0xFFFF80AB) else Color(0xFFE53935)
            drawCircle(dotColor, w * 0.013f, Offset(anchorX - potW * 0.46f, potTopY + h * 0.025f))
            drawCircle(dotColor, w * 0.012f, Offset(anchorX + potW * 0.44f, potTopY + h * 0.030f))
            drawCircle(Color(0xFFFFD54F), w * 0.009f, Offset(anchorX, potTopY - h * 0.018f))
        }

        // Doniczka terakotowa
        val potBody = Path().apply {
            moveTo(anchorX - potW * 0.46f, potTopY)
            lineTo(anchorX + potW * 0.46f, potTopY)
            lineTo(anchorX + potW * 0.32f, potTopY + potH)
            lineTo(anchorX - potW * 0.32f, potTopY + potH)
            close()
        }
        drawPath(potBody, brush = Brush.verticalGradient(listOf(Color(0xFFE07B4F), Color(0xFFB5512A))))
        drawPath(potBody, color = outline, style = Stroke(2.2f, join = StrokeJoin.Round))
        drawRoundRect(
            color = Color(0xFFE88E63),
            topLeft = Offset(anchorX - potW * 0.52f, potTopY - h * 0.006f),
            size = Size(potW * 1.04f, h * 0.014f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = outline,
            topLeft = Offset(anchorX - potW * 0.52f, potTopY - h * 0.006f),
            size = Size(potW * 1.04f, h * 0.014f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(2f)
        )
    }
}

private fun DrawScope.drawChristmasWorkshopBackground(anim: Float, cache: SceneDrawCache) {
    val w = size.width
    val h = size.height

    // Ciepła drewniana ściana pracowni
    drawRect(brush = cache.bgBrush)

    // Deski w tle
    for (i in 1..7) {
        val y = h * (i * 0.13f)
        drawLine(Color(0x28000000), Offset(0f, y), Offset(w, y), 2f)
    }

    // Okno po prawej z nocnym niebem i padającym śniegiem
    val winLeft = w * 0.64f
    val winTop = h * 0.05f
    val winW = w * 0.28f
    val winH = h * 0.20f

    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF102542), Color(0xFF1E3F66))),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18f, 18f)
    )

    // Płatki śniegu w oknie
    for (i in 0 until 14) {
        val fx = winLeft + ((i * 37 % 100) / 100f) * winW
        val fy = winTop + (((i * 29 / 100f) + anim) % 1f) * winH
        drawCircle(Color(0xDDFFFFFF), radius = (2.2f + (i % 3)), center = Offset(fx, fy))
    }

    // Rama okna i szprosy
    drawRoundRect(
        color = Color(0xFF8D5524),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(width = 8f)
    )
    drawLine(Color(0xFF8D5524), Offset(winLeft + winW * 0.5f, winTop), Offset(winLeft + winW * 0.5f, winTop + winH), 5f)
    drawLine(Color(0xFF8D5524), Offset(winLeft, winTop + winH * 0.5f), Offset(winLeft + winW, winTop + winH * 0.5f), 5f)

    // Sznur ciepłych lampek świątecznych u góry
    val garland = Path().apply {
        moveTo(0f, h * 0.05f)
        quadraticTo(w * 0.25f, h * 0.10f, w * 0.50f, h * 0.05f)
        quadraticTo(w * 0.75f, h * 0.10f, w, h * 0.05f)
    }
    drawPath(garland, color = Color(0xFF2E5A27), style = Stroke(width = 5f, cap = StrokeCap.Round))

    val bulbColors = listOf(Color(0xFFFFD54F), Color(0xFFFF7043), Color(0xFF81C784), Color(0xFFFFE082))
    for (i in 0..10) {
        val t = i / 10f
        val bx = w * t
        val by = h * 0.055f + sin(t * Math.PI * 2.0).toFloat().let { kotlin.math.abs(it) } * h * 0.025f
        val pulse = 0.65f + 0.35f * sin((anim * 6.28f) + i)
        val col = bulbColors[i % bulbColors.size]
        drawCircle(col.copy(alpha = 0.28f * pulse), radius = 18f, center = Offset(bx, by))
        drawCircle(col, radius = 6.5f, center = Offset(bx, by))
    }
}

private fun DrawScope.drawCatCafeBackground(anim: Float, cache: SceneDrawCache) {
    val w = size.width
    val h = size.height

    // Ciepłe kremowe barwy kawiarni
    drawRect(brush = cache.bgBrush)

    // Okno z kremową zasłonką i śpiącym kotem na parapecie!
    val winLeft = w * 0.60f
    val winTop = h * 0.04f
    val winW = w * 0.34f
    val winH = h * 0.21f

    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE8C8), Color(0xFFFFF5E6))),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = Color(0xFFA17863),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(7f)
    )

    // Parapet
    val sillY = winTop + winH
    drawRoundRect(
        color = Color(0xFF8D5B4C),
        topLeft = Offset(winLeft - w * 0.02f, sillY - 6f),
        size = Size(winW + w * 0.04f, 16f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Śpiący rudy kotek zwinięty na parapecie
    val breathe = sin(anim * 6.283f) * 2.5f
    val catCenterX = winLeft + winW * 0.52f
    val catBottomY = sillY - 5f
    // Ogon
    drawArc(
        color = Color(0xFFD98236),
        startAngle = -10f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(catCenterX - w * 0.06f, catBottomY - h * 0.035f),
        size = Size(w * 0.14f, h * 0.04f),
        style = Stroke(width = 8f, cap = StrokeCap.Round)
    )
    // Ciałko
    drawOval(
        color = Color(0xFFE69A4C),
        topLeft = Offset(catCenterX - w * 0.09f, catBottomY - h * 0.042f - breathe * 0.5f),
        size = Size(w * 0.15f, h * 0.044f + breathe * 0.5f)
    )
    // Główka z uszkami
    val headX = catCenterX - w * 0.055f
    val headY = catBottomY - h * 0.032f
    drawCircle(Color(0xFFEDA65C), radius = w * 0.036f, center = Offset(headX, headY))
    val ear1 = Path().apply {
        moveTo(headX - w * 0.025f, headY - w * 0.02f)
        lineTo(headX - w * 0.015f, headY - w * 0.05f)
        lineTo(headX, headY - w * 0.028f)
        close()
    }
    val ear2 = Path().apply {
        moveTo(headX + w * 0.005f, headY - w * 0.028f)
        lineTo(headX + w * 0.022f, headY - w * 0.05f)
        lineTo(headX + w * 0.030f, headY - w * 0.02f)
        close()
    }
    drawPath(ear1, Color(0xFFD98236))
    drawPath(ear2, Color(0xFFD98236))
    // Zamknięte oczko
    drawLine(Color(0xFF4E342E), Offset(headX - w * 0.015f, headY), Offset(headX + w * 0.004f, headY), 2.5f, StrokeCap.Round)

    // Subtelny dekor półki kawowej po lewej
    drawRoundRect(
        color = Color(0xFFC49A7C),
        topLeft = Offset(w * 0.06f, h * 0.19f),
        size = Size(w * 0.24f, 10f),
        cornerRadius = CornerRadius(5f, 5f)
    )
}

private fun DrawScope.drawFlowerShopBackground(anim: Float, cache: SceneDrawCache) {
    val w = size.width
    val h = size.height

    // 1. Rozświetlone niebo oranżerii (pastelowy róż, mięta i ciepły krem)
    drawRect(brush = cache.bgBrush)

    // 2. Przeszklony łuk oranżerii w tle
    val winLeft = w * 0.15f
    val winTop = h * 0.045f
    val winW = w * 0.70f
    val winH = h * 0.39f
    drawRoundRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFFFDFEB),
            0.45f to Color(0xFFE3FFF4),
            1.0f to Color(0xFFFFF7DB)
        ),
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(winW * 0.42f, winW * 0.42f)
    )

    // Miękkie chmurki i słoneczne promienie za szybą
    drawCircle(Color(0xBBFFFFFF), w * 0.10f, Offset(winLeft + winW * 0.28f, winTop + winH * 0.28f))
    drawCircle(Color(0xAAFFFFFF), w * 0.08f, Offset(winLeft + winW * 0.40f, winTop + winH * 0.30f))
    drawCircle(Color(0xAAFFFFFF), w * 0.09f, Offset(winLeft + winW * 0.72f, winTop + winH * 0.25f))

    val sunRay = Path().apply {
        moveTo(winLeft + winW * 0.18f, winTop + winH * 0.10f)
        lineTo(winLeft + winW * 0.46f, winTop + winH * 0.10f)
        lineTo(w * 0.72f, h * 0.68f)
        lineTo(w * 0.36f, h * 0.68f)
        close()
    }
    drawPath(sunRay, brush = Brush.verticalGradient(listOf(Color(0x36FFF7D6), Color(0x00FFF7D6))))

    // Szklane szprosy oranżerii
    val glassFrame = Color(0xFF8BBFA8)
    drawRoundRect(
        color = glassFrame,
        topLeft = Offset(winLeft, winTop),
        size = Size(winW, winH),
        cornerRadius = CornerRadius(winW * 0.42f, winW * 0.42f),
        style = Stroke(width = 8f)
    )
    drawLine(glassFrame, Offset(w * 0.50f, winTop), Offset(w * 0.50f, winTop + winH), 5.5f)
    drawLine(glassFrame, Offset(winLeft + winW * 0.25f, winTop + winH * 0.14f), Offset(winLeft + winW * 0.25f, winTop + winH), 4.5f)
    drawLine(glassFrame, Offset(winLeft + winW * 0.75f, winTop + winH * 0.14f), Offset(winLeft + winW * 0.75f, winTop + winH), 4.5f)
    drawLine(glassFrame, Offset(winLeft, winTop + winH * 0.56f), Offset(winLeft + winW, winTop + winH * 0.56f), 5f)

    // Pnące róże na łuku oranżerii
    val vinePath = Path().apply {
        moveTo(winLeft - w * 0.02f, winTop + winH * 0.75f)
        cubicTo(winLeft - w * 0.01f, winTop + winH * 0.05f, w * 0.35f, winTop - h * 0.01f, w * 0.50f, winTop + h * 0.01f)
        cubicTo(w * 0.65f, winTop - h * 0.01f, winLeft + winW + w * 0.01f, winTop + winH * 0.05f, winLeft + winW + w * 0.02f, winTop + winH * 0.75f)
    }
    drawPath(vinePath, color = Color(0xFF3E8E41), style = Stroke(width = 7f, cap = StrokeCap.Round))

    val archRoses = listOf(
        Offset(winLeft + w * 0.02f, winTop + winH * 0.50f),
        Offset(winLeft + winW * 0.10f, winTop + winH * 0.18f),
        Offset(winLeft + winW * 0.30f, winTop + winH * 0.03f),
        Offset(w * 0.50f, winTop + h * 0.012f),
        Offset(winLeft + winW * 0.70f, winTop + winH * 0.03f),
        Offset(winLeft + winW * 0.90f, winTop + winH * 0.18f),
        Offset(winLeft + winW - w * 0.02f, winTop + winH * 0.50f)
    )
    archRoses.forEachIndexed { idx, pos ->
        val sway = sin(anim * 2f * PI.toFloat() + idx) * 2.2f
        drawCircle(Color(0xFF4CAF50), w * 0.028f, Offset(pos.x - w * 0.022f, pos.y + h * 0.008f))
        drawCircle(Color(0xFF66BB6A), w * 0.024f, Offset(pos.x + w * 0.022f, pos.y + h * 0.008f))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFD6E4), Color(0xFFEC407A), Color(0xFFAD1457)), center = Offset(pos.x + sway, pos.y), radius = w * 0.035f),
            radius = w * 0.028f,
            center = Offset(pos.x + sway, pos.y)
        )
        drawCircle(Color(0xAAFFFFFF), w * 0.007f, Offset(pos.x + sway - w * 0.009f, pos.y - w * 0.009f))
    }

    // 3. Ciepła terakotowo-kremowa podłoga oranżerii
    val floorTop = h * 0.44f
    val floorBottom = h * 0.72f
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFEFE2), Color(0xFFE7BFA3))),
        topLeft = Offset(0f, floorTop),
        size = Size(w, floorBottom - floorTop)
    )
    val vanishX = w * 0.50f
    val vanishY = h * 0.24f
    for (i in -4..4) {
        val bottomX = w * (0.50f + i * 0.18f)
        val t = (floorTop - vanishY) / (floorBottom - vanishY)
        val topX = vanishX + (bottomX - vanishX) * t
        drawLine(Color(0x2EA65C4E), Offset(topX, floorTop), Offset(bottomX, floorBottom), 2f)
    }
    listOf(0.50f, 0.57f, 0.65f).forEach { ty ->
        drawLine(Color(0x28A65C4E), Offset(0f, h * ty), Offset(w, h * ty), 2f)
    }

    // 4. Półki z doniczkami po lewej i prawej stronie
    fun drawPotShelf(leftX: Float, shelfW: Float, isLeft: Boolean) {
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFC98A7A), Color(0xFFA66357))),
            topLeft = Offset(leftX, h * 0.15f),
            size = Size(shelfW, h * 0.34f)
        )
        listOf(0.24f, 0.35f, 0.46f).forEachIndexed { idx, sy ->
            drawRect(Color(0xFF8C4940), Offset(leftX, h * sy), Size(shelfW, h * 0.014f))
            val p1x = leftX + shelfW * (if (isLeft) 0.26f else 0.24f)
            val p2x = leftX + shelfW * (if (isLeft) 0.68f else 0.66f)
            listOf(p1x to Color(0xFFFF80AB), p2x to Color(0xFFB39DDB)).forEachIndexed { j, (px, flowerCol) ->
                // Doniczka terakotowa
                drawRoundRect(Color(0xFFD97757), Offset(px - w * 0.022f, h * (sy - 0.042f)), Size(w * 0.044f, h * 0.042f), CornerRadius(4f, 4f))
                // Roślinka i kwiatek
                drawCircle(Color(0xFF4CAF50), w * 0.024f, Offset(px, h * (sy - 0.052f)))
                drawCircle(if ((idx + j) % 2 == 0) flowerCol else Color(0xFFFFD54F), w * 0.017f, Offset(px, h * (sy - 0.065f)))
            }
        }
    }
    drawPotShelf(0f, w * 0.16f, isLeft = true)
    drawPotShelf(w * 0.84f, w * 0.16f, isLeft = false)

    // 5. Dolna lada z drzewa różanego z subtelnym wzorem płatków kwiatowych
    val lowerPanelTop = h * 0.72f
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFA85C60),
            0.12f to Color(0xFF8C454A),
            0.55f to Color(0xFF6E3238),
            1.0f to Color(0xFF4D2026)
        ),
        topLeft = Offset(0f, lowerPanelTop),
        size = Size(w, h - lowerPanelTop)
    )
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE09F9D), Color(0xFF9E5657))),
        topLeft = Offset(0f, lowerPanelTop - h * 0.012f),
        size = Size(w, h * 0.022f)
    )
    drawLine(Color(0x55FFE8EE), Offset(0f, lowerPanelTop - h * 0.011f), Offset(w, lowerPanelTop - h * 0.011f), 2.5f)

    val petalColor = Color(0x18FFE8F0)
    val cols = 6
    val rows = 3
    val cellW = w / cols
    val cellH = (h - lowerPanelTop) / rows
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val cx = (col + if (row % 2 == 0) 0.35f else 0.78f) * cellW
            val cy = lowerPanelTop + (row + 0.52f) * cellH
            for (p in 0 until 5) {
                val a = (p * 72f) * (PI / 180f).toFloat()
                drawCircle(petalColor, cellW * 0.065f, Offset(cx + cos(a) * cellW * 0.07f, cy + sin(a) * cellW * 0.07f))
            }
        }
    }
}

// ============================================================================
// NAKŁADKA DEKORACJI SKLEPU (WIDOCZNE OBSZARY POZA CENTRUM PLANSZY)
// ============================================================================

private fun DrawScope.drawDecorationsOverlay(
    activeDecorations: Set<String>,
    anim: Float,
    cache: SceneDrawCache
) {
    val w = size.width
    val h = size.height
    val outline = Color(0xFF4A2511)

    // Górny pas między kartami zamówień (..0.233h) a paskiem odkryć / planszą (0.310h..): 0.255h..0.308h
    if ("decor_bunting" in activeDecorations) {
        val buntingColors = listOf(Color(0xFFFF80AB), Color(0xFFFFD54F), Color(0xFF80DEEA), Color(0xFFA5D6A7))
        cache.buntingRope?.let { rope ->
            drawPath(rope, color = outline, style = Stroke(3.2f, cap = StrokeCap.Round))
        }
        cache.buntingFlags.forEach { (flagPath, idx) ->
            drawPath(flagPath, buntingColors[idx % buntingColors.size])
            drawPath(flagPath, outline, style = Stroke(2.0f, join = StrokeJoin.Round))
        }
        cache.buntingCharm?.let { charm ->
            drawLine(Color(0xFFD97706), Offset(w * 0.50f, h * 0.258f), Offset(w * 0.50f, h * 0.281f), 2.2f)
            drawPath(charm, Color(0xFFFFD54F))
            drawPath(charm, outline, style = Stroke(1.8f, join = StrokeJoin.Round))
        }
    }

    if ("decor_lights" in activeDecorations) {
        val bulbPalette = listOf(Color(0xFFFFE082), Color(0xFFFF8A65), Color(0xFFA5D6A7), Color(0xFFFFF59D))
        cache.lightsCord?.let { cord ->
            drawPath(cord, color = Color(0xFF2E5A27), style = Stroke(3.6f, cap = StrokeCap.Round))
        }
        cache.lightsCordPoints.forEachIndexed { idx, pt ->
            val pulse = 0.62f + 0.38f * sin(anim * 2f * PI.toFloat() + idx * 0.9f)
            val col = bulbPalette[idx % bulbPalette.size]
            drawCircle(col.copy(alpha = 0.36f * pulse), radius = w * 0.028f, center = pt)
            drawCircle(col, radius = w * 0.011f, center = pt)
        }
    }

    // Dolny drewniany parapet/półka poniżej planszy (0.794h) i nad paskiem boosterów: 0.796h..0.844h
    val shelfY = h * 0.836f
    if (cache.shelfWoodBrush != null) {
        drawRect(
            color = Color(0x36000000),
            topLeft = Offset(0f, shelfY + h * 0.007f),
            size = Size(w, h * 0.004f)
        )
        drawRect(
            brush = cache.shelfWoodBrush,
            topLeft = Offset(0f, shelfY),
            size = Size(w, h * 0.008f)
        )
        drawLine(Color(0x66FFE8C2), Offset(0f, shelfY), Offset(w, shelfY), 1.8f)
    }

    if ("decor_flowers" in activeDecorations) {
        fun drawShelfFlowerBox(cx: Float, baseY: Float, paletteFlip: Boolean) {
            val boxW = w * 0.105f
            val boxH = h * 0.017f
            // Listki i łodygi nad skrzynką (wszystko w pasie 0.800h..0.838h)
            drawCircle(Color(0xFF4CAF50), w * 0.022f, Offset(cx - w * 0.020f, baseY - h * 0.020f))
            drawCircle(Color(0xFF388E3C), w * 0.021f, Offset(cx + w * 0.020f, baseY - h * 0.019f))
            drawCircle(Color(0xFF66BB6A), w * 0.020f, Offset(cx, baseY - h * 0.023f))
            // Kwiatuszki
            val leftPetal = if (paletteFlip) Color(0xFFFF80AB) else Color(0xFFFFCA28)
            val midPetal = if (paletteFlip) Color(0xFFFFCA28) else Color(0xFFFF80AB)
            val rightPetal = if (paletteFlip) Color(0xFFBA68C8) else Color(0xFF9C4DCC)
            drawCircle(leftPetal, w * 0.015f, Offset(cx - w * 0.022f, baseY - h * 0.028f))
            drawCircle(Color(0xFF5D3212), w * 0.006f, Offset(cx - w * 0.022f, baseY - h * 0.028f))
            drawCircle(midPetal, w * 0.015f, Offset(cx, baseY - h * 0.031f))
            drawCircle(rightPetal, w * 0.014f, Offset(cx + w * 0.022f, baseY - h * 0.028f))
            // Drewniana skrzynka donicy na półce
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF8C4C1C))),
                topLeft = Offset(cx - boxW * 0.5f, baseY - boxH),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = outline,
                topLeft = Offset(cx - boxW * 0.5f, baseY - boxH),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(2.0f)
            )
        }
        drawShelfFlowerBox(w * 0.43f, shelfY + h * 0.002f, paletteFlip = false)
        drawShelfFlowerBox(w * 0.57f, shelfY + h * 0.002f, paletteFlip = true)
    }

    if ("decor_cat" in activeDecorations) {
        val cx = w * 0.17f
        val cy = shelfY - h * 0.008f
        val breathe = sin(anim * 2f * PI.toFloat()) * (h * 0.0016f)

        // Cień pod kotkiem na półce
        drawOval(Color(0x36000000), Offset(cx - w * 0.068f, shelfY - h * 0.004f), Size(w * 0.136f, h * 0.010f))
        // Ogon zwinięty
        drawArc(outline, 10f, 150f, false, Offset(cx - w * 0.012f, cy - h * 0.006f), Size(w * 0.080f, h * 0.018f), style = Stroke(6.2f, cap = StrokeCap.Round))
        drawArc(Color(0xFFE68A3E), 10f, 150f, false, Offset(cx - w * 0.012f, cy - h * 0.006f), Size(w * 0.080f, h * 0.018f), style = Stroke(3.6f, cap = StrokeCap.Round))

        // Ciałko rudej kici z delikatnym oddechem
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFFD08A), Color(0xFFF2923F)), center = Offset(cx, cy - h * 0.004f), radius = w * 0.07f),
            topLeft = Offset(cx - w * 0.060f, cy - h * 0.013f - breathe),
            size = Size(w * 0.108f, h * 0.022f + breathe)
        )
        drawOval(outline, Offset(cx - w * 0.060f, cy - h * 0.013f - breathe), Size(w * 0.108f, h * 0.022f + breathe), style = Stroke(2.0f))

        // Główka z uszkami
        val hx = cx - w * 0.036f
        val hy = cy - h * 0.010f - breathe * 0.4f
        val hr = minOf(w * 0.027f, h * 0.0125f)
        val e1 = Path().apply { moveTo(hx - hr * 0.75f, hy - hr * 0.3f); lineTo(hx - hr * 0.65f, hy - hr * 1.2f); lineTo(hx - hr * 0.1f, hy - hr * 0.75f); close() }
        val e2 = Path().apply { moveTo(hx + hr * 0.75f, hy - hr * 0.3f); lineTo(hx + hr * 0.65f, hy - hr * 1.2f); lineTo(hx + hr * 0.1f, hy - hr * 0.75f); close() }
        drawPath(e1, Color(0xFFF2923F)); drawPath(e1, outline, style = Stroke(1.8f, join = StrokeJoin.Round))
        drawPath(e2, Color(0xFFF2923F)); drawPath(e2, outline, style = Stroke(1.8f, join = StrokeJoin.Round))
        drawCircle(Color(0xFFF49D4B), hr, Offset(hx, hy))
        drawCircle(outline, hr, Offset(hx, hy), style = Stroke(2.0f))
        // Zamknięte oczko
        drawLine(outline, Offset(hx - hr * 0.45f, hy), Offset(hx + hr * 0.15f, hy), 1.8f, StrokeCap.Round)

        // Małe unoszące się "zZz" mieszczące się w górnej części pasa półki (>= 0.796h)
        val floatZ = (anim * h * 0.008f) % (h * 0.008f)
        fun drawMiniZ(zx: Float, zy: Float, sz: Float, alpha: Float) {
            val zPath = Path().apply {
                moveTo(zx, zy)
                lineTo(zx + sz, zy)
                lineTo(zx, zy + sz)
                lineTo(zx + sz, zy + sz)
            }
            drawPath(zPath, color = Color(0xFFFFF8E1).copy(alpha = alpha), style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawMiniZ(hx - w * 0.006f, hy - hr * 1.45f - floatZ * 0.5f, w * 0.012f, 0.85f)
        drawMiniZ(hx + w * 0.012f, hy - hr * 1.95f - floatZ, w * 0.015f, 0.65f)
    }

    if ("decor_gramophone" in activeDecorations) {
        val gx = w * 0.83f
        val gy = h * 0.824f

        // Drewniana skrzynka pozytywki na półce
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF7D4016))),
            topLeft = Offset(gx - w * 0.052f, gy),
            size = Size(w * 0.104f, h * 0.016f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(outline, Offset(gx - w * 0.052f, gy), Size(w * 0.104f, h * 0.016f), CornerRadius(4f, 4f), style = Stroke(2.0f))

        // Złota mosiężna tuba gramofonu
        val horn = cache.gramophoneHorn
        val hornBrush = cache.gramophoneHornBrush
        if (horn != null && hornBrush != null) {
            drawPath(horn, brush = hornBrush)
            drawPath(horn, color = outline, style = Stroke(1.9f, join = StrokeJoin.Round))
        }

        // Unoszące się złote nutki muzyczne w obrębie pasa półki (>= 0.796h)
        val noteLift1 = anim * h * 0.010f
        val noteLift2 = ((anim + 0.5f) % 1f) * h * 0.010f
        fun drawNote(nx: Float, ny: Float, alpha: Float) {
            val col = Color(0xFFFFE082).copy(alpha = alpha)
            drawCircle(col, w * 0.0075f, Offset(nx, ny))
            drawLine(col, Offset(nx + w * 0.006f, ny), Offset(nx + w * 0.006f, ny - h * 0.011f), 2.0f, StrokeCap.Round)
            drawLine(col, Offset(nx + w * 0.006f, ny - h * 0.011f), Offset(nx + w * 0.016f, ny - h * 0.008f), 2.0f, StrokeCap.Round)
        }
        drawNote(gx - w * 0.038f, gy - h * 0.014f - noteLift1, (1f - anim).coerceIn(0.25f, 1f))
        drawNote(gx + w * 0.012f, gy - h * 0.011f - noteLift2, (1f - ((anim + 0.5f) % 1f)).coerceIn(0.25f, 1f))
    }
}
