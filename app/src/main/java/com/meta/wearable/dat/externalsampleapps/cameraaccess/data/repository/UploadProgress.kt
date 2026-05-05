// data/repository/UploadProgress.kt
package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.repository

import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.CaptureCompleteResponse
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.UploadUrlResponse

/**
 * Sealed class representing all possible states during the image upload and processing flow.
 * Simplified version for basic upload flow.
 */
sealed class UploadProgress {

    // ========== Initial States ==========

    /**
     * Starting the upload process
     */
    object Starting : UploadProgress()

    /**
     * Currently compressing the image
     */
    object Compressing : UploadProgress()

    /**
     * Image compression completed
     */
    object Compressed : UploadProgress()

    // ========== Upload URL Request States ==========

    /**
     * Requesting upload URL from backend
     */
    object RequestingUploadUrl : UploadProgress()

    /**
     * Successfully received upload URL from backend
     */
    data class UploadUrlReceived(
        val data: UploadUrlResponse
    ) : UploadProgress() {
        val sessionId: String get() = data.sessionId
    }

    /**
     * Failed to get upload URL
     */
    data class UploadUrlFailed(
        val message: String
    ) : UploadProgress()

    // ========== Image Upload States ==========

    /**
     * Currently uploading image to Azure Blob Storage
     */
    object Uploading : UploadProgress()

    /**
     * Image upload completed successfully
     */
    object UploadSuccess : UploadProgress()

    /**
     * Image upload failed
     */
    data class UploadFailed(
        val message: String
    ) : UploadProgress()

    // ========== Backend Notification States ==========

    /**
     * Notifying backend that upload is complete
     */
    object NotifyingBackend : UploadProgress()

    /**
     * Failed to notify backend
     */
    data class BackendNotifyFailed(
        val message: String
    ) : UploadProgress()

    // ========== Final States ==========

    /**
     * Complete flow finished successfully
     */
    data class Complete(
        val sessionId: String,
        val response: CaptureCompleteResponse
    ) : UploadProgress()

    /**
     * Generic error state for unexpected failures
     */
    data class Error(
        val message: String
    ) : UploadProgress()

    /**
     * Cancelled by user
     */
    object Cancelled : UploadProgress()

    // ========== Helper Properties ==========

    /**
     * Check if the current state is a terminal state
     */
    val isTerminal: Boolean
        get() = this is Complete || this is Error || this is UploadFailed || this is Cancelled

    /**
     * Check if the current state represents success
     */
    val isSuccess: Boolean
        get() = this is Complete || this is UploadSuccess

    /**
     * Check if the current state represents failure
     */
    val isFailure: Boolean
        get() = this is Error || this is UploadFailed || this is UploadUrlFailed || this is BackendNotifyFailed

    /**
     * Get user-friendly message for the current state
     */
    val userMessage: String
        get() = when (this) {
            is Starting -> "Starting upload process..."
            is Compressing -> "Preparing image..."
            is Compressed -> "Image ready"
            is RequestingUploadUrl -> "Connecting to server..."
            is UploadUrlReceived -> "Upload ready"
            is UploadUrlFailed -> "Failed: $message"
            is Uploading -> "Uploading image..."
            is UploadSuccess -> "Image uploaded!"
            is UploadFailed -> "Upload failed: $message"
            is NotifyingBackend -> "Processing image..."
            is BackendNotifyFailed -> "Failed to notify server: $message"
            is Complete -> "✓ Complete! Session: ${sessionId.take(8)}"
            is Error -> "Error: $message"
            is Cancelled -> "Upload cancelled"
        }

    /**
     * Get icon emoji for UI display
     */
    val iconEmoji: String
        get() = when (this) {
            is Starting -> "🚀"
            is Compressing -> "🗜️"
            is Compressed -> "✅"
            is RequestingUploadUrl -> "🔗"
            is UploadUrlReceived -> "📡"
            is UploadUrlFailed -> "❌"
            is Uploading -> "⬆️"
            is UploadSuccess -> "✅"
            is UploadFailed -> "❌"
            is NotifyingBackend -> "📤"
            is BackendNotifyFailed -> "❌"
            is Complete -> "🎉"
            is Error -> "💥"
            is Cancelled -> "⏹️"
        }
}

/**
 * Check if retry is possible from current state
 */
fun UploadProgress.canRetry(): Boolean {
    return when (this) {
        is UploadProgress.Error -> true
        is UploadProgress.UploadFailed -> true
        is UploadProgress.UploadUrlFailed -> true
        is UploadProgress.BackendNotifyFailed -> true
        else -> false
    }
}

/**
 * Get suggested action for current state
 */
fun UploadProgress.suggestedAction(): String? {
    return when {
        canRetry() -> "Tap to retry"
        this is UploadProgress.Complete -> "View session details"
        else -> null
    }
}