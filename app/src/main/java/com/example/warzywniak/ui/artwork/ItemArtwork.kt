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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ItemIllustration(
    artworkKey: String,
    modifier: Modifier = Modifier,
    isSilhouette: Boolean = false,
    silhouetteColor: Color = Color(0xFFB88856)
) {
    if (artworkKey.startsWith("cafe_")) {
        val item = com.example.warzywniak.data.ThemeCatalog.byId("kocia_kawiarnia")
            .items.firstOrNull { it.artworkKey == artworkKey }
        if (item != null) return CafeSprite(item.level - 1, modifier,
            if (isSilhouette) ColorFilter.tint(silhouetteColor.copy(alpha = 0.72f)) else null)
    }
    if (artworkKey.startsWith("veg_")) {
        val item = com.example.warzywniak.data.ThemeCatalog.byId("warzywniak")
            .items.firstOrNull { it.artworkKey == artworkKey }
        if (item != null) return MarketSprite(item.level - 1, modifier,
            if (isSilhouette) ColorFilter.tint(silhouetteColor.copy(alpha = 0.72f)) else null)
    }
    if (artworkKey.startsWith("flw_")) {
        val item = com.example.warzywniak.data.ThemeCatalog.byId("kwiaciarnia_rozana")
            .items.firstOrNull { it.artworkKey == artworkKey }
        if (item != null) return BoutiqueSprite(24 + item.level, modifier,
            if (isSilhouette) ColorFilter.tint(silhouetteColor.copy(alpha = 0.72f)) else null)
    }
    val tintFilter = if (isSilhouette) {
        ColorFilter.tint(silhouetteColor.copy(alpha = 0.72f), BlendMode.SrcIn)
    } else {
        null
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = if (isSilhouette) 0.92f else 1f
                colorFilter = tintFilter
            }
    ) {
        // Miękki, uziemiony cień 2.5D pod przedmiotem
        drawOval(
            color = Color(0x2E3B1D0A),
            topLeft = Offset(size.width * 0.14f, size.height * 0.78f),
            size = Size(size.width * 0.72f, size.height * 0.16f)
        )
        drawOval(
            color = Color(0x22261105),
            topLeft = Offset(size.width * 0.24f, size.height * 0.81f),
            size = Size(size.width * 0.52f, size.height * 0.10f)
        )

        when (artworkKey) {
            // Warzywniak (10 poziomów + alias veg_cabbage)
            "veg_lettuce", "veg_cabbage" -> drawLettuce()
            "veg_tomato" -> drawTomato()
            "veg_pepper" -> drawPepper()
            "veg_carrot" -> drawCarrot()
            "veg_mushroom" -> drawMushroom()
            "veg_eggplant" -> drawEggplant()
            "veg_broccoli" -> drawBroccoli()
            "veg_corn" -> drawCorn()
            "veg_pumpkin" -> drawPumpkin()
            "veg_basket" -> drawVegBasket()
            "veg_cucumber" -> drawCucumber()
            "veg_watermelon" -> drawWatermelon()
            "veg_garlic" -> drawGarlic()
            // Specjalne
            "special_wild" -> drawSpecialWild()
            // Świąteczna Pracownia
            "xmas_gingerbread" -> drawGingerbread()
            "xmas_candy_cane" -> drawXmasCandyCane()
            "xmas_bauble" -> drawBauble()
            "xmas_pinecone" -> drawXmasPinecone()
            "xmas_bell" -> drawBell()
            "xmas_cocoa" -> drawXmasCocoa()
            "xmas_gift" -> drawGift()
            "xmas_wreath" -> drawXmasWreath()
            "xmas_tree" -> drawSmallTree()
            "xmas_snowglobe" -> drawXmasSnowglobe()
            "xmas_sleigh" -> drawSleigh()
            "xmas_full_sack" -> drawFullSantaSack()
            // Kocia Kawiarnia
            "cafe_bean" -> drawCoffeeBean()
            "cafe_ground" -> drawGroundCoffee()
            "cafe_espresso" -> drawEspresso()
            "cafe_matcha" -> drawCafeMatcha()
            "cafe_cappuccino" -> drawCappuccino()
            "cafe_macarons" -> drawCafeMacarons()
            "cafe_cat_latte" -> drawCatLatte()
            "cafe_cheesecake" -> drawCafeCheesecake()
            "cafe_dessert" -> drawCoffeeWithDessert()
            "cafe_berry_cake" -> drawCafeBerryCake()
            "cafe_teapot_cat" -> drawCafeTeapotCat()
            "cafe_feast" -> drawCatFeastTray()
            // Kwiaciarnia Różana
            "flw_seed" -> drawFlowerSeed()
            "flw_sprout" -> drawFlowerSprout()
            "flw_daisy" -> drawFlowerDaisy()
            "flw_tulip" -> drawFlowerTulip()
            "flw_lavender" -> drawFlowerLavender()
            "flw_sunflower" -> drawFlowerSunflower()
            "flw_rose" -> drawFlowerRose()
            "flw_peony" -> drawFlowerPeony()
            "flw_orchid" -> drawFlowerOrchid()
            "flw_crown" -> drawFlowerCrown()
            "flw_basket" -> drawFlowerBasket()
            "flw_bridal_bouquet" -> drawBridalBouquet()
            else -> drawLettuce()
        }
    }
}

private val OutlineColor = Color(0xFF4A2511)
private val SpecularWhite = Color(0xBBFFFFFF)
private val SoftSpecular = Color(0x77FFFFFF)

private fun DrawScope.strokeWidth(): Float = (size.minDimension * 0.036f).coerceAtLeast(1.4f)

// ============================================================================
// 1. WARZYWNIAK — 2.5D GLOSSY CASUAL STYLE
// ============================================================================

private fun DrawScope.drawLettuce() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Tylny górny liść falowany
    val topBackLeaf = Path().apply {
        moveTo(w * 0.28f, h * 0.36f)
        cubicTo(w * 0.24f, h * 0.14f, w * 0.44f, h * 0.10f, w * 0.50f, h * 0.18f)
        cubicTo(w * 0.58f, h * 0.09f, w * 0.78f, h * 0.15f, w * 0.72f, h * 0.38f)
        close()
    }
    drawPath(
        topBackLeaf,
        brush = Brush.verticalGradient(listOf(Color(0xFF7ED945), Color(0xFF2E8B28)))
    )
    drawPath(topBackLeaf, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Zewnętrzny liść lewy (pofalowany, soczyście zielony)
    val outerLeafLeft = Path().apply {
        moveTo(w * 0.49f, h * 0.84f)
        cubicTo(w * 0.12f, h * 0.84f, w * 0.06f, h * 0.52f, w * 0.16f, h * 0.36f)
        cubicTo(w * 0.12f, h * 0.24f, w * 0.28f, h * 0.18f, w * 0.38f, h * 0.26f)
        cubicTo(w * 0.46f, h * 0.42f, w * 0.50f, h * 0.64f, w * 0.49f, h * 0.84f)
        close()
    }
    drawPath(
        outerLeafLeft,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFA7EA48), Color(0xFF56B830), Color(0xFF256F1E)),
            center = Offset(w * 0.24f, h * 0.42f),
            radius = w * 0.46f
        )
    )
    drawPath(outerLeafLeft, color = OutlineColor, style = Stroke(sw * 0.95f, join = StrokeJoin.Round))

    // Zewnętrzny liść prawy
    val outerLeafRight = Path().apply {
        moveTo(w * 0.51f, h * 0.84f)
        cubicTo(w * 0.88f, h * 0.84f, w * 0.94f, h * 0.52f, w * 0.84f, h * 0.36f)
        cubicTo(w * 0.88f, h * 0.24f, w * 0.72f, h * 0.18f, w * 0.62f, h * 0.26f)
        cubicTo(w * 0.54f, h * 0.42f, w * 0.50f, h * 0.64f, w * 0.51f, h * 0.84f)
        close()
    }
    drawPath(
        outerLeafRight,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF9BE342), Color(0xFF47A628), Color(0xFF1F6319)),
            center = Offset(w * 0.74f, h * 0.42f),
            radius = w * 0.46f
        )
    )
    drawPath(outerLeafRight, color = OutlineColor, style = Stroke(sw * 0.95f, join = StrokeJoin.Round))

    // Jasne, kuliste serce sałaty/kapusty (3D objętość)
    val coreCenter = Offset(w * 0.50f, h * 0.55f)
    val coreRadius = w * 0.29f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF3FA9B), Color(0xFFB3E84A), Color(0xFF59B32C), Color(0xFF2E7D20)),
            center = Offset(w * 0.41f, h * 0.43f),
            radius = w * 0.38f
        ),
        radius = coreRadius,
        center = coreCenter
    )

    // Miękki refleks odbity od spodu (bounce rim)
    drawArc(
        color = Color(0x66DCFF7A),
        startAngle = 25f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(coreCenter.x - coreRadius * 0.86f, coreCenter.y - coreRadius * 0.86f),
        size = Size(coreRadius * 1.72f, coreRadius * 1.72f),
        style = Stroke(sw * 0.9f, cap = StrokeCap.Round)
    )

    // Warstwy zwiniętych liści w środku
    val innerWrap = Path().apply {
        moveTo(w * 0.26f, h * 0.59f)
        cubicTo(w * 0.36f, h * 0.30f, w * 0.64f, h * 0.30f, w * 0.74f, h * 0.54f)
        moveTo(w * 0.33f, h * 0.72f)
        cubicTo(w * 0.45f, h * 0.49f, w * 0.62f, h * 0.49f, w * 0.68f, h * 0.71f)
    }
    drawPath(innerWrap, color = Color(0xFF2B6E1D), style = Stroke(sw * 0.85f, cap = StrokeCap.Round))
    drawPath(innerWrap, color = Color(0xEEEDF99E), style = Stroke(sw * 0.45f, cap = StrokeCap.Round))

    drawCircle(
        color = OutlineColor,
        radius = coreRadius,
        center = coreCenter,
        style = Stroke(sw)
    )

    // Błyszczące plamki specular
    rotate(-22f, pivot = Offset(w * 0.38f, h * 0.38f)) {
        drawOval(
            color = SpecularWhite,
            topLeft = Offset(w * 0.31f, h * 0.33f),
            size = Size(w * 0.14f, h * 0.085f)
        )
    }
    drawCircle(color = SpecularWhite, radius = w * 0.024f, center = Offset(w * 0.24f, h * 0.45f))
    drawCircle(color = SoftSpecular, radius = w * 0.022f, center = Offset(w * 0.76f, h * 0.38f))
}

