package com.example.warzywniak.ui.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val GlossyOutline = Color(0xFF4A2511)
private val GlossySpecular = Color(0xCCFFFFFF)
private val GlossySoftSpecular = Color(0x77FFFFFF)

private fun DrawScope.artStrokeWidth(): Float = (size.minDimension * 0.036f).coerceAtLeast(1.4f)

@Composable
fun ObstacleIllustration(
    obstacleName: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        when (obstacleName) {
            "CRACKED_CRATE" -> drawCrackedCrate()
            "FROZEN_ICE" -> drawFrozenIceOverlay()
            "WEEDS" -> drawWeedsObstacle()
            "STONE_BOULDER" -> drawStoneBoulder(isCracked = false)
            "STONE_CRACKED" -> drawStoneBoulder(isCracked = true)
            "CATERPILLAR" -> drawCaterpillarOverlay()
            else -> drawCrackedCrate()
        }
    }
}

@Composable
fun BoosterIconIllustration(
    boosterKey: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        when (boosterKey) {
            "SHOVEL" -> drawShovelBooster()
            "WATERING_CAN" -> drawWateringCanBooster()
            "FERTILIZER" -> drawFertilizerBooster()
            else -> drawShovelBooster()
        }
    }
}

@Composable
fun GemIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = artStrokeWidth()

        // Miękki cień
        drawOval(
            color = Color(0x282A1438),
            topLeft = Offset(w * 0.22f, h * 0.80f),
            size = Size(w * 0.56f, h * 0.12f)
        )

        // Subtelna fioletowo-błękitna poświata
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5580DEEA), Color(0x229575CD), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.48f),
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.50f, h * 0.48f)
        )

        val topLeft = Offset(w * 0.25f, h * 0.17f)
        val topRight = Offset(w * 0.75f, h * 0.17f)
        val midLeft = Offset(w * 0.10f, h * 0.40f)
        val midRight = Offset(w * 0.90f, h * 0.40f)
        val innerLeft = Offset(w * 0.34f, h * 0.40f)
        val innerRight = Offset(w * 0.66f, h * 0.40f)
        val bottomTip = Offset(w * 0.50f, h * 0.85f)

        // Główna tabela górna (lód + błękit)
        val crownTable = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(topRight.x, topRight.y)
            lineTo(innerRight.x, innerRight.y)
            lineTo(innerLeft.x, innerLeft.y)
            close()
        }
        drawPath(
            crownTable,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF0FDFF), Color(0xFF9BE7FF), Color(0xFFB39DDB)),
                start = topLeft,
                end = innerRight
            )
        )

        // Lewa fasetka korony
        val leftCrown = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(innerLeft.x, innerLeft.y)
            lineTo(midLeft.x, midLeft.y)
            close()
        }
        drawPath(
            leftCrown,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF81D4FA), Color(0xFF29B6F6)),
                start = topLeft,
                end = midLeft
            )
        )

        // Prawa fasetka korony (fioletowo-błękitna)
        val rightCrown = Path().apply {
            moveTo(topRight.x, topRight.y)
            lineTo(midRight.x, midRight.y)
            lineTo(innerRight.x, innerRight.y)
            close()
        }
        drawPath(
            rightCrown,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFB388FF), Color(0xFF5C6BC0)),
                start = topRight,
                end = midRight
            )
        )

        // Dolny lewy klin pawilonu
        val leftPavilion = Path().apply {
            moveTo(midLeft.x, midLeft.y)
            lineTo(innerLeft.x, innerLeft.y)
            lineTo(bottomTip.x, bottomTip.y)
            close()
        }
        drawPath(
            leftPavilion,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF4FC3F7), Color(0xFF0288D1)),
                start = midLeft,
                end = bottomTip
            )
        )

        // Środkowy klin pawilonu
        val centerPavilion = Path().apply {
            moveTo(innerLeft.x, innerLeft.y)
            lineTo(innerRight.x, innerRight.y)
            lineTo(bottomTip.x, bottomTip.y)
            close()
        }
        drawPath(
            centerPavilion,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF4DD0E1), Color(0xFF3949AB), Color(0xFF5E35B1))
            )
        )

        // Prawy klin pawilonu
        val rightPavilion = Path().apply {
            moveTo(innerRight.x, innerRight.y)
            lineTo(midRight.x, midRight.y)
            lineTo(bottomTip.x, bottomTip.y)
            close()
        }
        drawPath(
            rightPavilion,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF7E57C2), Color(0xFF311B92)),
                start = innerRight,
                end = bottomTip
            )
        )

        // Wewnętrzne krawędzie fasetek (jasne krawędzie załamania światła)
        drawLine(Color(0xAAFFFFFF), midLeft, midRight, sw * 0.55f)
        drawLine(Color(0x88E0F7FA), topLeft, innerLeft, sw * 0.5f)
        drawLine(Color(0x77E0F7FA), topRight, innerRight, sw * 0.5f)
        drawLine(Color(0x88B3E5FC), innerLeft, bottomTip, sw * 0.5f)
        drawLine(Color(0x66D1C4E9), innerRight, bottomTip, sw * 0.5f)

        // Zewnętrzny obrys diamentu
        val outerOutline = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(topRight.x, topRight.y)
            lineTo(midRight.x, midRight.y)
            lineTo(bottomTip.x, bottomTip.y)
            lineTo(midLeft.x, midLeft.y)
            close()
        }
        drawPath(outerOutline, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))

        // Błysk specular na koronie i ostra biała gwiazdka
        drawLine(
            color = GlossySpecular,
            start = Offset(w * 0.34f, h * 0.24f),
            end = Offset(w * 0.56f, h * 0.24f),
            strokeWidth = sw * 0.7f,
            cap = StrokeCap.Round
        )
        drawSparkleGlint(Offset(w * 0.27f, h * 0.23f), w * 0.095f, w * 0.025f, Color.White)
    }
}

@Composable
fun EnergyBoltIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = artStrokeWidth()

        // Ciepła złocista poświata
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FFD54F), Color(0x22FF8F00), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.50f),
                radius = w * 0.46f
            ),
            radius = w * 0.46f,
            center = Offset(w * 0.50f, h * 0.50f)
        )

        val bolt = Path().apply {
            moveTo(w * 0.58f, h * 0.10f)
            lineTo(w * 0.24f, h * 0.53f)
            lineTo(w * 0.48f, h * 0.53f)
            lineTo(w * 0.38f, h * 0.90f)
            lineTo(w * 0.77f, h * 0.45f)
            lineTo(w * 0.52f, h * 0.45f)
            close()
        }

        drawPath(
            bolt,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFFF9800), Color(0xFFE65100)),
                start = Offset(w * 0.34f, h * 0.12f),
                end = Offset(w * 0.65f, h * 0.88f)
            )
        )

        // Wewnętrzny błysk wzdłuż lewej krawędzi pioruna
        drawLine(
            color = Color(0xDDFFFFFF),
            start = Offset(w * 0.53f, h * 0.18f),
            end = Offset(w * 0.32f, h * 0.47f),
            strokeWidth = sw * 0.85f,
            cap = StrokeCap.Round
        )
        drawCircle(color = GlossySpecular, radius = w * 0.024f, center = Offset(w * 0.45f, h * 0.71f))
        drawPath(bolt, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))
    }
}

