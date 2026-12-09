package com.example.warzywniak.ui.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CozyOutline = Color(0xFF4A2511)
private val CozySpecular = Color(0xCCFFFFFF)
private val CozySoftSpecular = Color(0x80FFFFFF)

private fun DrawScope.cozyStroke(): Float = (size.minDimension * 0.036f).coerceAtLeast(1.4f)

// ============================================================================
// POMOCNICZE KSZTAŁTY 2.5D
// ============================================================================

private fun DrawScope.drawCozyStar4(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color? = null,
    brush: Brush? = null,
    strokeColor: Color? = null,
    strokeWidth: Float = 0f
) {
    val path = Path()
    val step = (PI / 4.0).toFloat()
    var angle = (-PI / 2.0).toFloat()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += step
    }
    path.close()
    if (brush != null) drawPath(path, brush = brush) else if (fillColor != null) drawPath(path, color = fillColor)
    if (strokeColor != null && strokeWidth > 0f) {
        drawPath(path, color = strokeColor, style = Stroke(strokeWidth, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawCozyStar5(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color,
    strokeColor: Color? = null,
    strokeWidth: Float = 0f
) {
    val path = Path()
    val step = (PI / 5.0).toFloat()
    var angle = (-PI / 2.0).toFloat()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += step
    }
    path.close()
    drawPath(path, color = fillColor)
    if (strokeColor != null && strokeWidth > 0f) {
        drawPath(path, color = strokeColor, style = Stroke(strokeWidth, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawHeartPath(center: Offset, width: Float, height: Float): Path {
    val topY = center.y - height * 0.25f
    return Path().apply {
        moveTo(center.x, center.y + height * 0.50f)
        cubicTo(
            center.x - width * 0.58f, center.y + height * 0.14f,
            center.x - width * 0.56f, topY - height * 0.36f,
            center.x, topY + height * 0.04f
        )
        cubicTo(
            center.x + width * 0.56f, topY - height * 0.36f,
            center.x + width * 0.58f, center.y + height * 0.14f,
            center.x, center.y + height * 0.50f
        )
        close()
    }
}

private fun DrawScope.drawSimpleLeaf(
    base: Offset,
    tip: Offset,
    bulge: Float,
    lightColor: Color,
    darkColor: Color,
    sw: Float
) {
    val dx = tip.x - base.x
    val dy = tip.y - base.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val midX = (base.x + tip.x) * 0.5f
    val midY = (base.y + tip.y) * 0.5f

    val path = Path().apply {
        moveTo(base.x, base.y)
        quadraticTo(midX + nx * bulge, midY + ny * bulge, tip.x, tip.y)
        quadraticTo(midX - nx * bulge, midY - ny * bulge, base.x, base.y)
        close()
    }
    drawPath(
        path,
        brush = Brush.linearGradient(
            colors = listOf(lightColor, darkColor),
            start = tip,
            end = base
        )
    )
    drawLine(
        color = Color(0x55FFFFFF),
        start = Offset(base.x + dx * 0.18f, base.y + dy * 0.18f),
        end = Offset(base.x + dx * 0.78f, base.y + dy * 0.78f),
        strokeWidth = sw * 0.45f,
        cap = StrokeCap.Round
    )
    drawPath(path, color = CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
}

private fun DrawScope.drawCozyBow(
    center: Offset,
    wingW: Float,
    wingH: Float,
    lightColor: Color,
    midColor: Color,
    darkColor: Color,
    sw: Float,
    withTails: Boolean = true
) {
    if (withTails) {
        val leftTail = Path().apply {
            moveTo(center.x - wingW * 0.12f, center.y + wingH * 0.12f)
            lineTo(center.x - wingW * 0.65f, center.y + wingH * 1.15f)
            lineTo(center.x - wingW * 0.34f, center.y + wingH * 0.92f)
            lineTo(center.x - wingW * 0.16f, center.y + wingH * 1.20f)
            lineTo(center.x, center.y + wingH * 0.20f)
            close()
        }
        val rightTail = Path().apply {
            moveTo(center.x + wingW * 0.12f, center.y + wingH * 0.12f)
            lineTo(center.x + wingW * 0.65f, center.y + wingH * 1.15f)
            lineTo(center.x + wingW * 0.34f, center.y + wingH * 0.92f)
            lineTo(center.x + wingW * 0.16f, center.y + wingH * 1.20f)
            lineTo(center.x, center.y + wingH * 0.20f)
            close()
        }
        drawPath(leftTail, brush = Brush.verticalGradient(listOf(midColor, darkColor)))
        drawPath(rightTail, brush = Brush.verticalGradient(listOf(midColor, darkColor)))
        drawPath(leftTail, color = CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
        drawPath(rightTail, color = CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
    }

    val leftWing = Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
            center.x - wingW * 0.68f, center.y - wingH * 0.72f,
            center.x - wingW * 1.05f, center.y + wingH * 0.58f,
            center.x, center.y + wingH * 0.16f
        )
        close()
    }
    val rightWing = Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
            center.x + wingW * 0.68f, center.y - wingH * 0.72f,
            center.x + wingW * 1.05f, center.y + wingH * 0.58f,
            center.x, center.y + wingH * 0.16f
        )
        close()
    }
    drawPath(leftWing, brush = Brush.radialGradient(listOf(lightColor, midColor, darkColor), center = Offset(center.x - wingW * 0.35f, center.y - wingH * 0.1f), radius = wingW.coerceAtLeast(1f)))
    drawPath(rightWing, brush = Brush.radialGradient(listOf(lightColor, midColor, darkColor), center = Offset(center.x + wingW * 0.35f, center.y - wingH * 0.1f), radius = wingW.coerceAtLeast(1f)))
    drawPath(leftWing, color = CozyOutline, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
    drawPath(rightWing, color = CozyOutline, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))

    val knotR = wingH * 0.28f
    drawCircle(
        brush = Brush.radialGradient(listOf(lightColor, midColor, darkColor), center = Offset(center.x - knotR * 0.25f, center.y - knotR * 0.25f), radius = (knotR * 1.4f).coerceAtLeast(1f)),
        radius = knotR,
        center = Offset(center.x, center.y + wingH * 0.05f)
    )
    drawCircle(color = CozyOutline, radius = knotR, center = Offset(center.x, center.y + wingH * 0.05f), style = Stroke(sw * 0.8f))
    drawCircle(color = CozySpecular, radius = knotR * 0.28f, center = Offset(center.x - knotR * 0.3f, center.y - knotR * 0.2f))
}

private fun DrawScope.drawGlossyRoseBloom(
    center: Offset,
    r: Float,
    lightColor: Color,
    midColor: Color,
    darkColor: Color,
    sw: Float
) {
    // Zewnętrzne falowane płatki
    for (i in 0 until 5) {
        val a = (i * 72f - 90f) * (PI / 180f).toFloat()
        val px = center.x + cos(a) * r * 0.48f
        val py = center.y + sin(a) * r * 0.48f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(lightColor, midColor, darkColor),
                center = Offset(px - r * 0.12f, py - r * 0.12f),
                radius = (r * 0.65f).coerceAtLeast(1f)
            ),
            radius = r * 0.52f,
            center = Offset(px, py)
        )
        drawCircle(color = CozyOutline, radius = r * 0.52f, center = Offset(px, py), style = Stroke(sw * 0.65f))
    }
    // Środkowy kielich
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(lightColor, midColor, darkColor),
            center = Offset(center.x - r * 0.18f, center.y - r * 0.18f),
            radius = (r * 0.85f).coerceAtLeast(1f)
        ),
        radius = r * 0.64f,
        center = center
    )
    drawCircle(color = CozyOutline, radius = r * 0.64f, center = center, style = Stroke(sw * 0.7f))

    // Spirala płatków wewnątrz róży
    drawArc(
        color = darkColor,
        startAngle = 20f,
        sweepAngle = 210f,
        useCenter = false,
        topLeft = Offset(center.x - r * 0.42f, center.y - r * 0.42f),
        size = Size(r * 0.84f, r * 0.84f),
        style = Stroke(sw * 0.65f, cap = StrokeCap.Round)
    )
    drawArc(
        color = darkColor,
        startAngle = 200f,
        sweepAngle = 200f,
        useCenter = false,
        topLeft = Offset(center.x - r * 0.22f, center.y - r * 0.22f),
        size = Size(r * 0.44f, r * 0.44f),
        style = Stroke(sw * 0.55f, cap = StrokeCap.Round)
    )
    drawCircle(color = CozySpecular, radius = r * 0.14f, center = Offset(center.x - r * 0.22f, center.y - r * 0.24f))
}

private fun DrawScope.drawGlossyDaisyFlower(
    center: Offset,
    r: Float,
    petalColor: Color,
    petalShadow: Color,
    centerLight: Color,
    centerDark: Color,
    sw: Float,
    petalCount: Int = 8
) {
    for (i in 0 until petalCount) {
        val deg = i * (360f / petalCount)
        rotate(deg, pivot = center) {
            val petal = Path().apply {
                addOval(Rect(center.x - r * 0.20f, center.y - r * 1.02f, center.x + r * 0.20f, center.y - r * 0.22f))
            }
            drawPath(
                petal,
                brush = Brush.verticalGradient(listOf(petalColor, petalShadow), startY = center.y - r, endY = center.y - r * 0.22f)
            )
            drawPath(petal, color = CozyOutline, style = Stroke(sw * 0.55f))
        }
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(centerLight, centerDark),
            center = Offset(center.x - r * 0.10f, center.y - r * 0.10f),
            radius = (r * 0.42f).coerceAtLeast(1f)
        ),
        radius = r * 0.34f,
        center = center
    )
    drawCircle(color = CozyOutline, radius = r * 0.34f, center = center, style = Stroke(sw * 0.65f))
    drawCircle(color = CozySpecular, radius = r * 0.09f, center = Offset(center.x - r * 0.11f, center.y - r * 0.11f))
}

private fun DrawScope.drawCozySteam(start: Offset, height: Float, sw: Float) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(
            start.x - height * 0.38f, start.y - height * 0.34f,
            start.x + height * 0.38f, start.y - height * 0.68f,
            start.x, start.y - height
        )
    }
    drawPath(path, color = Color(0xAAFFFFFF), style = Stroke(sw * 0.85f, cap = StrokeCap.Round))
}

// ============================================================================
// 1. KOCIA KAWIARNIA — 5 NOWYCH PRZEDMIOTÓW
// ============================================================================

internal fun DrawScope.drawCafeMatcha() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Spodek kremowo-miętowy
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFBF2), Color(0xFFE6D9C7))),
        topLeft = Offset(w * 0.12f, h * 0.68f),
        size = Size(w * 0.76f, h * 0.18f)
    )
    drawOval(
        color = CozyOutline,
        topLeft = Offset(w * 0.12f, h * 0.68f),
        size = Size(w * 0.76f, h * 0.18f),
        style = Stroke(sw * 0.9f)
    )

    // Ucho filiżanki po prawej
    drawArc(
        color = CozyOutline,
        startAngle = -75f,
        sweepAngle = 155f,
        useCenter = false,
        topLeft = Offset(w * 0.63f, h * 0.39f),
        size = Size(w * 0.21f, h * 0.24f),
        style = Stroke(sw * 2.2f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFFFFFBF4),
        startAngle = -75f,
        sweepAngle = 155f,
        useCenter = false,
        topLeft = Offset(w * 0.63f, h * 0.39f),
        size = Size(w * 0.21f, h * 0.24f),
        style = Stroke(sw * 1.25f, cap = StrokeCap.Round)
    )

    // Korpus błyszczącej ceramicznej filiżanki z zielonkawym odbiciem
    val cup = Path().apply {
        moveTo(w * 0.21f, h * 0.35f)
        lineTo(w * 0.75f, h * 0.35f)
        cubicTo(w * 0.76f, h * 0.65f, w * 0.66f, h * 0.77f, w * 0.48f, h * 0.77f)
        cubicTo(w * 0.30f, h * 0.77f, w * 0.20f, h * 0.65f, w * 0.21f, h * 0.35f)
        close()
    }
    drawPath(
        cup,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF6EFE6), Color(0xFFDCD0C2)),
            startX = w * 0.20f,
            endX = w * 0.76f
        )
    )
    // Ozdobny pas matcha na filiżance
    clipPath(cup) {
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF9CE36F), Color(0xFF66BB47), Color(0xFF3E8E2A))),
            topLeft = Offset(w * 0.18f, h * 0.56f),
            size = Size(w * 0.62f, h * 0.08f)
        )
    }
    drawPath(cup, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Obręcz i żywo zielone matcha latte z kremową pianką
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFBDF572), Color(0xFF6CD13C), Color(0xFF3D9623)),
            center = Offset(w * 0.44f, h * 0.34f),
            radius = w * 0.32f
        ),
        topLeft = Offset(w * 0.21f, h * 0.27f),
        size = Size(w * 0.54f, h * 0.16f)
    )
    drawOval(
        color = CozyOutline,
        topLeft = Offset(w * 0.21f, h * 0.27f),
        size = Size(w * 0.54f, h * 0.16f),
        style = Stroke(sw * 0.85f)
    )

    // Puszysta biało-zielona pianka latte art (serce + listek)
    val foamHeart = drawHeartPath(Offset(w * 0.48f, h * 0.35f), w * 0.22f, h * 0.10f)
    drawPath(foamHeart, color = Color(0xFFF7FFF0))
    drawPath(foamHeart, color = Color(0x553D9623), style = Stroke(sw * 0.35f))

    // Połysk na ceramice + para
    drawLine(CozySpecular, Offset(w * 0.27f, h * 0.44f), Offset(w * 0.30f, h * 0.65f), sw * 1.1f, StrokeCap.Round)
    drawCozySteam(Offset(w * 0.40f, h * 0.24f), h * 0.11f, sw)
    drawCozySteam(Offset(w * 0.55f, h * 0.23f), h * 0.12f, sw)
}

