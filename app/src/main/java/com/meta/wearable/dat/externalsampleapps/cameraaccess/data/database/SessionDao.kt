package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database

// data/database/SessionDao.kt

import androidx.room.*
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Query("SELECT * FROM sessions ORDER BY createdAt DESC")
    fun getAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE sessionId = :sessionId")
    suspend fun getSessionById(sessionId: String): SessionEntity?

    @Query("SELECT * FROM sessions WHERE sessionId = :sessionId")
    fun observeSessionById(sessionId: String): Flow<SessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity)

    @Update
    suspend fun updateSession(session: SessionEntity)

    @Query("DELETE FROM sessions WHERE sessionId = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM sessions")
    suspend fun deleteAllSessions()

    @Query("SELECT * FROM sessions WHERE status = :status ORDER BY createdAt DESC")
    fun getSessionsByStatus(status: String): Flow<List<SessionEntity>>

    @Query("SELECT COUNT(*) FROM sessions WHERE status = :status")
    suspend fun getCountByStatus(status: String): Int
}