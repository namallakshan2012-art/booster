package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.eanzoxDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "eanzoxsensi_preferences"
)

class BoosterRepository(private val context: Context) {

    private object Keys {
        val PRESET_ID = stringPreferencesKey("preset_id")
        val GENERAL = intPreferencesKey("sensi_general")
        val RED_DOT = intPreferencesKey("sensi_red_dot")
        val SCOPE_2X = intPreferencesKey("sensi_scope_2x")
        val SCOPE_4X = intPreferencesKey("sensi_scope_4x")
        val SNIPER_SCOPE = intPreferencesKey("sensi_sniper_scope")
        val FREE_LOOK = intPreferencesKey("sensi_free_look")
        val DPI = intPreferencesKey("sensi_dpi")
        val FIRE_BUTTON = intPreferencesKey("sensi_fire_button")
        val GAME_EDITION = stringPreferencesKey("game_edition")
        val KEEP_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val TOTAL_BOOSTS = intPreferencesKey("total_boosts")
        val LAST_BOOST_MS = longPreferencesKey("last_boost_ms")
    }

    val settingsFlow: Flow<UserBoosterSettings> = context.eanzoxDataStore.data.map { prefs ->
        val defaultCfg = SensiPreset.HEADSHOT.config
        val editionName = prefs[Keys.GAME_EDITION] ?: GameEdition.FREE_FIRE.name
        val edition = GameEdition.entries.firstOrNull { it.name == editionName }
            ?: GameEdition.FREE_FIRE

        UserBoosterSettings(
            activePresetId = prefs[Keys.PRESET_ID] ?: SensiPreset.HEADSHOT.id,
            sensitivity = SensitivityConfig(
                general = prefs[Keys.GENERAL] ?: defaultCfg.general,
                redDot = prefs[Keys.RED_DOT] ?: defaultCfg.redDot,
                scope2x = prefs[Keys.SCOPE_2X] ?: defaultCfg.scope2x,
                scope4x = prefs[Keys.SCOPE_4X] ?: defaultCfg.scope4x,
                sniperScope = prefs[Keys.SNIPER_SCOPE] ?: defaultCfg.sniperScope,
                freeLook = prefs[Keys.FREE_LOOK] ?: defaultCfg.freeLook,
                recommendedDpi = prefs[Keys.DPI] ?: defaultCfg.recommendedDpi,
                fireButtonSize = prefs[Keys.FIRE_BUTTON] ?: defaultCfg.fireButtonSize
            ),
            selectedEdition = edition,
            keepScreenAwake = prefs[Keys.KEEP_AWAKE] ?: true,
            targetFps = prefs[Keys.TARGET_FPS] ?: 90,
            totalBoosts = prefs[Keys.TOTAL_BOOSTS] ?: 0,
            lastBoostTimestampMs = prefs[Keys.LAST_BOOST_MS] ?: 0L
        )
    }

    suspend fun savePreset(preset: SensiPreset) {
        context.eanzoxDataStore.edit { prefs ->
            prefs[Keys.PRESET_ID] = preset.id
            writeConfig(prefs, preset.config)
        }
    }

    suspend fun saveCustomSensitivity(config: SensitivityConfig) {
        context.eanzoxDataStore.edit { prefs ->
            prefs[Keys.PRESET_ID] = "custom"
            writeConfig(prefs, config)
        }
    }

    suspend fun saveEdition(edition: GameEdition) {
        context.eanzoxDataStore.edit { prefs ->
            prefs[Keys.GAME_EDITION] = edition.name
        }
    }

    suspend fun saveKeepScreenAwake(enabled: Boolean) {
        context.eanzoxDataStore.edit { prefs ->
            prefs[Keys.KEEP_AWAKE] = enabled
        }
    }

    suspend fun saveTargetFps(targetFps: Int) {
        context.eanzoxDataStore.edit { prefs ->
            prefs[Keys.TARGET_FPS] = targetFps
        }
    }

    suspend fun recordBoostCompleted(timestampMs: Long) {
        context.eanzoxDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_BOOSTS] ?: 0
            prefs[Keys.TOTAL_BOOSTS] = current + 1
            prefs[Keys.LAST_BOOST_MS] = timestampMs
        }
    }

    private fun writeConfig(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        config: SensitivityConfig
    ) {
        prefs[Keys.GENERAL] = config.general.coerceIn(0, 200)
        prefs[Keys.RED_DOT] = config.redDot.coerceIn(0, 200)
        prefs[Keys.SCOPE_2X] = config.scope2x.coerceIn(0, 200)
        prefs[Keys.SCOPE_4X] = config.scope4x.coerceIn(0, 200)
        prefs[Keys.SNIPER_SCOPE] = config.sniperScope.coerceIn(0, 200)
        prefs[Keys.FREE_LOOK] = config.freeLook.coerceIn(0, 200)
        prefs[Keys.DPI] = config.recommendedDpi.coerceIn(320, 960)
        prefs[Keys.FIRE_BUTTON] = config.fireButtonSize.coerceIn(30, 80)
    }
}
