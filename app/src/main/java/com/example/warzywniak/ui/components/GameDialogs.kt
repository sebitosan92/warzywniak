package com.example.warzywniak.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MobileOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.offset
import com.example.warzywniak.ui.artwork.BoutiqueSprite
import com.example.warzywniak.ui.artwork.LocalNight
import com.example.warzywniak.ui.artwork.LocalMarket
import com.example.warzywniak.data.CafeRoom
import com.example.warzywniak.ui.artwork.LocalCafe
import com.example.warzywniak.ui.artwork.CafeSprite
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.warzywniak.data.CozyCatalog
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.model.AchievementRewardType
import com.example.warzywniak.model.BoardSaveState
import com.example.warzywniak.model.BoosterType
import com.example.warzywniak.model.CozyProfileState
import com.example.warzywniak.model.OrderState
import com.example.warzywniak.model.ThemeConfig
import com.example.warzywniak.model.TileObstacle
import com.example.warzywniak.model.TileState
import com.example.warzywniak.model.UpgradeType
import com.example.warzywniak.model.WheelPrizeType
import com.example.warzywniak.ui.artwork.BackpackIllustration
import com.example.warzywniak.ui.artwork.BoosterIconIllustration
import com.example.warzywniak.ui.artwork.CoinIllustration
import com.example.warzywniak.ui.artwork.CustomerAvatarIllustration
import com.example.warzywniak.ui.artwork.DecorationIconIllustration
import com.example.warzywniak.ui.artwork.EnergyBoltIllustration
import com.example.warzywniak.ui.artwork.FortuneWheelIconIllustration
import com.example.warzywniak.ui.artwork.GemIllustration
import com.example.warzywniak.ui.artwork.GeneratorIllustration
import com.example.warzywniak.ui.artwork.ItemIllustration
import com.example.warzywniak.ui.artwork.ObstacleIllustration
import com.example.warzywniak.ui.artwork.ShopIconIllustration
import com.example.warzywniak.ui.artwork.TrophyIconIllustration
import com.example.warzywniak.update.AppUpdateStatus
import com.example.warzywniak.update.GitHubUpdater
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun CasualDialogShell(
    title: String,
    onDismiss: () -> Unit,
    showCloseButton: Boolean = true,
    marketShop: Boolean = false,
    headerLeadingIcon: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val night = LocalNight.current
    val trim = if (night) listOf(Color(0xFF326384), Color(0xFF103454), Color(0xFF062037))
        else listOf(Color(0xFFFFCF85),Color(0xFFC0773B),Color(0xFF83421F))
    val paper = if (marketShop) listOf(Color(0xFF603019),Color(0xFFA5622D),Color(0xFF582C12))
        else if (night) listOf(Color(0xFFE1EAFB),Color(0xFFB6CEE1))
        else listOf(Color(0xFFFFF8E7),Color(0xFFFFDBA0))
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 420.dp)
                .shadow(18.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(CasualColors.DarkWoodOutline)
                .padding(2.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(CasualColors.GoldLight, CasualColors.GoldMain)))
                .padding(2.5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(trim))
                .padding(7.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(paper))
                    .border(1.5.dp, CasualColors.GoldDark.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                if (marketShop) StripedAwning()
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        com.example.warzywniak.ui.artwork.CarvedSign(Modifier.matchParentSize())
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 44.dp)
                        ) {
                            if (headerLeadingIcon != null) {
                                headerLeadingIcon()
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            CasualShadowText(
                                text = title,
                                color = if (night || LocalMarket.current || LocalCafe.current) CasualColors.CreamLight else CasualColors.DarkWoodOutline,
                                shadowColor = Color.Transparent,
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                fontSize = if (title.length > 23) 14.sp else 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (showCloseButton) {
                        GlossyCircleButton(
                            onClick = onDismiss,
                            topColor = CasualColors.RedTop,
                            bottomColor = CasualColors.RedBottom,
                            size = 34.dp,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Zamknij",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) { content() }
            }
        }
    }
}

@Composable
fun ThemePickerDialog(
    activeThemeId: String,
    completions: Map<String, Boolean>,
    onSelectTheme: (String) -> Unit,
    onDismiss: () -> Unit
) {
    CasualDialogShell(
        title = "Wybierz planszę",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeCatalog.allThemes.forEach { theme ->
                val isActive = theme.id == activeThemeId
                val isCompleted = completions[theme.id] == true
                val isSeasonal = ThemeCatalog.isSeasonallyHighlighted(theme)

                ThemeOptionCard(
                    theme = theme,
                    isActive = isActive,
                    isCompleted = isCompleted,
                    isSeasonal = isSeasonal,
                    onClick = { onSelectTheme(theme.id) }
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    theme: ThemeConfig,
    isActive: Boolean,
    isCompleted: Boolean,
    isSeasonal: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isActive -> CasualColors.GreenMid
        isSeasonal -> Color(0xFFD32F2F)
        else -> CasualColors.WoodMedium.copy(alpha = 0.45f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) Color(0xFFEAFBE7) else Color.White,
        shadowElevation = if (isActive) 5.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive || isSeasonal) 2.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(theme.palette.generatorRingInner, theme.palette.generatorRingOuter)
                        )
                    )
                    .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(14.dp))
                    .padding(5.dp)
            ) {
                GeneratorIllustration(generatorArtworkKey = theme.generatorArtworkKey)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = theme.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CasualColors.DarkWoodOutline
                    )
                    if (isActive) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Aktywna plansza",
                            tint = CasualColors.GreenMid,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = theme.subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF6D4C41),
                    lineHeight = 15.sp
                )

                if (isSeasonal || isCompleted) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isSeasonal) {
                            Surface(
                                color = Color(0xFFD32F2F),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFFFE082),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Grudniowy hit",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        if (isCompleted) {
                            Surface(
                                color = CasualColors.GreenMid,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD54F),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Ukończono",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmDialog(
    itemName: String,
    artworkKey: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    CasualDialogShell(
        title = "Usunąć przedmiot?",
        onDismiss = onDismiss,
        showCloseButton = false
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFE4E6))
                    .border(2.dp, CasualColors.RedTop, CircleShape)
                    .padding(10.dp)
            ) {
                ItemIllustration(artworkKey = artworkKey)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Czy na pewno chcesz usunąć „$itemName”, aby zwolnić miejsce na planszy?",
                color = Color(0xFF5D4037),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyPillButton(
                    onClick = onDismiss,
                    topColor = Color(0xFFA68B73),
                    bottomColor = Color(0xFF7B614C),
                    borderColor = CasualColors.CreamDark,
                    modifier = Modifier.weight(1f)
                ) {
                    CasualShadowText(text = "Anuluj", fontSize = 14.sp)
                }

                GlossyPillButton(
                    onClick = onConfirm,
                    topColor = CasualColors.RedTop,
                    bottomColor = CasualColors.RedBottom,
                    borderColor = CasualColors.GoldLight,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        CasualShadowText(text = "Usuń", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FinalOrderCompletedDialog(
    theme: ThemeConfig,
    onKeepPlaying: () -> Unit,
    onChooseTheme: () -> Unit
) {
    val finalItem = theme.items.last()
    CasualDialogShell(
        title = "Finał ukończony!",
        onDismiss = onKeepPlaying,
        showCloseButton = false
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(CasualColors.GoldLight, theme.palette.generatorRingInner, CasualColors.GoldMain)
                        )
                    )
                    .border(2.5.dp, CasualColors.DarkWoodOutline, CircleShape)
                    .padding(10.dp)
            ) {
                ItemIllustration(artworkKey = finalItem.artworkKey)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Zamówienie finałowe ukończone!",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CasualColors.DarkWoodOutline,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Brawo! Udało Ci się dostarczyć: ${finalItem.name}. Plansza „${theme.name}” została oznaczona jako ukończona, ale możesz grać dalej lub wybrać kolejną planszę.",
                color = Color(0xFF5D4037),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlossyPillButton(
                    onClick = onChooseTheme,
                    topColor = CasualColors.AmberTop,
                    bottomColor = CasualColors.AmberBottom,
                    modifier = Modifier.weight(1f)
                ) {
                    CasualShadowText(text = "Zmień planszę", fontSize = 13.sp)
                }
                GlossyPillButton(
                    onClick = onKeepPlaying,
                    topColor = CasualColors.GreenTop,
                    bottomColor = CasualColors.GreenBottom,
                    modifier = Modifier.weight(1f)
                ) {
                    CasualShadowText(text = "Graj dalej", fontSize = 13.sp)
                }
            }
        }
    }
}

private data class BackpackItemDisplay(
    val name: String,
    val artworkKey: String,
    val badgeText: String,
    val isWild: Boolean
)

private fun resolveBackpackItem(theme: ThemeConfig, level: Int?): BackpackItemDisplay? {
    if (level == null) return null
    if (level == GameEngine.WILD_CARD_LEVEL) {
        return BackpackItemDisplay(
            name = "Karta WILD",
            artworkKey = "special_wild",
            badgeText = "WILD",
            isWild = true
        )
    }
    val item = theme.itemForLevel(level) ?: return null
    return BackpackItemDisplay(
        name = item.name,
        artworkKey = item.artworkKey,
        badgeText = "${item.level}",
        isWild = false
    )
}

