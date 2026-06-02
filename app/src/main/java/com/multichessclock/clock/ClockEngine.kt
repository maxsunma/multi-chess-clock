package com.multichessclock.clock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GameSnapshot(
    val players: List<PlayerState>,
    val activeIndex: Int,
    val config: TimeConfig,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val playerCount: Int = players.size,
    /** Bronstein 走时时仅用于驱动 UI 刷新（扣时在换手时结算） */
    val tickRevision: Long = 0L,
)

class ClockEngine(
    private val config: TimeConfig,
    playerCount: Int,
    initialActiveIndex: Int = 0,
) {
    private val _snapshot = MutableStateFlow(buildInitialSnapshot(playerCount, initialActiveIndex))
    val snapshot: StateFlow<GameSnapshot> = _snapshot.asStateFlow()

    private var turnStartRealtime: Long = 0L

    private fun buildInitialSnapshot(count: Int, active: Int): GameSnapshot {
        val players = (0 until count).map { i -> createInitialPlayer(i) }
        return GameSnapshot(
            players = players,
            activeIndex = active.coerceIn(0, count - 1),
            config = config,
            isRunning = false,
            isPaused = false,
            playerCount = count,
        )
    }

    private fun createInitialPlayer(index: Int): PlayerState {
        return when (config.mode) {
            TimingMode.Byoyomi -> PlayerState(
                id = index,
                displayName = "Player ${index + 1}",
                remainingMs = config.mainMs,
                inByoyomi = false,
                periodsLeft = config.periodCount,
                periodRemainingMs = config.periodMs,
            )
            TimingMode.Fischer, TimingMode.BronsteinDelay, TimingMode.SuddenDeath -> PlayerState(
                id = index,
                displayName = "Player ${index + 1}",
                remainingMs = when (config.mode) {
                    TimingMode.SuddenDeath -> config.mainMs
                    else -> config.initialMs
                },
            )
            TimingMode.CanadianByoyomi -> PlayerState(
                id = index,
                displayName = "Player ${index + 1}",
                remainingMs = 0,
                inCanadianOvertime = true,
                periodRemainingMs = config.periodMs,
                movesThisPeriod = 0,
                movesPerPeriodTarget = config.movesPerPeriod,
            )
        }
    }

    fun start(now: Long = realtime()) {
        val s = _snapshot.value
        if (s.isRunning && !s.isPaused) return
        turnStartRealtime = now
        _snapshot.value = s.copy(isRunning = true, isPaused = false)
    }

    fun pause(now: Long = realtime()) {
        val s = _snapshot.value
        if (!s.isRunning || s.isPaused) return
        settleActiveElapsed(now)
        _snapshot.value = s.copy(isPaused = true)
    }

    fun resume(now: Long = realtime()) {
        val s = _snapshot.value
        if (!s.isRunning || !s.isPaused) return
        turnStartRealtime = now
        _snapshot.value = s.copy(isPaused = false)
    }

    fun reset(playerCount: Int = _snapshot.value.playerCount) {
        _snapshot.value = buildInitialSnapshot(playerCount, 0)
        turnStartRealtime = 0L
    }

    fun endTurnAndAdvance(now: Long = realtime()) {
        val s = _snapshot.value
        if (!s.isRunning || s.isPaused) return

        val current = s.activeIndex
        settleActiveOnSwitch(now)

        var players = _snapshot.value.players.toMutableList()
        var finished = players[current]

        when (config.mode) {
            TimingMode.Fischer -> if (!finished.isFlagged) {
                finished = finished.copy(remainingMs = finished.remainingMs + config.incrementMs)
            }
            TimingMode.CanadianByoyomi -> if (!finished.isFlagged) {
                finished = onCanadianTurnEnd(finished)
            }
            TimingMode.Byoyomi -> if (!finished.isFlagged) {
                finished = onJapaneseByoyomiTurnEnd(finished)
            }
            else -> Unit
        }

        players[current] = finished

        val next = nextNonFlagged(current)
        if (config.mode == TimingMode.Byoyomi) {
            val nextPlayer = players[next]
            if (nextPlayer.inByoyomi && !nextPlayer.isFlagged) {
                players[next] = nextPlayer.copy(periodRemainingMs = config.periodMs)
            }
        }
        _snapshot.value = _snapshot.value.copy(players = players, activeIndex = next)
        turnStartRealtime = now
    }

    private fun nextNonFlagged(fromIndex: Int): Int {
        val s = _snapshot.value
        val n = s.players.size
        if (n == 0) return 0
        for (i in 1 until n) {
            val idx = (fromIndex + i) % n
            if (!s.players[idx].isFlagged) return idx
        }
        return s.activeIndex
    }

    fun tick(now: Long = realtime()) {
        val s = _snapshot.value
        if (!s.isRunning || s.isPaused) return

        if (config.mode == TimingMode.BronsteinDelay) {
            _snapshot.value = s.copy(tickRevision = s.tickRevision + 1)
            return
        }

        val delta = now - turnStartRealtime
        if (delta <= 0) return

        turnStartRealtime = now
        val players = s.players.toMutableList()
        val active = players[s.activeIndex]
        if (active.isFlagged) return

        players[s.activeIndex] = when (config.mode) {
            TimingMode.Byoyomi -> tickJapaneseByoyomi(active, delta)
            TimingMode.Fischer, TimingMode.SuddenDeath -> tickSimple(active, delta)
            TimingMode.BronsteinDelay -> active
            TimingMode.CanadianByoyomi -> tickCanadian(active, delta)
        }

        _snapshot.value = s.copy(players = players)
    }

    private fun tickSimple(player: PlayerState, delta: Long): PlayerState {
        val newRemaining = (player.remainingMs - delta).coerceAtLeast(0)
        return player.copy(
            remainingMs = newRemaining,
            isFlagged = newRemaining <= 0,
        )
    }

    private fun tickCanadian(player: PlayerState, delta: Long): PlayerState {
        val newPeriod = (player.periodRemainingMs - delta).coerceAtLeast(0)
        return if (newPeriod <= 0) {
            player.copy(periodRemainingMs = 0, isFlagged = true)
        } else {
            player.copy(periodRemainingMs = newPeriod)
        }
    }

    private fun onCanadianTurnEnd(player: PlayerState): PlayerState {
        val moves = player.movesThisPeriod + 1
        return if (moves >= config.movesPerPeriod) {
            player.copy(
                movesThisPeriod = 0,
                periodRemainingMs = config.periodMs,
            )
        } else {
            player.copy(movesThisPeriod = moves)
        }
    }

    /** 日式读秒：本步在段内完成则重置段时；换手后下一位读秒玩家从满段开始 */
    private fun onJapaneseByoyomiTurnEnd(player: PlayerState): PlayerState {
        if (!player.inByoyomi) return player
        return if (player.periodRemainingMs > 0) {
            player.copy(periodRemainingMs = config.periodMs)
        } else {
            player
        }
    }

    private fun tickJapaneseByoyomi(player: PlayerState, delta: Long): PlayerState {
        if (!player.inByoyomi) {
            val newRemaining = (player.remainingMs - delta).coerceAtLeast(0)
            return if (newRemaining <= 0) {
                if (player.periodsLeft > 0) {
                    var periodLeft = player.periodRemainingMs - delta
                    var periods = player.periodsLeft
                    while (periodLeft <= 0 && periods > 0) {
                        periods--
                        periodLeft += config.periodMs
                    }
                    if (periods <= 0 && periodLeft <= 0) {
                        player.copy(
                            remainingMs = 0,
                            inByoyomi = true,
                            periodsLeft = 0,
                            periodRemainingMs = 0,
                            isFlagged = true,
                        )
                    } else {
                        player.copy(
                            remainingMs = 0,
                            inByoyomi = true,
                            periodsLeft = periods,
                            periodRemainingMs = periodLeft.coerceAtLeast(0),
                        )
                    }
                } else {
                    player.copy(remainingMs = 0, isFlagged = true)
                }
            } else {
                player.copy(remainingMs = newRemaining)
            }
        } else {
            var periodLeft = player.periodRemainingMs - delta
            var periods = player.periodsLeft
            while (periodLeft <= 0 && periods > 0) {
                periods--
                periodLeft += config.periodMs
            }
            return if (periods <= 0 && periodLeft <= 0) {
                player.copy(
                    periodRemainingMs = 0,
                    periodsLeft = 0,
                    isFlagged = true,
                )
            } else {
                player.copy(
                    periodRemainingMs = periodLeft,
                    periodsLeft = periods,
                )
            }
        }
    }

    private fun settleActiveElapsed(now: Long) {
        val s = _snapshot.value
        if (!s.isRunning) return
        val delta = now - turnStartRealtime
        if (delta <= 0) return
        turnStartRealtime = now
        val players = s.players.toMutableList()
        val active = players[s.activeIndex]
        if (!active.isFlagged) {
            players[s.activeIndex] = when (config.mode) {
                TimingMode.Byoyomi -> tickJapaneseByoyomi(active, delta)
                TimingMode.Fischer, TimingMode.SuddenDeath -> tickSimple(active, delta)
                TimingMode.BronsteinDelay -> settleBronstein(active, delta)
                TimingMode.CanadianByoyomi -> tickCanadian(active, delta)
            }
            _snapshot.value = s.copy(players = players)
        }
    }

    private fun settleActiveOnSwitch(now: Long) {
        val s = _snapshot.value
        val delta = now - turnStartRealtime
        if (delta <= 0) return

        val players = s.players.toMutableList()
        val active = players[s.activeIndex]
        if (active.isFlagged) return

        players[s.activeIndex] = when (config.mode) {
            TimingMode.Byoyomi -> tickJapaneseByoyomi(active, delta)
            TimingMode.Fischer, TimingMode.SuddenDeath -> tickSimple(active, delta)
            TimingMode.BronsteinDelay -> settleBronstein(active, delta)
            TimingMode.CanadianByoyomi -> tickCanadian(active, delta)
        }
        _snapshot.value = s.copy(players = players)
    }

    private fun settleBronstein(player: PlayerState, elapsed: Long): PlayerState {
        val deduct = (elapsed - config.delayMs).coerceAtLeast(0).coerceAtMost(elapsed)
        val newRemaining = (player.remainingMs - deduct).coerceAtLeast(0)
        return player.copy(
            remainingMs = newRemaining,
            isFlagged = newRemaining <= 0,
        )
    }

    fun bronsteinDisplayMs(player: PlayerState, now: Long = realtime()): Long {
        if (player.isFlagged) return 0
        val s = _snapshot.value
        if (!s.isRunning || s.isPaused || s.players[s.activeIndex].id != player.id) {
            return player.remainingMs
        }
        val elapsed = now - turnStartRealtime
        val deduct = (elapsed - config.delayMs).coerceAtLeast(0).coerceAtMost(elapsed)
        return (player.remainingMs - deduct).coerceAtLeast(0)
    }

    fun isBronsteinInDelayPhase(player: PlayerState, now: Long = realtime()): Boolean {
        if (config.mode != TimingMode.BronsteinDelay || player.isFlagged) return false
        val s = _snapshot.value
        if (!s.isRunning || s.isPaused || s.players[s.activeIndex].id != player.id) return false
        return now - turnStartRealtime < config.delayMs
    }

    fun bronsteinDelayRemainingMs(player: PlayerState, now: Long = realtime()): Long {
        if (!isBronsteinInDelayPhase(player, now)) return 0L
        return (config.delayMs - (now - turnStartRealtime)).coerceAtLeast(0)
    }

    fun restore(snapshot: GameSnapshot, turnStart: Long) {
        _snapshot.value = snapshot
        turnStartRealtime = turnStart
    }

    fun turnStartRealtime(): Long = turnStartRealtime

    companion object {
        fun realtime(): Long = android.os.SystemClock.elapsedRealtime()
    }
}
