package com.focusclock.android.ui.ios

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import io.github.neoruaa.glasmio.ui.GlasmioSwitch

@Composable
fun IosSettingsScreen(state: FocusUiState, l10n: L10n, viewModel: FocusViewModel) {
    val colors = GlasmioTheme.colors
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.addBgImageFromUri(uri)
    }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(l10n.tabSettings, style = GlasmioTheme.typography.headlineLarge, color = colors.label)

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(l10n.surfaceMode, color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SurfaceAppearance.entries.forEach { mode ->
                        GlasmioButton(modifier = Modifier.weight(1f), text = l10n.appearanceName(mode), onClick = { viewModel.setSurfaceAppearance(mode) })
                    }
                }
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(l10n.darkMode, color = colors.label, fontSize = 15.sp)
                    GlasmioSwitch(checked = state.darkMode, onCheckedChange = viewModel::setDarkMode)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(l10n.soundEnabled, color = colors.label, fontSize = 15.sp)
                    GlasmioSwitch(checked = state.soundEnabled, onCheckedChange = viewModel::setSoundEnabled)
                }
                FocusSoundPlayer.presets.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { preset ->
                            GlasmioButton(
                                modifier = Modifier.weight(1f),
                                text = "${preset.labelZh}${if (state.soundID == preset.id) " ✓" else ""}",
                                onClick = { viewModel.selectAndPreviewSound(preset.id) },
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(l10n.healthSync, color = colors.label, fontSize = 15.sp)
                    GlasmioSwitch(checked = state.healthConnectEnabled, onCheckedChange = viewModel::setHealthEnabled)
                }
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(l10n.themeColor, color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ColorSwatches.themes.forEach { sw ->
                        val c = ColorSwatches.parseColor(sw.hex)
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(if (state.themeHex == sw.hex) c else c.copy(alpha = 0.45f)).clickable { viewModel.setThemeHex(sw.hex) }, contentAlignment = Alignment.Center) {
                            if (state.themeHex == sw.hex) Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(l10n.bgColor, color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ColorSwatches.backgrounds.forEach { sw ->
                        val c = if (sw.hex.isBlank()) Color(0xFF94A3B8) else ColorSwatches.parseColor(sw.hex)
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(c).clickable { viewModel.setBgHex(sw.hex) }, contentAlignment = Alignment.Center) {
                            if (state.bgHex == sw.hex && state.activeBgImageID.isEmpty()) Text("✓", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                GlasmioButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = "${l10n.pickBgImage} (${state.savedBgImages.size}/8)",
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                )
                if (state.activeBgImage != null) {
                    Text("${l10n.bgBlur}: ${state.bgImageBlur.toInt()} dp", color = colors.secondaryLabel, fontSize = 13.sp)
                    GlasmioSlider(value = state.bgImageBlur / 32f, onValueChange = { viewModel.setBgBlur(it * 32f) })
                    GlasmioButton(text = l10n.delete, onClick = { viewModel.deleteBgImage(state.activeBgImageID) })
                }
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(l10n.mottoLabel, color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = state.mottoDraft, onValueChange = viewModel::updateMottoDraft, label = { Text(l10n.mottoHint) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                GlasmioButton(text = l10n.save, onClick = viewModel::saveMotto)
            }
        }

        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(l10n.languageLabel, color = colors.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                AppLanguage.entries.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { lang -> GlasmioButton(text = lang.displayName, onClick = { viewModel.setLanguage(lang) }) }
                    }
                }
            }
        }
    }
}
