package com.example.warzywniak

import androidx.test.platform.app.InstrumentationRegistry
import com.example.warzywniak.data.GameRepository
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.model.*
import com.example.warzywniak.domain.Town
import com.example.warzywniak.domain.TownAction
import org.junit.Assert.*
import org.junit.Test

class BackupTest {
    @Test fun roundTripAndCorruption() {
        // Use the instrumentation package, never the player's preferences.
        val context = InstrumentationRegistry.getInstrumentation().context
        val repository = GameRepository(object : android.content.ContextWrapper(context) {
            override fun getApplicationContext() = this
            override fun getSharedPreferences(name: String, mode: Int) =
                context.getSharedPreferences("backup_test", mode)
        })
        val theme = ThemeCatalog.allThemes.first()
        repository.saveActiveThemeId(theme.id)
        ThemeCatalog.allThemes.forEachIndexed { index, world ->
            val board = GameEngine.replayBoard(world, index * 12)
            repository.saveBoardState(board.copy(coins = 782, mergeCounts = mapOf(2 to 7)))
        }
        val active = setOf("flower_seat_0", "flower_light_1", "flower_basket_2", "flower_rug_1","decor_cat","cafe_sofa_1","cafe_machine_2")
        val town = com.example.warzywniak.model.TownState(warehouse=2,greenhouse=3,workshop=1,
            production=Production(setOf(Machine.BLENDER),mapOf(
                Machine.BLENDER to Batch(Recipe.JUICE,System.currentTimeMillis()+80000),
                Machine.STOVE to Batch(Recipe.SALAD,1)),4),
            crop=2,quantity=2,readyAt=System.currentTimeMillis()+90000,
            stock=mapOf(theme.id to listOf(2,2,3,GameEngine.WILD_CARD_LEVEL)))
        val profile = CozyProfileState(town=town,cafeRemaining=3,cafeEvenings=2,cafePhotos=setOf("0102","1120"),
            activeDecorations = active, ownedDecorations = active, customLoveNotes = listOf("Róże ❤️"))
        repository.saveBoardState(repository.loadOrCreateBoardState(theme),profile)
        for (mode in listOf("day", "night", "auto")) {
            repository.saveSettings(repository.loadSettings().copy(lighting = mode))
            assertEquals(mode,repository.loadSettings().lighting)
            assertEquals(active,repository.loadCozyProfile().activeDecorations)
        }
        val raw = repository.exportGame()
        repository.saveCozyProfile(CozyProfileState())
        repository.resetBoardState(theme)
        assertTrue(runCatching { repository.importGame(raw.replace("Róże", "Tulipany")) }.isFailure)
        assertTrue(repository.loadCozyProfile().customLoveNotes.isEmpty())
        repository.importGame(raw)
        assertEquals(profile, repository.loadCozyProfile())
        ThemeCatalog.allThemes.forEachIndexed { index, world ->
            val board = repository.loadOrCreateBoardState(world)
            assertEquals(782, board.coins)
            assertEquals(7, board.mergeCounts[2])
            assertEquals(index * 12, board.stageIndex)
        }

        val sale=TownAction.Dispatch(town.production.jobs.getValue(Machine.STOVE),false)
        val sold=Town.apply(repository.loadOrCreateBoardState(theme),town,sale,System.currentTimeMillis())
        assertEquals(827,sold.board.coins)
        repository.saveBoardState(sold.board,profile.copy(town=sold.town))
        val restored=repository.loadCozyProfile()
        assertFalse(Machine.STOVE in restored.town.production.jobs)
        val again=Town.apply(repository.loadOrCreateBoardState(theme),restored.town,sale,System.currentTimeMillis())
        assertEquals(827,again.board.coins)

        val prefs=context.getSharedPreferences("backup_test",0)
        val legacy=org.json.JSONObject(prefs.getString("cozy_profile_v1",null)!!)
        legacy.getJSONObject("town").remove("production")
        prefs.edit().putString("cozy_profile_v1",legacy.toString()).apply()
        assertEquals(restored.copy(town=restored.town.copy(production=Production())),repository.loadCozyProfile())
    }
}
