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
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioCard

@Composable
fun IosTimerScreen(state: FocusUiState, l10n: L10n, viewModel: FocusViewModel) {
    val colors = GlasmioTheme.colors
    val readiness = ReadinessEngine.evaluate(state.readinessSnapshot)
    val displaySeconds = if (state.mode == ClockMode.COUNTDOWN) state.remainingSeconds else state.elapsedSeconds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 108.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(l10n.appTitle, style = GlasmioTheme.typography.headlineLarge, color = colors.label)
                if (state.motto.isNotBlank()) Text(state.motto, color = colors.secondaryLabel, fontSize = 13.sp)
            }
            Text(l10n.appearanceName(state.surfaceAppearance), color = state.themeColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ClockMode.entries.forEach { mode ->
                GlasmioButton(modifier = Modifier.weight(1f), text = l10n.modeName(mode), onClick = { viewModel.setMode(mode) })
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.activeSessionTaskTitle.ifBlank { l10n.freeFocus }, color = state.themeColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                StandByClockDigits(
                    text = StatsAggregator.formatClockDigits(displaySeconds),
                    countsDown = state.mode == ClockMode.COUNTDOWN,
                    isDraggingWheel = state.isDraggingWheel,
                    color = colors.label,
                )
                Spacer(Modifier.height(12.dp))
                if (state.mode == ClockMode.COUNTDOWN && !state.isRunning) {
                    GlasmioButton(text = "${l10n.wheelDuration} · ${state.wheelHours}h ${state.wheelMinutes}m", onClick = viewModel::toggleDurationWheel)
                }
            }
        }

        if (state.showDurationWheel && state.mode == ClockMode.COUNTDOWN && !state.isRunning) {
            GlasmioCard(modifier = Modifier.fillMaxWidth()) {
                DualDurationWheel(
                    hours = state.wheelHours,
                    minutes = state.wheelMinutes,
                    accent = state.themeColor,
                    textColor = colors.label,
                    onChange = { h, m -> viewModel.updateWheel(h, m, emitHaptic = true) },
                    onDraggingChange = viewModel::setDraggingWheel,
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlasmioButton(
                modifier = Modifier.weight(1.4f),
                text = when { !state.isRunning -> l10n.start; state.isPaused -> l10n.resume; else -> l10n.pause },
                onClick = viewModel::startOrPause,
            )
            if (state.isRunning) {
                GlasmioButton(modifier = Modifier.weight(1f), text = if (state.confirmEndInline) l10n.confirmEnd else l10n.end, onClick = viewModel::requestOrConfirmEnd)
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                BuddyIndicator(level = readiness.level, accent = state.themeColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text("${l10n.buddyTitle} · ${readiness.score}", color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(l10n.levelName(readiness.level), color = colors.secondaryLabel, fontSize = 13.sp)
                }
            }
        }
    }

    when (val kind = state.postSessionKind) {
        is PostSessionKind.Rest -> GlasmioAlertDialog(
            title = l10n.postRestTitle,
            message = "${l10n.rest}: ${kind.minutes} min",
            buttons = listOf(
                GlasmioAlertButtonSpec(l10n.rest, onClick = { viewModel.startBreak(kind.minutes) }),
                GlasmioAlertButtonSpec(l10n.continueFocus, onClick = viewModel::dismissPostSession),
                GlasmioAlertButtonSpec(l10n.skip, onClick = viewModel::dismissPostSession),
            ),
            onDismissRequest = viewModel::dismissPostSession,
        )
        PostSessionKind.Recover -> GlasmioAlertDialog(
            title = l10n.postRecoverTitle,
            message = l10n.levelName(readiness.level),
            buttons = listOf(
                GlasmioAlertButtonSpec(l10n.recover, onClick = viewModel::startRecovery),
                GlasmioAlertButtonSpec(l10n.end, onClick = viewModel::dismissPostSession),
            ),
            onDismissRequest = viewModel::dismissPostSession,
        )
        null -> Unit
    }
}
