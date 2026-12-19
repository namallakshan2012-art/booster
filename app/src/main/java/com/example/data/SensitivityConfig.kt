package com.example.data

enum class GameEdition(
    val packageName: String,
    val displayName: String,
    val shortLabel: String
) {
    FREE_FIRE(
        packageName = "com.dts.freefireth",
        displayName = "Free Fire",
        shortLabel = "FF"
    ),
    FREE_FIRE_MAX(
        packageName = "com.dts.freefiremax",
        displayName = "Free Fire MAX",
        shortLabel = "MAX"
    )
}

enum class SensiPreset(
    val id: String,
    val label: String,
    val description: String,
    val config: SensitivityConfig
) {
    BALANCED(
        id = "balanced",
        label = "Balanced",
        description = "Smooth all-round control",
        config = SensitivityConfig(
            general = 132,
            redDot = 112,
            scope2x = 104,
            scope4x = 92,
            sniperScope = 64,
            freeLook = 100,
            recommendedDpi = 480,
            fireButtonSize = 52
        )
    ),
    HEADSHOT(
        id = "headshot",
        label = "Headshot",
        description = "High drag-shot response",
        config = SensitivityConfig(
            general = 188,
            redDot = 172,
            scope2x = 156,
            scope4x = 142,
            sniperScope = 88,
            freeLook = 130,
            recommendedDpi = 640,
            fireButtonSize = 44
        )
    ),
    ONE_TAP(
        id = "onetap",
        label = "One-Tap",
        description = "Crisp Desert Eagle & M1887",
        config = SensitivityConfig(
            general = 198,
            redDot = 182,
            scope2x = 160,
            scope4x = 138,
            sniperScope = 76,
            freeLook = 148,
            recommendedDpi = 720,
            fireButtonSize = 42
        )
    ),
    SNIPER(
        id = "sniper",
        label = "Sniper",
        description = "Steady AWM precision",
        config = SensitivityConfig(
            general = 124,
            redDot = 100,
            scope2x = 90,
            scope4x = 80,
            sniperScope = 54,
            freeLook = 86,
            recommendedDpi = 440,
            fireButtonSize = 56
        )
    ),
    RUSH(
        id = "rush",
        label = "Rush",
        description = "Fast 360° gloo & turn speed",
        config = SensitivityConfig(
            general = 194,
            redDot = 164,
            scope2x = 146,
            scope4x = 126,
            sniperScope = 72,
            freeLook = 175,
            recommendedDpi = 600,
            fireButtonSize = 48
        )
    )
}

data class SensitivityConfig(
    val general: Int = 188,
    val redDot: Int = 172,
    val scope2x: Int = 156,
    val scope4x: Int = 142,
    val sniperScope: Int = 88,
    val freeLook: Int = 130,
    val recommendedDpi: Int = 640,
    val fireButtonSize: Int = 44
) {
    fun toClipboardText(presetLabel: String): String = buildString {
        appendLine("EanzoXsensi — Free Fire Config ($presetLabel)")
        appendLine("General: $general")
        appendLine("Red Dot: $redDot")
        appendLine("2x Scope: $scope2x")
        appendLine("4x Scope: $scope4x")
        appendLine("Sniper Scope: $sniperScope")
        appendLine("Free Look: $freeLook")
        appendLine("DPI: $recommendedDpi | Fire Button: $fireButtonSize%")
    }.trim()
}

data class UserBoosterSettings(
    val activePresetId: String = SensiPreset.HEADSHOT.id,
    val sensitivity: SensitivityConfig = SensiPreset.HEADSHOT.config,
    val selectedEdition: GameEdition = GameEdition.FREE_FIRE,
    val keepScreenAwake: Boolean = true,
    val targetFps: Int = 90,
    val totalBoosts: Int = 0,
    val lastBoostTimestampMs: Long = 0L
)
