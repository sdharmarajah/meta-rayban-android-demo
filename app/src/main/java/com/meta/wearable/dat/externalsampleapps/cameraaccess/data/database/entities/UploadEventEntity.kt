package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities

// data/database/entities/UploadEventEntity.kt

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "upload_events")
data class UploadEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: String,
    val eventType: String, // UPLOAD_STARTED, UPLOAD_COMPLETED, PROCESSING_STARTED, PROCESSING_COMPLETED, PUBLISHED, FAILED
    val message: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)