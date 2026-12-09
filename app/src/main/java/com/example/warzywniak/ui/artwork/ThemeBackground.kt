package com.example.warzywniak.ui.artwork

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.example.warzywniak.data.ThemeCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThemeSceneBackground(
    themeId: String,
    activeDecorations: Set<String> = emptySet(),
    isGreenhouseStage: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_and_lights"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        when {
            themeId == ThemeCatalog.WARZYWNIAK_ID && isGreenhouseStage -> drawGreenhouseBackground(animProgress)
            themeId == ThemeCatalog.WARZYWNIAK_ID -> drawMarketStallBackground()
            themeId == ThemeCatalog.SWIATECZNA_ID -> drawChristmasWorkshopBackground(animProgress)
            themeId == ThemeCatalog.KAWIARNIA_ID -> drawCatCafeBackground(animProgress)
            themeId == "kwiaciarnia_rozana" -> drawFlowerShopBackground(animProgress)
            else -> drawMarketStallBackground()
        }
        if (activeDecorations.isNotEmpty()) {
            drawDecorationsOverlay(activeDecorations, animProgress)
        }
    }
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

private fun DrawScope.drawGreenhouseBackground(anim: Float) {
    val w = size.width
    val h = size.height
    val outline = Color(0xFF4A2511)

    // 1. Słoneczne niebo i jasna szklarnia w tle
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFB5EAFF),
            0.22f to Color(0xFFDCF9FF),
            0.44f to Color(0xFFEBFCEB),
            0.72f to Color(0xFFD9C7A3),
            1.0f to Color(0xFF6B3A18)
        )
    )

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

    // 2. Łukowate żebra szklanego dachu szklarni ("Szklarnia")
    val ribColor = Color(0xFF4E7D6B)
    val ribHighlight = Color(0x88BCE5D4)
    val roofBaseY = h * 0.26f

    // Przeszklone panele z delikatnym połyskiem szyby
    val paneSheen = Path().apply {
        moveTo(w * 0.08f, h * 0.02f)
        lineTo(w * 0.24f, h * 0.02f)
        lineTo(w * 0.14f, h * 0.32f)
        lineTo(0f, h * 0.32f)
        close()
    }
    drawPath(paneSheen, color = Color(0x28FFFFFF))

    // Główne łuki konstrukcji dachu szklarni
    listOf(0.06f, 0.13f, 0.21f).forEachIndexed { idx, peakY ->
        val arch = Path().apply {
            moveTo(0f, roofBaseY + idx * h * 0.02f)
            cubicTo(w * 0.24f, h * peakY, w * 0.76f, h * peakY, w, roofBaseY + idx * h * 0.02f)
        }
        drawPath(arch, color = ribColor, style = Stroke(width = 9f - idx * 1.5f, cap = StrokeCap.Round))
        drawPath(arch, color = ribHighlight, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
    }

    // Pionowe i ukośne szprosy szklanych ścian
    listOf(0.16f, 0.33f, 0.50f, 0.67f, 0.84f).forEach { rx ->
        val xTop = w * (0.50f + (rx - 0.50f) * 0.78f)
        drawLine(ribColor, Offset(xTop, h * 0.02f), Offset(w * rx, h * 0.45f), 5.5f)
        drawLine(ribHighlight, Offset(xTop + 2f, h * 0.02f), Offset(w * rx + 2f, h * 0.45f), 1.8f)
    }
    drawLine(ribColor, Offset(0f, h * 0.44f), Offset(w, h * 0.44f), 8f)

    // 3. Ciepłe złote promienie słońca wpadające przez szklany dach
    val rayShimmer = 0.88f + 0.12f * sin(anim * 2f * PI.toFloat())
    val beam1 = Path().apply {
        moveTo(w * 0.18f, 0f)
        lineTo(w * 0.40f, 0f)
        lineTo(w * 0.66f, h * 0.66f)
        lineTo(w * 0.34f, h * 0.66f)
        close()
    }
    val beam2 = Path().apply {
        moveTo(w * 0.54f, 0f)
        lineTo(w * 0.74f, 0f)
        lineTo(w * 0.96f, h * 0.60f)
        lineTo(w * 0.68f, h * 0.60f)
        close()
    }
    drawPath(
        beam1,
        brush = Brush.verticalGradient(listOf(Color(0x40FFF8C8).copy(alpha = 0.25f * rayShimmer), Color(0x00FFF8C8)))
    )
    drawPath(
        beam2,
        brush = Brush.verticalGradient(listOf(Color(0x34FFF8C8).copy(alpha = 0.20f * rayShimmer), Color(0x00FFF8C8)))
    )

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

    // 5. Wiszące terakotowe doniczki z paprociami i pomidorkami lekko kołyszące się na wietrze
    fun drawHangingPot(anchorX: Float, anchorY: Float, cordLen: Float, phase: Float, withTomatoes: Boolean) {
        val swayDeg = sin(anim * 2f * PI.toFloat() + phase) * 3.2f
        val pivot = Offset(anchorX, anchorY)
        rotate(swayDeg, pivot = pivot) {
            val potTopY = anchorY + cordLen
            val potW = w * 0.11f
            val potH = h * 0.044f

            // Linki zawieszenia
            drawLine(Color(0xFF6D4C41), pivot, Offset(anchorX - potW * 0.42f, potTopY), 2.2f)
            drawLine(Color(0xFF6D4C41), pivot, Offset(anchorX + potW * 0.42f, potTopY), 2.2f)

            // Bujne liście paproci / pędów pomidorów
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

            if (withTomatoes) {
                drawCircle(Color(0xFFE53935), w * 0.013f, Offset(anchorX - potW * 0.46f, potTopY + h * 0.025f))
                drawCircle(Color(0xFFE53935), w * 0.012f, Offset(anchorX + potW * 0.44f, potTopY + h * 0.030f))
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
    drawHangingPot(w * 0.19f, h * 0.09f, h * 0.075f, phase = 0f, withTomatoes = true)
    drawHangingPot(w * 0.50f, h * 0.06f, h * 0.070f, phase = 2.1f, withTomatoes = false)
    drawHangingPot(w * 0.81f, h * 0.09f, h * 0.075f, phase = 4.2f, withTomatoes = true)

    // 6. Kwitnące grządki zieleni i drewniane skrzynki targowe po bokach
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

    // 7. Dolny ciepły panel drewniany ze znakami wodnymi marchewek i listków
    drawWarmWoodenLowerPanel(lowerPanelTop = h * 0.72f)
}

private fun DrawScope.drawChristmasWorkshopBackground(anim: Float) {
    val w = size.width
    val h = size.height

    // Ciepła drewniana ściana pracowni
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFF3E2216),
            0.55f to Color(0xFF5D3321),
            1.0f to Color(0xFF471A1A)
        )
    )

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
        val pulse = 0.65f + 0.35f * sin((anim * 6.28f) + i).toFloat()
        val col = bulbColors[i % bulbColors.size]
        drawCircle(col.copy(alpha = 0.28f * pulse), radius = 18f, center = Offset(bx, by))
        drawCircle(col, radius = 6.5f, center = Offset(bx, by))
    }
}