internal fun DrawScope.drawCafeMacarons() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    fun drawMacaron(
        center: Offset,
        mw: Float,
        mh: Float,
        angle: Float,
        light: Color,
        mid: Color,
        dark: Color,
        cream: Color
    ) {
        rotate(angle, pivot = center) {
            val left = center.x - mw * 0.5f
            // Dolna skorupka
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(mid, dark)),
                topLeft = Offset(left, center.y + mh * 0.08f),
                size = Size(mw, mh * 0.42f),
                cornerRadius = CornerRadius(mh * 0.28f, mh * 0.28f)
            )
            drawRoundRect(
                color = CozyOutline,
                topLeft = Offset(left, center.y + mh * 0.08f),
                size = Size(mw, mh * 0.42f),
                cornerRadius = CornerRadius(mh * 0.28f, mh * 0.28f),
                style = Stroke(sw * 0.85f)
            )

            // Kremowe nadzienie w środku
            drawRoundRect(
                color = cream,
                topLeft = Offset(left + mw * 0.04f, center.y - mh * 0.09f),
                size = Size(mw * 0.92f, mh * 0.24f),
                cornerRadius = CornerRadius(mh * 0.14f, mh * 0.14f)
            )
            drawRoundRect(
                color = CozyOutline,
                topLeft = Offset(left + mw * 0.04f, center.y - mh * 0.09f),
                size = Size(mw * 0.92f, mh * 0.24f),
                cornerRadius = CornerRadius(mh * 0.14f, mh * 0.14f),
                style = Stroke(sw * 0.7f)
            )

            // Górna wypukła skorupka
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(light, mid, dark),
                    center = Offset(center.x - mw * 0.18f, center.y - mh * 0.26f),
                    radius = (mw * 0.75f).coerceAtLeast(1f)
                ),
                topLeft = Offset(left, center.y - mh * 0.48f),
                size = Size(mw, mh * 0.45f),
                cornerRadius = CornerRadius(mh * 0.34f, mh * 0.34f)
            )
            drawRoundRect(
                color = CozyOutline,
                topLeft = Offset(left, center.y - mh * 0.48f),
                size = Size(mw, mh * 0.45f),
                cornerRadius = CornerRadius(mh * 0.34f, mh * 0.34f),
                style = Stroke(sw * 0.85f)
            )

            // Falbanka (stópka makaronika)
            drawLine(
                color = Color(0x66FFFFFF),
                start = Offset(left + mw * 0.12f, center.y - mh * 0.08f),
                end = Offset(left + mw * 0.88f, center.y - mh * 0.08f),
                strokeWidth = sw * 0.45f,
                cap = StrokeCap.Round
            )

            // Specular highlight
            drawOval(
                color = CozySpecular,
                topLeft = Offset(center.x - mw * 0.30f, center.y - mh * 0.40f),
                size = Size(mw * 0.26f, mh * 0.13f)
            )
        }
    }

    // 1. Dolny złocisto-waniliowy makaronik
    drawMacaron(
        center = Offset(w * 0.48f, h * 0.72f),
        mw = w * 0.56f,
        mh = h * 0.24f,
        angle = -4f,
        light = Color(0xFFFFF7B2),
        mid = Color(0xFFFFD54F),
        dark = Color(0xFFE09F1F),
        cream = Color(0xFFFFF8E7)
    )
    // 2. Środkowy miętowy makaronik
    drawMacaron(
        center = Offset(w * 0.52f, h * 0.51f),
        mw = w * 0.54f,
        mh = h * 0.23f,
        angle = 6f,
        light = Color(0xFFD6FFF0),
        mid = Color(0xFF7BE0B8),
        dark = Color(0xFF39A87E),
        cream = Color(0xFFFFFBF2)
    )
    // 3. Górny pastelowo-różowy makaronik
    drawMacaron(
        center = Offset(w * 0.47f, h * 0.30f),
        mw = w * 0.50f,
        mh = h * 0.22f,
        angle = -7f,
        light = Color(0xFFFFD6E8),
        mid = Color(0xFFFF85B3),
        dark = Color(0xFFD94A80),
        cream = Color(0xFFFFF0F5)
    )

    // Mała iskierka uroku
    drawCozyStar4(Offset(w * 0.80f, h * 0.24f), w * 0.06f, w * 0.022f, fillColor = Color(0xFFFFF59D), strokeColor = Color(0xFFFFB300), strokeWidth = sw * 0.3f)
}

internal fun DrawScope.drawCafeCheesecake() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Biały talerzyk pod sernikiem
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEBDCCB))),
        topLeft = Offset(w * 0.10f, h * 0.64f),
        size = Size(w * 0.80f, h * 0.21f)
    )
    drawOval(color = CozyOutline, topLeft = Offset(w * 0.10f, h * 0.64f), size = Size(w * 0.80f, h * 0.21f), style = Stroke(sw * 0.9f))

    // Kawałek sernika — lewy bok (kremowy miąższ) i spód herbatnikowy
    val sideBody = Path().apply {
        moveTo(w * 0.19f, h * 0.58f)
        lineTo(w * 0.77f, h * 0.44f)
        lineTo(w * 0.77f, h * 0.70f)
        lineTo(w * 0.19f, h * 0.72f)
        close()
    }
    drawPath(
        sideBody,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF9E2), Color(0xFFFFEAC0)))
    )

    // Złoty spód z herbatników
    val crust = Path().apply {
        moveTo(w * 0.19f, h * 0.65f)
        lineTo(w * 0.77f, h * 0.62f)
        lineTo(w * 0.77f, h * 0.70f)
        lineTo(w * 0.19f, h * 0.72f)
        close()
    }
    drawPath(crust, brush = Brush.verticalGradient(listOf(Color(0xFFE09F4F), Color(0xFFAB6322))))
    drawPath(sideBody, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Górna powierzchnia trójkątna
    val topFace = Path().apply {
        moveTo(w * 0.19f, h * 0.58f)
        lineTo(w * 0.61f, h * 0.29f)
        lineTo(w * 0.77f, h * 0.44f)
        close()
    }
    drawPath(
        topFace,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFF758F), Color(0xFFE01E4B), Color(0xFF9E0B2E)),
            start = Offset(w * 0.22f, h * 0.56f),
            end = Offset(w * 0.76f, h * 0.34f)
        )
    )
    drawPath(topFace, color = CozyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Błyszczące krople rubinowej polewy spływające po boku sernika
    val glazeDrip = Path().apply {
        moveTo(w * 0.19f, h * 0.58f)
        lineTo(w * 0.77f, h * 0.44f)
        lineTo(w * 0.77f, h * 0.50f)
        cubicTo(w * 0.70f, h * 0.54f, w * 0.67f, h * 0.61f, w * 0.61f, h * 0.53f)
        cubicTo(w * 0.53f, h * 0.51f, w * 0.50f, h * 0.65f, w * 0.43f, h * 0.56f)
        cubicTo(w * 0.36f, h * 0.55f, w * 0.32f, h * 0.64f, w * 0.26f, h * 0.59f)
        close()
    }
    drawPath(glazeDrip, brush = Brush.verticalGradient(listOf(Color(0xFFFF4D6D), Color(0xFFC9184A))))
    drawPath(glazeDrip, color = CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))

    // Połysk na polewie
    drawLine(CozySpecular, Offset(w * 0.32f, h * 0.52f), Offset(w * 0.58f, h * 0.36f), sw * 0.85f, StrokeCap.Round)

    // Świeża malina i listek mięty na czubku
    drawSimpleLeaf(Offset(w * 0.63f, h * 0.34f), Offset(w * 0.75f, h * 0.24f), w * 0.045f, Color(0xFF8BE04E), Color(0xFF2E8B28), sw)
    val berryPos = Offset(w * 0.57f, h * 0.34f)
    val berryPuffs = listOf(
        Offset(-0.025f, -0.02f), Offset(0.025f, -0.02f),
        Offset(0f, -0.04f), Offset(-0.03f, 0.02f),
        Offset(0.03f, 0.02f), Offset(0f, 0.025f)
    )
    berryPuffs.forEach { (dx, dy) ->
        drawCircle(CozyOutline, w * 0.042f + sw * 0.4f, Offset(berryPos.x + w * dx, berryPos.y + h * dy))
    }
    berryPuffs.forEach { (dx, dy) ->
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFF8FA3), Color(0xFFE6194B), Color(0xFF9E0B2E)), center = Offset(berryPos.x + w * dx - w * 0.01f, berryPos.y + h * dy - w * 0.01f), radius = w * 0.06f),
            radius = w * 0.040f,
            center = Offset(berryPos.x + w * dx, berryPos.y + h * dy)
        )
    }
    drawCircle(CozySpecular, w * 0.014f, Offset(berryPos.x - w * 0.015f, berryPos.y - h * 0.035f))
}

internal fun DrawScope.drawCafeBerryCake() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Podstawa / talerzyk
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFBF2), Color(0xFFE4D5C3))),
        topLeft = Offset(w * 0.14f, h * 0.68f),
        size = Size(w * 0.72f, h * 0.18f)
    )
    drawOval(color = CozyOutline, topLeft = Offset(w * 0.14f, h * 0.68f), size = Size(w * 0.72f, h * 0.18f), style = Stroke(sw * 0.9f))

    // Warstwowy korpus mini-tortu
    val cakeRect = Path().apply {
        addRoundRect(RoundRect(w * 0.22f, h * 0.34f, w * 0.78f, h * 0.75f, CornerRadius(w * 0.06f, w * 0.06f)))
    }
    drawPath(
        cakeRect,
        brush = Brush.horizontalGradient(listOf(Color(0xFFFFDC9A), Color(0xFFF3B76B), Color(0xFFD68D45)))
    )
    clipPath(cakeRect) {
        // Warstwy truskawkowego kremu w środku
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFB3C6), Color(0xFFFF7597))),
            topLeft = Offset(w * 0.20f, h * 0.50f),
            size = Size(w * 0.60f, h * 0.075f)
        )
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFB3C6), Color(0xFFFF7597))),
            topLeft = Offset(w * 0.20f, h * 0.63f),
            size = Size(w * 0.60f, h * 0.065f)
        )
    }
    drawPath(cakeRect, color = CozyOutline, style = Stroke(sw))

    // Biała gęsta polewa z kroplami spływającymi z góry
    val frosting = Path().apply {
        moveTo(w * 0.21f, h * 0.36f)
        cubicTo(w * 0.21f, h * 0.28f, w * 0.79f, h * 0.28f, w * 0.79f, h * 0.36f)
        lineTo(w * 0.79f, h * 0.45f)
        cubicTo(w * 0.74f, h * 0.52f, w * 0.69f, h * 0.51f, w * 0.66f, h * 0.44f)
        cubicTo(w * 0.62f, h * 0.42f, w * 0.59f, h * 0.54f, w * 0.53f, h * 0.54f)
        cubicTo(w * 0.47f, h * 0.54f, w * 0.45f, h * 0.42f, w * 0.40f, h * 0.44f)
        cubicTo(w * 0.35f, h * 0.52f, w * 0.29f, h * 0.50f, w * 0.26f, h * 0.43f)
        lineTo(w * 0.21f, h * 0.44f)
        close()
    }
    drawPath(frosting, brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFF0F4))))
    drawPath(frosting, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Dwie świeże truskawki na wierzchu
    fun drawStrawberry(cx: Float, cy: Float, r: Float) {
        val berry = Path().apply {
            moveTo(cx, cy + r * 1.05f)
            cubicTo(cx - r * 1.05f, cy + r * 0.25f, cx - r * 0.95f, cy - r * 0.85f, cx, cy - r * 0.80f)
            cubicTo(cx + r * 0.95f, cy - r * 0.85f, cx + r * 1.05f, cy + r * 0.25f, cx, cy + r * 1.05f)
            close()
        }
        drawPath(berry, brush = Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFE52420), Color(0xFF9E0B0B)), center = Offset(cx - r * 0.25f, cy - r * 0.25f), radius = (r * 1.4f).coerceAtLeast(1f)))
        drawPath(berry, color = CozyOutline, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))
        // Listki szypułki
        drawCircle(Color(0xFF4CAF50), r * 0.30f, Offset(cx - r * 0.22f, cy - r * 0.80f))
        drawCircle(Color(0xFF4CAF50), r * 0.30f, Offset(cx + r * 0.22f, cy - r * 0.80f))
        drawCircle(CozySpecular, r * 0.18f, Offset(cx - r * 0.28f, cy - r * 0.22f))
    }

    drawSimpleLeaf(Offset(w * 0.50f, h * 0.27f), Offset(w * 0.52f, h * 0.14f), w * 0.04f, Color(0xFF8BE04E), Color(0xFF2E8B28), sw)
    drawStrawberry(w * 0.40f, h * 0.27f, w * 0.085f)
    drawStrawberry(w * 0.60f, h * 0.27f, w * 0.085f)
}

internal fun DrawScope.drawCafeTeapotCat() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Pastelowo-niebieski porcelanowy czajniczek (po prawej/w głębi)
    // Ucho czajniczka po prawej
    drawArc(
        color = CozyOutline,
        startAngle = -85f,
        sweepAngle = 175f,
        useCenter = false,
        topLeft = Offset(w * 0.68f, h * 0.34f),
        size = Size(w * 0.19f, h * 0.27f),
        style = Stroke(sw * 2.1f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFF90D5FF),
        startAngle = -85f,
        sweepAngle = 175f,
        useCenter = false,
        topLeft = Offset(w * 0.68f, h * 0.34f),
        size = Size(w * 0.19f, h * 0.27f),
        style = Stroke(sw * 1.15f, cap = StrokeCap.Round)
    )

    // Dzióbek czajniczka po lewej-górze
    val spout = Path().apply {
        moveTo(w * 0.40f, h * 0.44f)
        cubicTo(w * 0.28f, h * 0.42f, w * 0.27f, h * 0.29f, w * 0.22f, h * 0.26f)
        lineTo(w * 0.27f, h * 0.23f)
        cubicTo(w * 0.33f, h * 0.29f, w * 0.34f, h * 0.38f, w * 0.44f, h * 0.38f)
        close()
    }
    drawPath(spout, brush = Brush.verticalGradient(listOf(Color(0xFFBAE6FD), Color(0xFF60B5F7))))
    drawPath(spout, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Pękaty korpus czajniczka
    val potCenter = Offset(w * 0.56f, h * 0.50f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE0F4FF), Color(0xFF81C7F5), Color(0xFF3E8ED0)),
            center = Offset(w * 0.49f, h * 0.40f),
            radius = w * 0.35f
        ),
        topLeft = Offset(w * 0.33f, h * 0.30f),
        size = Size(w * 0.46f, h * 0.42f)
    )
    drawOval(
        color = CozyOutline,
        topLeft = Offset(w * 0.33f, h * 0.30f),
        size = Size(w * 0.46f, h * 0.42f),
        style = Stroke(sw)
    )

    // Pokrywka z kuleczką
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFF93D1FA))),
        topLeft = Offset(w * 0.42f, h * 0.24f),
        size = Size(w * 0.28f, h * 0.11f)
    )
    drawOval(color = CozyOutline, topLeft = Offset(w * 0.42f, h * 0.24f), size = Size(w * 0.28f, h * 0.11f), style = Stroke(sw * 0.8f))
    drawCircle(Color(0xFFFFD54F), w * 0.042f, Offset(w * 0.56f, h * 0.22f))
    drawCircle(CozyOutline, w * 0.042f, Offset(w * 0.56f, h * 0.22f), style = Stroke(sw * 0.7f))

    // Białe serduszko na czajniczku + połysk
    val potHeart = drawHeartPath(Offset(w * 0.60f, h * 0.48f), w * 0.11f, h * 0.10f)
    drawPath(potHeart, color = Color(0xEEFFFFFF))
    drawCircle(CozySpecular, w * 0.03f, Offset(w * 0.44f, h * 0.39f))

    // Śpiący rudy kotek zwinięty obok dzbanka (po lewej z przodu)
    // Ogon zawinięty
    drawArc(
        color = CozyOutline,
        startAngle = 15f,
        sweepAngle = 145f,
        useCenter = false,
        topLeft = Offset(w * 0.24f, h * 0.62f),
        size = Size(w * 0.34f, h * 0.18f),
        style = Stroke(sw * 2.5f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFFF49D4B),
        startAngle = 15f,
        sweepAngle = 145f,
        useCenter = false,
        topLeft = Offset(w * 0.24f, h * 0.62f),
        size = Size(w * 0.34f, h * 0.18f),
        style = Stroke(sw * 1.55f, cap = StrokeCap.Round)
    )

    // Ciałko kotka
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFFFFCB80), Color(0xFFF2923F), Color(0xFFC9681B)), center = Offset(w * 0.32f, h * 0.64f), radius = w * 0.24f),
        topLeft = Offset(w * 0.14f, h * 0.58f),
        size = Size(w * 0.40f, h * 0.23f)
    )
    drawOval(color = CozyOutline, topLeft = Offset(w * 0.14f, h * 0.58f), size = Size(w * 0.40f, h * 0.23f), style = Stroke(sw * 0.9f))

    // Główka kotka z uszkami
    val catHead = Offset(w * 0.28f, h * 0.60f)
    val catR = w * 0.125f
    val earL = Path().apply {
        moveTo(catHead.x - catR * 0.85f, catHead.y - catR * 0.35f)
        lineTo(catHead.x - catR * 0.72f, catHead.y - catR * 1.32f)
        lineTo(catHead.x - catR * 0.12f, catHead.y - catR * 0.82f)
        close()
    }
    val earR = Path().apply {
        moveTo(catHead.x + catR * 0.85f, catHead.y - catR * 0.35f)
        lineTo(catHead.x + catR * 0.72f, catHead.y - catR * 1.32f)
        lineTo(catHead.x + catR * 0.12f, catHead.y - catR * 0.82f)
        close()
    }
    drawPath(earL, Color(0xFFF2923F)); drawPath(earL, CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
    drawPath(earR, Color(0xFFF2923F)); drawPath(earR, CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))

    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFD89B), Color(0xFFF49D4B), Color(0xFFD16D1F)), center = Offset(catHead.x - catR * 0.25f, catHead.y - catR * 0.25f), radius = (catR * 1.4f).coerceAtLeast(1f)),
        radius = catR,
        center = catHead
    )
    drawCircle(color = CozyOutline, radius = catR, center = catHead, style = Stroke(sw * 0.85f))

    // Zamknięte śpiące oczka + różowy nosek
    drawArc(CozyOutline, 15f, 150f, false, Offset(catHead.x - catR * 0.62f, catHead.y - catR * 0.18f), Size(catR * 0.42f, catR * 0.28f), style = Stroke(sw * 0.55f, cap = StrokeCap.Round))
    drawArc(CozyOutline, 15f, 150f, false, Offset(catHead.x + catR * 0.20f, catHead.y - catR * 0.18f), Size(catR * 0.42f, catR * 0.28f), style = Stroke(sw * 0.55f, cap = StrokeCap.Round))
    drawCircle(Color(0xFFFF8A9B), catR * 0.14f, Offset(catHead.x, catHead.y + catR * 0.18f))
    drawCircle(Color(0x55FF6B81), catR * 0.22f, Offset(catHead.x - catR * 0.55f, catHead.y + catR * 0.20f))
    drawCircle(Color(0x55FF6B81), catR * 0.22f, Offset(catHead.x + catR * 0.55f, catHead.y + catR * 0.20f))
}

