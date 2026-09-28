package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.CachedWeatherDao
import com.example.data.local.dao.ImportantDateDao
import com.example.data.local.dao.NotificationDao
import com.example.data.local.dao.SavedLocationDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.dao.WeatherReportDao
import com.example.data.local.entity.CachedWeatherEntity
import com.example.data.local.entity.ImportantDateEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.SavedLocationEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.local.entity.WeatherReportEntity

@Database(
    entities = [
        UserProfileEntity::class,
        ImportantDateEntity::class,
        SavedLocationEntity::class,
        NotificationEntity::class,
        WeatherReportEntity::class,
        CachedWeatherEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MausamDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun importantDateDao(): ImportantDateDao
    abstract fun savedLocationDao(): SavedLocationDao
    abstract fun notificationDao(): NotificationDao
    abstract fun weatherReportDao(): WeatherReportDao
    abstract fun cachedWeatherDao(): CachedWeatherDao

    companion object {
        @Volatile
        private var INSTANCE: MausamDatabase? = null

        fun getDatabase(context: Context): MausamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MausamDatabase::class.java,
                    "mausam_weather_db"
                )
                    .fallbackToDestructiveMigration()
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