private fun DrawScope.drawCatCafeBackground(anim: Float) {
    val w = size.width
    val h = size.height

    // Ciepłe kremowe barwy kawiarni
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFFFF8F0),
            0.55f to Color(0xFFF3E2D0),
            1.0f to Color(0xFF6D4C41)
        )
    )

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

private fun DrawScope.drawFlowerShopBackground(anim: Float) {
    val w = size.width
    val h = size.height

    // 1. Rozświetlone niebo oranżerii (pastelowy róż, mięta i ciepły krem)
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFFFE6EE),
            0.22f to Color(0xFFE5FFF4),
            0.46f to Color(0xFFFFF8EC),
            0.72f to Color(0xFFECC6A8),
            1.0f to Color(0xFF6B363C)
        )
    )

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
    anim: Float
) {
    val w = size.width
    val h = size.height
    val outline = Color(0xFF4A2511)

    if ("decor_bunting" in activeDecorations) {
        val buntingColors = listOf(Color(0xFFFF80AB), Color(0xFFFFD54F), Color(0xFF80DEEA), Color(0xFFA5D6A7))
        // Lewy narożnik girlandy proporczyków
        val leftRope = Path().apply {
            moveTo(0f, h * 0.13f)
            quadraticTo(w * 0.14f, h * 0.19f, w * 0.28f, h * 0.135f)
        }
        drawPath(leftRope, color = outline, style = Stroke(3.5f, cap = StrokeCap.Round))
        for (i in 0..3) {
            val t = (i + 0.5f) / 4f
            val fx = w * (0.02f + t * 0.24f)
            val fy = h * (0.142f + sin(t * PI.toFloat()) * 0.026f)
            val flag = Path().apply {
                moveTo(fx - w * 0.025f, fy)
                lineTo(fx + w * 0.025f, fy)
                lineTo(fx, fy + h * 0.036f)
                close()
            }
            drawPath(flag, buntingColors[i % buntingColors.size])
            drawPath(flag, outline, style = Stroke(2.2f, join = StrokeJoin.Round))
        }

        // Prawy narożnik girlandy proporczyków + złote serduszko
        val rightRope = Path().apply {
            moveTo(w * 0.72f, h * 0.135f)
            quadraticTo(w * 0.86f, h * 0.19f, w, h * 0.13f)
        }
        drawPath(rightRope, color = outline, style = Stroke(3.5f, cap = StrokeCap.Round))
        for (i in 0..3) {
            val t = (i + 0.5f) / 4f
            val fx = w * (0.74f + t * 0.24f)
            val fy = h * (0.142f + sin(t * PI.toFloat()) * 0.026f)
            val flag = Path().apply {
                moveTo(fx - w * 0.025f, fy)
                lineTo(fx + w * 0.025f, fy)
                lineTo(fx, fy + h * 0.036f)
                close()
            }
            drawPath(flag, buntingColors[(i + 1) % buntingColors.size])
            drawPath(flag, outline, style = Stroke(2.2f, join = StrokeJoin.Round))
        }

        // Złota zawieszka serduszko pod lewym łukiem
        val charmCenter = Offset(w * 0.14f, h * 0.21f)
        drawLine(Color(0xFFD97706), Offset(charmCenter.x, h * 0.165f), charmCenter, 2.5f)
        val charm = Path().apply {
            moveTo(charmCenter.x, charmCenter.y + w * 0.022f)
            cubicTo(charmCenter.x - w * 0.026f, charmCenter.y + w * 0.004f, charmCenter.x - w * 0.024f, charmCenter.y - w * 0.018f, charmCenter.x, charmCenter.y - w * 0.004f)
            cubicTo(charmCenter.x + w * 0.024f, charmCenter.y - w * 0.018f, charmCenter.x + w * 0.026f, charmCenter.y + w * 0.004f, charmCenter.x, charmCenter.y + w * 0.022f)
            close()
        }
        drawPath(charm, Color(0xFFFFD54F))
        drawPath(charm, outline, style = Stroke(2f, join = StrokeJoin.Round))
    }

    if ("decor_lights" in activeDecorations) {
        val bulbPalette = listOf(Color(0xFFFFE082), Color(0xFFFF8A65), Color(0xFFA5D6A7), Color(0xFFFFF59D))
        // Górna girlanda lampek widoczna nad planszą (y = 0.16..0.22)
        val mainCord = Path().apply {
            moveTo(0f, h * 0.165f)
            quadraticTo(w * 0.25f, h * 0.215f, w * 0.50f, h * 0.17f)
            quadraticTo(w * 0.75f, h * 0.215f, w, h * 0.165f)
        }
        drawPath(mainCord, color = Color(0xFF2E5A27), style = Stroke(4f, cap = StrokeCap.Round))
        for (i in 0..10) {
            val t = i / 10f
            val bx = w * t
            val by = h * 0.17f + kotlin.math.abs(sin(t * PI * 2.0)).toFloat() * h * 0.028f
            val pulse = 0.62f + 0.38f * sin(anim * 2f * PI.toFloat() + i * 0.9f)
            val col = bulbPalette[i % bulbPalette.size]
            drawCircle(col.copy(alpha = 0.34f * pulse), radius = w * 0.032f, center = Offset(bx, by))
            drawCircle(col, radius = w * 0.012f, center = Offset(bx, by))
        }

        // Dodatkowe światełka wzdłuż bocznych półek
        listOf(0.05f, 0.11f, 0.17f, 0.83f, 0.89f, 0.95f).forEachIndexed { idx, lx ->
            val ly = h * (0.28f + (idx % 2) * 0.04f)
            val pulse = 0.65f + 0.35f * sin(anim * 2f * PI.toFloat() + idx * 1.3f)
            val col = bulbPalette[(idx + 2) % bulbPalette.size]
            drawCircle(col.copy(alpha = 0.32f * pulse), radius = w * 0.028f, center = Offset(w * lx, ly))
            drawCircle(col, radius = w * 0.010f, center = Offset(w * lx, ly))
        }
    }

    if ("decor_flowers" in activeDecorations) {
        fun drawCounterPlanter(cx: Float, cy: Float) {
            // Łodyżki i listki
            drawCircle(Color(0xFF4CAF50), w * 0.036f, Offset(cx - w * 0.025f, cy - h * 0.028f))
            drawCircle(Color(0xFF388E3C), w * 0.034f, Offset(cx + w * 0.025f, cy - h * 0.026f))
            // Słonecznik + lawenda
            drawCircle(Color(0xFFFFCA28), w * 0.026f, Offset(cx - w * 0.024f, cy - h * 0.042f))
            drawCircle(Color(0xFF5D3212), w * 0.011f, Offset(cx - w * 0.024f, cy - h * 0.042f))
            drawCircle(Color(0xFF9C4DCC), w * 0.018f, Offset(cx + w * 0.024f, cy - h * 0.046f))
            drawCircle(Color(0xFFBA68C8), w * 0.015f, Offset(cx + w * 0.030f, cy - h * 0.035f))
            drawCircle(Color(0xFFFF80AB), w * 0.018f, Offset(cx, cy - h * 0.036f))
            // Drewniana skrzynka donicy
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF8C4C1C))),
                topLeft = Offset(cx - w * 0.06f, cy - h * 0.018f),
                size = Size(w * 0.12f, h * 0.048f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = outline,
                topLeft = Offset(cx - w * 0.06f, cy - h * 0.018f),
                size = Size(w * 0.12f, h * 0.048f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(2.5f)
            )
        }
        drawCounterPlanter(w * 0.08f, h * 0.76f)
        drawCounterPlanter(w * 0.92f, h * 0.76f)
    }

    if ("decor_cat" in activeDecorations) {
        val cx = w * 0.18f
        val cy = h * 0.79f
        val breathe = sin(anim * 2f * PI.toFloat()) * (h * 0.003f)

        // Cień pod kotkiem
        drawOval(Color(0x36000000), Offset(cx - w * 0.085f, cy + h * 0.012f), Size(w * 0.17f, h * 0.03f))
        // Ogon zwinięty
        drawArc(outline, 10f, 150f, false, Offset(cx - w * 0.02f, cy - h * 0.016f), Size(w * 0.105f, h * 0.042f), style = Stroke(8f, cap = StrokeCap.Round))
        drawArc(Color(0xFFE68A3E), 10f, 150f, false, Offset(cx - w * 0.02f, cy - h * 0.016f), Size(w * 0.105f, h * 0.042f), style = Stroke(4.8f, cap = StrokeCap.Round))

        // Ciałko rudej kici z delikatnym oddechem
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFFD08A), Color(0xFFF2923F)), center = Offset(cx, cy - h * 0.01f), radius = w * 0.09f),
            topLeft = Offset(cx - w * 0.075f, cy - h * 0.026f - breathe),
            size = Size(w * 0.135f, h * 0.048f + breathe)
        )
        drawOval(outline, Offset(cx - w * 0.075f, cy - h * 0.026f - breathe), Size(w * 0.135f, h * 0.048f + breathe), style = Stroke(2.5f))

        // Główka z uszkami
        val hx = cx - w * 0.045f
        val hy = cy - h * 0.018f - breathe * 0.4f
        val hr = w * 0.038f
        val e1 = Path().apply { moveTo(hx - hr * 0.75f, hy - hr * 0.3f); lineTo(hx - hr * 0.65f, hy - hr * 1.25f); lineTo(hx - hr * 0.1f, hy - hr * 0.75f); close() }
        val e2 = Path().apply { moveTo(hx + hr * 0.75f, hy - hr * 0.3f); lineTo(hx + hr * 0.65f, hy - hr * 1.25f); lineTo(hx + hr * 0.1f, hy - hr * 0.75f); close() }
        drawPath(e1, Color(0xFFF2923F)); drawPath(e1, outline, style = Stroke(2f, join = StrokeJoin.Round))
        drawPath(e2, Color(0xFFF2923F)); drawPath(e2, outline, style = Stroke(2f, join = StrokeJoin.Round))
        drawCircle(Color(0xFFF49D4B), hr, Offset(hx, hy))
        drawCircle(outline, hr, Offset(hx, hy), style = Stroke(2.4f))
        // Zamknięte oczko
        drawLine(outline, Offset(hx - hr * 0.45f, hy), Offset(hx + hr * 0.15f, hy), 2f, StrokeCap.Round)

        // Małe unoszące się "zZz"
        val floatZ = (anim * h * 0.022f) % (h * 0.022f)
        fun drawMiniZ(zx: Float, zy: Float, sz: Float, alpha: Float) {
            val zPath = Path().apply {
                moveTo(zx, zy)
                lineTo(zx + sz, zy)
                lineTo(zx, zy + sz)
                lineTo(zx + sz, zy + sz)
            }
            drawPath(zPath, color = Color(0xFFFFF8E1).copy(alpha = alpha), style = Stroke(2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawMiniZ(hx - w * 0.01f, hy - h * 0.042f - floatZ * 0.5f, w * 0.016f, 0.85f)
        drawMiniZ(hx + w * 0.015f, hy - h * 0.062f - floatZ, w * 0.021f, 0.65f)
    }

    if ("decor_gramophone" in activeDecorations) {
        val gx = w * 0.83f
        val gy = h * 0.78f

        // Drewniana skrzynka pozytywki na ladzie
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF7D4016))),
            topLeft = Offset(gx - w * 0.065f, gy),
            size = Size(w * 0.13f, h * 0.042f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(outline, Offset(gx - w * 0.065f, gy), Size(w * 0.13f, h * 0.042f), CornerRadius(6f, 6f), style = Stroke(2.5f))

        // Złota mosiężna tuba gramofonu
        val horn = Path().apply {
            moveTo(gx + w * 0.02f, gy)
            quadraticTo(gx + w * 0.03f, gy - h * 0.035f, gx - w * 0.005f, gy - h * 0.044f)
            lineTo(gx - w * 0.06f, gy - h * 0.066f)
            lineTo(gx - w * 0.065f, gy - h * 0.022f)
            lineTo(gx - w * 0.005f, gy - h * 0.032f)
            quadraticTo(gx + w * 0.012f, gy - h * 0.025f, gx + w * 0.005f, gy)
            close()
        }
        drawPath(horn, brush = Brush.linearGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309)), start = Offset(gx - w * 0.06f, gy - h * 0.06f), end = Offset(gx + w * 0.02f, gy)))
        drawPath(horn, color = outline, style = Stroke(2.2f, join = StrokeJoin.Round))

        // Unoszące się złote nutki muzyczne
        val noteLift1 = (anim * h * 0.04f)
        val noteLift2 = (((anim + 0.5f) % 1f) * h * 0.04f)
        fun drawNote(nx: Float, ny: Float, alpha: Float) {
            val col = Color(0xFFFFE082).copy(alpha = alpha)
            drawCircle(col, w * 0.010f, Offset(nx, ny))
            drawLine(col, Offset(nx + w * 0.008f, ny), Offset(nx + w * 0.008f, ny - h * 0.025f), 2.4f, StrokeCap.Round)
            drawLine(col, Offset(nx + w * 0.008f, ny - h * 0.025f), Offset(nx + w * 0.022f, ny - h * 0.020f), 2.4f, StrokeCap.Round)
        }
        drawNote(gx - w * 0.045f, gy - h * 0.075f - noteLift1, (1f - anim).coerceIn(0.2f, 1f))
        drawNote(gx + w * 0.010f, gy - h * 0.065f - noteLift2, (1f - ((anim + 0.5f) % 1f)).coerceIn(0.2f, 1f))
    }
}
