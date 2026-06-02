package com.multichessclock.clock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockEngineTest {

    private var clock = 0L
    private fun rt() = clock

    @Test
    fun suddenDeath_deductsOnTick() {
        val engine = ClockEngine(
            TimeConfig(mode = TimingMode.SuddenDeath, mainMs = 60_000),
            2,
        )
        engine.start(rt())
        clock += 10_000
        engine.tick(rt())
        assertEquals(50_000, engine.snapshot.value.players[0].remainingMs)
    }

    @Test
    fun canadian_resetsSegmentAfterMovesPerPeriod() {
        val engine = ClockEngine(
            TimeConfig(
                mode = TimingMode.CanadianByoyomi,
                periodMs = 300_000,
                movesPerPeriod = 3,
            ),
            2,
        )
        engine.start(rt())
        repeat(5) {
            engine.endTurnAndAdvance(rt())
        }
        val p0 = engine.snapshot.value.players[0]
        assertEquals(0, p0.movesThisPeriod)
        assertEquals(300_000, p0.periodRemainingMs)
    }

    @Test
    fun canadian_flagsWhenPeriodExpires() {
        val engine = ClockEngine(
            TimeConfig(
                mode = TimingMode.CanadianByoyomi,
                periodMs = 3_000,
                movesPerPeriod = 20,
            ),
            2,
        )
        engine.start(rt())
        clock += 4_000
        engine.tick(rt())
        assertTrue(engine.snapshot.value.players[0].isFlagged)
    }

    @Test
    fun fischer_deductsOnTickAndAddsIncrementOnEndTurn() {
        val config = TimeConfig(
            mode = TimingMode.Fischer,
            initialMs = 60_000,
            incrementMs = 5_000,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 10_000
        engine.tick(rt())
        engine.endTurnAndAdvance(rt())
        val p0 = engine.snapshot.value.players[0]
        assertEquals(55_000, p0.remainingMs)
        assertEquals(1, engine.snapshot.value.activeIndex)
    }

    @Test
    fun threePlayers_advanceInOrder() {
        val engine = ClockEngine(TimeConfig(mode = TimingMode.Fischer, initialMs = 60_000), 3)
        engine.start(rt())
        assertEquals(0, engine.snapshot.value.activeIndex)
        engine.endTurnAndAdvance(rt())
        assertEquals(1, engine.snapshot.value.activeIndex)
        engine.endTurnAndAdvance(rt())
        assertEquals(2, engine.snapshot.value.activeIndex)
        engine.endTurnAndAdvance(rt())
        assertEquals(0, engine.snapshot.value.activeIndex)
    }

    @Test
    fun endTurn_skipsFlaggedPlayers() {
        val engine = ClockEngine(TimeConfig(mode = TimingMode.Fischer, initialMs = 60_000), 3)
        engine.start(rt())
        val snap = engine.snapshot.value
        val flagged = snap.players.mapIndexed { i, p ->
            if (i < 2) p.copy(isFlagged = true) else p
        }
        engine.restore(snap.copy(players = flagged, activeIndex = 2), rt())
        engine.endTurnAndAdvance(rt())
        assertEquals(2, engine.snapshot.value.activeIndex)
    }

    @Test
    fun endTurn_fromActive0_skipsFlagged0GoesTo1() {
        val engine = ClockEngine(TimeConfig(mode = TimingMode.Fischer, initialMs = 60_000), 3)
        engine.start(rt())
        val snap = engine.snapshot.value
        engine.restore(
            snap.copy(
                players = snap.players.mapIndexed { i, p ->
                    if (i == 0) p.copy(isFlagged = true) else p
                },
                activeIndex = 0,
            ),
            rt(),
        )
        engine.endTurnAndAdvance(rt())
        assertEquals(1, engine.snapshot.value.activeIndex)
    }

    @Test
    fun bronstein_delayProtectsDeduction() {
        val config = TimeConfig(
            mode = TimingMode.BronsteinDelay,
            initialMs = 60_000,
            delayMs = 5_000,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 3_000
        engine.endTurnAndAdvance(rt())
        val p0 = engine.snapshot.value.players[0]
        assertEquals(60_000, p0.remainingMs)
        clock += 10_000
        engine.endTurnAndAdvance(rt())
        val p1 = engine.snapshot.value.players[1]
        assertEquals(55_000, p1.remainingMs)
    }

    @Test
    fun bronstein_showsDelayCountdownDuringDelay() {
        val config = TimeConfig(
            mode = TimingMode.BronsteinDelay,
            initialMs = 60_000,
            delayMs = 5_000,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 2_000
        engine.tick(rt())
        val active = engine.snapshot.value.players[engine.snapshot.value.activeIndex]
        assertTrue(engine.isBronsteinInDelayPhase(active, rt()))
        assertEquals(3_000, engine.bronsteinDelayRemainingMs(active, rt()))
        assertEquals(60_000, engine.bronsteinDisplayMs(active, rt()))
    }

    @Test
    fun bronstein_liveDisplayDecreasesAfterDelay() {
        val config = TimeConfig(
            mode = TimingMode.BronsteinDelay,
            initialMs = 60_000,
            delayMs = 1_000,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 5_000
        engine.tick(rt())
        val active = engine.snapshot.value.players[engine.snapshot.value.activeIndex]
        val shown = engine.bronsteinDisplayMs(active, rt())
        assertTrue("expected live countdown below initial", shown < 60_000)
        assertEquals(56_000, shown)
    }

    @Test
    fun bronstein_tickIncrementsRevisionForUiRefresh() {
        val config = TimeConfig(
            mode = TimingMode.BronsteinDelay,
            initialMs = 60_000,
            delayMs = 5_000,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        val before = engine.snapshot.value.tickRevision
        clock += 100
        engine.tick(rt())
        assertTrue(engine.snapshot.value.tickRevision > before)
    }

    @Test
    fun bronstein_noDeductWhenElapsedLessThanDelay() {
        val config = TimeConfig(
            mode = TimingMode.BronsteinDelay,
            initialMs = 60_000,
            delayMs = 30_000,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 10_000
        engine.endTurnAndAdvance(rt())
        val p0 = engine.snapshot.value.players[0]
        assertEquals(60_000, p0.remainingMs)
    }

    @Test
    fun byoyomi_entersPeriodWhenMainExpires() {
        val config = TimeConfig(
            mode = TimingMode.Byoyomi,
            mainMs = 5_000,
            periodMs = 30_000,
            periodCount = 3,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 6_000
        engine.tick(rt())
        val p0 = engine.snapshot.value.players[0]
        assertTrue(p0.inByoyomi)
        assertEquals(0, p0.remainingMs)
        assertEquals(3, p0.periodsLeft)
    }

    @Test
    fun byoyomi_resetsPeriodOnPlayerSwitch() {
        val config = TimeConfig(
            mode = TimingMode.Byoyomi,
            mainMs = 1_000,
            periodMs = 30_000,
            periodCount = 3,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 1_000
        engine.tick(rt())
        clock += 10_000
        engine.tick(rt())
        val p0BeforeSwitch = engine.snapshot.value.players[0]
        assertTrue(p0BeforeSwitch.inByoyomi)
        assertTrue(p0BeforeSwitch.periodRemainingMs < 30_000)

        engine.endTurnAndAdvance(rt())
        assertEquals(30_000, engine.snapshot.value.players[0].periodRemainingMs)

        clock += 500
        engine.endTurnAndAdvance(rt())
        assertEquals(0, engine.snapshot.value.activeIndex)
        assertEquals(30_000, engine.snapshot.value.players[0].periodRemainingMs)
    }

    @Test
    fun byoyomi_flagsWhenPeriodsExhausted() {
        val config = TimeConfig(
            mode = TimingMode.Byoyomi,
            mainMs = 1_000,
            periodMs = 2_000,
            periodCount = 1,
        )
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 1_000
        engine.tick(rt())
        clock += 3_000
        engine.tick(rt())
        val p0 = engine.snapshot.value.players[0]
        assertTrue(p0.isFlagged || p0.periodsLeft == 0)
    }

    @Test
    fun tenPlayers_advanceFrom9to0() {
        val engine = ClockEngine(TimeConfig(mode = TimingMode.Fischer, initialMs = 60_000), 10)
        engine.start(rt())
        engine.restore(
            engine.snapshot.value.copy(activeIndex = 9),
            rt(),
        )
        engine.endTurnAndAdvance(rt())
        assertEquals(0, engine.snapshot.value.activeIndex)
    }

    @Test
    fun pause_stopsTickDeduction() {
        val config = TimeConfig(mode = TimingMode.Fischer, initialMs = 60_000)
        val engine = ClockEngine(config, 2)
        engine.start(rt())
        clock += 5_000
        engine.pause(rt())
        clock += 20_000
        engine.tick(rt())
        engine.resume(rt())
        val before = engine.snapshot.value.players[0].remainingMs
        clock += 5_000
        engine.tick(rt())
        assertTrue(before - engine.snapshot.value.players[0].remainingMs <= 5_500)
    }
}
