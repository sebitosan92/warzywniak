package com.example.warzywniak.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.warzywniak.R
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class SoundPlayer(context: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(6)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val sounds = listOf(R.raw.fx_drop, R.raw.fx_join, R.raw.fx_discover, R.raw.fx_unlock,
        R.raw.fx_stage, R.raw.fx_bells, R.raw.fx_order, R.raw.fx_error, R.raw.fx_chime)
        .associateWith { pool.load(context, it, 1) }

    private fun play(enabled: Boolean, id: Int, gain: Float, rate: Float = 1f) {
        if (enabled) pool.play(sounds.getValue(id), gain, gain, 1, 0, rate)
    }
    fun playSpawn(enabled: Boolean) = play(enabled, R.raw.fx_drop, .26f)
    fun playMerge(enabled: Boolean, level: Int) =
        play(enabled, R.raw.fx_join, .37f, .9f + level.coerceIn(1,12) * .028f)
    fun playDiscovery(enabled: Boolean) = play(enabled, R.raw.fx_discover, .48f)
    fun playTileUnlock(enabled: Boolean) = play(enabled, R.raw.fx_unlock, .4f)
    fun playStageComplete(enabled: Boolean) = play(enabled, R.raw.fx_stage, .52f)
    fun playSleighBells(enabled: Boolean) = play(enabled, R.raw.fx_bells, .42f)
    fun playOrderDelivered(enabled: Boolean) = play(enabled, R.raw.fx_order, .46f)
    fun playError(enabled: Boolean) = play(enabled, R.raw.fx_error, .22f)
    fun playCozyChime(enabled: Boolean = true) = play(enabled, R.raw.fx_chime, .34f)
    fun release() = pool.release()
}

class HapticController(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun tap(enabled: Boolean) {
        if (!enabled) return
        vibrate(14L, 70)
    }

    fun merge(enabled: Boolean) {
        if (!enabled) return
        vibrate(24L, 120)
    }

    fun discovery(enabled: Boolean) {
        if (!enabled) return
        vibrate(42L, 180)
    }

    fun warning(enabled: Boolean) {
        if (!enabled) return
        vibrate(32L, 140)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            val effect = VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
            vib.vibrate(effect)
        } catch (_: Throwable) {
        }
    }
}