// ============================================================================
// 2. ŚWIĄTECZNA PRACOWNIA — 5 NOWYCH PRZEDMIOTÓW
// ============================================================================

internal fun DrawScope.drawXmasCandyCane() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    rotate(-14f, pivot = Offset(w * 0.50f, h * 0.52f)) {
        val caneR = w * 0.088f
        val canePath = Path().apply {
            moveTo(w * 0.42f, h * 0.85f)
            lineTo(w * 0.42f, h * 0.34f)
            cubicTo(w * 0.42f, h * 0.13f, w * 0.74f, h * 0.13f, w * 0.74f, h * 0.34f)
            lineTo(w * 0.74f, h * 0.40f)
        }

        // Obrys zewnętrzny
        drawPath(canePath, color = CozyOutline, style = Stroke(caneR * 2f + sw * 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Kremowo-biała baza cukrowej laski
        drawPath(canePath, color = Color(0xFFFFFBF4), style = Stroke(caneR * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Czerwone ukośne paski wzdłuż laski
        val stripeMask = Path().apply {
            moveTo(w * 0.33f, h * 0.85f)
            lineTo(w * 0.33f, h * 0.34f)
            cubicTo(w * 0.33f, h * 0.04f, w * 0.83f, h * 0.04f, w * 0.83f, h * 0.34f)
            lineTo(w * 0.83f, h * 0.41f)
            lineTo(w * 0.65f, h * 0.41f)
            lineTo(w * 0.65f, h * 0.34f)
            cubicTo(w * 0.65f, h * 0.22f, w * 0.51f, h * 0.22f, w * 0.51f, h * 0.34f)
            lineTo(w * 0.51f, h * 0.85f)
            close()
        }
        clipPath(stripeMask) {
            for (i in 0..8) {
                val y = h * (0.12f + i * 0.105f)
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFFF5A52), Color(0xFFD91E18))),
                    start = Offset(w * 0.22f, y + h * 0.05f),
                    end = Offset(w * 0.90f, y - h * 0.05f),
                    strokeWidth = h * 0.046f
                )
            }
        }

        // Błyszczący refleks na całej długości
        val glossPath = Path().apply {
            moveTo(w * 0.38f, h * 0.80f)
            lineTo(w * 0.38f, h * 0.34f)
            cubicTo(w * 0.38f, h * 0.17f, w * 0.68f, h * 0.17f, w * 0.70f, h * 0.31f)
        }
        drawPath(glossPath, color = Color(0xAAFFFFFF), style = Stroke(sw * 0.9f, cap = StrokeCap.Round))

        // Wesoła zielona kokardka w połowie laski
        drawCozyBow(
            center = Offset(w * 0.42f, h * 0.52f),
            wingW = w * 0.18f,
            wingH = h * 0.10f,
            lightColor = Color(0xFF93E85A),
            midColor = Color(0xFF39A32C),
            darkColor = Color(0xFF1D6618),
            sw = sw
        )
    }
}

internal fun DrawScope.drawXmasPinecone() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Czerwona kokardka na czubku szyszki
    drawCozyBow(
        center = Offset(w * 0.50f, h * 0.20f),
        wingW = w * 0.20f,
        wingH = h * 0.10f,
        lightColor = Color(0xFFFF7A70),
        midColor = Color(0xFFE52420),
        darkColor = Color(0xFF9E0E0E),
        sw = sw
    )

    // Szyszka warstwowa (łuski od góry do dołu, na końcu przednie z białym śniegiem)
    val rows = listOf(
        Triple(0.28f, 1, 0.12f),
        Triple(0.37f, 2, 0.135f),
        Triple(0.48f, 3, 0.145f),
        Triple(0.59f, 3, 0.14f),
        Triple(0.69f, 2, 0.13f),
        Triple(0.78f, 1, 0.115f)
    )
    rows.forEach { (ry, count, scaleR) ->
        val cy = h * ry
        for (i in 0 until count) {
            val offset = if (count == 1) 0f else (i - (count - 1) / 2f) * w * 0.17f
            val cx = w * 0.50f + offset
            val rx = w * scaleR
            val rySize = h * scaleR * 0.95f

            val scalePath = Path().apply {
                moveTo(cx - rx, cy)
                cubicTo(cx - rx * 0.8f, cy - rySize * 0.9f, cx + rx * 0.8f, cy - rySize * 0.9f, cx + rx, cy)
                cubicTo(cx + rx * 0.55f, cy + rySize * 0.95f, cx - rx * 0.55f, cy + rySize * 0.95f, cx - rx, cy)
                close()
            }
            drawPath(
                scalePath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFD68D45), Color(0xFF9E5A23), Color(0xFF63320D)),
                    center = Offset(cx - rx * 0.2f, cy - rySize * 0.2f),
                    radius = (rx * 1.4f).coerceAtLeast(1f)
                )
            )
            // Biały oszroniony brzeg śniegu na dolnej krawędzi łuski
            val snowTip = Path().apply {
                moveTo(cx - rx * 0.62f, cy + rySize * 0.36f)
                quadraticTo(cx, cy + rySize * 0.82f, cx + rx * 0.62f, cy + rySize * 0.36f)
            }
            drawPath(snowTip, color = Color(0xEEFFFFFF), style = Stroke(sw * 1.15f, cap = StrokeCap.Round))
            drawPath(scalePath, color = CozyOutline, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
        }
    }
    drawCircle(CozySpecular, w * 0.022f, Offset(w * 0.45f, h * 0.45f))
}

internal fun DrawScope.drawXmasCocoa() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Ucho świątecznego kubka po prawej
    drawArc(CozyOutline, -75f, 155f, false, Offset(w * 0.64f, h * 0.44f), Size(w * 0.21f, h * 0.26f), style = Stroke(sw * 2.2f, cap = StrokeCap.Round))
    drawArc(Color(0xFFE52420), -75f, 155f, false, Offset(w * 0.64f, h * 0.44f), Size(w * 0.21f, h * 0.26f), style = Stroke(sw * 1.25f, cap = StrokeCap.Round))

    // Korpus czerwonego kubka
    val mug = Path().apply {
        addRoundRect(RoundRect(w * 0.20f, h * 0.38f, w * 0.74f, h * 0.83f, CornerRadius(w * 0.08f, w * 0.08f)))
    }
    drawPath(
        mug,
        brush = Brush.horizontalGradient(listOf(Color(0xFFFF6659), Color(0xFFE52420), Color(0xFFA61010)))
    )
    drawPath(mug, color = CozyOutline, style = Stroke(sw))

    // Złota gwiazdka świąteczna na kubku
    drawCozyStar5(Offset(w * 0.47f, h * 0.62f), w * 0.085f, w * 0.038f, fillColor = Color(0xFFFFE082), strokeColor = CozyOutline, strokeWidth = sw * 0.45f)

    // Laska cynamonu wystająca po prawej
    rotate(24f, pivot = Offset(w * 0.62f, h * 0.32f)) {
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFC67A3C), Color(0xFF7D4016))),
            topLeft = Offset(w * 0.58f, h * 0.15f),
            size = Size(w * 0.085f, h * 0.25f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = CozyOutline,
            topLeft = Offset(w * 0.58f, h * 0.15f),
            size = Size(w * 0.085f, h * 0.25f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            style = Stroke(sw * 0.75f)
        )
    }

    // Gorące kakao przy krawędzi
    drawOval(Color(0xFF5D341A), Offset(w * 0.22f, h * 0.33f), Size(w * 0.50f, h * 0.12f))
    drawOval(CozyOutline, Offset(w * 0.22f, h * 0.33f), Size(w * 0.50f, h * 0.12f), style = Stroke(sw * 0.8f))

    // Puszysta bita śmietana
    val creamPuffs = listOf(
        Triple(w * 0.36f, h * 0.34f, w * 0.11f),
        Triple(w * 0.58f, h * 0.34f, w * 0.11f),
        Triple(w * 0.47f, h * 0.30f, w * 0.13f),
        Triple(w * 0.47f, h * 0.22f, w * 0.08f)
    )
    creamPuffs.forEach { (cx, cy, r) -> drawCircle(CozyOutline, r + sw * 0.6f, Offset(cx, cy)) }
    creamPuffs.forEach { (cx, cy, r) ->
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, Color(0xFFFFF3E0)), center = Offset(cx - r * 0.25f, cy - r * 0.25f), radius = (r * 1.3f).coerceAtLeast(1f)),
            radius = r,
            center = Offset(cx, cy)
        )
    }

    // Dwie pianki marshmallow
    drawRoundRect(Color(0xFFFFF9F0), Offset(w * 0.27f, h * 0.29f), Size(w * 0.11f, h * 0.09f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRoundRect(CozyOutline, Offset(w * 0.27f, h * 0.29f), Size(w * 0.11f, h * 0.09f), CornerRadius(w * 0.03f, w * 0.03f), style = Stroke(sw * 0.6f))
    drawRoundRect(Color(0xFFFFF9F0), Offset(w * 0.55f, h * 0.28f), Size(w * 0.11f, h * 0.09f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRoundRect(CozyOutline, Offset(w * 0.55f, h * 0.28f), Size(w * 0.11f, h * 0.09f), CornerRadius(w * 0.03f, w * 0.03f), style = Stroke(sw * 0.6f))

    // Połysk kubka i para
    drawLine(CozySpecular, Offset(w * 0.27f, h * 0.46f), Offset(w * 0.27f, h * 0.72f), sw * 1.1f, StrokeCap.Round)
    drawCozySteam(Offset(w * 0.36f, h * 0.18f), h * 0.09f, sw)
}

internal fun DrawScope.drawXmasWreath() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    val center = Offset(w * 0.50f, h * 0.48f)
    val ringR = w * 0.27f

    // Baza iglasta wieńca
    drawCircle(CozyOutline, ringR, center, style = Stroke(w * 0.18f + sw * 1.8f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF45A834), Color(0xFF1F6A19)), center = center, radius = (ringR * 1.4f).coerceAtLeast(1f)),
        radius = ringR,
        center = center,
        style = Stroke(w * 0.17f)
    )

    // Bujne kępki listków ostrokrzewu dookoła
    for (i in 0 until 12) {
        val deg = i * 30f
        val rad = deg * (PI / 180f).toFloat()
        val lx = center.x + cos(rad) * ringR
        val ly = center.y + sin(rad) * ringR
        val leafR = w * 0.10f
        drawCircle(CozyOutline, leafR + sw * 0.5f, Offset(lx, ly))
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (i % 2 == 0) listOf(Color(0xFF9BE647), Color(0xFF2D8524)) else listOf(Color(0xFF7AD640), Color(0xFF1D6618)),
                center = Offset(lx - leafR * 0.25f, ly - leafR * 0.25f),
                radius = (leafR * 1.3f).coerceAtLeast(1f)
            ),
            radius = leafR,
            center = Offset(lx, ly)
        )
    }

    // Kępki błyszczących czerwonych jagód ostrokrzewu
    val berryClusters = listOf(
        Offset(w * 0.25f, h * 0.34f),
        Offset(w * 0.75f, h * 0.34f),
        Offset(w * 0.26f, h * 0.62f),
        Offset(w * 0.74f, h * 0.62f),
        Offset(w * 0.50f, h * 0.20f)
    )
    berryClusters.forEach { cluster ->
        val berries = listOf(
            Offset(cluster.x - w * 0.025f, cluster.y),
            Offset(cluster.x + w * 0.025f, cluster.y),
            Offset(cluster.x, cluster.y - h * 0.028f)
        )
        berries.forEach { b ->
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFE52420), Color(0xFF8E0B0B)), center = Offset(b.x - w * 0.008f, b.y - w * 0.008f), radius = w * 0.04f),
                radius = w * 0.029f,
                center = b
            )
            drawCircle(CozyOutline, w * 0.029f, b, style = Stroke(sw * 0.45f))
            drawCircle(CozySpecular, w * 0.009f, Offset(b.x - w * 0.01f, b.y - w * 0.01f))
        }
    }

    // Złocista kokarda u dołu wieńca
    drawCozyBow(
        center = Offset(w * 0.50f, h * 0.73f),
        wingW = w * 0.22f,
        wingH = h * 0.11f,
        lightColor = Color(0xFFFFF59D),
        midColor = Color(0xFFFFCA28),
        darkColor = Color(0xFFD97706),
        sw = sw
    )
}

