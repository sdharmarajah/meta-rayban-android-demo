package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey
    val sessionId: String,
    val status: String, // created, uploaded, processing, ready, publishing, published, failed
    val originalImageBlobUrl: String,
    val previewUrl: String? = null,
    val source: String,
    val demoLabel: String? = null,
    val devicePlatform: String,
    val capturedAt: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val processingError: String? = null,
    val draftTitle: String? = null,
    val generatedImageUrls: String? = null, // Store as JSON string
    val shopifyProductId: String? = null,
    val shopifyProductUrl: String? = null,
    val isPublished: Boolean = false,
    val publishedAt: Long? = null
)