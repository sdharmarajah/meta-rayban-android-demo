package com.meta.wearable.dat.externalsampleapps.cameraaccess.viewmodels


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.api.NetworkResult
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore.DemoSettings
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.repository.RayBanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConfigViewModel @Inject constructor(
    private val repository: RayBanRepository
) : ViewModel() {

    private val _settings = MutableStateFlow<DemoSettings?>(null)
    val settings: StateFlow<DemoSettings?> = _settings.asStateFlow()


    private val _testHealthResult = MutableStateFlow<HealthTestResult?>(null)
    val testHealthResult: StateFlow<HealthTestResult?> = _testHealthResult.asStateFlow()

    private val updateFlow = MutableStateFlow<DemoSettings?>(null)

    init {
        loadSettings()
        viewModelScope.launch {
            updateFlow
                .debounce(500)
                .collect { settings ->
                    settings?.let { repository.saveSettings(it) }
                }
        }
    }



    private fun loadSettings() {
        viewModelScope.launch {
            _settings.value = repository.getCurrentSettings()
        }
    }


    fun updateSetting(update: (DemoSettings) -> DemoSettings) {
        val newValue = _settings.value?.let(update) ?: return
        _settings.value = newValue
        updateFlow.value = newValue
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            repository.resetSettings()
            loadSettings()
        }
    }

    fun testHealth() {
        viewModelScope.launch {
            _testHealthResult.value = HealthTestResult.Testing

            val result = repository.checkHealth()
            _testHealthResult.value = when (result) {
                is NetworkResult.Success -> {
                    HealthTestResult.Success("Backend reachable! Status: ${result.data?.status ?: "OK"}")
                }

                is NetworkResult.Error -> {
                    HealthTestResult.Error("Error: ${result.message}")
                }

                is NetworkResult.Exception -> {
                    HealthTestResult.Error("Exception: ${result.throwable.message}")
                }

                else -> HealthTestResult.Error("Unknown error")
            }
        }
    }

    fun clearHealthTestResult() {
        _testHealthResult.value = null
    }
}

sealed class SaveResult {
    object Success : SaveResult()
    data class Error(val message: String) : SaveResult()
}

sealed class HealthTestResult {
    object Testing : HealthTestResult()
    data class Success(val message: String) : HealthTestResult()
    data class Error(val message: String) : HealthTestResult()
}