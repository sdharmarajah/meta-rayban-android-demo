package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models

// models/CaptureCompleteModels.kt

import com.google.gson.annotations.SerializedName

data class CaptureCompleteRequest(
    @SerializedName("sessionId")
    val sessionId: String,
    @SerializedName("source")
    val source: String = "meta_rayban_wayfarer",
    @SerializedName("imageBlobUrl")
    val imageBlobUrl: String,
    @SerializedName("capturedAt")
    val capturedAt: String? = null,
    @SerializedName("devicePlatform")
    val devicePlatform: String = "android"
)

data class CaptureCompleteResponse(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("sessionId")
    val sessionId: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("previewUrl")
    val previewUrl: String? = null,
    @SerializedName("session")
    val session: SessionDetail? = null
)

data class SessionDetail(
    @SerializedName("id")
    val id: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("originalImageBlobUrl")
    val originalImageBlobUrl: String,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("updatedAt")
    val updatedAt: String,
    @SerializedName("draft")
    val draft: DraftInfo? = null,
    @SerializedName("processingError")
    val processingError: String? = null
)

data class DraftInfo(
    @SerializedName("title")
    val title: String,
    @SerializedName("generatedImages")
    val generatedImages: List<String> = emptyList()
)

data class SessionStatusResponse(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("session")
    val session: SessionDetail
)