internal fun DrawScope.drawXmasSnowglobe() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    val globeCenter = Offset(w * 0.50f, h * 0.44f)
    val globeR = w * 0.32f

    // Szkło kuli śnieżnej (ciemne zimowe niebo wewnątrz)
    val globePath = Path().apply { addOval(Rect(globeCenter.x - globeR, globeCenter.y - globeR, globeCenter.x + globeR, globeCenter.y + globeR)) }
    drawPath(
        globePath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF4281C4), Color(0xFF1D4E89), Color(0xFF102A4C)),
            center = Offset(globeCenter.x - globeR * 0.2f, globeCenter.y - globeR * 0.2f),
            radius = (globeR * 1.4f).coerceAtLeast(1f)
        )
    )

    clipPath(globePath) {
        // Zaspane śnieżne wzgórze na dole kuli
        drawOval(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFD6EAFF))),
            topLeft = Offset(globeCenter.x - globeR * 1.05f, globeCenter.y + globeR * 0.34f),
            size = Size(globeR * 2.1f, globeR * 0.9f)
        )

        // Choinka w środku po prawej
        val tree = Path().apply {
            moveTo(w * 0.62f, h * 0.32f)
            lineTo(w * 0.72f, h * 0.52f)
            lineTo(w * 0.52f, h * 0.52f)
            close()
        }
        drawPath(tree, brush = Brush.verticalGradient(listOf(Color(0xFF66BB6A), Color(0xFF1B5E20))))
        drawPath(tree, color = CozyOutline, style = Stroke(sw * 0.5f, join = StrokeJoin.Round))
        drawCircle(Color.White, w * 0.02f, Offset(w * 0.62f, h * 0.32f))

        // Maleńka chatka ze świecącym oknem po lewej
        drawRect(Color(0xFFD7A86E), Offset(w * 0.31f, h * 0.45f), Size(w * 0.18f, h * 0.13f))
        drawRect(CozyOutline, Offset(w * 0.31f, h * 0.45f), Size(w * 0.18f, h * 0.13f), style = Stroke(sw * 0.45f))
        val roof = Path().apply {
            moveTo(w * 0.28f, h * 0.45f); lineTo(w * 0.40f, h * 0.36f); lineTo(w * 0.52f, h * 0.45f); close()
        }
        drawPath(roof, Color(0xFFFFFFFF))
        drawPath(roof, CozyOutline, style = Stroke(sw * 0.5f, join = StrokeJoin.Round))
        drawRect(Color(0xFFFFE082), Offset(w * 0.37f, h * 0.48f), Size(w * 0.06f, h * 0.06f))

        // Płatki śniegu w kuli
        listOf(
            Offset(w * 0.36f, h * 0.25f), Offset(w * 0.52f, h * 0.22f),
            Offset(w * 0.67f, h * 0.27f), Offset(w * 0.47f, h * 0.34f),
            Offset(w * 0.29f, h * 0.35f), Offset(w * 0.71f, h * 0.40f)
        ).forEach { drawCircle(Color(0xEEFFFFFF), w * 0.014f, it) }
    }

    // Szklane refleksy i obrys kuli
    drawArc(
        color = Color(0xAAFFFFFF),
        startAngle = 200f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(globeCenter.x - globeR * 0.80f, globeCenter.y - globeR * 0.80f),
        size = Size(globeR * 1.60f, globeR * 1.60f),
        style = Stroke(sw * 1.25f, cap = StrokeCap.Round)
    )
    drawCircle(CozySpecular, w * 0.025f, Offset(globeCenter.x - globeR * 0.48f, globeCenter.y - globeR * 0.52f))
    drawCircle(CozyOutline, globeR, globeCenter, style = Stroke(sw))

    // Ciepła drewniana podstawa kuli ze złotą tabliczką
    val base = Path().apply {
        moveTo(w * 0.28f, h * 0.70f)
        lineTo(w * 0.72f, h * 0.70f)
        lineTo(w * 0.78f, h * 0.85f)
        quadraticTo(w * 0.50f, h * 0.88f, w * 0.22f, h * 0.85f)
        close()
    }
    drawPath(base, brush = Brush.horizontalGradient(listOf(Color(0xFFD68D45), Color(0xFF9E5A23), Color(0xFF6B3611))))
    drawPath(base, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300))),
        topLeft = Offset(w * 0.40f, h * 0.75f),
        size = Size(w * 0.20f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
    drawRoundRect(CozyOutline, Offset(w * 0.40f, h * 0.75f), Size(w * 0.20f, h * 0.07f), CornerRadius(w * 0.02f, w * 0.02f), style = Stroke(sw * 0.55f))
}

// ============================================================================
// 3. KWIACIARNIA RÓŻANA — 12 NOWYCH PRZEDMIOTÓW
// ============================================================================

internal fun DrawScope.drawFlowerSeed() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Torebka z nasionami kraft/złota lekko pochylona
    rotate(-10f, pivot = Offset(w * 0.46f, h * 0.48f)) {
        val packet = Path().apply {
            addRoundRect(RoundRect(w * 0.22f, h * 0.16f, w * 0.70f, h * 0.78f, CornerRadius(w * 0.05f, w * 0.05f)))
        }
        drawPath(
            packet,
            brush = Brush.verticalGradient(listOf(Color(0xFFFBE3B5), Color(0xFFE6B875), Color(0xFFC48B45)))
        )
        // Górna ząbkowana/zgrzana listwa paczuszki
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFEFC8), Color(0xFFD9A15B))),
            topLeft = Offset(w * 0.22f, h * 0.16f),
            size = Size(w * 0.48f, h * 0.09f)
        )
        drawLine(CozyOutline, Offset(w * 0.22f, h * 0.25f), Offset(w * 0.70f, h * 0.25f), sw * 0.65f)
        drawPath(packet, color = CozyOutline, style = Stroke(sw))

        // Kremowa etykieta z różowym sercem/kwiatkiem
        drawRoundRect(
            color = Color(0xFFFFFBF4),
            topLeft = Offset(w * 0.28f, h * 0.32f),
            size = Size(w * 0.36f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = Color(0xFF9E5A23),
            topLeft = Offset(w * 0.28f, h * 0.32f),
            size = Size(w * 0.36f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = Stroke(sw * 0.5f)
        )
        val heart = drawHeartPath(Offset(w * 0.46f, h * 0.48f), w * 0.18f, h * 0.16f)
        drawPath(heart, brush = Brush.radialGradient(listOf(Color(0xFFFF9EC4), Color(0xFFEC407A)), center = Offset(w * 0.43f, h * 0.44f), radius = w * 0.14f))
        drawPath(heart, color = CozyOutline, style = Stroke(sw * 0.6f, join = StrokeJoin.Round))
        drawLine(CozySpecular, Offset(w * 0.27f, h * 0.29f), Offset(w * 0.27f, h * 0.68f), sw * 0.8f, StrokeCap.Round)
    }

    // Dwa błyszczące nasionka na pierwszym planie po prawej
    fun drawSeedGrain(cx: Float, cy: Float, angle: Float) {
        rotate(angle, pivot = Offset(cx, cy)) {
            val seed = Path().apply {
                moveTo(cx, cy - h * 0.08f)
                cubicTo(cx + w * 0.07f, cy, cx + w * 0.055f, cy + h * 0.08f, cx, cy + h * 0.08f)
                cubicTo(cx - w * 0.055f, cy + h * 0.08f, cx - w * 0.07f, cy, cx, cy - h * 0.08f)
                close()
            }
            drawPath(seed, brush = Brush.radialGradient(listOf(Color(0xFFFFE082), Color(0xFFB87333), Color(0xFF5D3411)), center = Offset(cx - w * 0.015f, cy - h * 0.02f), radius = w * 0.09f))
            drawPath(seed, color = CozyOutline, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))
            drawCircle(CozySpecular, w * 0.013f, Offset(cx - w * 0.016f, cy - h * 0.015f))
        }
    }
    drawSeedGrain(w * 0.68f, h * 0.76f, -20f)
    drawSeedGrain(w * 0.80f, h * 0.72f, 18f)
}

internal fun DrawScope.drawFlowerSprout() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Kopczyk żyznej ziemi
    val soil = Path().apply {
        moveTo(w * 0.20f, h * 0.82f)
        cubicTo(w * 0.24f, h * 0.63f, w * 0.76f, h * 0.63f, w * 0.80f, h * 0.82f)
        quadraticTo(w * 0.50f, h * 0.88f, w * 0.20f, h * 0.82f)
        close()
    }
    drawPath(soil, brush = Brush.radialGradient(listOf(Color(0xFF9C6644), Color(0xFF6B3E26), Color(0xFF422110)), center = Offset(w * 0.45f, h * 0.70f), radius = w * 0.36f))
    drawPath(soil, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Świeża zielona łodyżka
    val stem = Path().apply {
        moveTo(w * 0.50f, h * 0.70f)
        quadraticTo(w * 0.48f, h * 0.48f, w * 0.50f, h * 0.38f)
    }
    drawPath(stem, color = CozyOutline, style = Stroke(sw * 2.2f, cap = StrokeCap.Round))
    drawPath(stem, color = Color(0xFF66CC3F), style = Stroke(sw * 1.25f, cap = StrokeCap.Round))

    // Dwa soczyste listki
    drawSimpleLeaf(Offset(w * 0.50f, h * 0.42f), Offset(w * 0.20f, h * 0.24f), w * 0.11f, Color(0xFFC5F766), Color(0xFF399E2C), sw)
    drawSimpleLeaf(Offset(w * 0.50f, h * 0.40f), Offset(w * 0.80f, h * 0.22f), -w * 0.11f, Color(0xFFB3F056), Color(0xFF2D8524), sw)

    // Błyszcząca kropelka rosy na lewym listku
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, Color(0xFF81D4FA), Color(0xFF0288D1)), center = Offset(w * 0.32f, h * 0.28f), radius = w * 0.055f),
        radius = w * 0.040f,
        center = Offset(w * 0.33f, h * 0.29f)
    )
    drawCircle(CozyOutline, w * 0.040f, Offset(w * 0.33f, h * 0.29f), style = Stroke(sw * 0.5f))
    drawCircle(CozySpecular, w * 0.014f, Offset(w * 0.315f, h * 0.275f))
}

internal fun DrawScope.drawFlowerDaisy() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Łodyga z dwoma listkami
    val stem = Path().apply {
        moveTo(w * 0.50f, h * 0.84f)
        quadraticTo(w * 0.46f, h * 0.62f, w * 0.50f, h * 0.40f)
    }
    drawPath(stem, color = CozyOutline, style = Stroke(sw * 2.1f, cap = StrokeCap.Round))
    drawPath(stem, color = Color(0xFF56B830), style = Stroke(sw * 1.2f, cap = StrokeCap.Round))

    drawSimpleLeaf(Offset(w * 0.48f, h * 0.72f), Offset(w * 0.23f, h * 0.60f), w * 0.07f, Color(0xFFA7EA48), Color(0xFF2E8B28), sw)
    drawSimpleLeaf(Offset(w * 0.48f, h * 0.66f), Offset(w * 0.74f, h * 0.55f), -w * 0.07f, Color(0xFF9BE647), Color(0xFF2D8524), sw)

    // Piękna biała stokrotka ze słonecznym środkiem
    drawGlossyDaisyFlower(
        center = Offset(w * 0.50f, h * 0.36f),
        r = w * 0.27f,
        petalColor = Color(0xFFFFFFFF),
        petalShadow = Color(0xFFEDE6F2),
        centerLight = Color(0xFFFFF59D),
        centerDark = Color(0xFFF59E0B),
        sw = sw,
        petalCount = 10
    )
}

internal fun DrawScope.drawFlowerTulip() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Łodyga
    val stem = Path().apply {
        moveTo(w * 0.50f, h * 0.85f)
        quadraticTo(w * 0.48f, h * 0.66f, w * 0.50f, h * 0.48f)
    }
    drawPath(stem, color = CozyOutline, style = Stroke(sw * 2.1f, cap = StrokeCap.Round))
    drawPath(stem, color = Color(0xFF4CAF50), style = Stroke(sw * 1.2f, cap = StrokeCap.Round))

    // Długie smukłe liście tulipana
    drawSimpleLeaf(Offset(w * 0.49f, h * 0.84f), Offset(w * 0.20f, h * 0.46f), w * 0.08f, Color(0xFF9BE647), Color(0xFF2D8524), sw)
    drawSimpleLeaf(Offset(w * 0.51f, h * 0.84f), Offset(w * 0.80f, h * 0.48f), -w * 0.08f, Color(0xFF8BE042), Color(0xFF256E1A), sw)

    // Tylny środkowy płatek tulipana
    val backPetal = Path().apply {
        moveTo(w * 0.35f, h * 0.35f)
        cubicTo(w * 0.38f, h * 0.14f, w * 0.62f, h * 0.14f, w * 0.65f, h * 0.35f)
        close()
    }
    drawPath(backPetal, brush = Brush.verticalGradient(listOf(Color(0xFFFF758F), Color(0xFFD9264E))))
    drawPath(backPetal, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Boczny lewy i prawy płatek
    val leftPetal = Path().apply {
        moveTo(w * 0.50f, h * 0.54f)
        cubicTo(w * 0.24f, h * 0.52f, w * 0.22f, h * 0.24f, w * 0.34f, h * 0.17f)
        cubicTo(w * 0.45f, h * 0.24f, w * 0.50f, h * 0.38f, w * 0.50f, h * 0.54f)
        close()
    }
    val rightPetal = Path().apply {
        moveTo(w * 0.50f, h * 0.54f)
        cubicTo(w * 0.76f, h * 0.52f, w * 0.78f, h * 0.24f, w * 0.66f, h * 0.17f)
        cubicTo(w * 0.55f, h * 0.24f, w * 0.50f, h * 0.38f, w * 0.50f, h * 0.54f)
        close()
    }
    drawPath(leftPetal, brush = Brush.radialGradient(listOf(Color(0xFFFFB3C6), Color(0xFFFF5C8A), Color(0xFFD9265E)), center = Offset(w * 0.34f, h * 0.32f), radius = w * 0.30f))
    drawPath(rightPetal, brush = Brush.radialGradient(listOf(Color(0xFFFF9EB8), Color(0xFFF54778), Color(0xFFC2184E)), center = Offset(w * 0.64f, h * 0.32f), radius = w * 0.30f))
    drawPath(leftPetal, color = CozyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
    drawPath(rightPetal, color = CozyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Środkowy wypukły płatek z przodu
    val frontPetal = Path().apply {
        moveTo(w * 0.50f, h * 0.55f)
        cubicTo(w * 0.34f, h * 0.52f, w * 0.34f, h * 0.26f, w * 0.50f, h * 0.19f)
        cubicTo(w * 0.66f, h * 0.26f, w * 0.66f, h * 0.52f, w * 0.50f, h * 0.55f)
        close()
    }
    drawPath(frontPetal, brush = Brush.radialGradient(listOf(Color(0xFFFFD6E0), Color(0xFFFF6E96), Color(0xFFD81B60)), center = Offset(w * 0.45f, h * 0.30f), radius = w * 0.28f))
    drawPath(frontPetal, color = CozyOutline, style = Stroke(sw * 0.95f, join = StrokeJoin.Round))
    drawOval(CozySpecular, Offset(w * 0.42f, h * 0.27f), Size(w * 0.06f, h * 0.12f))
}

internal fun DrawScope.drawFlowerLavender() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    val angles = listOf(-18f, -9f, 0f, 9f, 18f)
    angles.forEachIndexed { idx, deg ->
        rotate(deg, pivot = Offset(w * 0.50f, h * 0.64f)) {
            val sx = w * 0.50f
            // Zielona łodyżka
            drawLine(Color(0xFF4CA64C), Offset(sx, h * 0.85f), Offset(sx, h * 0.22f), sw * 1.1f, StrokeCap.Round)
            // Kłoski fioletowej lawendy
            val topY = if (idx == 2) 0.15f else 0.19f
            for (k in 0..4) {
                val fy = h * (topY + k * 0.068f)
                val budR = w * (0.036f + k * 0.004f)
                val shiftX = if (k % 2 == 0) -w * 0.018f else w * 0.018f
                drawCircle(CozyOutline, budR + sw * 0.35f, Offset(sx + shiftX, fy))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFE0B3FF), Color(0xFF9C4DCC), Color(0xFF5E239D)), center = Offset(sx + shiftX - budR * 0.2f, fy - budR * 0.2f), radius = (budR * 1.4f).coerceAtLeast(1f)),
                    radius = budR,
                    center = Offset(sx + shiftX, fy)
                )
            }
            drawCircle(CozySpecular, w * 0.012f, Offset(sx - w * 0.015f, h * (topY + 0.05f)))
        }
    }

    // Kremowa wstążka z kokardką wiążąca bukiecik lawendy
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFEBDCCB))),
        topLeft = Offset(w * 0.40f, h * 0.59f),
        size = Size(w * 0.20f, h * 0.065f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(CozyOutline, Offset(w * 0.40f, h * 0.59f), Size(w * 0.20f, h * 0.065f), CornerRadius(w * 0.03f, w * 0.03f), style = Stroke(sw * 0.7f))
    drawCozyBow(Offset(w * 0.50f, h * 0.62f), w * 0.14f, h * 0.075f, Color(0xFFFFFFFF), Color(0xFFFFF3E0), Color(0xFFD9C0A3), sw)
}

