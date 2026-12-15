package com.example.warzywniak.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

object CasualColors {
    val DarkWoodOutline = Color(0xFF3E1F0C)
    val WoodMedium = Color(0xFF8A4B1E)
    val WoodDark = Color(0xFF6B3A18)
    val WoodDeep = Color(0xFF4C250B)
    val GoldLight = Color(0xFFFFE57F)
    val GoldMain = Color(0xFFF7C331)
    val GoldDark = Color(0xFFD18E14)
    val CreamLight = Color(0xFFFFF8E6)
    val CreamDark = Color(0xFFF6E6C2)
    val NavyTrackTop = Color(0xFF1E5799)
    val NavyTrackBottom = Color(0xFF10345E)
    val CyanFillTop = Color(0xFF67E8F9)
    val CyanFillBottom = Color(0xFF0EA5E9)
    val GreenTop = Color(0xFF67E246)
    val GreenMid = Color(0xFF34B22B)
    val GreenBottom = Color(0xFF1D7E17)
    val BlueTop = Color(0xFF56CCF2)
    val BlueMid = Color(0xFF2196F3)
    val BlueBottom = Color(0xFF1256A3)
    val AmberTop = Color(0xFFFFCF4A)
    val AmberMid = Color(0xFFF59E0B)
    val AmberBottom = Color(0xFFC25E00)
    val RedTop = Color(0xFFFF6B6B)
    val RedBottom = Color(0xFFB71C1C)
    val CoinTextCyan = Color(0xFF7DF4FF)
}

/**
 * Tekst w stylu casual 2.5D z wyraźnym ciemnym cieniem gwarantującym czytelność na kolorowych tłach.
 */
@Composable
fun CasualShadowText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    maxLines: Int = 1,
    textAlign: TextAlign? = null,
    shadowColor: Color = Color(0xD9271003)
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        style = LocalTextStyle.current.merge(
            TextStyle(
                lineHeight = if (fontSize.isSp) (fontSize.value * 1.18f).sp else TextUnit.Unspecified,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                shadow = Shadow(
                    color = shadowColor,
                    offset = Offset(0f, 2.2f),
                    blurRadius = 3.5f
                )
            )
        ),
        modifier = modifier
    )
}

/**
 * Błyszczący drewniano-złoty panel 2.5D z podwójną obwódką i górnym odbiciem światła.
 */
@Composable
fun WoodGoldPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    woodTop: Color = CasualColors.WoodMedium,
    woodBottom: Color = CasualColors.WoodDark,
    goldBorder: Color = CasualColors.GoldMain,
    outerBorder: Color = CasualColors.DarkWoodOutline,
    elevation: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val nocturnal = com.example.warzywniak.ui.artwork.LocalNight.current &&
        woodBottom != Color(0xFF4A1026)
    val grain = if (nocturnal) listOf(Color(0xFF265481), Color(0xFF133C57), Color(0xFF09243D))
        else listOf(woodTop, androidx.compose.ui.graphics.lerp(woodTop, woodBottom, .35f), woodBottom)
    Box(
        modifier = modifier
            .shadow(elevation, shape)
            .clip(shape)
            .background(Brush.verticalGradient(grain))
            .border(1.5.dp, outerBorder, shape)
            .padding(1.5.dp)
            .border(2.dp, goldBorder, RoundedCornerShape((cornerRadius - 1.5.dp).coerceAtLeast(4.dp)))
            .drawBehind {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x38FFFFFF), Color.Transparent)
                    ),
                    topLeft = Offset(size.width * 0.04f, size.height * 0.05f),
                    size = Size(size.width * 0.92f, size.height * 0.34f),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            },
        content = content
    )
}

/**
 * Okrągły błyszczący przycisk 2.5D (np. 'i', dźwięk, plecak, mnożnik) z efektem odbicia i sprężystym kliknięciem.
 */
@Composable
fun GlossyCircleButton(
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    ringColor: Color = CasualColors.GoldMain,
    outerColor: Color = CasualColors.DarkWoodOutline,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .size(size)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(outerColor)
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(ringColor)
            .padding(2.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                scope.launch {
                    scale.snapTo(0.88f)
                    scale.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                onClick()
            }
            .drawBehind {
                // Górny połysk specular 2.5D
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0x99FFFFFF), Color(0x00FFFFFF))),
                    topLeft = Offset(this.size.width * 0.16f, this.size.height * 0.08f),
                    size = Size(this.size.width * 0.68f, this.size.height * 0.34f)
                )
                // Cień dolnej krawędzi
                drawCircle(
                    color = Color(0x33000000),
                    radius = this.size.minDimension * 0.48f,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                )
            },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Błyszczący prostokątny przycisk akcji 2.5D z dolną krawędzią 3D i górnym połyskiem.
 */
@Composable
fun GlossyPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = CasualColors.GreenTop,
    bottomColor: Color = CasualColors.GreenBottom,
    borderColor: Color = CasualColors.GoldMain,
    outerColor: Color = CasualColors.DarkWoodOutline,
    cornerRadius: Dp = 14.dp,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }
    val shape: Shape = RoundedCornerShape(cornerRadius)

    val actualTop = if (enabled) topColor else Color(0xFF7D7268)
    val actualBottom = if (enabled) bottomColor else Color(0xFF564D45)
    val actualBorder = if (enabled) borderColor else Color(0xFFA0958A)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(if (enabled) 6.dp else 1.dp, shape)
            .clip(shape)
            .background(outerColor)
            .padding(1.5.dp)
            .clip(RoundedCornerShape((cornerRadius - 1.5.dp).coerceAtLeast(4.dp)))
            .background(actualBorder)
            .padding(1.5.dp)
            .clip(RoundedCornerShape((cornerRadius - 3.dp).coerceAtLeast(4.dp)))
            .background(Brush.verticalGradient(listOf(actualTop, actualBottom)))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                scope.launch {
                    scale.snapTo(0.92f)
                    scale.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                onClick()
            }
            .drawBehind {
                // Górny połysk specular
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0x88FFFFFF), Color.Transparent)),
                    topLeft = Offset(size.width * 0.05f, size.height * 0.06f),
                    size = Size(size.width * 0.90f, size.height * 0.42f),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
                // Subtelny ciemny spód 3D
                drawRect(
                    color = Color(0x38000000),
                    topLeft = Offset(0f, size.height * 0.85f),
                    size = Size(size.width, size.height * 0.15f)
                )
            }
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
        content = content
    )
}