@Composable
fun FortuneWheelIconIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = artStrokeWidth()

        val center = Offset(w * 0.50f, h * 0.54f)
        val outerR = w * 0.39f
        val innerR = outerR * 0.82f

        // Cień pod kołem
        drawOval(
            color = Color(0x2E3B1D0A),
            topLeft = Offset(w * 0.18f, h * 0.84f),
            size = Size(w * 0.64f, h * 0.11f)
        )

        // 8 kolorowych segmentów koła fortuny
        val segmentColors = listOf(
            Color(0xFFFF5252),
            Color(0xFFFFB300),
            Color(0xFF66BB6A),
            Color(0xFF29B6F6),
            Color(0xFFAB47BC),
            Color(0xFFFF7043),
            Color(0xFF26C6DA),
            Color(0xFFEC407A)
        )
        val arcTopLeft = Offset(center.x - innerR, center.y - innerR)
        val arcSize = Size(innerR * 2f, innerR * 2f)

        for (i in 0 until 8) {
            val startDeg = -90f + i * 45f
            drawArc(
                color = segmentColors[i],
                startAngle = startDeg,
                sweepAngle = 45f,
                useCenter = true,
                topLeft = arcTopLeft,
                size = arcSize
            )
        }

        // Linie podziału segmentów
        for (i in 0 until 8) {
            val rad = ((-90f + i * 45f) * PI / 180.0).toFloat()
            drawLine(
                color = GlossyOutline,
                start = center,
                end = Offset(center.x + cos(rad) * innerR, center.y + sin(rad) * innerR),
                strokeWidth = sw * 0.55f
            )
        }

        // Połyskliwy szklany łuk u góry tarczy
        drawArc(
            color = Color(0x44FFFFFF),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - innerR * 0.72f, center.y - innerR * 0.72f),
            size = Size(innerR * 1.44f, innerR * 1.44f),
            style = Stroke(sw * 1.4f, cap = StrokeCap.Round)
        )

        // Złota obręcz koła
        val rimWidth = outerR - innerR
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309)),
                start = Offset(center.x - outerR, center.y - outerR),
                end = Offset(center.x + outerR, center.y + outerR)
            ),
            radius = (outerR + innerR) * 0.5f,
            center = center,
            style = Stroke(width = rimWidth)
        )
        drawCircle(GlossyOutline, radius = outerR, center = center, style = Stroke(sw * 0.9f))
        drawCircle(GlossyOutline, radius = innerR, center = center, style = Stroke(sw * 0.7f))

        // Białe lampki/kropki na złotej obręczy
        val dotOrbit = (outerR + innerR) * 0.5f
        for (i in 0 until 8) {
            val rad = ((i * 45f + 22.5f) * PI / 180.0).toFloat()
            drawCircle(
                color = Color(0xFFFFFDE7),
                radius = rimWidth * 0.28f,
                center = Offset(center.x + cos(rad) * dotOrbit, center.y + sin(rad) * dotOrbit)
            )
        }

        // Środkowa piasta z gwiazdką
        val hubR = w * 0.13f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFCA28), Color(0xFFD97706)),
                center = Offset(center.x - hubR * 0.25f, center.y - hubR * 0.25f),
                radius = hubR * 1.3f
            ),
            radius = hubR,
            center = center
        )
        drawCircle(GlossyOutline, radius = hubR, center = center, style = Stroke(sw * 0.8f))
        drawFivePointStar(
            center = center,
            outerRadius = hubR * 0.65f,
            innerRadius = hubR * 0.28f,
            fillColor = Color.White,
            strokeColor = GlossyOutline,
            strokeWidth = sw * 0.35f
        )

        // Czerwono-złoty wskaźnik u góry na godzinie 12
        val pointer = Path().apply {
            moveTo(w * 0.42f, h * 0.08f)
            lineTo(w * 0.58f, h * 0.08f)
            lineTo(w * 0.50f, h * 0.22f)
            close()
        }
        drawPath(
            pointer,
            brush = Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFE53935), Color(0xFFB71C1C)))
        )
        drawPath(pointer, color = GlossyOutline, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
    }
}

@Composable
fun ChestIconIllustration(
    isOpenReady: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = artStrokeWidth()

        // Miękki cień
        drawOval(
            color = Color(0x323B1D0A),
            topLeft = Offset(w * 0.14f, h * 0.78f),
            size = Size(w * 0.72f, h * 0.15f)
        )

        if (isOpenReady) {
            // Jasne złote promienie i poświata wydobywająca się ze skrzyni
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xAAFFF59D), Color(0x44FFB300), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.44f),
                    radius = w * 0.50f
                ),
                radius = w * 0.50f,
                center = Offset(w * 0.50f, h * 0.44f)
            )
            val rayAngles = listOf(-32f, -12f, 10f, 30f)
            rayAngles.forEach { deg ->
                rotate(deg, pivot = Offset(w * 0.50f, h * 0.50f)) {
                    val ray = Path().apply {
                        moveTo(w * 0.46f, h * 0.48f)
                        lineTo(w * 0.40f, h * 0.06f)
                        lineTo(w * 0.60f, h * 0.06f)
                        lineTo(w * 0.54f, h * 0.48f)
                        close()
                    }
                    drawPath(
                        ray,
                        brush = Brush.verticalGradient(listOf(Color(0x00FFF59D), Color(0x88FFF59D)))
                    )
                }
            }
        }

        // Dolna drewniana podstawa skrzyni
        val bodyLeft = w * 0.16f
        val bodyRight = w * 0.84f
        val bodyTop = h * 0.48f
        val bodyBottom = h * 0.84f
        val bodyRect = Path().apply {
            moveTo(bodyLeft, bodyTop)
            lineTo(bodyRight, bodyTop)
            lineTo(w * 0.81f, bodyBottom)
            quadraticTo(w * 0.50f, h * 0.88f, w * 0.19f, bodyBottom)
            close()
        }
        drawPath(
            bodyRect,
            brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF9E5520), Color(0xFF69330E)))
        )
        // Linie desek korpusu
        drawLine(Color(0xFF5A2A0B), Offset(w * 0.18f, h * 0.62f), Offset(w * 0.82f, h * 0.62f), sw * 0.6f)
        drawLine(Color(0xFF5A2A0B), Offset(w * 0.19f, h * 0.74f), Offset(w * 0.81f, h * 0.74f), sw * 0.6f)

        // Złote okucia pionowe na korpusie
        listOf(w * 0.25f, w * 0.69f).forEach { strapX ->
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309))),
                topLeft = Offset(strapX, bodyTop),
                size = Size(w * 0.06f, bodyBottom - bodyTop)
            )
            drawRect(
                color = GlossyOutline,
                topLeft = Offset(strapX, bodyTop),
                size = Size(w * 0.06f, bodyBottom - bodyTop),
                style = Stroke(sw * 0.6f)
            )
        }
        drawPath(bodyRect, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))

        // Gdy gotowa do otwarcia: szczelina ze złotym światłem pod lekko uniesionym wiekiem
        val lidOffsetY = if (isOpenReady) -h * 0.07f else 0f
        if (isOpenReady) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFD54F), Color(0xFFFF8F00))),
                topLeft = Offset(w * 0.18f, bodyTop - h * 0.07f),
                size = Size(w * 0.64f, h * 0.09f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }

        // Kopulaste drewniane wieko skrzyni
        val lidTopY = h * 0.24f + lidOffsetY
        val lidSeamY = h * 0.50f + lidOffsetY
        val lid = Path().apply {
            moveTo(w * 0.14f, lidSeamY)
            cubicTo(w * 0.14f, lidTopY, w * 0.86f, lidTopY, w * 0.86f, lidSeamY)
            close()
        }
        drawPath(
            lid,
            brush = Brush.verticalGradient(listOf(Color(0xFFF3B469), Color(0xFFC47330), Color(0xFF8C4818)))
        )

        // Złote pasy na wieku
        listOf(w * 0.25f, w * 0.69f).forEach { strapX ->
            val strap = Path().apply {
                moveTo(strapX, lidSeamY)
                quadraticTo(strapX + w * 0.03f, lidTopY + h * 0.04f, strapX + w * 0.06f, lidSeamY)
                close()
            }
            drawPath(
                strap,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309)))
            )
            drawPath(strap, color = GlossyOutline, style = Stroke(sw * 0.6f, join = StrokeJoin.Round))
        }

        // Błyszcząca złota listwa krawędzi wieka
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF9C4), Color(0xFFFFCA28), Color(0xFFD97706))),
            topLeft = Offset(w * 0.13f, lidSeamY - h * 0.045f),
            size = Size(w * 0.74f, h * 0.07f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = GlossyOutline,
            topLeft = Offset(w * 0.13f, lidSeamY - h * 0.045f),
            size = Size(w * 0.74f, h * 0.07f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(sw * 0.75f)
        )
        drawPath(lid, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))

        // Połysk na wieku
        drawLine(
            color = GlossySpecular,
            start = Offset(w * 0.34f, lidTopY + h * 0.09f),
            end = Offset(w * 0.56f, lidTopY + h * 0.08f),
            strokeWidth = sw * 0.9f,
            cap = StrokeCap.Round
        )

        // Centralna złota klamra / zamek skrzyni
        val lockCenter = Offset(w * 0.50f, bodyTop + h * 0.04f)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF9C4), Color(0xFFFFCA28), Color(0xFFB45309))),
            topLeft = Offset(lockCenter.x - w * 0.085f, lockCenter.y - h * 0.075f),
            size = Size(w * 0.17f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = GlossyOutline,
            topLeft = Offset(lockCenter.x - w * 0.085f, lockCenter.y - h * 0.075f),
            size = Size(w * 0.17f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = Stroke(sw * 0.8f)
        )
        drawCircle(GlossyOutline, radius = w * 0.024f, center = Offset(lockCenter.x, lockCenter.y - h * 0.01f))
        drawLine(
            GlossyOutline,
            Offset(lockCenter.x, lockCenter.y - h * 0.01f),
            Offset(lockCenter.x, lockCenter.y + h * 0.04f),
            sw * 0.8f,
            StrokeCap.Round
        )

        if (isOpenReady) {
            drawSparkleGlint(Offset(w * 0.20f, h * 0.18f), w * 0.08f, w * 0.022f, Color(0xFFFFFDE7))
            drawSparkleGlint(Offset(w * 0.82f, h * 0.20f), w * 0.07f, w * 0.020f, Color(0xFFFFFDE7))
        }
    }
}