internal fun DrawScope.drawFlowerSunflower() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Gruba łodyga + bujne liście
    val stem = Path().apply {
        moveTo(w * 0.50f, h * 0.85f)
        quadraticTo(w * 0.48f, h * 0.68f, w * 0.50f, h * 0.46f)
    }
    drawPath(stem, color = CozyOutline, style = Stroke(sw * 2.5f, cap = StrokeCap.Round))
    drawPath(stem, color = Color(0xFF4CAF50), style = Stroke(sw * 1.5f, cap = StrokeCap.Round))

    drawSimpleLeaf(Offset(w * 0.49f, h * 0.76f), Offset(w * 0.21f, h * 0.63f), w * 0.09f, Color(0xFF9BE647), Color(0xFF2D8524), sw)
    drawSimpleLeaf(Offset(w * 0.51f, h * 0.72f), Offset(w * 0.78f, h * 0.60f), -w * 0.09f, Color(0xFF8BE042), Color(0xFF256E1A), sw)

    // Głowa słonecznika: tylne ciemniejsze złote płatki + przednie jasne
    val center = Offset(w * 0.50f, h * 0.38f)
    val petalR = w * 0.30f
    for (layer in 0..1) {
        val count = 12
        val offsetDeg = if (layer == 0) 15f else 0f
        for (i in 0 until count) {
            rotate(i * (360f / count) + offsetDeg, pivot = center) {
                val p = Path().apply {
                    moveTo(center.x, center.y - petalR * 0.40f)
                    quadraticTo(center.x - petalR * 0.16f, center.y - petalR * 0.75f, center.x, center.y - petalR)
                    quadraticTo(center.x + petalR * 0.16f, center.y - petalR * 0.75f, center.x, center.y - petalR * 0.40f)
                    close()
                }
                drawPath(
                    p,
                    brush = if (layer == 0) {
                        Brush.verticalGradient(listOf(Color(0xFFFFB300), Color(0xFFE67E00)), startY = center.y - petalR, endY = center.y)
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFD54F), Color(0xFFF59E0B)), startY = center.y - petalR, endY = center.y)
                    }
                )
                drawPath(p, color = CozyOutline, style = Stroke(sw * 0.5f, join = StrokeJoin.Round))
            }
        }
    }

    // Ciepły brązowy środek z teksturą ziaren
    val diskR = w * 0.155f
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF9E5A23), Color(0xFF5D3212), Color(0xFF3E1E08)), center = Offset(center.x - diskR * 0.25f, center.y - diskR * 0.25f), radius = (diskR * 1.35f).coerceAtLeast(1f)),
        radius = diskR,
        center = center
    )
    drawCircle(CozyOutline, diskR, center, style = Stroke(sw * 0.9f))
    for (i in 0 until 6) {
        val a = i * (PI / 3.0).toFloat()
        drawCircle(Color(0x66FFD54F), w * 0.015f, Offset(center.x + cos(a) * diskR * 0.48f, center.y + sin(a) * diskR * 0.48f))
    }
    drawCircle(CozySpecular, w * 0.022f, Offset(center.x - diskR * 0.38f, center.y - diskR * 0.38f))
}

internal fun DrawScope.drawFlowerRose() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Szmaragdowe liście i łodyżka
    val stem = Path().apply {
        moveTo(w * 0.50f, h * 0.85f)
        quadraticTo(w * 0.47f, h * 0.68f, w * 0.50f, h * 0.52f)
    }
    drawPath(stem, color = CozyOutline, style = Stroke(sw * 2.1f, cap = StrokeCap.Round))
    drawPath(stem, color = Color(0xFF2E8B57), style = Stroke(sw * 1.2f, cap = StrokeCap.Round))

    drawSimpleLeaf(Offset(w * 0.49f, h * 0.62f), Offset(w * 0.17f, h * 0.49f), w * 0.085f, Color(0xFF66CC66), Color(0xFF1B5E20), sw)
    drawSimpleLeaf(Offset(w * 0.51f, h * 0.64f), Offset(w * 0.83f, h * 0.51f), -w * 0.085f, Color(0xFF52B788), Color(0xFF1B4332), sw)
    drawSimpleLeaf(Offset(w * 0.50f, h * 0.76f), Offset(w * 0.28f, h * 0.72f), w * 0.06f, Color(0xFF52B788), Color(0xFF1B4332), sw)

    // Aksamitna różowo-czerwona róża
    drawGlossyRoseBloom(
        center = Offset(w * 0.50f, h * 0.39f),
        r = w * 0.27f,
        lightColor = Color(0xFFFF9EBB),
        midColor = Color(0xFFE91E63),
        darkColor = Color(0xFF9E0B3B),
        sw = sw
    )
}

internal fun DrawScope.drawFlowerPeony() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Zielone listki pod piwonią
    drawSimpleLeaf(Offset(w * 0.44f, h * 0.64f), Offset(w * 0.15f, h * 0.58f), w * 0.08f, Color(0xFF81C784), Color(0xFF2E7D32), sw)
    drawSimpleLeaf(Offset(w * 0.56f, h * 0.64f), Offset(w * 0.85f, h * 0.58f), -w * 0.08f, Color(0xFF81C784), Color(0xFF2E7D32), sw)
    drawSimpleLeaf(Offset(w * 0.50f, h * 0.66f), Offset(w * 0.50f, h * 0.85f), w * 0.06f, Color(0xFF66BB6A), Color(0xFF1B5E20), sw)

    val center = Offset(w * 0.50f, h * 0.45f)
    // Zewnętrzna warstwa falowanych płatków (jasny róż)
    for (i in 0 until 8) {
        val a = i * (PI / 4.0).toFloat()
        val px = center.x + cos(a) * w * 0.21f
        val py = center.y + sin(a) * h * 0.18f
        drawCircle(CozyOutline, w * 0.145f + sw * 0.55f, Offset(px, py))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF0F5), Color(0xFFFFB3C6), Color(0xFFF06292)), center = Offset(px - w * 0.03f, py - h * 0.03f), radius = w * 0.18f),
            radius = w * 0.145f,
            center = Offset(px, py)
        )
    }

    // Środkowa warstwa puszystych kremowo-różowych płatków
    for (i in 0 until 6) {
        val a = (i * 60f + 25f) * (PI / 180f).toFloat()
        val px = center.x + cos(a) * w * 0.12f
        val py = center.y + sin(a) * h * 0.10f
        drawCircle(CozyOutline, w * 0.115f + sw * 0.45f, Offset(px, py))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFD6E0), Color(0xFFF48FB1)), center = Offset(px - w * 0.02f, py - h * 0.02f), radius = w * 0.14f),
            radius = w * 0.115f,
            center = Offset(px, py)
        )
    }

    // Złocisty środek piwonii z refleksami
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFF59E0B)), center = Offset(center.x - w * 0.02f, center.y - h * 0.02f), radius = w * 0.11f),
        radius = w * 0.082f,
        center = center
    )
    drawCircle(CozyOutline, w * 0.082f, center, style = Stroke(sw * 0.65f))
    drawCircle(CozySpecular, w * 0.026f, Offset(w * 0.40f, h * 0.34f))
}

internal fun DrawScope.drawFlowerOrchid() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Pastelowo-miętowa doniczka
    val pot = Path().apply {
        moveTo(w * 0.32f, h * 0.62f)
        lineTo(w * 0.68f, h * 0.62f)
        lineTo(w * 0.63f, h * 0.85f)
        quadraticTo(w * 0.50f, h * 0.88f, w * 0.37f, h * 0.85f)
        close()
    }
    drawPath(pot, brush = Brush.horizontalGradient(listOf(Color(0xFFD6FFF0), Color(0xFF9AE6C8), Color(0xFF5FB89A))))
    drawPath(pot, color = CozyOutline, style = Stroke(sw * 0.95f, join = StrokeJoin.Round))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE6FFF6), Color(0xFF7FD4B4))),
        topLeft = Offset(w * 0.29f, h * 0.57f),
        size = Size(w * 0.42f, h * 0.075f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(CozyOutline, Offset(w * 0.29f, h * 0.57f), Size(w * 0.42f, h * 0.075f), CornerRadius(w * 0.03f, w * 0.03f), style = Stroke(sw * 0.85f))

    // Szerokie liście storczyka u podstawy
    drawSimpleLeaf(Offset(w * 0.47f, h * 0.58f), Offset(w * 0.24f, h * 0.50f), w * 0.06f, Color(0xFF7AD640), Color(0xFF256E1A), sw)
    drawSimpleLeaf(Offset(w * 0.53f, h * 0.58f), Offset(w * 0.76f, h * 0.51f), -w * 0.06f, Color(0xFF66CC3F), Color(0xFF1D6618), sw)

    // Wygięty pęd storczyka
    val stem = Path().apply {
        moveTo(w * 0.50f, h * 0.58f)
        cubicTo(w * 0.48f, h * 0.38f, w * 0.40f, h * 0.24f, w * 0.64f, h * 0.20f)
    }
    drawPath(stem, color = CozyOutline, style = Stroke(sw * 1.6f, cap = StrokeCap.Round))
    drawPath(stem, color = Color(0xFF4CAF50), style = Stroke(sw * 0.9f, cap = StrokeCap.Round))

    fun drawOrchidBloom(cx: Float, cy: Float, r: Float) {
        val c = Offset(cx, cy)
        // 5 białych płatków
        for (i in 0 until 5) {
            val deg = i * 72f - 90f
            rotate(deg, pivot = c) {
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFCE4EC))),
                    topLeft = Offset(cx - r * 0.35f, cy - r * 0.98f),
                    size = Size(r * 0.70f, r * 0.75f)
                )
                drawOval(CozyOutline, Offset(cx - r * 0.35f, cy - r * 0.98f), Size(r * 0.70f, r * 0.75f), style = Stroke(sw * 0.5f))
            }
        }
        // Fuksjowa warżka w środku
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFF80AB), Color(0xFFC2185B)), center = Offset(cx, cy), radius = (r * 0.4f).coerceAtLeast(1f)),
            radius = r * 0.34f,
            center = c
        )
        drawCircle(CozyOutline, r * 0.34f, c, style = Stroke(sw * 0.45f))
        drawCircle(Color(0xFFFFEB3B), r * 0.11f, c)
    }

    drawOrchidBloom(w * 0.42f, h * 0.39f, w * 0.13f)
    drawOrchidBloom(w * 0.58f, h * 0.29f, w * 0.13f)
    drawOrchidBloom(w * 0.68f, h * 0.21f, w * 0.105f)
}

internal fun DrawScope.drawFlowerCrown() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    val center = Offset(w * 0.50f, h * 0.52f)

    // Pleciony wianek z gałązek i zieleni (perspektywa 2.5D lekko spłaszczona)
    drawOval(
        color = CozyOutline,
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.68f, h * 0.44f),
        style = Stroke(w * 0.11f + sw * 1.4f)
    )
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFF66BB6A), Color(0xFF2E7D32))),
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.68f, h * 0.44f),
        style = Stroke(w * 0.10f)
    )

    // Listki dookoła korony
    val leafSpots = listOf(
        Offset(w * 0.20f, h * 0.42f) to Offset(w * 0.10f, h * 0.33f),
        Offset(w * 0.80f, h * 0.42f) to Offset(w * 0.90f, h * 0.33f),
        Offset(w * 0.30f, h * 0.69f) to Offset(w * 0.18f, h * 0.77f),
        Offset(w * 0.70f, h * 0.69f) to Offset(w * 0.82f, h * 0.77f)
    )
    leafSpots.forEach { (b, t) ->
        drawSimpleLeaf(b, t, w * 0.055f, Color(0xFF9BE647), Color(0xFF2D8524), sw)
    }

    // Kwiaty na koronie: 3 różowe róże + 2 białe stokrotki
    drawGlossyRoseBloom(Offset(w * 0.50f, h * 0.28f), w * 0.135f, Color(0xFFFFB3C6), Color(0xFFEC407A), Color(0xFFAD1457), sw)
    drawGlossyRoseBloom(Offset(w * 0.23f, h * 0.54f), w * 0.12f, Color(0xFFFFC1D3), Color(0xFFF06292), Color(0xFFC2185B), sw)
    drawGlossyRoseBloom(Offset(w * 0.77f, h * 0.54f), w * 0.12f, Color(0xFFFFC1D3), Color(0xFFF06292), Color(0xFFC2185B), sw)
    drawGlossyDaisyFlower(Offset(w * 0.36f, h * 0.69f), w * 0.105f, Color.White, Color(0xFFF3E5F5), Color(0xFFFFF59D), Color(0xFFF59E0B), sw)
    drawGlossyDaisyFlower(Offset(w * 0.64f, h * 0.69f), w * 0.105f, Color.White, Color(0xFFF3E5F5), Color(0xFFFFF59D), Color(0xFFF59E0B), sw)
    drawGlossyRoseBloom(Offset(w * 0.50f, h * 0.72f), w * 0.125f, Color(0xFFFFD6E0), Color(0xFFFF6E96), Color(0xFFD81B60), sw)
}

