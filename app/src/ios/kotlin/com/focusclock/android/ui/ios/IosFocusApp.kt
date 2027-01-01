package com.focusclock.android.ui.ios

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.focusclock.android.data.DockTab
import com.focusclock.android.data.TimelineRoute
import com.focusclock.android.l10n.L10n
import com.focusclock.android.state.FocusViewModel
import com.focusclock.android.ui.shared.FocusAdaptiveBackdrop
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioTabItem

@Composable
fun IosFocusApp(viewModel: FocusViewModel) {
    val state by viewModel.uiState.collectAsState()
    val l10n = L10n(state.language)
    val tabs = DockTab.primaryTabs
    val selectedIndex = tabs.indexOf(state.selectedTab.primaryDockTab).coerceAtLeast(0)

    GlasmioTheme(darkTheme = state.darkMode) {
        GlasmioBackdropHost(
            modifier = Modifier.fillMaxSize(),
            sampledContent = {
                Box(modifier = Modifier.fillMaxSize()) {
                    FocusAdaptiveBackdrop(
                        appearance = state.surfaceAppearance,
                        accent = state.themeColor,
                        bgOverrideHex = state.bgHex,
                        activeBgImage = state.activeBgImage,
                        bgBlurDp = state.bgImageBlur,
                        darkMode = state.darkMode,
                    )
                    when (state.selectedTab) {
                        DockTab.TIMER -> IosTimerScreen(state = state, l10n = l10n, viewModel = viewModel)
                        DockTab.TASKS -> IosTasksScreen(state = state, l10n = l10n, viewModel = viewModel)
                        DockTab.TIMELINE, DockTab.READINESS -> when (val route = state.timelineRoute) {
                            TimelineRoute.Readiness -> IosReadinessScreen(state = state, l10n = l10n, viewModel = viewModel)
                            is TimelineRoute.Day -> IosDayDetailScreen(epochDay = route.epochDay, state = state, l10n = l10n, viewModel = viewModel)
                            null -> IosTimelineScreen(state = state, l10n = l10n, viewModel = viewModel)
                        }
                        DockTab.SETTINGS -> IosSettingsScreen(state = state, l10n = l10n, viewModel = viewModel)
                    }
                }
            },
            overlayContent = {
                Box(
                    modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    GlasmioNavigationBar(
                        items = listOf(
                            GlasmioTabItem(label = l10n.tabTimer, icon = "timer"),
                            GlasmioTabItem(label = l10n.tabTasks, icon = "checklist"),
                            GlasmioTabItem(label = l10n.tabTimeline, icon = "chart.pie.fill"),
                            GlasmioTabItem(label = l10n.tabSettings, icon = "gearshape.fill"),
                        ),
                        selectedIndex = selectedIndex,
                        onSelected = { idx -> viewModel.selectTab(tabs[idx]) },
                    )
                }
            },
        )
    }
}
