package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database


import androidx.room.*
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.UploadEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UploadEventDao {

    @Query("SELECT * FROM upload_events WHERE sessionId = :sessionId ORDER BY timestamp DESC")
    fun getEventsForSession(sessionId: String): Flow<List<UploadEventEntity>>

    @Query("SELECT * FROM upload_events ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEvents(limit: Int = 50): Flow<List<UploadEventEntity>>

    @Insert
    suspend fun insertEvent(event: UploadEventEntity)

    @Query("DELETE FROM upload_events WHERE sessionId = :sessionId")
    suspend fun deleteEventsForSession(sessionId: String)

    @Query("DELETE FROM upload_events WHERE timestamp < :cutoffTime")
    suspend fun deleteOldEvents(cutoffTime: Long)
}