package com.example.warzywniak.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warzywniak.R
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.*
import com.example.warzywniak.model.*
import com.example.warzywniak.ui.artwork.*
import com.example.warzywniak.ui.components.*
import com.example.warzywniak.viewmodel.GameUiState
import kotlinx.coroutines.delay

private val pine = Color(0xFF124735)
private val ink = Color(0xFF4F2D16)
private val cream = Color(0xFFFFF1CF)
private val gold = Color(0xFFFFD473)
private val market get() = ThemeCatalog.byId(ThemeCatalog.WARZYWNIAK_ID)

@Composable
internal fun TownButton(town: TownState, open: () -> Unit, modifier: Modifier) {
    val deadline = listOfNotNull(town.readyAt.takeIf { town.quantity>0 },
        town.production.jobs.values.minOfOrNull { it.finish }).minOrNull()
    val ready by produceState(false,deadline) {
        value=false
        if (deadline!=null) {
            delay((deadline-System.currentTimeMillis()).coerceAtLeast(0))
            value=true
        }
    }
    Column(modifier.width(49.dp).height(42.dp).clip(RoundedCornerShape(15.dp))
        .clickable(onClick=open).semantics { contentDescription="Otwórz miasteczko" },
        horizontalAlignment=Alignment.CenterHorizontally) {
        MarketSprite(13,Modifier.size(28.dp))
        Text(if (ready) "Gotowe" else "Miasto",color=if (ready) gold else cream,
            fontWeight=FontWeight.Black,fontSize=10.sp,lineHeight=11.sp)
    }
}

@Composable
internal fun Action(label: String, enabled: Boolean=true, click: () -> Unit) {
    GlossyPillButton(onClick=click,enabled=enabled,contentPadding=PaddingValues(horizontal=11.dp,vertical=8.dp)) {
        CasualShadowText(label,fontSize=13.sp)
    }
}

@Composable
internal fun Note(label: String) {
    Text(label,color=ink,fontSize=14.sp,lineHeight=19.sp)
}

@Composable
internal fun Heading(label: String) {
    Text(label,color=pine,fontWeight=FontWeight.Black,fontSize=17.sp)
}

