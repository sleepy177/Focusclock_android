package com.focusclock.android.ui.ios

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusclock.android.data.ClockMode
import com.focusclock.android.data.CognitiveLoad
import com.focusclock.android.data.ColorSwatches
import com.focusclock.android.data.FocusTask
import com.focusclock.android.data.FocusTaskPriority
import com.focusclock.android.data.FocusUiState
import com.focusclock.android.domain.StatsAggregator
import com.focusclock.android.l10n.L10n
import com.focusclock.android.state.FocusViewModel
import com.focusclock.android.ui.shared.DualDurationWheel
import com.focusclock.android.ui.shared.SwipeDeleteRow
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioSwitch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosTasksScreen(state: FocusUiState, l10n: L10n, viewModel: FocusViewModel) {
    val colors = GlasmioTheme.colors
    val summaries = StatsAggregator.summarizeByTask(state.tasks, state.records)
    val active = summaries.filter { !it.task.isCompleted }
    val completed = summaries.filter { it.task.isCompleted }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<FocusTask?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(l10n.tabTasks, style = GlasmioTheme.typography.headlineLarge, color = colors.label)
            GlasmioButton(text = l10n.newTask, onClick = { editing = null; showEditor = true })
        }

        Text("${l10n.activeTasks} (${active.size})", color = colors.secondaryLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        if (active.isEmpty()) {
            GlasmioCard(modifier = Modifier.fillMaxWidth()) {
                Text(l10n.emptyTasks, color = colors.secondaryLabel, modifier = Modifier.padding(20.dp), fontSize = 14.sp)
            }
        } else {
            active.forEach { s ->
                IosTaskItemRow(
                    task = s.task,
                    subtitle = "${l10n.priorityName(s.task.priority)} · ${l10n.loadName(s.task.cognitiveLoad)} · ${s.task.clampedEstimatedMinutes}m",
                    state = state,
                    l10n = l10n,
                    viewModel = viewModel,
                    onClick = { viewModel.selectTaskForSession(s.task) },
                    onEdit = { editing = s.task; showEditor = true },
                )
            }
        }

        if (completed.isNotEmpty()) {
            Text("${l10n.completedTasks} (${completed.size})", color = colors.secondaryLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            completed.forEach { s ->
                IosTaskItemRow(
                    task = s.task,
                    subtitle = "${s.task.category} · ${s.sessionCount}x",
                    state = state,
                    l10n = l10n,
                    viewModel = viewModel,
                    onClick = { viewModel.toggleTaskCompleted(s.task.id) },
                    onEdit = { editing = s.task; showEditor = true },
                )
            }
        }
    }

    if (showEditor) {
        var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
        var category by remember(editing) { mutableStateOf(editing?.category ?: "") }
        var hours by remember(editing) { mutableIntStateOf((editing?.clampedEstimatedMinutes ?: 25) / 60) }
        var mins by remember(editing) { mutableIntStateOf((editing?.clampedEstimatedMinutes ?: 25) % 60) }
        var priority by remember(editing) { mutableStateOf(editing?.priority ?: FocusTaskPriority.NORMAL) }
        var load by remember(editing) { mutableStateOf(editing?.cognitiveLoad ?: CognitiveLoad.MEDIUM) }
        var mode by remember(editing) { mutableStateOf(editing?.mode ?: ClockMode.COUNTDOWN) }
        var hex by remember(editing) { mutableStateOf(editing?.colorHex ?: ColorSwatches.themes.first().hex) }
        var hasDueDate by remember(editing) { mutableStateOf(editing?.dueDateMillis != null) }

        GlasmioBottomSheet(onDismissRequest = { showEditor = false }) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (editing == null) l10n.newTask else l10n.editTask, style = GlasmioTheme.typography.headlineSmall, color = colors.label)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(l10n.taskTitle) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text(l10n.taskCategory) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClockMode.entries.forEach { m -> GlasmioButton(modifier = Modifier.weight(1f), text = l10n.modeName(m), onClick = { mode = m }) }
                }
                DualDurationWheel(
                    hours = hours,
                    minutes = mins,
                    accent = ColorSwatches.parseColor(hex),
                    textColor = colors.label,
                    onChange = { h, m ->
                        hours = h
                        mins = if (h == 12) 0 else if (h == 0 && m == 0) 1 else m
                    },
                    onDraggingChange = {},
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FocusTaskPriority.entries.forEach { p -> GlasmioButton(modifier = Modifier.weight(1f), text = l10n.priorityName(p), onClick = { priority = p }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CognitiveLoad.entries.forEach { cl -> GlasmioButton(modifier = Modifier.weight(1f), text = l10n.loadName(cl), onClick = { load = cl }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ColorSwatches.themes.forEach { sw ->
                        val c = ColorSwatches.parseColor(sw.hex)
                        Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(if (hex == sw.hex) c else c.copy(alpha = 0.4f)).clickable { hex = sw.hex }, contentAlignment = Alignment.Center) {
                            if (hex == sw.hex) Text("✓", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(l10n.dueDate, color = colors.label, fontSize = 14.sp)
                    GlasmioSwitch(checked = hasDueDate, onCheckedChange = { hasDueDate = it })
                }
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlasmioButton(modifier = Modifier.weight(1f), text = l10n.cancel, onClick = { showEditor = false })
                    GlasmioButton(
                        modifier = Modifier.weight(1f),
                        text = l10n.save,
                        onClick = {
                            val total = (hours * 60 + mins).coerceIn(1, 720)
                            val dueMillis = if (hasDueDate) editing?.dueDateMillis ?: (System.currentTimeMillis() + 86_400_000L) else null
                            viewModel.upsertTask(editing?.id, title, category, priority, total, mode, load, hex, dueMillis)
                            showEditor = false
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IosTaskItemRow(
    task: FocusTask,
    subtitle: String,
    state: FocusUiState,
    l10n: L10n,
    viewModel: FocusViewModel,
    onClick: () -> Unit,
    onEdit: () -> Unit,
) {
    val colors = GlasmioTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    SwipeDeleteRow(
        rowKey = task.id,
        activeSwipedKey = state.activeSwipedKey,
        onSwipedKeyChange = viewModel::setActiveSwipedKey,
        deleteLabel = l10n.delete,
        onDelete = { viewModel.deleteTask(task.id) },
    ) {
        Box {
            GlasmioCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(onClick = onClick, onLongClick = { menuExpanded = true }),
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(task.accentColor))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(subtitle, color = colors.secondaryLabel, fontSize = 12.sp)
                    }
                }
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(text = { Text(if (task.isCompleted) l10n.reopen else l10n.markDone) }, onClick = { menuExpanded = false; viewModel.toggleTaskCompleted(task.id) })
                DropdownMenuItem(text = { Text(l10n.editTask) }, onClick = { menuExpanded = false; onEdit() })
            }
        }
    }
}