// ============================================================================
// PRZESZKODY (OBSTACLES)
// ============================================================================

private fun DrawScope.drawCrackedCrate() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    // Cień pod skrzynką
    drawOval(
        color = Color(0x303B1D0A),
        topLeft = Offset(w * 0.12f, h * 0.82f),
        size = Size(w * 0.76f, h * 0.12f)
    )

    val left = w * 0.13f
    val top = h * 0.14f
    val boxSize = w * 0.74f
    val r = CornerRadius(w * 0.08f, w * 0.08f)

    // Wypełnienie deskami skrzyni
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE7AC68), Color(0xFFC47A36), Color(0xFF8B4B1A))),
        topLeft = Offset(left, top),
        size = Size(boxSize, boxSize),
        cornerRadius = r
    )

    // Poziome deski wewnętrzne
    listOf(0.38f, 0.62f).forEach { py ->
        drawLine(Color(0xFF6B3710), Offset(left + w * 0.08f, h * py), Offset(left + boxSize - w * 0.08f, h * py), sw * 0.75f)
        drawLine(Color(0x66FFE4BA), Offset(left + w * 0.08f, h * (py + 0.02f)), Offset(left + boxSize - w * 0.08f, h * (py + 0.02f)), sw * 0.45f)
    }

    // Ukośna belka wzmacniająca skrzyni
    val brace = Path().apply {
        moveTo(left + w * 0.10f, top + boxSize - w * 0.16f)
        lineTo(left + boxSize - w * 0.16f, top + w * 0.10f)
        lineTo(left + boxSize - w * 0.09f, top + w * 0.17f)
        lineTo(left + w * 0.17f, top + boxSize - w * 0.09f)
        close()
    }
    drawPath(brace, brush = Brush.verticalGradient(listOf(Color(0xFFF3BF7D), Color(0xFFB56B27))))
    drawPath(brace, color = GlossyOutline, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))

    // Gruba drewniana rama skrzyni
    val frameStroke = w * 0.10f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF7C988), Color(0xFFD28334), Color(0xFF945019))),
        topLeft = Offset(left + frameStroke * 0.5f, top + frameStroke * 0.5f),
        size = Size(boxSize - frameStroke, boxSize - frameStroke),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        style = Stroke(width = frameStroke)
    )
    drawRoundRect(
        color = GlossyOutline,
        topLeft = Offset(left, top),
        size = Size(boxSize, boxSize),
        cornerRadius = r,
        style = Stroke(sw)
    )
    drawRoundRect(
        color = GlossyOutline,
        topLeft = Offset(left + frameStroke, top + frameStroke),
        size = Size(boxSize - frameStroke * 2f, boxSize - frameStroke * 2f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        style = Stroke(sw * 0.7f)
    )

    // Metalowe gwoździe w 4 narożnikach ramy
    val nailOffset = frameStroke * 0.5f
    listOf(
        Offset(left + nailOffset, top + nailOffset),
        Offset(left + boxSize - nailOffset, top + nailOffset),
        Offset(left + nailOffset, top + boxSize - nailOffset),
        Offset(left + boxSize - nailOffset, top + boxSize - nailOffset)
    ).forEach { pos ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFB0BEC5), Color(0xFF455A64)),
                center = Offset(pos.x - w * 0.01f, pos.y - w * 0.01f),
                radius = w * 0.04f
            ),
            radius = w * 0.032f,
            center = pos
        )
        drawCircle(GlossyOutline, radius = w * 0.032f, center = pos, style = Stroke(sw * 0.45f))
    }

    // Wyraźne ukośne pęknięcia desek
    val crack1 = Path().apply {
        moveTo(w * 0.28f, h * 0.25f)
        lineTo(w * 0.44f, h * 0.41f)
        lineTo(w * 0.39f, h * 0.52f)
        lineTo(w * 0.56f, h * 0.67f)
    }
    val crack2 = Path().apply {
        moveTo(w * 0.44f, h * 0.41f)
        lineTo(w * 0.58f, h * 0.36f)
        lineTo(w * 0.69f, h * 0.47f)
    }
    drawPath(crack1, color = Color(0xAAFFE0B2), style = Stroke(sw * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(crack1, color = Color(0xFF3A1B0B), style = Stroke(sw * 0.78f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(crack2, color = Color(0xAAFFE0B2), style = Stroke(sw * 0.95f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(crack2, color = Color(0xFF3A1B0B), style = Stroke(sw * 0.65f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Połysk na górnej krawędzi skrzyni
    drawLine(
        color = GlossySoftSpecular,
        start = Offset(w * 0.23f, h * 0.18f),
        end = Offset(w * 0.54f, h * 0.18f),
        strokeWidth = sw * 0.7f,
        cap = StrokeCap.Round
    )

    // Mała plakietka z młoteczkiem (wskaźnik rozbicia / narzędzia) w dolnym prawym rogu
    val badgeCenter = Offset(w * 0.76f, h * 0.76f)
    val badgeR = w * 0.145f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFE65100)),
            center = Offset(badgeCenter.x - badgeR * 0.25f, badgeCenter.y - badgeR * 0.25f),
            radius = badgeR * 1.3f
        ),
        radius = badgeR,
        center = badgeCenter
    )
    drawCircle(GlossyOutline, radius = badgeR, center = badgeCenter, style = Stroke(sw * 0.75f))
    // Mini młotek w plakietce
    rotate(-35f, pivot = badgeCenter) {
        drawRoundRect(
            color = Color(0xFF6D3B16),
            topLeft = Offset(badgeCenter.x - badgeR * 0.12f, badgeCenter.y - badgeR * 0.10f),
            size = Size(badgeR * 0.24f, badgeR * 0.66f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color(0xFFECEFF1),
            topLeft = Offset(badgeCenter.x - badgeR * 0.44f, badgeCenter.y - badgeR * 0.42f),
            size = Size(badgeR * 0.88f, badgeR * 0.34f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = GlossyOutline,
            topLeft = Offset(badgeCenter.x - badgeR * 0.44f, badgeCenter.y - badgeR * 0.42f),
            size = Size(badgeR * 0.88f, badgeR * 0.34f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(sw * 0.4f)
        )
    }
}

private fun DrawScope.drawFrozenIceOverlay() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    val inset = w * 0.055f
    val iceSize = Size(w - inset * 2f, h - inset * 2f)
    val cr = CornerRadius(w * 0.16f, w * 0.16f)

    // Półprzezroczysta lodowa glazura — warzywo pod spodem pozostaje wyraźnie widoczne!
    drawRoundRect(
        color = Color(0x66B3E5FC),
        topLeft = Offset(inset, inset),
        size = iceSize,
        cornerRadius = cr
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0x55FFFFFF), Color(0x18B3E5FC), Color(0x444FC3F7)),
            start = Offset(inset, inset),
            end = Offset(w - inset, h - inset)
        ),
        topLeft = Offset(inset, inset),
        size = iceSize,
        cornerRadius = cr
    )

    // Delikatne wewnętrzne fasetki kryształu lodu
    val bevelTopLeft = Path().apply {
        moveTo(inset + w * 0.04f, h * 0.34f)
        lineTo(inset + w * 0.04f, inset + w * 0.04f)
        lineTo(w * 0.42f, inset + w * 0.04f)
        lineTo(w * 0.20f, h * 0.22f)
        close()
    }
    drawPath(bevelTopLeft, color = Color(0x38FFFFFF))

    // Ukośne lśniące pasy białego połysku lodu
    val streak1 = Path().apply {
        moveTo(w * 0.16f, h * 0.48f)
        lineTo(w * 0.48f, h * 0.15f)
        lineTo(w * 0.60f, h * 0.15f)
        lineTo(w * 0.21f, h * 0.56f)
        close()
    }
    val streak2 = Path().apply {
        moveTo(w * 0.48f, h * 0.83f)
        lineTo(w * 0.84f, h * 0.44f)
        lineTo(w * 0.87f, h * 0.53f)
        lineTo(w * 0.57f, h * 0.85f)
        close()
    }
    drawPath(streak1, color = Color(0x88FFFFFF))
    drawPath(streak2, color = Color(0x55FFFFFF))

    // Kryształowa ramka lodu
    drawRoundRect(
        color = Color(0xCCE1F5FE),
        topLeft = Offset(inset, inset),
        size = iceSize,
        cornerRadius = cr,
        style = Stroke(width = sw * 1.25f)
    )
    drawRoundRect(
        color = Color(0x884FC3F7),
        topLeft = Offset(inset + sw * 0.5f, inset + sw * 0.5f),
        size = Size(iceSize.width - sw, iceSize.height - sw),
        cornerRadius = cr,
        style = Stroke(width = sw * 0.5f)
    )

    // Drobne błyski śnieżynek/kryształków w narożnikach
    drawSnowflakeGlint(Offset(w * 0.24f, h * 0.24f), w * 0.075f, sw * 0.52f)
    drawSnowflakeGlint(Offset(w * 0.77f, h * 0.75f), w * 0.06f, sw * 0.45f)
    drawSparkleGlint(Offset(w * 0.76f, h * 0.22f), w * 0.065f, w * 0.018f, Color.White)
}

private fun DrawScope.drawWeedsObstacle() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    // Ciemnozielone splątane pnącza w tle
    val backVine = Path().apply {
        moveTo(w * 0.10f, h * 0.74f)
        cubicTo(w * 0.26f, h * 0.34f, w * 0.62f, h * 0.68f, w * 0.88f, h * 0.22f)
    }
    drawPath(backVine, color = GlossyOutline, style = Stroke(sw * 2.5f, cap = StrokeCap.Round))
    drawPath(backVine, color = Color(0xFF1B5E20), style = Stroke(sw * 1.65f, cap = StrokeCap.Round))

    // Bujne dzikie liście wokół pnączy
    fun drawWildLeaf(cx: Float, cy: Float, angleDeg: Float, scale: Float, bright: Boolean) {
        rotate(angleDeg, pivot = Offset(cx, cy)) {
            val lw = w * 0.22f * scale
            val lh = h * 0.13f * scale
            val leaf = Path().apply {
                moveTo(cx - lw, cy)
                cubicTo(cx - lw * 0.4f, cy - lh, cx + lw * 0.5f, cy - lh * 0.8f, cx + lw, cy)
                cubicTo(cx + lw * 0.5f, cy + lh * 0.8f, cx - lw * 0.4f, cy + lh, cx - lw, cy)
                close()
            }
            val colors = if (bright) {
                listOf(Color(0xFFC5F266), Color(0xFF4CAF50), Color(0xFF1B5E20))
            } else {
                listOf(Color(0xFF81C784), Color(0xFF2E7D32), Color(0xFF144D18))
            }
            drawPath(
                leaf,
                brush = Brush.radialGradient(colors, center = Offset(cx - lw * 0.2f, cy - lh * 0.2f), radius = lw * 1.4f)
            )
            drawLine(Color(0x99E6FF99), Offset(cx - lw * 0.65f, cy), Offset(cx + lw * 0.65f, cy), sw * 0.45f, StrokeCap.Round)
            drawPath(leaf, color = GlossyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
        }
    }

    drawWildLeaf(w * 0.26f, h * 0.28f, -35f, 1.05f, bright = false)
    drawWildLeaf(w * 0.74f, h * 0.74f, 145f, 1.05f, bright = false)
    drawWildLeaf(w * 0.74f, h * 0.28f, 32f, 0.95f, bright = true)
    drawWildLeaf(w * 0.24f, h * 0.72f, -140f, 0.95f, bright = true)

    // Główna krzyżująca się winorośl z kolcami (przód)
    val mainVine1 = Path().apply {
        moveTo(w * 0.12f, h * 0.20f)
        cubicTo(w * 0.34f, h * 0.56f, w * 0.66f, h * 0.44f, w * 0.88f, h * 0.82f)
    }
    val mainVine2 = Path().apply {
        moveTo(w * 0.14f, h * 0.84f)
        cubicTo(w * 0.42f, h * 0.56f, w * 0.56f, h * 0.26f, w * 0.86f, h * 0.34f)
    }

    listOf(mainVine1, mainVine2).forEach { vine ->
        drawPath(vine, color = GlossyOutline, style = Stroke(sw * 2.4f, cap = StrokeCap.Round))
        drawPath(
            vine,
            brush = Brush.linearGradient(listOf(Color(0xFFAEEA00), Color(0xFF43A047), Color(0xFF1B5E20))),
            style = Stroke(sw * 1.55f, cap = StrokeCap.Round)
        )
    }

    // Ostre kolce wzdłuż pnączy
    fun drawThorn(tip: Offset, base1: Offset, base2: Offset) {
        val thorn = Path().apply {
            moveTo(base1.x, base1.y)
            lineTo(tip.x, tip.y)
            lineTo(base2.x, base2.y)
            close()
        }
        drawPath(thorn, color = Color(0xFF33691E))
        drawPath(thorn, color = GlossyOutline, style = Stroke(sw * 0.45f, join = StrokeJoin.Round))
    }
    drawThorn(Offset(w * 0.33f, h * 0.27f), Offset(w * 0.27f, h * 0.36f), Offset(w * 0.34f, h * 0.40f))
    drawThorn(Offset(w * 0.65f, h * 0.68f), Offset(w * 0.61f, h * 0.58f), Offset(w * 0.69f, h * 0.60f))
    drawThorn(Offset(w * 0.45f, h * 0.66f), Offset(w * 0.42f, h * 0.56f), Offset(w * 0.49f, h * 0.57f))
    drawThorn(Offset(w * 0.64f, h * 0.24f), Offset(w * 0.58f, h * 0.31f), Offset(w * 0.65f, h * 0.33f))

    // Środkowe lśniące liście zamykające splot
    drawWildLeaf(w * 0.48f, h * 0.48f, -18f, 1.0f, bright = true)
    drawWildLeaf(w * 0.56f, h * 0.56f, 40f, 0.85f, bright = true)
    drawCircle(color = GlossySpecular, radius = w * 0.025f, center = Offset(w * 0.44f, h * 0.45f))
}

private fun DrawScope.drawStoneBoulder(isCracked: Boolean) {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    // Cień pod głazem
    drawOval(
        color = Color(0x363B1D0A),
        topLeft = Offset(w * 0.11f, h * 0.78f),
        size = Size(w * 0.78f, h * 0.14f)
    )

    // Główna zaokrąglona bryła głazu 3D
    val boulder = Path().apply {
        moveTo(w * 0.14f, h * 0.64f)
        cubicTo(w * 0.10f, h * 0.36f, w * 0.24f, h * 0.18f, w * 0.48f, h * 0.16f)
        cubicTo(w * 0.72f, h * 0.15f, w * 0.88f, h * 0.32f, w * 0.87f, h * 0.62f)
        cubicTo(w * 0.86f, h * 0.80f, w * 0.70f, h * 0.86f, w * 0.49f, h * 0.85f)
        cubicTo(w * 0.28f, h * 0.85f, w * 0.16f, h * 0.78f, w * 0.14f, h * 0.64f)
        close()
    }
    drawPath(
        boulder,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFD7CCC8), Color(0xFF9E948C), Color(0xFF6D635B), Color(0xFF453D37)),
            center = Offset(w * 0.35f, h * 0.33f),
            radius = w * 0.62f
        )
    )

    // Delikatne fasetki skalne
    val lowerFacet = Path().apply {
        moveTo(w * 0.24f, h * 0.78f)
        lineTo(w * 0.52f, h * 0.65f)
        lineTo(w * 0.84f, h * 0.68f)
        cubicTo(w * 0.76f, h * 0.83f, w * 0.42f, h * 0.86f, w * 0.24f, h * 0.78f)
        close()
    }
    drawPath(lowerFacet, color = Color(0x332A221E))

    // Zielona kępka mchu na górnym ramieniu kamienia
    val moss = Path().apply {
        moveTo(w * 0.18f, h * 0.39f)
        cubicTo(w * 0.18f, h * 0.25f, w * 0.30f, h * 0.22f, w * 0.35f, h * 0.27f)
        cubicTo(w * 0.39f, h * 0.20f, w * 0.50f, h * 0.21f, w * 0.49f, h * 0.30f)
        cubicTo(w * 0.42f, h * 0.37f, w * 0.26f, h * 0.41f, w * 0.18f, h * 0.39f)
        close()
    }
    drawPath(
        moss,
        brush = Brush.verticalGradient(listOf(Color(0xFFAEEA00), Color(0xFF558B2F), Color(0xFF2E5C18)))
    )
    drawPath(moss, color = GlossyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))

    if (isCracked) {
        // Świecące złoto-bursztynowe pęknięcia (zostało 1 uderzenie!)
        val fissureMain = Path().apply {
            moveTo(w * 0.55f, h * 0.18f)
            lineTo(w * 0.48f, h * 0.37f)
            lineTo(w * 0.56f, h * 0.50f)
            lineTo(w * 0.44f, h * 0.66f)
            lineTo(w * 0.48f, h * 0.83f)
        }
        val fissureLeft = Path().apply {
            moveTo(w * 0.48f, h * 0.37f)
            lineTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.23f, h * 0.58f)
        }
        val fissureRight = Path().apply {
            moveTo(w * 0.56f, h * 0.50f)
            lineTo(w * 0.72f, h * 0.56f)
            lineTo(w * 0.80f, h * 0.66f)
        }
        listOf(fissureMain, fissureLeft, fissureRight).forEach { f ->
            drawPath(f, color = Color(0x66FFB300), style = Stroke(sw * 3.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(f, color = Color(0xFFFF8F00), style = Stroke(sw * 1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(f, color = Color(0xFFFFF59D), style = Stroke(sw * 0.75f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawCircle(Color(0xFFFFF9C4), radius = w * 0.028f, center = Offset(w * 0.53f, h * 0.48f))
    }

    drawPath(boulder, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Połysk na górnej prawej części głazu
    rotate(16f, pivot = Offset(w * 0.62f, h * 0.28f)) {
        drawOval(
            color = GlossySpecular,
            topLeft = Offset(w * 0.54f, h * 0.24f),
            size = Size(w * 0.16f, h * 0.075f)
        )
    }
    drawCircle(color = GlossySoftSpecular, radius = w * 0.022f, center = Offset(w * 0.73f, h * 0.36f))
}

private fun DrawScope.drawCaterpillarOverlay() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth() * 0.82f

    // Dyskretny cień tylko pod gąsienicą w dolnym/prawym rogu kafelka
    drawOval(
        color = Color(0x342B1608),
        topLeft = Offset(w * 0.33f, h * 0.79f),
        size = Size(w * 0.56f, h * 0.13f)
    )

    // Małe nóżki pod segmentami
    listOf(0.42f, 0.52f, 0.62f).forEach { lx ->
        drawCircle(Color(0xFF33691E), radius = w * 0.024f, center = Offset(w * lx, h * 0.84f))
        drawCircle(GlossyOutline, radius = w * 0.024f, center = Offset(w * lx, h * 0.84f), style = Stroke(sw * 0.55f))
    }

    // 4 zaokrąglone limonkowe segmenty ciała układające się łukiem w prawo
    val segments = listOf(
        Triple(Offset(w * 0.38f, h * 0.76f), w * 0.095f, listOf(Color(0xFFE6FF80), Color(0xFF8BC34A), Color(0xFF33691E))),
        Triple(Offset(w * 0.48f, h * 0.71f), w * 0.105f, listOf(Color(0xFFE6FF80), Color(0xFF9CCC65), Color(0xFF33691E))),
        Triple(Offset(w * 0.59f, h * 0.72f), w * 0.110f, listOf(Color(0xFFF0FF99), Color(0xFF9CCC65), Color(0xFF3B7A22))),
        Triple(Offset(w * 0.70f, h * 0.68f), w * 0.115f, listOf(Color(0xFFF0FF99), Color(0xFFAEEA00), Color(0xFF438A26)))
    )
    segments.forEach { (center, r, colors) ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = colors,
                center = Offset(center.x - r * 0.3f, center.y - r * 0.35f),
                radius = r * 1.4f
            ),
            radius = r,
            center = center
        )
        drawCircle(GlossyOutline, radius = r, center = center, style = Stroke(sw))
        drawCircle(GlossySpecular, radius = r * 0.24f, center = Offset(center.x - r * 0.3f, center.y - r * 0.35f))
    }

    // Urocza główka gąsienicy po prawej
    val headCenter = Offset(w * 0.80f, h * 0.59f)
    val headR = w * 0.135f

    // Czułki z żółtymi kuleczkami
    val antL = Path().apply {
        moveTo(headCenter.x - headR * 0.30f, headCenter.y - headR * 0.80f)
        quadraticTo(headCenter.x - headR * 0.55f, headCenter.y - headR * 1.45f, headCenter.x - headR * 0.25f, headCenter.y - headR * 1.45f)
    }
    val antR = Path().apply {
        moveTo(headCenter.x + headR * 0.25f, headCenter.y - headR * 0.80f)
        quadraticTo(headCenter.x + headR * 0.45f, headCenter.y - headR * 1.45f, headCenter.x + headR * 0.72f, headCenter.y - headR * 1.35f)
    }
    drawPath(antL, color = GlossyOutline, style = Stroke(sw * 0.85f, cap = StrokeCap.Round))
    drawPath(antR, color = GlossyOutline, style = Stroke(sw * 0.85f, cap = StrokeCap.Round))
    val tipL = Offset(headCenter.x - headR * 0.25f, headCenter.y - headR * 1.45f)
    val tipR = Offset(headCenter.x + headR * 0.72f, headCenter.y - headR * 1.35f)
    drawCircle(Color(0xFFFFEE58), radius = w * 0.025f, center = tipL)
    drawCircle(GlossyOutline, radius = w * 0.025f, center = tipL, style = Stroke(sw * 0.55f))
    drawCircle(Color(0xFFFFEE58), radius = w * 0.025f, center = tipR)
    drawCircle(GlossyOutline, radius = w * 0.025f, center = tipR, style = Stroke(sw * 0.55f))

    // Kula głowy
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF4FF9C), Color(0xFF9CCC65), Color(0xFF438A26)),
            center = Offset(headCenter.x - headR * 0.28f, headCenter.y - headR * 0.30f),
            radius = headR * 1.4f
        ),
        radius = headR,
        center = headCenter
    )
    drawCircle(GlossyOutline, radius = headR, center = headCenter, style = Stroke(sw))

    // Duże błyszczące oczka
    val eyeL = Offset(headCenter.x - headR * 0.34f, headCenter.y - headR * 0.12f)
    val eyeR = Offset(headCenter.x + headR * 0.34f, headCenter.y - headR * 0.12f)
    val eyeRSize = headR * 0.26f
    listOf(eyeL, eyeR).forEach { ePos ->
        drawCircle(Color(0xFF2B1206), radius = eyeRSize, center = ePos)
        drawCircle(Color.White, radius = eyeRSize * 0.42f, center = Offset(ePos.x - eyeRSize * 0.25f, ePos.y - eyeRSize * 0.28f))
    }

    // Różowe policzki i przyjazny uśmiech
    drawOval(
        color = Color(0xAAFF80AB),
        topLeft = Offset(headCenter.x - headR * 0.68f, headCenter.y + headR * 0.15f),
        size = Size(headR * 0.34f, headR * 0.22f)
    )
    drawOval(
        color = Color(0xAAFF80AB),
        topLeft = Offset(headCenter.x + headR * 0.34f, headCenter.y + headR * 0.15f),
        size = Size(headR * 0.34f, headR * 0.22f)
    )
    drawArc(
        color = GlossyOutline,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(headCenter.x - headR * 0.25f, headCenter.y + headR * 0.08f),
        size = Size(headR * 0.50f, headR * 0.34f),
        style = Stroke(sw * 0.7f, cap = StrokeCap.Round)
    )
}

