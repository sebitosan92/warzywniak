package com.example.warzywniak.ui.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GeneratorIllustration(
    generatorArtworkKey: String,
    modifier: Modifier = Modifier
) {
    if (generatorArtworkKey == "gen_espresso_machine") return EspressoMachine(modifier)
    if (generatorArtworkKey == "gen_basket") return MarketSprite(12, modifier)
    if (generatorArtworkKey == "gen_watering_can") return BoutiqueSprite(2, modifier)
    Canvas(modifier = modifier.fillMaxSize()) {
        when (generatorArtworkKey) {
            "gen_basket" -> drawShoppingBasket()
            "gen_crate" -> drawWoodenCrate()
            "gen_santa_sack" -> drawRedGiftSack()
            "gen_espresso_machine" -> drawEspressoMachine()
            "gen_watering_can" -> drawGoldenWateringCan()
            else -> drawShoppingBasket()
        }
    }
}

@Composable
fun BackpackIllustration(
    modifier: Modifier = Modifier
) {
    if (LocalCafe.current) CafeSprite(14,modifier) else BoutiqueSprite(0, modifier)
}

@Composable
fun CoinIllustration(
    modifier: Modifier = Modifier
) {
    BoutiqueSprite(12, modifier)
}

@Composable
fun ShoppingCartWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = (size.minDimension * 0.068f).coerceAtLeast(1.8f)

        // Rączka i kosz wózka sklepowego
        val cartFrame = Path().apply {
            moveTo(w * 0.14f, h * 0.24f)
            lineTo(w * 0.26f, h * 0.24f)
            lineTo(w * 0.36f, h * 0.62f)
            lineTo(w * 0.78f, h * 0.62f)
            lineTo(w * 0.86f, h * 0.32f)
            lineTo(w * 0.29f, h * 0.32f)
        }
        drawPath(
            cartFrame,
            color = color,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Delikatna kratka kosza
        drawLine(color, Offset(w * 0.33f, h * 0.47f), Offset(w * 0.81f, h * 0.47f), sw * 0.65f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.52f, h * 0.32f), Offset(w * 0.55f, h * 0.62f), sw * 0.65f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.68f, h * 0.32f), Offset(w * 0.66f, h * 0.62f), sw * 0.65f, StrokeCap.Round)

        // Dolna belka podwozia
        val chassis = Path().apply {
            moveTo(w * 0.36f, h * 0.62f)
            lineTo(w * 0.33f, h * 0.72f)
            lineTo(w * 0.78f, h * 0.72f)
        }
        drawPath(
            chassis,
            color = color,
            style = Stroke(width = sw * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Dwa kółka
        drawCircle(color = color, radius = w * 0.062f, center = Offset(w * 0.42f, h * 0.82f))
        drawCircle(color = color, radius = w * 0.062f, center = Offset(w * 0.71f, h * 0.82f))
    }
}

@Composable
fun ThemeTileWatermark(
    themeId: String,
    modifier: Modifier = Modifier,
    tint: Color = Color(0x285C3A21)
) {
    when {
        themeId == "warzywniak" -> Canvas(modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val leaf = androidx.compose.ui.graphics.Path().apply {
                moveTo(w*.27f,h*.73f)
                cubicTo(w*.11f,h*.32f,w*.52f,h*.17f,w*.85f,h*.13f)
                cubicTo(w*.83f,h*.62f,w*.65f,h*.85f,w*.27f,h*.73f)
                close()
            }
            drawPath(leaf,tint)
            drawLine(Color.White.copy(alpha=.52f),Offset(w*.22f,h*.8f),Offset(w*.70f,h*.29f),w*.045f)
            drawLine(tint,Offset(w*.13f,h*.88f),Offset(w*.29f,h*.71f),w*.06f)
        }
        themeId == "kwiaciarnia" || themeId.startsWith("kwiaciarnia") ->
            FlowerTileWatermark(color = tint, modifier = modifier)
        themeId == "kawiarnia" || themeId.contains("kawiarnia") ->
            KittyPawTileWatermark(color = tint, modifier = modifier)
        themeId == "swiateczny" || themeId.startsWith("swiateczn") ->
            SnowflakeTileWatermark(color = tint, modifier = modifier)
        else -> ShoppingCartWatermark(color = tint, modifier = modifier)
    }
}

