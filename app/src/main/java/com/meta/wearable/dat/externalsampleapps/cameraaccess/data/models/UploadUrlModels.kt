package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models

import com.google.gson.annotations.SerializedName

data class UploadUrlRequest(
    @SerializedName("source")
    val source: String = "meta_rayban_wayfarer",
    @SerializedName("filename")
    val filename: String,
    @SerializedName("contentType")
    val contentType: String,
    @SerializedName("demoLabel")
    val demoLabel: String? = null
)

data class UploadUrlResponse(
    @SerializedName("sessionId")
    val sessionId: String,
    @SerializedName("uploadUrl")
    val uploadUrl: String,
    @SerializedName("blobUrl")
    val blobUrl: String,
    @SerializedName("expiresInSeconds")
    val expiresInSeconds: Int,
    @SerializedName("expiresAt")
    val expiresAt: String? = null
)