private fun DrawScope.drawTomato() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Pękaty, super-błyszczący korpus pomidora
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.27f)
        cubicTo(w * 0.79f, h * 0.23f, w * 0.89f, h * 0.45f, w * 0.85f, h * 0.66f)
        cubicTo(w * 0.81f, h * 0.85f, w * 0.63f, h * 0.89f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.37f, h * 0.89f, w * 0.19f, h * 0.85f, w * 0.15f, h * 0.66f)
        cubicTo(w * 0.11f, h * 0.45f, w * 0.21f, h * 0.23f, w * 0.50f, h * 0.27f)
        close()
    }
    drawPath(
        path = body,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF9E7D), Color(0xFFF63B2B), Color(0xFFD01616), Color(0xFF8A0A0A)),
            center = Offset(w * 0.36f, h * 0.40f),
            radius = w * 0.52f
        )
    )

    // Ciepły refleks brzegowy (bounce rim) na dole po prawej
    drawArc(
        color = Color(0x66FFAB76),
        startAngle = 20f,
        sweepAngle = 95f,
        useCenter = false,
        topLeft = Offset(w * 0.21f, h * 0.34f),
        size = Size(w * 0.58f, h * 0.47f),
        style = Stroke(sw * 1.1f, cap = StrokeCap.Round)
    )

    drawPath(path = body, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Wyrazisty biały łuk specular + kropka
    rotate(-28f, pivot = Offset(w * 0.31f, h * 0.43f)) {
        drawOval(
            color = SpecularWhite,
            topLeft = Offset(w * 0.23f, h * 0.37f),
            size = Size(w * 0.16f, h * 0.10f)
        )
    }
    drawCircle(color = SpecularWhite, radius = w * 0.028f, center = Offset(w * 0.24f, h * 0.55f))

    // Zielona 5-ramienna szypułka z ogonkiem
    val calyx = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        cubicTo(w * 0.55f, h * 0.12f, w * 0.56f, h * 0.20f, w * 0.54f, h * 0.26f)
        lineTo(w * 0.72f, h * 0.22f)
        quadraticTo(w * 0.62f, h * 0.30f, w * 0.56f, h * 0.32f)
        lineTo(w * 0.66f, h * 0.43f)
        quadraticTo(w * 0.55f, h * 0.37f, w * 0.50f, h * 0.35f)
        quadraticTo(w * 0.45f, h * 0.37f, w * 0.34f, h * 0.43f)
        lineTo(w * 0.44f, h * 0.32f)
        quadraticTo(w * 0.38f, h * 0.30f, w * 0.28f, h * 0.22f)
        lineTo(w * 0.46f, h * 0.26f)
        cubicTo(w * 0.45f, h * 0.19f, w * 0.46f, h * 0.12f, w * 0.50f, h * 0.12f)
        close()
    }
    drawPath(
        calyx,
        brush = Brush.verticalGradient(listOf(Color(0xFF8BE04E), Color(0xFF399E2C), Color(0xFF1F6A19)))
    )
    drawPath(calyx, color = OutlineColor, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
    drawCircle(color = SoftSpecular, radius = w * 0.02f, center = Offset(w * 0.50f, h * 0.27f))
}

private fun DrawScope.drawPepper() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Para błyszczących papryk: większa żółta po lewej, mniejsza czerwona po prawej
    // 1. Większa żółta papryka (lewa)
    rotate(-8f, pivot = Offset(w * 0.38f, h * 0.52f)) {
        val yStem = Path().apply {
            moveTo(w * 0.34f, h * 0.28f)
            quadraticTo(w * 0.34f, h * 0.13f, w * 0.46f, h * 0.14f)
            lineTo(w * 0.44f, h * 0.20f)
            quadraticTo(w * 0.39f, h * 0.20f, w * 0.39f, h * 0.28f)
            close()
        }
        drawPath(yStem, brush = Brush.verticalGradient(listOf(Color(0xFF7ED945), Color(0xFF2E8B28))))
        drawPath(yStem, color = OutlineColor, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))

        // Boczne płaty żółtej papryki
        val yLeft = Path().apply {
            moveTo(w * 0.30f, h * 0.28f)
            cubicTo(w * 0.10f, h * 0.29f, w * 0.10f, h * 0.65f, w * 0.22f, h * 0.79f)
            cubicTo(w * 0.30f, h * 0.85f, w * 0.38f, h * 0.80f, w * 0.38f, h * 0.72f)
            lineTo(w * 0.36f, h * 0.28f)
            close()
        }
        val yRight = Path().apply {
            moveTo(w * 0.46f, h * 0.28f)
            cubicTo(w * 0.66f, h * 0.29f, w * 0.66f, h * 0.65f, w * 0.54f, h * 0.79f)
            cubicTo(w * 0.46f, h * 0.85f, w * 0.38f, h * 0.80f, w * 0.38f, h * 0.72f)
            lineTo(w * 0.40f, h * 0.28f)
            close()
        }
        val yCenter = Path().apply {
            moveTo(w * 0.27f, h * 0.31f)
            cubicTo(w * 0.33f, h * 0.25f, w * 0.43f, h * 0.25f, w * 0.49f, h * 0.31f)
            cubicTo(w * 0.53f, h * 0.52f, w * 0.48f, h * 0.82f, w * 0.38f, h * 0.82f)
            cubicTo(w * 0.28f, h * 0.82f, w * 0.23f, h * 0.52f, w * 0.27f, h * 0.31f)
            close()
        }
        drawPath(yLeft, brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFE68A00))))
        drawPath(yRight, brush = Brush.verticalGradient(listOf(Color(0xFFFFCA28), Color(0xFFD97706))))
        drawPath(yLeft, color = OutlineColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
        drawPath(yRight, color = OutlineColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
        drawPath(
            yCenter,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF9B0), Color(0xFFFFD426), Color(0xFFF59E0B)),
                center = Offset(w * 0.34f, h * 0.42f),
                radius = w * 0.32f
            )
        )
        drawPath(yCenter, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
        drawOval(color = SpecularWhite, topLeft = Offset(w * 0.29f, h * 0.35f), size = Size(w * 0.085f, h * 0.16f))
        drawCircle(color = SpecularWhite, radius = w * 0.022f, center = Offset(w * 0.32f, h * 0.57f))
    }

    // 2. Mniejsza czerwona papryka (prawa, wysunięta lekko na przód)
    rotate(11f, pivot = Offset(w * 0.67f, h * 0.60f)) {
        val rStem = Path().apply {
            moveTo(w * 0.65f, h * 0.42f)
            quadraticTo(w * 0.65f, h * 0.30f, w * 0.76f, h * 0.31f)
            lineTo(w * 0.74f, h * 0.36f)
            quadraticTo(w * 0.70f, h * 0.36f, w * 0.70f, h * 0.42f)
            close()
        }
        drawPath(rStem, brush = Brush.verticalGradient(listOf(Color(0xFF7ED945), Color(0xFF2E8B28))))
        drawPath(rStem, color = OutlineColor, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))

        val rLeft = Path().apply {
            moveTo(w * 0.62f, h * 0.42f)
            cubicTo(w * 0.47f, h * 0.43f, w * 0.46f, h * 0.72f, w * 0.56f, h * 0.83f)
            cubicTo(w * 0.62f, h * 0.88f, w * 0.68f, h * 0.84f, w * 0.68f, h * 0.78f)
            lineTo(w * 0.66f, h * 0.42f)
            close()
        }
        val rRight = Path().apply {
            moveTo(w * 0.74f, h * 0.42f)
            cubicTo(w * 0.89f, h * 0.43f, w * 0.90f, h * 0.72f, w * 0.80f, h * 0.83f)
            cubicTo(w * 0.74f, h * 0.88f, w * 0.68f, h * 0.84f, w * 0.68f, h * 0.78f)
            lineTo(w * 0.70f, h * 0.42f)
            close()
        }
        val rCenter = Path().apply {
            moveTo(w * 0.59f, h * 0.44f)
            cubicTo(w * 0.64f, h * 0.39f, w * 0.72f, h * 0.39f, w * 0.77f, h * 0.44f)
            cubicTo(w * 0.80f, h * 0.62f, w * 0.76f, h * 0.86f, w * 0.68f, h * 0.86f)
            cubicTo(w * 0.60f, h * 0.86f, w * 0.56f, h * 0.62f, w * 0.59f, h * 0.44f)
            close()
        }
        drawPath(rLeft, brush = Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))))
        drawPath(rRight, brush = Brush.verticalGradient(listOf(Color(0xFFDC2626), Color(0xFF991B1B))))
        drawPath(rLeft, color = OutlineColor, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
        drawPath(rRight, color = OutlineColor, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
        drawPath(
            rCenter,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF9A8B), Color(0xFFEF2D2D), Color(0xFFB71C1C)),
                center = Offset(w * 0.64f, h * 0.53f),
                radius = w * 0.25f
            )
        )
        drawPath(rCenter, color = OutlineColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
        drawOval(color = SpecularWhite, topLeft = Offset(w * 0.61f, h * 0.48f), size = Size(w * 0.068f, h * 0.13f))
    }
}

