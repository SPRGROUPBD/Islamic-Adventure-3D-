package com.example.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class GameRepository(private val db: AppDatabase) {
    private val playerDao = db.playerDao()
    private val missionDao = db.missionDao()
    private val contentDao = db.contentDao()
    private val prayerCacheDao = db.prayerCacheDao()

    val allProfiles: Flow<List<PlayerProfileEntity>> = playerDao.observeAllProfiles()
    val missions: Flow<List<MissionEntity>> = missionDao.observeMissions()
    val customContent: Flow<List<CustomIslamicContentEntity>> = contentDao.observeCustomContent()
    val reports: Flow<List<ContentReportEntity>> = contentDao.observeReports()

    fun observeProfile(playerId: String): Flow<PlayerProfileEntity?> =
        playerDao.observeProfile(playerId)

    fun observeProgress(playerId: String): Flow<List<MissionProgressEntity>> =
        missionDao.observeProgress(playerId)

    fun observeBadges(playerId: String): Flow<List<UnlockedBadgeEntity>> =
        missionDao.observeBadges(playerId)

    suspend fun ensureSeeded(playerName: String) {
        missionDao.insertAllIgnore(SeedIslamicCatalog.defaultMissions)
        val existing = playerDao.getProfileOnce("default_traveler")
        if (existing == null) {
            playerDao.upsertProfile(
                PlayerProfileEntity(
                    id = "default_traveler",
                    displayName = playerName.ifBlank { "Traveler" }
                )
            )
        }
    }

    suspend fun createOrSwitchPlayer(id: String, displayName: String) {
        val existing = playerDao.getProfileOnce(id)
        if (existing == null) {
            playerDao.upsertProfile(
                PlayerProfileEntity(
                    id = id,
                    displayName = displayName.ifBlank { "Traveler" }
                )
            )
        } else if (displayName.isNotBlank() && existing.displayName != displayName) {
            playerDao.upsertProfile(existing.copy(displayName = displayName))
        }
    }

    suspend fun recordMissionStep(
        playerId: String,
        missionId: String,
        newCount: Int
    ): MissionEntity? {
        val mission = missionDao.getMissionsOnce().firstOrNull { it.missionId == missionId }
            ?: return null
        val key = "${playerId}_$missionId"
        val prev = missionDao.getProgressOnce(key)
        val clamped = newCount.coerceIn(0, mission.targetCount)
        val nowCompleted = clamped >= mission.targetCount
        val alreadyCompleted = prev?.isCompleted == true

        missionDao.upsertProgress(
            MissionProgressEntity(
                progressKey = key,
                playerId = playerId,
                missionId = missionId,
                currentCount = clamped,
                isCompleted = alreadyCompleted || nowCompleted,
                completedAtMillis = if (alreadyCompleted) prev?.completedAtMillis else if (nowCompleted) System.currentTimeMillis() else null
            )
        )

        if (nowCompleted && !alreadyCompleted) {
            awardGameXpAndCoins(playerId, mission.rewardXp, mission.rewardCoins)
            unlockBadge(playerId, mission.badgeId)
            return mission
        }
        return null
    }

    suspend fun incrementWorldStats(
        playerId: String,
        geckosDelta: Int = 0,
        loreDelta: Int = 0,
        quizDelta: Int = 0
    ) {
        val profile = playerDao.getProfileOnce(playerId) ?: PlayerProfileEntity(id = playerId)
        playerDao.upsertProfile(
            profile.copy(
                geckosClearedTotal = profile.geckosClearedTotal + geckosDelta,
                lorePillarsDiscovered = profile.lorePillarsDiscovered + loreDelta,
                quizzesCompleted = profile.quizzesCompleted + quizDelta
            )
        )
    }

    suspend fun awardGameXpAndCoins(playerId: String, xpDelta: Int, coinsDelta: Int) {
        val profile = playerDao.getProfileOnce(playerId) ?: PlayerProfileEntity(id = playerId)
        val newXp = (profile.xp + xpDelta).coerceAtLeast(0)
        val newLevel = (newXp / 120) + 1
        playerDao.upsertProfile(
            profile.copy(
                xp = newXp,
                virtualCoins = (profile.virtualCoins + coinsDelta).coerceAtLeast(0),
                level = newLevel
            )
        )
    }

    suspend fun claimDailyLoginBonus(playerId: String): Boolean {
        val todayEpoch = LocalDate.now().toEpochDay()
        val profile = playerDao.getProfileOnce(playerId) ?: PlayerProfileEntity(id = playerId)
        if (profile.lastDailyClaimEpochDay >= todayEpoch) return false
        val nextStreak = if (profile.lastDailyClaimEpochDay == todayEpoch - 1) profile.dailyStreak + 1 else 1
        val newXp = profile.xp + 20
        playerDao.upsertProfile(
            profile.copy(
                xp = newXp,
                virtualCoins = profile.virtualCoins + 10,
                level = (newXp / 120) + 1,
                dailyStreak = nextStreak,
                lastDailyClaimEpochDay = todayEpoch
            )
        )
        return true
    }

    private suspend fun unlockBadge(playerId: String, badgeId: String) {
        val (en, bn) = when (badgeId) {
            "badge_tawakkul_seeker" -> "Tawakkul Seeker" to "তাওয়াক্কুল অন্বেষী"
            "badge_sharp_observer" -> "Sharp Observer" to "তীক্ষ্ণ পর্যবেক্ষক"
            "badge_mosque_traveler" -> "Mosque Traveler" to "মসজিদ পরিভ্রমণকারী"
            "badge_knowledge_keeper" -> "Knowledge Keeper" to "জ্ঞান সংরক্ষক"
            else -> "Desert Explorer" to "মরু অভিযাত্রী"
        }
        missionDao.insertBadge(
            UnlockedBadgeEntity(
                badgeKey = "${playerId}_$badgeId",
                playerId = playerId,
                badgeId = badgeId,
                titleEn = en,
                titleBn = bn
            )
        )
    }

    // Admin actions
    suspend fun saveMission(mission: MissionEntity) = missionDao.upsertMission(mission)
    suspend fun deleteMission(missionId: String) = missionDao.deleteMission(missionId)

    suspend fun addCustomContent(content: CustomIslamicContentEntity) =
        contentDao.insertCustomContent(content)

    suspend fun deleteCustomContent(id: Int) = contentDao.deleteCustomContent(id)

    suspend fun submitReport(reporter: String, topic: String, message: String) {
        contentDao.insertReport(
            ContentReportEntity(
                reporterName = reporter,
                topic = topic,
                message = message
            )
        )
    }

    suspend fun resolveReport(id: Int) = contentDao.updateReportStatus(id, "REVIEWED")

    suspend fun getCachedPrayer(key: String): CachedPrayerDayEntity? =
        prayerCacheDao.getCachedDay(key)

    suspend fun saveCachedPrayer(day: CachedPrayerDayEntity) =
        prayerCacheDao.cacheDay(day)
}
