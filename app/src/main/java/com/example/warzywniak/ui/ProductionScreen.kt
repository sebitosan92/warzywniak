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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.warzywniak.R
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.TownAction
import com.example.warzywniak.model.*
import com.example.warzywniak.ui.artwork.*
import com.example.warzywniak.ui.components.*
import com.example.warzywniak.viewmodel.GameUiState

private val paper=Color(0xFFFFF1CF)
private val brass=Color(0xFFFFD473)
private val forest=Color(0xFF124735)

@Composable
internal fun ProductionIcon(index: Int, modifier: Modifier) {
    val atlas=ImageBitmap.imageResource(R.drawable.production)
    val edges=intArrayOf(0,415,829,1254)
    val rows=intArrayOf(0,414,804,1254)
    val x=index%3
    val y=index/3
    Canvas(modifier) {
        val width=edges[x+1]-edges[x]
        val height=rows[y+1]-rows[y]
        val scale=minOf(size.width/width,size.height/height)
        val out=IntSize((width*scale).toInt(),(height*scale).toInt())
        drawImage(atlas,IntOffset(edges[x],rows[y]),IntSize(width,height),
            IntOffset((size.width.toInt()-out.width)/2,(size.height.toInt()-out.height)/2),
            out,filterQuality=FilterQuality.Medium)
    }
}

@Composable
private fun IngredientRow(town: TownState, item: Ingredient, count: Int, visit: (String)->Unit) {
    val theme=ThemeCatalog.byId(item.world)
    val product=theme.itemForLevel(item.level)!!
    val n=town.stock[item.world].orEmpty().count { it==item.level }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFFAEB))
        .clickable { visit(item.world) }.padding(7.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(36.dp)) { ItemIllustration(product.artworkKey) }
        Column(Modifier.weight(1f)) {
            Text(product.name,color=forest,fontSize=14.sp,fontWeight=FontWeight.Bold)
            Text(theme.name+" • magazyn ›",fontSize=12.sp,color=Color(0xFF744821))
        }
        Text("$n/$count",color=if(n>=count) forest else Color(0xFFAC391D),fontWeight=FontWeight.Black)
    }
}