@Composable
private fun FlowerTileWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dim = size.minDimension
        val sw = (dim * 0.058f).coerceAtLeast(1.6f)
        val cx = w * 0.50f
        val cy = h * 0.48f

        // 5 delikatnych płatków róży/kwiatu
        val petalDist = dim * 0.19f
        val petalR = dim * 0.14f
        for (i in 0 until 5) {
            val angle = ((-90.0 + i * 72.0) * Math.PI / 180.0).toFloat()
            val px = cx + petalDist * cos(angle)
            val py = cy + petalDist * sin(angle)
            drawCircle(
                color = color,
                radius = petalR,
                center = Offset(px, py),
                style = Stroke(width = sw)
            )
        }

        // Środek kwiatu
        drawCircle(
            color = color,
            radius = dim * 0.105f,
            center = Offset(cx, cy),
            style = Stroke(width = sw)
        )
        drawCircle(
            color = color,
            radius = dim * 0.045f,
            center = Offset(cx, cy)
        )

        // Mała łodyżka i listek u dołu
        drawLine(
            color = color,
            start = Offset(cx, cy + dim * 0.25f),
            end = Offset(cx, h * 0.88f),
            strokeWidth = sw * 0.9f,
            cap = StrokeCap.Round
        )
        val leafPath = Path().apply {
            moveTo(cx, h * 0.80f)
            quadraticTo(cx + dim * 0.18f, h * 0.72f, cx + dim * 0.20f, h * 0.82f)
            quadraticTo(cx + dim * 0.10f, h * 0.86f, cx, h * 0.80f)
            close()
        }
        drawPath(leafPath, color = color, style = Stroke(width = sw * 0.8f, join = StrokeJoin.Round))
    }
}

@Composable
private fun KittyPawTileWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dim = size.minDimension
        val sw = (dim * 0.058f).coerceAtLeast(1.6f)

        // Główna poduszeczka łapki (zaokrąglony kształt serca/trapezu)
        val padPath = Path().apply {
            moveTo(w * 0.30f, h * 0.68f)
            cubicTo(w * 0.27f, h * 0.54f, w * 0.40f, h * 0.47f, w * 0.50f, h * 0.47f)
            cubicTo(w * 0.60f, h * 0.47f, w * 0.73f, h * 0.54f, w * 0.70f, h * 0.68f)
            cubicTo(w * 0.68f, h * 0.79f, w * 0.58f, h * 0.81f, w * 0.50f, h * 0.78f)
            cubicTo(w * 0.42f, h * 0.81f, w * 0.32f, h * 0.79f, w * 0.30f, h * 0.68f)
            close()
        }
        drawPath(padPath, color = color, style = Stroke(width = sw, join = StrokeJoin.Round))

        // 4 małe opuszki palców u góry
        val toes = listOf(
            Offset(w * 0.25f, h * 0.42f) to -18f,
            Offset(w * 0.41f, h * 0.29f) to -6f,
            Offset(w * 0.59f, h * 0.29f) to 6f,
            Offset(w * 0.75f, h * 0.42f) to 18f
        )
        val toeW = dim * 0.13f
        val toeH = dim * 0.17f
        toes.forEach { (center, angleDeg) ->
            rotate(angleDeg, pivot = center) {
                drawOval(
                    color = color,
                    topLeft = Offset(center.x - toeW * 0.5f, center.y - toeH * 0.5f),
                    size = Size(toeW, toeH),
                    style = Stroke(width = sw * 0.9f)
                )
            }
        }
    }
}