private fun DrawScope.drawCarrot() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    rotate(degrees = 28f, pivot = Offset(w * 0.50f, h * 0.52f)) {
        // Bujna pierzasta natka marchewki (5 listków)
        val backLeaves = Path().apply {
            moveTo(w * 0.46f, h * 0.29f)
            cubicTo(w * 0.22f, h * 0.14f, w * 0.22f, h * 0.05f, w * 0.43f, h * 0.22f)
            moveTo(w * 0.54f, h * 0.29f)
            cubicTo(w * 0.78f, h * 0.14f, w * 0.78f, h * 0.05f, w * 0.57f, h * 0.22f)
        }
        drawPath(backLeaves, brush = Brush.verticalGradient(listOf(Color(0xFF7ED945), Color(0xFF2E7D32))))
        drawPath(backLeaves, color = OutlineColor, style = Stroke(sw * 0.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val frontLeaves = Path().apply {
            moveTo(w * 0.48f, h * 0.28f)
            cubicTo(w * 0.34f, h * 0.07f, w * 0.44f, h * 0.02f, w * 0.50f, h * 0.20f)
            cubicTo(w * 0.56f, h * 0.02f, w * 0.66f, h * 0.07f, w * 0.52f, h * 0.28f)
            close()
        }
        drawPath(frontLeaves, brush = Brush.verticalGradient(listOf(Color(0xFFA7EA48), Color(0xFF3FA32B))))
        drawPath(frontLeaves, color = OutlineColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

        // Korzeń marchewki (3D zaokrąglony stożek)
        val body = Path().apply {
            moveTo(w * 0.34f, h * 0.30f)
            cubicTo(w * 0.37f, h * 0.22f, w * 0.63f, h * 0.22f, w * 0.66f, h * 0.30f)
            cubicTo(w * 0.69f, h * 0.48f, w * 0.58f, h * 0.80f, w * 0.50f, h * 0.89f)
            cubicTo(w * 0.42f, h * 0.80f, w * 0.31f, h * 0.48f, w * 0.34f, h * 0.30f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFD07B), Color(0xFFFF8624), Color(0xFFE64A19), Color(0xFFB52E08)),
                start = Offset(w * 0.32f, h * 0.26f),
                end = Offset(w * 0.66f, h * 0.84f)
            )
        )

        // Miękkie bruzdy z delikatnym rozjaśnieniem pod spodem
        val grooves = listOf(
            Triple(0.51f, 0.63f, 0.40f),
            Triple(0.39f, 0.51f, 0.54f),
            Triple(0.49f, 0.58f, 0.67f)
        )
        grooves.forEach { (x1, x2, y) ->
            drawLine(
                color = Color(0xAAFFCC80),
                start = Offset(w * x1, h * (y + 0.018f)),
                end = Offset(w * x2, h * (y + 0.018f)),
                strokeWidth = sw * 0.55f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFAE3108),
                start = Offset(w * x1, h * y),
                end = Offset(w * x2, h * y),
                strokeWidth = sw * 0.72f,
                cap = StrokeCap.Round
            )
        }

        // Błyszczący pas specular + kropka
        drawLine(
            color = SpecularWhite,
            start = Offset(w * 0.41f, h * 0.33f),
            end = Offset(w * 0.45f, h * 0.63f),
            strokeWidth = sw * 1.35f,
            cap = StrokeCap.Round
        )
        drawCircle(color = SpecularWhite, radius = w * 0.022f, center = Offset(w * 0.47f, h * 0.72f))

        drawPath(path = body, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawMushroom() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // 1. Większy pieczarka/grzybek po lewej
    rotate(-7f, pivot = Offset(w * 0.40f, h * 0.54f)) {
        // Nóżka kremowa
        val stalk1 = Path().apply {
            moveTo(w * 0.30f, h * 0.50f)
            lineTo(w * 0.52f, h * 0.50f)
            cubicTo(w * 0.55f, h * 0.66f, w * 0.54f, h * 0.80f, w * 0.41f, h * 0.81f)
            cubicTo(w * 0.28f, h * 0.80f, w * 0.27f, h * 0.66f, w * 0.30f, h * 0.50f)
            close()
        }
        drawPath(
            stalk1,
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFF3E2C8), Color(0xFFCDB08E)))
        )
        drawPath(stalk1, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

        // Cień blaszek pod kapeluszem
        drawOval(
            color = Color(0xFF7D5033),
            topLeft = Offset(w * 0.16f, h * 0.46f),
            size = Size(w * 0.50f, h * 0.12f)
        )
        drawOval(
            color = OutlineColor,
            topLeft = Offset(w * 0.16f, h * 0.46f),
            size = Size(w * 0.50f, h * 0.12f),
            style = Stroke(sw * 0.75f)
        )

        // Pękaty beżowo-brązowy kapelusz
        val cap1 = Path().apply {
            moveTo(w * 0.14f, h * 0.51f)
            cubicTo(w * 0.12f, h * 0.24f, w * 0.30f, h * 0.17f, w * 0.41f, h * 0.17f)
            cubicTo(w * 0.54f, h * 0.17f, w * 0.70f, h * 0.25f, w * 0.68f, h * 0.51f)
            quadraticTo(w * 0.41f, h * 0.57f, w * 0.14f, h * 0.51f)
            close()
        }
        drawPath(
            cap1,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF6DEC0), Color(0xFFD39C6A), Color(0xFF9E6235), Color(0xFF6B3E1D)),
                center = Offset(w * 0.33f, h * 0.30f),
                radius = w * 0.40f
            )
        )
        drawPath(cap1, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

        // Połysk na kapeluszu
        rotate(-20f, pivot = Offset(w * 0.29f, h * 0.30f)) {
            drawOval(color = SpecularWhite, topLeft = Offset(w * 0.22f, h * 0.25f), size = Size(w * 0.14f, h * 0.08f))
        }
        drawCircle(color = SpecularWhite, radius = w * 0.022f, center = Offset(w * 0.22f, h * 0.38f))
    }

    // 2. Mniejszy pochylony grzybek po prawej z przodu
    rotate(14f, pivot = Offset(w * 0.70f, h * 0.66f)) {
        val stalk2 = Path().apply {
            moveTo(w * 0.61f, h * 0.63f)
            lineTo(w * 0.78f, h * 0.63f)
            cubicTo(w * 0.80f, h * 0.74f, w * 0.78f, h * 0.84f, w * 0.695f, h * 0.85f)
            cubicTo(w * 0.61f, h * 0.84f, w * 0.59f, h * 0.74f, w * 0.61f, h * 0.63f)
            close()
        }
        drawPath(
            stalk2,
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFF1DEC2), Color(0xFFC8A986)))
        )
        drawPath(stalk2, color = OutlineColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

        drawOval(
            color = Color(0xFF7D5033),
            topLeft = Offset(w * 0.51f, h * 0.60f),
            size = Size(w * 0.37f, h * 0.09f)
        )

        val cap2 = Path().apply {
            moveTo(w * 0.50f, h * 0.64f)
            cubicTo(w * 0.49f, h * 0.44f, w * 0.61f, h * 0.38f, w * 0.695f, h * 0.38f)
            cubicTo(w * 0.78f, h * 0.38f, w * 0.90f, h * 0.44f, w * 0.89f, h * 0.64f)
            quadraticTo(w * 0.695f, h * 0.69f, w * 0.50f, h * 0.64f)
            close()
        }
        drawPath(
            cap2,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF8E3C8), Color(0xFFD59D6B), Color(0xFF9C5E32)),
                center = Offset(w * 0.63f, h * 0.48f),
                radius = w * 0.28f
            )
        )
        drawPath(cap2, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
        rotate(-18f, pivot = Offset(w * 0.62f, h * 0.49f)) {
            drawOval(color = SpecularWhite, topLeft = Offset(w * 0.57f, h * 0.45f), size = Size(w * 0.10f, h * 0.06f))
        }
    }
}

private fun DrawScope.drawEggplant() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    rotate(degrees = 18f, pivot = Offset(w * 0.50f, h * 0.52f)) {
        val body = Path().apply {
            moveTo(w * 0.41f, h * 0.26f)
            cubicTo(w * 0.49f, h * 0.21f, w * 0.59f, h * 0.23f, w * 0.61f, h * 0.32f)
            cubicTo(w * 0.74f, h * 0.52f, w * 0.77f, h * 0.84f, w * 0.50f, h * 0.88f)
            cubicTo(w * 0.24f, h * 0.84f, w * 0.27f, h * 0.54f, w * 0.41f, h * 0.26f)
            close()
        }
        drawPath(
            body,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFD46BF0), Color(0xFF8B23A8), Color(0xFF511078), Color(0xFF2B0547)),
                center = Offset(w * 0.41f, h * 0.48f),
                radius = w * 0.48f
            )
        )

        // Miękki fioletowo-różowy refleks odbity na dolnej krawędzi
        drawArc(
            color = Color(0x55E040FB),
            startAngle = 25f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = Offset(w * 0.31f, h * 0.45f),
            size = Size(w * 0.37f, h * 0.39f),
            style = Stroke(sw * 1.0f, cap = StrokeCap.Round)
        )

        drawPath(body, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

        // Glossy fioletowo-biały refleks świetlny
        rotate(10f, pivot = Offset(w * 0.40f, h * 0.56f)) {
            drawOval(
                color = Color(0x55F3D0FF),
                topLeft = Offset(w * 0.34f, h * 0.42f),
                size = Size(w * 0.12f, h * 0.30f)
            )
            drawOval(
                color = SpecularWhite,
                topLeft = Offset(w * 0.36f, h * 0.45f),
                size = Size(w * 0.075f, h * 0.21f)
            )
        }
        drawCircle(color = SpecularWhite, radius = w * 0.024f, center = Offset(w * 0.38f, h * 0.72f))

        // Zielona korona liściasta + ogonek
        val cap = Path().apply {
            moveTo(w * 0.46f, h * 0.11f)
            quadraticTo(w * 0.52f, h * 0.09f, w * 0.56f, h * 0.13f)
            lineTo(w * 0.56f, h * 0.23f)
            lineTo(w * 0.69f, h * 0.34f)
            lineTo(w * 0.57f, h * 0.31f)
            lineTo(w * 0.51f, h * 0.41f)
            lineTo(w * 0.44f, h * 0.31f)
            lineTo(w * 0.32f, h * 0.34f)
            lineTo(w * 0.44f, h * 0.23f)
            close()
        }
        drawPath(cap, brush = Brush.verticalGradient(listOf(Color(0xFF8BE04E), Color(0xFF399E2C), Color(0xFF1F6A19))))
        drawPath(cap, color = OutlineColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
        drawCircle(color = SoftSpecular, radius = w * 0.02f, center = Offset(w * 0.49f, h * 0.24f))
    }
}

private fun DrawScope.drawBroccoli() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Jasnozielona łodyga brokułu z rozgałęzieniami
    val stalk = Path().apply {
        moveTo(w * 0.35f, h * 0.52f)
        lineTo(w * 0.65f, h * 0.52f)
        cubicTo(w * 0.62f, h * 0.66f, w * 0.62f, h * 0.80f, w * 0.57f, h * 0.86f)
        quadraticTo(w * 0.50f, h * 0.89f, w * 0.43f, h * 0.86f)
        cubicTo(w * 0.38f, h * 0.80f, w * 0.38f, h * 0.66f, w * 0.35f, h * 0.52f)
        close()
    }
    drawPath(
        stalk,
        brush = Brush.horizontalGradient(listOf(Color(0xFFE0F79A), Color(0xFF9CD950), Color(0xFF579E2B)))
    )
    drawPath(stalk, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))
    drawLine(
        color = SoftSpecular,
        start = Offset(w * 0.44f, h * 0.62f),
        end = Offset(w * 0.46f, h * 0.80f),
        strokeWidth = sw * 0.9f,
        cap = StrokeCap.Round
    )

    // Puszyste różyczki brokułu (warstwa tylna ciemniejsza -> warstwa główna -> warstwa przednia jasna)
    val puffs = listOf(
        Triple(Offset(w * 0.25f, h * 0.44f), w * 0.16f, listOf(Color(0xFF66CC3F), Color(0xFF2B7A1F), Color(0xFF1A5212))),
        Triple(Offset(w * 0.75f, h * 0.44f), w * 0.16f, listOf(Color(0xFF66CC3F), Color(0xFF28751C), Color(0xFF184D10))),
        Triple(Offset(w * 0.36f, h * 0.28f), w * 0.18f, listOf(Color(0xFF8BE548), Color(0xFF3DA326), Color(0xFF1E6614))),
        Triple(Offset(w * 0.64f, h * 0.28f), w * 0.18f, listOf(Color(0xFF8BE548), Color(0xFF399E24), Color(0xFF1C6112))),
        Triple(Offset(w * 0.50f, h * 0.24f), w * 0.19f, listOf(Color(0xFFA7F052), Color(0xFF47B52B), Color(0xFF227017))),
        Triple(Offset(w * 0.37f, h * 0.46f), w * 0.16f, listOf(Color(0xFF96EA4B), Color(0xFF43AD29), Color(0xFF226E16))),
        Triple(Offset(w * 0.63f, h * 0.46f), w * 0.16f, listOf(Color(0xFF96EA4B), Color(0xFF3EA626), Color(0xFF206915))),
        Triple(Offset(w * 0.50f, h * 0.42f), w * 0.18f, listOf(Color(0xFFB5F55B), Color(0xFF4FBD2F), Color(0xFF257519)))
    )

    // Najpierw obrys konturowy całej korony
    puffs.forEach { (center, radius, _) ->
        drawCircle(color = OutlineColor, radius = radius + sw * 0.75f, center = center)
    }
    // Wypełnienia kuliste z gradientami 3D
    puffs.forEach { (center, radius, colors) ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = colors,
                center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f),
                radius = radius * 1.35f
            ),
            radius = radius,
            center = center
        )
    }

    // Drobne kropki faktury i błyski specular na różyczkach
    listOf(
        Offset(w * 0.46f, h * 0.18f) to w * 0.032f,
        Offset(w * 0.31f, h * 0.24f) to w * 0.028f,
        Offset(w * 0.61f, h * 0.23f) to w * 0.025f,
        Offset(w * 0.46f, h * 0.36f) to w * 0.030f,
        Offset(w * 0.22f, h * 0.40f) to w * 0.022f
    ).forEach { (pos, r) ->
        drawCircle(color = SpecularWhite, radius = r, center = pos)
    }
    listOf(
        Offset(w * 0.56f, h * 0.34f),
        Offset(w * 0.39f, h * 0.46f),
        Offset(w * 0.67f, h * 0.46f),
        Offset(w * 0.51f, h * 0.49f)
    ).forEach { pos ->
        drawCircle(color = Color(0x55184D10), radius = w * 0.018f, center = pos)
    }
}

