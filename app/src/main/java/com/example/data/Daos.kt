package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM player_profiles ORDER BY createdAtMillis ASC")
    fun observeAllProfiles(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT * FROM player_profiles WHERE id = :id LIMIT 1")
    fun observeProfile(id: String): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileOnce(id: String): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}

@Dao
interface MissionDao {
    @Query("SELECT * FROM mission_definitions ORDER BY sortOrder ASC")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM mission_definitions ORDER BY sortOrder ASC")
    suspend fun getMissionsOnce(): List<MissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: MissionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(missions: List<MissionEntity>)

    @Query("DELETE FROM mission_definitions WHERE missionId = :missionId")
    suspend fun deleteMission(missionId: String)

    @Query("SELECT * FROM mission_progress WHERE playerId = :playerId")
    fun observeProgress(playerId: String): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE progressKey = :key LIMIT 1")
    suspend fun getProgressOnce(key: String): MissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: MissionProgressEntity)

    @Query("SELECT * FROM unlocked_badges WHERE playerId = :playerId ORDER BY unlockedAtMillis DESC")
    fun observeBadges(playerId: String): Flow<List<UnlockedBadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: UnlockedBadgeEntity)
}

@Dao
interface ContentDao {
    @Query("SELECT * FROM custom_islamic_content ORDER BY createdAtMillis DESC")
    fun observeCustomContent(): Flow<List<CustomIslamicContentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomContent(content: CustomIslamicContentEntity)

    @Query("DELETE FROM custom_islamic_content WHERE id = :id")
    suspend fun deleteCustomContent(id: Int)

    @Query("SELECT * FROM content_reports ORDER BY createdAtMillis DESC")
    fun observeReports(): Flow<List<ContentReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ContentReportEntity)

    @Query("UPDATE content_reports SET status = :status WHERE id = :id")
    suspend fun updateReportStatus(id: Int, status: String)
}

@Dao
interface PrayerCacheDao {
    @Query("SELECT * FROM cached_prayer_schedule WHERE cacheKey = :key LIMIT 1")
    suspend fun getCachedDay(key: String): CachedPrayerDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheDay(day: CachedPrayerDayEntity)
}
