package com.focusclock.android.ui.ios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusclock.android.data.FocusUiState
import com.focusclock.android.data.StatsRange
import com.focusclock.android.domain.ReadinessEngine
import com.focusclock.android.domain.StatsAggregator
import com.focusclock.android.l10n.L10n
import com.focusclock.android.state.FocusViewModel
import com.focusclock.android.ui.shared.BuddyIndicator
import com.focusclock.android.ui.shared.CustomPieChart
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioSlider

@Composable
fun IosTimelineScreen(state: FocusUiState, l10n: L10n, viewModel: FocusViewModel) {
    val colors = GlasmioTheme.colors
    val filtered = StatsAggregator.filterRecords(state.records, state.statsRange, state.statsAnchorEpochDay)
    val slices = StatsAggregator.buildPieSlices(filtered)
    val readiness = ReadinessEngine.evaluate(state.readinessSnapshot)

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(l10n.tabTimeline, style = GlasmioTheme.typography.headlineLarge, color = colors.label)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatsRange.entries.forEach { range ->
                GlasmioButton(modifier = Modifier.weight(1f), text = l10n.rangeName(range), onClick = { viewModel.setStatsRange(range) })
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            GlasmioButton(text = l10n.prevPeriod, onClick = { viewModel.shiftStatsAnchor(-1) })
            Text(StatsAggregator.formatEpochDay(state.statsAnchorEpochDay), color = colors.label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            GlasmioButton(text = l10n.nextPeriod, onClick = { viewModel.shiftStatsAnchor(1) })
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(StatsAggregator.formatDurationSummary(filtered.sumOf { it.durationSeconds }), color = state.themeColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                if (slices.isEmpty()) Text(l10n.emptyStats, color = colors.secondaryLabel, fontSize = 14.sp)
                else CustomPieChart(slices = slices, primaryText = colors.label, secondaryText = colors.secondaryLabel)
                GlasmioButton(modifier = Modifier.fillMaxWidth(), text = l10n.dayDetail, onClick = { viewModel.openDayRoute(state.statsAnchorEpochDay) })
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                BuddyIndicator(level = readiness.level, accent = state.themeColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text("${l10n.readinessScore}: ${readiness.score}", color = colors.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(l10n.levelName(readiness.level), color = colors.secondaryLabel, fontSize = 13.sp)
                }
                GlasmioButton(text = l10n.openReadiness, onClick = viewModel::openReadinessRoute)
            }
        }
    }
}

@Composable
fun IosDayDetailScreen(epochDay: Long, state: FocusUiState, l10n: L10n, viewModel: FocusViewModel) {
    val colors = GlasmioTheme.colors
    val dayRecords = StatsAggregator.recordsForDay(state.records, epochDay)
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(StatsAggregator.formatEpochDay(epochDay), style = GlasmioTheme.typography.headlineLarge, color = colors.label)
            GlasmioButton(text = l10n.back, onClick = viewModel::closeTimelineRoute)
        }
        if (dayRecords.isEmpty()) {
            GlasmioCard(modifier = Modifier.fillMaxWidth()) { Text(l10n.emptyStats, color = colors.secondaryLabel, modifier = Modifier.padding(16.dp)) }
        } else {
            dayRecords.forEach { rec ->
                GlasmioCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(rec.taskTitle, color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(l10n.modeName(rec.mode), color = colors.secondaryLabel, fontSize = 12.sp)
                        }
                        Text(StatsAggregator.formatClockDigits(rec.durationSeconds), color = state.themeColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun IosReadinessScreen(state: FocusUiState, l10n: L10n, viewModel: FocusViewModel) {
    val colors = GlasmioTheme.colors
    val readiness = ReadinessEngine.evaluate(state.readinessSnapshot)
    val snap = state.readinessSnapshot

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(l10n.tabReadiness, style = GlasmioTheme.typography.headlineLarge, color = colors.label)
            GlasmioButton(text = l10n.back, onClick = viewModel::closeTimelineRoute)
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${readiness.score}", color = state.themeColor, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Text(l10n.levelName(readiness.level), color = colors.label, fontSize = 15.sp)
                GlasmioButton(modifier = Modifier.fillMaxWidth(), text = "${l10n.applyRec} (${readiness.recommendedFocusMinutes}m)", onClick = { viewModel.applyQuickMinutes(readiness.recommendedFocusMinutes) })
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ReadinessMetricSlider(l10n.sleepMetric, (snap.sleepRatio ?: 1f) / 1.4f, "${((snap.sleepRatio ?: 1f) * 100).toInt()}%") { v -> viewModel.updateReadiness { it.copy(sleepRatio = v * 1.4f, manualScore = null) } }
                ReadinessMetricSlider(l10n.rhrMetric, ((snap.rhrDelta ?: 0f) + 5f) / 20f, "${(snap.rhrDelta ?: 0f).toInt()} bpm") { v -> viewModel.updateReadiness { it.copy(rhrDelta = v * 20f - 5f, manualScore = null) } }
                ReadinessMetricSlider(l10n.hrvMetric, (snap.hrvRatio ?: 1f) / 1.5f, "${((snap.hrvRatio ?: 1f) * 100).toInt()}%") { v -> viewModel.updateReadiness { it.copy(hrvRatio = v * 1.5f, manualScore = null) } }
                ReadinessMetricSlider(l10n.loadMetric, (snap.yesterdayLoad ?: 1f) / 2.2f, "${((snap.yesterdayLoad ?: 1f) * 100).toInt()}%") { v -> viewModel.updateReadiness { it.copy(yesterdayLoad = v * 2.2f, manualScore = null) } }
            }
        }
    }
}

@Composable
private fun ReadinessMetricSlider(label: String, value: Float, valueText: String, onChange: (Float) -> Unit) {
    val colors = GlasmioTheme.colors
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = colors.label, fontSize = 14.sp)
            Text(valueText, color = colors.secondaryLabel, fontSize = 13.sp)
        }
        Spacer(Modifier.height(4.dp))
        GlasmioSlider(value = value.coerceIn(0f, 1f), onValueChange = onChange)
    }
}