private fun DrawScope.drawCorn() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    rotate(-18f, pivot = Offset(w * 0.50f, h * 0.52f)) {
        // Złota kolba kukurydzy
        val cob = Path().apply {
            moveTo(w * 0.36f, h * 0.72f)
            cubicTo(w * 0.31f, h * 0.46f, w * 0.34f, h * 0.14f, w * 0.50f, h * 0.13f)
            cubicTo(w * 0.66f, h * 0.14f, w * 0.69f, h * 0.46f, w * 0.64f, h * 0.72f)
            quadraticTo(w * 0.50f, h * 0.78f, w * 0.36f, h * 0.72f)
            close()
        }
        drawPath(
            cob,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFD426), Color(0xFFF59E0B), Color(0xFFD97706)),
                startX = w * 0.32f,
                endX = w * 0.68f
            )
        )

        // Siatka ziarenek kukurydzy (rzędy okrągłych ziaren z połyskiem)
        val rows = listOf(0.24f, 0.33f, 0.42f, 0.51f, 0.60f)
        rows.forEachIndexed { rowIdx, ry ->
            val halfSpan = if (rowIdx == 0) 0.09f else if (rowIdx == 1) 0.115f else 0.125f
            val cols = 4
            for (c in 0 until cols) {
                val t = c / (cols - 1f)
                val kx = w * (0.50f - halfSpan + t * halfSpan * 2f)
                val ky = h * ry
                drawOval(
                    color = Color(0x66C26200),
                    topLeft = Offset(kx - w * 0.032f, ky - h * 0.028f),
                    size = Size(w * 0.064f, h * 0.056f),
                    style = Stroke(sw * 0.42f)
                )
                drawCircle(
                    color = Color(0x88FFFDE7),
                    radius = w * 0.014f,
                    center = Offset(kx - w * 0.01f, ky - h * 0.01f)
                )
            }
        }

        // Błyszczący refleks na lewej krawędzi kolby
        drawLine(
            color = SpecularWhite,
            start = Offset(w * 0.40f, h * 0.24f),
            end = Offset(w * 0.39f, h * 0.54f),
            strokeWidth = sw * 1.15f,
            cap = StrokeCap.Round
        )
        drawPath(cob, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

        // Rozchylone zielone liście (łuski kukurydzy)
        val leftHusk = Path().apply {
            moveTo(w * 0.49f, h * 0.87f)
            cubicTo(w * 0.28f, h * 0.82f, w * 0.15f, h * 0.58f, w * 0.18f, h * 0.36f)
            cubicTo(w * 0.29f, h * 0.46f, w * 0.38f, h * 0.60f, w * 0.49f, h * 0.72f)
            close()
        }
        val rightHusk = Path().apply {
            moveTo(w * 0.51f, h * 0.87f)
            cubicTo(w * 0.72f, h * 0.82f, w * 0.85f, h * 0.58f, w * 0.82f, h * 0.36f)
            cubicTo(w * 0.71f, h * 0.46f, w * 0.62f, h * 0.60f, w * 0.51f, h * 0.72f)
            close()
        }
        val frontHusk = Path().apply {
            moveTo(w * 0.50f, h * 0.89f)
            cubicTo(w * 0.36f, h * 0.85f, w * 0.32f, h * 0.70f, w * 0.37f, h * 0.58f)
            quadraticTo(w * 0.50f, h * 0.68f, w * 0.63f, h * 0.58f)
            cubicTo(w * 0.68f, h * 0.70f, w * 0.64f, h * 0.85f, w * 0.50f, h * 0.89f)
            close()
        }

        drawPath(leftHusk, brush = Brush.verticalGradient(listOf(Color(0xFF9BE647), Color(0xFF399E2C))))
        drawPath(rightHusk, brush = Brush.verticalGradient(listOf(Color(0xFF8BE042), Color(0xFF2D8524))))
        drawPath(leftHusk, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))
        drawPath(rightHusk, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

        drawPath(frontHusk, brush = Brush.verticalGradient(listOf(Color(0xFFB3F056), Color(0xFF47B32B), Color(0xFF256E1A))))
        drawPath(frontHusk, color = OutlineColor, style = Stroke(sw * 0.95f, join = StrokeJoin.Round))
        drawCircle(color = SoftSpecular, radius = w * 0.022f, center = Offset(w * 0.25f, h * 0.52f))
    }
}

private fun DrawScope.drawPumpkin() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Zakręcony wąs i zielony listek przy ogonku
    val tendril = Path().apply {
        moveTo(w * 0.54f, h * 0.26f)
        cubicTo(w * 0.65f, h * 0.16f, w * 0.76f, h * 0.22f, w * 0.70f, h * 0.28f)
        cubicTo(w * 0.66f, h * 0.31f, w * 0.63f, h * 0.26f, w * 0.68f, h * 0.23f)
    }
    drawPath(tendril, color = Color(0xFF3FA32B), style = Stroke(sw * 0.85f, cap = StrokeCap.Round))

    val leaf = Path().apply {
        moveTo(w * 0.46f, h * 0.28f)
        cubicTo(w * 0.30f, h * 0.18f, w * 0.22f, h * 0.26f, w * 0.30f, h * 0.34f)
        quadraticTo(w * 0.39f, h * 0.33f, w * 0.46f, h * 0.28f)
        close()
    }
    drawPath(leaf, brush = Brush.verticalGradient(listOf(Color(0xFF8BE04E), Color(0xFF2E8B28))))
    drawPath(leaf, color = OutlineColor, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))

    // Drewniany zakrzywiony ogonek dyni
    val stem = Path().apply {
        moveTo(w * 0.45f, h * 0.32f)
        cubicTo(w * 0.44f, h * 0.16f, w * 0.52f, h * 0.11f, w * 0.61f, h * 0.15f)
        lineTo(w * 0.57f, h * 0.21f)
        quadraticTo(w * 0.53f, h * 0.21f, w * 0.55f, h * 0.32f)
        close()
    }
    drawPath(stem, brush = Brush.verticalGradient(listOf(Color(0xFF9C7250), Color(0xFF5D3A22))))
    drawPath(stem, color = OutlineColor, style = Stroke(sw * 0.85f, join = StrokeJoin.Round))

    // Zewnętrzne segmenty dyni (lewy i prawy)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFB74D), Color(0xFFF57C00), Color(0xFFBF360C)),
            center = Offset(w * 0.24f, h * 0.46f),
            radius = w * 0.38f
        ),
        topLeft = Offset(w * 0.10f, h * 0.30f),
        size = Size(w * 0.42f, h * 0.55f)
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFA726), Color(0xFFE65100), Color(0xFFA82C06)),
            center = Offset(w * 0.70f, h * 0.46f),
            radius = w * 0.38f
        ),
        topLeft = Offset(w * 0.48f, h * 0.30f),
        size = Size(w * 0.42f, h * 0.55f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.10f, h * 0.30f), size = Size(w * 0.42f, h * 0.55f), style = Stroke(sw * 0.9f))
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.48f, h * 0.30f), size = Size(w * 0.42f, h * 0.55f), style = Stroke(sw * 0.9f))

    // Środkowy żebrowany segment 3D
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE082), Color(0xFFFF9800), Color(0xFFE65100)),
            center = Offset(w * 0.44f, h * 0.42f),
            radius = w * 0.42f
        ),
        topLeft = Offset(w * 0.30f, h * 0.28f),
        size = Size(w * 0.40f, h * 0.59f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.30f, h * 0.28f), size = Size(w * 0.40f, h * 0.59f), style = Stroke(sw))

    // Błyszczące refleksy na ramionach dyni
    rotate(-14f, pivot = Offset(w * 0.41f, h * 0.43f)) {
        drawOval(color = SpecularWhite, topLeft = Offset(w * 0.36f, h * 0.34f), size = Size(w * 0.10f, h * 0.17f))
    }
    rotate(-20f, pivot = Offset(w * 0.20f, h * 0.44f)) {
        drawOval(color = SoftSpecular, topLeft = Offset(w * 0.16f, h * 0.37f), size = Size(w * 0.08f, h * 0.13f))
    }
    drawCircle(color = SpecularWhite, radius = w * 0.022f, center = Offset(w * 0.40f, h * 0.57f))
}

private fun DrawScope.drawVegBasket() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Ciepła złota aura / poświata za koszem plonów
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88FFE066), Color(0x33FFA726), Color.Transparent),
            center = Offset(w * 0.50f, h * 0.48f),
            radius = w * 0.49f
        ),
        radius = w * 0.49f,
        center = Offset(w * 0.50f, h * 0.48f)
    )

    // Pałąk plecionego kosza
    drawArc(
        color = OutlineColor,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.21f, h * 0.10f),
        size = Size(w * 0.58f, h * 0.50f),
        style = Stroke(width = sw * 2.8f, cap = StrokeCap.Round)
    )
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFF6C374), Color(0xFFB56B27))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.21f, h * 0.10f),
        size = Size(w * 0.58f, h * 0.50f),
        style = Stroke(width = sw * 1.9f, cap = StrokeCap.Round)
    )

    // Przepełniony kosz świeżych warzyw!
    // 1. Zielona sałata z lewej
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFB3F056), Color(0xFF43A047)), center = Offset(w * 0.30f, h * 0.36f), radius = w * 0.18f),
        radius = w * 0.15f,
        center = Offset(w * 0.32f, h * 0.39f)
    )
    drawCircle(OutlineColor, w * 0.15f, Offset(w * 0.32f, h * 0.39f), style = Stroke(sw * 0.8f))

    // 2. Marchewka z natką wystająca w prawo-górę
    rotate(32f, pivot = Offset(w * 0.64f, h * 0.36f)) {
        drawOval(Color(0xFF56B830), Offset(w * 0.59f, h * 0.15f), Size(w * 0.10f, h * 0.14f))
        drawOval(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFB74D), Color(0xFFE65100))),
            topLeft = Offset(w * 0.56f, h * 0.25f),
            size = Size(w * 0.16f, h * 0.28f)
        )
        drawOval(OutlineColor, Offset(w * 0.56f, h * 0.25f), Size(w * 0.16f, h * 0.28f), style = Stroke(sw * 0.75f))
    }

    // 3. Żółta papryka na środku
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFF59E0B)), center = Offset(w * 0.48f, h * 0.38f), radius = w * 0.16f),
        radius = w * 0.14f,
        center = Offset(w * 0.50f, h * 0.42f)
    )
    drawCircle(OutlineColor, w * 0.14f, Offset(w * 0.50f, h * 0.42f), style = Stroke(sw * 0.8f))

    // 4. Błyszczący czerwony pomidor po lewej z przodu
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFF9E7D), Color(0xFFE53935), Color(0xFFB71C1C)), center = Offset(w * 0.33f, h * 0.44f), radius = w * 0.14f),
        radius = w * 0.12f,
        center = Offset(w * 0.36f, h * 0.47f)
    )
    drawCircle(OutlineColor, w * 0.12f, Offset(w * 0.36f, h * 0.47f), style = Stroke(sw * 0.8f))
    drawCircle(SpecularWhite, w * 0.025f, Offset(w * 0.32f, h * 0.43f))

    // 5. Fioletowy bakłażan po prawej z przodu
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFD46BF0), Color(0xFF6A1B9A)), center = Offset(w * 0.65f, h * 0.44f), radius = w * 0.14f),
        radius = w * 0.115f,
        center = Offset(w * 0.67f, h * 0.47f)
    )
    drawCircle(OutlineColor, w * 0.115f, Offset(w * 0.67f, h * 0.47f), style = Stroke(sw * 0.8f))
    drawCircle(SpecularWhite, w * 0.022f, Offset(w * 0.64f, h * 0.43f))

    // Pleciony złoto-brązowy kosz
    val basket = Path().apply {
        moveTo(w * 0.14f, h * 0.49f)
        lineTo(w * 0.86f, h * 0.49f)
        lineTo(w * 0.77f, h * 0.84f)
        cubicTo(w * 0.62f, h * 0.89f, w * 0.38f, h * 0.89f, w * 0.23f, h * 0.84f)
        close()
    }
    drawPath(
        basket,
        brush = Brush.verticalGradient(listOf(Color(0xFFF3B76B), Color(0xFFD28334), Color(0xFF945019)))
    )
    // Splot wikliny (poziome i ukośne linie z rozjaśnieniem)
    drawLine(Color(0xFF753D12), Offset(w * 0.19f, h * 0.61f), Offset(w * 0.81f, h * 0.61f), sw * 0.85f)
    drawLine(Color(0xFF753D12), Offset(w * 0.22f, h * 0.73f), Offset(w * 0.78f, h * 0.73f), sw * 0.85f)
    drawLine(Color(0x66FFE2A8), Offset(w * 0.20f, h * 0.635f), Offset(w * 0.80f, h * 0.635f), sw * 0.5f)
    drawLine(Color(0xFF753D12), Offset(w * 0.35f, h * 0.51f), Offset(w * 0.38f, h * 0.85f), sw * 0.75f)
    drawLine(Color(0xFF753D12), Offset(w * 0.50f, h * 0.51f), Offset(w * 0.50f, h * 0.86f), sw * 0.75f)
    drawLine(Color(0xFF753D12), Offset(w * 0.65f, h * 0.51f), Offset(w * 0.62f, h * 0.85f), sw * 0.75f)
    drawPath(basket, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Gruba pleciona obręcz kosza z połyskiem
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD691), Color(0xFFD98B38), Color(0xFFA35B1C))),
        topLeft = Offset(w * 0.10f, h * 0.45f),
        size = Size(w * 0.80f, h * 0.105f),
        cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
    )
    drawLine(
        color = SpecularWhite,
        start = Offset(w * 0.17f, h * 0.482f),
        end = Offset(w * 0.46f, h * 0.482f),
        strokeWidth = sw * 0.65f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.10f, h * 0.45f),
        size = Size(w * 0.80f, h * 0.105f),
        cornerRadius = CornerRadius(w * 0.055f, w * 0.055f),
        style = Stroke(sw * 0.9f)
    )

    // Złote iskierki premium
    drawStar(Offset(w * 0.17f, h * 0.24f), w * 0.055f, w * 0.022f, Color(0xFFFFF59D), Color(0xFFD97706), sw * 0.4f)
    drawStar(Offset(w * 0.84f, h * 0.26f), w * 0.048f, w * 0.020f, Color(0xFFFFF59D), Color(0xFFD97706), sw * 0.4f)
}

