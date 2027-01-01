package com.focusclock.android.ui.coloros

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text as M3Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusclock.android.data.AppLanguage
import com.focusclock.android.data.ColorSwatches
import com.focusclock.android.data.FocusUiState
import com.focusclock.android.data.SurfaceAppearance
import com.focusclock.android.l10n.L10n
import com.focusclock.android.platform.FocusSoundPlayer
import com.focusclock.android.state.FocusViewModel
import com.itos.coui.component.Chip
import com.itos.coui.component.CouiTextKind
import com.itos.coui.component.Group
import com.itos.coui.component.Item
import com.itos.coui.component.SegmentedControl
import com.itos.coui.component.Slider
import com.itos.coui.component.Switch
import com.itos.coui.component.Text

@Composable
fun ColorOsSettingsScreen(state: FocusUiState, l10n: L10n, contentPadding: PaddingValues, viewModel: FocusViewModel) {
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.addBgImageFromUri(uri)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(contentPadding).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Group {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = l10n.surfaceMode, kind = CouiTextKind.ItemTitle)
                SegmentedControl(
                    modifier = Modifier.fillMaxWidth(),
                    labels = SurfaceAppearance.entries.map { l10n.appearanceName(it) },
                    selectedIndex = state.surfaceAppearance.ordinal,
                    onSelected = { idx -> viewModel.setSurfaceAppearance(SurfaceAppearance.entries[idx]) },
                )
            }
        }

        Group {
            Item(onClick = { viewModel.setDarkMode(!state.darkMode) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = l10n.darkMode, kind = CouiTextKind.ItemTitle)
                    Switch(checked = state.darkMode, onCheckedChange = viewModel::setDarkMode)
                }
            }
            Item(onClick = { viewModel.setSoundEnabled(!state.soundEnabled) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = l10n.soundEnabled, kind = CouiTextKind.ItemTitle)
                    Switch(checked = state.soundEnabled, onCheckedChange = viewModel::setSoundEnabled)
                }
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FocusSoundPlayer.presets.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { preset ->
                            Chip(
                                text = "${preset.labelZh}${if (state.soundID == preset.id) " ✓" else ""}",
                                onClick = { viewModel.selectAndPreviewSound(preset.id) },
                            )
                        }
                    }
                }
            }
            Item(onClick = { viewModel.setHealthEnabled(!state.healthConnectEnabled) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = l10n.healthSync, kind = CouiTextKind.ItemTitle)
                    Switch(checked = state.healthConnectEnabled, onCheckedChange = viewModel::setHealthEnabled)
                }
            }
        }

        Group {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = l10n.themeColor, kind = CouiTextKind.ItemTitle)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ColorSwatches.themes.forEach { sw ->
                        val c = ColorSwatches.parseColor(sw.hex)
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(if (state.themeHex == sw.hex) c else c.copy(alpha = 0.45f)).clickable { viewModel.setThemeHex(sw.hex) }, contentAlignment = Alignment.Center) {
                            if (state.themeHex == sw.hex) M3Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(text = l10n.bgColor, kind = CouiTextKind.ItemTitle)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ColorSwatches.backgrounds.forEach { sw ->
                        val c = if (sw.hex.isBlank()) Color(0xFF94A3B8) else ColorSwatches.parseColor(sw.hex)
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(c).clickable { viewModel.setBgHex(sw.hex) }, contentAlignment = Alignment.Center) {
                            if (state.bgHex == sw.hex && state.activeBgImageID.isEmpty()) M3Text("✓", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Chip(text = "${l10n.pickBgImage} (${state.savedBgImages.size}/8)", onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) })
                if (state.activeBgImage != null) {
                    Text(text = "${l10n.bgBlur}: ${state.bgImageBlur.toInt()} dp", kind = CouiTextKind.ItemSummary)
                    Slider(value = state.bgImageBlur / 32f, onValueChange = { viewModel.setBgBlur(it * 32f) })
                    Chip(text = l10n.delete, onClick = { viewModel.deleteBgImage(state.activeBgImageID) })
                }
            }
        }

        Group {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = l10n.mottoLabel, kind = CouiTextKind.ItemTitle)
                OutlinedTextField(value = state.mottoDraft, onValueChange = viewModel::updateMottoDraft, label = { M3Text(l10n.mottoHint) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Chip(text = l10n.save, onClick = viewModel::saveMotto)
            }
        }

        Group {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = l10n.languageLabel, kind = CouiTextKind.ItemTitle)
                AppLanguage.entries.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { lang -> Chip(text = lang.displayName, onClick = { viewModel.setLanguage(lang) }) }
                    }
                }
            }
        }
    }
}
