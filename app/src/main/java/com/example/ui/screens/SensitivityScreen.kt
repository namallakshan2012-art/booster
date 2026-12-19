package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SensiPreset
import com.example.data.SensitivityConfig
import com.example.ui.BoosterUiState
import com.example.ui.theme.AbyssNavy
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
import com.example.ui.theme.TacticalSurface

@Composable
fun SensitivityScreen(
    state: BoosterUiState,
    onSelectPreset: (SensiPreset) -> Unit,
    onUpdateSensitivity: ((SensitivityConfig) -> SensitivityConfig) -> Unit,
    onCopyConfig: () -> Unit,
    onReset: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val cfg = state.settings.sensitivity
    val activePreset = SensiPreset.entries.firstOrNull { it.id == state.settings.activePresetId }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.sensi_section_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = IceWhite
                        )
                        Text(
                            text = activePreset?.description ?: "Custom pro configuration",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateBlueText
                        )
                    }
                    Surface(
                        color = ElectricCyan.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = (activePreset?.label ?: stringResource(R.string.preset_custom)).uppercase(),
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Interactive crosshair preview card
            item {
                CrosshairPreviewCard(config = cfg)
            }

            // Playstyle preset strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SensiPreset.entries, key = { it.id }) { preset ->
                        val selected = preset.id == state.settings.activePresetId
                        Surface(
                            color = if (selected) ElectricCyan else TacticalSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (selected) ElectricCyan else DeepOutlineBlue
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onSelectPreset(preset) }
                                .testTag("sensi_preset_${preset.id}")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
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
            }

            // Main Free Fire 0-200 sensitivity sliders
            item {
                Surface(
                    color = MidnightBlue,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, DeepOutlineBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TunerSlider(
                            label = stringResource(R.string.sensi_general),
                            value = cfg.general,
                            range = 0f..200f,
                            unit = "",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(general = v) } }
                        )
                        TunerSlider(
                            label = stringResource(R.string.sensi_red_dot),
                            value = cfg.redDot,
                            range = 0f..200f,
                            unit = "",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(redDot = v) } }
                        )
                        TunerSlider(
                            label = stringResource(R.string.sensi_scope_2x),
                            value = cfg.scope2x,
                            range = 0f..200f,
                            unit = "",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(scope2x = v) } }
                        )
                        TunerSlider(
                            label = stringResource(R.string.sensi_scope_4x),
                            value = cfg.scope4x,
                            range = 0f..200f,
                            unit = "",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(scope4x = v) } }
                        )
                        TunerSlider(
                            label = stringResource(R.string.sensi_sniper),
                            value = cfg.sniperScope,
                            range = 0f..200f,
                            unit = "",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(sniperScope = v) } }
                        )
                        TunerSlider(
                            label = stringResource(R.string.sensi_free_look),
                            value = cfg.freeLook,
                            range = 0f..200f,
                            unit = "",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(freeLook = v) } }
                        )
                    }
                }
            }

            // DPI & Fire Button controls
            item {
                Surface(
                    color = MidnightBlue,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, DeepOutlineBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TunerSlider(
                            label = stringResource(R.string.sensi_dpi),
                            value = cfg.recommendedDpi,
                            range = 320f..960f,
                            unit = " DPI",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(recommendedDpi = v) } }
                        )
                        TunerSlider(
                            label = stringResource(R.string.sensi_fire_btn),
                            value = cfg.fireButtonSize,
                            range = 30f..80f,
                            unit = "%",
                            onValueChange = { v -> onUpdateSensitivity { it.copy(fireButtonSize = v) } }
                        )
                    }
                }
            }

            // Copy & Reset action buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReset,
                        border = BorderStroke(1.dp, DeepOutlineBlue),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IceWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("sensi_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = stringResource(R.string.cd_reset_sensi),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.sensi_reset),
                            fontFamily = OrbitronFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onCopyConfig,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = OnCyanDark
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .testTag("sensi_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_sensi),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.sensi_copy),
                            fontFamily = OrbitronFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrosshairPreviewCard(config: SensitivityConfig) {
    val dragSpeedRatio = (config.general / 200f).coerceIn(0.1f, 1f)
    val outerRadiusScale = 0.55f + (config.fireButtonSize - 30) / 100f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MidnightBlue,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(ElectricCyan.copy(alpha = 0.5f), DeepOutlineBlue))
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .size(92.dp)
                    .background(AbyssNavy, RoundedCornerShape(14.dp))
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseR = size.minDimension * 0.34f * outerRadiusScale
                drawCircle(
                    color = ElectricCyan.copy(alpha = 0.25f),
                    radius = baseR,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = NeonAzure.copy(alpha = 0.45f),
                    radius = baseR * 0.6f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                val gap = 6.dp.toPx() + (1f - dragSpeedRatio) * 6.dp.toPx()
                val arm = 12.dp.toPx() + dragSpeedRatio * 8.dp.toPx()
                drawLine(ElectricCyan, Offset(center.x - gap - arm, center.y), Offset(center.x - gap, center.y), 2.dp.toPx(), StrokeCap.Round)
                drawLine(ElectricCyan, Offset(center.x + gap, center.y), Offset(center.x + gap + arm, center.y), 2.dp.toPx(), StrokeCap.Round)
                drawLine(ElectricCyan, Offset(center.x, center.y - gap - arm), Offset(center.x, center.y - gap), 2.dp.toPx(), StrokeCap.Round)
                drawLine(ElectricCyan, Offset(center.x, center.y + gap), Offset(center.x, center.y + gap + arm), 2.dp.toPx(), StrokeCap.Round)
                drawCircle(color = Color(0xFFFF5722), radius = 2.8.dp.toPx(), center = center)
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "AIM RESPONSE PROFILE",
                    fontFamily = OrbitronFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan
                )
                MetricLine("Drag Velocity", "${(dragSpeedRatio * 100).toInt()}%")
                MetricLine("DPI Target", "${config.recommendedDpi}")
                MetricLine("Fire Button", "${config.fireButtonSize}%")
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = SlateBlueText)
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = IceWhite
        )
    }
}

@Composable
private fun TunerSlider(
    label: String,
    value: Int,
    range: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = IceWhite
            )
            Text(
                text = "$value$unit",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = ElectricCyan
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = SteelBlueContainer
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