private fun DrawScope.drawCucumber() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    rotate(-26f, pivot = Offset(w * 0.50f, h * 0.50f)) {
        // Krótki ogonek na górnym końcu
        val stem = Path().apply {
            moveTo(w * 0.48f, h * 0.17f)
            cubicTo(w * 0.47f, h * 0.10f, w * 0.53f, h * 0.08f, w * 0.56f, h * 0.12f)
            lineTo(w * 0.54f, h * 0.18f)
            close()
        }
        drawPath(stem, brush = Brush.verticalGradient(listOf(Color(0xFF8C7A3B), Color(0xFF4F6B22))))
        drawPath(stem, color = OutlineColor, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))

        // Lekko wygięty, soczysty korpus ogórka
        val body = Path().apply {
            moveTo(w * 0.42f, h * 0.19f)
            cubicTo(w * 0.44f, h * 0.12f, w * 0.58f, h * 0.13f, w * 0.60f, h * 0.21f)
            cubicTo(w * 0.69f, h * 0.42f, w * 0.67f, h * 0.68f, w * 0.55f, h * 0.84f)
            cubicTo(w * 0.50f, h * 0.90f, w * 0.37f, h * 0.87f, w * 0.36f, h * 0.79f)
            cubicTo(w * 0.40f, h * 0.60f, w * 0.37f, h * 0.36f, w * 0.42f, h * 0.19f)
            close()
        }

        drawPath(
            path = body,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFB5F252), Color(0xFF4EBA2F), Color(0xFF21731C), Color(0xFF144A12)),
                start = Offset(w * 0.34f, h * 0.28f),
                end = Offset(w * 0.68f, h * 0.74f)
            )
        )

        clipPath(body) {
            // Jasna żółto-zielona końcówka kwiatowa u dołu
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE7F88D), Color(0x99B9EE5A), Color.Transparent),
                    center = Offset(w * 0.45f, h * 0.84f),
                    radius = w * 0.17f
                ),
                radius = w * 0.17f,
                center = Offset(w * 0.45f, h * 0.84f)
            )

            // Subtelne ciemnozielone bruzdy wzdłuż skórki
            val ridge1 = Path().apply {
                moveTo(w * 0.49f, h * 0.20f)
                cubicTo(w * 0.52f, h * 0.42f, w * 0.51f, h * 0.63f, w * 0.44f, h * 0.79f)
            }
            val ridge2 = Path().apply {
                moveTo(w * 0.56f, h * 0.23f)
                cubicTo(w * 0.61f, h * 0.44f, w * 0.59f, h * 0.64f, w * 0.52f, h * 0.80f)
            }
            drawPath(ridge1, color = Color(0x4D134B12), style = Stroke(sw * 0.75f, cap = StrokeCap.Round))
            drawPath(ridge2, color = Color(0x55134B12), style = Stroke(sw * 0.75f, cap = StrokeCap.Round))

            // Drobne wypukłości/brodawki na skórce ogórka
            val bumps = listOf(
                Offset(w * 0.44f, h * 0.30f),
                Offset(w * 0.55f, h * 0.36f),
                Offset(w * 0.45f, h * 0.47f),
                Offset(w * 0.59f, h * 0.52f),
                Offset(w * 0.44f, h * 0.63f),
                Offset(w * 0.55f, h * 0.69f),
                Offset(w * 0.49f, h * 0.75f)
            )
            bumps.forEach { pos ->
                drawCircle(color = Color(0x88144D12), radius = w * 0.022f, center = pos)
                drawCircle(
                    color = Color(0xAACEF77A),
                    radius = w * 0.011f,
                    center = Offset(pos.x - w * 0.007f, pos.y - h * 0.007f)
                )
            }
        }

        // Miękki refleks odbity od prawej krawędzi
        drawArc(
            color = Color(0x55A7F052),
            startAngle = -20f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(w * 0.38f, h * 0.32f),
            size = Size(w * 0.24f, h * 0.44f),
            style = Stroke(sw * 0.75f, cap = StrokeCap.Round)
        )

        drawPath(body, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

        // Błyszczący biały refleks specular
        val highlight = Path().apply {
            moveTo(w * 0.44f, h * 0.24f)
            cubicTo(w * 0.42f, h * 0.39f, w * 0.42f, h * 0.53f, w * 0.41f, h * 0.64f)
        }
        drawPath(highlight, color = SpecularWhite, style = Stroke(sw * 1.25f, cap = StrokeCap.Round))
        drawCircle(color = SpecularWhite, radius = w * 0.021f, center = Offset(w * 0.41f, h * 0.72f))
    }
}

private fun DrawScope.drawWatermelon() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Zakręcony zielony wąs i listek na górze arbuza
    val tendril = Path().apply {
        moveTo(w * 0.52f, h * 0.24f)
        cubicTo(w * 0.56f, h * 0.11f, w * 0.74f, h * 0.11f, w * 0.71f, h * 0.21f)
        cubicTo(w * 0.69f, h * 0.27f, w * 0.61f, h * 0.23f, w * 0.65f, h * 0.18f)
    }
    drawPath(tendril, color = OutlineColor, style = Stroke(sw * 1.45f, cap = StrokeCap.Round))
    drawPath(tendril, color = Color(0xFF56BD2F), style = Stroke(sw * 0.75f, cap = StrokeCap.Round))

    val leaf = Path().apply {
        moveTo(w * 0.48f, h * 0.25f)
        cubicTo(w * 0.34f, h * 0.13f, w * 0.25f, h * 0.21f, w * 0.32f, h * 0.28f)
        quadraticTo(w * 0.41f, h * 0.28f, w * 0.48f, h * 0.25f)
        close()
    }
    drawPath(leaf, brush = Brush.verticalGradient(listOf(Color(0xFF9BE647), Color(0xFF2E8B28))))
    drawPath(leaf, color = OutlineColor, style = Stroke(sw * 0.75f, join = StrokeJoin.Round))

    // Krótki ogonek u szczytu
    val stem = Path().apply {
        moveTo(w * 0.47f, h * 0.26f)
        quadraticTo(w * 0.48f, h * 0.16f, w * 0.53f, h * 0.16f)
        lineTo(w * 0.54f, h * 0.26f)
        close()
    }
    drawPath(stem, brush = Brush.verticalGradient(listOf(Color(0xFF7ED945), Color(0xFF2E7D32))))
    drawPath(stem, color = OutlineColor, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))

    // Pękaty okrągły arbuz
    val bodyRect = Rect(w * 0.13f, h * 0.24f, w * 0.87f, h * 0.88f)
    val body = Path().apply { addOval(bodyRect) }

    drawPath(
        path = body,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFA8F04D), Color(0xFF58C230), Color(0xFF2C801F)),
            center = Offset(w * 0.38f, h * 0.40f),
            radius = w * 0.55f
        )
    )

    clipPath(body) {
        val stripeColor = Color(0xFF174F15)

        // Zakrzywione ciemnozielone pasy od szypułki do spodu
        val centerStripe = Path().apply {
            moveTo(w * 0.47f, h * 0.23f)
            cubicTo(w * 0.45f, h * 0.45f, w * 0.45f, h * 0.67f, w * 0.48f, h * 0.89f)
            lineTo(w * 0.53f, h * 0.89f)
            cubicTo(w * 0.56f, h * 0.67f, w * 0.56f, h * 0.45f, w * 0.53f, h * 0.23f)
            close()
        }
        val leftMidStripe = Path().apply {
            moveTo(w * 0.40f, h * 0.24f)
            cubicTo(w * 0.27f, h * 0.44f, w * 0.27f, h * 0.68f, w * 0.41f, h * 0.88f)
            lineTo(w * 0.44f, h * 0.88f)
            cubicTo(w * 0.35f, h * 0.68f, w * 0.35f, h * 0.44f, w * 0.43f, h * 0.24f)
            close()
        }
        val rightMidStripe = Path().apply {
            moveTo(w * 0.57f, h * 0.24f)
            cubicTo(w * 0.65f, h * 0.44f, w * 0.65f, h * 0.68f, w * 0.56f, h * 0.88f)
            lineTo(w * 0.59f, h * 0.88f)
            cubicTo(w * 0.73f, h * 0.68f, w * 0.73f, h * 0.44f, w * 0.60f, h * 0.24f)
            close()
        }
        val farLeftStripe = Path().apply {
            moveTo(w * 0.31f, h * 0.25f)
            cubicTo(w * 0.14f, h * 0.45f, w * 0.14f, h * 0.68f, w * 0.32f, h * 0.87f)
            lineTo(w * 0.36f, h * 0.87f)
            cubicTo(w * 0.21f, h * 0.68f, w * 0.21f, h * 0.45f, w * 0.34f, h * 0.25f)
            close()
        }
        val farRightStripe = Path().apply {
            moveTo(w * 0.66f, h * 0.25f)
            cubicTo(w * 0.79f, h * 0.45f, w * 0.79f, h * 0.68f, w * 0.64f, h * 0.87f)
            lineTo(w * 0.68f, h * 0.87f)
            cubicTo(w * 0.86f, h * 0.68f, w * 0.86f, h * 0.45f, w * 0.69f, h * 0.25f)
            close()
        }

        listOf(centerStripe, leftMidStripe, rightMidStripe, farLeftStripe, farRightStripe).forEach {
            drawPath(it, color = stripeColor)
        }

        // Objętościowe cieniowanie 3D na całej kuli (rozjaśnienie u góry po lewej + głęboki cień u dołu)
        drawPath(
            path = body,
            brush = Brush.radialGradient(
                colors = listOf(Color(0x4DFFFFFF), Color.Transparent, Color(0x660B2909)),
                center = Offset(w * 0.36f, h * 0.38f),
                radius = w * 0.56f
            )
        )
    }

    // Miękki refleks od spodu
    drawArc(
        color = Color(0x55B8F568),
        startAngle = 22f,
        sweepAngle = 92f,
        useCenter = false,
        topLeft = Offset(w * 0.18f, h * 0.30f),
        size = Size(w * 0.64f, h * 0.53f),
        style = Stroke(sw * 0.9f, cap = StrokeCap.Round)
    )

    drawPath(body, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Wyrazisty połysk specular
    rotate(-26f, pivot = Offset(w * 0.31f, h * 0.41f)) {
        drawOval(
            color = SpecularWhite,
            topLeft = Offset(w * 0.23f, h * 0.36f),
            size = Size(w * 0.16f, h * 0.095f)
        )
    }
    drawCircle(color = SpecularWhite, radius = w * 0.025f, center = Offset(w * 0.23f, h * 0.53f))
}