internal fun DrawScope.drawFlowerBasket() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Tylny wiklinowy pałąk kosza
    drawArc(CozyOutline, 180f, 180f, false, Offset(w * 0.22f, h * 0.14f), Size(w * 0.56f, h * 0.56f), style = Stroke(sw * 2.8f, cap = StrokeCap.Round))
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFF3B76B), Color(0xFFB56A28))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.22f, h * 0.14f),
        size = Size(w * 0.56f, h * 0.56f),
        style = Stroke(sw * 1.85f, cap = StrokeCap.Round)
    )

    // Bujna zieleń i kwiaty wystające z kosza
    drawSimpleLeaf(Offset(w * 0.30f, h * 0.44f), Offset(w * 0.14f, h * 0.32f), w * 0.06f, Color(0xFF9BE647), Color(0xFF2D8524), sw)
    drawSimpleLeaf(Offset(w * 0.70f, h * 0.44f), Offset(w * 0.86f, h * 0.32f), -w * 0.06f, Color(0xFF9BE647), Color(0xFF2D8524), sw)
    // Gałązki lawendy
    drawCircle(Color(0xFF9C4DCC), w * 0.055f, Offset(w * 0.27f, h * 0.35f))
    drawCircle(CozyOutline, w * 0.055f, Offset(w * 0.27f, h * 0.35f), style = Stroke(sw * 0.55f))
    drawCircle(Color(0xFF9C4DCC), w * 0.055f, Offset(w * 0.73f, h * 0.35f))
    drawCircle(CozyOutline, w * 0.055f, Offset(w * 0.73f, h * 0.35f), style = Stroke(sw * 0.55f))

    // Róże i słonecznik w środku
    drawGlossyRoseBloom(Offset(w * 0.36f, h * 0.42f), w * 0.125f, Color(0xFFFFB3C6), Color(0xFFEC407A), Color(0xFFAD1457), sw)
    drawGlossyRoseBloom(Offset(w * 0.64f, h * 0.42f), w * 0.125f, Color(0xFFFFC1D3), Color(0xFFF06292), Color(0xFFC2185B), sw)
    drawGlossyDaisyFlower(Offset(w * 0.50f, h * 0.36f), w * 0.135f, Color(0xFFFFEA00), Color(0xFFF59E0B), Color(0xFF795548), Color(0xFF3E2723), sw)
    drawGlossyRoseBloom(Offset(w * 0.50f, h * 0.47f), w * 0.12f, Color(0xFFFFD6E0), Color(0xFFFF6E96), Color(0xFFD81B60), sw)

    // Wiklinowy kosz na dole
    val basketBody = Path().apply {
        moveTo(w * 0.16f, h * 0.50f)
        lineTo(w * 0.84f, h * 0.50f)
        lineTo(w * 0.75f, h * 0.83f)
        quadraticTo(w * 0.50f, h * 0.88f, w * 0.25f, h * 0.83f)
        close()
    }
    drawPath(basketBody, brush = Brush.horizontalGradient(listOf(Color(0xFFE6AC6C), Color(0xFFC87D32), Color(0xFF8C4C1C))))
    clipPath(basketBody) {
        for (row in 1..2) {
            val ry = h * (0.50f + row * 0.11f)
            drawLine(Color(0x664A2511), Offset(w * 0.16f, ry), Offset(w * 0.84f, ry), sw * 0.7f)
        }
        for (col in 1..4) {
            val cx = w * (0.16f + col * 0.136f)
            drawLine(Color(0x554A2511), Offset(cx, h * 0.50f), Offset(cx, h * 0.86f), sw * 0.6f)
        }
    }
    drawPath(basketBody, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Gruba pleciona obręcz kosza
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD691), Color(0xFFC87D32))),
        topLeft = Offset(w * 0.13f, h * 0.46f),
        size = Size(w * 0.74f, h * 0.085f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(CozyOutline, Offset(w * 0.13f, h * 0.46f), Size(w * 0.74f, h * 0.085f), CornerRadius(w * 0.04f, w * 0.04f), style = Stroke(sw * 0.85f))
}

internal fun DrawScope.drawBridalBouquet() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()

    // Królewska złota poświata za bukietem
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x66FFE082), Color(0x22FF80AB), Color.Transparent), center = Offset(w * 0.50f, h * 0.42f), radius = w * 0.46f),
        radius = w * 0.46f,
        center = Offset(w * 0.50f, h * 0.42f)
    )

    // Szmaragdowe liście wachlarzem w tle
    drawSimpleLeaf(Offset(w * 0.36f, h * 0.45f), Offset(w * 0.12f, h * 0.33f), w * 0.07f, Color(0xFF81E68C), Color(0xFF1B5E20), sw)
    drawSimpleLeaf(Offset(w * 0.64f, h * 0.45f), Offset(w * 0.88f, h * 0.33f), -w * 0.07f, Color(0xFF81E68C), Color(0xFF1B5E20), sw)
    drawSimpleLeaf(Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.11f), w * 0.06f, Color(0xFF81E68C), Color(0xFF1B5E20), sw)

    // Luksusowy satynowy rożek / owinięcie bukietu (kość słoniowa + złota lamówka)
    val wrap = Path().apply {
        moveTo(w * 0.28f, h * 0.46f)
        lineTo(w * 0.72f, h * 0.46f)
        lineTo(w * 0.57f, h * 0.84f)
        quadraticTo(w * 0.50f, h * 0.88f, w * 0.43f, h * 0.84f)
        close()
    }
    drawPath(wrap, brush = Brush.horizontalGradient(listOf(Color(0xFFFFFBF4), Color(0xFFFFE4EC), Color(0xFFF3CED8))))
    drawPath(wrap, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Koronkowy / perłowy brzeg pod kwiatami + złota wstążka
    drawCozyBow(
        center = Offset(w * 0.50f, h * 0.62f),
        wingW = w * 0.22f,
        wingH = h * 0.11f,
        lightColor = Color(0xFFFFE5F0),
        midColor = Color(0xFFFF9EC4),
        darkColor = Color(0xFFD85B8E),
        sw = sw
    )

    // Bogaty bukiet róż i kremowo-różowych piwonii
    drawGlossyRoseBloom(Offset(w * 0.31f, h * 0.37f), w * 0.135f, Color(0xFFFFF0F5), Color(0xFFFF9EC4), Color(0xFFD94A80), sw)
    drawGlossyRoseBloom(Offset(w * 0.69f, h * 0.37f), w * 0.135f, Color(0xFFFFF0F5), Color(0xFFFF9EC4), Color(0xFFD94A80), sw)
    drawGlossyRoseBloom(Offset(w * 0.50f, h * 0.24f), w * 0.145f, Color(0xFFFFFFFF), Color(0xFFFFD6E4), Color(0xFFF06292), sw)
    drawGlossyRoseBloom(Offset(w * 0.41f, h * 0.42f), w * 0.135f, Color(0xFFFFD6E0), Color(0xFFFF7597), Color(0xFFC2185B), sw)
    drawGlossyRoseBloom(Offset(w * 0.59f, h * 0.42f), w * 0.135f, Color(0xFFFFF8FA), Color(0xFFFFB3C6), Color(0xFFEC407A), sw)

    // Lśniące białe perełki wplecione między kwiaty
    listOf(
        Offset(w * 0.24f, h * 0.45f),
        Offset(w * 0.50f, h * 0.37f),
        Offset(w * 0.76f, h * 0.45f),
        Offset(w * 0.36f, h * 0.26f),
        Offset(w * 0.64f, h * 0.26f)
    ).forEach { p ->
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE8EAF6)), center = Offset(p.x - w * 0.008f, p.y - w * 0.008f), radius = w * 0.032f),
            radius = w * 0.025f,
            center = p
        )
        drawCircle(CozyOutline, w * 0.025f, p, style = Stroke(sw * 0.45f))
    }

    // Złote gwiazdki blasku wokół Królewskiego Bukietu
    drawCozyStar4(Offset(w * 0.17f, h * 0.22f), w * 0.075f, w * 0.028f, fillColor = Color(0xFFFFF59D), strokeColor = Color(0xFFFFB300), strokeWidth = sw * 0.35f)
    drawCozyStar4(Offset(w * 0.83f, h * 0.20f), w * 0.085f, w * 0.032f, fillColor = Color(0xFFFFF59D), strokeColor = Color(0xFFFFB300), strokeWidth = sw * 0.35f)
    drawCozyStar4(Offset(w * 0.82f, h * 0.70f), w * 0.06f, w * 0.022f, fillColor = Color.White, strokeColor = Color(0xFFFFCA28), strokeWidth = sw * 0.3f)
}

// ============================================================================
// 4. GENERATOR — ZŁOTA KONEWKA ("gen_watering_can")
// ============================================================================

internal fun DrawScope.drawGoldenWateringCan() {
    val w = size.width
    val h = size.height
    val sw = (size.minDimension * 0.038f).coerceAtLeast(1.5f)

    // Miękki cień
    drawOval(Color(0x323A1D08), Offset(w * 0.18f, h * 0.78f), Size(w * 0.64f, h * 0.14f))

    // Rączka z różowego złota po prawej/górze
    drawArc(
        color = CozyOutline,
        startAngle = -110f,
        sweepAngle = 205f,
        useCenter = false,
        topLeft = Offset(w * 0.42f, h * 0.18f),
        size = Size(w * 0.40f, h * 0.50f),
        style = Stroke(sw * 2.4f, cap = StrokeCap.Round)
    )
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD1DC), Color(0xFFE8998D), Color(0xFFB76E79))),
        startAngle = -110f,
        sweepAngle = 205f,
        useCenter = false,
        topLeft = Offset(w * 0.42f, h * 0.18f),
        size = Size(w * 0.40f, h * 0.50f),
        style = Stroke(sw * 1.45f, cap = StrokeCap.Round)
    )

    // Dzióbek konewki po lewej
    val spout = Path().apply {
        moveTo(w * 0.34f, h * 0.66f)
        lineTo(w * 0.14f, h * 0.40f)
        lineTo(w * 0.21f, h * 0.35f)
        lineTo(w * 0.39f, h * 0.53f)
        close()
    }
    drawPath(spout, brush = Brush.verticalGradient(listOf(Color(0xFFD6FFF0), Color(0xFF7BE0B8), Color(0xFF39A87E))))
    drawPath(spout, color = CozyOutline, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Sitko (różyczka) z różowego złota na końcu dzióbka
    rotate(-35f, pivot = Offset(w * 0.15f, h * 0.35f)) {
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFFE4EC), Color(0xFFE8998D), Color(0xFFA65360)), center = Offset(w * 0.14f, h * 0.34f), radius = w * 0.10f),
            topLeft = Offset(w * 0.08f, h * 0.29f),
            size = Size(w * 0.13f, h * 0.13f)
        )
        drawOval(CozyOutline, Offset(w * 0.08f, h * 0.29f), Size(w * 0.13f, h * 0.13f), style = Stroke(sw * 0.8f))
    }

    // Miętowy korpus konewki z rantem z różowego złota
    val canBody = Path().apply {
        moveTo(w * 0.33f, h * 0.42f)
        lineTo(w * 0.69f, h * 0.42f)
        cubicTo(w * 0.72f, h * 0.60f, w * 0.71f, h * 0.78f, w * 0.66f, h * 0.82f)
        quadraticTo(w * 0.51f, h * 0.86f, w * 0.36f, h * 0.82f)
        cubicTo(w * 0.31f, h * 0.78f, w * 0.30f, h * 0.60f, w * 0.33f, h * 0.42f)
        close()
    }
    drawPath(
        canBody,
        brush = Brush.horizontalGradient(listOf(Color(0xFFD6FFF0), Color(0xFF8BE8C5), Color(0xFF47B38B)))
    )
    drawPath(canBody, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Górny kołnierz z różowego złota
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE0E8), Color(0xFFE5989B), Color(0xFFB56576))),
        topLeft = Offset(w * 0.31f, h * 0.36f),
        size = Size(w * 0.40f, h * 0.11f)
    )
    drawOval(CozyOutline, Offset(w * 0.31f, h * 0.36f), Size(w * 0.40f, h * 0.11f), style = Stroke(sw * 0.85f))

    // Uroczy emblemat różowego serduszka na boku konewki
    val heart = drawHeartPath(Offset(w * 0.51f, h * 0.63f), w * 0.16f, h * 0.15f)
    drawPath(heart, brush = Brush.radialGradient(listOf(Color(0xFFFFB3C6), Color(0xFFF06292)), center = Offset(w * 0.48f, h * 0.59f), radius = w * 0.12f))
    drawPath(heart, color = CozyOutline, style = Stroke(sw * 0.65f, join = StrokeJoin.Round))

    // Połysk i błyszcząca kropelka wody przy sitku
    drawLine(CozySpecular, Offset(w * 0.38f, h * 0.51f), Offset(w * 0.38f, h * 0.74f), sw * 1.1f, StrokeCap.Round)
    val drop = Path().apply {
        moveTo(w * 0.12f, h * 0.48f)
        cubicTo(w * 0.16f, h * 0.54f, w * 0.15f, h * 0.59f, w * 0.12f, h * 0.59f)
        cubicTo(w * 0.09f, h * 0.59f, w * 0.08f, h * 0.54f, w * 0.12f, h * 0.48f)
        close()
    }
    drawPath(drop, brush = Brush.verticalGradient(listOf(Color(0xFFE0F7FA), Color(0xFF29B6F6))))
    drawPath(drop, color = CozyOutline, style = Stroke(sw * 0.55f, join = StrokeJoin.Round))
    drawCozyStar4(Offset(w * 0.24f, h * 0.22f), w * 0.065f, w * 0.024f, fillColor = Color(0xFFFFF59D), strokeColor = Color(0xFFFFB300), strokeWidth = sw * 0.3f)
}

// ============================================================================
// 5. PUBLICZNE KOMPONENTY: AVATARY KLIENTÓW, BIEDRONKA, PUCHAR, IKONY DEKORÓW
// ============================================================================

@Composable
fun CustomerAvatarIllustration(
    avatarKey: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        when (avatarKey) {
            "cust_grandma" -> drawAvatarGrandma()
            "cust_cat" -> drawAvatarCat()
            "cust_florist" -> drawAvatarFlorist()
            "cust_baker" -> drawAvatarBaker()
            "cust_elf" -> drawAvatarElf()
            "cust_love" -> drawAvatarLoveEnvelope()
            else -> drawAvatarGrandma()
        }
    }
}

private fun DrawScope.drawAvatarBackdrop(topColor: Color, bottomColor: Color) {
    val r = size.minDimension * 0.46f
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    drawCircle(brush = Brush.verticalGradient(listOf(topColor, bottomColor)), radius = r, center = c)
    drawCircle(color = CozyOutline, radius = r, center = c, style = Stroke(cozyStroke() * 0.85f))
}

private fun DrawScope.drawAvatarGrandma() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    drawAvatarBackdrop(Color(0xFFFFF3E0), Color(0xFFF6D5B0))

    // Ramiona w ciepłym fioletowo-lawendowym szalu
    val shoulders = Path().apply {
        moveTo(w * 0.22f, h * 0.86f)
        cubicTo(w * 0.24f, h * 0.68f, w * 0.76f, h * 0.68f, w * 0.78f, h * 0.86f)
        close()
    }
    drawPath(shoulders, brush = Brush.verticalGradient(listOf(Color(0xFFB39DDB), Color(0xFF7E57C2))))
    drawPath(shoulders, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Srebrny kok na czubku głowy
    drawCircle(brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCFD8DC)), center = Offset(w * 0.47f, h * 0.19f), radius = w * 0.16f), radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.21f))
    drawCircle(CozyOutline, w * 0.12f, Offset(w * 0.50f, h * 0.21f), style = Stroke(sw * 0.8f))

    // Głowa i ciepłe policzki
    val faceC = Offset(w * 0.50f, h * 0.52f)
    val faceR = w * 0.24f
    drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFFE4CE), Color(0xFFF5C19E)), center = Offset(w * 0.44f, h * 0.46f), radius = (faceR * 1.4f).coerceAtLeast(1f)), radius = faceR, center = faceC)

    // Srebrne pasma włosów po bokach
    drawArc(Color(0xFFECEFF1), 185f, 170f, true, Offset(w * 0.24f, h * 0.25f), Size(w * 0.52f, h * 0.30f))
    drawCircle(CozyOutline, faceR, faceC, style = Stroke(sw * 0.9f))

    // Różowe policzki + ciepły uśmiech
    drawCircle(Color(0x55FF6B81), w * 0.055f, Offset(w * 0.36f, h * 0.57f))
    drawCircle(Color(0x55FF6B81), w * 0.055f, Offset(w * 0.64f, h * 0.57f))
    drawArc(CozyOutline, 15f, 150f, false, Offset(w * 0.42f, h * 0.58f), Size(w * 0.16f, h * 0.09f), style = Stroke(sw * 0.7f, cap = StrokeCap.Round))

    // Okrągłe złote okulary + oczka
    drawCircle(CozyOutline, w * 0.025f, Offset(w * 0.41f, h * 0.49f))
    drawCircle(CozyOutline, w * 0.025f, Offset(w * 0.59f, h * 0.49f))
    drawCircle(Color(0xFFD97706), w * 0.075f, Offset(w * 0.41f, h * 0.49f), style = Stroke(sw * 0.55f))
    drawCircle(Color(0xFFD97706), w * 0.075f, Offset(w * 0.59f, h * 0.49f), style = Stroke(sw * 0.55f))
    drawLine(Color(0xFFD97706), Offset(w * 0.485f, h * 0.49f), Offset(w * 0.515f, h * 0.49f), sw * 0.5f)
}

