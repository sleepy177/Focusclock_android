package com.focusclock.android.ui.coloros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text as M3Text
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
import com.itos.coui.component.Chip
import com.itos.coui.component.CouiTextKind
import com.itos.coui.component.Group
import com.itos.coui.component.Item
import com.itos.coui.component.SegmentedControl
import com.itos.coui.component.Slider
import com.itos.coui.component.Text
import com.itos.coui.theme.CouiTheme

@Composable
fun ColorOsTimelineScreen(state: FocusUiState, l10n: L10n, contentPadding: PaddingValues, viewModel: FocusViewModel) {
    val colorScheme = CouiTheme.colorScheme
    val filtered = StatsAggregator.filterRecords(state.records, state.statsRange, state.statsAnchorEpochDay)
    val slices = StatsAggregator.buildPieSlices(filtered)
    val readiness = ReadinessEngine.evaluate(state.readinessSnapshot)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(contentPadding).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Group {
            SegmentedControl(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                labels = StatsRange.entries.map { l10n.rangeName(it) },
                selectedIndex = state.statsRange.ordinal,
                onSelected = { idx -> viewModel.setStatsRange(StatsRange.entries[idx]) },
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Chip(text = l10n.prevPeriod, onClick = { viewModel.shiftStatsAnchor(-1) })
            Text(text = StatsAggregator.formatEpochDay(state.statsAnchorEpochDay), kind = CouiTextKind.ItemTitle)
            Chip(text = l10n.nextPeriod, onClick = { viewModel.shiftStatsAnchor(1) })
        }

        Group {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                M3Text(StatsAggregator.formatDurationSummary(filtered.sumOf { it.durationSeconds }), color = state.themeColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                if (slices.isEmpty()) Text(text = l10n.emptyStats, kind = CouiTextKind.ItemSummary)
                else CustomPieChart(slices = slices, primaryText = colorScheme.onSurface, secondaryText = colorScheme.onSurface.copy(alpha = 0.65f))
                Chip(text = l10n.dayDetail, onClick = { viewModel.openDayRoute(state.statsAnchorEpochDay) })
            }
        }

        Group {
            Item(onClick = viewModel::openReadinessRoute) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BuddyIndicator(level = readiness.level, accent = state.themeColor)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "${l10n.readinessScore}: ${readiness.score}", kind = CouiTextKind.ItemTitle)
                        Text(text = l10n.levelName(readiness.level), kind = CouiTextKind.ItemSummary)
                    }
                    Chip(text = l10n.openReadiness, onClick = viewModel::openReadinessRoute)
                }
            }
        }
    }
}

@Composable
fun ColorOsDayDetailScreen(epochDay: Long, state: FocusUiState, l10n: L10n, contentPadding: PaddingValues, viewModel: FocusViewModel) {
    val dayRecords = StatsAggregator.recordsForDay(state.records, epochDay)
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(contentPadding).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Chip(text = l10n.back, onClick = viewModel::closeTimelineRoute)
        if (dayRecords.isEmpty()) {
            Group { Item { Text(text = l10n.emptyStats, kind = CouiTextKind.ItemSummary) } }
        } else {
            Group {
                dayRecords.forEach { rec ->
                    Item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(text = rec.taskTitle, kind = CouiTextKind.ItemTitle)
                                Text(text = l10n.modeName(rec.mode), kind = CouiTextKind.ItemSummary)
                            }
                            M3Text(StatsAggregator.formatClockDigits(rec.durationSeconds), color = state.themeColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ColorOsReadinessScreen(state: FocusUiState, l10n: L10n, contentPadding: PaddingValues, viewModel: FocusViewModel) {
    val readiness = ReadinessEngine.evaluate(state.readinessSnapshot)
    val snap = state.readinessSnapshot
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(contentPadding).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Group {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                M3Text("${readiness.score}", color = state.themeColor, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Text(text = l10n.levelName(readiness.level), kind = CouiTextKind.ItemTitle)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(text = "${l10n.applyRec} (${readiness.recommendedFocusMinutes}m)", onClick = { viewModel.applyQuickMinutes(readiness.recommendedFocusMinutes) })
                    Chip(text = l10n.back, onClick = viewModel::closeTimelineRoute)
                }
            }
        }
        Group {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = l10n.sleepMetric, kind = CouiTextKind.ItemTitle)
                Slider(value = ((snap.sleepRatio ?: 1f) / 1.4f).coerceIn(0f, 1f), onValueChange = { v -> viewModel.updateReadiness { it.copy(sleepRatio = v * 1.4f, manualScore = null) } })
                Text(text = l10n.rhrMetric, kind = CouiTextKind.ItemTitle)
                Slider(value = (((snap.rhrDelta ?: 0f) + 5f) / 20f).coerceIn(0f, 1f), onValueChange = { v -> viewModel.updateReadiness { it.copy(rhrDelta = v * 20f - 5f, manualScore = null) } })
                Text(text = l10n.hrvMetric, kind = CouiTextKind.ItemTitle)
                Slider(value = ((snap.hrvRatio ?: 1f) / 1.5f).coerceIn(0f, 1f), onValueChange = { v -> viewModel.updateReadiness { it.copy(hrvRatio = v * 1.5f, manualScore = null) } })
                Text(text = l10n.loadMetric, kind = CouiTextKind.ItemTitle)
                Slider(value = ((snap.yesterdayLoad ?: 1f) / 2.2f).coerceIn(0f, 1f), onValueChange = { v -> viewModel.updateReadiness { it.copy(yesterdayLoad = v * 2.2f, manualScore = null) } })
            }
        }
    }
}