@Composable
private fun SnowflakeTileWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dim = size.minDimension
        val sw = (dim * 0.056f).coerceAtLeast(1.6f)
        val center = Offset(w * 0.50f, h * 0.50f)
        val armLen = dim * 0.37f

        for (i in 0 until 6) {
            val angle = (i * 60.0 * Math.PI / 180.0).toFloat()
            val cosA = cos(angle)
            val sinA = sin(angle)
            val tip = Offset(center.x + armLen * cosA, center.y + armLen * sinA)
            drawLine(color = color, start = center, end = tip, strokeWidth = sw, cap = StrokeCap.Round)

            // Boczne gałązki płatka śniegu w 2/3 długości ramienia
            val branchOrigin = Offset(
                center.x + armLen * 0.60f * cosA,
                center.y + armLen * 0.60f * sinA
            )
            val twigLen = armLen * 0.30f
            val leftA = angle - (45.0 * Math.PI / 180.0).toFloat()
            val rightA = angle + (45.0 * Math.PI / 180.0).toFloat()
            drawLine(
                color = color,
                start = branchOrigin,
                end = Offset(branchOrigin.x + twigLen * cos(leftA), branchOrigin.y + twigLen * sin(leftA)),
                strokeWidth = sw * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = branchOrigin,
                end = Offset(branchOrigin.x + twigLen * cos(rightA), branchOrigin.y + twigLen * sin(rightA)),
                strokeWidth = sw * 0.85f,
                cap = StrokeCap.Round
            )
        }

        drawCircle(
            color = color,
            radius = dim * 0.09f,
            center = center,
            style = Stroke(width = sw * 0.85f)
        )
    }
}

@Composable
fun ShopIconIllustration(
    modifier: Modifier = Modifier
) {
    if (LocalCafe.current) CafeSprite(7,modifier) else if (LocalMarket.current) MarketSprite(13, modifier) else BoutiqueSprite(1, modifier)
}

@Composable
fun ShovelIconIllustration(
    modifier: Modifier = Modifier
) {
    BoutiqueSprite(15, modifier)
}

