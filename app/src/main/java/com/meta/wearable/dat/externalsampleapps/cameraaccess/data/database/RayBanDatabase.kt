package com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database

// data/database/RayBanDatabase.kt
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.SessionEntity
import com.meta.wearable.dat.externalsampleapps.cameraaccess.data.database.entities.UploadEventEntity

@Database(
    entities = [SessionEntity::class, UploadEventEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class RayBanDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao

    abstract fun uploadEventDao(): UploadEventDao

    companion object {
        @Volatile
        private var INSTANCE: RayBanDatabase? = null

        fun getDatabase(context: Context): RayBanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RayBanDatabase::class.java,
                    "rayban_demo_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}