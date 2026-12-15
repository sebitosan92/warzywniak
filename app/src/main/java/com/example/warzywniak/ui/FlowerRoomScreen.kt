package com.example.warzywniak.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warzywniak.data.FlowerRoom
import com.example.warzywniak.data.MarketRoom
import com.example.warzywniak.data.CafeRoom
import com.example.warzywniak.data.CafeEvening
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.ui.artwork.*
import com.example.warzywniak.ui.components.*
import com.example.warzywniak.viewmodel.GameUiState
import com.example.warzywniak.viewmodel.GameViewModel

private val furniture = listOf(listOf(3,38,39),listOf(40,41,42),listOf(43,44,48),listOf(45,46,47))

fun roomIcon(active: Set<String>, slot: Int): Int =
    furniture[slot][FlowerRoom.slots[slot].indexOf(FlowerRoom.selected(active, slot))]

@Composable
fun LightingPicker(state: String, onChange: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf("auto" to "Auto", "day" to "Dzień", "night" to "Noc").forEach { (key,title) ->
            val selected = state == key
            GlossyPillButton(onClick = { onChange(key) },
                topColor = if (selected) CasualColors.GreenTop else CasualColors.WoodMedium,
                bottomColor = if (selected) CasualColors.GreenBottom else CasualColors.WoodDeep,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
                CasualShadowText(title, fontSize = 12.sp)
            }
        }
    }
}

