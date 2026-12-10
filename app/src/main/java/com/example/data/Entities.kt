package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey val id: String = "default_traveler",
    val displayName: String = "Traveler",
    val xp: Int = 0,
    val virtualCoins: Int = 25,
    val level: Int = 1,
    val dailyStreak: Int = 1,
    val lastDailyClaimEpochDay: Long = 0L,
    val geckosClearedTotal: Int = 0,
    val lorePillarsDiscovered: Int = 0,
    val quizzesCompleted: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_definitions")
data class MissionEntity(
    @PrimaryKey val missionId: String,
    val titleEn: String,
    val titleBn: String,
    val summaryEn: String,
    val summaryBn: String,
    val category: String, // HISTORICAL, GECKO, MOSQUE, QUIZ
    val targetCount: Int,
    val rewardXp: Int,
    val rewardCoins: Int,
    val badgeId: String,
    val referenceText: String,
    val isEnabled: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val progressKey: String, // "${playerId}_${missionId}"
    val playerId: String,
    val missionId: String,
    val currentCount: Int = 0,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null
)

@Entity(tableName = "unlocked_badges")
data class UnlockedBadgeEntity(
    @PrimaryKey val badgeKey: String, // "${playerId}_${badgeId}"
    val playerId: String,
    val badgeId: String,
    val titleEn: String,
    val titleBn: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_islamic_content")
data class CustomIslamicContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contentType: String, // QURAN or HADITH
    val titleEn: String,
    val titleBn: String,
    val arabicText: String,
    val englishText: String,
    val bengaliText: String,
    val reference: String,
    val authenticityOrSurah: String,
    val sourceUrl: String,
    val isReviewed: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "content_reports")
data class ContentReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reporterName: String,
    val topic: String,
    val message: String,
    val status: String = "OPEN",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_prayer_schedule")
data class CachedPrayerDayEntity(
    @PrimaryKey val cacheKey: String, // "${dateIso}_${cityId}_${methodIndex}_${asrHanafi}"
    val dateIso: String,
    val locationLabel: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val qiblaDegrees: Double,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
