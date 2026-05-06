package com.meta.wearable.dat.externalsampleapps.cameraaccess.viewmodels

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meta.wearable.dat.externalsampleapps.cameraaccess.R
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore.DemoSettings
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.CaptureCompleteResponse
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.repository.RayBanRepository
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.repository.UploadProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: RayBanRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _navigateEvent = MutableSharedFlow<Unit>()
    val navigateEvent = _navigateEvent.asSharedFlow()

    private val _snackbarMessageEvent = MutableSharedFlow<Int>()
    val snackbarMessageEvent = _snackbarMessageEvent.asSharedFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val settings = repository.getCurrentSettings()
            _uiState.update { it.copy(settings = settings) }
        }
    }

    fun uploadImageBitmap(image: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {

            _uiState.update {
                it.copy(
                    isUploading = true,
                    uploadProgress = null,
                    uploadError = null,
                    uploadCompleteResponse = null
                )
            }

            val filename = "IMG_${System.currentTimeMillis()}.jpeg"
            val imagesFolder = File(context.filesDir, "images")
            try {
                imagesFolder.mkdirs()
                val file = File(imagesFolder, filename)
                FileOutputStream(file).use { stream ->
                    image.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                }

                delay(500)
                uploadImage(imageUri = file.toUri(), filename = filename)

            } catch (e: IOException) {
                _uiState.update { state ->
                    state.copy(
                        isUploading = false,
                        uploadError = "Failed to save image in local storage",
                        uploadProgress = null
                    )
                }
                navigateToMainScreen()
            }
        }
    }

    private fun navigateToMainScreen(){
        viewModelScope.launch {
            _navigateEvent.emit(Unit)
        }
    }

    private suspend fun uploadImage(imageUri: Uri, filename: String) {

        val settings = repository.getCurrentSettings()

        repository.processAndUploadImage(settings, imageUri, filename)
            .catch { error ->
                _uiState.update { state ->
                    state.copy(
                        isUploading = false,
                        uploadError = error.message ?: "Unknown error"
                    )
                }
                navigateToMainScreen()
            }
            .collect { progress ->
                when (progress) {
                    is UploadProgress.Compressing -> {
                        _uiState.update { it.copy(uploadProgress = "Compressing image...") }
                    }

                    is UploadProgress.Compressed -> {
                        _uiState.update { it.copy(uploadProgress = "Image compressed:") }
                    }

                    is UploadProgress.RequestingUploadUrl -> {
                        _uiState.update { it.copy(uploadProgress = "Requesting upload URL...") }
                    }

                    is UploadProgress.UploadUrlReceived -> {
                        _uiState.update { state ->
                            state.copy(
                                uploadProgress = "Upload URL received",
                                currentSessionId = progress.data.sessionId
                            )
                        }
                        navigateToMainScreen()
                    }

                    is UploadProgress.Uploading -> {
                        _uiState.update { it.copy(uploadProgress = "Uploading to Azure...") }
                    }

                    is UploadProgress.UploadSuccess -> {
                        _uiState.update { it.copy(uploadProgress = "Upload successful, notifying backend...") }
                    }

                    is UploadProgress.NotifyingBackend -> {
                        _uiState.update { it.copy(uploadProgress = "Notifying backend...") }
                    }

                    is UploadProgress.Complete -> {
                        _uiState.update { state ->
                            state.copy(
                                isUploading = false,
                                uploadProgress = "Complete!",
                                uploadCompleteResponse = progress.response,
                                currentSessionId = progress.sessionId
                            )
                        }
                        _snackbarMessageEvent.emit(R.string.upload_success_snackbar)
                        navigateToMainScreen()
                    }

                    is UploadProgress.Error -> {
                        _uiState.update { state ->
                            state.copy(
                                isUploading = false,
                                uploadError = progress.message,
                                uploadProgress = null
                            )
                        }
                        navigateToMainScreen()
                    }

                    else -> {}
                }
            }

    }


    fun resetUploadState() {
        _uiState.update {
            it.copy(
                isUploading = false,
                uploadProgress = null,
                uploadError = null,
                uploadCompleteResponse = null,
                currentSessionId = null
            )
        }
    }

}

data class MainUiState(
    val settings: DemoSettings? = null,
    val isCheckingHealth: Boolean = false,
    val healthCheckResult: Any? = null,
    val isUploading: Boolean = false,
    val uploadProgress: String? = null,
    val uploadError: String? = null,
    val uploadCompleteResponse: CaptureCompleteResponse? = null,
    val currentSessionId: String? = null,
    val isLoadingStatus: Boolean = false,
    val sessionStatus: Any? = null,
    val selectedImageUri: Uri? = null,
    val selectedImageFilename: String? = null
)