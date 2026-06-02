package com.multichessclock.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.multichessclock.R

/**
 * Switch click: one-shot. Countdown tick: loops (~7s clip) while low-time window is active.
 */
class GameSoundPlayer(context: Context) {

    private val appContext = context.applicationContext
    private var switchPlayer: MediaPlayer? = null
    private var countdownPlayer: MediaPlayer? = null

    fun playPlayerSwitch() {
        releaseSwitch()
        switchPlayer = createPlayer(R.raw.sfx_player_switch, loop = false)?.also { player ->
            player.setOnCompletionListener {
                try {
                    player.release()
                } catch (_: Exception) { }
                if (switchPlayer === player) switchPlayer = null
            }
            player.start()
        }
    }

    fun startCountdownLoop() {
        if (countdownPlayer?.isPlaying == true) return
        stopCountdownLoop()
        countdownPlayer = createPlayer(R.raw.sfx_countdown_tick, loop = true)?.also { it.start() }
    }

    fun stopCountdownLoop() {
        countdownPlayer?.run {
            try {
                if (isPlaying) stop()
            } catch (_: IllegalStateException) { }
            release()
        }
        countdownPlayer = null
    }

    fun release() {
        stopCountdownLoop()
        releaseSwitch()
    }

    private fun releaseSwitch() {
        switchPlayer?.run {
            try {
                if (isPlaying) stop()
            } catch (_: IllegalStateException) { }
            release()
        }
        switchPlayer = null
    }

    private fun createPlayer(resId: Int, loop: Boolean): MediaPlayer? {
        return try {
            MediaPlayer.create(appContext, resId)?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                isLooping = loop
            }
        } catch (_: Exception) {
            null
        }
    }
}
