package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameEdition
import com.example.ui.BoostPhase
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.DeepOutlineBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmberRed
import com.example.ui.theme.IceWhite
import com.example.ui.theme.IgnitionOrange
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonAzure
import com.example.ui.theme.OnCyanDark
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SteelBlueContainer
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TacticalSurface
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EanzoXLogoHeader(
    boostPhase: BoostPhase,
    modifier: Modifier = Modifier
) {
    val badgeColor by animateColorAsState(
        targetValue = when (boostPhase) {
            BoostPhase.READY -> ElectricCyan
            BoostPhase.BOOSTING -> AmberWarn
            BoostPhase.BOOSTED -> TacticalEmerald
        },
        label = "statusColor"
    )
    val badgeLabel = when (boostPhase) {
        BoostPhase.READY -> stringResource(R.string.status_ready)
        BoostPhase.BOOSTING -> stringResource(R.string.status_boosting)
        BoostPhase.BOOSTED -> stringResource(R.string.status_boosted)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(ElectricCyan, NeonAzure)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(AbyssNavy)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_eanzox_logo),
                    contentDescription = stringResource(R.string.cd_eanzox_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = IceWhite, fontWeight = FontWeight.Bold)) {
                            append(stringResource(R.string.brand_prefix))
                        }
                        withStyle(SpanStyle(color = ElectricCyan, fontWeight = FontWeight.ExtraBold)) {
                            append(stringResource(R.string.brand_accent))
                        }
                        withStyle(SpanStyle(color = IceWhite, fontWeight = FontWeight.Medium)) {
                            append(stringResource(R.string.brand_suffix))
                        }
                    },
                    fontFamily = OrbitronFontFamily,
                    fontSize = 20.sp,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateBlueText
                )
            }
        }

        Surface(
            color = badgeColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FpsRadialMeter(
    currentFps: Int,
    frameTimeMs: Float,
    displayRefreshHz: Int,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp
) {
    val maxScale = maxOf(60, displayRefreshHz).toFloat()
    val targetSweepRatio = (currentFps / maxScale).coerceIn(0.05f, 1f)
    val animatedRatio by animateFloatAsState(
        targetValue = targetSweepRatio,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "fpsSweep"
    )
    val accentColor = when {
        currentFps >= (maxScale * 0.85f).toInt() -> TacticalEmerald
        currentFps >= (maxScale * 0.55f).toInt() -> ElectricCyan
        else -> AmberWarn
    }
    val fpsCd = stringResource(R.string.cd_fps_gauge)

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "$fpsCd: $currentFps FPS" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val inset = strokeWidth / 2f + 6.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val startAngle = 135f
            val sweepTotal = 270f

            // Subtle outer ring ticks
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val tickOuter = this.size.width / 2f - 1.dp.toPx()
            val tickInner = tickOuter - 4.dp.toPx()
            for (i in 0..18) {
                val angleDeg = startAngle + (sweepTotal / 18f) * i
                val rad = Math.toRadians(angleDeg.toDouble())
                val start = Offset(
                    center.x + (cos(rad) * tickInner).toFloat(),
                    center.y + (sin(rad) * tickInner).toFloat()
                )
                val end = Offset(
                    center.x + (cos(rad) * tickOuter).toFloat(),
                    center.y + (sin(rad) * tickOuter).toFloat()
                )
                drawLine(
                    color = if (i / 18f <= animatedRatio) accentColor.copy(alpha = 0.85f)
                    else DeepOutlineBlue.copy(alpha = 0.6f),
                    start = start,
                    end = end,
                    strokeWidth = if (i % 6 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Track arc
            drawArc(
                color = SteelBlueContainer,
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Glow arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(NeonAzure, ElectricCyan, accentColor, NeonAzure)
                ),
                startAngle = startAngle,
                sweepAngle = sweepTotal * animatedRatio,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.fps_label),
                style = MaterialTheme.typography.labelSmall,
                color = SlateBlueText
            )
            Text(
                text = "$currentFps",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                color = IceWhite
            )
            Text(
                text = stringResource(R.string.frame_time_format, frameTimeMs),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = accentColor
            )
        }
    }
}