// ============================================================================
// BOOSTER ICONS
// ============================================================================

private fun DrawScope.drawShovelBooster() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    rotate(36f, pivot = Offset(w * 0.50f, h * 0.50f)) {
        // Ciepła drewniana rączka łopatki
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFD59B), Color(0xFFC67C3B), Color(0xFF7A4217))),
            topLeft = Offset(w * 0.43f, h * 0.55f),
            size = Size(w * 0.14f, h * 0.35f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        drawLine(
            color = GlossySoftSpecular,
            start = Offset(w * 0.47f, h * 0.60f),
            end = Offset(w * 0.47f, h * 0.83f),
            strokeWidth = sw * 0.65f,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = GlossyOutline,
            topLeft = Offset(w * 0.43f, h * 0.55f),
            size = Size(w * 0.14f, h * 0.35f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
            style = Stroke(sw * 0.9f)
        )

        // Złoty pierścień łączący trzonek z ostrzem
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309))),
            topLeft = Offset(w * 0.41f, h * 0.49f),
            size = Size(w * 0.18f, h * 0.085f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = GlossyOutline,
            topLeft = Offset(w * 0.41f, h * 0.49f),
            size = Size(w * 0.18f, h * 0.085f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(sw * 0.8f)
        )

        // Złoto-metalowe ostrze łopatki ogrodniczej
        val blade = Path().apply {
            moveTo(w * 0.50f, h * 0.09f)
            cubicTo(w * 0.68f, h * 0.20f, w * 0.72f, h * 0.39f, w * 0.64f, h * 0.50f)
            lineTo(w * 0.36f, h * 0.50f)
            cubicTo(w * 0.28f, h * 0.39f, w * 0.32f, h * 0.20f, w * 0.50f, h * 0.09f)
            close()
        }
        drawPath(
            blade,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFF59E0B), Color(0xFFB45309)),
                start = Offset(w * 0.34f, h * 0.14f),
                end = Offset(w * 0.66f, h * 0.50f)
            )
        )
        // Żeberko pośrodku ostrza
        drawLine(Color(0x9992400E), Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.48f), sw * 0.7f, StrokeCap.Round)
        drawLine(GlossySpecular, Offset(w * 0.41f, h * 0.21f), Offset(w * 0.38f, h * 0.41f), sw * 0.9f, StrokeCap.Round)
        drawPath(blade, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))
    }

    // Błysk iskierki przy czubku łopatki
    drawSparkleGlint(Offset(w * 0.75f, h * 0.20f), w * 0.09f, w * 0.025f, Color(0xFFFFFDE7))
}

