package com.example.warzywniak

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.*
import com.example.warzywniak.model.*
import com.example.warzywniak.ui.TownScreen
import com.example.warzywniak.viewmodel.GameUiState
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import java.io.File

class TownVisualTest {
    @get:Rule val compose=createComposeRule()
    @Test fun townFlow() {
        val theme=ThemeCatalog.byId(ThemeCatalog.WARZYWNIAK_ID)
        val initial=GameEngine.replayBoard(theme,0)
        val first=initial.grid.indices.first { GameEngine.isEmptyOpenCell(initial,it) }
        var state by mutableStateOf(GameUiState(theme,initial.copy(coins=30000,
            grid=initial.grid.toMutableList().apply { set(first,4) }),AppSettings()))
        compose.setContent {
            MaterialTheme {
                TownScreen(state,{ action ->
                    val result=Town.apply(state.boardState,state.cozyProfile.town,action,System.currentTimeMillis())
                    state=state.copy(boardState=result.board,cozyProfile=state.cozyProfile.copy(town=result.town))
                    result.message
                },{}, {})
            }
        }
        fun tap(name:String) = compose.onNodeWithText(name).assertIsDisplayed().performClick()
        fun capture(key:String) {
            compose.waitForIdle()
            if (InstrumentationRegistry.getArguments().getString("screens")!="true") return
            val test=InstrumentationRegistry.getInstrumentation()
            test.waitForIdleSync()
            android.os.SystemClock.sleep(1200)
            val bmp=checkNotNull(test.uiAutomation.takeScreenshot())
            File(test.targetContext.externalCacheDir,"town_$key.png").outputStream().use {
                check(bmp.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it))
            }
            bmp.recycle()
        }
        fun build(name:String,price:Int) {
            tap(name)
            tap("Zbuduj • $price monet")
            compose.onNodeWithText("Potwierdź zakup").performClick()
            compose.waitForIdle()
        }
        capture("map")
        build("Magazyn",5000)
        compose.onAllNodesWithText("Odłóż")[0].performClick()
        capture("storage")
        tap("Odbierz")
        tap("Mapa")
        build("Szklarnia",8000)
        capture("crops")
        tap("Siej • 5 min")
        compose.waitForIdle()
        assertEquals(1,state.cozyProfile.town.quantity)
        state=state.copy(cozyProfile=state.cozyProfile.copy(town=state.cozyProfile.town.copy(readyAt=1)))
        tap("Odbierz na planszę")
        tap("Mapa")
        build("Warsztat",12000)
        capture("tools")
        compose.onAllNodesWithText("Wymień")[0].performClick()
        compose.waitForIdle()
        assertEquals(initial.shovelBoosterCount+1,state.boardState.shovelBoosterCount)
        assertEquals(5000,state.boardState.coins)
        tap("Mapa")
        state=state.copy(cozyProfile=state.cozyProfile.copy(town=state.cozyProfile.town.copy(stock=mapOf(
            ThemeCatalog.WARZYWNIAK_ID to listOf(1,2), ThemeCatalog.KWIACIARNIA_ID to listOf(3)))))
        tap("Otwórz")
        capture("kitchen")
        tap("Sałata")
        compose.onNodeWithText("Magazyn").assertIsDisplayed()
        tap("Mapa")
        tap("Otwórz")
        tap("Start • 3 min")
        compose.waitForIdle()
        assertEquals(Recipe.SALAD,state.cozyProfile.town.production.jobs[Machine.STOVE]?.recipe)
        val town=state.cozyProfile.town
        state=state.copy(cozyProfile=state.cozyProfile.copy(town=town.copy(production=town.production.copy(
            jobs=mapOf(Machine.STOVE to Batch(Recipe.SALAD,1))))))
        compose.waitForIdle()
        capture("contract")
        tap("Dostarcz • 105 monet")
        compose.waitForIdle()
        assertEquals(5105,state.boardState.coins)
        assertEquals(1,state.cozyProfile.town.production.deliveries)
        tap("Blender")
        capture("blender")
        state=state.copy(boardState=state.boardState.copy(coins=20000))
        tap("Kup • 6500 monet")
        tap("Potwierdź zakup")
        compose.waitForIdle()
        assertTrue(Machine.BLENDER in state.cozyProfile.town.production.owned)
        assertEquals(13500,state.boardState.coins)
        tap("Pakowarka")
        capture("wrapper")
    }
}