@Composable
fun BackpackDialog(
    theme: ThemeConfig,
    backpack: List<Int>,
    backpackCapacity: Int,
    selectedBoardItemLevel: Int?,
    onStoreSelected: () -> Unit,
    onRetrieve: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val selectedDisplay = resolveBackpackItem(theme, selectedBoardItemLevel)
    val hasSpace = backpack.size < backpackCapacity

    CasualDialogShell(
        title = "Plecak (${backpack.size}/$backpackCapacity)",
        onDismiss = onDismiss,
        headerLeadingIcon = {
            Box(modifier = Modifier.size(26.dp)) {
                BackpackIllustration()
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (selectedDisplay != null && hasSpace) {
                GlossyPillButton(
                    onClick = onStoreSelected,
                    topColor = CasualColors.GreenTop,
                    bottomColor = CasualColors.GreenBottom,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0x33FFFFFF))
                                .padding(2.dp)
                        ) {
                            ItemIllustration(artworkKey = selectedDisplay.artworkKey)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        CasualShadowText(
                            text = "Schowaj zaznaczony: ${selectedDisplay.name}",
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Siatka slotów plecaka (po 5 w rzędzie, wspiera pojemność od 5 do 13)
            val columns = 5
            val slotRows = (0 until backpackCapacity).toList().chunked(columns)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slotRows.forEach { rowIndices ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowIndices.forEach { slotIdx ->
                            val itemLevel = backpack.getOrNull(slotIdx)
                            val display = resolveBackpackItem(theme, itemLevel)
                            val slotShape = RoundedCornerShape(14.dp)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(slotShape)
                                    .background(Brush.verticalGradient(when {
                                        LocalCafe.current -> listOf(Color(0xFF421428),Color(0xFF952F4A))
                                        display?.isWild == true -> listOf(Color(0xFFA389C2), Color(0xFFECCAFB))
                                        display != null -> listOf(Color(0xFF84BDAA),Color(0xFFE6FFD4))
                                        LocalNight.current -> listOf(Color(0xFF193550),Color(0xFF527895))
                                        else -> listOf(Color(0xFFBD8557),Color(0xFFF9DCAD))
                                    }))
                                    .border(
                                        width = if (display != null) 2.dp else 1.5.dp,
                                        color = if (display != null) CasualColors.GoldMain else CasualColors.WoodMedium.copy(alpha = 0.4f),
                                        shape = slotShape
                                    )
                                    .then(
                                        if (display != null) {
                                            Modifier.clickable { onRetrieve(slotIdx) }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (display != null) {
                                    ItemIllustration(artworkKey = display.artworkKey,
                                        modifier = Modifier.padding(bottom = 6.dp))
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (display.isWild) Color(0xFF7C3AED)
                                                else CasualColors.WoodDark
                                            )
                                            .border(1.dp, CasualColors.GoldMain, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = display.badgeText,
                                            color = CasualColors.GoldLight,
                                            fontSize = if (display.isWild) 7.5.sp else 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                } else {
                                    BoutiqueSprite(0, Modifier.size(32.dp), androidx.compose.ui.graphics.ColorFilter.tint(
                                        if (LocalNight.current) Color(0x66FFD99C) else Color(0x44784D21)))
                                }
                            }
                        }
                        repeat(columns - rowIndices.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (backpack.isEmpty()) {
                    "Plecak jest pusty. Zaznacz przedmiot na planszy, aby go tu schować i zwolnić miejsce."
                } else {
                    "Dotknij przedmiotu w plecaku, aby przenieść go z powrotem na wolne pole planszy."
                },
                color = Color(0xFF6D4C41),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun InfoEncyclopediaDialog(
    mergeCounts: Map<Int, Int>,
    preferences: @Composable () -> Unit,
    theme: ThemeConfig,
    highestDiscoveredLevel: Int,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    customLoveNote: String = "",
    appVersionName: String = "1.0.0",
    githubRepoSlug: String = GitHubUpdater.DEFAULT_GITHUB_REPO,
    updateStatus: AppUpdateStatus = AppUpdateStatus.Idle,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onSaveCustomLoveNote: (String) -> Unit = {},
    onSaveGitHubRepo: (String) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onDownloadAndInstallUpdate: () -> Unit = {},
    onInstallDownloadedUpdate: () -> Unit = {},
    onOpenUnknownSourcesSettings: () -> Unit = {},
    onResetBoard: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }
    var showDedication by remember { mutableStateOf(false) }
    var noteDraft by remember(customLoveNote) { mutableStateOf(customLoveNote) }

    CasualDialogShell(
        title = "Opcje i przewodnik",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (LocalNight.current) Color(0xFFD5E5F1) else CasualColors.CreamLight,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CasualColors.WoodMedium.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    SettingsSwitchRow(
                        label = "Efekty dźwiękowe",
                        checked = soundEnabled,
                        icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        onToggle = onToggleSound
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x22795548))
                    )
                    SettingsSwitchRow(
                        label = "Wibracje",
                        checked = vibrationEnabled,
                        icon = if (vibrationEnabled) Icons.Rounded.Vibration else Icons.Rounded.MobileOff,
                        onToggle = onToggleVibration
                    )
                    preferences()
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CasualColors.GoldMain.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Zasady gry",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CasualColors.DarkWoodOutline
                    )
                    RuleBullet("Łącz 2 takie same przedmioty, aby odkrywać wyższe poziomy.")
                    RuleBullet("Łącz z przedmiotami na karmelowych polach, by odblokować nowe miejsca.")
                    RuleBullet("Realizuj dwa równoległe zamówienia i zbieraj monety do Sklepu.")
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFFBF2),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CasualColors.GoldMain.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "Przeszkody i Boostery",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CasualColors.DarkWoodOutline
                    )
                    ObstacleLegendRow(
                        obstacle = TileObstacle.CRACKED_CRATE,
                        title = "Pęknięta skrzynka",
                        desc = "Pęka od sąsiedniego połączenia lub Łopatki (ukryty przedmiot +15 🪙)."
                    )
                    ObstacleLegendRow(
                        obstacle = TileObstacle.FROZEN_ICE,
                        title = "Zamarznięty lód",
                        desc = "Przeciągnij identyczny przedmiot na lód albo polej Konewką (+20 🪙)."
                    )
                    ObstacleLegendRow(
                        obstacle = TileObstacle.WEEDS,
                        title = "Chwasty",
                        desc = "Usuń sąsiednim łączeniem lub Konewką, by odkryć kiełek (+12 🪙)."
                    )
                    ObstacleLegendRow(
                        obstacle = TileObstacle.STONE_BOULDER,
                        title = "Kamienny głaz",
                        desc = "Wymaga 2 sąsiednich połączeń albo 1 uderzenia Łopatką (+25 🪙, +1 💎)."
                    )
                    ObstacleLegendRow(
                        obstacle = TileObstacle.CATERPILLAR,
                        title = "Gąsienica",
                        desc = "Blokuje ruch — przepędź ją sąsiednim łączeniem lub Łopatką (+20 🪙)."
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x22795548))
                    )
                    RuleBullet("Łopatka: niszczy dowolną przeszkodę lub odkopuje zakryte pole.")
                    RuleBullet("Konewka: topi lód, usuwa chwasty wokół pola i podlewa młode pędy.")
                    RuleBullet("Nawóz: podnosi wybrany przedmiot o +1 poziom i przyspiesza etap.")
                    RuleBullet("Magiczna Bańka i Biedronka: dotknij bańki lub połącz biedronkę po bonus!")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Łańcuch odkryć (${highestDiscoveredLevel}/${theme.maxLevel})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CasualColors.DarkWoodOutline
                )
                Text("Liczby pokazują przedmioty utworzone przez łączenie od wersji 1.2.", fontSize = 11.sp)
                val columns = if (theme.items.size >= 9) 5 else 4
                val rows = theme.items.chunked(columns)
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { item ->
                            val discovered = item.level <= highestDiscoveredLevel
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (discovered) Color.White else Color(0xFFE7D3B1))
                                    .border(
                                        width = 1.dp,
                                        color = if (discovered) CasualColors.GoldMain else CasualColors.WoodMedium.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 5.dp, horizontal = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.size(34.dp)) {
                                    ItemIllustration(
                                        artworkKey = item.artworkKey,
                                        isSilhouette = !discovered,
                                        silhouetteColor = CasualColors.WoodDark
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (discovered) item.name else "???",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (discovered) CasualColors.DarkWoodOutline else Color(0xFF7B5A3E),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                if (discovered && item.level > 1) Text("× ${mergeCounts[item.level] ?: 0}", fontSize = 10.sp)
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Rozwijana karta osobistej dedykacji ❤️
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFF5F8),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFFF48FB1), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDedication = !showDedication }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Osobista dedykacja ❤️",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF880E4F)
                        )
                        Icon(
                            imageVector = if (showDedication) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (showDedication) "Zwiń" else "Rozwiń",
                            tint = Color(0xFF880E4F),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(visible = showDedication) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Wpisz własny liścik do wyjątkowych zamówień ❤️ (zostaw puste, aby użyć domyślnych).",
                                fontSize = 11.sp,
                                color = Color(0xFF6D4C41),
                                lineHeight = 14.5.sp
                            )
                            OutlinedTextField(
                                value = noteDraft,
                                onValueChange = { noteDraft = it },
                                placeholder = {
                                    Text(
                                        text = "Np. Spokojnego lotu, Kochanie! ❤️",
                                        fontSize = 12.sp
                                    )
                                },
                                minLines = 2,
                                maxLines = 4,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = CasualColors.DarkWoodOutline,
                                    unfocusedTextColor = CasualColors.DarkWoodOutline,
                                    focusedBorderColor = Color(0xFFD81B60),
                                    unfocusedBorderColor = Color(0xFFF48FB1),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            GlossyPillButton(
                                onClick = { onSaveCustomLoveNote(noteDraft) },
                                topColor = Color(0xFFEC407A),
                                bottomColor = Color(0xFFAD1457),
                                borderColor = Color(0xFFFFD1DC),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CasualShadowText(text = "Zapisz liścik", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Aktualizacja gry z GitHub Releases
            GitHubUpdateSection(
                appVersionName = appVersionName,
                githubRepoSlug = githubRepoSlug,
                updateStatus = updateStatus,
                onSaveRepo = onSaveGitHubRepo,
                onCheckForUpdates = onCheckForUpdates,
                onDownloadAndInstall = onDownloadAndInstallUpdate,
                onInstallDownloaded = onInstallDownloadedUpdate,
                onOpenSettings = onOpenUnknownSourcesSettings
            )

            if (!confirmReset) {
                GlossyPillButton(
                    onClick = { confirmReset = true },
                    topColor = CasualColors.RedTop,
                    bottomColor = CasualColors.RedBottom,
                    borderColor = CasualColors.GoldLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        CasualShadowText(text = "Resetuj planszę", fontSize = 13.sp)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlossyPillButton(
                        onClick = { confirmReset = false },
                        topColor = Color(0xFFA68B73),
                        bottomColor = Color(0xFF7B614C),
                        borderColor = CasualColors.CreamDark,
                        modifier = Modifier.weight(1f)
                    ) {
                        CasualShadowText(text = "Anuluj", fontSize = 13.sp)
                    }
                    GlossyPillButton(
                        onClick = {
                            confirmReset = false
                            onResetBoard()
                        },
                        topColor = CasualColors.RedTop,
                        bottomColor = CasualColors.RedBottom,
                        borderColor = CasualColors.GoldLight,
                        modifier = Modifier.weight(1.3f)
                    ) {
                        CasualShadowText(text = "Potwierdź reset", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GitHubUpdateSection(
    appVersionName: String,
    githubRepoSlug: String,
    updateStatus: AppUpdateStatus,
    onSaveRepo: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstall: () -> Unit,
    onInstallDownloaded: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var showRepoEditor by remember { mutableStateOf(false) }
    var repoDraft by remember(githubRepoSlug) { mutableStateOf(githubRepoSlug) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF0F9FF),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFF64B5F6), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = CasualColors.BlueBottom,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Aktualizacje (GitHub) • v$appVersionName",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CasualColors.NavyTrackBottom,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFDCEEFB))
                        .border(1.dp, Color(0xFF64B5F6), RoundedCornerShape(8.dp))
                        .clickable { showRepoEditor = !showRepoEditor }
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (showRepoEditor) "Ukryj" else "Repo",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CasualColors.NavyTrackBottom
                    )
                }
            }

            AnimatedVisibility(visible = showRepoEditor) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Repozytorium GitHub (właściciel/nazwa):",
                        fontSize = 11.sp,
                        color = Color(0xFF5D4037)
                    )
                    OutlinedTextField(
                        value = repoDraft,
                        onValueChange = { repoDraft = it },
                        singleLine = true,
                        placeholder = { Text(GitHubUpdater.DEFAULT_GITHUB_REPO, fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CasualColors.DarkWoodOutline,
                            unfocusedTextColor = CasualColors.DarkWoodOutline,
                            focusedBorderColor = CasualColors.BlueMid,
                            unfocusedBorderColor = Color(0xFF90CAF9),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    GlossyPillButton(
                        onClick = {
                            onSaveRepo(repoDraft)
                            showRepoEditor = false
                        },
                        topColor = CasualColors.BlueTop,
                        bottomColor = CasualColors.BlueBottom,
                        borderColor = Color(0xFFB3E5FC),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CasualShadowText(text = "Zapisz repozytorium", fontSize = 12.sp)
                    }
                }
            }

            when (updateStatus) {
                AppUpdateStatus.Idle -> {
                    Text(
                        text = "Sprawdź ręcznie, czy na GitHubie czeka nowa wersja gry ($githubRepoSlug).",
                        fontSize = 11.sp,
                        color = Color(0xFF455A64),
                        lineHeight = 15.sp
                    )
                    GlossyPillButton(
                        onClick = onCheckForUpdates,
                        topColor = CasualColors.BlueTop,
                        bottomColor = CasualColors.BlueBottom,
                        borderColor = CasualColors.GoldLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            CasualShadowText(text = "Sprawdź aktualizacje", fontSize = 12.5.sp)
                        }
                    }
                }

                AppUpdateStatus.Checking -> {
                    Text(
                        text = "Sprawdzanie najnowszej wersji na GitHubie...",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CasualColors.NavyTrackBottom
                    )
                    LinearProgressIndicator(
                        color = CasualColors.BlueMid,
                        trackColor = Color(0xFFBBDEFB),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                is AppUpdateStatus.UpToDate -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFE8F5E9),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CasualColors.GreenMid, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "Masz najnowszą wersję (v${updateStatus.currentVersion}) ✓",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    GlossyPillButton(
                        onClick = onCheckForUpdates,
                        topColor = CasualColors.BlueTop,
                        bottomColor = CasualColors.BlueBottom,
                        borderColor = Color(0xFFB3E5FC),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CasualShadowText(text = "Sprawdź ponownie", fontSize = 12.sp)
                    }
                }

                is AppUpdateStatus.UpdateAvailable -> {
                    val release = updateStatus.release
                    val sizeMb = if (release.apkSizeBytes > 0L) {
                        String.format(Locale.US, " (%.1f MB)", release.apkSizeBytes / (1024.0 * 1024.0))
                    } else {
                        ""
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFFBE6),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(10.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Dostępna nowa wersja: ${release.tagName}$sizeMb",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CasualColors.DarkWoodOutline
                            )
                            if (release.notes.isNotBlank()) {
                                Text(
                                    text = release.notes,
                                    fontSize = 11.sp,
                                    color = Color(0xFF5D4037),
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 14.5.sp
                                )
                            }
                        }
                    }
                    GlossyPillButton(
                        onClick = onDownloadAndInstall,
                        topColor = CasualColors.GreenTop,
                        bottomColor = CasualColors.GreenBottom,
                        borderColor = CasualColors.GoldLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            CasualShadowText(
                                text = if (release.apkDownloadUrl != null) "Pobierz i zainstaluj" else "Otwórz stronę wydania",
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }

                is AppUpdateStatus.Downloading -> {
                    Text(
                        text = "Pobieranie aktualizacji (${updateStatus.release.tagName})... ${updateStatus.progressPercent}%",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CasualColors.NavyTrackBottom
                    )
                    LinearProgressIndicator(
                        progress = { (updateStatus.progressPercent / 100f).coerceIn(0f, 1f) },
                        color = CasualColors.GreenMid,
                        trackColor = Color(0xFFBBDEFB),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                is AppUpdateStatus.ReadyToInstall -> {
                    if (updateStatus.needsInstallPermission) {
                        Text(
                            text = "Włącz jednorazowo zgodę na instalację aktualizacji w ustawieniach Androida, a potem kliknij Zainstaluj.",
                            fontSize = 11.sp,
                            color = Color(0xFF5D4037),
                            lineHeight = 15.sp
                        )
                        GlossyPillButton(
                            onClick = onOpenSettings,
                            topColor = CasualColors.AmberTop,
                            bottomColor = CasualColors.AmberBottom,
                            borderColor = CasualColors.GoldLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                CasualShadowText(text = "1. Włącz zgodę w ustawieniach", fontSize = 11.5.sp)
                            }
                        }
                        GlossyPillButton(
                            onClick = onInstallDownloaded,
                            topColor = CasualColors.GreenTop,
                            bottomColor = CasualColors.GreenBottom,
                            borderColor = CasualColors.GoldLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CasualShadowText(text = "2. Zainstaluj aktualizację", fontSize = 12.sp)
                        }
                    } else {
                        Text(
                            text = "Aktualizacja (${updateStatus.release.tagName}) pobrana i gotowa!",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                        GlossyPillButton(
                            onClick = onInstallDownloaded,
                            topColor = CasualColors.GreenTop,
                            bottomColor = CasualColors.GreenBottom,
                            borderColor = CasualColors.GoldLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CasualShadowText(text = "Zainstaluj teraz", fontSize = 12.5.sp)
                        }
                    }
                }

                is AppUpdateStatus.Error -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFEBEE),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFEF9A9A), RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = updateStatus.message,
                            fontSize = 11.sp,
                            color = Color(0xFFB71C1C),
                            lineHeight = 14.5.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                    GlossyPillButton(
                        onClick = onCheckForUpdates,
                        topColor = CasualColors.BlueTop,
                        bottomColor = CasualColors.BlueBottom,
                        borderColor = CasualColors.GoldLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CasualShadowText(text = "Spróbuj ponownie", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleBullet(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(CasualColors.AmberMid)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color(0xFF5D4037),
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CasualColors.WoodDark,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CasualColors.DarkWoodOutline
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CasualColors.GreenMid,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFB5A391)
            )
        )
    }
}

@Composable
fun ItemInspectDialog(
    theme: ThemeConfig,
    itemLevel: Int,
    highestDiscoveredLevel: Int,
    activeOrders: List<OrderState> = emptyList(),
    boardState: BoardSaveState? = null,
    onDismiss: () -> Unit
) {
    val item = theme.itemForLevel(itemLevel) ?: return
    val matchingReq = activeOrders
        .flatMap { it.allRequirements }
        .firstOrNull { it.targetLevel == itemLevel }
    val discovered = itemLevel <= highestDiscoveredLevel
    val isKnown = discovered || matchingReq != null
    val prevItem = if (itemLevel > 1) theme.itemForLevel(itemLevel - 1) else null

    CasualDialogShell(
        title = if (isKnown) item.name else "Nieodkryty przedmiot",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(
                        if (isKnown) theme.palette.tileOpenLight
                        else Color(0xFFE7D3B1)
                    )
                    .border(2.5.dp, CasualColors.GoldMain, CircleShape)
                    .padding(10.dp)
            ) {
                ItemIllustration(
                    artworkKey = item.artworkKey,
                    isSilhouette = !isKnown,
                    silhouetteColor = CasualColors.WoodDark
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(CasualColors.WoodDark)
                    .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                CasualShadowText(
                    text = "Poziom ${item.level} / ${theme.maxLevel}",
                    color = CasualColors.GoldLight,
                    fontSize = 12.sp
                )
            }

            if (matchingReq != null) {
                val owned = boardState?.let { GameEngine.countItemsOfLevel(it, itemLevel) } ?: 0
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.verticalGradient(listOf(CasualColors.GreenTop, CasualColors.GreenBottom)))
                        .border(1.5.dp, CasualColors.GoldLight, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    CasualShadowText(
                        text = "Zamówienie klienta: masz $owned / ${matchingReq.requiredCount} szt.",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Wizualna karta receptury "Jak zdobyć?"
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, CasualColors.WoodMedium.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Jak zdobyć?",
                        color = CasualColors.WoodDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (item.level > 1 && prevItem != null) {
                        val prevKnown = prevItem.level <= highestDiscoveredLevel
                        val prevName = if (prevKnown) prevItem.name else "???"
                        val targetDisplayName = if (isKnown) item.name else "???"

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RecipeMiniTile(
                                background = if (prevKnown) theme.palette.tileOpenLight else Color(0xFFE7D3B1)
                            ) {
                                ItemIllustration(
                                    artworkKey = prevItem.artworkKey,
                                    isSilhouette = !prevKnown,
                                    silhouetteColor = CasualColors.WoodDark
                                )
                            }
                            Text(
                                text = "+",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = CasualColors.WoodDark
                            )
                            RecipeMiniTile(
                                background = if (prevKnown) theme.palette.tileOpenLight else Color(0xFFE7D3B1)
                            ) {
                                ItemIllustration(
                                    artworkKey = prevItem.artworkKey,
                                    isSilhouette = !prevKnown,
                                    silhouetteColor = CasualColors.WoodDark
                                )
                            }
                            Text(
                                text = "➔",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = CasualColors.GreenMid
                            )
                            RecipeMiniTile(
                                background = if (isKnown) theme.palette.tileOpenLight else Color(0xFFE7D3B1),
                                borderColor = CasualColors.GreenMid
                            ) {
                                ItemIllustration(
                                    artworkKey = item.artworkKey,
                                    isSilhouette = !isKnown,
                                    silhouetteColor = CasualColors.WoodDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Połącz 2× $prevName (poz. ${prevItem.level}), aby uzyskać: $targetDisplayName",
                            color = CasualColors.DarkWoodOutline,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.radialGradient(
                                            listOf(theme.palette.generatorRingInner, theme.palette.generatorRingOuter)
                                        )
                                    )
                                    .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(11.dp))
                                    .padding(4.dp)
                            ) {
                                GeneratorIllustration(generatorArtworkKey = theme.generatorArtworkKey)
                            }
                            Text(
                                text = "➔",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = CasualColors.GreenMid
                            )
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(theme.palette.tileOpenLight)
                                    .border(1.5.dp, CasualColors.GreenMid, RoundedCornerShape(11.dp))
                                    .padding(4.dp)
                            ) {
                                ItemIllustration(artworkKey = item.artworkKey)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Kliknij ${theme.generatorName}, aby wylosować: ${item.name}",
                            color = CasualColors.DarkWoodOutline,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            GlossyPillButton(
                onClick = onDismiss,
                topColor = CasualColors.GreenTop,
                bottomColor = CasualColors.GreenBottom,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                CasualShadowText(text = "OK", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun RecipeMiniTile(
    background: Color,
    borderColor: Color = CasualColors.GoldMain,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(background)
            .border(1.5.dp, borderColor, RoundedCornerShape(11.dp))
            .padding(4.dp)
    ) {
        content()
    }
}

@Composable
fun StageRewardDialog(
    completedStageNumber: Int,
    nextStageIndex: Int,
    nextBoardSize: Int,
    bonusCoins: Int,
    starsEarned: Int = 3,
    gemsEarned: Int = 1,
    bonusBooster: BoosterType? = null,
    carriedItemsCount: Int,
    onContinue: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "reward_pulse")
    val coinScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coin_scale"
    )
    val completedChapter = GameEngine.chapterNameForStage((completedStageNumber - 1).coerceAtLeast(0))
    val nextChapter = GameEngine.chapterNameForStage(nextStageIndex)

    CasualDialogShell(
        title = if (completedStageNumber == GameEngine.TOTAL_STAGES) "Wielki Jarmark ukończony!" else "Etap $completedStageNumber ukończony!",
        onDismiss = onContinue,
        showCloseButton = false
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1-3 Złote Gwiazdki
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    val earned = i <= starsEarned
                    val iconSize = if (i == 2) 42.dp else 34.dp
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (earned) CasualColors.GoldMain else Color(0x445D4037),
                        modifier = Modifier
                            .size(iconSize)
                            .graphicsLayer {
                                if (earned) {
                                    scaleX = coinScale
                                    scaleY = coinScale
                                }
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (completedStageNumber == GameEngine.TOTAL_STAGES)
                    "🏆 Wszystkie 50 etapów za Tobą! Od małego straganu po Wielki Jarmark. Na mapie możesz poprawić swoje rekordy."
                else "Etap $completedStageNumber: $completedChapter",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CasualColors.DarkWoodOutline,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Monety + Diamenty
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(Brush.verticalGradient(if (LocalNight.current) listOf(Color(0xFF236782), Color(0xFF10304A))
                                else listOf(Color(0xFFAB602D), Color(0xFF663115))))
                        .border(1.8.dp, CasualColors.GoldMain, RoundedCornerShape(13.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(20.dp)) {
                        CoinIllustration()
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    CasualShadowText(
                        text = "+$bonusCoins monet",
                        color = CasualColors.GoldLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (gemsEarned > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(13.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF1E4E79), Color(0xFF102A43))))
                            .border(1.8.dp, Color(0xFF81D4FA), RoundedCornerShape(13.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(20.dp)) {
                            GemIllustration()
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        val gemWord = if (gemsEarned == 1) "diament" else "diamenty"
                        CasualShadowText(
                            text = "+$gemsEarned $gemWord",
                            color = Color(0xFFE0F7FA),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (bonusBooster != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF8E1))
                        .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(26.dp)) {
                        BoosterIconIllustration(boosterKey = bonusBooster.name)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bonus 3★: +1 ${boosterDisplayName(bonusBooster)}!",
                        color = CasualColors.DarkWoodOutline,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (carriedItemsCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color(0xFFE6F9E6))
                        .border(1.2.dp, CasualColors.GreenMid, RoundedCornerShape(11.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Przeniesiono $carriedItemsCount najlepszych przedmiotów",
                        color = Color(0xFF1B5E20),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Następny: Etap ${nextStageIndex + 1}/${GameEngine.TOTAL_STAGES}: $nextChapter (plansza ${nextBoardSize}×${nextBoardSize})!",
                color = Color(0xFF5D4037),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            GlossyPillButton(
                onClick = onContinue,
                topColor = CasualColors.GreenTop,
                bottomColor = CasualColors.GreenBottom,
                modifier = Modifier.fillMaxWidth(0.75f)
            ) {
                CasualShadowText(text = if (completedStageNumber == GameEngine.TOTAL_STAGES) "Nowa wyprawa" else "Następny etap", fontSize = 15.sp)
            }
        }
    }
}

private fun boosterDisplayName(type: BoosterType): String = when (type) {
    BoosterType.SHOVEL -> "Łopatka"
    BoosterType.WATERING_CAN -> "Konewka"
    BoosterType.FERTILIZER -> "Nawóz"
}

@Composable
fun ShopDialog(
    theme: ThemeConfig,
    boardState: BoardSaveState,
    cozyProfile: CozyProfileState = CozyProfileState(),
    feedbackMessage: String?,
    initialTab: Int = 0,
    onBuyWildCard: () -> Unit,
    onBuyBooster: (BoosterType, Boolean) -> Unit,
    onBuyX3Pack: () -> Unit,
    onBuySupply: (level: Int, cost: Int) -> Unit,
    onBuyUpgrade: (UpgradeType) -> Unit,
    onOpenInterior: (() -> Unit)? = null,
    onBuyOrToggleDecoration: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val upgrades = boardState.shopUpgrades

    CasualDialogShell(
        marketShop = LocalMarket.current,
        title = if (LocalMarket.current) "Sklep" else "Sklep • ${theme.name}",
        onDismiss = onDismiss,
        headerLeadingIcon = {
            Box(modifier = Modifier.size(28.dp)) {
                ShopIconIllustration()
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Pasek salda monet i diamentów + aktywnych rzutów x3
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.verticalGradient(if (LocalNight.current) listOf(Color(0xFF236782), Color(0xFF10304A))
                                else listOf(Color(0xFFAB602D), Color(0xFF663115))))
                    .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(13.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(20.dp)) {
                            CoinIllustration()
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        CasualShadowText(
                            text = "${boardState.coins}",
                            color = CasualColors.CoinTextCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(20.dp)) {
                            GemIllustration()
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        CasualShadowText(
                            text = "${boardState.gems}",
                            color = Color(0xFFE0F7FA),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (boardState.x3SpawnsLeft > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFF9D174D))
                            .border(1.dp, CasualColors.GoldLight, RoundedCornerShape(9.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        CasualShadowText(
                            text = "Koszyk x3: ${boardState.x3SpawnsLeft}",
                            color = CasualColors.GoldLight,
                            fontSize = 10.5.sp
                        )
                    }
                }
            }

            if (feedbackMessage != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFF3CD))
                        .border(1.dp, CasualColors.AmberMid, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = feedbackMessage,
                        color = CasualColors.DarkWoodOutline,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3 kompaktowe zakładki: Wsparcie | Ulepszenia | Wystrój
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf("Wsparcie", "Ulepszenia", "Wystrój")
                tabs.forEachIndexed { index, label ->
                    val active = selectedTab == index
                    GlossyPillButton(
                        onClick = { selectedTab = index },
                        topColor = if (active) CasualColors.AmberTop else Color(0xFF8A6546),
                        bottomColor = if (active) CasualColors.AmberBottom else Color(0xFF5D4029),
                        borderColor = if (active) CasualColors.GoldLight else CasualColors.GoldDark,
                        cornerRadius = 11.dp,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        CasualShadowText(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) Color.White else CasualColors.CreamDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedTab == 0) {
                    ShopShelves {
                        BoosterShopCard(
                            title = "Łopatka",
                            subtitle = "Odkopuje zablokowane pole lub usuwa przeszkodę",
                            ownedCount = boardState.shovelBoosterCount,
                            coinCost = GameEngine.PRICE_BOOSTER_SHOVEL_COINS,
                            gemCost = GameEngine.PRICE_BOOSTER_SHOVEL_GEMS,
                            coins = boardState.coins,
                            gems = boardState.gems,
                            iconBg = Color(0xFFFFF8E1),
                            iconContent = { BoosterIconIllustration("SHOVEL") },
                            onBuyCoins = { onBuyBooster(BoosterType.SHOVEL, false) },
                            onBuyGems = { onBuyBooster(BoosterType.SHOVEL, true) }
                        )

                        BoosterShopCard(
                            title = "Konewka",
                            subtitle = "Czyści lód, chwasty i gąsienice oraz wyhoduje pędy",
                            ownedCount = boardState.wateringBoosterCount,
                            coinCost = GameEngine.PRICE_BOOSTER_WATERING_COINS,
                            gemCost = GameEngine.PRICE_BOOSTER_WATERING_GEMS,
                            coins = boardState.coins,
                            gems = boardState.gems,
                            iconBg = Color(0xFFE0F7FA),
                            iconContent = { BoosterIconIllustration("WATERING_CAN") },
                            onBuyCoins = { onBuyBooster(BoosterType.WATERING_CAN, false) },
                            onBuyGems = { onBuyBooster(BoosterType.WATERING_CAN, true) }
                        )

                        BoosterShopCard(
                            title = "Nawóz",
                            subtitle = "Natychmiast podnosi dowolne warzywo o +1 poziom",
                            ownedCount = boardState.fertilizerBoosterCount,
                            coinCost = GameEngine.PRICE_BOOSTER_FERTILIZER_COINS,
                            gemCost = GameEngine.PRICE_BOOSTER_FERTILIZER_GEMS,
                            coins = boardState.coins,
                            gems = boardState.gems,
                            iconBg = Color(0xFFDCFCE7),
                            iconContent = { BoosterIconIllustration("FERTILIZER") },
                            onBuyCoins = { onBuyBooster(BoosterType.FERTILIZER, false) },
                            onBuyGems = { onBuyBooster(BoosterType.FERTILIZER, true) }
                        )

                        ShopRowCard(shelf = true,
                            title = "Karta WILD (Joker)",
                            subtitle = "Łączy się z każdym warzywem na planszy (+1 poz.)",
                            cost = GameEngine.PRICE_WILD_CARD,
                            canAfford = boardState.coins >= GameEngine.PRICE_WILD_CARD,
                            iconBg = Color(0xFFEDE9FE),
                            iconContent = { ItemIllustration(artworkKey = "special_wild") },
                            onClick = onBuyWildCard
                        )

                        ShopRowCard(shelf = true,
                            title = "Super-Koszyk x3 (${GameEngine.X3_PACK_CHARGES} rzutów)",
                            subtitle = "${GameEngine.X3_PACK_CHARGES} darmowych rzutów poziomu 3–4 z koszyka",
                            cost = GameEngine.PRICE_X3_PACK,
                            canAfford = boardState.coins >= GameEngine.PRICE_X3_PACK,
                            iconBg = Color(0xFFFCE7F3),
                            iconContent = { GeneratorIllustration(generatorArtworkKey = theme.generatorArtworkKey) },
                            onClick = onBuyX3Pack
                        )

                        val lvl3 = theme.itemForLevel(3)
                        if (lvl3 != null) {
                            ShopRowCard(shelf = true,
                                title = "Świeża Dostawa (Poz. 3)",
                                subtitle = "Dodaje „${lvl3.name}” na planszę lub do plecaka",
                                cost = GameEngine.PRICE_SUPPLY_LVL3,
                                canAfford = boardState.coins >= GameEngine.PRICE_SUPPLY_LVL3,
                                iconBg = theme.palette.tileOpenLight,
                                iconContent = { ItemIllustration(artworkKey = lvl3.artworkKey) },
                                onClick = { onBuySupply(3, GameEngine.PRICE_SUPPLY_LVL3) }
                            )
                        }

                        val lvl4 = theme.itemForLevel(4)
                        if (lvl4 != null && (boardState.highestDiscoveredLevel >= 4 || boardState.coins >= GameEngine.PRICE_SUPPLY_LVL4)) {
                            ShopRowCard(shelf = true,
                                title = "Świeża Dostawa (Poz. 4)",
                                subtitle = "Dodaje „${lvl4.name}” na planszę lub do plecaka",
                                cost = GameEngine.PRICE_SUPPLY_LVL4,
                                canAfford = boardState.coins >= GameEngine.PRICE_SUPPLY_LVL4,
                                iconBg = theme.palette.tileOpenLight,
                                iconContent = { ItemIllustration(artworkKey = lvl4.artworkKey) },
                                onClick = { onBuySupply(4, GameEngine.PRICE_SUPPLY_LVL4) }
                            )
                        }
                    }
                } else if (selectedTab == 1) {
                    val backpackCost = GameEngine.upgradeCost(upgrades, UpgradeType.BACKPACK)
                    val backpackSubtitle = if (backpackCost != null) {
                        "Pojemność: ${upgrades.backpackCapacity} → ${upgrades.backpackCapacity + 2}"
                    } else {
                        "Maksymalna pojemność: ${upgrades.backpackCapacity} miejsc"
                    }
                    ShopRowCard(
                        title = "Większy Plecak",
                        subtitle = backpackSubtitle,
                        badgeText = "Poz. ${upgrades.backpackLevel}/${GameEngine.BACKPACK_UPGRADE_COSTS.size}",
                        cost = backpackCost,
                        canAfford = backpackCost != null && boardState.coins >= backpackCost,
                        disabledLabel = if (backpackCost == null) "MAKS" else null,
                        iconBg = Color(0xFFDBEAFE),
                        iconContent = { BackpackIllustration() },
                        onClick = { onBuyUpgrade(UpgradeType.BACKPACK) }
                    )

                    val basketCost = GameEngine.upgradeCost(upgrades, UpgradeType.BASKET)
                    ShopRowCard(
                        title = "Lepszy Koszyk",
                        subtitle = "Częstsze darmowe warzywa poz. 2 i 3",
                        badgeText = "Poz. ${upgrades.basketLevel}/${GameEngine.BASKET_UPGRADE_COSTS.size}",
                        cost = basketCost,
                        canAfford = basketCost != null && boardState.coins >= basketCost,
                        disabledLabel = if (basketCost == null) "MAKS" else null,
                        iconBg = Color(0xFFDCFCE7),
                        iconContent = { GeneratorIllustration(generatorArtworkKey = theme.generatorArtworkKey) },
                        onClick = { onBuyUpgrade(UpgradeType.BASKET) }
                    )

                    val pricingCost = GameEngine.upgradeCost(upgrades, UpgradeType.PRICING)
                    ShopRowCard(
                        title = "Lepszy Cennik",
                        subtitle = "+20% więcej monet za każde połączenie i zamówienie",
                        badgeText = "Poz. ${upgrades.pricingLevel}/${GameEngine.PRICING_UPGRADE_COSTS.size}",
                        cost = pricingCost,
                        canAfford = pricingCost != null && boardState.coins >= pricingCost,
                        disabledLabel = if (pricingCost == null) "MAKS" else null,
                        iconBg = Color(0xFFFEF3C7),
                        iconContent = { CoinIllustration() },
                        onClick = { onBuyUpgrade(UpgradeType.PRICING) }
                    )

                    val luckyCost = GameEngine.upgradeCost(upgrades, UpgradeType.LUCKY)
                    val luckyTargetKey = theme.items.lastOrNull()?.artworkKey ?: "special_wild"
                    ShopRowCard(
                        title = "Szczęśliwy Zbiór",
                        subtitle = "5% szansy na podwójny awans (+2 poz.) na poziom",
                        badgeText = "Poz. ${upgrades.luckyMergeLevel}/${GameEngine.LUCKY_UPGRADE_COSTS.size}",
                        cost = luckyCost,
                        canAfford = luckyCost != null && boardState.coins >= luckyCost,
                        disabledLabel = if (luckyCost == null) "MAKS" else null,
                        iconBg = Color(0xFFFDE68A),
                        iconContent = { ItemIllustration(artworkKey = luckyTargetKey) },
                        onClick = { onBuyUpgrade(UpgradeType.LUCKY) }
                    )
                } else {
                    if (onOpenInterior != null) {
                        GlossyPillButton(onClick = onOpenInterior, modifier = Modifier.fillMaxWidth(),
                            topColor = CasualColors.GreenTop, bottomColor = CasualColors.GreenBottom) {
                            CasualShadowText(if (LocalCafe.current) "Urządź kawiarnię" else if (LocalMarket.current) "Urządź stoisko" else "Urządź kwiaciarnię")
                        }
                    }
                    if (LocalCafe.current) {
                        CafeShelves(cozyProfile,boardState.coins,onBuyOrToggleDecoration)
                    }
                    CozyCatalog.decorations.forEach { decor ->
                        val isOwned = decor.id in cozyProfile.ownedDecorations
                        val isActive = decor.id in cozyProfile.activeDecorations
                        ShopRowCard(
                            title = decor.name,
                            subtitle = decor.description,
                            cost = if (isOwned) null else decor.cost,
                            canAfford = isOwned || boardState.coins >= decor.cost,
                            disabledLabel = when {
                                isOwned && isActive -> "Widoczne ✓"
                                isOwned -> "Ukryte"
                                else -> null
                            },
                            buttonTopColor = when {
                                !isOwned || isActive -> CasualColors.GreenTop
                                else -> Color(0xFF8A6546)
                            },
                            buttonBottomColor = when {
                                !isOwned || isActive -> CasualColors.GreenBottom
                                else -> Color(0xFF5D4029)
                            },
                            buttonEnabledOverride = if (isOwned) true else null,
                            iconBg = Color(0xFFFFF8E1),
                            iconContent = { DecorationIconIllustration(decorId = decor.id) },
                            onClick = { onBuyOrToggleDecoration(decor.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CafeShelves(profile: CozyProfileState, coins: Int, buy: (String) -> Unit) {
    var slot by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF174942))) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF60301A)).padding(vertical=9.dp),
            horizontalArrangement=Arrangement.SpaceEvenly) {
            CafeRoom.labels.forEachIndexed { index,label ->
                Text(label,Modifier.clickable { slot=index }.padding(3.dp),fontSize=11.sp,fontWeight=FontWeight.Bold,
                    color=if (slot==index) CasualColors.GoldLight else Color.White)
            }
        }
        CafeRoom.slots[slot].forEachIndexed { index,option ->
            val selected = CafeRoom.selected(profile.activeDecorations,slot)==option
            val owned = option.cost==0 || option.id in profile.ownedDecorations
            Row(Modifier.fillMaxWidth().padding(6.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.SpaceEvenly) {
                CafeSprite(slot*3+index,Modifier.size(78.dp),fixture=true)
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    Text(option.name,color=CasualColors.CreamLight,fontSize=13.sp,fontWeight=FontWeight.Bold)
                    GlossyPillButton(onClick={ buy(option.id) },enabled=!selected && (owned || coins>=option.cost),
                        topColor=CasualColors.GreenTop,bottomColor=CasualColors.GreenBottom) {
                        CasualShadowText(when {
                            selected -> "✓ Wybrano"
                            owned -> "Ustaw"
                            else -> "Kup • ${option.cost}"
                        },fontSize=12.sp)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(8.dp).background(Brush.verticalGradient(
                listOf(Color(0xFFFFCD75),Color(0xFFAE622E),Color(0xFF452311)))))
        }
    }
}

@Composable
private fun StripedAwning() {
    val index = com.example.warzywniak.data.MarketRoom.index(com.example.warzywniak.ui.artwork.LocalRoom.current,1)
    val color = listOf(Color(0xFF56891F),Color(0xFFC93625),Color(0xFF3068BF))[index]
    Canvas(Modifier.fillMaxWidth().height(35.dp)) {
        val w = size.width/10
        val h = size.height*.58f
        repeat(10) { i ->
            val x = i*w
            val cloth = if (i%2 == 0) color else Color(0xFFFFF1C5)
            drawRect(Brush.verticalGradient(listOf(cloth,androidx.compose.ui.graphics.lerp(cloth,Color.White,.29f),cloth),endY=h),Offset(x,0f),
                androidx.compose.ui.geometry.Size(w,h))
            drawArc(cloth,0f,180f,true,Offset(x,h*.30f),androidx.compose.ui.geometry.Size(w,h*1.4f))
        }
    }
}

@Composable
private fun ShopShelves(content: @Composable () -> Unit) {
    if (!LocalMarket.current) {
        content()
        return
    }
    Layout(content=content,modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFF602E0C),Color(0xFFA06532),Color(0xFF602E0C))))
        .padding(5.dp)) { children, constraints ->
        val gap = 6.dp.roundToPx()
        val columns = if (constraints.maxWidth >= 247.dp.roundToPx() && fontScale <= 1.25f) 2 else 1
        val width = (constraints.maxWidth-gap*(columns-1))/columns
        val rows = children.map { it.measure(androidx.compose.ui.unit.Constraints.fixedWidth(width)) }.chunked(columns)
        val heights = rows.map { row -> row.maxOf { it.height } }
        layout(constraints.maxWidth,heights.sum()+gap*(rows.size-1).coerceAtLeast(0)) {
            var y = 0
            rows.forEachIndexed { i,row ->
                row.forEachIndexed { j,card -> card.placeRelative(j*(width+gap), y+heights[i]-card.height) }
                y += heights[i]+gap
            }
        }
    }
}

@Composable
private fun MarketOffer(title: String, subtitle: String, icon: @Composable () -> Unit,
                        owned: Int? = null, actions: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(if (LocalNight.current) Color(0xFFE0E9D3)
        else Color(0xFFFFF3D9),RoundedCornerShape(11.dp))
        .border(1.dp,CasualColors.GoldMain,RoundedCornerShape(11.dp)).padding(5.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(47.dp)) { icon() }
        Text(title, fontSize=12.sp,lineHeight=14.sp,fontWeight=FontWeight.Black,
            textAlign=TextAlign.Center,color=CasualColors.DarkWoodOutline)
        if (owned != null) Text("Masz: $owned",fontSize=10.sp,color=CasualColors.DarkWoodOutline)
        Text(subtitle,fontSize=10.sp,lineHeight=12.sp,textAlign=TextAlign.Center,color=CasualColors.DarkWoodOutline)
        actions()
    }
}

@Composable
private fun BoosterShopCard(
    title: String,
    subtitle: String,
    ownedCount: Int,
    coinCost: Int,
    gemCost: Int,
    coins: Int,
    gems: Int,
    iconBg: Color,
    iconContent: @Composable () -> Unit,
    onBuyCoins: () -> Unit,
    onBuyGems: () -> Unit
) {
    val prices: @Composable () -> Unit = {
        GlossyPillButton(
            onClick = onBuyCoins,
            enabled = coins >= coinCost,
            topColor = CasualColors.GreenTop,
            bottomColor = CasualColors.GreenBottom,
            borderColor = CasualColors.GoldLight,
            cornerRadius = 9.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp)) {
                    CoinIllustration()
                }
                Spacer(modifier = Modifier.width(3.dp))
                CasualShadowText(text = "$coinCost", fontSize = 10.5.sp)
            }
        }
        GlossyPillButton(
            onClick = onBuyGems,
            enabled = gems >= gemCost,
            topColor = CasualColors.BlueTop,
            bottomColor = CasualColors.BlueBottom,
            borderColor = Color(0xFFB3E5FC),
            cornerRadius = 9.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp)) {
                    GemIllustration()
                }
                Spacer(modifier = Modifier.width(3.dp))
                CasualShadowText(text = "$gemCost", fontSize = 10.5.sp)
            }
        }
    }
    if (LocalMarket.current) return MarketOffer(title,subtitle,iconContent,ownedCount) {
        Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) { prices() }
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (LocalNight.current) Color(0xFFD4E5F0) else Color(0xFFFFF3D9),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.3.dp, CasualColors.GoldMain, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(51.dp)
                    .background(Brush.radialGradient(listOf(iconBg,Color.Transparent)))
                    .padding(1.dp)
            ) {
                iconContent()
            }

            Spacer(modifier = Modifier.width(9.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CasualColors.DarkWoodOutline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CasualColors.WoodDark)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "Masz: $ownedCount",
                            color = CasualColors.GoldLight,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = Color(0xFF6D4C41),
                    lineHeight = 13.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { prices() }
        }
    }
}

@Composable
private fun ShopRowCard(
    title: String,
    subtitle: String,
    cost: Int?,
    canAfford: Boolean,
    iconBg: Color,
    iconContent: @Composable () -> Unit,
    shelf: Boolean = false,
    badgeText: String? = null,
    disabledLabel: String? = null,
    buttonTopColor: Color = CasualColors.GreenTop,
    buttonBottomColor: Color = CasualColors.GreenBottom,
    buttonEnabledOverride: Boolean? = null,
    onClick: () -> Unit
) {
    val isButtonEnabled = buttonEnabledOverride ?: (canAfford && cost != null)
    if (LocalMarket.current && shelf && cost != null) {
        return MarketOffer(title,subtitle,iconContent) {
            GlossyPillButton(onClick=onClick,enabled=isButtonEnabled,topColor=buttonTopColor,bottomColor=buttonBottomColor,
                contentPadding=PaddingValues(horizontal=12.dp,vertical=5.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Box(Modifier.size(15.dp)) { CoinIllustration() }
                    CasualShadowText(" $cost",fontSize=12.sp)
                }
            }
        }
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (LocalNight.current) Color(0xFFD4E5F0) else Color(0xFFFFF3D9),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.3.dp,
                color = if (canAfford) CasualColors.GoldMain else CasualColors.WoodMedium.copy(alpha = 0.28f),
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(51.dp)
                    .background(Brush.radialGradient(listOf(iconBg,Color.Transparent)))
                    .padding(1.dp)
            ) {
                iconContent()
            }

            Spacer(modifier = Modifier.width(9.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CasualColors.DarkWoodOutline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badgeText != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CasualColors.WoodDark)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = badgeText,
                                color = CasualColors.GoldLight,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = Color(0xFF6D4C41),
                    lineHeight = 13.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            GlossyPillButton(
                onClick = onClick,
                enabled = isButtonEnabled,
                topColor = buttonTopColor,
                bottomColor = buttonBottomColor,
                borderColor = CasualColors.GoldLight,
                cornerRadius = 11.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
            ) {
                if (disabledLabel != null || cost == null) {
                    CasualShadowText(
                        text = disabledLabel ?: "MAKS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(13.dp)) {
                            CoinIllustration()
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        CasualShadowText(
                            text = "$cost",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsDialog(
    cozyProfile: CozyProfileState,
    onClaimAchievement: (String) -> Unit,
    onSaveCustomLoveNote: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val unlocked = cozyProfile.unlockedAchievements
    val claimed = cozyProfile.claimedAchievements
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddNote by remember { mutableStateOf(false) }
    var noteDraft by remember(cozyProfile.customLoveNote) { mutableStateOf(cozyProfile.customLoveNote) }

    CasualDialogShell(
        title = "Osiągnięcia i Wspomnienia",
        onDismiss = onDismiss,
        headerLeadingIcon = {
            Box(modifier = Modifier.size(26.dp)) {
                TrophyIconIllustration()
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 2 zakładki: Osiągnięcia 🏆 | Wspomnienia ❤️
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CasualColors.WoodDark)
                    .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(14.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf("Osiągnięcia 🏆", "Wspomnienia ❤️")
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(
                                        if (idx == 1) listOf(Color(0xFFEC407A), Color(0xFFAD1457))
                                        else listOf(CasualColors.AmberTop, CasualColors.AmberBottom)
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { selectedTab = idx }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CasualShadowText(
                            text = label,
                            color = if (selected) Color.White else CasualColors.CreamDark,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedTab == 0) {
                // Pasek postępu odblokowań
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.verticalGradient(if (LocalNight.current) listOf(Color(0xFF236782), Color(0xFF10304A))
                                else listOf(Color(0xFFAB602D), Color(0xFF663115))))
                        .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CasualShadowText(
                        text = "Odblokowano: ${unlocked.size}/${CozyCatalog.achievements.size}",
                        color = CasualColors.GoldLight,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CozyCatalog.achievements.forEach { ach ->
                        val isUnlocked = ach.id in unlocked
                        val isClaimed = ach.id in claimed
                        val isClaimable = isUnlocked && !isClaimed

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isClaimable -> Color(0xFFECFDF5)
                                isClaimed -> Color(0xFFFFFBEB)
                                else -> Color(0xFFF5ECE0)
                            },
                            shadowElevation = if (isClaimable) 4.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isClaimable) 2.dp else 1.2.dp,
                                    color = when {
                                        isClaimable -> CasualColors.GreenMid
                                        isClaimed -> CasualColors.GoldMain
                                        else -> CasualColors.WoodMedium.copy(alpha = 0.30f)
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ach.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CasualColors.DarkWoodOutline,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = ach.description,
                                        fontSize = 11.sp,
                                        color = Color(0xFF5D4037),
                                        lineHeight = 14.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFFF3CD))
                                            .border(1.dp, CasualColors.GoldMain, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (ach.rewardType == AchievementRewardType.COINS) {
                                            Box(modifier = Modifier.size(12.dp)) {
                                                CoinIllustration()
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "+${ach.rewardCoins} monet",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CasualColors.DarkWoodOutline
                                            )
                                        } else {
                                            Box(modifier = Modifier.size(12.dp)) {
                                                ItemIllustration(artworkKey = "special_wild")
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Karta WILD",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF5B21B6)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                when {
                                    isClaimable -> {
                                        GlossyPillButton(
                                            onClick = { onClaimAchievement(ach.id) },
                                            topColor = CasualColors.GreenTop,
                                            bottomColor = CasualColors.GreenBottom,
                                            borderColor = CasualColors.GoldLight,
                                            cornerRadius = 11.dp,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            CasualShadowText(
                                                text = "Odbierz!",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    isClaimed -> {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFFDCFCE7))
                                                .border(1.2.dp, CasualColors.GreenMid, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 8.dp, vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Odebrano ✓",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF166534)
                                            )
                                        }
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFFE7D3B1))
                                                .border(1.dp, CasualColors.WoodMedium.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                                .padding(horizontal = 8.dp, vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Zablokowane",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF7B5A3E)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Pudełko Wspomnień ❤️
                val poolSize = maxOf(
                    CozyCatalog.defaultLoveNotes.size + cozyProfile.customLoveNotes.size,
                    cozyProfile.unlockedLoveNotes.size
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF9E1F4F), Color(0xFF6B1033))))
                        .border(1.5.dp, Color(0xFFFF80AB), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CasualShadowText(
                        text = "Odkryte liściki: ${cozyProfile.unlockedLoveNotes.size} / $poolSize ❤️",
                        color = Color(0xFFFFE4EC),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (cozyProfile.unlockedLoveNotes.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFFF5F8),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, Color(0xFFF48FB1), RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFEC407A),
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Twoje Pudełko Wspomnień czeka!",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF880E4F),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Realizuj zamówienia ze specjalnym serduszkiem ❤️ (pojawiają się co 5 zleceń), aby zbierać tu kolejne miłosne liściki.",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF6D4C41),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    } else {
                        cozyProfile.unlockedLoveNotes.asReversed().forEachIndexed { idx, note ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFF7FA),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.3.dp, Color(0xFFF48FB1), RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = Color(0xFFEC407A),
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Wspomnienie #${cozyProfile.unlockedLoveNotes.size - idx}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFAD1457)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = note,
                                            fontSize = 12.sp,
                                            color = CasualColors.DarkWoodOutline,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Szybkie dodanie własnej dedykacji z Pudełka Wspomnień
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF0F5),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.2.dp, Color(0xFFF48FB1), RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAddNote = !showAddNote },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Dodaj lub edytuj własną dedykację ❤️",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF880E4F)
                                )
                                Icon(
                                    imageVector = if (showAddNote) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF880E4F),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            AnimatedVisibility(visible = showAddNote) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = noteDraft,
                                        onValueChange = { noteDraft = it },
                                        placeholder = {
                                            Text(text = "Np. Szczęśliwej podróży, Kochanie! ❤️", fontSize = 11.5.sp)
                                        },
                                        minLines = 2,
                                        maxLines = 4,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = CasualColors.DarkWoodOutline,
                                            unfocusedTextColor = CasualColors.DarkWoodOutline,
                                            focusedBorderColor = Color(0xFFD81B60),
                                            unfocusedBorderColor = Color(0xFFF48FB1),
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    GlossyPillButton(
                                        onClick = {
                                            onSaveCustomLoveNote(noteDraft)
                                            showAddNote = false
                                        },
                                        topColor = Color(0xFFEC407A),
                                        bottomColor = Color(0xFFAD1457),
                                        borderColor = CasualColors.GoldLight,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        CasualShadowText(text = "Zapisz dedykację", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ObstacleLegendRow(
    obstacle: TileObstacle,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFEEE0CB))
                .border(1.dp, CasualColors.GoldMain.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(3.dp)
        ) {
            ObstacleIllustration(obstacleName = obstacle.name)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CasualColors.DarkWoodOutline
            )
            Text(
                text = desc,
                fontSize = 10.5.sp,
                color = Color(0xFF5D4037),
                lineHeight = 13.5.sp
            )
        }
    }
}

@Composable
fun BubbleOfferDialog(
    theme: ThemeConfig,
    bubbleLevel: Int,
    movesLeft: Int,
    coins: Int,
    onBuyBubble: () -> Unit,
    onPopFree: () -> Unit,
    onDismiss: () -> Unit
) {
    val item = theme.itemForLevel(bubbleLevel) ?: return
    val buyCost = GameEngine.bubbleBuyCost(bubbleLevel)
    val canAfford = coins >= buyCost

    CasualDialogShell(
        title = "Magiczna Bańka",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.fillMaxWidth(0.76f).aspectRatio(1f)) {
                    ItemIllustration(artworkKey = item.artworkKey)
                }
                Canvas(modifier = Modifier.matchParentSize()) {
                    val r = size.minDimension * 0.48f
                    val c = Offset(size.width * 0.5f, size.height * 0.5f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x26FFFFFF),
                                Color(0x4580DEEA),
                                Color(0x55F48FB1),
                                Color(0x8CE0F7FA)
                            ),
                            center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                            radius = (r * 1.25f).coerceAtLeast(1f)
                        ),
                        radius = r,
                        center = c
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xEEFFFFFF), Color(0xCC67E8F9), Color(0xCCF48FB1))
                        ),
                        radius = r,
                        center = c,
                        style = Stroke(width = 3.5f)
                    )
                    drawArc(
                        color = Color(0xDDFFFFFF),
                        startAngle = 205f,
                        sweepAngle = 72f,
                        useCenter = false,
                        topLeft = Offset(c.x - r * 0.74f, c.y - r * 0.74f),
                        size = Size(r * 1.48f, r * 1.48f),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = Color(0xCCFFFFFF),
                        radius = r * 0.11f,
                        center = Offset(c.x + r * 0.42f, c.y + r * 0.38f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${item.name} • Poziom ${item.level}",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CasualColors.DarkWoodOutline,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE0F7FA))
                    .border(1.2.dp, Color(0xFF0891B2), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Pozostałe ruchy: $movesLeft",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0E7490)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            GlossyPillButton(
                onClick = onBuyBubble,
                enabled = canAfford,
                topColor = CasualColors.GreenTop,
                bottomColor = CasualColors.GreenBottom,
                borderColor = CasualColors.GoldLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(16.dp)) {
                        CoinIllustration()
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    CasualShadowText(
                        text = "Zatrzymaj ($buyCost monet)",
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            GlossyPillButton(
                onClick = onPopFree,
                topColor = CasualColors.AmberTop,
                bottomColor = CasualColors.AmberBottom,
                borderColor = CasualColors.GoldLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                CasualShadowText(
                    text = "Przebij za darmo (+${GameEngine.BUBBLE_FREE_POP_COINS} monet)",
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun LoveNoteDialog(
    noteText: String,
    onDismiss: () -> Unit
) {
    val night = LocalNight.current
    val trim = if (night) listOf(Color(0xFF326384), Color(0xFF103454), Color(0xFF062037))
        else listOf(Color(0xFFFFCF85),Color(0xFFC0773B),Color(0xFF83421F))
    val paper = if (night) listOf(Color(0xFFE1EAFB),Color(0xFFB6CEE1))
        else listOf(Color(0xFFFFF8E7),Color(0xFFFFDBA0))
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 400.dp)
                .shadow(18.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF4A1228))
                .padding(2.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFD1DC), Color(0xFFFF80AB), Color(0xFFF48FB1))))
                .padding(2.5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(trim))
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(paper))
                    .border(1.5.dp, Color(0xFFF48FB1), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF4A1228))
                        .padding(1.5.dp)
                        .clip(RoundedCornerShape(12.5.dp))
                        .background(Color(0xFFFF80AB))
                        .padding(1.5.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFAD1457), Color(0xFF6A0F39)))),
                    contentAlignment = Alignment.Center
                ) {
                    BoutiqueSprite(37, Modifier.align(Alignment.CenterStart).size(32.dp))
                    CasualShadowText(
                        text = "Wyjątkowa wiadomość ❤️",
                        color = Color(0xFFFFF5F8),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFE4EC))
                        .border(2.5.dp, Color(0xFFFF80AB), CircleShape)
                        .padding(4.dp)
                ) {
                    CustomerAvatarIllustration(avatarKey = "cust_love")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFFBF4),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFFF48FB1), RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = "„$noteText”",
                        fontSize = 13.5.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF4A1228),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF80AB), Color(0xFFEC407A))))
                        .border(1.2.dp, CasualColors.GoldLight, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    CasualShadowText(
                        text = "Bonus ×2 monet + darmowy rzut x3!",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                GlossyPillButton(
                    onClick = onDismiss,
                    topColor = Color(0xFFEC407A),
                    bottomColor = Color(0xFFAD1457),
                    borderColor = CasualColors.GoldLight,
                    modifier = Modifier.fillMaxWidth(0.75f)
                ) {
                    CasualShadowText(text = "Dziękuję! ❤️", fontSize = 14.5.sp)
                }
            }
        }
    }
}

