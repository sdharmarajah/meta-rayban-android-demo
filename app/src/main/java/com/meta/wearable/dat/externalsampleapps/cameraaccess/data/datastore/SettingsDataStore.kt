package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    private val context: Context
) {
    companion object {
        // Backend Configuration Keys
        val BACKEND_BASE_URL = stringPreferencesKey("backend_base_url")
        val UPLOAD_URL_PATH = stringPreferencesKey("upload_url_path")
        val CAPTURE_COMPLETE_PATH = stringPreferencesKey("capture_complete_path")
        val HEALTH_CHECK_PATH = stringPreferencesKey("health_check_path")
        val STATUS_PATH_TEMPLATE = stringPreferencesKey("status_path_template")
        val SOURCE_LABEL = stringPreferencesKey("source_label")
        val DEMO_LABEL = stringPreferencesKey("demo_label")

        // Default Values
        const val DEFAULT_BASE_URL = "https://shopify-demo-backend.vercel.app"
        const val DEFAULT_UPLOAD_URL_PATH = "/api/mobile/upload-url"
        const val DEFAULT_CAPTURE_COMPLETE_PATH = "/api/mobile/capture-complete"
        const val DEFAULT_HEALTH_CHECK_PATH = "/api/health"
        const val DEFAULT_STATUS_PATH_TEMPLATE = "/api/demo/session/{sessionId}/status"
        const val DEFAULT_SOURCE_LABEL = "meta_rayban_wayfarer"
        const val DEFAULT_DEMO_LABEL = "RayBan Shopify Demo"
    }

    // Flow to observe settings changes
    val backendBaseUrlFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[BACKEND_BASE_URL] ?: DEFAULT_BASE_URL
        }

    val uploadUrlPathFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[UPLOAD_URL_PATH] ?: DEFAULT_UPLOAD_URL_PATH
        }

    val captureCompletePathFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[CAPTURE_COMPLETE_PATH] ?: DEFAULT_CAPTURE_COMPLETE_PATH
        }

    val healthCheckPathFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[HEALTH_CHECK_PATH] ?: DEFAULT_HEALTH_CHECK_PATH
        }

    val sourceLabelFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[SOURCE_LABEL] ?: DEFAULT_SOURCE_LABEL
        }

    val demoSettingsFlow: Flow<DemoSettings> = context.dataStore.data
        .map { preferences ->
            DemoSettings(
                baseUrl = preferences[BACKEND_BASE_URL] ?: DEFAULT_BASE_URL,
                uploadUrlPath = preferences[UPLOAD_URL_PATH] ?: DEFAULT_UPLOAD_URL_PATH,
                captureCompletePath = preferences[CAPTURE_COMPLETE_PATH] ?: DEFAULT_CAPTURE_COMPLETE_PATH,
                healthCheckPath = preferences[HEALTH_CHECK_PATH] ?: DEFAULT_HEALTH_CHECK_PATH,
                statusPathTemplate = preferences[STATUS_PATH_TEMPLATE] ?: DEFAULT_STATUS_PATH_TEMPLATE,
                sourceLabel = preferences[SOURCE_LABEL] ?: DEFAULT_SOURCE_LABEL,
                demoLabel = preferences[DEMO_LABEL] ?: DEFAULT_DEMO_LABEL
            )
        }

    suspend fun saveBackendBaseUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[BACKEND_BASE_URL] = url
        }
    }

    suspend fun saveUploadUrlPath(path: String) {
        context.dataStore.edit { preferences ->
            preferences[UPLOAD_URL_PATH] = path
        }
    }

    suspend fun saveCaptureCompletePath(path: String) {
        context.dataStore.edit { preferences ->
            preferences[CAPTURE_COMPLETE_PATH] = path
        }
    }

    suspend fun saveHealthCheckPath(path: String) {
        context.dataStore.edit { preferences ->
            preferences[HEALTH_CHECK_PATH] = path
        }
    }

    suspend fun saveStatusPathTemplate(template: String) {
        context.dataStore.edit { preferences ->
            preferences[STATUS_PATH_TEMPLATE] = template
        }
    }

    suspend fun saveSourceLabel(label: String) {
        context.dataStore.edit { preferences ->
            preferences[SOURCE_LABEL] = label
        }
    }

    suspend fun saveDemoLabel(label: String) {
        context.dataStore.edit { preferences ->
            preferences[DEMO_LABEL] = label
        }
    }

    suspend fun saveAllSettings(settings: DemoSettings) {
        context.dataStore.edit { preferences ->
            preferences[BACKEND_BASE_URL] = settings.baseUrl
            preferences[UPLOAD_URL_PATH] = settings.uploadUrlPath
            preferences[CAPTURE_COMPLETE_PATH] = settings.captureCompletePath
            preferences[HEALTH_CHECK_PATH] = settings.healthCheckPath
            preferences[STATUS_PATH_TEMPLATE] = settings.statusPathTemplate
            preferences[SOURCE_LABEL] = settings.sourceLabel
            preferences[DEMO_LABEL] = settings.demoLabel
        }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { preferences ->
            preferences.remove(BACKEND_BASE_URL)
            preferences.remove(UPLOAD_URL_PATH)
            preferences.remove(CAPTURE_COMPLETE_PATH)
            preferences.remove(HEALTH_CHECK_PATH)
            preferences.remove(STATUS_PATH_TEMPLATE)
            preferences.remove(SOURCE_LABEL)
            preferences.remove(DEMO_LABEL)
        }
    }
}

data class DemoSettings(
    val baseUrl: String,
    val uploadUrlPath: String,
    val captureCompletePath: String,
    val healthCheckPath: String,
    val statusPathTemplate: String,
    val sourceLabel: String,
    val demoLabel: String
) {
    fun getFullUploadUrl(): String = "$baseUrl$uploadUrlPath"
    fun getFullCaptureCompleteUrl(): String = "$baseUrl$captureCompletePath"
    fun getFullHealthCheckUrl(): String = "$baseUrl$healthCheckPath"
    fun getSessionStatusUrl(sessionId: String): String =
        "$baseUrl${statusPathTemplate.replace("{sessionId}", sessionId)}"
}