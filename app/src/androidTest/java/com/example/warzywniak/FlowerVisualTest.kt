package com.example.warzywniak

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.platform.app.InstrumentationRegistry
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.model.*
import com.example.warzywniak.ui.*
import com.example.warzywniak.ui.artwork.*
import com.example.warzywniak.viewmodel.*
import org.junit.Rule
import org.junit.Test
import java.io.File

class FlowerVisualTest {
    @get:Rule val compose = createComposeRule()

    @Test fun compareLightingAndDensity() {
        val market = InstrumentationRegistry.getArguments().getString("world") == "market"
        val cafe = InstrumentationRegistry.getArguments().getString("world") == "cafe"
        val theme = ThemeCatalog.byId(if (cafe) ThemeCatalog.KAWIARNIA_ID else if (market) ThemeCatalog.WARZYWNIAK_ID else ThemeCatalog.KWIACIARNIA_ID)
        val initial = GameEngine.replayBoard(theme,0)
        var ui by mutableStateOf(GameUiState(theme,initial,AppSettings(hints=false)))
        var night by mutableStateOf(false)
        compose.setContent {
            val vm: GameViewModel = viewModel()
            MaterialTheme {
                CompositionLocalProvider(LocalNight provides night,
                    LocalRoom provides ui.cozyProfile.activeDecorations) {
                    BoutiqueArt {
                        GameContent(vm,ui)
                    }
                }
            }
        }
        fun capture(key: String) {
            compose.waitForIdle()
            val test = InstrumentationRegistry.getInstrumentation()
            if (InstrumentationRegistry.getArguments().getString("screens") != "true") return
            val only = InstrumentationRegistry.getArguments().getString("only")?.split(":")
            if (only != null && key !in only) return
            // Wait for the surface compositor, including the separate dialog window.
            test.waitForIdleSync()
            android.os.SystemClock.sleep(if (key.startsWith("stage") || key.startsWith("chair")) 1600L else 700L)
            val name = if (cafe) "cafe_$key" else if (market) "market_$key" else key
            val file = File(test.targetContext.externalCacheDir,"$name.png")
            val bmp = checkNotNull(test.uiAutomation.takeScreenshot())
            file.outputStream().use { check(bmp.compress(Bitmap.CompressFormat.PNG,100,it)) }
            bmp.recycle()
        }
        for (stage in listOf(0,5,12,20,30,49)) {
            val board = GameEngine.replayBoard(theme,stage)
            val orders = listOf(OrderState(2,1,customerId="cust_cat"),
                OrderState(3,1,customerId="cust_grandma",customerQuote="Bukiet dla wnuczki",
                    extraRequirements=if (stage==0) emptyList() else listOf(OrderRequirement(5,1),OrderRequirement(6,2)),
                    gemReward=if(stage==0) 0 else 3))
            val cells = board.grid.toMutableList()
            val first = cells.indices.first { GameEngine.isEmptyOpenCell(board,it) }
            cells[first] = 2
            ui = ui.copy(boardState = board.copy(grid=cells,orders=orders,coins=5498))
            for (dark in listOf(false,true)) {
                night=dark
                ui=ui.copy(settings=ui.settings.copy(lighting=if(dark) "night" else "day"))
                compose.onNodeWithText("DOSTARCZ!").assertIsDisplayed()
                compose.onNodeWithContentDescription("Koło Fortuny").assertIsDisplayed()
                capture("stage${stage+1}_$dark")
            }
        }
        compose.onNodeWithContentDescription("Otwórz miasteczko").performClick()
        compose.onNodeWithText("Miasteczko").assertIsDisplayed()
        compose.onNodeWithText("Do gry").performClick()
        compose.onNodeWithContentDescription("Wystrój i dekoracje straganu").performClick()
        for (seat in 0..2) {
            val items = if (cafe) setOf("cafe_machine_$seat","cafe_sofa_$seat","cafe_lamp_$seat","cafe_tower_$seat","decor_cat")
                else if (market) setOf("market_cart_$seat","market_awning_$seat","market_crate_$seat",
                "market_lights_$seat","decor_cat") else setOf("flower_seat_$seat","flower_light_2","flower_basket_1","flower_rug_1","decor_cat")
            ui=ui.copy(cozyProfile=CozyProfileState(activeDecorations=items,ownedDecorations=items))
            for (dark in listOf(false,true)) {
                night=dark
                ui=ui.copy(settings=ui.settings.copy(lighting=if(dark) "night" else "day"))
                compose.onNodeWithText("Wróć do gry").assertIsDisplayed()
                capture("chair${seat}_$dark")
            }
        }

        if (cafe) {
            compose.onNodeWithText("Jazz").performClick()
            compose.onNodeWithText("Rozpocznij za 1500 monet").assertIsDisplayed()
            capture("jazz_true")
            compose.onNodeWithText("Rozpocznij za 1500 monet").assertIsEnabled()
            compose.onNodeWithContentDescription("Zamknij").performClick()
            compose.onNodeWithText("Kanapa").performClick()
            compose.onNodeWithText("Różowa").assertIsDisplayed()
        }
        if (market) {
            compose.onNodeWithText("Markiza").performClick()
            compose.onNodeWithText("Wiśniowa").assertIsDisplayed()
        }
        compose.onNodeWithText("Wróć do gry").performClick()
        compose.onNodeWithText("DOSTARCZ!").assertIsDisplayed()
        val base = ui.copy(boardState = initial.copy(coins = 5498, gems = 15,
            backpack = listOf(1,2,3,GameEngine.WILD_CARD_LEVEL), highestDiscoveredLevel = 8))
        val panels = mapOf(
            "wheel" to base.copy(showWheelDialog = true),
            "shelves" to base.copy(showShopDialog=true,shopInitialTab=2),
            "shop" to base.copy(showShopDialog = true),
            "bag" to base.copy(showBackpackDialog = true),
            "options" to base.copy(showInfoDialog = true),
            "map" to base.copy(showStageMapDialog = true),
            "album" to base.copy(showAchievementsDialog = true),
            "world" to base.copy(showThemePicker = true),
            "item" to base.copy(inspectedItemLevel = 3),
            "letter" to base.copy(activeLoveNoteText = "Dziękuję za wspólny dzień wśród kwiatów!"),
            "energy" to base.copy(showEnergyDialog = true),
            "reward" to base.copy(showStageRewardDialog = true,completedStageNumber = 50),
            "final" to base.copy(showFinalOrderCompletedDialog = true),
            "bubble" to base.copy(showBubbleDialog = true,boardState = initial.copy(bubbleIndex=14,bubbleLevel=3,bubbleMovesLeft=5)),
            "delete" to base.copy(pendingDeleteIndex = initial.grid.indexOfFirst { it != null })
        )
        for ((key,panel) in panels) {
            for (dark in listOf(false,true)) {
                night=dark
                ui=panel.copy(settings=panel.settings.copy(lighting=if(dark) "night" else "day"))
                compose.onNode(isDialog()).assertIsDisplayed()
                capture("${key}_$dark")
            }
        }
    }
}
