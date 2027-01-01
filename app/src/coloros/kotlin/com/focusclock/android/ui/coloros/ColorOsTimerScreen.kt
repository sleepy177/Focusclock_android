package com.focusclock.android.ui.coloros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.focusclock.android.data.ClockMode
import com.focusclock.android.data.FocusUiState
import com.focusclock.android.data.PostSessionKind
import com.focusclock.android.domain.ReadinessEngine
import com.focusclock.android.domain.StatsAggregator
import com.focusclock.android.l10n.L10n
import com.focusclock.android.state.FocusViewModel
import com.focusclock.android.ui.shared.BuddyIndicator
import com.focusclock.android.ui.shared.DualDurationWheel
import com.focusclock.android.ui.shared.StandByClockDigits
import com.itos.coui.component.Chip
import com.itos.coui.component.CouiTextKind
import com.itos.coui.component.Group
import com.itos.coui.component.Item
import com.itos.coui.component.SegmentedControl
import com.itos.coui.component.Text
import com.itos.coui.theme.CouiTheme

@Composable
fun ColorOsTimerScreen(state: FocusUiState, l10n: L10n, contentPadding: PaddingValues, viewModel: FocusViewModel) {
    val colorScheme = CouiTheme.colorScheme
    val readiness = ReadinessEngine.evaluate(state.readinessSnapshot)
    val displaySeconds = if (state.mode == ClockMode.COUNTDOWN) state.remainingSeconds else state.elapsedSeconds

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(contentPadding).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Group {
            SegmentedControl(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                labels = ClockMode.entries.map { l10n.modeName(it) },
                selectedIndex = state.mode.ordinal,
                onSelected = { idx -> viewModel.setMode(ClockMode.entries[idx]) },
            )
        }

        Group {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                M3Text(state.activeSessionTaskTitle.ifBlank { l10n.freeFocus }, color = state.themeColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                StandByClockDigits(
                    text = StatsAggregator.formatClockDigits(displaySeconds),
                    countsDown = state.mode == ClockMode.COUNTDOWN,
                    isDraggingWheel = state.isDraggingWheel,
                    color = colorScheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(text = when { !state.isRunning -> l10n.start; state.isPaused -> l10n.resume; else -> l10n.pause }, onClick = viewModel::startOrPause)
                    if (state.isRunning) Chip(text = if (state.confirmEndInline) l10n.confirmEnd else l10n.end, onClick = viewModel::requestOrConfirmEnd)
                    if (state.mode == ClockMode.COUNTDOWN && !state.isRunning) Chip(text = "${state.wheelHours}h ${state.wheelMinutes}m", onClick = viewModel::toggleDurationWheel)
                }
            }
        }

        if (state.showDurationWheel && state.mode == ClockMode.COUNTDOWN && !state.isRunning) {
            Group {
                DualDurationWheel(
                    hours = state.wheelHours,
                    minutes = state.wheelMinutes,
                    accent = state.themeColor,
                    textColor = colorScheme.onSurface,
                    onChange = { h, m -> viewModel.updateWheel(h, m, emitHaptic = true) },
                    onDraggingChange = viewModel::setDraggingWheel,
                )
            }
        }

        when (val kind = state.postSessionKind) {
            is PostSessionKind.Rest -> Group {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = l10n.postRestTitle, kind = CouiTextKind.ItemTitle)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(text = "${l10n.rest} ${kind.minutes}m", onClick = { viewModel.startBreak(kind.minutes) })
                        Chip(text = l10n.continueFocus, onClick = viewModel::dismissPostSession)
                        Chip(text = l10n.skip, onClick = viewModel::dismissPostSession)
                    }
                }
            }
            PostSessionKind.Recover -> Group {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = l10n.postRecoverTitle, kind = CouiTextKind.ItemTitle)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip(text = l10n.recover, onClick = viewModel::startRecovery)
                        Chip(text = l10n.end, onClick = viewModel::dismissPostSession)
                    }
                }
            }
            null -> Unit
        }

        Group {
            Item(onClick = viewModel::openReadinessRoute) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BuddyIndicator(level = readiness.level, accent = state.themeColor)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "${l10n.buddyTitle} · ${readiness.score}", kind = CouiTextKind.ItemTitle)
                        Text(text = l10n.levelName(readiness.level), kind = CouiTextKind.ItemSummary)
                    }
                    Text(text = l10n.appearanceName(state.surfaceAppearance), kind = CouiTextKind.ItemSummary)
                }
            }
        }
    }
}
