package com.example.warzywniak.ui

import com.example.warzywniak.R
import android.widget.Toast
import com.example.warzywniak.ui.components.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.warzywniak.model.AppSettings
import com.example.warzywniak.viewmodel.GameViewModel
import kotlinx.coroutines.*
import kotlin.math.*

@Composable
internal fun GamePreferences(vm: GameViewModel, settings: AppSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    fun report(message: String) = Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                val json = vm.exportGame().toByteArray()
                withContext(Dispatchers.IO) {
                    requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { it.write(json) }
                }
                report("Zapisano kopię gry")
            } catch (_: Exception) {
                report("Nie udało się zapisać kopii")
            } finally { busy = false }
        }
    }
    val load = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                val raw = withContext(Dispatchers.IO) {
                    requireNotNull(context.contentResolver.openInputStream(uri)).bufferedReader().use { reader ->
                        val buffer = CharArray(8192)
                        buildString {
                            while (true) {
                                val n = reader.read(buffer)
                                if (n < 0) break
                                require(length + n <= 2_000_000)
                                append(buffer, 0, n)
                            }
                        }
                    }
                }
                vm.importGame(raw)
            } catch (_: Exception) {
                report("Nie udało się wczytać kopii. Sprawdź plik gry.")
            } finally { busy = false }
        }
    }
    if (confirm) CasualDialogShell("Wczytać kopię gry?", onDismiss = { confirm = false }) {
        Text("Wybrany zapis zastąpi postęp we wszystkich światach, portfel i liściki. Najpierw możesz wyeksportować obecną grę.")
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = { confirm = false }) { Text("Anuluj") }
            GlossyPillButton(onClick = {
                confirm = false
                load.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
            },topColor = CasualColors.GreenTop,bottomColor = CasualColors.GreenBottom) {
                CasualShadowText("Wybierz zapis")
            }
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Zen • bez kosztu energii", Modifier.weight(1f))
            Switch(settings.zen, { vm.updatePreferences(settings.copy(zen = it)) }, colors = SwitchDefaults.colors(checkedTrackColor = CasualColors.GreenBottom))
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Podpowiedź po 10 s", Modifier.weight(1f))
            Switch(settings.hints, { vm.updatePreferences(settings.copy(hints = it)) }, colors = SwitchDefaults.colors(checkedTrackColor = CasualColors.GreenBottom))
        }
        Text("Oświetlenie",style = MaterialTheme.typography.titleSmall)
        Text("Auto włącza noc od 19.00 do 7.00.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(6.dp))
        LightingPicker(settings.lighting) { vm.updatePreferences(settings.copy(lighting = it)) }
        Spacer(Modifier.height(8.dp))
        Text("Muzyka • ${settings.musicVolume}%")
        Slider(settings.musicVolume.toFloat(), { vm.updatePreferences(settings.copy(musicVolume = it.roundToInt())) },
            valueRange = 0f..100f, colors = SliderDefaults.colors(thumbColor = CasualColors.GoldDark, activeTrackColor = CasualColors.GreenBottom))
        Text("Kopia zawiera wszystkie światy i prywatne liściki w jawnym tekście.",
            style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            OutlinedButton({ save.launch("Warzywniak.json") }, enabled = !busy) { Text("Eksport") }
            OutlinedButton({ confirm = true }, enabled = !busy) { Text("Import") }
        }
    }
}

@Composable
internal fun Music(volume: Int, night: Boolean) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var playing by remember { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            playing = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    if (!playing || volume == 0) return
    val track = if (night) R.raw.evening else R.raw.morning
    val player = remember(track) { android.media.MediaPlayer.create(context, track) } ?: return
    val gain = volume * .004f
    DisposableEffect(player) {
        player.isLooping = true
        player.setVolume(gain, gain)
        player.start()
        onDispose { player.release() }
    }
    SideEffect { player.setVolume(gain, gain) }
}