private fun DrawScope.drawAvatarCat() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    drawAvatarBackdrop(Color(0xFFFFF8E1), Color(0xFFFFE0B2))

    val headC = Offset(w * 0.50f, h * 0.52f)
    val headR = w * 0.25f

    // Uszka kotka
    val earL = Path().apply { moveTo(w * 0.28f, h * 0.42f); lineTo(w * 0.26f, h * 0.20f); lineTo(w * 0.44f, h * 0.30f); close() }
    val earR = Path().apply { moveTo(w * 0.72f, h * 0.42f); lineTo(w * 0.74f, h * 0.20f); lineTo(w * 0.56f, h * 0.30f); close() }
    drawPath(earL, Color(0xFFF49D4B)); drawPath(earL, CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    drawPath(earR, Color(0xFFF49D4B)); drawPath(earR, CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Głowa rudego kotka
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFFFFD89B), Color(0xFFF49D4B), Color(0xFFD16D1F)), center = Offset(w * 0.44f, h * 0.44f), radius = w * 0.35f),
        topLeft = Offset(headC.x - headR * 1.08f, headC.y - headR * 0.92f),
        size = Size(headR * 2.16f, headR * 1.84f)
    )
    drawOval(CozyOutline, Offset(headC.x - headR * 1.08f, headC.y - headR * 0.92f), Size(headR * 2.16f, headR * 1.84f), style = Stroke(sw * 0.9f))

    // Prążki na czole
    drawLine(Color(0xFFB54E0B), Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.37f), sw * 0.7f, StrokeCap.Round)
    drawLine(Color(0xFFB54E0B), Offset(w * 0.43f, h * 0.32f), Offset(w * 0.45f, h * 0.38f), sw * 0.65f, StrokeCap.Round)
    drawLine(Color(0xFFB54E0B), Offset(w * 0.57f, h * 0.32f), Offset(w * 0.55f, h * 0.38f), sw * 0.65f, StrokeCap.Round)

    // Szmaragdowe oczka z białym blaskiem
    listOf(w * 0.40f, w * 0.60f).forEach { ex ->
        drawCircle(Color(0xFF4CAF50), w * 0.048f, Offset(ex, h * 0.49f))
        drawCircle(CozyOutline, w * 0.025f, Offset(ex, h * 0.49f))
        drawCircle(Color.White, w * 0.014f, Offset(ex - w * 0.012f, h * 0.476f))
    }

    // Różowy nosek i wąsy
    drawCircle(Color(0xFFFF80AB), w * 0.026f, Offset(w * 0.50f, h * 0.55f))
    drawLine(CozyOutline, Offset(w * 0.24f, h * 0.54f), Offset(w * 0.34f, h * 0.55f), sw * 0.45f, StrokeCap.Round)
    drawLine(CozyOutline, Offset(w * 0.24f, h * 0.59f), Offset(w * 0.34f, h * 0.58f), sw * 0.45f, StrokeCap.Round)
    drawLine(CozyOutline, Offset(w * 0.76f, h * 0.54f), Offset(w * 0.66f, h * 0.55f), sw * 0.45f, StrokeCap.Round)
    drawLine(CozyOutline, Offset(w * 0.76f, h * 0.59f), Offset(w * 0.66f, h * 0.58f), sw * 0.45f, StrokeCap.Round)

    // Elegancka czerwona muszka pod brodą
    drawCozyBow(Offset(w * 0.50f, h * 0.78f), w * 0.14f, h * 0.07f, Color(0xFFFF7A70), Color(0xFFE52420), Color(0xFF9E0E0E), sw, withTails = false)
}

private fun DrawScope.drawAvatarFlorist() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    drawAvatarBackdrop(Color(0xFFE8F5E9), Color(0xFFC8E6C9))

    // Pastelowa sukienka / ramiona
    val shoulders = Path().apply {
        moveTo(w * 0.24f, h * 0.86f)
        cubicTo(w * 0.26f, h * 0.69f, w * 0.74f, h * 0.69f, w * 0.76f, h * 0.86f)
        close()
    }
    drawPath(shoulders, brush = Brush.verticalGradient(listOf(Color(0xFFFFB3C6), Color(0xFFEC407A))))
    drawPath(shoulders, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Włosy w tle
    drawCircle(Color(0xFF8D5524), w * 0.25f, Offset(w * 0.50f, h * 0.50f))

    // Uśmiechnięta buzia
    val faceC = Offset(w * 0.50f, h * 0.54f)
    drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFFE5D0), Color(0xFFF6C2A0)), center = Offset(w * 0.45f, h * 0.48f), radius = w * 0.30f), radius = w * 0.21f, center = faceC)
    drawCircle(CozyOutline, w * 0.21f, faceC, style = Stroke(sw * 0.85f))

    drawCircle(CozyOutline, w * 0.023f, Offset(w * 0.42f, h * 0.52f))
    drawCircle(CozyOutline, w * 0.023f, Offset(w * 0.58f, h * 0.52f))
    drawCircle(Color(0x55FF6B81), w * 0.045f, Offset(w * 0.37f, h * 0.58f))
    drawCircle(Color(0x55FF6B81), w * 0.045f, Offset(w * 0.63f, h * 0.58f))
    drawArc(CozyOutline, 15f, 150f, false, Offset(w * 0.43f, h * 0.58f), Size(w * 0.14f, h * 0.08f), style = Stroke(sw * 0.65f, cap = StrokeCap.Round))

    // Słomkowy kapelusz z różową wstążką i kwiatkiem
    drawOval(brush = Brush.verticalGradient(listOf(Color(0xFFFFECB3), Color(0xFFE0A94F))), topLeft = Offset(w * 0.14f, h * 0.31f), size = Size(w * 0.72f, h * 0.14f))
    drawOval(CozyOutline, Offset(w * 0.14f, h * 0.31f), Size(w * 0.72f, h * 0.14f), style = Stroke(sw * 0.8f))
    drawArc(Color(0xFFFFD54F), 180f, 180f, true, Offset(w * 0.28f, h * 0.17f), Size(w * 0.44f, h * 0.34f))
    drawArc(CozyOutline, 180f, 180f, true, Offset(w * 0.28f, h * 0.17f), Size(w * 0.44f, h * 0.34f), style = Stroke(sw * 0.8f))
    drawLine(Color(0xFFEC407A), Offset(w * 0.28f, h * 0.33f), Offset(w * 0.72f, h * 0.33f), sw * 1.4f, StrokeCap.Round)
    drawGlossyRoseBloom(Offset(w * 0.66f, h * 0.32f), w * 0.08f, Color(0xFFFFD6E0), Color(0xFFEC407A), Color(0xFFAD1457), sw * 0.7f)
}

private fun DrawScope.drawAvatarBaker() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    drawAvatarBackdrop(Color(0xFFFFF8E1), Color(0xFFFFE0B2))

    // Biały fartuch / kołnierz piekarza z czerwoną chustką
    val shoulders = Path().apply {
        moveTo(w * 0.22f, h * 0.86f)
        cubicTo(w * 0.24f, h * 0.69f, w * 0.76f, h * 0.69f, w * 0.78f, h * 0.86f)
        close()
    }
    drawPath(shoulders, color = Color(0xFFFFFFFF))
    drawPath(shoulders, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    drawCozyBow(Offset(w * 0.50f, h * 0.79f), w * 0.11f, h * 0.055f, Color(0xFFFF7A70), Color(0xFFE52420), Color(0xFF9E0E0E), sw, withTails = false)

    // Twarz wesołego piekarza
    val faceC = Offset(w * 0.50f, h * 0.56f)
    drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFFE5D0), Color(0xFFF5B895)), center = Offset(w * 0.44f, h * 0.50f), radius = w * 0.30f), radius = w * 0.22f, center = faceC)
    drawCircle(CozyOutline, w * 0.22f, faceC, style = Stroke(sw * 0.9f))

    drawCircle(CozyOutline, w * 0.024f, Offset(w * 0.42f, h * 0.54f))
    drawCircle(CozyOutline, w * 0.024f, Offset(w * 0.58f, h * 0.54f))
    drawCircle(Color(0x66FF6B81), w * 0.048f, Offset(w * 0.36f, h * 0.60f))
    drawCircle(Color(0x66FF6B81), w * 0.048f, Offset(w * 0.64f, h * 0.60f))

    // Wesoły brązowy wąs i uśmiech
    drawArc(Color(0xFF6D4C41), 190f, 160f, false, Offset(w * 0.39f, h * 0.58f), Size(w * 0.11f, h * 0.07f), style = Stroke(sw * 1.1f, cap = StrokeCap.Round))
    drawArc(Color(0xFF6D4C41), 190f, 160f, false, Offset(w * 0.50f, h * 0.58f), Size(w * 0.11f, h * 0.07f), style = Stroke(sw * 1.1f, cap = StrokeCap.Round))

    // Puszysta czapka kucharska
    val puffs = listOf(
        Offset(w * 0.36f, h * 0.25f) to w * 0.11f,
        Offset(w * 0.64f, h * 0.25f) to w * 0.11f,
        Offset(w * 0.50f, h * 0.20f) to w * 0.135f
    )
    puffs.forEach { (c, r) -> drawCircle(CozyOutline, r + sw * 0.6f, c) }
    puffs.forEach { (c, r) -> drawCircle(Color.White, r, c) }
    drawRoundRect(Color(0xFFFDF8F2), Offset(w * 0.30f, h * 0.28f), Size(w * 0.40f, h * 0.12f), CornerRadius(w * 0.04f, w * 0.04f))
    drawRoundRect(CozyOutline, Offset(w * 0.30f, h * 0.28f), Size(w * 0.40f, h * 0.12f), CornerRadius(w * 0.04f, w * 0.04f), style = Stroke(sw * 0.85f))
}

private fun DrawScope.drawAvatarElf() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    drawAvatarBackdrop(Color(0xFFE0F7FA), Color(0xFFB2EBF2))

    // Zielony kołnierz elfa
    val collar = Path().apply {
        moveTo(w * 0.23f, h * 0.86f)
        cubicTo(w * 0.26f, h * 0.68f, w * 0.74f, h * 0.68f, w * 0.77f, h * 0.86f)
        close()
    }
    drawPath(collar, brush = Brush.verticalGradient(listOf(Color(0xFF4CAF50), Color(0xFF1B5E20))))
    drawPath(collar, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Szpiczaste uszka elfa
    val earL = Path().apply { moveTo(w * 0.30f, h * 0.50f); lineTo(w * 0.16f, h * 0.46f); lineTo(w * 0.29f, h * 0.59f); close() }
    val earR = Path().apply { moveTo(w * 0.70f, h * 0.50f); lineTo(w * 0.84f, h * 0.46f); lineTo(w * 0.71f, h * 0.59f); close() }
    drawPath(earL, Color(0xFFF6C2A0)); drawPath(earL, CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
    drawPath(earR, Color(0xFFF6C2A0)); drawPath(earR, CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))

    // Uśmiechnięta twarz elfa
    val faceC = Offset(w * 0.50f, h * 0.56f)
    drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFFE5D0), Color(0xFFF6C2A0)), center = Offset(w * 0.44f, h * 0.50f), radius = w * 0.28f), radius = w * 0.21f, center = faceC)
    drawCircle(CozyOutline, w * 0.21f, faceC, style = Stroke(sw * 0.85f))
    drawCircle(CozyOutline, w * 0.023f, Offset(w * 0.42f, h * 0.54f))
    drawCircle(CozyOutline, w * 0.023f, Offset(w * 0.58f, h * 0.54f))
    drawCircle(Color(0x66FF6B81), w * 0.045f, Offset(w * 0.37f, h * 0.60f))
    drawCircle(Color(0x66FF6B81), w * 0.045f, Offset(w * 0.63f, h * 0.60f))
    drawArc(CozyOutline, 15f, 150f, false, Offset(w * 0.43f, h * 0.60f), Size(w * 0.14f, h * 0.08f), style = Stroke(sw * 0.65f, cap = StrokeCap.Round))

    // Czerwono-zielona szpiczasta czapka ze złotym dzwoneczkiem
    val hat = Path().apply {
        moveTo(w * 0.26f, h * 0.43f)
        cubicTo(w * 0.34f, h * 0.14f, w * 0.58f, h * 0.10f, w * 0.76f, h * 0.23f)
        cubicTo(w * 0.68f, h * 0.32f, w * 0.72f, h * 0.38f, w * 0.74f, h * 0.43f)
        close()
    }
    drawPath(hat, brush = Brush.linearGradient(listOf(Color(0xFFE52420), Color(0xFF2E8B28)), start = Offset(w * 0.30f, h * 0.35f), end = Offset(w * 0.70f, h * 0.20f)))
    drawPath(hat, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    drawRoundRect(Color.White, Offset(w * 0.24f, h * 0.37f), Size(w * 0.52f, h * 0.09f), CornerRadius(w * 0.045f, w * 0.045f))
    drawRoundRect(CozyOutline, Offset(w * 0.24f, h * 0.37f), Size(w * 0.52f, h * 0.09f), CornerRadius(w * 0.045f, w * 0.045f), style = Stroke(sw * 0.75f))
    // Złoty dzwoneczek na czubku
    drawCircle(Color(0xFFFFD54F), w * 0.055f, Offset(w * 0.77f, h * 0.24f))
    drawCircle(CozyOutline, w * 0.055f, Offset(w * 0.77f, h * 0.24f), style = Stroke(sw * 0.65f))
}

