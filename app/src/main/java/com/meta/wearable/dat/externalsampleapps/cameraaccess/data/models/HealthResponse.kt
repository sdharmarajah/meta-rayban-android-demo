package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models

// models/HealthResponse.kt

import com.google.gson.annotations.SerializedName

data class HealthResponse(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("timestamp")
    val timestamp: String? = null
)

data class ErrorResponse(
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("error")
    val error: ErrorDetail? = null
)

data class ErrorDetail(
    @SerializedName("code")
    val code: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("details")
    val details: List<ErrorDetailItem>? = null
)

data class ErrorDetailItem(
    @SerializedName("path")
    val path: String,
    @SerializedName("message")
    val message: String
)