// ============================================================================
// SPECJALNE PRZEDMIOTY
// ============================================================================

private fun DrawScope.drawSpecialWild() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Złota poświata za kartą WILD
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x77FFE066), Color(0x33EC4899), Color.Transparent),
            center = Offset(w * 0.50f, h * 0.50f),
            radius = w * 0.48f
        ),
        radius = w * 0.48f,
        center = Offset(w * 0.50f, h * 0.50f)
    )

    rotate(-6f, pivot = Offset(w * 0.50f, h * 0.50f)) {
        val cardLeft = w * 0.18f
        val cardTop = h * 0.11f
        val cardW = w * 0.64f
        val cardH = h * 0.78f
        val cardRadius = CornerRadius(w * 0.11f, w * 0.11f)

        val cardPath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = cardLeft,
                    top = cardTop,
                    right = cardLeft + cardW,
                    bottom = cardTop + cardH,
                    cornerRadius = cardRadius
                )
            )
        }

        // Tęczowo-magentowo-cyjanowy front karty
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF00E5FF),
                    Color(0xFF7C3AED),
                    Color(0xFFEC4899),
                    Color(0xFFFF4081)
                ),
                start = Offset(cardLeft, cardTop),
                end = Offset(cardLeft + cardW, cardTop + cardH)
            ),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = cardRadius
        )

        // Błyszczący ukośny refleks na powierzchni karty
        clipPath(cardPath) {
            val gloss = Path().apply {
                moveTo(cardLeft - w * 0.05f, cardTop + cardH * 0.34f)
                lineTo(cardLeft + cardW * 0.68f, cardTop - h * 0.04f)
                lineTo(cardLeft + cardW * 0.96f, cardTop + cardH * 0.14f)
                lineTo(cardLeft + cardW * 0.08f, cardTop + cardH * 0.62f)
                close()
            }
            drawPath(gloss, color = Color(0x36FFFFFF))
        }

        // Jasna złota ramka wewnętrzna
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFFF8F00)),
                start = Offset(cardLeft, cardTop),
                end = Offset(cardLeft + cardW, cardTop + cardH)
            ),
            topLeft = Offset(w * 0.225f, h * 0.155f),
            size = Size(w * 0.55f, h * 0.69f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(sw * 1.15f)
        )

        // Gruba konturowa obwódka karty (#4A2511)
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = cardRadius,
            style = Stroke(sw * 1.15f)
        )

        // Złota poświata pod centralną 4-ramienną gwiazdą
        val starCenter = Offset(w * 0.50f, h * 0.50f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xCCFFF59D), Color(0x44FFCA28), Color.Transparent),
                center = starCenter,
                radius = w * 0.27f
            ),
            radius = w * 0.27f,
            center = starCenter
        )

        // Wyrazista złota 4-ramienna gwiazda w środku (czytelna nawet na małych kafelkach)
        drawFourPointStar(
            center = starCenter,
            outerRadius = w * 0.22f,
            innerRadius = w * 0.085f,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFFD54F), Color(0xFFFF8F00))),
            strokeColor = OutlineColor,
            strokeWidth = sw * 0.85f
        )
        drawFourPointStar(
            center = starCenter,
            outerRadius = w * 0.095f,
            innerRadius = w * 0.036f,
            fillColor = Color(0xEEFFFFFF)
        )

        // Małe białe iskierki w narożnikach karty
        drawFourPointStar(
            center = Offset(w * 0.305f, h * 0.245f),
            outerRadius = w * 0.055f,
            innerRadius = w * 0.020f,
            fillColor = Color.White
        )
        drawFourPointStar(
            center = Offset(w * 0.695f, h * 0.755f),
            outerRadius = w * 0.055f,
            innerRadius = w * 0.020f,
            fillColor = Color.White
        )
        drawCircle(color = Color(0xDDFFFFFF), radius = w * 0.020f, center = Offset(w * 0.68f, h * 0.24f))
    }
}

// ============================================================================
// 2. ŚWIĄTECZNA PRACOWNIA
// ============================================================================

private fun DrawScope.drawGingerbread() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    val cookieBrush = Brush.radialGradient(
        colors = listOf(Color(0xFFD68D49), Color(0xFFB06325)),
        center = Offset(w * 0.46f, h * 0.42f),
        radius = w * 0.5f
    )
    // Ramiona
    drawRoundRect(
        brush = cookieBrush,
        topLeft = Offset(w * 0.15f, h * 0.42f),
        size = Size(w * 0.70f, h * 0.17f),
        cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.15f, h * 0.42f),
        size = Size(w * 0.70f, h * 0.17f),
        cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        style = Stroke(sw)
    )
    // Nogi
    rotate(-18f, pivot = Offset(w * 0.42f, h * 0.62f)) {
        drawRoundRect(
            brush = cookieBrush,
            topLeft = Offset(w * 0.31f, h * 0.56f),
            size = Size(w * 0.18f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(w * 0.31f, h * 0.56f),
            size = Size(w * 0.18f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = Stroke(sw)
        )
    }
    rotate(18f, pivot = Offset(w * 0.58f, h * 0.62f)) {
        drawRoundRect(
            brush = cookieBrush,
            topLeft = Offset(w * 0.51f, h * 0.56f),
            size = Size(w * 0.18f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(w * 0.51f, h * 0.56f),
            size = Size(w * 0.18f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = Stroke(sw)
        )
    }
    // Tułów
    drawRoundRect(
        brush = cookieBrush,
        topLeft = Offset(w * 0.36f, h * 0.40f),
        size = Size(w * 0.28f, h * 0.28f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    // Głowa
    drawCircle(brush = cookieBrush, radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.28f))
    drawCircle(color = OutlineColor, radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.28f), style = Stroke(sw))

    // Biały lukier na rączkach i nóżkach
    drawLine(Color.White, Offset(w * 0.23f, h * 0.45f), Offset(w * 0.23f, h * 0.56f), sw * 1.1f, StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.77f, h * 0.45f), Offset(w * 0.77f, h * 0.56f), sw * 1.1f, StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.31f, h * 0.77f), Offset(w * 0.41f, h * 0.79f), sw * 1.1f, StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.59f, h * 0.79f), Offset(w * 0.69f, h * 0.77f), sw * 1.1f, StrokeCap.Round)

    // Oczy i uśmiech z lukru
    drawCircle(Color.White, radius = w * 0.028f, center = Offset(w * 0.43f, h * 0.25f))
    drawCircle(Color.White, radius = w * 0.028f, center = Offset(w * 0.57f, h * 0.25f))
    drawArc(
        color = Color(0xFFFFCDD2),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(w * 0.42f, h * 0.28f),
        size = Size(w * 0.16f, h * 0.09f),
        style = Stroke(sw * 0.9f, cap = StrokeCap.Round)
    )
    // Kolorowe guziczki cukrowe
    drawCircle(Color(0xFFE53935), radius = w * 0.036f, center = Offset(w * 0.50f, h * 0.49f))
    drawCircle(Color(0xFF43A047), radius = w * 0.036f, center = Offset(w * 0.50f, h * 0.60f))
}

private fun DrawScope.drawBauble() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Kółeczko do zawieszenia
    drawCircle(
        color = Color(0xFFFFD54F),
        radius = w * 0.06f,
        center = Offset(w * 0.50f, h * 0.16f),
        style = Stroke(sw * 0.9f)
    )
    // Złota czapeczka
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFFFB300), Color(0xFFFFE082), Color(0xFFFF8F00))),
        topLeft = Offset(w * 0.41f, h * 0.20f),
        size = Size(w * 0.18f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.41f, h * 0.20f),
        size = Size(w * 0.18f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
        style = Stroke(sw * 0.8f)
    )

    // Szklana kula bombki
    val center = Offset(w * 0.50f, h * 0.56f)
    val radius = w * 0.30f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF8A80), Color(0xFFD32F2F), Color(0xFF8E0000)),
            center = Offset(w * 0.38f, h * 0.44f),
            radius = w * 0.42f
        ),
        radius = radius,
        center = center
    )

    // Złoty pas zygzakowy
    val zigzag = Path().apply {
        moveTo(w * 0.21f, h * 0.56f)
        lineTo(w * 0.35f, h * 0.49f)
        lineTo(w * 0.50f, h * 0.58f)
        lineTo(w * 0.65f, h * 0.49f)
        lineTo(w * 0.79f, h * 0.56f)
    }
    drawPath(zigzag, color = Color(0xFFFFD54F), style = Stroke(sw * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(color = OutlineColor, radius = radius, center = center, style = Stroke(sw))

    // Połysk
    drawOval(
        color = SpecularWhite,
        topLeft = Offset(w * 0.31f, h * 0.36f),
        size = Size(w * 0.12f, h * 0.14f)
    )
}

private fun DrawScope.drawBell() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Serce dzwonka
    drawCircle(
        color = Color(0xFFB7791F),
        radius = w * 0.07f,
        center = Offset(w * 0.50f, h * 0.79f)
    )
    drawCircle(color = OutlineColor, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.79f), style = Stroke(sw * 0.8f))

    // Czasza dzwonka
    val bellPath = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.68f, h * 0.22f, w * 0.71f, h * 0.54f, w * 0.81f, h * 0.73f)
        quadraticTo(w * 0.50f, h * 0.81f, w * 0.19f, h * 0.73f)
        cubicTo(w * 0.29f, h * 0.54f, w * 0.32f, h * 0.22f, w * 0.50f, h * 0.22f)
        close()
    }
    drawPath(
        bellPath,
        brush = Brush.horizontalGradient(
            listOf(Color(0xFFFFB300), Color(0xFFFFF176), Color(0xFFFFB300), Color(0xFFEF6C00))
        )
    )
    drawPath(bellPath, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Czerwona kokardka u góry
    drawOval(color = Color(0xFFD32F2F), topLeft = Offset(w * 0.28f, h * 0.13f), size = Size(w * 0.20f, h * 0.13f))
    drawOval(color = Color(0xFFD32F2F), topLeft = Offset(w * 0.52f, h * 0.13f), size = Size(w * 0.20f, h * 0.13f))
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.28f, h * 0.13f), size = Size(w * 0.20f, h * 0.13f), style = Stroke(sw * 0.7f))
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.52f, h * 0.13f), size = Size(w * 0.20f, h * 0.13f), style = Stroke(sw * 0.7f))
    drawCircle(color = Color(0xFFB71C1C), radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.20f))
}