@Composable
internal fun FlowerRoomScreen(state: GameUiState, vm: GameViewModel, exit: () -> Unit) {
    BackHandler { exit() }
    var slot by rememberSaveable { mutableIntStateOf(0) }
    val active = state.cozyProfile.activeDecorations
    val night = LocalNight.current
    val market = state.activeTheme.id == ThemeCatalog.WARZYWNIAK_ID
    val cafe = LocalCafe.current
    val catalog = if (cafe) CafeRoom else if (market) MarketRoom else FlowerRoom
    val labels = if (cafe) CafeRoom.labels else if (market) MarketRoom.labels else FlowerRoom.labels
    val chosen = catalog.selected(active,slot)
    val profile = state.cozyProfile
    Column(Modifier.fillMaxSize().background(Color(0xFF173344)),horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.widthIn(max = 580.dp).fillMaxWidth().weight(1f).clipToBounds()) {
            if (cafe) {
                CafeScene(active, { slot = it }, vm::onDecorationTapped)
            } else if (market) {
                MarketScene(active, { slot = it }, vm::onDecorationTapped)
            } else {
                ShopInterior(Modifier.wrapContentHeight(Alignment.Top,unbounded = true).height(maxHeight * 1.24f))
                fun at(x: Float,y: Float,width: Float,height: Float) = Modifier
                    .offset(maxWidth*x,maxHeight*y*1.24f).size(maxWidth*width,maxHeight*height*1.24f)
                val filter = if (night) ColorFilter.colorMatrix(ColorMatrix().apply {
                    setToScale(.88f,.88f,.98f,1f)
                }) else null
                fun item(slotId: Int, modifier: Modifier): Modifier = modifier
                    .semantics { contentDescription = "Zmień " + listOf("fotel","lampę","kwiaty","dywan")[slotId] }
                    .clickable { slot = slotId }
                val pulse = rememberInfiniteTransition(label="Światło").animateFloat(
                    initialValue=.82f,targetValue=1f,
                    animationSpec=infiniteRepeatable(tween(2250),RepeatMode.Reverse),label="Lampa")
                Canvas(Modifier.fillMaxSize()) {
                    for (x in listOf(.165f,.50f)) {
                        val start = Offset(size.width*x,size.height*.17f)
                        val end = Offset(start.x,size.height*.248f)
                        drawLine(Color(0xFF76421E), start,end,3.dp.toPx())
                        drawLine(Color(0xFFFFDA85),start,end,1.dp.toPx())
                    }
                }
                // Anchor shadows and the cat to the drawn furniture, independent of screen ratio.
                Box(item(3, at(.13f,.61f,.72f,.215f)), contentAlignment = Alignment.Center) {
                    FloorShadow(.8f, .52f)
                    BoutiqueSprite(roomIcon(active,3), tint=filter)
                }
                BoxWithConstraints(item(0,at(.01f,.465f,.41f,.245f)),contentAlignment=Alignment.Center) {
                    val side = minOf(maxWidth,maxHeight)
                    Box(Modifier.size(side)) {
                        FloorShadow(.94f,.18f)
                        val chair = roomIcon(active,0)
                        BoutiqueSprite(chair, tint=filter)
                        if ("decor_cat" in active) {
                            val seatY = when (chair) {
                                38 -> .285f
                                39 -> .246f
                                else -> .275f
                            }
                            BoutiqueSprite(22, Modifier.offset(side * .22f, side * seatY)
                                .size(side * .56f).clickable { vm.onDecorationTapped("decor_cat") }
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(.5f,.85f)
                                    scaleY = .85f + (pulse.value - .82f)*.09f
                                },filter)
                        }
                    }
                }
                Canvas(at(.29f,.14f,.42f,.26f)) {
                    drawCircle(Brush.radialGradient(listOf(Color(0x99FFDA78),Color.Transparent)),
                        alpha = pulse.value * if(night) 1f else .38f)
                }
                BoutiqueSprite(roomIcon(active,1), item(1,at(.36f,.15f,.28f,.16f)),filter)
                BoutiqueSprite(roomIcon(active,2), item(2,at(.04f,.16f,.25f,.14f)),filter)
                fun extra(id: String, modifier: Modifier) = modifier.clickable { vm.onDecorationTapped(id) }
                if ("decor_gramophone" in active) BoutiqueSprite(20, extra("decor_gramophone",at(.4f,.42f,.21f,.135f)),filter)
                if ("decor_bunting" in active) BoutiqueSprite(23, at(.64f,.125f,.33f,.14f))
                if ("decor_lights" in active) BoutiqueSprite(24, at(.33f,.16f,.34f,.09f).graphicsLayer { alpha = pulse.value })
                if ("decor_flowers" in active) BoutiqueSprite(21, extra("decor_flowers",at(.695f,.565f,.29f,.13f)),filter)
                CarvedSign(at(.11f,.094f,.78f,.078f))
                Box(at(.11f,.094f,.78f,.078f),contentAlignment = Alignment.Center) {
                    Text("Kwiaciarnia Różana", fontWeight = FontWeight.Black,fontSize = 17.sp,
                        color = if (night) Color.White else CasualColors.DarkWoodOutline)
                }
            }
            Row(Modifier.fillMaxWidth().safeDrawingPadding().padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                WoodGoldPanel(Modifier.height(36.dp)) {
                    Row(Modifier.padding(horizontal = 9.dp).align(Alignment.Center),verticalAlignment=Alignment.CenterVertically) {
                        BoutiqueSprite(12, Modifier.size(22.dp))
                        CasualShadowText(" ${state.boardState.coins}")
                    }
                }
                LightingPicker(state.settings.lighting) { vm.updatePreferences(state.settings.copy(lighting = it)) }
            }
        }
        WoodGoldPanel(Modifier.navigationBarsPadding().widthIn(max=530.dp)
            .fillMaxWidth().heightIn(max=252.dp), cornerRadius = 22.dp) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
                    labels.forEachIndexed { index, label ->
                        Text(label, Modifier.clip(RoundedCornerShape(12.dp))
                            .background(if(slot==index) CasualColors.GoldLight else Color.Transparent)
                            .clickable { slot=index }.padding(horizontal=6.dp,vertical=6.dp),
                            color=if(slot==index) CasualColors.DarkWoodOutline else Color.White,
                            fontSize=13.sp,fontWeight=FontWeight.Bold)
                    }
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    catalog.slots[slot].forEachIndexed { index, option ->
                        val owned = option.cost == 0 || option.id in profile.ownedDecorations
                        val selected = chosen == option
                        val label = when {
                            selected -> "✓ Wybrano"
                            owned -> "Ustaw"
                            else -> "Kup • ${option.cost}"
                        }
                        val canUse = owned || state.boardState.coins >= option.cost
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .background(if(selected) Color(0xFFE0F4C9) else CasualColors.CreamLight)
                            .border(2.dp,if(selected) CasualColors.GreenBottom else CasualColors.GoldMain,RoundedCornerShape(14.dp))
                            .clickable(enabled = !selected && canUse) { vm.onBuyOrToggleDecoration(option.id) }
                            .padding(4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                            if (cafe) CafeSprite(slot*3+index,Modifier.size(58.dp),fixture=true)
                            else if (market) MarketSprite(slot*3+index,Modifier.size(58.dp),fixture=true)
                            else BoutiqueSprite(furniture[slot][index], Modifier.size(58.dp))
                            Text(option.name,fontSize=11.sp,fontWeight=FontWeight.Bold,color=CasualColors.DarkWoodOutline)
                            Text(label,fontSize=12.sp,fontWeight=FontWeight.Black,color=if(canUse) Color(0xFF285D25) else Color(0xFF9B4031))
                        }
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    if (cafe) EveningButton(state,vm)
                    GlossyPillButton(onClick={ vm.openShopDialog(2) },topColor=CasualColors.AmberTop,bottomColor=CasualColors.AmberBottom) {
                        CasualShadowText("Dodatki",fontSize=13.sp)
                    }
                    GlossyPillButton(onClick=exit,topColor=CasualColors.GreenTop,bottomColor=CasualColors.GreenBottom) {
                        CasualShadowText("Wróć do gry",fontSize=13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloorShadow(y: Float, depth: Float) {
    Canvas(Modifier.fillMaxSize()) {
        val anchor = Offset(center.x, size.height * y)
        scale(1f, depth, anchor) {
            drawCircle(Brush.radialGradient(listOf(Color(0xA13D160A),Color.Transparent),
                anchor,size.width * .55f),size.width * .55f,anchor)
        }
    }
}

@Composable
private fun BoxWithConstraintsScope.MarketScene(active: Set<String>, edit: (Int) -> Unit, tap: (String) -> Unit) {
    MarketSquare()
    fun at(x: Float,y: Float,w: Float,h: Float) = Modifier.offset(maxWidth*x,maxHeight*y).size(maxWidth*w,maxHeight*h)
    @Composable fun fixture(slot: Int, modifier: Modifier) {
        MarketSprite(slot*3+MarketRoom.index(active,slot),modifier
            .semantics { contentDescription = "Zmień: " + MarketRoom.labels[slot] }
            .clickable { edit(slot) },fixture=true)
    }
    fixture(1,at(-.09f,.18f,.61f,.32f))
    fixture(3,at(.48f,.073f,.52f,.22f))
    Box(at(.03f,.14f,.46f,.08f),contentAlignment=Alignment.Center) {
        CarvedSign(Modifier.matchParentSize())
        MarketSprite(3,Modifier.align(Alignment.CenterStart).size(23.dp))
        Text("Warzywniak",fontWeight=FontWeight.Black,fontSize=16.sp,color=CasualColors.CreamLight)
        MarketSprite(1,Modifier.align(Alignment.CenterEnd).size(23.dp))
    }
    Box(at(.44f,.56f,.55f,.42f)) {
        FloorShadow(.91f,.17f)
        fixture(0,Modifier.fillMaxSize())
    }
    Box(at(.005f,.72f,.35f,.28f)) {
        FloorShadow(.87f,.21f)
        fixture(2,Modifier.fillMaxSize())
    }
    fun extra(id: String, m: Modifier) = m.clickable { tap(id) }
    if ("decor_cat" in active) MarketSprite(14,extra("decor_cat",at(.32f,.82f,.21f,.17f)))
    if ("decor_bunting" in active) BoutiqueSprite(23,extra("decor_bunting",at(.04f,.32f,.38f,.12f)))
    if ("decor_lights" in active) BoutiqueSprite(24,extra("decor_lights",at(.63f,.24f,.36f,.15f)))
    if ("decor_flowers" in active) BoutiqueSprite(21,extra("decor_flowers",at(.78f,.48f,.22f,.13f)))
    if ("decor_gramophone" in active) BoutiqueSprite(20,extra("decor_gramophone",at(.18f,.54f,.22f,.16f)))
}

@Composable
private fun BoxWithConstraintsScope.CafeScene(active: Set<String>, edit: (Int) -> Unit, tap: (String) -> Unit) {
    CafeInterior()
    val jazz = LocalJazz.current > 0
    fun at(x: Float,y: Float,w: Float,h: Float) = Modifier.offset(maxWidth*x,maxHeight*y).size(maxWidth*w,maxHeight*h)
    @Composable fun fixture(slot: Int, m: Modifier) {
        CafeSprite(slot*3+CafeRoom.index(active,slot),m.semantics {
            contentDescription = "Zmień: " + CafeRoom.labels[slot]
        }.clickable { edit(slot) },fixture=true)
    }
    Canvas(Modifier.fillMaxSize()) {
        for (x in listOf(.155f,.385f)) {
            drawLine(Color(0xFF472B19),Offset(size.width*x,0f),Offset(size.width*x,size.height*.28f),2.dp.toPx())
            val point = Offset(size.width*x,size.height*.38f)
            drawCircle(Brush.radialGradient(listOf(Color(if(jazz) 0xD5FF98BA else 0x99FFCF70),Color.Transparent),
                point,size.width*.24f),size.width*.24f,point)
        }
    }
    fixture(2,at(.045f,.217f,.22f,.19f))
    fixture(2,at(.275f,.217f,.22f,.19f))
    fixture(3,at(.66f,.149f,.167f,.138f))
    fixture(1,at(-.048f,.441f,.49f,.286f))
    fixture(0,at(.382f,.456f,.405f,.265f))
    if ("decor_cat" in active) CafeSprite(12,at(.081f,.518f,.205f,.129f).clickable { tap("decor_cat") })
    if (jazz || "decor_cat" in active) CafeSprite(13,at(.83f,.154f,.145f,.112f))
    if (jazz) MarketSprite(14,at(.002f,.78f,.21f,.19f))
    if ("decor_lights" in active || jazz) BoutiqueSprite(24,at(.51f,.228f,.48f,.13f))
    if ("decor_gramophone" in active || jazz) BoutiqueSprite(20,at(.005f,.663f,.18f,.135f))
    if ("decor_bunting" in active) BoutiqueSprite(23,at(.62f,.329f,.36f,.12f))
    if ("decor_flowers" in active) BoutiqueSprite(21,at(.267f,.62f,.15f,.12f))
    Box(at(.10f,.151f,.57f,.068f),contentAlignment=Alignment.Center) {
        CarvedSign(Modifier.matchParentSize())
        CasualShadowText(if (jazz) "♫ Wieczór jazzowy" else "Kocia Kawiarnia",fontSize=17.sp)
    }
}

@Composable
private fun EveningButton(state: GameUiState, vm: GameViewModel) {
    var open by rememberSaveable { mutableStateOf(false) }
    val profile = state.cozyProfile
    val left = profile.cafeRemaining
    val balance = state.boardState.coins
    GlossyPillButton(onClick={ open=true },topColor=Color(0xFFAB546F),bottomColor=Color(0xFF65213D)) {
        CasualShadowText(if(left>0) "♫ $left" else "Jazz",fontSize=13.sp)
    }
    if (open) CasualDialogShell(title="Wieczór jazzowy",onDismiss={open=false}) {
        val ink = CasualColors.DarkWoodOutline
        Text("Na pięć dostaw w kawiarni zapalisz lampki i zaprosisz kociego gościa. Po ostatniej dostawie utrwalisz swój wystrój w albumie. Bez automatycznego odnawiania.",color=ink,fontSize=14.sp)
        Spacer(Modifier.height(8.dp))
        if (left > 0) Text("Pozostało dostaw: $left",color=ink,fontWeight=FontWeight.Bold)
        else {
            Text("Saldo: $balance monet",color=ink)
            GlossyPillButton(onClick={ open=false; vm.startCafeEvening() },
                enabled=CafeEvening.available(balance,left),
                topColor=CasualColors.GreenTop,bottomColor=CasualColors.GreenBottom) {
                CasualShadowText("Rozpocznij za ${CafeEvening.cost} monet",fontSize=13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Album • ${profile.cafePhotos.size}/81   |   Wieczory: ${profile.cafeEvenings}",color=ink,fontWeight=FontWeight.Bold)
        Text("Każdy inny zestaw daje nową pamiątkę.",color=ink,fontSize=12.sp)
        for (key in profile.cafePhotos.sorted()) {
            Row(Modifier.fillMaxWidth().padding(vertical=4.dp).background(Color(0xFF16534D),RoundedCornerShape(12.dp))) {
                key.forEachIndexed { i,c ->
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp)) {
                        CafeSprite(i*3+c.digitToInt(),fixture=true)
                    }
                }
            }
        }
    }
}
