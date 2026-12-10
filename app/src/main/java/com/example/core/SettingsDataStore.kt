package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gamePrefsDataStore by preferencesDataStore(name = "islamic_adventure_prefs")

data class GamePreferences(
    val language: AppLanguage = AppLanguage.EN,
    val darkTheme: Boolean = true,
    val activePlayerName: String = "Traveler",
    val isOnboarded: Boolean = false,
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.55f,
    val sfxVolume: Float = 0.8f,
    val quranVolume: Float = 1.0f,
    val adhanVolume: Float = 1.0f,
    val graphicsProfile: GraphicsProfile = GraphicsProfile.MEDIUM,
    val selectedCityId: String = "dhaka",
    val useGpsLocation: Boolean = false,
    val customLat: Double = 23.8103,
    val customLon: Double = 90.4125,
    val customLocationLabel: String = "Dhaka, Bangladesh",
    val prayerMethodIndex: Int = 0, // 0 = Karachi (Bangladesh standard)
    val asrHanafi: Boolean = true,
    val fajrOffsetMin: Int = 0,
    val dhuhrOffsetMin: Int = 0,
    val asrOffsetMin: Int = 0,
    val maghribOffsetMin: Int = 0,
    val ishaOffsetMin: Int = 0,
    val remindersEnabled: Boolean = true,
    val adhanStyleIndex: Int = 0,
    val moduleWorldEnabled: Boolean = true,
    val moduleQuizEnabled: Boolean = true,
    val modulePrayerEnabled: Boolean = true,
    val moduleQuranEnabled: Boolean = true,
    val moduleHadithEnabled: Boolean = true
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val MASTER_VOL = floatPreferencesKey("master_vol")
        val MUSIC_VOL = floatPreferencesKey("music_vol")
        val SFX_VOL = floatPreferencesKey("sfx_vol")
        val QURAN_VOL = floatPreferencesKey("quran_vol")
        val ADHAN_VOL = floatPreferencesKey("adhan_vol")
        val GRAPHICS = stringPreferencesKey("graphics")
        val CITY_ID = stringPreferencesKey("city_id")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_LOC_LABEL = stringPreferencesKey("custom_loc_label")
        val PRAYER_METHOD = intPreferencesKey("prayer_method")
        val ASR_HANAFI = booleanPreferencesKey("asr_hanafi")
        val FAJR_OFFSET = intPreferencesKey("fajr_offset")
        val DHUHR_OFFSET = intPreferencesKey("dhuhr_offset")
        val ASR_OFFSET = intPreferencesKey("asr_offset")
        val MAGHRIB_OFFSET = intPreferencesKey("maghrib_offset")
        val ISHA_OFFSET = intPreferencesKey("isha_offset")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val ADHAN_STYLE = intPreferencesKey("adhan_style")
        val MOD_WORLD = booleanPreferencesKey("mod_world")
        val MOD_QUIZ = booleanPreferencesKey("mod_quiz")
        val MOD_PRAYER = booleanPreferencesKey("mod_prayer")
        val MOD_QURAN = booleanPreferencesKey("mod_quran")
        val MOD_HADITH = booleanPreferencesKey("mod_hadith")
    }

    val preferences: Flow<GamePreferences> = context.gamePrefsDataStore.data.map { p ->
        GamePreferences(
            language = if (p[Keys.LANGUAGE] == "bn") AppLanguage.BN else AppLanguage.EN,
            darkTheme = p[Keys.DARK_THEME] ?: true,
            activePlayerName = p[Keys.PLAYER_NAME] ?: "Traveler",
            isOnboarded = p[Keys.ONBOARDED] ?: false,
            masterVolume = p[Keys.MASTER_VOL] ?: 0.85f,
            musicVolume = p[Keys.MUSIC_VOL] ?: 0.55f,
            sfxVolume = p[Keys.SFX_VOL] ?: 0.80f,
            quranVolume = p[Keys.QURAN_VOL] ?: 1.0f,
            adhanVolume = p[Keys.ADHAN_VOL] ?: 1.0f,
            graphicsProfile = runCatching {
                GraphicsProfile.valueOf(p[Keys.GRAPHICS] ?: GraphicsProfile.MEDIUM.name)
            }.getOrDefault(GraphicsProfile.MEDIUM),
            selectedCityId = p[Keys.CITY_ID] ?: "dhaka",
            useGpsLocation = p[Keys.USE_GPS] ?: false,
            customLat = p[Keys.CUSTOM_LAT] ?: 23.8103,
            customLon = p[Keys.CUSTOM_LON] ?: 90.4125,
            customLocationLabel = p[Keys.CUSTOM_LOC_LABEL] ?: "Dhaka, Bangladesh",
            prayerMethodIndex = p[Keys.PRAYER_METHOD] ?: 0,
            asrHanafi = p[Keys.ASR_HANAFI] ?: true,
            fajrOffsetMin = p[Keys.FAJR_OFFSET] ?: 0,
            dhuhrOffsetMin = p[Keys.DHUHR_OFFSET] ?: 0,
            asrOffsetMin = p[Keys.ASR_OFFSET] ?: 0,
            maghribOffsetMin = p[Keys.MAGHRIB_OFFSET] ?: 0,
            ishaOffsetMin = p[Keys.ISHA_OFFSET] ?: 0,
            remindersEnabled = p[Keys.REMINDERS_ENABLED] ?: true,
            adhanStyleIndex = p[Keys.ADHAN_STYLE] ?: 0,
            moduleWorldEnabled = p[Keys.MOD_WORLD] ?: true,
            moduleQuizEnabled = p[Keys.MOD_QUIZ] ?: true,
            modulePrayerEnabled = p[Keys.MOD_PRAYER] ?: true,
            moduleQuranEnabled = p[Keys.MOD_QURAN] ?: true,
            moduleHadithEnabled = p[Keys.MOD_HADITH] ?: true
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.gamePrefsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.gamePrefsDataStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun completeOnboarding(name: String) {
        context.gamePrefsDataStore.edit {
            it[Keys.PLAYER_NAME] = name.ifBlank { "Traveler" }
            it[Keys.ONBOARDED] = true
        }
    }

    suspend fun updateVolumes(
        master: Float,
        music: Float,
        sfx: Float,
        quran: Float,
        adhan: Float
    ) {
        context.gamePrefsDataStore.edit {
            it[Keys.MASTER_VOL] = master.coerceIn(0f, 1f)
            it[Keys.MUSIC_VOL] = music.coerceIn(0f, 1f)
            it[Keys.SFX_VOL] = sfx.coerceIn(0f, 1f)
            it[Keys.QURAN_VOL] = quran.coerceIn(0f, 1f)
            it[Keys.ADHAN_VOL] = adhan.coerceIn(0f, 1f)
        }
    }

    suspend fun setGraphicsProfile(profile: GraphicsProfile) {
        context.gamePrefsDataStore.edit { it[Keys.GRAPHICS] = profile.name }
    }

    suspend fun selectCity(cityId: String, lat: Double, lon: Double, label: String) {
        context.gamePrefsDataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.USE_GPS] = false
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LON] = lon
            it[Keys.CUSTOM_LOC_LABEL] = label
        }
    }

    suspend fun setGpsLocation(lat: Double, lon: Double, label: String) {
        context.gamePrefsDataStore.edit {
            it[Keys.USE_GPS] = true
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LON] = lon
            it[Keys.CUSTOM_LOC_LABEL] = label
        }
    }

    suspend fun updatePrayerSettings(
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
        context.gamePrefsDataStore.edit {
            it[Keys.PRAYER_METHOD] = methodIndex
            it[Keys.ASR_HANAFI] = asrHanafi
            it[Keys.REMINDERS_ENABLED] = remindersEnabled
            it[Keys.ADHAN_STYLE] = adhanStyleIndex
            it[Keys.FAJR_OFFSET] = fajrOffset
            it[Keys.DHUHR_OFFSET] = dhuhrOffset
            it[Keys.ASR_OFFSET] = asrOffset
            it[Keys.MAGHRIB_OFFSET] = maghribOffset
            it[Keys.ISHA_OFFSET] = ishaOffset
        }
    }

    suspend fun updateModuleToggles(
        world: Boolean,
        quiz: Boolean,
        prayer: Boolean,
        quran: Boolean,
        hadith: Boolean
    ) {
        context.gamePrefsDataStore.edit {
            it[Keys.MOD_WORLD] = world
            it[Keys.MOD_QUIZ] = quiz
            it[Keys.MOD_PRAYER] = prayer
            it[Keys.MOD_QURAN] = quran
            it[Keys.MOD_HADITH] = hadith
        }
    }
}