private fun DrawScope.drawGift() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Pudełko prezentowe
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF26A69A), Color(0xFF00796B))),
        topLeft = Offset(w * 0.19f, h * 0.38f),
        size = Size(w * 0.62f, h * 0.45f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    // Złota wstążka pionowa
    drawRect(
        color = Color(0xFFFFCA28),
        topLeft = Offset(w * 0.44f, h * 0.38f),
        size = Size(w * 0.12f, h * 0.45f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.19f, h * 0.38f),
        size = Size(w * 0.62f, h * 0.45f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        style = Stroke(sw)
    )

    // Wieczko
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF4DB6AC), Color(0xFF00897B))),
        topLeft = Offset(w * 0.15f, h * 0.28f),
        size = Size(w * 0.70f, h * 0.14f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRect(
        color = Color(0xFFFFD54F),
        topLeft = Offset(w * 0.44f, h * 0.28f),
        size = Size(w * 0.12f, h * 0.14f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.15f, h * 0.28f),
        size = Size(w * 0.70f, h * 0.14f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = Stroke(sw)
    )

    // Duża kokarda
    drawOval(color = Color(0xFFFFCA28), topLeft = Offset(w * 0.26f, h * 0.13f), size = Size(w * 0.23f, h * 0.16f))
    drawOval(color = Color(0xFFFFCA28), topLeft = Offset(w * 0.51f, h * 0.13f), size = Size(w * 0.23f, h * 0.16f))
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.26f, h * 0.13f), size = Size(w * 0.23f, h * 0.16f), style = Stroke(sw * 0.8f))
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.51f, h * 0.13f), size = Size(w * 0.23f, h * 0.16f), style = Stroke(sw * 0.8f))
    drawCircle(color = Color(0xFFFFA000), radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.25f))
}

private fun DrawScope.drawSmallTree() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Doniczka
    val pot = Path().apply {
        moveTo(w * 0.37f, h * 0.72f)
        lineTo(w * 0.63f, h * 0.72f)
        lineTo(w * 0.59f, h * 0.86f)
        lineTo(w * 0.41f, h * 0.86f)
        close()
    }
    drawPath(pot, color = Color(0xFFC62828))
    drawPath(pot, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Trzy piętra gałązek choinki
    val tiers = listOf(
        Triple(0.46f, 0.74f, 0.28f),
        Triple(0.32f, 0.58f, 0.23f),
        Triple(0.20f, 0.42f, 0.17f)
    )
    tiers.forEach { (topY, bottomY, halfWidth) ->
        val tier = Path().apply {
            moveTo(w * 0.50f, h * topY)
            lineTo(w * (0.50f + halfWidth), h * bottomY)
            quadraticTo(w * 0.50f, h * (bottomY + 0.04f), w * (0.50f - halfWidth), h * bottomY)
            close()
        }
        drawPath(
            tier,
            brush = Brush.verticalGradient(listOf(Color(0xFF43A047), Color(0xFF1B5E20)))
        )
        drawPath(tier, color = Color(0xFF123D16), style = Stroke(sw * 0.85f, join = StrokeJoin.Round))
    }

    // Bombki na choince
    drawCircle(Color(0xFFFF5252), w * 0.036f, Offset(w * 0.43f, h * 0.50f))
    drawCircle(Color(0xFFFFD54F), w * 0.036f, Offset(w * 0.57f, h * 0.54f))
    drawCircle(Color(0xFF40C4FF), w * 0.036f, Offset(w * 0.46f, h * 0.66f))
    drawCircle(Color(0xFFFF5252), w * 0.036f, Offset(w * 0.58f, h * 0.67f))

    // Gwiazdka na czubku
    drawStar(Offset(w * 0.50f, h * 0.16f), w * 0.09f, w * 0.04f, Color(0xFFFFD54F), OutlineColor, sw * 0.7f)
}

private fun DrawScope.drawSleigh() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Złote płozy
    val runner = Path().apply {
        moveTo(w * 0.14f, h * 0.66f)
        cubicTo(w * 0.12f, h * 0.79f, w * 0.24f, h * 0.80f, w * 0.34f, h * 0.78f)
        lineTo(w * 0.78f, h * 0.78f)
        cubicTo(w * 0.88f, h * 0.78f, w * 0.90f, h * 0.65f, w * 0.82f, h * 0.63f)
    }
    drawPath(runner, color = Color(0xFFFFCA28), style = Stroke(sw * 1.4f, cap = StrokeCap.Round))
    drawLine(Color(0xFFFFCA28), Offset(w * 0.34f, h * 0.64f), Offset(w * 0.34f, h * 0.77f), sw * 1.1f)
    drawLine(Color(0xFFFFCA28), Offset(w * 0.66f, h * 0.64f), Offset(w * 0.66f, h * 0.77f), sw * 1.1f)

    // Czerwony korpus sań
    val body = Path().apply {
        moveTo(w * 0.18f, h * 0.32f)
        cubicTo(w * 0.24f, h * 0.32f, w * 0.30f, h * 0.44f, w * 0.40f, h * 0.46f)
        lineTo(w * 0.76f, h * 0.46f)
        cubicTo(w * 0.84f, h * 0.46f, w * 0.82f, h * 0.66f, w * 0.68f, h * 0.66f)
        lineTo(w * 0.28f, h * 0.66f)
        cubicTo(w * 0.18f, h * 0.66f, w * 0.13f, h * 0.46f, w * 0.18f, h * 0.32f)
        close()
    }
    drawPath(body, brush = Brush.verticalGradient(listOf(Color(0xFFE53935), Color(0xFF9A0007))))
    drawPath(body, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Złote wykończenie krawędzi i poduszka
    drawLine(Color(0xFFFFD54F), Offset(w * 0.24f, h * 0.56f), Offset(w * 0.74f, h * 0.56f), sw * 0.8f, StrokeCap.Round)
    drawRoundRect(
        color = Color(0xFF2E7D32),
        topLeft = Offset(w * 0.36f, h * 0.39f),
        size = Size(w * 0.32f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
}

private fun DrawScope.drawFullSantaSack() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Wystający prezent i laska cukrowa z góry worka
    drawRoundRect(
        color = Color(0xFF4CAF50),
        topLeft = Offset(w * 0.24f, h * 0.18f),
        size = Size(w * 0.20f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRect(Color(0xFFFFD54F), Offset(w * 0.32f, h * 0.18f), Size(w * 0.04f, h * 0.18f))

    // Laska cukrowa
    drawArc(
        color = Color(0xFFE53935),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.56f, h * 0.13f),
        size = Size(w * 0.14f, h * 0.14f),
        style = Stroke(sw * 1.4f, cap = StrokeCap.Round)
    )
    drawLine(Color.White, Offset(w * 0.56f, h * 0.20f), Offset(w * 0.56f, h * 0.36f), sw * 1.4f, StrokeCap.Round)

    // Pękaty worek Mikołaja
    val sack = Path().apply {
        moveTo(w * 0.32f, h * 0.32f)
        lineTo(w * 0.68f, h * 0.32f)
        cubicTo(w * 0.86f, h * 0.44f, w * 0.88f, h * 0.82f, w * 0.66f, h * 0.86f)
        lineTo(w * 0.34f, h * 0.86f)
        cubicTo(w * 0.12f, h * 0.82f, w * 0.14f, h * 0.44f, w * 0.32f, h * 0.32f)
        close()
    }
    drawPath(
        sack,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFEF5350), Color(0xFFC62828), Color(0xFF7F0000)),
            center = Offset(w * 0.42f, h * 0.52f),
            radius = w * 0.48f
        )
    )
    drawPath(sack, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Złoty sznur i dzwoneczki
    drawRoundRect(
        color = Color(0xFFFFCA28),
        topLeft = Offset(w * 0.28f, h * 0.31f),
        size = Size(w * 0.44f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.28f, h * 0.31f),
        size = Size(w * 0.44f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        style = Stroke(sw * 0.7f)
    )
    // Ozdobna złota gwiazdka na worku
    drawStar(Offset(w * 0.50f, h * 0.60f), w * 0.10f, w * 0.045f, Color(0xFFFFD54F), OutlineColor, sw * 0.6f)
}

// ============================================================================
// 3. KOCIA KAWIARNIA — wyraźnie zróżnicowane sylwetki na małym ekranie!
// ============================================================================

private fun DrawScope.drawCoffeeBean() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    rotate(-28f, pivot = Offset(w * 0.50f, h * 0.50f)) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF8D5524), Color(0xFF4E2A12)),
                center = Offset(w * 0.42f, h * 0.42f),
                radius = w * 0.42f
            ),
            topLeft = Offset(w * 0.24f, h * 0.18f),
            size = Size(w * 0.52f, h * 0.64f)
        )
        drawOval(
            color = OutlineColor,
            topLeft = Offset(w * 0.24f, h * 0.18f),
            size = Size(w * 0.52f, h * 0.64f),
            style = Stroke(sw)
        )
        // Charakterystyczna krzywa szczelina ziarenka
        val seam = Path().apply {
            moveTo(w * 0.50f, h * 0.22f)
            cubicTo(w * 0.40f, h * 0.42f, w * 0.60f, h * 0.58f, w * 0.50f, h * 0.78f)
        }
        drawPath(seam, color = Color(0xFF2B1508), style = Stroke(sw * 1.3f, cap = StrokeCap.Round))
        drawOval(Color(0x55FFE0B2), Offset(w * 0.32f, h * 0.30f), Size(w * 0.09f, h * 0.18f))
    }
}

private fun DrawScope.drawGroundCoffee() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Rączka miarki
    drawRoundRect(
        color = Color(0xFFA16B3E),
        topLeft = Offset(w * 0.60f, h * 0.62f),
        size = Size(w * 0.28f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.60f, h * 0.62f),
        size = Size(w * 0.28f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = Stroke(sw * 0.8f)
    )

    // Płaski spodek/miseczka miarki
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFD7A87E), Color(0xFF8D5524))),
        topLeft = Offset(w * 0.14f, h * 0.56f),
        size = Size(w * 0.54f, h * 0.22f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.14f, h * 0.56f), size = Size(w * 0.54f, h * 0.22f), style = Stroke(sw * 0.9f))

    // Stożkowy kopczyk zmielonej kawy
    val mound = Path().apply {
        moveTo(w * 0.18f, h * 0.63f)
        cubicTo(w * 0.26f, h * 0.30f, w * 0.56f, h * 0.30f, w * 0.64f, h * 0.63f)
        quadraticTo(w * 0.41f, h * 0.72f, w * 0.18f, h * 0.63f)
        close()
    }
    drawPath(
        mound,
        brush = Brush.verticalGradient(listOf(Color(0xFF795548), Color(0xFF3E2723)))
    )
    drawPath(mound, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Drobinki kawy
    drawCircle(Color(0xFF4E342E), w * 0.02f, Offset(w * 0.34f, h * 0.52f))
    drawCircle(Color(0xFFD7CCC8), w * 0.018f, Offset(w * 0.43f, h * 0.44f))
    drawCircle(Color(0xFF3E2723), w * 0.022f, Offset(w * 0.50f, h * 0.56f))
    drawCircle(Color(0xFF4E342E), w * 0.02f, Offset(w * 0.24f, h * 0.80f))
}

