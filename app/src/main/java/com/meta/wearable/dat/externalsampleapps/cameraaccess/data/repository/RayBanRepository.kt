// data/repository/RayBanRepository.kt (Updated version)
package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.repository

import android.net.Uri
import android.util.Log
import com.google.gson.Gson
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.api.ApiService
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.api.NetworkResult
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.RayBanDatabase
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.SessionEntity
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.UploadEventEntity
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore.DemoSettings
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.datastore.SettingsDataStore
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.*
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.CaptureCompleteResponse
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.HealthResponse
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.SessionDetail
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.SessionStatusResponse
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.UploadUrlRequest
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.UploadUrlResponse
import com.meta.wearable.dat.externalsampleapps.cameraaccess.utils.ImageCompressor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RayBanRepository @Inject constructor(
    private val apiService: ApiService,
    private val settingsDataStore: SettingsDataStore,
    private val imageCompressor: ImageCompressor,
    private val database: RayBanDatabase
) {

    companion object {
        private const val TAG = "RayBanRepository"
    }

    private val sessionDao = database.sessionDao()
    private val uploadEventDao = database.uploadEventDao()
    private val gson = Gson()

    // Settings flows
    val demoSettingsFlow: Flow<DemoSettings> = settingsDataStore.demoSettingsFlow

    // Session flows for UI
    fun getAllSessions(): Flow<List<SessionEntity>> = sessionDao.getAllSessions()

    fun getSessionById(sessionId: String): Flow<SessionEntity?> = sessionDao.observeSessionById(sessionId)

    fun getEventsForSession(sessionId: String): Flow<List<UploadEventEntity>> =
        uploadEventDao.getEventsForSession(sessionId)

    suspend fun getCurrentSettings(): DemoSettings = settingsDataStore.demoSettingsFlow.first()

    suspend fun saveSettings(settings: DemoSettings) {
        settingsDataStore.saveAllSettings(settings)
    }

    suspend fun resetSettings() {
        settingsDataStore.resetToDefaults()
    }

    suspend fun checkHealth(): NetworkResult<HealthResponse> {
        return try {
            val response = apiService.healthCheck()
            NetworkResult.Success(response)
        } catch (e: Exception) {
            Log.e(TAG, "Health check failed", e)
            NetworkResult.Exception(e)
        }
    }

    suspend fun requestUploadUrl(
        settings: DemoSettings,
        filename: String,
        contentType: String
    ): NetworkResult<UploadUrlResponse> {
        return try {
            val request = UploadUrlRequest(
                source = settings.sourceLabel,
                filename = filename,
                contentType = contentType,
                demoLabel = settings.demoLabel
            )

            val response = apiService.getUploadUrl(request)

            // Create initial session in database
            createInitialSession(
                sessionId = response.sessionId,
                source = settings.sourceLabel,
                demoLabel = settings.demoLabel,
                blobUrl = response.blobUrl,
                devicePlatform = "android"
            )

            NetworkResult.Success(response)
        } catch (e: Exception) {
            Log.e(TAG, "Upload URL request failed", e)
            NetworkResult.Exception(e)
        }
    }

    private suspend fun createInitialSession(
        sessionId: String,
        source: String,
        demoLabel: String?,
        blobUrl: String,
        devicePlatform: String
    ) {
        val session = SessionEntity(
            sessionId = sessionId,
            status = "created",
            originalImageBlobUrl = blobUrl,
            source = source,
            demoLabel = demoLabel,
            devicePlatform = devicePlatform,
            capturedAt = getCurrentTimestamp()
        )
        sessionDao.insertSession(session)

        addUploadEvent(
            sessionId = sessionId,
            eventType = "SESSION_CREATED",
            message = "Session created successfully"
        )
    }

    suspend fun uploadImageToBlob(
        uploadUrl: String,
        contentType: String,
        imageBytes: ByteArray,
        sessionId: String
    ): NetworkResult<Boolean> {
        return try {
            addUploadEvent(sessionId, "UPLOAD_STARTED", "Starting upload to Azure Blob")

            updateSessionStatus(sessionId, "uploading")

            val requestBody = imageBytes.toRequestBody(contentType.toMediaType())
            val response = apiService.uploadToBlob(
                url = uploadUrl,
                contentType = contentType,
                blobType = "BlockBlob",
                imageBytes = requestBody
            )

            if (response.isSuccessful && response.code() == 201) {
                addUploadEvent(sessionId, "UPLOAD_COMPLETED", "Image uploaded successfully to Azure")
                updateSessionStatus(sessionId, "uploaded")
                NetworkResult.Success(true)
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "Upload failed: $errorBody")
                addUploadEvent(sessionId, "UPLOAD_FAILED", "Upload failed with code: ${response.code()}")
                updateSessionStatus(sessionId, "failed", errorBody ?: "Upload failed")
                NetworkResult.Error(
                    message = "Upload failed with code: ${response.code()}",
                    errorCode = "upload_failed"
                )
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network error during upload", e)
            addUploadEvent(sessionId, "UPLOAD_FAILED", "Network error: ${e.message}")
            updateSessionStatus(sessionId, "failed", e.message)
            NetworkResult.Exception(e)
        } catch (e: Exception) {
            Log.e(TAG, "Upload failed", e)
            addUploadEvent(sessionId, "UPLOAD_FAILED", "Upload failed: ${e.message}")
            updateSessionStatus(sessionId, "failed", e.message)
            NetworkResult.Exception(e)
        }
    }

    suspend fun notifyCaptureComplete(
        settings: DemoSettings,
        sessionId: String,
        blobUrl: String,
        capturedAt: String? = null
    ): NetworkResult<CaptureCompleteResponse> {
        return try {
            addUploadEvent(sessionId, "NOTIFYING_BACKEND", "Notifying backend of completed upload")
            updateSessionStatus(sessionId, "processing")

            val request = CaptureCompleteRequest(
                sessionId = sessionId,
                source = settings.sourceLabel,
                imageBlobUrl = blobUrl,
                capturedAt = capturedAt ?: getCurrentTimestamp(),
                devicePlatform = "android"
            )

            val response = apiService.captureComplete(request)

            if (response.ok) {
                addUploadEvent(sessionId, "BACKEND_NOTIFIED", "Backend notification successful")
                updateSessionWithResponse(sessionId, response)
            }

            NetworkResult.Success(response)
        } catch (e: Exception) {
            Log.e(TAG, "Capture complete notification failed", e)
            addUploadEvent(sessionId, "BACKEND_NOTIFY_FAILED", "Failed to notify backend: ${e.message}")
            NetworkResult.Exception(e)
        }
    }

    suspend fun getSessionStatus(sessionId: String): NetworkResult<SessionStatusResponse> {
        return try {
            val response = apiService.getSessionStatus(sessionId)

            // Update local database with latest status
            response.session?.let { sessionDetail ->
                updateSessionFromDetail(sessionId, sessionDetail)
            }

            NetworkResult.Success(response)
        } catch (e: Exception) {
            Log.e(TAG, "Get session status failed", e)
            NetworkResult.Exception(e)
        }
    }

    private suspend fun updateSessionWithResponse(sessionId: String, response: CaptureCompleteResponse) {
        val existingSession = sessionDao.getSessionById(sessionId)
        if (existingSession != null) {
            val updatedSession = existingSession.copy(
                status = response.status,
                previewUrl = response.previewUrl,
                updatedAt = System.currentTimeMillis()
            )
            sessionDao.updateSession(updatedSession)

            addUploadEvent(sessionId, "STATUS_UPDATED", "Session status: ${response.status}")
        }
    }

    private suspend fun updateSessionFromDetail(sessionId: String, detail: SessionDetail) {
        val existingSession = sessionDao.getSessionById(sessionId)
        if (existingSession != null) {
            val updatedSession = existingSession.copy(
                status = detail.status,
                updatedAt = System.currentTimeMillis(),
                processingError = detail.processingError,
                draftTitle = detail.draft?.title,
                generatedImageUrls = detail.draft?.generatedImages?.let { gson.toJson(it) }
            )
            sessionDao.updateSession(updatedSession)
        }
    }

    private suspend fun updateSessionStatus(sessionId: String, status: String, error: String? = null) {
        val existingSession = sessionDao.getSessionById(sessionId)
        if (existingSession != null) {
            val updatedSession = existingSession.copy(
                status = status,
                updatedAt = System.currentTimeMillis(),
                processingError = error ?: existingSession.processingError
            )
            sessionDao.updateSession(updatedSession)
        }
    }

    private suspend fun addUploadEvent(sessionId: String, eventType: String, message: String? = null) {
        val event = UploadEventEntity(
            sessionId = sessionId,
            eventType = eventType,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        uploadEventDao.insertEvent(event)
    }

    suspend fun processAndUploadImage(
        settings: DemoSettings,
        imageUri: Uri,
        originalFilename: String
    ): Flow<UploadProgress> = flow {
        try {
            // Step 1: Compress image
            emit(UploadProgress.Compressing)
            val compressedImage = imageCompressor.compressImage(imageUri, quality = settings.imageQuality)
            if (compressedImage == null) {
                emit(UploadProgress.Error("Failed to compress image"))
                return@flow
            }

            // Step 2: Request upload URL
            emit(UploadProgress.RequestingUploadUrl)

            val filename = generateFilename(originalFilename)
            val uploadUrlResult = requestUploadUrl(settings, filename, compressedImage.contentType)

            when (uploadUrlResult) {
                is NetworkResult.Success -> {
                    val uploadData = uploadUrlResult.data!!
                    // Step 3: Upload to Azure
                    emit(UploadProgress.Uploading)

                    val uploadResult = uploadImageToBlob(
                        uploadUrl = uploadData.uploadUrl,
                        contentType = compressedImage.contentType,
                        imageBytes = compressedImage.bytes,
                        sessionId = uploadData.sessionId
                    )

                    when (uploadResult) {
                        is NetworkResult.Success -> {
                            emit(UploadProgress.UploadSuccess)
                            delay(200)
                            // Step 4: Notify backend
                            emit(UploadProgress.NotifyingBackend)

                            val completeResult = notifyCaptureComplete(
                                settings = settings,
                                sessionId = uploadData.sessionId,
                                blobUrl = uploadData.blobUrl
                            )

                            when (completeResult) {
                                is NetworkResult.Success -> {
                                    emit(UploadProgress.Complete(
                                        sessionId = uploadData.sessionId,
                                        response = completeResult.data!!
                                    ))
                                }
                                is NetworkResult.Error -> {
                                    emit(UploadProgress.Error("Backend notification failed: ${completeResult.message}"))
                                }
                                is NetworkResult.Exception -> {
                                    emit(UploadProgress.Error("Backend notification failed: ${completeResult.throwable.message}"))
                                }
                                else -> {}
                            }
                        }
                        is NetworkResult.Error -> {
                            emit(UploadProgress.Error("Upload failed: ${uploadResult.message}"))
                        }
                        is NetworkResult.Exception -> {
                            emit(UploadProgress.Error("Upload failed: ${uploadResult.throwable.message}"))
                        }
                        else -> {}
                    }
                }
                is NetworkResult.Error -> {
                    emit(UploadProgress.Error("Upload URL request failed: ${uploadUrlResult.message}"))
                }
                is NetworkResult.Exception -> {
                    emit(UploadProgress.Error("Upload URL request failed: ${uploadUrlResult.throwable.message}"))
                }
                else -> {}
            }
        } catch (e: Exception) {
            emit(UploadProgress.Error("Unexpected error: ${e.message}"))
        }
    }

    suspend fun deleteSession(sessionId: String) {
        sessionDao.deleteSession(sessionId)
        uploadEventDao.deleteEventsForSession(sessionId)
    }

    suspend fun deleteAllSessions() {
        sessionDao.deleteAllSessions()
    }

    fun getSessionsByStatus(status: String): Flow<List<SessionEntity>> =
        sessionDao.getSessionsByStatus(status)

    suspend fun getSessionCountByStatus(status: String): Int =
        sessionDao.getCountByStatus(status)

    private fun generateFilename(originalFilename: String): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val extension = originalFilename.substringAfterLast('.', "jpg")
        return "rayban_capture_${timestamp}.$extension"
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).format(Date())
    }
}