@Composable
fun BoostOrbButton(
    phase: BoostPhase,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "boostPressScale"
    )

    val infinite = rememberInfiniteTransition(label = "orbSpin")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (phase == BoostPhase.BOOSTING) 1400 else 8000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val coreAccent by animateColorAsState(
        targetValue = when (phase) {
            BoostPhase.READY -> ElectricCyan
            BoostPhase.BOOSTING -> AmberWarn
            BoostPhase.BOOSTED -> TacticalEmerald
        },
        label = "orbAccent"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = if (phase == BoostPhase.READY) 0f else progress,
        animationSpec = tween(durationMillis = 280),
        label = "orbProgress"
    )

    Box(
        modifier = modifier
            .size(164.dp)
            .scale(pressScale)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("boost_button")
            .semantics {
                contentDescription = when (phase) {
                    BoostPhase.READY -> "Boost device performance for Free Fire"
                    BoostPhase.BOOSTING -> "Optimizing device performance"
                    BoostPhase.BOOSTED -> "Boosted and ready for Free Fire"
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Ambient radial glow halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coreAccent.copy(alpha = 0.28f * pulse),
                        coreAccent.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Outer orbiting dashed tactical arc
            val outerInset = 10.dp.toPx()
            val outerSize = Size(this.size.width - outerInset * 2, this.size.height - outerInset * 2)
            drawArc(
                color = coreAccent.copy(alpha = 0.55f),
                startAngle = rotation,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(outerInset, outerInset),
                size = outerSize,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = NeonAzure.copy(alpha = 0.6f),
                startAngle = rotation + 180f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(outerInset, outerInset),
                size = outerSize,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Inner progress ring
            val innerInset = 20.dp.toPx()
            val innerSize = Size(this.size.width - innerInset * 2, this.size.height - innerInset * 2)
            drawArc(
                color = DeepOutlineBlue,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(innerInset, innerInset),
                size = innerSize,
                style = Stroke(width = 5.dp.toPx())
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = coreAccent,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(innerInset, innerInset),
                    size = innerSize,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Core dark metallic disc
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(SteelBlueContainer, MidnightBlue, AbyssNavy)
                    )
                )
                .border(
                    width = 1.8.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(coreAccent, NeonAzure.copy(alpha = 0.5f))
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = when (phase) {
                        BoostPhase.READY -> Icons.Rounded.Bolt
                        BoostPhase.BOOSTING -> Icons.Rounded.Speed
                        BoostPhase.BOOSTED -> Icons.Rounded.CheckCircle
                    },
                    contentDescription = null,
                    tint = coreAccent,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when (phase) {
                        BoostPhase.READY -> stringResource(R.string.boost_action)
                        BoostPhase.BOOSTING -> "${(progress * 100).toInt()}%"
                        BoostPhase.BOOSTED -> stringResource(R.string.boost_active)
                    },
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 1.2.sp,
                    color = IceWhite
                )
            }
        }
    }
}

@Composable
fun OpenFreeFireButton(
    selectedEdition: GameEdition,
    onSelectEdition: (GameEdition) -> Unit,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Edition selector toggle pill (FF / MAX)
        Surface(
            color = TacticalSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DeepOutlineBlue)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                GameEdition.entries.forEach { edition ->
                    val selected = edition == selectedEdition
                    Surface(
                        color = if (selected) ElectricCyan else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectEdition(edition) }
                            .testTag("edition_${edition.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = edition.shortLabel,
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selected) OnCyanDark else SlateBlueText
                            )
                        }
                    }
                }
            }
        }

        // Main ignition Free Fire launch button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(EmberRed, IgnitionOrange, Color(0xFFFF8F00))
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFFFFAB91).copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable(onClick = onLaunch)
                .testTag("open_free_fire_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = stringResource(R.string.cd_open_free_fire),
                    tint = IceWhite,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedEdition == GameEdition.FREE_FIRE_MAX) {
                        stringResource(R.string.open_free_fire_max)
                    } else {
                        stringResource(R.string.open_free_fire)
                    },
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 1.0.sp,
                    color = IceWhite,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TelemetryStatChip(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MidnightBlue.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DeepOutlineBlue.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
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
}

@Composable
fun LiveFpsSparkline(
    samples: List<Float>,
    maxScale: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val safeMax = maxScale.coerceAtLeast(60f)

        // Horizontal grid lines
        for (i in 1..3) {
            val y = h * (i / 4f)
            drawLine(
                color = DeepOutlineBlue.copy(alpha = 0.45f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (samples.size < 2) return@Canvas

        val stepX = w / (samples.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()

        samples.forEachIndexed { index, value ->
            val x = index * stepX
            val normalized = (value / safeMax).coerceIn(0f, 1.05f)
            val y = h - (normalized * (h - 8.dp.toPx())) - 4.dp.toPx()
            if (index == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(ElectricCyan.copy(alpha = 0.34f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = ElectricCyan,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
