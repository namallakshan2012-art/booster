package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoosterRepository
import com.example.data.DeviceTelemetry
import com.example.data.DeviceTelemetryMonitor
import com.example.data.GameEdition
import com.example.data.SensiPreset
import com.example.data.SensitivityConfig
import com.example.data.UserBoosterSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class BoosterTab {
    HOME,
    SENSI,
    HUD
}

enum class BoostPhase {
    READY,
    BOOSTING,
    BOOSTED
}

data class FpsMetrics(
    val currentFps: Int = 60,
    val frameTimeMs: Float = 16.6f,
    val minFps: Int = 60,
    val avgFps: Int = 60,
    val maxFps: Int = 60,
    val history: List<Float> = emptyList()
)

data class BoosterUiState(
    val settings: UserBoosterSettings = UserBoosterSettings(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val fps: FpsMetrics = FpsMetrics(),
    val boostPhase: BoostPhase = BoostPhase.READY,
    val boostProgress: Float = 0f,
    val boostStepLabel: String = "",
    val lastCacheClearedKb: Long = 0L,
    val installPromptEdition: GameEdition? = null
)

class BoosterViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BoosterRepository(application.applicationContext)
    private val telemetryMonitor = DeviceTelemetryMonitor(application.applicationContext)

    private val _uiState = MutableStateFlow(BoosterUiState())
    val uiState: StateFlow<BoosterUiState> = _uiState.asStateFlow()

    private val fpsRingBuffer = ArrayDeque<Float>(MAX_FPS_SAMPLES)

    init {
        viewModelScope.launch {
            repository.settingsFlow.collect { saved ->
                _uiState.update { it.copy(settings = saved) }
            }
        }
        refreshTelemetry()
        viewModelScope.launch {
            while (true) {
                delay(2500L)
                refreshTelemetry()
            }
        }
    }

    fun refreshTelemetry() {
        viewModelScope.launch(Dispatchers.IO) {
            val snap = telemetryMonitor.snapshot()
            _uiState.update { it.copy(telemetry = snap) }
        }
    }

    fun recordFpsSample(fps: Float, frameTimeMs: Float) {
        val clamped = fps.coerceIn(1f, 240f)
        if (fpsRingBuffer.size >= MAX_FPS_SAMPLES) {
            fpsRingBuffer.removeFirst()
        }
        fpsRingBuffer.addLast(clamped)

        val historyCopy = fpsRingBuffer.toList()
        val avg = if (historyCopy.isNotEmpty()) historyCopy.average().toInt() else clamped.toInt()
        val min = historyCopy.minOrNull()?.toInt() ?: clamped.toInt()
        val max = historyCopy.maxOrNull()?.toInt() ?: clamped.toInt()

        _uiState.update { current ->
            current.copy(
                fps = FpsMetrics(
                    currentFps = clamped.toInt(),
                    frameTimeMs = frameTimeMs.coerceIn(1f, 200f),
                    minFps = min,
                    avgFps = avg,
                    maxFps = max,
                    history = historyCopy
                )
            )
        }
    }

    fun triggerBoost() {
        if (_uiState.value.boostPhase == BoostPhase.BOOSTING) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    boostPhase = BoostPhase.BOOSTING,
                    boostProgress = 0.08f,
                    boostStepLabel = "Analyzing device telemetry..."
                )
            }
            delay(380L)

            _uiState.update {
                it.copy(
                    boostProgress = 0.36f,
                    boostStepLabel = "Clearing temporary app cache..."
                )
            }
            val clearedBytes = withContext(Dispatchers.IO) {
                telemetryMonitor.clearAppCacheBytes()
            }
            delay(460L)

            _uiState.update {
                it.copy(
                    boostProgress = 0.68f,
                    boostStepLabel = "Calibrating frame pacing & sensitivity..."
                )
            }
            delay(440L)

            _uiState.update {
                it.copy(
                    boostProgress = 0.92f,
                    boostStepLabel = "Activating Game Focus profile..."
                )
            }
            val updatedTelemetry = withContext(Dispatchers.IO) {
                telemetryMonitor.snapshot()
            }
            repository.saveKeepScreenAwake(true)
            repository.recordBoostCompleted(System.currentTimeMillis())
            delay(300L)

            _uiState.update {
                it.copy(
                    boostPhase = BoostPhase.BOOSTED,
                    boostProgress = 1f,
                    boostStepLabel = "Optimized • ${updatedTelemetry.availableRamMb} MB free • ${updatedTelemetry.displayRefreshHz} Hz",
                    lastCacheClearedKb = clearedBytes / 1024L,
                    telemetry = updatedTelemetry
                )
            }
        }
    }

    fun selectPreset(preset: SensiPreset) {
        viewModelScope.launch {
            repository.savePreset(preset)
        }
    }

    fun updateSensitivity(transform: (SensitivityConfig) -> SensitivityConfig) {
        val next = transform(_uiState.value.settings.sensitivity)
        viewModelScope.launch {
            repository.saveCustomSensitivity(next)
        }
    }

    fun resetSensitivityToDefault() {
        selectPreset(SensiPreset.HEADSHOT)
    }

    fun selectEdition(edition: GameEdition) {
        viewModelScope.launch {
            repository.saveEdition(edition)
        }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveKeepScreenAwake(enabled)
        }
    }

    fun setTargetFps(targetFps: Int) {
        viewModelScope.launch {
            repository.saveTargetFps(targetFps)
        }
    }

    fun resolveLaunchIntent(edition: GameEdition = _uiState.value.settings.selectedEdition): Intent? {
        val intent = telemetryMonitor.buildLaunchIntent(edition)
        if (intent == null) {
            _uiState.update { it.copy(installPromptEdition = edition) }
        }
        return intent
    }

    fun dismissInstallPrompt() {
        _uiState.update { it.copy(installPromptEdition = null) }
    }

    fun activePresetLabel(): String {
        val id = _uiState.value.settings.activePresetId
        return SensiPreset.entries.firstOrNull { it.id == id }?.label ?: "Custom"
    }

    companion object {
        private const val MAX_FPS_SAMPLES = 48
    }
}