@Composable
fun TreasureBadgeIllustration(
    isWild: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sw = (size.minDimension * 0.055f).coerceAtLeast(1.3f)

        if (isWild) {
            // Poświata za mini kartą WILD
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x99FFE066), Color(0x44EC4899), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.50f),
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = Offset(w * 0.50f, h * 0.50f)
            )

            rotate(-6f, pivot = Offset(w * 0.50f, h * 0.50f)) {
                val left = w * 0.17f
                val top = h * 0.11f
                val cardW = w * 0.66f
                val cardH = h * 0.78f
                val radius = CornerRadius(w * 0.13f, w * 0.13f)

                val cardPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = left,
                            top = top,
                            right = left + cardW,
                            bottom = top + cardH,
                            cornerRadius = radius
                        )
                    )
                }

                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF00E5FF),
                            Color(0xFF7C3AED),
                            Color(0xFFEC4899),
                            Color(0xFFFF4081)
                        ),
                        start = Offset(left, top),
                        end = Offset(left + cardW, top + cardH)
                    ),
                    topLeft = Offset(left, top),
                    size = Size(cardW, cardH),
                    cornerRadius = radius
                )

                clipPath(cardPath) {
                    val gloss = Path().apply {
                        moveTo(left - w * 0.04f, top + cardH * 0.35f)
                        lineTo(left + cardW * 0.72f, top - h * 0.04f)
                        lineTo(left + cardW * 0.98f, top + cardH * 0.16f)
                        lineTo(left + cardW * 0.10f, top + cardH * 0.64f)
                        close()
                    }
                    drawPath(gloss, color = Color(0x38FFFFFF))
                }

                // Złote obramowanie wewnętrzne
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFFF8F00))),
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.56f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                    style = Stroke(sw * 0.95f)
                )

                drawRoundRect(
                    color = GenOutline,
                    topLeft = Offset(left, top),
                    size = Size(cardW, cardH),
                    cornerRadius = radius,
                    style = Stroke(sw)
                )

                // Wyrazista złota 4-ramienna gwiazda w środku
                val center = Offset(w * 0.50f, h * 0.50f)
                drawGenFourPointStar(
                    center = center,
                    outerRadius = w * 0.22f,
                    innerRadius = w * 0.088f,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFFF8F00))),
                    strokeColor = GenOutline,
                    strokeWidth = sw * 0.7f
                )
                drawGenFourPointStar(
                    center = center,
                    outerRadius = w * 0.09f,
                    innerRadius = w * 0.036f,
                    fillColor = Color(0xEEFFFFFF)
                )

                // Małe białe iskierki w rogach
                drawGenFourPointStar(
                    center = Offset(w * 0.30f, h * 0.24f),
                    outerRadius = w * 0.06f,
                    innerRadius = w * 0.022f,
                    fillColor = Color.White
                )
                drawGenFourPointStar(
                    center = Offset(w * 0.70f, h * 0.76f),
                    outerRadius = w * 0.06f,
                    innerRadius = w * 0.022f,
                    fillColor = Color.White
                )
            }
        } else {
            // Złota poświata za mini skrzyneczką z gwiazdką
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x88FFE066), Color(0x33FFA000), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.52f),
                    radius = w * 0.47f
                ),
                radius = w * 0.47f,
                center = Offset(w * 0.50f, h * 0.52f)
            )

            // Dolna część skrzyneczki (ciepłe drewno)
            val bodyLeft = w * 0.14f
            val bodyTop = h * 0.46f
            val bodyW = w * 0.72f
            val bodyH = h * 0.38f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF9C5B24), Color(0xFF733C12))),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )

            // Złote okucia boczne na korpusie
            listOf(w * 0.21f, w * 0.71f).forEach { bandX ->
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFFFB300), Color(0xFFD97706))),
                    topLeft = Offset(bandX, bodyTop),
                    size = Size(w * 0.08f, bodyH)
                )
            }
            drawRoundRect(
                color = GenOutline,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(sw)
            )

            // Wypukłe wieczko skrzyneczki
            val lid = Path().apply {
                moveTo(w * 0.12f, h * 0.49f)
                cubicTo(w * 0.12f, h * 0.22f, w * 0.28f, h * 0.19f, w * 0.50f, h * 0.19f)
                cubicTo(w * 0.72f, h * 0.19f, w * 0.88f, h * 0.22f, w * 0.88f, h * 0.49f)
                close()
            }
            drawPath(
                lid,
                brush = Brush.verticalGradient(listOf(Color(0xFFF3B76B), Color(0xFFC87D32), Color(0xFF945019)))
            )

            // Złote okucia na wieczku + dolna złota listwa
            clipPath(lid) {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFD97706))),
                    topLeft = Offset(w * 0.21f, h * 0.19f),
                    size = Size(w * 0.08f, h * 0.30f)
                )
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFD97706))),
                    topLeft = Offset(w * 0.71f, h * 0.19f),
                    size = Size(w * 0.08f, h * 0.30f)
                )
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFFFB300))),
                    topLeft = Offset(w * 0.12f, h * 0.42f),
                    size = Size(w * 0.76f, h * 0.07f)
                )
            }
            drawPath(lid, color = GenOutline, style = Stroke(sw, join = StrokeJoin.Round))

            // Błyszczący połysk na wieczku
            drawLine(
                color = Color(0xCCFFFFFF),
                start = Offset(w * 0.25f, h * 0.27f),
                end = Offset(w * 0.52f, h * 0.25f),
                strokeWidth = sw * 0.85f,
                cap = StrokeCap.Round
            )

            // Złoty zamek z gwiazdką na środku
            val claspCenter = Offset(w * 0.50f, h * 0.52f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFD54F), Color(0xFFD97706)),
                    center = Offset(claspCenter.x - w * 0.03f, claspCenter.y - h * 0.03f),
                    radius = w * 0.17f
                ),
                radius = w * 0.145f,
                center = claspCenter
            )
            drawCircle(
                color = GenOutline,
                radius = w * 0.145f,
                center = claspCenter,
                style = Stroke(sw * 0.85f)
            )
            drawGenFourPointStar(
                center = claspCenter,
                outerRadius = w * 0.095f,
                innerRadius = w * 0.042f,
                fillColor = Color(0xFFFFFDE7),
                strokeColor = Color(0xFFB45309),
                strokeWidth = sw * 0.35f
            )

            // Mała biała iskierka w prawym górnym rogu
            drawGenFourPointStar(
                center = Offset(w * 0.83f, h * 0.19f),
                outerRadius = w * 0.07f,
                innerRadius = w * 0.024f,
                fillColor = Color.White
            )
        }
    }
}

private fun DrawScope.drawGenFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color? = null,
    brush: Brush? = null,
    strokeColor: Color? = null,
    strokeWidth: Float = 0f
) {
    val path = Path()
    val angleStep = (Math.PI / 4.0).toFloat()
    var angle = (-Math.PI / 2.0).toFloat()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep
    }
    path.close()
    if (brush != null) {
        drawPath(path, brush = brush)
    } else if (fillColor != null) {
        drawPath(path, color = fillColor)
    }
    if (strokeColor != null && strokeWidth > 0f) {
        drawPath(path, color = strokeColor, style = Stroke(strokeWidth, join = StrokeJoin.Round))
    }
}