@Composable
internal fun TownScreen(state: GameUiState, act: (TownAction)->String, switchWorld: (String)->Unit, exit: ()->Unit) {
    val board=state.boardState
    val town=state.cozyProfile.town
    var factory by rememberSaveable { mutableStateOf(false) }
    val switchMarket = { switchWorld(market.id) }
    var selected by rememberSaveable { mutableStateOf<Building?>(null) }
    var purchase by remember { mutableStateOf<TownAction.Build?>(null) }
    var message by remember { mutableStateOf("") }
    val end = maxOf(town.readyAt,town.production.jobs.values.maxOfOrNull { it.finish } ?: 0L)
    val now by produceState(System.currentTimeMillis(),end) {
        do {
            value=System.currentTimeMillis()
            if (value >= end) break
            delay(1000)
        } while (true)
    }
    LaunchedEffect(message) {
        if (message.isNotBlank()) {
            delay(4000)
            message=""
        }
    }
    fun open(b: Building?) { selected=b; message="" }
    fun submit(action: TownAction) { message=act(action) }
    if (factory) {
        ProductionScreen(state,now,::submit,message,
            onWarehouse={ world ->
                if (world!=board.themeId) switchWorld(world)
                factory=false
                open(Building.WAREHOUSE)
            },
            onBack={ factory=false; message="" })
        return
    }
    val building=selected
    BackHandler { if (building==null) exit() else open(null) }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(pine,Color(0xFF062C2A))))
        .safeDrawingPadding().padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Row(Modifier.widthIn(max=550.dp).fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(building?.label ?: "Miasteczko",Modifier.weight(1f),fontSize=20.sp,fontWeight=FontWeight.Black,color=cream)
            Box(Modifier.size(23.dp)) { CoinIllustration() }
            CasualShadowText(board.coins.toString(),fontSize=15.sp)
            Action(if(building==null) "Do gry" else "Mapa") { if (building==null) exit() else open(null) }
        }
        key(building) {
            Column(Modifier.widthIn(max=550.dp).fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement=Arrangement.spacedBy(10.dp)) {
                if (building==null) {
                    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(20.dp))
                        .border(2.dp,gold,RoundedCornerShape(20.dp))) {
                        Image(painterResource(R.drawable.town),null,Modifier.fillMaxSize())
                        for (b in Building.entries) {
                            val level=b.level(town)
                            val workshop=b==Building.WORKSHOP
                            val x=when(b) {
                                Building.WAREHOUSE->0f
                                Building.GREENHOUSE->.5f
                                Building.WORKSHOP->.18f
                            }
                            Box(Modifier.offset(maxWidth*x,if(workshop) maxHeight*.51f else 0.dp)
                                .size(maxWidth*if(workshop) .64f else .5f,maxHeight*.47f)
                                .clickable { open(b) }.padding(bottom=4.dp),contentAlignment=Alignment.BottomCenter) {
                                Column(Modifier.clip(RoundedCornerShape(13.dp)).background(Color(0xFA502712))
                                    .border(1.dp,gold,RoundedCornerShape(13.dp)).padding(horizontal=10.dp,vertical=5.dp),
                                    horizontalAlignment=Alignment.CenterHorizontally) {
                                    CasualShadowText(b.label,fontSize=14.sp)
                                    Text(if(level==0) "${b.costs.first()} monet" else "Poziom $level",color=gold,fontSize=11.sp)
                                }
                            }
                        }
                    }
                }
                if (building!=null) {
                    val map = ImageBitmap.imageResource(R.drawable.town)
                    Canvas(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(18.dp))) {
                        val width=if(building==Building.WORKSHOP) map.width*4/5 else map.width/2
                        val height=(width*size.height/size.width).toInt().coerceIn(1,map.height/2)
                        val x=when(building) {
                            Building.WAREHOUSE -> 0
                            Building.GREENHOUSE -> map.width-width
                            Building.WORKSHOP -> (map.width-width)/2
                        }
                        val y=if(building==Building.WORKSHOP) map.height*68/100 else map.height/4
                        drawImage(map,IntOffset(x,y-height/2),IntSize(width,height),IntOffset.Zero,
                            IntSize(size.width.toInt(),size.height.toInt()))
                    }
                }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cream).padding(14.dp),
                    verticalArrangement=Arrangement.spacedBy(9.dp)) panel@{
                    if (building==null) {
                        val ready = town.production.jobs.values.count { it.finish<=now }
                        Row(verticalAlignment=Alignment.CenterVertically,
                            horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            ProductionIcon(0,Modifier.size(52.dp))
                            Column(Modifier.weight(1f)) {
                                Heading("Przetwórnia")
                                Note(if (ready>0) "Gotowe: $ready" else "Przepisy i kontrakty")
                            }
                            Action("Otwórz") { message=""; factory=true }
                        }

                        Note("Magazyn zwalnia pola. Szklarnia produkuje warzywa. Warsztat wymienia je na narzędzia.")
                        if (town.quantity>0) {
                            Action(if(town.ready(now)) "Plon gotowy • odbierz" else "Sprawdź uprawę") { open(Building.GREENHOUSE) }
                        }
                    } else {
                        val level=building.level(town)
                        val price=building.costs.getOrNull(level)
                        Heading(if(level==0) "Działka pod budowę" else "Poziom $level / 3")
                        Note(when(building) {
                            Building.WAREHOUSE->"Każdy poziom daje 6 miejsc w każdym świecie. Odbierasz produkty w świecie, z którego pochodzą."
                            Building.GREENHOUSE->"Każdy poziom daje 1 dodatkowe warzywo z kolejnego siewu. Uprawa rośnie także po zamknięciu gry."
                            Building.WORKSHOP->"Wymień jedno warzywo na narzędzia do wszystkich światów. Każdy poziom zwiększa wynik o jedną sztukę."
                        })
                        if (board.tutorialStep != TutorialStep.DONE) {
                            Heading("Najpierw ukończ samouczek na planszy.")
                            return@panel
                        }
                        if (level>0) {
                            when(building) {
                                Building.WAREHOUSE->Warehouse(state,::submit)
                                Building.GREENHOUSE->Greenhouse(board,town,now,::submit,switchMarket)
                                Building.WORKSHOP->Workshop(board,town,now,::submit,switchMarket)
                            }
                        }
                        if (price!=null) {
                            Action((if(level==0) "Zbuduj" else "Ulepsz")+" • $price monet",board.coins>=price) {
                                purchase=TownAction.Build(building,level)
                            }
                            if (price>board.coins) Note("Brakuje ${price-board.coins} monet.")
                        }
                    }
                }
            }
        }
        if(message.isNotEmpty()) Text(message,color=gold,fontSize=14.sp,fontWeight=FontWeight.Bold)
    }
    purchase?.let { request ->
        val price=request.building.costs[request.expectedLevel]
        CasualDialogShell(title=request.building.label,onDismiss={ purchase=null }) {
            Note("Poziom ${request.expectedLevel+1} kosztuje $price monet. Po zakupie zostanie ${board.coins-price} monet.")
            Spacer(Modifier.height(12.dp))
            Action("Potwierdź zakup",board.coins>=price) { purchase=null; submit(request) }
        }
    }
}