private fun DrawScope.drawEspresso() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Mały spodek
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE0D4C8))),
        topLeft = Offset(w * 0.16f, h * 0.69f),
        size = Size(w * 0.68f, h * 0.16f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.16f, h * 0.69f), size = Size(w * 0.68f, h * 0.16f), style = Stroke(sw * 0.9f))

    // Uszko małej filiżanki
    drawArc(
        color = Color(0xFFF5EFE6),
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.61f, h * 0.45f),
        size = Size(w * 0.18f, h * 0.20f),
        style = Stroke(sw * 1.5f)
    )
    drawArc(
        color = OutlineColor,
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.61f, h * 0.45f),
        size = Size(w * 0.18f, h * 0.20f),
        style = Stroke(sw * 0.7f)
    )

    // Mała pękata filiżanka espresso
    val cup = Path().apply {
        moveTo(w * 0.26f, h * 0.40f)
        lineTo(w * 0.70f, h * 0.40f)
        cubicTo(w * 0.70f, h * 0.66f, w * 0.62f, h * 0.75f, w * 0.48f, h * 0.75f)
        cubicTo(w * 0.34f, h * 0.75f, w * 0.26f, h * 0.66f, w * 0.26f, h * 0.40f)
        close()
    }
    drawPath(cup, brush = Brush.horizontalGradient(listOf(Color(0xFFFFFDF9), Color(0xFFE6DACD))))
    drawPath(cup, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Ciemna crema na wierzchu
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFFC68B59), Color(0xFF4A2511))),
        topLeft = Offset(w * 0.28f, h * 0.35f),
        size = Size(w * 0.40f, h * 0.11f)
    )

    // Dwie smugi pary
    drawSteam(Offset(w * 0.42f, h * 0.30f), w * 0.08f, sw * 0.8f)
    drawSteam(Offset(w * 0.56f, h * 0.28f), w * 0.07f, sw * 0.8f)
}

private fun DrawScope.drawCappuccino() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Spodek w kolorze ciepłego karmelu
    drawOval(
        color = Color(0xFFD7CCC8),
        topLeft = Offset(w * 0.10f, h * 0.68f),
        size = Size(w * 0.80f, h * 0.18f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.10f, h * 0.68f), size = Size(w * 0.80f, h * 0.18f), style = Stroke(sw * 0.9f))

    // Szerokie ucho kubka
    drawArc(
        color = Color(0xFFFFCCBC),
        startAngle = -85f,
        sweepAngle = 170f,
        useCenter = false,
        topLeft = Offset(w * 0.68f, h * 0.42f),
        size = Size(w * 0.20f, h * 0.22f),
        style = Stroke(sw * 1.6f)
    )

    // Szeroka filiżanka
    val cup = Path().apply {
        moveTo(w * 0.18f, h * 0.38f)
        lineTo(w * 0.76f, h * 0.38f)
        cubicTo(w * 0.76f, h * 0.68f, w * 0.64f, h * 0.74f, w * 0.47f, h * 0.74f)
        cubicTo(w * 0.30f, h * 0.74f, w * 0.18f, h * 0.68f, w * 0.18f, h * 0.38f)
        close()
    }
    drawPath(cup, brush = Brush.verticalGradient(listOf(Color(0xFFFFAB91), Color(0xFFD87A56))))
    drawPath(cup, color = OutlineColor, style = Stroke(sw))

    // Kopuła puszystej pianki mlecznej
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF5E6D3))),
        topLeft = Offset(w * 0.20f, h * 0.24f),
        size = Size(w * 0.54f, h * 0.22f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.20f, h * 0.24f), size = Size(w * 0.54f, h * 0.22f), style = Stroke(sw * 0.85f))

    // Kakaowy wzorek / posypka
    drawCircle(Color(0xFF795548), w * 0.04f, Offset(w * 0.47f, h * 0.34f))
    drawCircle(Color(0xFF795548), w * 0.025f, Offset(w * 0.37f, h * 0.33f))
    drawCircle(Color(0xFF795548), w * 0.025f, Offset(w * 0.57f, h * 0.35f))
}

private fun DrawScope.drawCatLatte() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Wysoka szklanka latte (wyraźnie wysoka sylwetka!)
    val glass = Path().apply {
        moveTo(w * 0.29f, h * 0.32f)
        lineTo(w * 0.71f, h * 0.32f)
        lineTo(w * 0.64f, h * 0.85f)
        lineTo(w * 0.36f, h * 0.85f)
        close()
    }
    drawPath(
        glass,
        brush = Brush.verticalGradient(
            0.0f to Color(0xFFFFF8EE),
            0.35f to Color(0xFFD7A87E),
            0.70f to Color(0xFF6F4E37),
            1.0f to Color(0xFFF5E6D3)
        )
    )
    drawPath(glass, color = OutlineColor, style = Stroke(sw, join = StrokeJoin.Round))

    // Puszysta pianka 3D w kształcie kociej główki z uszkami!
    val leftEar = Path().apply {
        moveTo(w * 0.33f, h * 0.28f)
        lineTo(w * 0.36f, h * 0.14f)
        lineTo(w * 0.44f, h * 0.24f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(w * 0.67f, h * 0.28f)
        lineTo(w * 0.64f, h * 0.14f)
        lineTo(w * 0.56f, h * 0.24f)
        close()
    }
    drawPath(leftEar, color = Color.White)
    drawPath(rightEar, color = Color.White)
    drawPath(leftEar, color = OutlineColor, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))
    drawPath(rightEar, color = OutlineColor, style = Stroke(sw * 0.8f, join = StrokeJoin.Round))

    drawOval(
        color = Color.White,
        topLeft = Offset(w * 0.29f, h * 0.20f),
        size = Size(w * 0.42f, h * 0.19f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.29f, h * 0.20f), size = Size(w * 0.42f, h * 0.19f), style = Stroke(sw * 0.85f))

    // Kocie oczka, nosek i wąsy z kakao
    drawCircle(Color(0xFF4E342E), w * 0.024f, Offset(w * 0.43f, h * 0.28f))
    drawCircle(Color(0xFF4E342E), w * 0.024f, Offset(w * 0.57f, h * 0.28f))
    drawCircle(Color(0xFFE57373), w * 0.02f, Offset(w * 0.50f, h * 0.31f))
    drawLine(Color(0xFF5D4037), Offset(w * 0.33f, h * 0.29f), Offset(w * 0.39f, h * 0.30f), sw * 0.6f)
    drawLine(Color(0xFF5D4037), Offset(w * 0.67f, h * 0.29f), Offset(w * 0.61f, h * 0.30f), sw * 0.6f)
}

private fun DrawScope.drawCoffeeWithDessert() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Talerzyk kawiarniany
    drawOval(
        color = Color(0xFFFFF8E1),
        topLeft = Offset(w * 0.08f, h * 0.66f),
        size = Size(w * 0.84f, h * 0.20f)
    )
    drawOval(color = OutlineColor, topLeft = Offset(w * 0.08f, h * 0.66f), size = Size(w * 0.84f, h * 0.20f), style = Stroke(sw * 0.9f))

    // Filiżanka po lewej
    val cup = Path().apply {
        moveTo(w * 0.15f, h * 0.44f)
        lineTo(w * 0.46f, h * 0.44f)
        cubicTo(w * 0.46f, h * 0.68f, w * 0.40f, h * 0.72f, w * 0.305f, h * 0.72f)
        cubicTo(w * 0.21f, h * 0.72f, w * 0.15f, h * 0.68f, w * 0.15f, h * 0.44f)
        close()
    }
    drawPath(cup, color = Color(0xFFF8BBD0))
    drawPath(cup, color = OutlineColor, style = Stroke(sw * 0.85f))
    drawOval(Color(0xFF5D4037), Offset(w * 0.17f, h * 0.41f), Size(w * 0.27f, h * 0.07f))

    // Kawałek tortu/sernika z truskawką po prawej
    val cake = Path().apply {
        moveTo(w * 0.48f, h * 0.46f)
        lineTo(w * 0.84f, h * 0.38f)
        lineTo(w * 0.84f, h * 0.71f)
        lineTo(w * 0.48f, h * 0.74f)
        close()
    }
    drawPath(cake, color = Color(0xFFFFE0B2))
    // Warstwa kremu czekoladowego w cieście
    drawLine(Color(0xFF6D4C41), Offset(w * 0.49f, h * 0.60f), Offset(w * 0.83f, h * 0.56f), sw * 1.4f)
    // Polewa różowa u góry
    val frosting = Path().apply {
        moveTo(w * 0.48f, h * 0.46f)
        lineTo(w * 0.84f, h * 0.38f)
        lineTo(w * 0.84f, h * 0.45f)
        lineTo(w * 0.48f, h * 0.52f)
        close()
    }
    drawPath(frosting, color = Color(0xFFF06292))
    drawPath(cake, color = OutlineColor, style = Stroke(sw * 0.9f, join = StrokeJoin.Round))

    // Truskawka na czubku
    drawCircle(Color(0xFFE53935), w * 0.065f, Offset(w * 0.71f, h * 0.34f))
    drawCircle(OutlineColor, w * 0.065f, Offset(w * 0.71f, h * 0.34f), style = Stroke(sw * 0.7f))
    drawCircle(Color(0xFF43A047), w * 0.025f, Offset(w * 0.71f, h * 0.27f))
}

private fun DrawScope.drawCatFeastTray() {
    val w = size.width
    val h = size.height
    val sw = strokeWidth()

    // Drewniana taca
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFD68D45), Color(0xFF8D5324))),
        topLeft = Offset(w * 0.08f, h * 0.64f),
        size = Size(w * 0.84f, h * 0.20f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.08f, h * 0.64f),
        size = Size(w * 0.84f, h * 0.20f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        style = Stroke(sw)
    )

    // Dzbanuszek z mlekiem po lewej
    drawRoundRect(
        color = Color(0xFFFFFDF9),
        topLeft = Offset(w * 0.16f, h * 0.42f),
        size = Size(w * 0.18f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.16f, h * 0.42f),
        size = Size(w * 0.18f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        style = Stroke(sw * 0.8f)
    )

    // Wysokie latte w centrum
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF8EE), Color(0xFFC68B59), Color(0xFF6F4E37))),
        topLeft = Offset(w * 0.39f, h * 0.28f),
        size = Size(w * 0.22f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(w * 0.39f, h * 0.28f),
        size = Size(w * 0.22f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = Stroke(sw * 0.9f)
    )
    drawCircle(Color.White, w * 0.10f, Offset(w * 0.50f, h * 0.27f))

    // Ciasteczko w kształcie kotka i rogalik po prawej
    drawCircle(Color(0xFFF4A261), w * 0.10f, Offset(w * 0.74f, h * 0.56f))
    drawCircle(OutlineColor, w * 0.10f, Offset(w * 0.74f, h * 0.56f), style = Stroke(sw * 0.8f))
    // Uszka ciastka-kotka
    val earL = Path().apply {
        moveTo(w * 0.65f, h * 0.52f); lineTo(w * 0.67f, h * 0.41f); lineTo(w * 0.73f, h * 0.48f); close()
    }
    val earR = Path().apply {
        moveTo(w * 0.83f, h * 0.52f); lineTo(w * 0.81f, h * 0.41f); lineTo(w * 0.75f, h * 0.48f); close()
    }
    drawPath(earL, Color(0xFFF4A261))
    drawPath(earR, Color(0xFFF4A261))
    drawPath(earL, OutlineColor, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))
    drawPath(earR, OutlineColor, style = Stroke(sw * 0.7f, join = StrokeJoin.Round))
}

// ============================================================================
// POMOCNICZE KSZTAŁTY
// ============================================================================

private fun DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color,
    strokeColor: Color,
    strokeWidth: Float
) {
    val path = Path()
    val angleStep = (Math.PI / 5.0).toFloat()
    var angle = (-Math.PI / 2.0).toFloat()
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

private fun DrawScope.drawFourPointStar(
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

private fun DrawScope.drawSteam(start: Offset, height: Float, strokeWidth: Float) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(
            start.x - height * 0.35f, start.y - height * 0.35f,
            start.x + height * 0.35f, start.y - height * 0.65f,
            start.x, start.y - height
        )
    }
    drawPath(path, color = Color(0xAAFFFFFF), style = Stroke(strokeWidth, cap = StrokeCap.Round))
}