@Composable
private fun WheelReward(prize: WheelPrizeType, modifier: Modifier) {
    val sprite = when (prize) {
        WheelPrizeType.COINS_100, WheelPrizeType.COINS_250_JACKPOT -> 12
        WheelPrizeType.ENERGY_25 -> 18
        WheelPrizeType.GEMS_3 -> 13
        WheelPrizeType.BOOSTER_SHOVEL -> 15
        WheelPrizeType.BOOSTER_WATERING -> 16
        WheelPrizeType.BOOSTER_FERTILIZER -> 17
        WheelPrizeType.WILD_CARD -> null
    }
    val amount = when (prize) {
        WheelPrizeType.COINS_100 -> "100"
        WheelPrizeType.COINS_250_JACKPOT -> "250"
        WheelPrizeType.ENERGY_25 -> "25"
        WheelPrizeType.GEMS_3 -> "3"
        else -> null
    }
    Column(modifier.semantics { contentDescription = wheelPrizeResultDescription(prize) },
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (sprite != null) BoutiqueSprite(sprite, Modifier.size(if (amount != null) 23.dp else 30.dp))
        else ItemIllustration("special_wild", Modifier.size(28.dp))
        if (amount != null) CasualShadowText(amount, fontSize = 11.sp,
            fontWeight = FontWeight.Black, modifier = Modifier.clip(RoundedCornerShape(6.dp))
                .background(Color(0xAA281109)).padding(horizontal = 4.dp))
    }
}