@Composable
internal fun ProductionScreen(state: GameUiState, now: Long, submit: (TownAction)->Unit,
    message: String, onWarehouse: (String)->Unit, onBack: ()->Unit) {
    BackHandler { onBack() }
    val town=state.cozyProfile.town
    val factory=town.production
    var machine by rememberSaveable {
        mutableStateOf(factory.jobs.values.firstOrNull { it.finish<=now }?.recipe?.machine ?: Machine.STOVE)
    }
    var confirm by remember { mutableStateOf<Machine?>(null) }
    val batch=factory.jobs[machine]
    val coins=state.boardState.coins
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(forest,Color(0xFF082A29))))
        .safeDrawingPadding().padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max=550.dp).fillMaxSize(),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                Text("Przetwórnia",Modifier.weight(1f),fontSize=19.sp,fontWeight=FontWeight.Black,color=paper)
                Box(Modifier.size(20.dp)) { CoinIllustration() }
                CasualShadowText(coins.toString(),fontSize=14.sp)
                Action("Mapa",click=onBack)
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                for (m in Machine.entries) {
                    val job=factory.jobs[m]
                    val selected=machine==m
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(15.dp))
                        .background(if(selected) brass else paper).clickable { machine=m }.padding(5.dp),
                        horizontalAlignment=Alignment.CenterHorizontally) {
                        ProductionIcon(m.sprite,Modifier.size(52.dp))
                        Text(m.label,fontWeight=FontWeight.Black,fontSize=13.sp,color=forest)
                        Text(when {
                            !factory.unlocked(m) -> "${m.cost} monet"
                            job==null -> "Wolna"
                            job.finish<=now -> "Gotowe!"
                            else -> "${(job.finish-now+59999)/60000} min"
                        },color=forest,fontSize=12.sp)
                    }
                }
            }
            Text("Kontrakty: ${factory.deliveries}   •   ${factory.deliveries%5}/5 do premii +3 diamenty",
                color=paper,fontSize=13.sp)
            key(machine,batch,town.warehouse) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    val eligible=town.warehouse>0 && state.boardState.tutorialStep==TutorialStep.DONE
                    if (!eligible || !factory.unlocked(machine)) {
                        Panel {
                            if (!eligible) {
                                Heading("Zacznij od magazynu")
                                Note("Po samouczku zbuduj magazyn. Kuchnię otrzymasz razem z nim.")
                                Action("Magazyn") { onWarehouse(state.activeTheme.id) }
                            } else {
                                Note("Ta maszyna pracuje niezależnie od pozostałych, również po zamknięciu gry.")
                                Action("Kup • ${machine.cost} monet",coins>=machine.cost) { confirm=machine }
                            }
                        }
                    }
                    if (batch==null) {
                        Text("Dotknij składnika, żeby otworzyć magazyn. Rozpoczęcie produkcji zużywa składniki.",color=paper,fontSize=13.sp)
                        for (recipe in Recipe.entries.filter { it.machine==machine }) {
                            Panel {
                                Product(recipe)
                                recipe.ingredients.groupingBy { it }.eachCount().forEach { (item,n) ->
                                    IngredientRow(town,item,n,onWarehouse)
                                }
                                val extra=ThemeCatalog.byId(recipe.extra.world).itemForLevel(recipe.extra.level)!!
                                Note("${recipe.contract} • ${recipe.reward} monet\nDodatek: ${extra.name}")
                                Action("Start • ${recipe.minutes} min",eligible && factory.unlocked(machine) &&
                                    recipe.requirementsMet(town)) { submit(TownAction.Produce(recipe)) }
                            }
                        }
                    } else {
                        val recipe=batch.recipe
                        val ready=now>=batch.finish
                        Panel {
                            Product(recipe)
                            if (!ready) {
                                val seconds=(batch.finish-now+999)/1000
                                Note("Pozostało ${seconds/60} min ${seconds%60} s")
                                Box(Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFEACD94))) {
                                    Box(Modifier.fillMaxWidth((1f-(batch.finish-now).toFloat()/recipe.duration)
                                        .coerceIn(0f,1f)).fillMaxHeight().background(forest))
                                }
                            }
                            Heading(recipe.contract)
                            Note("Dołącz z magazynu")
                            IngredientRow(town,recipe.extra,1,onWarehouse)
                            Action("Dostarcz • ${recipe.reward} monet",ready && recipe.extra.available(town)) {
                                submit(TownAction.Dispatch(batch,true))
                            }
                            Note("Możesz też sprzedać sam produkt bez realizacji kontraktu.")
                            Action("Sprzedaj • ${recipe.sale} monet",ready) {
                                submit(TownAction.Dispatch(batch,false))
                            }
                        }
                    }
                }
            }
            if (message.isNotBlank()) Text(message,color=brass,fontSize=14.sp,fontWeight=FontWeight.Bold)
        }
    }
    confirm?.let { m ->
        CasualDialogShell(title=m.label,onDismiss={ confirm=null }) {
            Note("Cena: ${m.cost} monet. Po zakupie zostanie ${coins-m.cost} monet.")
            Spacer(Modifier.height(12.dp))
            Action("Potwierdź zakup",coins>=m.cost) { confirm=null; submit(TownAction.BuyMachine(m)) }
        }
    }
}

@Composable
private fun Product(recipe: Recipe) {
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        ProductionIcon(recipe.sprite,Modifier.size(64.dp))
        Column { Heading(recipe.label); Note("Sprzedaż • ${recipe.sale} monet") }
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(paper).padding(12.dp),
        verticalArrangement=Arrangement.spacedBy(7.dp),content=content)
}