private fun DrawScope.drawWateringCanBooster() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    // Błękitno-zielona poświata
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x55A5D6A7), Color(0x224FC3F7), Color.Transparent),
            center = Offset(w * 0.52f, h * 0.52f),
            radius = w * 0.46f
        ),
        radius = w * 0.46f,
        center = Offset(w * 0.52f, h * 0.52f)
    )

    // Złoty uchwyt konewki (górny i tylny)
    val handle = Path().apply {
        moveTo(w * 0.48f, h * 0.36f)
        cubicTo(w * 0.46f, h * 0.15f, w * 0.88f, h * 0.18f, w * 0.85f, h * 0.54f)
        cubicTo(w * 0.84f, h * 0.68f, w * 0.76f, h * 0.74f, w * 0.69f, h * 0.72f)
    }
    drawPath(handle, color = GlossyOutline, style = Stroke(sw * 2.5f, cap = StrokeCap.Round))
    drawPath(
        handle,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309))),
        style = Stroke(sw * 1.55f, cap = StrokeCap.Round)
    )

    // Długa wylewka po lewej
    val spout = Path().apply {
        moveTo(w * 0.42f, h * 0.64f)
        lineTo(w * 0.17f, h * 0.40f)
        lineTo(w * 0.22f, h * 0.34f)
        lineTo(w * 0.46f, h * 0.52f)
        close()
    }
    drawPath(
        spout,
        brush = Brush.linearGradient(listOf(Color(0xFF9BE75B), Color(0xFF388E3C), Color(0xFF1B5E20)))
    )
    drawPath(spout, color = GlossyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Złote sitko na końcu wylewki
    rotate(-42f, pivot = Offset(w * 0.17f, h * 0.34f)) {
        drawOval(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309))),
            topLeft = Offset(w * 0.11f, h * 0.27f),
            size = Size(w * 0.12f, h * 0.14f)
        )
        drawOval(
            color = GlossyOutline,
            topLeft = Offset(w * 0.11f, h * 0.27f),
            size = Size(w * 0.12f, h * 0.14f),
            style = Stroke(sw * 0.8f)
        )
    }

    // Korpus konewki (zielono-złoty)
    val body = Path().apply {
        moveTo(w * 0.40f, h * 0.37f)
        lineTo(w * 0.74f, h * 0.37f)
        lineTo(w * 0.77f, h * 0.78f)
        quadraticTo(w * 0.57f, h * 0.85f, w * 0.37f, h * 0.78f)
        close()
    }
    drawPath(
        body,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFC5F266), Color(0xFF4CAF50), Color(0xFF1B5E20)),
            center = Offset(w * 0.48f, h * 0.48f),
            radius = w * 0.40f
        )
    )
    drawPath(body, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Złoty pierścień u góry konewki
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300))),
        topLeft = Offset(w * 0.39f, h * 0.33f),
        size = Size(w * 0.36f, h * 0.08f)
    )
    drawOval(GlossyOutline, Offset(w * 0.39f, h * 0.33f), Size(w * 0.36f, h * 0.08f), style = Stroke(sw * 0.85f))

    // Połysk na korpusie
    drawLine(GlossySpecular, Offset(w * 0.45f, h * 0.46f), Offset(w * 0.44f, h * 0.70f), sw * 1.1f, StrokeCap.Round)

    // 3 lśniące niebieskie krople wody
    fun drawDrop(cx: Float, cy: Float, r: Float) {
        val drop = Path().apply {
            moveTo(cx, cy - r * 1.4f)
            cubicTo(cx + r * 1.1f, cy, cx + r, cy + r * 1.1f, cx, cy + r * 1.1f)
            cubicTo(cx - r, cy + r * 1.1f, cx - r * 1.1f, cy, cx, cy - r * 1.4f)
            close()
        }
        drawPath(
            drop,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE1F5FE), Color(0xFF29B6F6), Color(0xFF0277BD)),
                center = Offset(cx - r * 0.25f, cy),
                radius = r * 1.6f
            )
        )
        drawPath(drop, color = GlossyOutline, style = Stroke(sw * 0.65f, join = StrokeJoin.Round))
        drawCircle(Color.White, radius = r * 0.28f, center = Offset(cx - r * 0.25f, cy + r * 0.15f))
    }
    drawDrop(w * 0.12f, h * 0.55f, w * 0.042f)
    drawDrop(w * 0.22f, h * 0.65f, w * 0.038f)
    drawDrop(w * 0.14f, h * 0.77f, w * 0.045f)
}