private fun wheelPrizeResultDescription(prize: WheelPrizeType): String = when (prize) {
    WheelPrizeType.COINS_100 -> "+100 monet!"
    WheelPrizeType.ENERGY_25 -> "+25 Energii!"
    WheelPrizeType.GEMS_3 -> "+3 diamenty!"
    WheelPrizeType.BOOSTER_SHOVEL -> "+1 Łopatka!"
    WheelPrizeType.BOOSTER_WATERING -> "+1 Konewka!"
    WheelPrizeType.BOOSTER_FERTILIZER -> "+1 Nawóz!"
    WheelPrizeType.WILD_CARD -> "Karta WILD!"
    WheelPrizeType.COINS_250_JACKPOT -> "JACKPOT! +250 monet!"
}

@Composable
fun WheelOfFortuneDialog(
    coins: Int,
    gems: Int,
    freeWheelSpins: Int,
    lastPrize: WheelPrizeType?,
    lastSliceIndex: Int?,
    spinNonce: Long,
    onSpinFree: () -> Unit,
    onSpinCoins: () -> Unit,
    onSpinGems: () -> Unit,
    onDismiss: () -> Unit
) {
    val wheelRotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var settledPrize by remember { mutableStateOf<WheelPrizeType?>(null) }

    LaunchedEffect(spinNonce) {
        if (spinNonce > 0L && lastSliceIndex != null) {
            isSpinning = true
            settledPrize = null
            val targetMod = (360f - (lastSliceIndex * 45f + 22.5f)).mod(360f)
            val currentMod = wheelRotation.value.mod(360f)
            val delta = (targetMod - currentMod).mod(360f)
            val targetAngle = wheelRotation.value + 5f * 360f + delta
            try {
                wheelRotation.animateTo(
                    targetValue = targetAngle,
                    animationSpec = tween(
                        durationMillis = 3000,
                        easing = CubicBezierEasing(0.12f, 0.85f, 0.22f, 1f)
                    )
                )
            } finally {
                isSpinning = false
                settledPrize = lastPrize
            }
        }
    }

    val sliceColors = remember {
        listOf(
            Color(0xFFFF5252),
            Color(0xFFFFB300),
            Color(0xFF4CAF50),
            Color(0xFF29B6F6),
            Color(0xFFAB47BC),
            Color(0xFFFF7043),
            Color(0xFF26C6DA),
            Color(0xFFEC407A)
        )
    }
    CasualDialogShell(
        title = "Koło Fortuny",
        onDismiss = onDismiss,
        headerLeadingIcon = {
            Box(modifier = Modifier.size(26.dp)) {
                FortuneWheelIconIllustration()
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(250.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.radialGradient(listOf(Color(0xFF458999),Color(0xFF133454))))
                    .border(2.dp,CasualColors.GoldDark,RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                BoutiqueSprite(37, Modifier.align(Alignment.BottomStart).size(46.dp))
                BoutiqueSprite(37, Modifier.align(Alignment.BottomEnd).size(46.dp))
                Canvas(modifier = Modifier.size(244.dp)) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w * 0.50f, h * 0.53f)
                    val outerR = w * 0.43f
                    val innerR = outerR * 0.84f
                    val rimWidth = outerR - innerR
                    val outline = CasualColors.DarkWoodOutline

                    drawOval(
                        color = Color(0x2E3B1D0A),
                        topLeft = Offset(w * 0.14f, h * 0.88f),
                        size = Size(w * 0.72f, h * 0.10f)
                    )

                    rotate(degrees = wheelRotation.value, pivot = center) {
                        val arcTopLeft = Offset(center.x - innerR, center.y - innerR)
                        val arcSize = Size(innerR * 2f, innerR * 2f)

                        for (i in 0 until 8) {
                            val startDeg = -90f + i * 45f
                            drawArc(
                                brush = Brush.radialGradient(
                                    listOf(Color(0xFFFFE6AC),sliceColors[i],
                                        androidx.compose.ui.graphics.lerp(sliceColors[i],Color.Black,.3f)),
                                    center = center, radius = innerR
                                ),
                                startAngle = startDeg,
                                sweepAngle = 45f,
                                useCenter = true,
                                topLeft = arcTopLeft,
                                size = arcSize
                            )
                        }

                        for (i in 0 until 8) {
                            val rad = ((-90f + i * 45f) * PI / 180.0).toFloat()
                            drawLine(
                                color = outline,
                                start = center,
                                end = Offset(center.x + cos(rad) * innerR, center.y + sin(rad) * innerR),
                                strokeWidth = 2.6f
                            )
                        }

                    }

                    // Złota obręcz koła + lampki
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
                    drawCircle(outline, radius = outerR, center = center, style = Stroke(3.2f))
                    drawCircle(outline, radius = innerR, center = center, style = Stroke(2.4f))

                    val dotOrbit = (outerR + innerR) * 0.5f
                    for (i in 0 until 24) {
                        val rad = ((i * 15f + 7.5f) * PI / 180.0).toFloat()
                        val bulb = Offset(center.x + cos(rad) * dotOrbit, center.y + sin(rad) * dotOrbit)
                        val r = rimWidth * .225f
                        drawCircle(Color(0xFF9F5316), r * 1.21f, bulb)
                        drawCircle(Brush.radialGradient(listOf(Color.White,Color(0xFFFFF2A5),
                            Color(0xFFFBA81E)),bulb - Offset(r*.28f,r*.28f),r*1.35f),r,bulb)
                    }

                    // Środkowa piasta
                    val hubR = w * 0.105f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFCA28), Color(0xFFD97706)),
                            center = Offset(center.x - hubR * 0.25f, center.y - hubR * 0.25f),
                            radius = hubR * 1.3f
                        ),
                        radius = hubR,
                        center = center
                    )
                    drawCircle(outline, radius = hubR, center = center, style = Stroke(2.8f))

                    // Czerwono-złoty wskaźnik u góry na godzinie 12
                    val pointer = Path().apply {
                        moveTo(w * 0.43f, h * 0.03f)
                        lineTo(w * 0.57f, h * 0.03f)
                        lineTo(w * 0.50f, h * 0.155f)
                        close()
                    }
                    drawPath(
                        pointer,
                        brush = Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFE53935), Color(0xFFB71C1C)))
                    )
                    drawPath(pointer, color = outline, style = Stroke(2.8f, join = StrokeJoin.Round))
                }
                // Keep labels upright as their centers orbit the same pivot as the painted wedges.
                WheelPrizeType.entries.forEachIndexed { index, prize ->
                    WheelReward(prize, Modifier.graphicsLayer {
                        val angle = (wheelRotation.value + index * 45f + 22.5f) * PI / 180
                        translationX = 61.dp.toPx() * sin(angle).toFloat()
                        translationY = 7.32.dp.toPx() - 61.dp.toPx() * cos(angle).toFloat()
                    })
                }
                if (LocalCafe.current) CafeSprite(15,Modifier.offset(y = 7.dp).size(50.dp))
                else BoutiqueSprite(12, Modifier.offset(y = 7.dp).size(45.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!isSpinning && settledPrize != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(CasualColors.GreenTop, CasualColors.GreenBottom)))
                        .border(1.5.dp, CasualColors.GoldLight, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CasualShadowText(
                        text = "Wygrana: ${wheelPrizeResultDescription(settledPrize!!)}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else if (isSpinning) {
                Text(
                    text = "Koło się kręci...",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CasualColors.WoodDark
                )
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Text(
                    text = "Zakręć i wygraj monety, energię, diamenty lub boostery!",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF5D4037),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (freeWheelSpins > 0) {
                GlossyPillButton(
                    onClick = onSpinFree,
                    enabled = !isSpinning,
                    topColor = CasualColors.GreenTop,
                    bottomColor = CasualColors.GreenBottom,
                    borderColor = CasualColors.GoldLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CasualShadowText(
                        text = "Zakręć za darmo ($freeWheelSpins)",
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlossyPillButton(
                    onClick = onSpinCoins,
                    enabled = !isSpinning && coins >= GameEngine.WHEEL_COIN_COST,
                    topColor = CasualColors.AmberTop,
                    bottomColor = CasualColors.AmberBottom,
                    borderColor = CasualColors.GoldLight,
                    modifier = Modifier.weight(1f)
                ) {
                    CasualShadowText(
                        text = "Zakręć (${GameEngine.WHEEL_COIN_COST} 🪙)",
                        fontSize = 12.sp
                    )
                }

                GlossyPillButton(
                    onClick = onSpinGems,
                    enabled = !isSpinning && gems >= GameEngine.WHEEL_GEM_COST,
                    topColor = CasualColors.BlueTop,
                    bottomColor = CasualColors.BlueBottom,
                    borderColor = Color(0xFFB3E5FC),
                    modifier = Modifier.weight(1f)
                ) {
                    CasualShadowText(
                        text = "Zakręć (${GameEngine.WHEEL_GEM_COST} 💎)",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EnergyRefillDialog(
    energy: Int,
    maxEnergy: Int,
    coins: Int,
    gems: Int,
    freeWheelSpins: Int,
    lastEnergyTimestampMs: Long = 0L,
    onRefillCoins: () -> Unit,
    onRefillGems: () -> Unit,
    onOpenWheel: () -> Unit,
    onDismiss: () -> Unit
) {
    val fillFraction = (energy.toFloat() / maxEnergy.coerceAtLeast(1)).coerceIn(0f, 1f)
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(energy, maxEnergy, lastEnergyTimestampMs) {
        if (energy < maxEnergy) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }
    val remainingSec = if (energy < maxEnergy) {
        val elapsedSinceAnchor = if (lastEnergyTimestampMs > 0L) {
            (nowMs - lastEnergyTimestampMs).coerceAtLeast(0L)
        } else {
            0L
        }
        val remMs = GameEngine.ENERGY_REGEN_INTERVAL_MS - (elapsedSinceAnchor % GameEngine.ENERGY_REGEN_INTERVAL_MS)
        ((remMs + 999L) / 1000L).coerceIn(1L, GameEngine.ENERGY_REGEN_INTERVAL_MS / 1000L)
    } else {
        0L
    }

    CasualDialogShell(
        title = "Energia",
        onDismiss = onDismiss,
        headerLeadingIcon = {
            Box(modifier = Modifier.size(26.dp)) {
                EnergyBoltIllustration()
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFFFFDE7), Color(0xFFFFE082), Color(0xFFFFB300))
                        )
                    )
                    .border(2.dp, CasualColors.DarkWoodOutline, CircleShape)
                    .padding(12.dp)
            ) {
                EnergyBoltIllustration()
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Energia: $energy/$maxEnergy (regeneruje się +1 co 20s offline)",
                color = CasualColors.DarkWoodOutline,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            if (energy < maxEnergy) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = String.format(Locale.US, "Następna +1 ⚡ za 00:%02d", remainingSec),
                    color = Color(0xFF1D4ED8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF4A2511))
                    .border(1.2.dp, CasualColors.GoldMain, RoundedCornerShape(6.dp))
            ) {
                if (fillFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fillFraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(CasualColors.AmberTop, CasualColors.GoldLight)
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (freeWheelSpins > 0) {
                GlossyPillButton(
                    onClick = onOpenWheel,
                    topColor = Color(0xFFA855F7),
                    bottomColor = Color(0xFF5B21B6),
                    borderColor = CasualColors.GoldLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CasualShadowText(
                        text = "Odbierz z Koła Fortuny!",
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            GlossyPillButton(
                onClick = onRefillCoins,
                enabled = coins >= GameEngine.ENERGY_REFILL_COINS_COST && energy < maxEnergy,
                topColor = CasualColors.GreenTop,
                bottomColor = CasualColors.GreenBottom,
                borderColor = CasualColors.GoldLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(16.dp)) {
                        CoinIllustration()
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    CasualShadowText(
                        text = "+25 Energii za ${GameEngine.ENERGY_REFILL_COINS_COST} monet",
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            GlossyPillButton(
                onClick = onRefillGems,
                enabled = gems >= GameEngine.ENERGY_REFILL_GEMS_COST && energy < 100,
                topColor = CasualColors.BlueTop,
                bottomColor = CasualColors.BlueBottom,
                borderColor = Color(0xFFB3E5FC),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(16.dp)) {
                        GemIllustration()
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    CasualShadowText(
                        text = "Pełna Energia (+50) za ${GameEngine.ENERGY_REFILL_GEMS_COST} diamenty",
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StageChapterMapDialog(
    onReplay: (Int) -> Unit,
    currentStageIndex: Int,
    stageStars: Map<Int, Int>,
    totalStarsEarned: Int,
    onOpenThemePicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val currentStageNum = (currentStageIndex + 1).coerceIn(1, GameEngine.TOTAL_STAGES)
    val backfilledPreviousStars = (1 until currentStageNum).sumOf { stageStars[it] ?: 3 }
    val currentOrHigherStars = stageStars.filterKeys { it >= currentStageNum }.values.sum()
    val totalStars = maxOf(
        GameEngine.totalStarsFromMap(stageStars, totalStarsEarned),
        backfilledPreviousStars + currentOrHigherStars
    )

    CasualDialogShell(
        title = "Mapa • powtórz ukończony etap",
        onDismiss = onDismiss,
        headerLeadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Map,
                contentDescription = null,
                tint = CasualColors.GoldLight,
                modifier = Modifier.size(24.dp)
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(if (LocalNight.current) listOf(Color(0xFF236782), Color(0xFF10304A))
                                else listOf(Color(0xFFAB602D), Color(0xFF663115))))
                    .border(1.5.dp, CasualColors.GoldMain, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                CasualShadowText(
                    text = "Etap $currentStageNum/${GameEngine.TOTAL_STAGES} • Gwiazdki: ★ $totalStars / ${GameEngine.TOTAL_STAGES * 3}",
                    color = CasualColors.GoldLight,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                GameEngine.chapters.forEach { chapter ->
                    val isCurrent = currentStageNum in chapter.startStageNumber..chapter.endStageNumber
                    val isCompleted = currentStageNum > chapter.endStageNumber
                    val isUnlocked = currentStageNum >= chapter.startStageNumber

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isCurrent -> Color(0xFFFFFBEB)
                            isCompleted -> Color(0xFFECFDF5)
                            else -> Color(0xFFF5ECE0)
                        },
                        shadowElevation = if (isCurrent) 4.dp else 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isCurrent) 2.dp else 1.2.dp,
                                color = when {
                                    isCurrent -> CasualColors.GoldLight
                                    isCompleted -> CasualColors.GreenMid
                                    else -> CasualColors.WoodMedium.copy(alpha = 0.35f)
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${chapter.id}. ${chapter.title} (Etapy ${chapter.startStageNumber}–${chapter.endStageNumber})",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CasualColors.DarkWoodOutline
                                    )
                                    Text(
                                        text = chapter.perkDescription,
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF5D4037)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isCurrent -> CasualColors.AmberBottom
                                                isCompleted -> CasualColors.GreenBottom
                                                else -> Color(0xFFD7C2A3)
                                            }
                                        )
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = when {
                                            isCurrent -> "AKTUALNY"
                                            isCompleted -> "UKOŃCZONO"
                                            else -> "WKRÓTCE"
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isUnlocked) Color.White else Color(0xFF6D4C41)
                                    )
                                }
                            }

                            val stages = (chapter.startStageNumber..chapter.endStageNumber).toList()
                            stages.chunked(5).forEach { rowStages ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    rowStages.forEach { stNum ->
                                        val recordedStars = stageStars[stNum]
                                            ?: if (stNum < currentStageNum) 3 else 0
                                        val isCurStage = stNum == currentStageNum
                                        val isDoneStage = stNum < currentStageNum || recordedStars > 0
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable(enabled = isDoneStage) { onReplay(stNum - 1) }
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        isCurStage -> CasualColors.GoldLight
                                                        isDoneStage -> Color(0xFFDCFCE7)
                                                        else -> Color(0xFFE7D3B1)
                                                    }
                                                )
                                                .border(
                                                    width = if (isCurStage) 1.5.dp else 1.dp,
                                                    color = if (isCurStage) CasualColors.DarkWoodOutline else CasualColors.GoldMain.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "$stNum",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black,
                                                color = CasualColors.DarkWoodOutline
                                            )
                                            val starLine = when (recordedStars) {
                                                3 -> "★★★"
                                                2 -> "★★☆"
                                                1 -> "★☆☆"
                                                else -> if (isCurStage) "▶" else "☆☆☆"
                                            }
                                            Text(
                                                text = starLine,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (recordedStars > 0 || isCurStage) Color(0xFFB45309) else Color(0xFF8D6E63)
                                            )
                                        }
                                    }
                                    repeat(5 - rowStages.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            GlossyPillButton(
                onClick = onOpenThemePicker,
                topColor = CasualColors.BlueTop,
                bottomColor = CasualColors.BlueBottom,
                borderColor = Color(0xFFB3E5FC),
                modifier = Modifier.fillMaxWidth()
            ) {
                CasualShadowText(text = "Zmień świat gry (4 plansze)", fontSize = 13.sp)
            }
        }
    }
}
