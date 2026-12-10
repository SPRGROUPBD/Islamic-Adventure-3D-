package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        MissionEntity::class,
        MissionProgressEntity::class,
        UnlockedBadgeEntity::class,
        CustomIslamicContentEntity::class,
        ContentReportEntity::class,
        CachedPrayerDayEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun missionDao(): MissionDao
    abstract fun contentDao(): ContentDao
    abstract fun prayerCacheDao(): PrayerCacheDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "islamic_adventure_3d.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