private val GenOutline = Color(0xFF4A2511)

private fun DrawScope.drawShoppingBasket() {
    val w = size.width
    val h = size.height
    val sw = (size.minDimension * 0.038f).coerceAtLeast(1.5f)

    // Uziemiony miękki cień pod koszykiem
    drawOval(
        color = Color(0x363A1D08),
        topLeft = Offset(w * 0.12f, h * 0.76f),
        size = Size(w * 0.76f, h * 0.16f)
    )

    // Tylny kremowy uchwyt (łuk za koszykiem)
    drawArc(
        color = GenOutline,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.22f, h * 0.10f),
        size = Size(w * 0.56f, h * 0.46f),
        style = Stroke(width = sw * 2.5f, cap = StrokeCap.Round)
    )
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFDF9), Color(0xFFE7DDD0))),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.22f, h * 0.10f),
        size = Size(w * 0.56f, h * 0.46f),
        style = Stroke(width = sw * 1.55f, cap = StrokeCap.Round)
    )

    // Ciemne wnętrze koszyka (perspektywa 3D od góry)
    val interior = Path().apply {
        moveTo(w * 0.16f, h * 0.35f)
        lineTo(w * 0.84f, h * 0.35f)
        lineTo(w * 0.79f, h * 0.47f)
        lineTo(w * 0.21f, h * 0.47f)
        close()
    }
    drawPath(
        interior,
        brush = Brush.verticalGradient(listOf(Color(0xFF6B0909), Color(0xFF9E1515)))
    )

    // Główny korpus czerwonego koszyka sklepowego 2.5D (trapez w perspektywie)
    val body = Path().apply {
        moveTo(w * 0.14f, h * 0.42f)
        lineTo(w * 0.86f, h * 0.42f)
        lineTo(w * 0.78f, h * 0.82f)
        cubicTo(w * 0.76f, h * 0.86f, w * 0.68f, h * 0.87f, w * 0.50f, h * 0.87f)
        cubicTo(w * 0.32f, h * 0.87f, w * 0.24f, h * 0.86f, w * 0.22f, h * 0.82f)
        close()
    }
    drawPath(
        body,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFF6659), Color(0xFFE52420), Color(0xFFB71212), Color(0xFF8C0B0B)),
            start = Offset(w * 0.18f, h * 0.40f),
            end = Offset(w * 0.82f, h * 0.86f)
        )
    )

    // Żebrowane otwory wentylacyjne w przedniej ściance koszyka
    val slotXs = listOf(0.27f, 0.385f, 0.50f, 0.615f, 0.73f)
    slotXs.forEach { sx ->
        val slotW = w * 0.068f
        val slotH = h * 0.24f
        val left = w * sx - slotW * 0.5f
        val top = h * 0.53f
        // Subtelne jasne podbicie pod spodem (efekt 3D krawędzi plastiku)
        drawRoundRect(
            color = Color(0x55FF9E99),
            topLeft = Offset(left, top + sw * 0.45f),
            size = Size(slotW, slotH),
            cornerRadius = CornerRadius(slotW * 0.5f, slotW * 0.5f)
        )
        // Wgłębiony otwór
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF6B0A0A), Color(0xFF9C1616))),
            topLeft = Offset(left, top),
            size = Size(slotW, slotH),
            cornerRadius = CornerRadius(slotW * 0.5f, slotW * 0.5f)
        )
    }
    drawPath(body, color = GenOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Gruba, błyszcząca górna krawędź koszyka
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFF7A70), Color(0xFFDC1F1B), Color(0xFFA81010))),
        topLeft = Offset(w * 0.10f, h * 0.35f),
        size = Size(w * 0.80f, h * 0.115f),
        cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
    )
    // Błyszczący pasek specular na obręczy
    drawLine(
        color = Color(0xBBFFFFFF),
        start = Offset(w * 0.17f, h * 0.382f),
        end = Offset(w * 0.54f, h * 0.382f),
        strokeWidth = sw * 0.7f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = GenOutline,
        topLeft = Offset(w * 0.10f, h * 0.35f),
        size = Size(w * 0.80f, h * 0.115f),
        cornerRadius = CornerRadius(w * 0.055f, w * 0.055f),
        style = Stroke(sw * 0.95f)
    )

    // Przedni kremowo-biały uchwyt (lekko oparty o krawędź)
    drawArc(
        color = GenOutline,
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(w * 0.25f, h * 0.18f),
        size = Size(w * 0.50f, h * 0.38f),
        style = Stroke(width = sw * 2.5f, cap = StrokeCap.Round)
    )
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEDE4D7))),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(w * 0.25f, h * 0.18f),
        size = Size(w * 0.50f, h * 0.38f),
        style = Stroke(width = sw * 1.55f, cap = StrokeCap.Round)
    )

    // Świecący żółty piorun (emblemat generatora) w lewym dolnym rogu koszyka!
    val boltCenter = Offset(w * 0.26f, h * 0.72f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xCCFFE55C), Color(0x44FFA000), Color.Transparent),
            center = boltCenter,
            radius = w * 0.22f
        ),
        radius = w * 0.22f,
        center = boltCenter
    )
    val bolt = Path().apply {
        moveTo(w * 0.29f, h * 0.54f)
        lineTo(w * 0.15f, h * 0.73f)
        lineTo(w * 0.25f, h * 0.73f)
        lineTo(w * 0.20f, h * 0.90f)
        lineTo(w * 0.38f, h * 0.68f)
        lineTo(w * 0.28f, h * 0.68f)
        close()
    }
    drawPath(
        bolt,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFEA00), Color(0xFFFF8F00)))
    )
    drawPath(bolt, color = GenOutline, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    drawCircle(Color(0xCCFFFFFF), w * 0.02f, Offset(w * 0.26f, h * 0.63f))
}