private fun DrawScope.drawFertilizerBooster() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    // Cień pod woreczkiem
    drawOval(
        color = Color(0x303B1D0A),
        topLeft = Offset(w * 0.20f, h * 0.82f),
        size = Size(w * 0.60f, h * 0.11f)
    )

    // Pofalowana górna szyjka woreczka
    val topRuffle = Path().apply {
        moveTo(w * 0.33f, h * 0.27f)
        lineTo(w * 0.27f, h * 0.15f)
        quadraticTo(w * 0.38f, h * 0.10f, w * 0.50f, h * 0.14f)
        quadraticTo(w * 0.62f, h * 0.10f, w * 0.73f, h * 0.15f)
        lineTo(w * 0.67f, h * 0.27f)
        close()
    }
    drawPath(
        topRuffle,
        brush = Brush.verticalGradient(listOf(Color(0xFFA7EA48), Color(0xFF43A047)))
    )
    drawPath(topRuffle, color = GlossyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Pękaty korpus woreczka nawozu
    val pouch = Path().apply {
        moveTo(w * 0.33f, h * 0.27f)
        lineTo(w * 0.67f, h * 0.27f)
        cubicTo(w * 0.82f, h * 0.44f, w * 0.84f, h * 0.74f, w * 0.72f, h * 0.85f)
        quadraticTo(w * 0.50f, h * 0.90f, w * 0.28f, h * 0.85f)
        cubicTo(w * 0.16f, h * 0.74f, w * 0.18f, h * 0.44f, w * 0.33f, h * 0.27f)
        close()
    }
    drawPath(
        pouch,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFA7F052), Color(0xFF43A047), Color(0xFF1B5E20)),
            center = Offset(w * 0.40f, h * 0.46f),
            radius = w * 0.50f
        )
    )
    drawPath(pouch, color = GlossyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Złota wstążka zaciskająca szyjkę woreczka
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309))),
        topLeft = Offset(w * 0.30f, h * 0.24f),
        size = Size(w * 0.40f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = GlossyOutline,
        topLeft = Offset(w * 0.30f, h * 0.24f),
        size = Size(w * 0.40f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = Stroke(sw * 0.8f)
    )

    // Złota etykieta / medalion na froncie z zielonym kiełkiem
    val medalCenter = Offset(w * 0.50f, h * 0.57f)
    val medalR = w * 0.19f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFD97706)),
            center = Offset(medalCenter.x - medalR * 0.25f, medalCenter.y - medalR * 0.25f),
            radius = medalR * 1.3f
        ),
        radius = medalR,
        center = medalCenter
    )
    drawCircle(GlossyOutline, radius = medalR, center = medalCenter, style = Stroke(sw * 0.8f))

    // Kiełek w centrum etykiety
    drawLine(
        color = Color(0xFF2E7D32),
        start = Offset(medalCenter.x, medalCenter.y + medalR * 0.55f),
        end = Offset(medalCenter.x, medalCenter.y - medalR * 0.15f),
        strokeWidth = sw * 0.8f,
        cap = StrokeCap.Round
    )
    val sproutLeft = Path().apply {
        moveTo(medalCenter.x, medalCenter.y + medalR * 0.05f)
        cubicTo(medalCenter.x - medalR * 0.55f, medalCenter.y - medalR * 0.10f, medalCenter.x - medalR * 0.45f, medalCenter.y - medalR * 0.55f, medalCenter.x, medalCenter.y - medalR * 0.12f)
        close()
    }
    val sproutRight = Path().apply {
        moveTo(medalCenter.x, medalCenter.y + medalR * 0.05f)
        cubicTo(medalCenter.x + medalR * 0.55f, medalCenter.y - medalR * 0.15f, medalCenter.x + medalR * 0.48f, medalCenter.y - medalR * 0.62f, medalCenter.x, medalCenter.y - medalR * 0.14f)
        close()
    }
    drawPath(sproutLeft, color = Color(0xFF7CB342))
    drawPath(sproutRight, color = Color(0xFF558B2F))
    drawPath(sproutLeft, color = GlossyOutline, style = Stroke(sw * 0.45f, join = StrokeJoin.Round))
    drawPath(sproutRight, color = GlossyOutline, style = Stroke(sw * 0.45f, join = StrokeJoin.Round))

    // Połysk na worku + złota gwiazdka w prawym górnym rogu
    drawLine(GlossySpecular, Offset(w * 0.26f, h * 0.44f), Offset(w * 0.25f, h * 0.66f), sw * 0.9f, StrokeCap.Round)
    drawFivePointStar(
        center = Offset(w * 0.74f, h * 0.39f),
        outerRadius = w * 0.095f,
        innerRadius = w * 0.042f,
        fillColor = Color(0xFFFFEA00),
        strokeColor = GlossyOutline,
        strokeWidth = sw * 0.5f
    )
}

