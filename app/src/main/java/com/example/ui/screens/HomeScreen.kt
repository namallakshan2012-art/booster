package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameEdition
import com.example.data.SensiPreset
import com.example.ui.BoostPhase
import com.example.ui.BoosterUiState
import com.example.ui.components.BoostOrbButton
import com.example.ui.components.EanzoXLogoHeader
import com.example.ui.components.FpsRadialMeter
import com.example.ui.components.LiveFpsSparkline
import com.example.ui.components.OpenFreeFireButton
import com.example.ui.components.TelemetryStatChip
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.DeepOutlineBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonAzure
import com.example.ui.theme.OnCyanDark
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SteelBlueContainer
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TacticalSurface

@Composable
fun HomeScreen(
    state: BoosterUiState,
    onBoostClick: () -> Unit,
    onSelectPreset: (SensiPreset) -> Unit,
    onQuickGeneralChange: (Int) -> Unit,
    onQuickRedDotChange: (Int) -> Unit,
    onOpenFullSensi: () -> Unit,
    onSelectEdition: (GameEdition) -> Unit,
    onLaunchFreeFire: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssNavy)
    ) {
        // Atmospheric cyber arena background art
        Image(
            painter = painterResource(id = R.drawable.img_gaming_hero),
            contentDescription = stringResource(R.string.cd_hero_background),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AbyssNavy.copy(alpha = 0.45f),
                            AbyssNavy.copy(alpha = 0.90f),
                            AbyssNavy
                        )
                    )
                )
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 680.dp

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWide) 1000.dp else 600.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    EanzoXLogoHeader(boostPhase = state.boostPhase)
                }

                if (isWide) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                FpsTelemetryCard(state = state)
                                BoostSectionCard(
                                    state = state,
                                    onBoostClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onBoostClick()
                                    }
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                HomeSensitivityCard(
                                    state = state,
                                    onSelectPreset = onSelectPreset,
                                    onQuickGeneralChange = onQuickGeneralChange,
                                    onQuickRedDotChange = onQuickRedDotChange,
                                    onOpenFullSensi = onOpenFullSensi
                                )
                                OpenFreeFireButton(
                                    selectedEdition = state.settings.selectedEdition,
                                    onSelectEdition = onSelectEdition,
                                    onLaunch = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onLaunchFreeFire()
                                    }
                                )
                            }
                        }
                    }
                } else {
                    item {
                        FpsTelemetryCard(state = state)
                    }

                    item {
                        BoostSectionCard(
                            state = state,
                            onBoostClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBoostClick()
                            }
                        )
                    }

                    item {
                        HomeSensitivityCard(
                            state = state,
                            onSelectPreset = onSelectPreset,
                            onQuickGeneralChange = onQuickGeneralChange,
                            onQuickRedDotChange = onQuickRedDotChange,
                            onOpenFullSensi = onOpenFullSensi
                        )
                    }

                    item {
                        OpenFreeFireButton(
                            selectedEdition = state.settings.selectedEdition,
                            onSelectEdition = onSelectEdition,
                            onLaunch = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLaunchFreeFire()
                            },
                            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FpsTelemetryCard(state: BoosterUiState) {
    val tempAccent = when {
        state.telemetry.batteryTempC >= 40f -> AmberWarn
        else -> ElectricCyan
    }
    val ramAccent = when {
        state.telemetry.ramUsagePercent >= 82 -> AmberWarn
        else -> TacticalEmerald
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MidnightBlue.copy(alpha = 0.86f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(ElectricCyan.copy(alpha = 0.45f), DeepOutlineBlue)
            )
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FpsRadialMeter(
                    currentFps = state.fps.currentFps,
                    frameTimeMs = state.fps.frameTimeMs,
                    displayRefreshHz = state.telemetry.displayRefreshHz,
                    size = 136.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FPS METER",
                            style = MaterialTheme.typography.titleSmall,
                            color = IceWhite,
                            fontFamily = OrbitronFontFamily,
                            fontSize = 12.sp
                        )
                        Surface(
                            color = NeonAzure.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NeonAzure.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.refresh_rate_format,
                                    state.telemetry.displayRefreshHz
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    LiveFpsSparkline(
                        samples = state.fps.history,
                        maxScale = maxOf(60, state.telemetry.displayRefreshHz).toFloat(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MiniRangeStat("MIN", "${state.fps.minFps}")
                        MiniRangeStat("AVG", "${state.fps.avgFps}")
                        MiniRangeStat("MAX", "${state.fps.maxFps}")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryStatChip(
                    icon = Icons.Rounded.Memory,
                    label = stringResource(R.string.ram_label),
                    value = "${state.telemetry.ramUsagePercent}%",
                    accent = ramAccent,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatChip(
                    icon = Icons.Rounded.Thermostat,
                    label = stringResource(R.string.temp_label),
                    value = if (state.telemetry.batteryTempC > 0f) {
                        "${"%.1f".format(state.telemetry.batteryTempC)}°C"
                    } else {
                        "--°C"
                    },
                    accent = tempAccent,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatChip(
                    icon = Icons.Rounded.BatteryChargingFull,
                    label = stringResource(R.string.battery_label),
                    value = "${state.telemetry.batteryPercent}%",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniRangeStat(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SlateBlueText
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = IceWhite
        )
    }
}

@Composable
private fun BoostSectionCard(
    state: BoosterUiState,
    onBoostClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoostOrbButton(
            phase = state.boostPhase,
            progress = state.boostProgress,
            onClick = onBoostClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedContent(
            targetState = state.boostStepLabel.ifBlank { stringResource(R.string.boost_hint) },
            label = "boostStepText"
        ) { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = when (state.boostPhase) {
                    BoostPhase.BOOSTED -> TacticalEmerald
                    BoostPhase.BOOSTING -> AmberWarn
                    BoostPhase.READY -> SlateBlueText
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun HomeSensitivityCard(
    state: BoosterUiState,
    onSelectPreset: (SensiPreset) -> Unit,
    onQuickGeneralChange: (Int) -> Unit,
    onQuickRedDotChange: (Int) -> Unit,
    onOpenFullSensi: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MidnightBlue.copy(alpha = 0.9f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, DeepOutlineBlue)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.sensi_section_title),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = IceWhite
                    )
                }

                Surface(
                    color = SteelBlueContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onOpenFullSensi)
                        .testTag("open_full_sensi_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.sensi_view_all),
                            style = MaterialTheme.typography.titleSmall,
                            color = ElectricCyan,
                            fontSize = 12.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Preset quick-select pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SensiPreset.entries, key = { it.id }) { preset ->
                    val selected = state.settings.activePresetId == preset.id
                    Surface(
                        color = if (selected) ElectricCyan else TacticalSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) ElectricCyan else DeepOutlineBlue
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSelectPreset(preset) }
                            .testTag("home_preset_${preset.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.label.uppercase(),
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selected) OnCyanDark else IceWhite
                            )
                        }
                    }
                }
            }

            // Quick inline sliders on Home
            QuickSliderRow(
                label = stringResource(R.string.sensi_general),
                value = state.settings.sensitivity.general,
                onValueChange = onQuickGeneralChange
            )
            QuickSliderRow(
                label = stringResource(R.string.sensi_red_dot),
                value = state.settings.sensitivity.redDot,
                onValueChange = onQuickRedDotChange
            )

            // Readout badges for scopes & DPI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSensiBadge("2X", "${state.settings.sensitivity.scope2x}", Modifier.weight(1f))
                CompactSensiBadge("4X", "${state.settings.sensitivity.scope4x}", Modifier.weight(1f))
                CompactSensiBadge("AWM", "${state.settings.sensitivity.sniperScope}", Modifier.weight(1f))
                CompactSensiBadge("DPI", "${state.settings.sensitivity.recommendedDpi}", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickSliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = SlateBlueText
            )
            Text(
                text = "$value",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ElectricCyan
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..200f,
            colors = SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = SteelBlueContainer
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CompactSensiBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = TacticalSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, DeepOutlineBlue.copy(alpha = 0.8f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateBlueText
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = IceWhite
            )
        }
    }
}
