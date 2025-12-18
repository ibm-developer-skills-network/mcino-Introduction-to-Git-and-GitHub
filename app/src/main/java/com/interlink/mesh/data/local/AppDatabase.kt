package com.interlink.mesh.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.interlink.mesh.data.local.dao.MessageDao
import com.interlink.mesh.data.local.entity.MessageEntity
import com.interlink.mesh.data.model.MessageStatus

// 1. Converters to handle Enums (Room needs help saving Enums to text)
class Converters {
    @TypeConverter
    fun fromStatus(status: MessageStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStatus(value: String): MessageStatus {
        return MessageStatus.valueOf(value)
    }
}

// 2. The Database Definition
@Database(
    entities = [MessageEntity::class], // List all your tables here
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class) // Attach the converter
abstract class AppDatabase : RoomDatabase() {

    // Expose the DAO
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // Singleton pattern: if instance exists, return it; otherwise create it
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mesh_communication_db"
                )
                // HACKATHON SAFETY: If you change the DB schema, this wipes old data instead of crashing
                .fallbackToDestructiveMigration() 
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}