// ============================================================================
// CZOSNEK ("veg_garlic")
// ============================================================================

internal fun DrawScope.drawGarlic() {
    val w = size.width
    val h = size.height
    val sw = artStrokeWidth()

    // Delikatne korzonki u podstawy cebulki
    val roots = listOf(-0.08f, -0.03f, 0.02f, 0.07f)
    roots.forEachIndexed { idx, dx ->
        val startX = w * (0.50f + dx * 0.5f)
        val rootPath = Path().apply {
            moveTo(startX, h * 0.83f)
            quadraticTo(w * (0.50f + dx * 1.1f), h * 0.87f, w * (0.50f + dx * 1.35f), h * (0.90f + (idx % 2) * 0.02f))
        }
        drawPath(rootPath, color = Color(0xFFA6866A), style = Stroke(sw * 0.52f, cap = StrokeCap.Round))
    }

    // Suchy czubek łodygi u góry
    val stemTip = Path().apply {
        moveTo(w * 0.45f, h * 0.30f)
        cubicTo(w * 0.46f, h * 0.17f, w * 0.50f, h * 0.11f, w * 0.56f, h * 0.13f)
        cubicTo(w * 0.54f, h * 0.19f, w * 0.54f, h * 0.25f, w * 0.56f, h * 0.30f)
        close()
    }
    drawPath(
        stemTip,
        brush = Brush.verticalGradient(listOf(Color(0xFFD7B7D9), Color(0xFFF3E4CE), Color(0xFFDFC7B0)))
    )
    drawPath(stemTip, color = GlossyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Tylne boczne ząbki czosnku (lewy i prawy)
    val leftBackClove = Path().apply {
        moveTo(w * 0.44f, h * 0.30f)
        cubicTo(w * 0.14f, h * 0.38f, w * 0.11f, h * 0.72f, w * 0.32f, h * 0.83f)
        quadraticTo(w * 0.42f, h * 0.86f, w * 0.47f, h * 0.78f)
        close()
    }
    val rightBackClove = Path().apply {
        moveTo(w * 0.56f, h * 0.30f)
        cubicTo(w * 0.86f, h * 0.38f, w * 0.89f, h * 0.72f, w * 0.68f, h * 0.83f)
        quadraticTo(w * 0.58f, h * 0.86f, w * 0.53f, h * 0.78f)
        close()
    }
    drawPath(
        leftBackClove,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFDF8), Color(0xFFF3E6F7), Color(0xFFC5A3D4)),
            center = Offset(w * 0.25f, h * 0.54f),
            radius = w * 0.36f
        )
    )
    drawPath(
        rightBackClove,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFBF5FC), Color(0xFFE7D3EF), Color(0xFFB38AC5)),
            center = Offset(w * 0.74f, h * 0.54f),
            radius = w * 0.36f
        )
    )
    drawPath(leftBackClove, color = GlossyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
    drawPath(rightBackClove, color = GlossyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Lewy przedni ząbek
    val leftFrontClove = Path().apply {
        moveTo(w * 0.46f, h * 0.29f)
        cubicTo(w * 0.25f, h * 0.42f, w * 0.25f, h * 0.77f, w * 0.41f, h * 0.85f)
        quadraticTo(w * 0.49f, h * 0.84f, w * 0.50f, h * 0.74f)
        close()
    }
    drawPath(
        leftFrontClove,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF9F1E7), Color(0xFFD9BBE6)),
            center = Offset(w * 0.35f, h * 0.50f),
            radius = w * 0.32f
        )
    )
    drawPath(leftFrontClove, color = GlossyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Prawy przedni ząbek
    val rightFrontClove = Path().apply {
        moveTo(w * 0.54f, h * 0.29f)
        cubicTo(w * 0.75f, h * 0.42f, w * 0.75f, h * 0.77f, w * 0.59f, h * 0.85f)
        quadraticTo(w * 0.51f, h * 0.84f, w * 0.50f, h * 0.74f)
        close()
    }
    drawPath(
        rightFrontClove,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFDF9), Color(0xFFF3E7EE), Color(0xFFC49BD6)),
            center = Offset(w * 0.65f, h * 0.52f),
            radius = w * 0.32f
        )
    )
    drawPath(rightFrontClove, color = GlossyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Środkowy pękaty ząbek na przodzie
    val centerClove = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        cubicTo(w * 0.35f, h * 0.44f, w * 0.36f, h * 0.79f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.64f, h * 0.79f, w * 0.65f, h * 0.44f, w * 0.50f, h * 0.28f)
        close()
    }
    drawPath(
        centerClove,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFAF2EA), Color(0xFFE3C9EC)),
            center = Offset(w * 0.45f, h * 0.49f),
            radius = w * 0.34f
        )
    )
    drawPath(centerClove, color = GlossyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Delikatne fioletowe prążki na łupinie czosnku
    val stripeColor = Color(0x669C6BB3)
    drawPath(
        Path().apply {
            moveTo(w * 0.46f, h * 0.35f)
            quadraticTo(w * 0.40f, h * 0.56f, w * 0.45f, h * 0.78f)
        },
        color = stripeColor,
        style = Stroke(sw * 0.42f, cap = StrokeCap.Round)
    )
    drawPath(
        Path().apply {
            moveTo(w * 0.54f, h * 0.35f)
            quadraticTo(w * 0.60f, h * 0.56f, w * 0.55f, h * 0.78f)
        },
        color = stripeColor,
        style = Stroke(sw * 0.42f, cap = StrokeCap.Round)
    )
    drawPath(
        Path().apply {
            moveTo(w * 0.38f, h * 0.36f)
            quadraticTo(w * 0.26f, h * 0.55f, w * 0.34f, h * 0.76f)
        },
        color = stripeColor,
        style = Stroke(sw * 0.40f, cap = StrokeCap.Round)
    )

    // Błyszczące refleksy specular
    rotate(-18f, pivot = Offset(w * 0.42f, h * 0.48f)) {
        drawOval(
            color = GlossySpecular,
            topLeft = Offset(w * 0.36f, h * 0.41f),
            size = Size(w * 0.10f, h * 0.16f)
        )
    }
    drawCircle(color = GlossySpecular, radius = w * 0.022f, center = Offset(w * 0.44f, h * 0.65f))
}

// ============================================================================
// POMOCNICZE KSZTAŁTY
// ============================================================================

private fun DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color,
    strokeColor: Color,
    strokeWidth: Float
) {
    val path = Path()
    val angleStep = (PI / 5.0).toFloat()
    var angle = (-PI / 2.0).toFloat()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep
    }
    path.close()
    drawPath(path, color = fillColor)
    drawPath(path, color = strokeColor, style = Stroke(strokeWidth, join = StrokeJoin.Round))
}

private fun DrawScope.drawSparkleGlint(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    val angleStep = (PI / 4.0).toFloat()
    var angle = (-PI / 2.0).toFloat()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawSnowflakeGlint(
    center: Offset,
    radius: Float,
    strokeWidth: Float
) {
    val col = Color(0xEEFFFFFF)
    for (i in 0 until 3) {
        val deg = i * 60f
        val rad = (deg * PI / 180.0).toFloat()
        val dx = cos(rad) * radius
        val dy = sin(rad) * radius
        drawLine(
            color = col,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
    drawCircle(color = col, radius = strokeWidth * 1.1f, center = center)
}
