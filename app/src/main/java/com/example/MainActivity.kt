package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Choreographer
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameEdition
import com.example.ui.BoosterTab
import com.example.ui.BoosterViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SensitivityScreen
import com.example.ui.screens.TelemetryHudScreen
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.DeepOutlineBlue
import com.example.ui.theme.EanzoXsensiTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.OnCyanDark
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SlateBlueText
import com.example.ui.theme.SteelBlueContainer
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: BoosterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            EanzoXsensiTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // Apply Focus Mode (keep screen awake) dynamically
                LaunchedEffect(uiState.settings.keepScreenAwake) {
                    if (uiState.settings.keepScreenAwake) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                // Real-time Choreographer FPS measurement
                DisposableEffect(Unit) {
                    val choreographer = Choreographer.getInstance()
                    var lastFrameNs = 0L
                    var windowStartNs = 0L
                    var frameCount = 0

                    val callback = object : Choreographer.FrameCallback {
                        override fun doFrame(frameTimeNanos: Long) {
                            if (windowStartNs == 0L) {
                                windowStartNs = frameTimeNanos
                                lastFrameNs = frameTimeNanos
                            }
                            frameCount++
                            val frameDeltaMs = (frameTimeNanos - lastFrameNs) / 1_000_000f
                            lastFrameNs = frameTimeNanos

                            val elapsedNs = frameTimeNanos - windowStartNs
                            if (elapsedNs >= 500_000_000L) {
                                val fps = (frameCount * 1_000_000_000f) / elapsedNs.toFloat()
                                viewModel.recordFpsSample(fps, frameDeltaMs)
                                frameCount = 0
                                windowStartNs = frameTimeNanos
                            }
                            choreographer.postFrameCallback(this)
                        }
                    }
                    choreographer.postFrameCallback(callback)
                    onDispose {
                        choreographer.removeFrameCallback(callback)
                    }
                }

                EanzoXsensiApp(
                    viewModel = viewModel,
                    onOpenPlayStore = { edition -> openPlayStore(edition) }
                )
            }
        }
    }

    private fun openPlayStore(edition: GameEdition) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=${edition.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=${edition.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        try {
            startActivity(marketIntent)
        } catch (_: Exception) {
            try {
                startActivity(webIntent)
            } catch (_: Exception) {
                // No handler available
            }
        }
    }
}

@Composable
private fun EanzoXsensiApp(
    viewModel: BoosterViewModel,
    onOpenPlayStore: (GameEdition) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(BoosterTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val copiedMessage = stringResource(R.string.sensi_copied)

    val launchFreeFire: () -> Unit = {
        val intent = viewModel.resolveLaunchIntent()
        if (intent != null) {
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                scope.launch {
                    snackbarHostState.showSnackbar("Unable to launch ${state.settings.selectedEdition.displayName}")
                }
            }
        }
    }

    val copySensiToClipboard: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val text = state.settings.sensitivity.toClipboardText(viewModel.activePresetLabel())
        clipboard?.setPrimaryClip(ClipData.newPlainText("EanzoXsensi Config", text))
        scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssNavy)
    ) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = AbyssNavy,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    EanzoXBottomBar(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    EanzoXNavRail(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it }
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = activeTab, label = "tabCrossfade") { tab ->
                        when (tab) {
                            BoosterTab.HOME -> HomeScreen(
                                state = state,
                                onBoostClick = viewModel::triggerBoost,
                                onSelectPreset = viewModel::selectPreset,
                                onQuickGeneralChange = { v ->
                                    viewModel.updateSensitivity { it.copy(general = v) }
                                },
                                onQuickRedDotChange = { v ->
                                    viewModel.updateSensitivity { it.copy(redDot = v) }
                                },
                                onOpenFullSensi = { activeTab = BoosterTab.SENSI },
                                onSelectEdition = viewModel::selectEdition,
                                onLaunchFreeFire = launchFreeFire
                            )

                            BoosterTab.SENSI -> SensitivityScreen(
                                state = state,
                                onSelectPreset = viewModel::selectPreset,
                                onUpdateSensitivity = viewModel::updateSensitivity,
                                onCopyConfig = copySensiToClipboard,
                                onReset = viewModel::resetSensitivityToDefault,
                                onBackToHome = { activeTab = BoosterTab.HOME }
                            )

                            BoosterTab.HUD -> TelemetryHudScreen(
                                state = state,
                                onSetKeepAwake = viewModel::setKeepScreenAwake,
                                onSetTargetFps = viewModel::setTargetFps,
                                onSelectEdition = viewModel::selectEdition,
                                onLaunchFreeFire = launchFreeFire,
                                onBackToHome = { activeTab = BoosterTab.HOME }
                            )
                        }
                    }
                }
            }
        }
    }

    val missingEdition = state.installPromptEdition
    if (missingEdition != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissInstallPrompt,
            containerColor = MidnightBlue,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = stringResource(R.string.install_prompt_title),
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.install_prompt_body, missingEdition.displayName),
                    color = SlateBlueText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissInstallPrompt()
                        onOpenPlayStore(missingEdition)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = OnCyanDark
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("open_play_store_button")
                ) {
                    Text(
                        text = stringResource(R.string.open_play_store),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissInstallPrompt,
                    modifier = Modifier.testTag("dismiss_install_dialog_button")
                ) {
                    Text(
                        text = stringResource(R.string.dismiss),
                        color = SlateBlueText
                    )
                }
            }
        )
    }
}

@Composable
private fun EanzoXBottomBar(
    activeTab: BoosterTab,
    onSelectTab: (BoosterTab) -> Unit
) {
    NavigationBar(
        containerColor = MidnightBlue,
        tonalElevation = 0.dp
    ) {
        BoosterTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (labelRes, selectedIcon, unselectedIcon, tag) = when (tab) {
                BoosterTab.HOME -> NavItemMeta(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home")
                BoosterTab.SENSI -> NavItemMeta(R.string.nav_sensi, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_sensi")
                BoosterTab.HUD -> NavItemMeta(R.string.nav_telemetry, Icons.Rounded.Speed, Icons.Outlined.Speed, "nav_hud")
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) selectedIcon else unselectedIcon,
                        contentDescription = stringResource(labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes).uppercase(),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    indicatorColor = SteelBlueContainer,
                    unselectedIconColor = SlateBlueText,
                    unselectedTextColor = SlateBlueText
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

@Composable
private fun EanzoXNavRail(
    activeTab: BoosterTab,
    onSelectTab: (BoosterTab) -> Unit
) {
    NavigationRail(
        containerColor = MidnightBlue,
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoosterTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (labelRes, selectedIcon, unselectedIcon, tag) = when (tab) {
                BoosterTab.HOME -> NavItemMeta(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "rail_home")
                BoosterTab.SENSI -> NavItemMeta(R.string.nav_sensi, Icons.Rounded.Tune, Icons.Outlined.Tune, "rail_sensi")
                BoosterTab.HUD -> NavItemMeta(R.string.nav_telemetry, Icons.Rounded.Speed, Icons.Outlined.Speed, "rail_hud")
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) selectedIcon else unselectedIcon,
                        contentDescription = stringResource(labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes).uppercase(),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    indicatorColor = SteelBlueContainer,
                    unselectedIconColor = SlateBlueText,
                    unselectedTextColor = SlateBlueText
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

private data class NavItemMeta(
    val labelRes: Int,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String
)
