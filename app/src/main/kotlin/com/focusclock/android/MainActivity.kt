package com.focusclock.android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.focusclock.android.data.FocusPrefsStore
import com.focusclock.android.platform.FocusHaptics
import com.focusclock.android.platform.FocusSoundPlayer
import com.focusclock.android.state.FocusViewModel
import com.focusclock.android.ui.FocusClockRoot

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        val store = FocusPrefsStore(applicationContext)
        val haptics = FocusHaptics(applicationContext)
        val soundPlayer = FocusSoundPlayer(applicationContext)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FocusViewModel(
                    appContext = applicationContext,
                    store = store,
                    haptics = haptics,
                    soundPlayer = soundPlayer,
                ) as T
            }
        }
        val viewModel = ViewModelProvider(this, factory)[FocusViewModel::class.java]
        setContent {
            FocusClockRoot(viewModel = viewModel)
        }
    }
}
