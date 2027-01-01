package com.focusclock.android.ui

import androidx.compose.runtime.Composable
import com.focusclock.android.state.FocusViewModel
import com.focusclock.android.ui.coloros.ColorOsFocusApp

@Composable
fun FocusClockRoot(viewModel: FocusViewModel) {
    ColorOsFocusApp(viewModel = viewModel)
}
