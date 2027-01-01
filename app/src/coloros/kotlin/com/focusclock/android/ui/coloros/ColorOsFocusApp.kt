package com.focusclock.android.ui.coloros

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.focusclock.android.data.DockTab
import com.focusclock.android.data.TimelineRoute
import com.focusclock.android.domain.StatsAggregator
import com.focusclock.android.l10n.L10n
import com.focusclock.android.state.FocusViewModel
import com.focusclock.android.ui.shared.FocusAdaptiveBackdrop
import com.itos.coui.component.NavigationBar
import com.itos.coui.component.TopAppBar
import com.itos.coui.layout.Scaffold
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiTextStyle

@Composable
fun ColorOsFocusApp(viewModel: FocusViewModel) {
    val state by viewModel.uiState.collectAsState()
    val l10n = L10n(state.language)
    val tabs = DockTab.primaryTabs
    val selectedIndex = tabs.indexOf(state.selectedTab.primaryDockTab).coerceAtLeast(0)
    val pageTitles = listOf(l10n.appTitle, l10n.tabTasks, l10n.tabTimeline, l10n.tabSettings)

    CouiTheme(darkTheme = state.darkMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        val title = when (val route = state.timelineRoute) {
                            TimelineRoute.Readiness -> l10n.tabReadiness
                            is TimelineRoute.Day -> StatsAggregator.formatEpochDay(route.epochDay)
                            null -> pageTitles[selectedIndex]
                        }
                        BasicText(text = title, style = LocalCouiTextStyle.current)
                    },
                )
            },
            bottomBar = {
                NavigationBar(
                    items = listOf(l10n.tabTimer, l10n.tabTasks, l10n.tabTimeline, l10n.tabSettings),
                    selectedIndex = selectedIndex,
                    onSelected = { idx -> viewModel.selectTab(tabs[idx]) },
                )
            },
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().consumeWindowInsets(padding)) {
                FocusAdaptiveBackdrop(
                    appearance = state.surfaceAppearance,
                    accent = state.themeColor,
                    bgOverrideHex = state.bgHex,
                    activeBgImage = state.activeBgImage,
                    bgBlurDp = state.bgImageBlur,
                    darkMode = state.darkMode,
                )
                when (state.selectedTab) {
                    DockTab.TIMER -> ColorOsTimerScreen(state, l10n, padding, viewModel)
                    DockTab.TASKS -> ColorOsTasksScreen(state, l10n, padding, viewModel)
                    DockTab.TIMELINE, DockTab.READINESS -> when (val route = state.timelineRoute) {
                        TimelineRoute.Readiness -> ColorOsReadinessScreen(state, l10n, padding, viewModel)
                        is TimelineRoute.Day -> ColorOsDayDetailScreen(route.epochDay, state, l10n, padding, viewModel)
                        null -> ColorOsTimelineScreen(state, l10n, padding, viewModel)
                    }
                    DockTab.SETTINGS -> ColorOsSettingsScreen(state, l10n, padding, viewModel)
                }
            }
        }
    }
}
