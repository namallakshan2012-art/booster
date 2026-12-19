package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameEdition
import com.example.ui.BoosterUiState
import com.example.ui.components.LiveFpsSparkline
import com.example.ui.components.OpenFreeFireButton
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.DeepOutlineBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IceWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.OnCyanDark
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SteelBlueContainer
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TacticalSurface

@Composable
fun TelemetryHudScreen(
    state: BoosterUiState,
    onSetKeepAwake: (Boolean) -> Unit,
    onSetTargetFps: (Int) -> Unit,
    onSelectEdition: (GameEdition) -> Unit,
    onLaunchFreeFire: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val ramRatio = (state.telemetry.ramUsagePercent / 100f).coerceIn(0f, 1f)
    val ramColor = if (state.telemetry.ramUsagePercent >= 82) AmberWarn else TacticalEmerald

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssNavy)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.hud_screen_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceWhite
                    )
                    Text(
                        text = "Live display, memory & thermal telemetry",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateBlueText
                    )
                }
            }

            // Full FPS Sparkline Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBlue,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, DeepOutlineBlue)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.hud_frame_graph),
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ElectricCyan
                            )
                            Text(
                                text = "${state.fps.currentFps} FPS • ${"%.1f".format(state.fps.frameTimeMs)} ms",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = IceWhite
                            )
                        }

                        LiveFpsSparkline(
                            samples = state.fps.history,
                            maxScale = maxOf(60, state.telemetry.displayRefreshHz).toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HudStatBox("MIN", "${state.fps.minFps}", Modifier.weight(1f))
                            HudStatBox("AVG", "${state.fps.avgFps}", Modifier.weight(1f))
                            HudStatBox("MAX", "${state.fps.maxFps}", Modifier.weight(1f))
                            HudStatBox("MAX HZ", "${state.telemetry.maxSupportedHz}", Modifier.weight(1f))
                        }
                    }
                }
            }

            // Real Memory Allocation Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBlue,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, DeepOutlineBlue)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.hud_memory_title),
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ElectricCyan
                            )
                            Text(
                                text = "${state.telemetry.ramUsagePercent}%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = ramColor
                            )
                        }

                        LinearProgressIndicator(
                            progress = { ramRatio },
                            color = ramColor,
                            trackColor = SteelBlueContainer,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Used: ${state.telemetry.usedRamMb} MB",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = SlateBlueText
                            )
                            Text(
                                text = "Free: ${state.telemetry.availableRamMb} MB",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = IceWhite
                            )
                        }
                    }
                }
            }

            // Target Refresh Profile & Focus Mode
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBlue,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, DeepOutlineBlue)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.hud_target_fps),
                                style = MaterialTheme.typography.titleSmall,
                                color = IceWhite
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(60, 90, 120).forEach { target ->
                                    val selected = state.settings.targetFps == target
                                    Surface(
                                        color = if (selected) ElectricCyan else TacticalSurface,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) ElectricCyan else DeepOutlineBlue
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable { onSetTargetFps(target) }
                                            .testTag("target_fps_$target")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$target FPS",
                                                fontFamily = OrbitronFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (selected) OnCyanDark else IceWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = stringResource(R.string.hud_focus_mode),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IceWhite
                                )
                                Text(
                                    text = stringResource(R.string.hud_focus_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateBlueText
                                )
                            }
                            Switch(
                                checked = state.settings.keepScreenAwake,
                                onCheckedChange = onSetKeepAwake,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OnCyanDark,
                                    checkedTrackColor = ElectricCyan,
                                    uncheckedThumbColor = SlateBlueText,
                                    uncheckedTrackColor = TacticalSurface
                                ),
                                modifier = Modifier.testTag("focus_mode_switch")
                            )
                        }
                    }
                }
            }

            // Free Fire detection status
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightBlue,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, DeepOutlineBlue)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PackageStatusRow(
                            title = "Free Fire (com.dts.freefireth)",
                            installed = state.telemetry.isFreeFireInstalled
                        )
                        PackageStatusRow(
                            title = "Free Fire MAX (com.dts.freefiremax)",
                            installed = state.telemetry.isFreeFireMaxInstalled
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OpenFreeFireButton(
                            selectedEdition = state.settings.selectedEdition,
                            onSelectEdition = onSelectEdition,
                            onLaunch = onLaunchFreeFire
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = TacticalSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, DeepOutlineBlue.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SlateBlueText)
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = IceWhite
            )
        }
    }
}

@Composable
private fun PackageStatusRow(title: String, installed: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = IceWhite,
            modifier = Modifier.weight(1f)
        )
        Surface(
            color = (if (installed) TacticalEmerald else AmberWarn).copy(alpha = 0.14f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = if (installed) {
                    stringResource(R.string.hud_installed)
                } else {
                    stringResource(R.string.hud_not_installed)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (installed) TacticalEmerald else AmberWarn,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
