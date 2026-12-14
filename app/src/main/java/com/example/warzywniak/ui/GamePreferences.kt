package com.example.warzywniak.ui

import android.media.AudioTrack
import android.media.AudioFormat
import android.media.AudioAttributes
import android.widget.Toast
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
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Wczytać kopię gry?") },
        text = { Text("Wybrany zapis zastąpi postęp we wszystkich światach, portfel i liściki. Najpierw możesz wyeksportować obecną grę.") },
        confirmButton = { TextButton(onClick = {
            confirm = false
            load.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
        }) { Text("Wybierz zapis") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Anuluj") } }
    )
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Zen • bez kosztu energii", Modifier.weight(1f))
            Switch(settings.zen, { vm.updatePreferences(settings.copy(zen = it)) })
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Podpowiedź po 10 s", Modifier.weight(1f))
            Switch(settings.hints, { vm.updatePreferences(settings.copy(hints = it)) })
        }
        Text("Muzyka • ${settings.musicVolume}%")
        Slider(settings.musicVolume.toFloat(), { vm.updatePreferences(settings.copy(musicVolume = it.roundToInt())) },
            valueRange = 0f..100f)
        Text("Kopia zawiera wszystkie światy i prywatne liściki w jawnym tekście.",
            style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            OutlinedButton({ save.launch("Warzywniak.json") }, enabled = !busy) { Text("Eksport") }
            OutlinedButton({ confirm = true }, enabled = !busy) { Text("Import") }
        }
    }
}

// A repeating bell phrase, synthesized locally once per playback session.
private fun bellLoop(): ShortArray {
    val rate = 16000
    val beat = rate * 3 / 5
    val notes = listOf(60, 67, 76, 72, 67, 0, 74, 0, 57, 64, 72, 76, 71, 0, 69, 0,
        53, 60, 69, 72, 76, 0, 72, 0, 55, 62, 71, 74, 67, 0, 62, 0)
    val wave = DoubleArray(beat * notes.size)
    notes.forEachIndexed { index, note ->
        if (note > 0) {
            val omega = 2 * PI * 440 * 2.0.pow((note - 69) / 12.0) / rate
            for (i in 0 until beat * 5) {
                val time = i.toDouble() / rate
                val gain = min(1.0, time * 35) * exp(-2.6 * time)
                wave[(index * beat + i) % wave.size] += gain * (sin(omega * i) + .18 * sin(omega * i * 2))
            }
        }
    }
    return ShortArray(wave.size) { (wave[it] * 9000).toInt().toShort() }
}

@Composable
internal fun Music(volume: Int) {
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
    var track by remember { mutableStateOf<AudioTrack?>(null) }
    LaunchedEffect(Unit) {
        val samples = withContext(Dispatchers.Default) { bellLoop() }
        val player = runCatching {
            AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(AudioFormat.Builder().setSampleRate(16000)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(samples.size * 2).build()
        }.getOrNull() ?: return@LaunchedEffect
        try {
            if (player.write(samples, 0, samples.size) != samples.size) return@LaunchedEffect
            player.setLoopPoints(0, samples.size, -1)
            player.setVolume(volume / 100f)
            player.play()
            track = player
            awaitCancellation()
        } finally {
            track = null
            player.release()
        }
    }
    SideEffect { track?.setVolume(volume / 100f) }
}
