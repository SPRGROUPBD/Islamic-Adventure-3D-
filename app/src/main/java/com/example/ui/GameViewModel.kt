package com.example.ui

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameAudioManager
import com.example.core.AppLanguage
import com.example.core.GamePreferences
import com.example.core.GraphicsProfile
import com.example.core.SettingsDataStore
import com.example.core.tr
import com.example.data.AppDatabase
import com.example.data.CachedPrayerDayEntity
import com.example.data.ContentReportEntity
import com.example.data.CustomIslamicContentEntity
import com.example.data.GameRepository
import com.example.data.MissionEntity
import com.example.data.MissionProgressEntity
import com.example.data.PlayerProfileEntity
import com.example.data.SeedIslamicCatalog
import com.example.data.UnlockedBadgeEntity
import com.example.prayer.DailyPrayerTimes
import com.example.prayer.PrayerCalculator
import com.example.prayer.PrayerNotificationScheduler
import com.example.prayer.QiblaSensorManager
import com.example.world3d.DesertWorldController
import com.example.world3d.WorldEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = GameRepository(db)
    private val prefsStore = SettingsDataStore(application)
    val audioManager = GameAudioManager(application)
    val qiblaSensor = QiblaSensorManager(application)
    val worldController = DesertWorldController()

    val prefs: StateFlow<GamePreferences> = prefsStore.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GamePreferences())

    private val _activePlayerId = MutableStateFlow("default_traveler")
    val activePlayerId: StateFlow<String> = _activePlayerId.asStateFlow()

    val activeProfile: StateFlow<PlayerProfileEntity> = _activePlayerId
        .flatMapLatest { id -> repository.observeProfile(id) }
        .map { it ?: PlayerProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())

    val allProfiles: StateFlow<List<PlayerProfileEntity>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val missions: StateFlow<List<MissionEntity>> = repository.missions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedIslamicCatalog.defaultMissions)

    val missionProgress: StateFlow<List<MissionProgressEntity>> = _activePlayerId
        .flatMapLatest { id -> repository.observeProgress(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val badges: StateFlow<List<UnlockedBadgeEntity>> = _activePlayerId
        .flatMapLatest { id -> repository.observeBadges(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customContent: StateFlow<List<CustomIslamicContentEntity>> = repository.customContent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ContentReportEntity>> = repository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prayerTimes: StateFlow<DailyPrayerTimes> = prefs.map { p ->
        val city = SeedIslamicCatalog.cities.firstOrNull { it.id == p.selectedCityId }
        val lat = if (p.useGpsLocation) p.customLat else (city?.latitude ?: p.customLat)
        val lon = if (p.useGpsLocation) p.customLon else (city?.longitude ?: p.customLon)
        val tz = if (p.useGpsLocation) ZoneId.systemDefault().id else (city?.timeZoneId ?: "Asia/Dhaka")
        val calc = PrayerCalculator.calculate(
            date = LocalDate.now(),
            latitude = lat,
            longitude = lon,
            timeZoneId = tz,
            methodIndex = p.prayerMethodIndex,
            asrHanafi = p.asrHanafi,
            fajrOffsetMin = p.fajrOffsetMin,
            dhuhrOffsetMin = p.dhuhrOffsetMin,
            asrOffsetMin = p.asrOffsetMin,
            maghribOffsetMin = p.maghribOffsetMin,
            ishaOffsetMin = p.ishaOffsetMin
        )
        cachePrayerSchedule(p, calc)
        calc
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrayerCalculator.calculate(LocalDate.now(), 23.8103, 90.4125, "Asia/Dhaka", 0, true)
    )

    private val _activeIbrahimPillarId = MutableStateFlow<Int?>(null)
    val activeIbrahimPillarId: StateFlow<Int?> = _activeIbrahimPillarId.asStateFlow()

    private val _showGeckoHadithModal = MutableStateFlow(false)
    val showGeckoHadithModal: StateFlow<Boolean> = _showGeckoHadithModal.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            val initialPrefs = prefsStore.preferences.first()
            repository.ensureSeeded(initialPrefs.activePlayerName)
            audioManager.updateVolumes(
                initialPrefs.masterVolume,
                initialPrefs.musicVolume,
                initialPrefs.sfxVolume,
                initialPrefs.quranVolume,
                initialPrefs.adhanVolume
            )
            worldController.setGraphicsProfile(initialPrefs.graphicsProfile)
        }

        viewModelScope.launch {
            prefs.collect { p ->
                audioManager.updateVolumes(
                    p.masterVolume,
                    p.musicVolume,
                    p.sfxVolume,
                    p.quranVolume,
                    p.adhanVolume
                )
                worldController.setGraphicsProfile(p.graphicsProfile)
            }
        }

        worldController.setEventListener { event ->
            handleWorldEvent(event)
        }
    }

    private fun handleWorldEvent(event: WorldEvent) {
        val pid = _activePlayerId.value
        val lang = prefs.value.language
        when (event) {
            is WorldEvent.FootstepTick -> audioManager.playFootstep()
            is WorldEvent.PillarInteracted -> {
                audioManager.playUiTap()
                _activeIbrahimPillarId.value = event.pillarId
                val discoveredCount = worldController.hudState.value.discoveredPillars.size
                viewModelScope.launch {
                    repository.incrementWorldStats(pid, loreDelta = 1)
                    val completed = repository.recordMissionStep(pid, "mission_ibrahim_trail", discoveredCount)
                    if (completed != null) {
                        audioManager.playMissionFanfare()
                        _statusBanner.value = tr(
                            lang,
                            "Mission Completed: ${completed.titleEn} (+${completed.rewardXp} XP)",
                            "মিশন সম্পন্ন: ${completed.titleBn} (+${completed.rewardXp} XP)"
                        )
                    }
                }
            }
            is WorldEvent.GeckoSealed -> {
                audioManager.playUiTap()
                viewModelScope.launch {
                    repository.incrementWorldStats(pid, geckosDelta = 1)
                    val completed = repository.recordMissionStep(pid, "mission_gecko_challenge", event.clearedCount)
                    if (completed != null) {
                        audioManager.playMissionFanfare()
                        _showGeckoHadithModal.value = true
                        _statusBanner.value = tr(
                            lang,
                            "Challenge Complete! (+${completed.rewardXp} XP, +${completed.rewardCoins} Coins)",
                            "চ্যালেঞ্জ সম্পন্ন! (+${completed.rewardXp} XP, +${completed.rewardCoins} কয়েন)"
                        )
                    } else if (event.clearedCount == 1) {
                        _showGeckoHadithModal.value = true
                    }
                }
            }
            is WorldEvent.MosqueVisited -> {
                audioManager.playUiTap()
                updateMosqueOasisProgress()
                _statusBanner.value = tr(
                    lang,
                    "Visited Village Mosque — Salah Guide & Qibla Ready!",
                    "মসজিদ পরিদর্শন সম্পন্ন — সালাহ গাইড ও কিবলা প্রস্তুত!"
                )
            }
            is WorldEvent.OasisVisited -> {
                audioManager.playUiTap()
                updateMosqueOasisProgress()
                _statusBanner.value = tr(
                    lang,
                    "Visited Desert Oasis — Wudu Fountain Discovered!",
                    "মরূদ্যান ফোয়ারা আবিষ্কৃত হয়েছে!"
                )
            }
        }
    }

    private fun updateMosqueOasisProgress() {
        val hud = worldController.hudState.value
        val count = (if (hud.visitedMosque) 1 else 0) + (if (hud.visitedOasis) 1 else 0)
        viewModelScope.launch {
            val completed = repository.recordMissionStep(_activePlayerId.value, "mission_mosque_oasis", count)
            if (completed != null) {
                audioManager.playMissionFanfare()
                val lang = prefs.value.language
                _statusBanner.value = tr(
                    lang,
                    "Mission Completed: ${completed.titleEn} (+${completed.rewardXp} XP)",
                    "মিশন সম্পন্ন: ${completed.titleBn} (+${completed.rewardXp} XP)"
                )
            }
        }
    }

    fun dismissIbrahimPillarModal() {
        _activeIbrahimPillarId.value = null
    }

    fun dismissGeckoHadithModal() {
        _showGeckoHadithModal.value = false
    }

    fun openGeckoHadithModal() {
        _showGeckoHadithModal.value = true
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun setLanguage(language: AppLanguage) {
        audioManager.playUiTap()
        viewModelScope.launch { prefsStore.setLanguage(language) }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { prefsStore.setDarkTheme(dark) }
    }

    fun completeGuestLogin(playerName: String) {
        audioManager.playUiTap()
        val clean = playerName.trim().ifBlank { "Traveler" }
        val profileId = "player_${clean.lowercase().replace(Regex("[^a-z0-9]"), "_").ifBlank { "traveler" }}"
        viewModelScope.launch {
            prefsStore.completeOnboarding(clean)
            repository.createOrSwitchPlayer(profileId, clean)
            _activePlayerId.value = profileId
        }
    }

    fun switchProfile(profile: PlayerProfileEntity) {
        audioManager.playUiTap()
        _activePlayerId.value = profile.id
        viewModelScope.launch {
            prefsStore.completeOnboarding(profile.displayName)
        }
    }

    fun claimDailyLoginBonus() {
        viewModelScope.launch {
            val claimed = repository.claimDailyLoginBonus(_activePlayerId.value)
            val lang = prefs.value.language
            if (claimed) {
                audioManager.playMissionFanfare()
                _statusBanner.value = tr(
                    lang,
                    "Daily Game Bonus Claimed: +20 XP & +10 Virtual Coins!",
                    "দৈনিক গেম বোনাস অর্জিত: +২০ XP ও +১০ ভার্চুয়াল কয়েন!"
                )
            } else {
                _statusBanner.value = tr(
                    lang,
                    "Today's daily game bonus has already been claimed.",
                    "আজকের দৈনিক গেম বোনাস ইতোমধ্যে সংগ্রহ করা হয়েছে।"
                )
            }
        }
    }

    fun recordQuizCompletion(score: Int, total: Int) {
        viewModelScope.launch {
            val pid = _activePlayerId.value
            repository.incrementWorldStats(pid, quizDelta = 1)
            val bonusXp = score * 10
            repository.awardGameXpAndCoins(pid, bonusXp, score * 3)
            val completed = repository.recordMissionStep(pid, "mission_knowledge_quiz", 1)
            audioManager.playMissionFanfare()
            val lang = prefs.value.language
            _statusBanner.value = if (completed != null) {
                tr(lang, "Quiz Complete ($score/$total)! +${bonusXp + completed.rewardXp} XP", "কুইজ সম্পন্ন ($score/$total)! +${bonusXp + completed.rewardXp} XP")
            } else {
                tr(lang, "Quiz Complete ($score/$total)! +$bonusXp Game XP", "কুইজ সম্পন্ন ($score/$total)! +$bonusXp গেম XP")
            }
        }
    }

    fun updateAudioVolumes(master: Float, music: Float, sfx: Float, quran: Float, adhan: Float) {
        viewModelScope.launch {
            prefsStore.updateVolumes(master, music, sfx, quran, adhan)
        }
    }

    fun setGraphicsProfile(profile: GraphicsProfile) {
        audioManager.playUiTap()
        worldController.setGraphicsProfile(profile)
        viewModelScope.launch {
            prefsStore.setGraphicsProfile(profile)
        }
    }

    fun selectCity(cityId: String) {
        audioManager.playUiTap()
        val city = SeedIslamicCatalog.cities.firstOrNull { it.id == cityId } ?: return
        viewModelScope.launch {
            val label = "${city.nameEn}, ${city.countryEn}"
            prefsStore.selectCity(city.id, city.latitude, city.longitude, label)
            val times = prayerTimes.value
            PrayerNotificationScheduler.scheduleDailyReminders(
                getApplication(),
                times,
                label,
                prefs.value.remindersEnabled
            )
        }
    }

    fun fetchLocationFromGps() {
        val ctx = getApplication<Application>()
        val hasCoarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (!hasCoarse) return

        val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val loc = runCatching {
            lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        }.getOrNull()

        val lang = prefs.value.language
        if (loc != null) {
            viewModelScope.launch {
                val label = String.format("GPS (%.2f°, %.2f°)", loc.latitude, loc.longitude)
                prefsStore.setGpsLocation(loc.latitude, loc.longitude, label)
                _statusBanner.value = tr(lang, "Updated prayer location via GPS.", "জিপিএসের মাধ্যমে নামাজের অবস্থান আপডেট হয়েছে।")
            }
        } else {
            _statusBanner.value = tr(
                lang,
                "GPS location unavailable on this device — please pick a city manually.",
                "ডিভাইসে জিপিএস লোকেশন পাওয়া যায়নি — অনুগ্রহ করে শহর নির্বাচন করুন।"
            )
        }
    }

    fun updatePrayerSettings(
        methodIndex: Int,
        asrHanafi: Boolean,
        remindersEnabled: Boolean,
        adhanStyleIndex: Int,
        fajrOffset: Int,
        dhuhrOffset: Int,
        asrOffset: Int,
        maghribOffset: Int,
        ishaOffset: Int
    ) {
        viewModelScope.launch {
            prefsStore.updatePrayerSettings(
                methodIndex, asrHanafi, remindersEnabled, adhanStyleIndex,
                fajrOffset, dhuhrOffset, asrOffset, maghribOffset, ishaOffset
            )
            PrayerNotificationScheduler.scheduleDailyReminders(
                getApplication(),
                prayerTimes.value,
                prefs.value.customLocationLabel,
                remindersEnabled
            )
        }
    }

    private fun cachePrayerSchedule(p: GamePreferences, calc: DailyPrayerTimes) {
        val fmt = DateTimeFormatter.ofPattern("HH:mm")
        val key = "${calc.date}_${p.selectedCityId}_${p.prayerMethodIndex}_${p.asrHanafi}"
        viewModelScope.launch {
            repository.saveCachedPrayer(
                CachedPrayerDayEntity(
                    cacheKey = key,
                    dateIso = calc.date.toString(),
                    locationLabel = p.customLocationLabel,
                    fajr = calc.fajr.format(fmt),
                    sunrise = calc.sunrise.format(fmt),
                    dhuhr = calc.dhuhr.format(fmt),
                    asr = calc.asr.format(fmt),
                    maghrib = calc.maghrib.format(fmt),
                    isha = calc.isha.format(fmt),
                    qiblaDegrees = calc.qiblaBearingDegrees
                )
            )
        }
    }

    // Admin Operations
    fun saveMission(mission: MissionEntity) {
        viewModelScope.launch { repository.saveMission(mission) }
    }

    fun deleteMission(missionId: String) {
        viewModelScope.launch { repository.deleteMission(missionId) }
    }

    fun publishCustomContent(content: CustomIslamicContentEntity) {
        viewModelScope.launch { repository.addCustomContent(content) }
    }

    fun deleteCustomContent(id: Int) {
        viewModelScope.launch { repository.deleteCustomContent(id) }
    }

    fun submitUserReport(topic: String, message: String) {
        viewModelScope.launch {
            repository.submitReport(activeProfile.value.displayName, topic, message)
            val lang = prefs.value.language
            _statusBanner.value = tr(lang, "Feedback report submitted for review.", "রিপোর্ট পর্যালোচনার জন্য জমা দেওয়া হয়েছে।")
        }
    }

    fun resolveReport(id: Int) {
        viewModelScope.launch { repository.resolveReport(id) }
    }

    fun updateModuleToggles(world: Boolean, quiz: Boolean, prayer: Boolean, quran: Boolean, hadith: Boolean) {
        viewModelScope.launch {
            prefsStore.updateModuleToggles(world, quiz, prayer, quran, hadith)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
        qiblaSensor.stop()
    }
}
