package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.api

// api/ApiService.kt

import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.models.*
import retrofit2.http.*
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Url

interface ApiService {

    @GET("/api/health")
    suspend fun healthCheck(): HealthResponse

    @POST("/api/mobile/upload-url")
    suspend fun getUploadUrl(
        @Body request: UploadUrlRequest
    ): UploadUrlResponse

    @POST("/api/mobile/capture-complete")
    suspend fun captureComplete(
        @Body request: CaptureCompleteRequest
    ): CaptureCompleteResponse

    @GET("/api/demo/session/{sessionId}/status")
    suspend fun getSessionStatus(
        @Path("sessionId") sessionId: String
    ): SessionStatusResponse

    // Direct upload to Azure Blob
    @PUT
    suspend fun uploadToBlob(
        @Url url: String,
        @Header("Content-Type") contentType: String,
        @Header("x-ms-blob-type") blobType: String = "BlockBlob",
        @Header("X-Skip-Dynamic-BaseUrl") useDynamic: Boolean = true,
        @Body imageBytes: okhttp3.RequestBody
    ): retrofit2.Response<ResponseBody>
}