private fun DrawScope.drawWoodenCrate() {
    val w = size.width
    val h = size.height
    val sw = (size.minDimension * 0.04f).coerceAtLeast(1.6f)

    // Cień
    drawOval(Color(0x2E3A1D08), Offset(w * 0.14f, h * 0.78f), Size(w * 0.72f, h * 0.14f))

    // Zielone listki i warzywa wystające ze skrzynki
    drawCircle(Color(0xFF66BB6A), w * 0.14f, Offset(w * 0.36f, h * 0.28f))
    drawCircle(GenOutline, w * 0.14f, Offset(w * 0.36f, h * 0.28f), style = Stroke(sw * 0.75f))
    drawCircle(Color(0xFF43A047), w * 0.13f, Offset(w * 0.56f, h * 0.25f))
    drawCircle(GenOutline, w * 0.13f, Offset(w * 0.56f, h * 0.25f), style = Stroke(sw * 0.75f))
    drawCircle(Color(0xFFFF7043), w * 0.12f, Offset(w * 0.64f, h * 0.34f))
    drawCircle(GenOutline, w * 0.12f, Offset(w * 0.64f, h * 0.34f), style = Stroke(sw * 0.75f))

    // Drewniana skrzynka
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE3A25D), Color(0xFF9C5B24))),
        topLeft = Offset(w * 0.16f, h * 0.34f),
        size = Size(w * 0.68f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    // Deski poziome
    drawLine(Color(0xFF703B13), Offset(w * 0.17f, h * 0.50f), Offset(w * 0.83f, h * 0.50f), sw * 0.85f)
    drawLine(Color(0xFF703B13), Offset(w * 0.17f, h * 0.67f), Offset(w * 0.83f, h * 0.67f), sw * 0.85f)
    // Pionowe listwy boczne
    drawRoundRect(
        color = Color(0xFFBA7332),
        topLeft = Offset(w * 0.18f, h * 0.34f),
        size = Size(w * 0.11f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(
        color = Color(0xFFBA7332),
        topLeft = Offset(w * 0.71f, h * 0.34f),
        size = Size(w * 0.11f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(
        color = GenOutline,
        topLeft = Offset(w * 0.16f, h * 0.34f),
        size = Size(w * 0.68f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        style = Stroke(sw)
    )
    // Gwoździe
    listOf(
        Offset(w * 0.235f, h * 0.41f),
        Offset(w * 0.765f, h * 0.41f),
        Offset(w * 0.235f, h * 0.76f),
        Offset(w * 0.765f, h * 0.76f)
    ).forEach { drawCircle(Color(0xFF4E342E), w * 0.018f, it) }
}

private fun DrawScope.drawRedGiftSack() {
    val w = size.width
    val h = size.height
    val sw = (size.minDimension * 0.04f).coerceAtLeast(1.6f)

    // Wystające pudełka prezentów
    drawRoundRect(Color(0xFF26A69A), Offset(w * 0.28f, h * 0.16f), Size(w * 0.20f, h * 0.18f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRoundRect(Color(0xFFFFCA28), Offset(w * 0.52f, h * 0.18f), Size(w * 0.18f, h * 0.16f), CornerRadius(w * 0.03f, w * 0.03f))

    val sack = Path().apply {
        moveTo(w * 0.32f, h * 0.32f)
        lineTo(w * 0.68f, h * 0.32f)
        cubicTo(w * 0.86f, h * 0.46f, w * 0.86f, h * 0.82f, w * 0.66f, h * 0.86f)
        lineTo(w * 0.34f, h * 0.86f)
        cubicTo(w * 0.14f, h * 0.82f, w * 0.14f, h * 0.46f, w * 0.32f, h * 0.32f)
        close()
    }
    drawPath(
        sack,
        brush = Brush.radialGradient(listOf(Color(0xFFEF5350), Color(0xFFB71C1C)), center = Offset(w * 0.42f, h * 0.50f), radius = w * 0.45f)
    )
    drawPath(sack, color = GenOutline, style = Stroke(sw, join = StrokeJoin.Round))

    // Złota wstążka wiążąca
    drawRoundRect(Color(0xFFFFCA28), Offset(w * 0.28f, h * 0.30f), Size(w * 0.44f, h * 0.08f), CornerRadius(w * 0.04f, w * 0.04f))
    drawRoundRect(GenOutline, Offset(w * 0.28f, h * 0.30f), Size(w * 0.44f, h * 0.08f), CornerRadius(w * 0.04f, w * 0.04f), style = Stroke(sw * 0.7f))
}

private fun DrawScope.drawEspressoMachine() {
    val w = size.width
    val h = size.height
    val sw = (size.minDimension * 0.04f).coerceAtLeast(1.6f)

    // Korpus ekspresu
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFD7CCC8), Color(0xFFA1887F))),
        topLeft = Offset(w * 0.20f, h * 0.20f),
        size = Size(w * 0.60f, h * 0.62f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    // Górna część z zegarem ciśnienia
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFBCAAA4), Color(0xFF795548))),
        topLeft = Offset(w * 0.18f, h * 0.16f),
        size = Size(w * 0.64f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    // Manometr
    drawCircle(Color.White, w * 0.065f, Offset(w * 0.50f, h * 0.25f))
    drawCircle(GenOutline, w * 0.065f, Offset(w * 0.50f, h * 0.25f), style = Stroke(sw * 0.7f))
    drawLine(Color(0xFFD32F2F), Offset(w * 0.50f, h * 0.25f), Offset(w * 0.54f, h * 0.22f), sw * 0.6f, StrokeCap.Round)

    // Wnęka ekspresu
    drawRoundRect(
        color = Color(0xFF4E342E),
        topLeft = Offset(w * 0.28f, h * 0.38f),
        size = Size(w * 0.44f, h * 0.36f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // Kolba (portafilter)
    drawRoundRect(Color(0xFFCFD8DC), Offset(w * 0.42f, h * 0.37f), Size(w * 0.16f, h * 0.09f), CornerRadius(w * 0.03f, w * 0.03f))
    drawLine(Color(0xFF212121), Offset(w * 0.58f, h * 0.41f), Offset(w * 0.78f, h * 0.44f), sw * 1.4f, StrokeCap.Round)

    // Strużka kawy i filiżanka
    drawLine(Color(0xFF8D5524), Offset(w * 0.50f, h * 0.46f), Offset(w * 0.50f, h * 0.56f), sw * 0.9f)
    drawRoundRect(Color.White, Offset(w * 0.40f, h * 0.56f), Size(w * 0.20f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))

    // Obrys całego ekspresu
    drawRoundRect(
        color = GenOutline,
        topLeft = Offset(w * 0.20f, h * 0.16f),
        size = Size(w * 0.60f, h * 0.66f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        style = Stroke(sw)
    )
}
