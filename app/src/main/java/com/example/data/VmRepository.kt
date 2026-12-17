package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rootbox_vm_prefs")

data class PersistedVmState(
    val isRootEnabled: Boolean = true,
    val installedIds: Set<String> = setOf("sys_magisk", "sys_terminal", "game_snake"),
    val enabledModuleIds: Set<String> = setOf("mod_fps_120", "mod_gpu_turbo", "mod_touch_boost"),
    val checklistDoneIds: Set<String> = emptySet(),
    val importedApps: List<VirtualApp> = emptyList(),
    val highScores: Map<String, Int> = emptyMap(),
    val vmDpi: Int = 420,
    val targetFps: Int = 120
)

class VmRepository(private val context: Context) {

    private object Keys {
        val IS_ROOT_ENABLED = booleanPreferencesKey("is_root_enabled")
        val INSTALLED_IDS = stringSetPreferencesKey("installed_ids")
        val ENABLED_MODULES = stringSetPreferencesKey("enabled_modules")
        val CHECKLIST_DONE = stringSetPreferencesKey("checklist_done")
        val IMPORTED_APPS_JSON = stringPreferencesKey("imported_apps_json")
        val HIGH_SCORES_JSON = stringPreferencesKey("high_scores_json")
        val VM_DPI = intPreferencesKey("vm_dpi")
        val TARGET_FPS = intPreferencesKey("target_fps")
    }

    val persistedState: Flow<PersistedVmState> = context.dataStore.data.map { prefs ->
        PersistedVmState(
            isRootEnabled = prefs[Keys.IS_ROOT_ENABLED] ?: true,
            installedIds = prefs[Keys.INSTALLED_IDS]
                ?: setOf("sys_magisk", "sys_terminal", "game_snake"),
            enabledModuleIds = prefs[Keys.ENABLED_MODULES]
                ?: setOf("mod_fps_120", "mod_gpu_turbo", "mod_touch_boost"),
            checklistDoneIds = prefs[Keys.CHECKLIST_DONE] ?: emptySet(),
            importedApps = parseImportedApps(prefs[Keys.IMPORTED_APPS_JSON]),
            highScores = parseHighScores(prefs[Keys.HIGH_SCORES_JSON]),
            vmDpi = prefs[Keys.VM_DPI] ?: 420,
            targetFps = prefs[Keys.TARGET_FPS] ?: 120
        )
    }

    suspend fun setRootEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_ROOT_ENABLED] = enabled }
    }

    suspend fun markAppInstalled(appId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.INSTALLED_IDS]
                ?: setOf("sys_magisk", "sys_terminal", "game_snake")
            prefs[Keys.INSTALLED_IDS] = current + appId
        }
    }

    suspend fun markAppUninstalled(appId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.INSTALLED_IDS]
                ?: setOf("sys_magisk", "sys_terminal", "game_snake")
            prefs[Keys.INSTALLED_IDS] = current - appId
        }
    }

    suspend fun toggleModule(moduleId: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_MODULES]
                ?: setOf("mod_fps_120", "mod_gpu_turbo", "mod_touch_boost")
            prefs[Keys.ENABLED_MODULES] = if (enabled) current + moduleId else current - moduleId
        }
    }

    suspend fun toggleChecklist(stepId: String, done: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CHECKLIST_DONE] ?: emptySet()
            prefs[Keys.CHECKLIST_DONE] = if (done) current + stepId else current - stepId
        }
    }

    suspend fun saveImportedApps(apps: List<VirtualApp>) {
        val array = JSONArray()
        apps.forEach { app ->
            val obj = JSONObject().apply {
                put("id", app.id)
                put("name", app.name)
                put("subtitle", app.subtitle)
                put("packageName", app.packageName)
                put("version", app.version)
                put("sizeMb", app.sizeMb)
                put("type", app.type.name)
                put("accentHex", app.accentHex)
                put("badgeText", app.badgeText)
                put("apkUriString", app.apkUriString ?: "")
            }
            array.put(obj)
        }
        context.dataStore.edit { it[Keys.IMPORTED_APPS_JSON] = array.toString() }
    }

    suspend fun saveHighScore(gameId: String, score: Int) {
        context.dataStore.edit { prefs ->
            val current = parseHighScores(prefs[Keys.HIGH_SCORES_JSON]).toMutableMap()
            val prev = current[gameId] ?: 0
            if (score > prev) {
                current[gameId] = score
                val obj = JSONObject()
                current.forEach { (k, v) -> obj.put(k, v) }
                prefs[Keys.HIGH_SCORES_JSON] = obj.toString()
            }
        }
    }

    suspend fun updateDisplaySettings(dpi: Int, targetFps: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VM_DPI] = dpi
            prefs[Keys.TARGET_FPS] = targetFps
        }
    }

    private fun parseImportedApps(raw: String?): List<VirtualApp> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val typeName = obj.optString("type", VirtualAppType.IMPORTED_APK.name)
                    val appType = runCatching { VirtualAppType.valueOf(typeName) }
                        .getOrDefault(VirtualAppType.IMPORTED_APK)
                    add(
                        VirtualApp(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            subtitle = obj.optString("subtitle", "ไฟล์ .APK ในเครื่องจำลอง"),
                            packageName = obj.optString("packageName", "com.imported.game"),
                            version = obj.optString("version", "1.0"),
                            sizeMb = obj.optString("sizeMb", "0 MB"),
                            type = appType,
                            isInstalled = true,
                            accentHex = obj.optLong("accentHex", 0xFF00E5FF),
                            badgeText = obj.optString("badgeText", "APK"),
                            apkUriString = obj.optString("apkUriString").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseHighScores(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    put(key, obj.optInt(key, 0))
                }
            }
        }.getOrDefault(emptyMap())
    }
}
