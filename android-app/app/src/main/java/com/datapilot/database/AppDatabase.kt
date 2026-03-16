package com.datapilot.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.datapilot.database.dao.NotificationDao
import com.datapilot.database.entities.NotificationEntity

@Database(entities = [NotificationEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun notificationDao(): NotificationDao
    
    // Future DAOs
    // abstract fun smsDao(): SmsDao
    // abstract fun fileLogsDao(): FileLogsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "datapilot_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
