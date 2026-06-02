package com.multichessclock.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.multichessclock.R
import com.multichessclock.clock.TimeConfig
import com.multichessclock.clock.TimingMode
import com.multichessclock.util.SetupSettingsRepository
import com.multichessclock.viewmodel.SetupUiState

/** 设置页按计时机制展示的顺序 */
private val SETUP_MODE_ORDER = listOf(
    TimingMode.SuddenDeath,
    TimingMode.Fischer,
    TimingMode.BronsteinDelay,
    TimingMode.Byoyomi,
    TimingMode.CanadianByoyomi,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    onStart: (TimeConfig, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val setupRepo = remember(context) { SetupSettingsRepository(context) }
    var state by remember { mutableStateOf(setupRepo.load()) }
    var count by remember { mutableIntStateOf(state.playerCount) }

    LaunchedEffect(state, count) {
        setupRepo.save(state.copy(playerCount = count))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.setup_title),
            style = MaterialTheme.typography.headlineLarge,
        )

        Text(stringResource(R.string.player_count), style = MaterialTheme.typography.titleLarge)
        Text("$count", style = MaterialTheme.typography.bodyLarge)
        Slider(
            value = count.toFloat(),
            onValueChange = { count = it.toInt().coerceIn(2, 10) },
            valueRange = 2f..10f,
            steps = 7,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(stringResource(R.string.timing_mode), style = MaterialTheme.typography.titleLarge)
        ModeSelector(
            selected = state.config.mode,
            onSelect = { mode -> state = state.withMode(mode) },
        )

        PresetRow(
            mode = state.config.mode,
            onApply = { state = state.copy(config = it) },
        )

        when (state.config.mode) {
            TimingMode.SuddenDeath -> SuddenDeathFields(
                config = state.config,
                onChange = { state = state.copy(config = it) },
            )
            TimingMode.Fischer -> FischerFields(
                config = state.config,
                onChange = { state = state.copy(config = it) },
            )
            TimingMode.BronsteinDelay -> BronsteinFields(
                config = state.config,
                onChange = { state = state.copy(config = it) },
            )
            TimingMode.Byoyomi -> JapaneseByoyomiFields(
                config = state.config,
                onChange = { state = state.copy(config = it) },
            )
            TimingMode.CanadianByoyomi -> CanadianByoyomiFields(
                config = state.config,
                onChange = { state = state.copy(config = it) },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                state = state.copy(playerCount = count)
                onStart(state.config, count)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.start_game))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModeSelector(selected: TimingMode, onSelect: (TimingMode) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SETUP_MODE_ORDER.forEach { mode ->
            FilterChip(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                label = { Text(modeLabel(mode)) },
            )
        }
    }
}

@Composable
private fun modeLabel(mode: TimingMode): String = when (mode) {
    TimingMode.SuddenDeath -> stringResource(R.string.mode_sudden_death)
    TimingMode.Fischer -> stringResource(R.string.mode_fischer)
    TimingMode.BronsteinDelay -> stringResource(R.string.mode_bronstein)
    TimingMode.Byoyomi -> stringResource(R.string.mode_byoyomi)
    TimingMode.CanadianByoyomi -> stringResource(R.string.mode_canadian_byoyomi)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetRow(mode: TimingMode, onApply: (TimeConfig) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        when (mode) {
            TimingMode.SuddenDeath -> {
                PresetChip(stringResource(R.string.preset_3_0)) {
                    onApply(TimeConfig(mode = TimingMode.SuddenDeath, mainMs = 3 * 60_000L))
                }
                PresetChip(stringResource(R.string.preset_5_0)) {
                    onApply(TimeConfig(mode = TimingMode.SuddenDeath, mainMs = 5 * 60_000L))
                }
                PresetChip(stringResource(R.string.preset_10_0)) {
                    onApply(TimeConfig(mode = TimingMode.SuddenDeath, mainMs = 10 * 60_000L))
                }
                PresetChip(stringResource(R.string.preset_30min)) {
                    onApply(TimeConfig(mode = TimingMode.SuddenDeath, mainMs = 30 * 60_000L))
                }
            }
            TimingMode.Fischer -> {
                PresetChip(stringResource(R.string.preset_5_3)) {
                    onApply(TimeConfig(mode = TimingMode.Fischer, initialMs = 5 * 60_000L, incrementMs = 3_000L))
                }
                PresetChip(stringResource(R.string.preset_10_5)) {
                    onApply(TimeConfig(mode = TimingMode.Fischer, initialMs = 10 * 60_000L, incrementMs = 5_000L))
                }
                PresetChip(stringResource(R.string.preset_15_10)) {
                    onApply(TimeConfig(mode = TimingMode.Fischer, initialMs = 15 * 60_000L, incrementMs = 10_000L))
                }
                PresetChip(stringResource(R.string.preset_30min)) {
                    onApply(TimeConfig(mode = TimingMode.Fischer, initialMs = 30 * 60_000L, incrementMs = 0))
                }
            }
            TimingMode.BronsteinDelay -> {
                PresetChip(stringResource(R.string.preset_5_3)) {
                    onApply(TimeConfig(mode = TimingMode.BronsteinDelay, initialMs = 5 * 60_000L, delayMs = 3_000L))
                }
                PresetChip(stringResource(R.string.preset_15_10)) {
                    onApply(TimeConfig(mode = TimingMode.BronsteinDelay, initialMs = 15 * 60_000L, delayMs = 10_000L))
                }
            }
            TimingMode.Byoyomi -> {
                PresetChip(stringResource(R.string.preset_10_30x3)) {
                    onApply(
                        TimeConfig(
                            mode = TimingMode.Byoyomi,
                            mainMs = 10 * 60_000L,
                            periodMs = 30_000L,
                            periodCount = 3,
                        ),
                    )
                }
                PresetChip(stringResource(R.string.preset_30_30x3)) {
                    onApply(
                        TimeConfig(
                            mode = TimingMode.Byoyomi,
                            mainMs = 30 * 60_000L,
                            periodMs = 30_000L,
                            periodCount = 3,
                        ),
                    )
                }
            }
            TimingMode.CanadianByoyomi -> {
                PresetChip(stringResource(R.string.preset_20_5)) {
                    onApply(
                        TimeConfig(
                            mode = TimingMode.CanadianByoyomi,
                            periodMs = 5 * 60_000L,
                            movesPerPeriod = 20,
                        ),
                    )
                }
                PresetChip(stringResource(R.string.preset_25_10)) {
                    onApply(
                        TimeConfig(
                            mode = TimingMode.CanadianByoyomi,
                            periodMs = 10 * 60_000L,
                            movesPerPeriod = 25,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetChip(label: String, onClick: () -> Unit) {
    FilterChip(selected = false, onClick = onClick, label = { Text(label) })
}

@Composable
private fun SuddenDeathFields(config: TimeConfig, onChange: (TimeConfig) -> Unit) {
    MinuteSlider(stringResource(R.string.main_time), config.mainMs) {
        onChange(config.copy(mainMs = it))
    }
}

@Composable
private fun FischerFields(config: TimeConfig, onChange: (TimeConfig) -> Unit) {
    MinuteSlider(stringResource(R.string.initial_time), config.initialMs) {
        onChange(config.copy(initialMs = it))
    }
    SecondSlider(stringResource(R.string.increment), config.incrementMs) {
        onChange(config.copy(incrementMs = it))
    }
}

@Composable
private fun BronsteinFields(config: TimeConfig, onChange: (TimeConfig) -> Unit) {
    MinuteSlider(stringResource(R.string.initial_time), config.initialMs) {
        onChange(config.copy(initialMs = it))
    }
    SecondSlider(stringResource(R.string.delay), config.delayMs) {
        onChange(config.copy(delayMs = it))
    }
}

@Composable
private fun JapaneseByoyomiFields(config: TimeConfig, onChange: (TimeConfig) -> Unit) {
    MinuteSlider(stringResource(R.string.main_time), config.mainMs) {
        onChange(config.copy(mainMs = it))
    }
    SecondSlider(stringResource(R.string.period_time), config.periodMs) {
        onChange(config.copy(periodMs = it))
    }
    IntSlider(stringResource(R.string.period_count), config.periodCount, 1, 10) {
        onChange(config.copy(periodCount = it))
    }
}

@Composable
private fun CanadianByoyomiFields(config: TimeConfig, onChange: (TimeConfig) -> Unit) {
    MinuteSlider(stringResource(R.string.period_time), config.periodMs) {
        onChange(config.copy(periodMs = it))
    }
    IntSlider(stringResource(R.string.moves_per_period), config.movesPerPeriod, 5, 50) {
        onChange(config.copy(movesPerPeriod = it))
    }
}

@Composable
private fun MinuteSlider(label: String, valueMs: Long, onChange: (Long) -> Unit) {
    val minutes = (valueMs / 60_000).toInt().coerceIn(1, 120)
    Column {
        Text("$label: ${stringResource(R.string.minutes, minutes)}")
        Slider(
            value = minutes.toFloat(),
            onValueChange = { onChange((it.toInt() * 60_000).toLong()) },
            valueRange = 1f..60f,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SecondSlider(label: String, valueMs: Long, onChange: (Long) -> Unit) {
    val sec = (valueMs / 1000).toInt().coerceIn(1, 60)
    Column {
        Text("$label: ${stringResource(R.string.seconds, sec)}")
        Slider(
            value = sec.toFloat(),
            onValueChange = { onChange(it.toInt() * 1000L) },
            valueRange = 5f..60f,
            steps = 10,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun IntSlider(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Column {
        Text("$label: $value")
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = min.toFloat()..max.toFloat(),
            steps = (max - min - 1).coerceAtLeast(0),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