@Composable
private fun Warehouse(state: GameUiState, submit: (TownAction)->Unit) {
    val board=state.boardState
    val town=state.cozyProfile.town
    val stored=town.stock[board.themeId].orEmpty()
    val open=board.grid.indices.any { GameEngine.isEmptyOpenCell(board,it) }
    val products=board.grid.indices.filter { GameEngine.canDragFromCell(board,it) }.mapNotNull { board.grid[it] }
    Heading("${state.activeTheme.name} • ${stored.size}/${town.capacity}")
    if (!open && stored.isNotEmpty()) Note("Zwolnij pole przed odbiorem.")
    if (stored.isEmpty()) Note("Puste półki")
    @Composable fun rows(items: List<Int>,deposit: Boolean) {
        items.groupingBy { it }.eachCount().forEach { (level,count) ->
            val item=state.activeTheme.itemForLevel(level)
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(39.dp)) { ItemIllustration(item?.artworkKey ?: "special_wild") }
                Text("${item?.name ?: "Joker"} ×$count",Modifier.weight(1f),color=ink,fontSize=13.sp)
                if (deposit) Action("Odłóż",stored.size<town.capacity) { submit(TownAction.Deposit(level)) }
                else Action("Odbierz",open) { submit(TownAction.Withdraw(level)) }
            }
        }
    }
    rows(stored,false)
    Heading("Na planszy")
    if (products.isEmpty()) Note("Brak dostępnych produktów.")
    rows(products,true)
}

@Composable
private fun Greenhouse(board: BoardSaveState,town: TownState,now: Long,submit: (TownAction)->Unit,switchMarket: ()->Unit) {
    if (town.quantity==0) {
        Heading("Wybierz uprawę")
        for (crop in Crop.entries) {
            val item=market.itemForLevel(crop.level)!!
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(40.dp)) { ItemIllustration(item.artworkKey) }
                Text("${item.name} ×${town.greenhouse}",Modifier.weight(1f),color=ink,fontSize=13.sp)
                Action("Siej • ${crop.minutes} min") { submit(TownAction.Plant(crop)) }
            }
        }
    } else {
        val item=market.itemForLevel(town.crop)!!
        Box(Modifier.size(64.dp)) { ItemIllustration(item.artworkKey) }
        Heading("${item.name} ×${town.quantity}")
        if (town.ready(now)) {
            if (board.themeId==market.id) Action("Odbierz na planszę") { submit(TownAction.Collect) }
            else Action("Przejdź do Warzywniaka") { switchMarket() }
            Note("Możesz też zużyć plon bezpośrednio w warsztacie.")
        } else {
            val seconds=(town.readyAt-now+999)/1000
            Note("Do zbioru: ${seconds/60} min ${seconds%60} s")
        }
    }
}

@Composable
private fun Workshop(board: BoardSaveState,town: TownState,now: Long,submit: (TownAction)->Unit,switchMarket: ()->Unit) {
    Heading("Wymiana plonów")
    for (crop in Crop.entries) {
        val source=when {
            town.ready(now) && town.crop==crop.level -> "szklarnia"
            crop.level in town.stock[market.id].orEmpty() -> "magazyn"
            board.themeId==market.id && board.grid.indices.any {
                GameEngine.canDragFromCell(board,it) && board.grid[it]==crop.level
            } -> "plansza"
            else -> null
        }
        val item=market.itemForLevel(crop.level)!!
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(36.dp)) { ItemIllustration(item.artworkKey) }
            Text("→",color=ink)
            Box(Modifier.size(36.dp)) { BoosterIconIllustration(crop.icon) }
            Text("${crop.tool} ×${town.workshop}",Modifier.weight(1f),fontSize=13.sp,color=ink)
            Action("Wymień",source!=null) { submit(TownAction.Craft(crop)) }
        }
        Note(if(source==null) "Brak składnika • ${item.name}" else "Koszt: 1 × ${item.name} ($source)")
    }
    if (board.themeId!=market.id) Action("Przejdź do Warzywniaka") { switchMarket() }
}