private fun DrawScope.drawAvatarLoveEnvelope() {
    val w = size.width
    val h = size.height
    val sw = cozyStroke()
    drawAvatarBackdrop(Color(0xFFFFF0F5), Color(0xFFFFD6E8))

    // Złota poświata
    drawCircle(brush = Brush.radialGradient(listOf(Color(0x88FFE082), Color.Transparent), center = Offset(w * 0.50f, h * 0.50f), radius = w * 0.42f), radius = w * 0.42f, center = Offset(w * 0.50f, h * 0.50f))

    // Kremowo-złota koperta
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFFFF0DB))),
        topLeft = Offset(w * 0.16f, h * 0.28f),
        size = Size(w * 0.68f, h * 0.46f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    // Złota obwódka
    drawRoundRect(Color(0xFFFFCA28), Offset(w * 0.20f, h * 0.32f), Size(w * 0.60f, h * 0.38f), CornerRadius(w * 0.04f, w * 0.04f), style = Stroke(sw * 0.65f))
    // Klapa koperty
    val flap = Path().apply {
        moveTo(w * 0.17f, h * 0.29f)
        lineTo(w * 0.50f, h * 0.54f)
        lineTo(w * 0.83f, h * 0.29f)
    }
    drawPath(flap, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    drawRoundRect(CozyOutline, Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.46f), CornerRadius(w * 0.06f, w * 0.06f), style = Stroke(sw * 0.95f))

    // Rubinowa pieczęć w kształcie serca + połysk
    val sealHeart = drawHeartPath(Offset(w * 0.50f, h * 0.54f), w * 0.26f, h * 0.24f)
    drawPath(sealHeart, brush = Brush.radialGradient(listOf(Color(0xFFFF758F), Color(0xFFE01E4B), Color(0xFF9E0B2E)), center = Offset(w * 0.45f, h * 0.48f), radius = w * 0.20f))
    drawPath(sealHeart, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    drawCircle(CozySpecular, w * 0.025f, Offset(w * 0.43f, h * 0.48f))

    // Złote iskierki
    drawCozyStar4(Offset(w * 0.20f, h * 0.22f), w * 0.065f, w * 0.024f, fillColor = Color(0xFFFFD54F), strokeColor = Color(0xFFD97706), strokeWidth = sw * 0.3f)
    drawCozyStar4(Offset(w * 0.82f, h * 0.24f), w * 0.055f, w * 0.020f, fillColor = Color(0xFFFFF59D), strokeColor = Color(0xFFD97706), strokeWidth = sw * 0.3f)
}

@Composable
fun LadybugIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = cozyStroke()

        // Miękki cień 2.5D
        drawOval(Color(0x303A1D08), Offset(w * 0.18f, h * 0.78f), Size(w * 0.64f, h * 0.14f))

        rotate(-20f, pivot = Offset(w * 0.50f, h * 0.52f)) {
            // Czułki i główka
            drawLine(CozyOutline, Offset(w * 0.44f, h * 0.24f), Offset(w * 0.35f, h * 0.11f), sw * 0.75f, StrokeCap.Round)
            drawLine(CozyOutline, Offset(w * 0.56f, h * 0.24f), Offset(w * 0.65f, h * 0.11f), sw * 0.75f, StrokeCap.Round)
            drawCircle(CozyOutline, w * 0.03f, Offset(w * 0.35f, h * 0.11f))
            drawCircle(CozyOutline, w * 0.03f, Offset(w * 0.65f, h * 0.11f))

            drawCircle(brush = Brush.radialGradient(listOf(Color(0xFF5D4037), Color(0xFF21130D)), center = Offset(w * 0.46f, h * 0.25f), radius = w * 0.16f), radius = w * 0.13f, center = Offset(w * 0.50f, h * 0.28f))
            drawCircle(CozyOutline, w * 0.13f, Offset(w * 0.50f, h * 0.28f), style = Stroke(sw * 0.8f))
            drawCircle(Color.White, w * 0.025f, Offset(w * 0.44f, h * 0.23f))
            drawCircle(Color.White, w * 0.025f, Offset(w * 0.56f, h * 0.23f))

            // Błyszcząca czerwona skorupka biedronki
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF8A80), Color(0xFFF63B2B), Color(0xFFB71212)),
                    center = Offset(w * 0.39f, h * 0.44f),
                    radius = w * 0.45f
                ),
                topLeft = Offset(w * 0.22f, h * 0.29f),
                size = Size(w * 0.56f, h * 0.54f)
            )
            // Linia przedziałki skrzydełek
            drawLine(CozyOutline, Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.82f), sw * 0.9f, StrokeCap.Round)

            // Czarne kropki
            listOf(
                Offset(w * 0.36f, h * 0.44f) to w * 0.055f,
                Offset(w * 0.64f, h * 0.44f) to w * 0.055f,
                Offset(w * 0.33f, h * 0.62f) to w * 0.048f,
                Offset(w * 0.67f, h * 0.62f) to w * 0.048f,
                Offset(w * 0.41f, h * 0.74f) to w * 0.036f,
                Offset(w * 0.59f, h * 0.74f) to w * 0.036f
            ).forEach { (pos, r) ->
                drawCircle(Color(0xFF2B170D), r, pos)
            }

            drawOval(CozyOutline, Offset(w * 0.22f, h * 0.29f), Size(w * 0.56f, h * 0.54f), style = Stroke(sw))

            // Połysk specular
            rotate(-18f, pivot = Offset(w * 0.37f, h * 0.42f)) {
                drawOval(CozySpecular, Offset(w * 0.31f, h * 0.38f), Size(w * 0.12f, h * 0.07f))
            }
            drawCircle(CozySpecular, w * 0.022f, Offset(w * 0.30f, h * 0.52f))
        }
    }
}

@Composable
fun TrophyIconIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = cozyStroke()

        // Cień
        drawOval(Color(0x303A1D08), Offset(w * 0.20f, h * 0.82f), Size(w * 0.60f, h * 0.12f))

        // Złote uszy pucharu
        drawArc(CozyOutline, 90f, 180f, false, Offset(w * 0.13f, h * 0.22f), Size(w * 0.22f, h * 0.28f), style = Stroke(sw * 2.1f, cap = StrokeCap.Round))
        drawArc(Color(0xFFFFCA28), 90f, 180f, false, Offset(w * 0.13f, h * 0.22f), Size(w * 0.22f, h * 0.28f), style = Stroke(sw * 1.2f, cap = StrokeCap.Round))
        drawArc(CozyOutline, -90f, 180f, false, Offset(w * 0.65f, h * 0.22f), Size(w * 0.22f, h * 0.28f), style = Stroke(sw * 2.1f, cap = StrokeCap.Round))
        drawArc(Color(0xFFFFCA28), -90f, 180f, false, Offset(w * 0.65f, h * 0.22f), Size(w * 0.22f, h * 0.28f), style = Stroke(sw * 1.2f, cap = StrokeCap.Round))

        // Złota nóżka pucharu
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFD97706))),
            topLeft = Offset(w * 0.43f, h * 0.56f),
            size = Size(w * 0.14f, h * 0.16f)
        )
        drawRect(CozyOutline, Offset(w * 0.43f, h * 0.56f), Size(w * 0.14f, h * 0.16f), style = Stroke(sw * 0.85f))

        // Drewniana podstawa pucharu
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFA65E2E), Color(0xFF5D3212))),
            topLeft = Offset(w * 0.26f, h * 0.71f),
            size = Size(w * 0.48f, h * 0.15f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(CozyOutline, Offset(w * 0.26f, h * 0.71f), Size(w * 0.48f, h * 0.15f), CornerRadius(w * 0.04f, w * 0.04f), style = Stroke(sw))

        // Główna złota czara pucharu
        val cup = Path().apply {
            moveTo(w * 0.24f, h * 0.17f)
            lineTo(w * 0.76f, h * 0.17f)
            cubicTo(w * 0.76f, h * 0.48f, w * 0.64f, h * 0.59f, w * 0.50f, h * 0.59f)
            cubicTo(w * 0.36f, h * 0.59f, w * 0.24f, h * 0.48f, w * 0.24f, h * 0.17f)
            close()
        }
        drawPath(cup, brush = Brush.horizontalGradient(listOf(Color(0xFFFFF9C4), Color(0xFFFFD54F), Color(0xFFF59E0B), Color(0xFFD97706))))
        drawPath(cup, color = CozyOutline, style = Stroke(sw, join = StrokeJoin.Round))

        // Górna obręcz + emblemat gwiazdy
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFCA28))),
            topLeft = Offset(w * 0.21f, h * 0.14f),
            size = Size(w * 0.58f, h * 0.07f),
            cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
        )
        drawRoundRect(CozyOutline, Offset(w * 0.21f, h * 0.14f), Size(w * 0.58f, h * 0.07f), CornerRadius(w * 0.035f, w * 0.035f), style = Stroke(sw * 0.85f))

        drawCozyStar5(Offset(w * 0.50f, h * 0.37f), w * 0.11f, w * 0.048f, fillColor = Color(0xFFFFFDE7), strokeColor = Color(0xFFB45309), strokeWidth = sw * 0.45f)
        drawLine(CozySpecular, Offset(w * 0.31f, h * 0.24f), Offset(w * 0.33f, h * 0.46f), sw * 1.1f, StrokeCap.Round)
        drawCozyStar4(Offset(w * 0.80f, h * 0.16f), w * 0.065f, w * 0.022f, fillColor = Color.White, strokeColor = Color(0xFFFFCA28), strokeWidth = sw * 0.3f)
    }
}

@Composable
fun DecorationIconIllustration(
    decorId: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = (size.minDimension * 0.045f).coerceAtLeast(1.4f)

        when (decorId) {
            "decor_cat" -> {
                drawOval(Color(0x2E3A1D08), Offset(w * 0.16f, h * 0.72f), Size(w * 0.68f, h * 0.14f))
                drawArc(CozyOutline, 10f, 150f, false, Offset(w * 0.38f, h * 0.56f), Size(w * 0.42f, h * 0.22f), style = Stroke(sw * 2.2f, cap = StrokeCap.Round))
                drawArc(Color(0xFFF49D4B), 10f, 150f, false, Offset(w * 0.38f, h * 0.56f), Size(w * 0.42f, h * 0.22f), style = Stroke(sw * 1.3f, cap = StrokeCap.Round))
                drawOval(brush = Brush.radialGradient(listOf(Color(0xFFFFD89B), Color(0xFFF49D4B), Color(0xFFD16D1F)), center = Offset(w * 0.45f, h * 0.55f), radius = w * 0.30f), topLeft = Offset(w * 0.24f, h * 0.48f), size = Size(w * 0.52f, h * 0.29f))
                drawOval(CozyOutline, Offset(w * 0.24f, h * 0.48f), Size(w * 0.52f, h * 0.29f), style = Stroke(sw * 0.9f))
                val hc = Offset(w * 0.34f, h * 0.52f)
                val hr = w * 0.16f
                val e1 = Path().apply { moveTo(hc.x - hr * 0.8f, hc.y - hr * 0.3f); lineTo(hc.x - hr * 0.7f, hc.y - hr * 1.3f); lineTo(hc.x - hr * 0.1f, hc.y - hr * 0.8f); close() }
                val e2 = Path().apply { moveTo(hc.x + hr * 0.8f, hc.y - hr * 0.3f); lineTo(hc.x + hr * 0.7f, hc.y - hr * 1.3f); lineTo(hc.x + hr * 0.1f, hc.y - hr * 0.8f); close() }
                drawPath(e1, Color(0xFFF49D4B)); drawPath(e1, CozyOutline, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))
                drawPath(e2, Color(0xFFF49D4B)); drawPath(e2, CozyOutline, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))
                drawCircle(Color(0xFFF49D4B), hr, hc)
                drawCircle(CozyOutline, hr, hc, style = Stroke(sw * 0.85f))
                drawArc(CozyOutline, 15f, 150f, false, Offset(hc.x - hr * 0.55f, hc.y - hr * 0.15f), Size(hr * 0.38f, hr * 0.25f), style = Stroke(sw * 0.55f, cap = StrokeCap.Round))
                drawArc(CozyOutline, 15f, 150f, false, Offset(hc.x + hr * 0.17f, hc.y - hr * 0.15f), Size(hr * 0.38f, hr * 0.25f), style = Stroke(sw * 0.55f, cap = StrokeCap.Round))
            }

            "decor_lights" -> {
                val cord = Path().apply {
                    moveTo(w * 0.10f, h * 0.32f)
                    quadraticTo(w * 0.50f, h * 0.52f, w * 0.90f, h * 0.32f)
                }
                drawPath(cord, color = Color(0xFF2E5A27), style = Stroke(sw * 1.1f, cap = StrokeCap.Round))
                val bulbs = listOf(
                    Triple(Offset(w * 0.24f, h * 0.46f), Color(0xFFFFD54F), Color(0x66FFD54F)),
                    Triple(Offset(w * 0.50f, h * 0.54f), Color(0xFFFF7043), Color(0x66FF7043)),
                    Triple(Offset(w * 0.76f, h * 0.46f), Color(0xFF81C784), Color(0x6681C784))
                )
                bulbs.forEach { (pos, col, glow) ->
                    drawCircle(glow, w * 0.16f, pos)
                    drawCircle(col, w * 0.085f, pos)
                    drawCircle(CozyOutline, w * 0.085f, pos, style = Stroke(sw * 0.75f))
                    drawCircle(CozySpecular, w * 0.025f, Offset(pos.x - w * 0.025f, pos.y - w * 0.025f))
                }
            }

            "decor_flowers" -> {
                drawGlossyDaisyFlower(Offset(w * 0.34f, h * 0.38f), w * 0.15f, Color(0xFFFFD54F), Color(0xFFF59E0B), Color(0xFF795548), Color(0xFF3E2723), sw)
                drawGlossyRoseBloom(Offset(w * 0.64f, h * 0.36f), w * 0.15f, Color(0xFFFFC1D3), Color(0xFFEC407A), Color(0xFFAD1457), sw)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF9C5B24))),
                    topLeft = Offset(w * 0.18f, h * 0.54f),
                    size = Size(w * 0.64f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawRoundRect(CozyOutline, Offset(w * 0.18f, h * 0.54f), Size(w * 0.64f, h * 0.28f), CornerRadius(w * 0.05f, w * 0.05f), style = Stroke(sw * 0.9f))
            }

            "decor_bunting" -> {
                val string = Path().apply {
                    moveTo(w * 0.08f, h * 0.26f)
                    quadraticTo(w * 0.50f, h * 0.44f, w * 0.92f, h * 0.26f)
                }
                drawPath(string, color = CozyOutline, style = Stroke(sw * 0.9f, cap = StrokeCap.Round))
                val flags = listOf(
                    Triple(w * 0.25f, h * 0.34f, Color(0xFFFF80AB)),
                    Triple(w * 0.50f, h * 0.39f, Color(0xFFFFD54F)),
                    Triple(w * 0.75f, h * 0.34f, Color(0xFF80DEEA))
                )
                flags.forEach { (fx, fy, col) ->
                    val tri = Path().apply {
                        moveTo(fx - w * 0.10f, fy)
                        lineTo(fx + w * 0.10f, fy)
                        lineTo(fx, fy + h * 0.28f)
                        close()
                    }
                    drawPath(tri, col)
                    drawPath(tri, CozyOutline, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))
                }
            }

            "decor_gramophone" -> {
                // Drewniana skrzynka pozytywki / gramofonu
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF7D4016))),
                    topLeft = Offset(w * 0.20f, h * 0.58f),
                    size = Size(w * 0.60f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                drawRoundRect(CozyOutline, Offset(w * 0.20f, h * 0.58f), Size(w * 0.60f, h * 0.24f), CornerRadius(w * 0.05f, w * 0.05f), style = Stroke(sw * 0.9f))
                // Mosiężna tuba
                val tube = Path().apply {
                    moveTo(w * 0.58f, h * 0.58f)
                    quadraticTo(w * 0.64f, h * 0.38f, w * 0.48f, h * 0.32f)
                    lineTo(w * 0.24f, h * 0.18f)
                    lineTo(w * 0.22f, h * 0.44f)
                    lineTo(w * 0.48f, h * 0.39f)
                    quadraticTo(w * 0.56f, h * 0.44f, w * 0.52f, h * 0.58f)
                    close()
                }
                drawPath(tube, brush = Brush.linearGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFFB45309)), start = Offset(w * 0.24f, h * 0.20f), end = Offset(w * 0.60f, h * 0.55f)))
                drawPath(tube, color = CozyOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
                // Nuta muzyczna
                drawCircle(Color(0xFFFFCA28), w * 0.045f, Offset(w * 0.78f, h * 0.32f))
                drawLine(Color(0xFFFFCA28), Offset(w * 0.82f, h * 0.32f), Offset(w * 0.82f, h * 0.16f), sw * 0.7f, StrokeCap.Round)
            }
        }
    }
}
