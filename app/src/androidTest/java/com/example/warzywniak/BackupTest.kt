package com.example.warzywniak

import androidx.test.platform.app.InstrumentationRegistry
import com.example.warzywniak.data.GameRepository
import com.example.warzywniak.data.ThemeCatalog
import com.example.warzywniak.domain.GameEngine
import com.example.warzywniak.model.CozyProfileState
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
        val profile = CozyProfileState(customLoveNotes = listOf("Róże ❤️"))
        repository.saveCozyProfile(profile)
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
    }
}
