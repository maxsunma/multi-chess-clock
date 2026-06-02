package com.multichessclock.viewmodel



import android.app.Application

import android.content.pm.PackageManager

import android.os.SystemClock

import android.os.VibrationEffect

import android.os.Vibrator

import android.os.VibratorManager

import androidx.core.content.ContextCompat

import androidx.lifecycle.AndroidViewModel

import androidx.lifecycle.SavedStateHandle

import androidx.lifecycle.viewModelScope

import com.multichessclock.clock.ClockEngine

import com.multichessclock.clock.GameSnapshot

import com.multichessclock.clock.PlayerState

import com.multichessclock.clock.TimeConfig

import com.multichessclock.clock.TimingMode

import com.multichessclock.util.GameSoundPlayer
import com.multichessclock.util.UserSettingsRepository

import kotlinx.coroutines.Job

import kotlinx.coroutines.delay

import kotlinx.coroutines.flow.MutableStateFlow

import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.flow.asStateFlow

import kotlinx.coroutines.isActive

import kotlinx.coroutines.launch



class GameViewModel(

    application: Application,

    private val savedState: SavedStateHandle,

) : AndroidViewModel(application) {



    private var engine: ClockEngine? = null

    private var tickJob: Job? = null

    private var collectJob: Job? = null

    private var lastTickSecond: Int = -1

    private var lastFlaggedMask: BooleanArray = booleanArrayOf()

    private var timeoutDetectionEnabled = false

    private var countdownLoopActive = false

    private val sounds = GameSoundPlayer(application)

    private val userSettings = UserSettingsRepository(application)



    private val _snapshot = MutableStateFlow<GameSnapshot?>(null)

    val snapshot: StateFlow<GameSnapshot?> = _snapshot.asStateFlow()



    private val _preferences = MutableStateFlow(userSettings.load(savedState))

    val preferences: StateFlow<GamePreferences> = _preferences.asStateFlow()



    private val _showSettings = MutableStateFlow(false)

    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _pauseMenuVisible = MutableStateFlow(false)

    val pauseMenuVisible: StateFlow<Boolean> = _pauseMenuVisible.asStateFlow()



    private val _timeoutDialog = MutableStateFlow<TimeoutDialogState?>(null)

    val timeoutDialog: StateFlow<TimeoutDialogState?> = _timeoutDialog.asStateFlow()



    fun hasRestoredGame(): Boolean =

        savedState.get<Boolean>(KEY_RUNNING) == true &&

            savedState.get<TimeConfig>(KEY_CONFIG) != null



    fun initGame(config: TimeConfig, playerCount: Int) {

        tickJob?.cancel()

        collectJob?.cancel()

        stopCountdownLoop()

        resetTimeoutTracking()

        val e = ClockEngine(config, playerCount)

        engine = e

        _snapshot.value = e.snapshot.value

        collectJob = viewModelScope.launch {

            e.snapshot.collect { snap ->

                onEngineSnapshot(snap)

            }

        }

        e.start()

        startTicker()

        persistSnapshot(e.snapshot.value)

    }



    fun loadFromSavedState() {

        val rawConfig = savedState.get<TimeConfig>(KEY_CONFIG) ?: return
        val config = TimingMode.fromStoredName(savedState.get<String>(KEY_CONFIG_MODE))
            ?.let { rawConfig.copy(mode = it) }
            ?: rawConfig

        val count = savedState.get<Int>(KEY_PLAYER_COUNT) ?: return

        val wasRunning = savedState.get<Boolean>(KEY_RUNNING) ?: false

        val wasPaused = savedState.get<Boolean>(KEY_PAUSED) ?: true

        val active = savedState.get<Int>(KEY_ACTIVE) ?: 0



        collectJob?.cancel()

        stopCountdownLoop()

        resetTimeoutTracking()

        val e = ClockEngine(config, count, active)

        engine = e

        _snapshot.value = e.snapshot.value

        collectJob = viewModelScope.launch {

            e.snapshot.collect { snap ->

                onEngineSnapshot(snap)

            }

        }

        if (wasRunning) {

            e.start(SystemClock.elapsedRealtime())

            if (wasPaused) e.pause()

            else startTicker()

        }

    }



    private fun startTicker() {

        tickJob?.cancel()

        tickJob = viewModelScope.launch {

            while (isActive) {

                engine?.tick()

                delay(100)

            }

        }

    }



    fun onPlayerPressed(index: Int) {

        val snap = _snapshot.value ?: return

        if (!snap.isRunning || snap.isPaused) return

        if (index != snap.activeIndex) return

        engine?.endTurnAndAdvance()

        feedbackPlayerSwitch()

    }



    fun pause() {

        engine?.pause()

        tickJob?.cancel()

        stopCountdownLoop()

    }



    fun resume() {

        if (_timeoutDialog.value != null) return

        _pauseMenuVisible.value = false

        engine?.resume()

        startTicker()

    }



    fun pauseWithMenu() {

        if (_timeoutDialog.value != null) return

        val s = _snapshot.value ?: return

        if (!s.isPaused) pause()

        _pauseMenuVisible.value = true

    }



    fun toggleQuickPause() {

        if (_timeoutDialog.value != null) return

        val s = _snapshot.value ?: return

        if (s.isPaused) resume() else pause()

    }



    fun onBackFromGame(onExitToSetup: () -> Unit) {

        if (_timeoutDialog.value != null) return

        val s = _snapshot.value ?: return

        if (!s.isPaused) {

            pauseWithMenu()

        } else {

            onExitToSetup()

        }

    }



    fun togglePause() {

        toggleQuickPause()

    }



    fun resetGame() {

        tickJob?.cancel()

        val count = _snapshot.value?.playerCount ?: 2

        engine?.reset(count)

        engine?.start()

        startTicker()

        lastTickSecond = -1

        stopCountdownLoop()

        resetTimeoutTracking()

        _timeoutDialog.value = null

        _pauseMenuVisible.value = false

    }



    fun continueAfterTimeout() {

        _timeoutDialog.value = null

        val snap = _snapshot.value ?: return

        if (snap.players.getOrNull(snap.activeIndex)?.isFlagged == true) {

            engine?.endTurnAndAdvance()

            feedbackPlayerSwitch()

        }

        resume()

    }



    fun endGame() {

        tickJob?.cancel()

        collectJob?.cancel()

        stopCountdownLoop()

        sounds.release()

        engine = null

        _snapshot.value = null

        _timeoutDialog.value = null

        resetTimeoutTracking()

        _pauseMenuVisible.value = false

        savedState.remove<TimeConfig>(KEY_CONFIG)

        savedState[KEY_RUNNING] = false

        savedState[KEY_PAUSED] = true

    }



    fun setShowSettings(show: Boolean) {

        _showSettings.value = show

    }



    fun updatePreferences(prefs: GamePreferences) {

        _preferences.value = prefs

        userSettings.save(prefs)

        if (!prefs.countdownSoundOn) {

            stopCountdownLoop()

        }

    }



    fun displayMsFor(player: PlayerState): Long {

        val e = engine ?: return player.displayRemainingMs()

        val snap = _snapshot.value ?: return player.displayRemainingMs()

        if (snap.config.mode == TimingMode.BronsteinDelay &&

            snap.isRunning &&

            !snap.isPaused &&

            snap.players[snap.activeIndex].id == player.id

        ) {

            if (e.isBronsteinInDelayPhase(player)) {

                return e.bronsteinDelayRemainingMs(player)

            }

            return e.bronsteinDisplayMs(player)

        }

        return player.displayRemainingMs()

    }



    fun isBronsteinInDelay(player: PlayerState): Boolean {

        val e = engine ?: return false

        val snap = _snapshot.value ?: return false

        if (snap.config.mode != TimingMode.BronsteinDelay) return false

        if (!snap.isRunning || snap.isPaused) return false

        if (snap.players[snap.activeIndex].id != player.id) return false

        return e.isBronsteinInDelayPhase(player)

    }



    private fun persistSnapshot(snap: GameSnapshot) {

        savedState[KEY_CONFIG] = snap.config

        savedState[KEY_PLAYER_COUNT] = snap.playerCount

        savedState[KEY_ACTIVE] = snap.activeIndex

        savedState[KEY_RUNNING] = snap.isRunning

        savedState[KEY_PAUSED] = snap.isPaused

        savedState[KEY_CONFIG_MODE] = snap.config.mode.name

    }



    private fun onEngineSnapshot(snap: GameSnapshot) {

        if (!timeoutDetectionEnabled) {

            lastFlaggedMask = snap.players.map { it.isFlagged }.toBooleanArray()

            timeoutDetectionEnabled = true

        } else {

            checkPlayerTimeout(snap)

            lastFlaggedMask = snap.players.map { it.isFlagged }.toBooleanArray()

        }

        _snapshot.value = snap

        persistSnapshot(snap)

        checkLowTimeAlert(snap)

    }



    private fun checkPlayerTimeout(snap: GameSnapshot) {

        if (_timeoutDialog.value != null) return

        if (!snap.isRunning) return

        snap.players.forEachIndexed { index, player ->

            val wasFlagged = lastFlaggedMask.getOrNull(index) ?: false

            if (player.isFlagged && !wasFlagged) {

                handlePlayerTimeout(index, snap)

                return

            }

        }

    }



    private fun handlePlayerTimeout(playerIndex: Int, snap: GameSnapshot) {

        pause()

        stopCountdownLoop()

        val flaggedCount = snap.players.count { it.isFlagged }

        val canContinue = canContinueAfterTimeout(flaggedCount, snap.playerCount)

        _timeoutDialog.value = TimeoutDialogState(playerIndex, canContinue)

        val prefs = _preferences.value

        if (prefs.vibrateOn) vibratePulse(durationMs = 40)

    }



    private fun resetTimeoutTracking() {

        lastFlaggedMask = booleanArrayOf()

        timeoutDetectionEnabled = false

    }



    private fun checkLowTimeAlert(snap: GameSnapshot) {

        if (_timeoutDialog.value != null) return

        if (!snap.isRunning || snap.isPaused) {

            stopCountdownLoop()

            return

        }

        val prefs = _preferences.value

        val active = snap.players.getOrNull(snap.activeIndex) ?: return

        val ms = displayMsFor(active)

        if (ms <= 0 || ms >= prefs.lowTimeThresholdMs) {

            lastTickSecond = -1

            stopCountdownLoop()

            return

        }

        val sec = ((ms + 999) / 1000).toInt()

        if (prefs.countdownSoundOn) {

            startCountdownLoop()

        } else {

            stopCountdownLoop()

        }

        if (sec == lastTickSecond) return

        lastTickSecond = sec

        if (prefs.vibrateOn) {

            vibratePulse(durationMs = 40)

        }

    }



    private fun startCountdownLoop() {

        if (countdownLoopActive) return

        sounds.startCountdownLoop()

        countdownLoopActive = true

    }



    private fun stopCountdownLoop() {

        if (!countdownLoopActive) return

        sounds.stopCountdownLoop()

        countdownLoopActive = false

    }



    private fun feedbackPlayerSwitch() {

        val prefs = _preferences.value

        if (prefs.switchSoundOn) sounds.playPlayerSwitch()

        if (prefs.vibrateOn) vibratePulse(durationMs = 22, light = true)

    }



    private fun vibratePulse(durationMs: Long, light: Boolean = false) {

        val ctx = getApplication<Application>()

        if (ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.VIBRATE) !=

            PackageManager.PERMISSION_GRANTED

        ) {

            return

        }

        try {

            val vibrator = if (android.os.Build.VERSION.SDK_INT >= 31) {

                val mgr = ctx.getSystemService(VibratorManager::class.java)

                mgr?.defaultVibrator

            } else {

                @Suppress("DEPRECATION")

                ctx.getSystemService(Vibrator::class.java)

            } ?: return

            if (android.os.Build.VERSION.SDK_INT >= 26) {

                val amplitude = if (light) 72 else VibrationEffect.DEFAULT_AMPLITUDE

                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))

            } else {

                @Suppress("DEPRECATION")

                vibrator.vibrate(durationMs)

            }

        } catch (_: SecurityException) { }

    }



    override fun onCleared() {

        tickJob?.cancel()

        collectJob?.cancel()

        sounds.release()

        super.onCleared()

    }



    companion object {

        const val KEY_CONFIG = "config"

        const val KEY_PLAYER_COUNT = "player_count"

        const val KEY_ACTIVE = "active_index"

        const val KEY_RUNNING = "is_running"

        const val KEY_PAUSED = "is_paused"

        const val KEY_CONFIG_MODE = "config_mode"

    }

}


