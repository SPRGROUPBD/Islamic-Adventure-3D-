package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppLanguage
import com.example.core.GamePreferences
import com.example.core.tr
import com.example.data.SeedIslamicCatalog
import com.example.prayer.DailyPrayerTimes
import com.example.prayer.PrayerCalculator
import com.example.prayer.QiblaSensorManager
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldElevated
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistText
import com.example.ui.theme.OasisTeal
import com.example.ui.theme.SuccessGreen
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs

@Composable
fun PrayerDashboardScreen(
    prefs: GamePreferences,
    prayerTimes: DailyPrayerTimes,
    qiblaSensor: QiblaSensorManager,
    playingAudioLabel: String?,
    onSelectCity: (String) -> Unit,
    onRequestGpsLocation: () -> Unit,
    onUpdatePrayerSettings: (Int, Boolean, Boolean, Int, Int, Int, Int, Int, Int) -> Unit,
    onTestAdhan: (String) -> Unit,
    onStopAudio: () -> Unit,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    val lang = prefs.language
    var selectedTab by remember { mutableIntStateOf(0) }
    val azimuth by qiblaSensor.azimuthDegrees.collectAsStateWithLifecycle()
    val hasSensor by qiblaSensor.hasSensor.collectAsStateWithLifecycle()

    DisposableEffect(selectedTab) {
        if (selectedTab == 1) qiblaSensor.start() else qiblaSensor.stop()
        onDispose { qiblaSensor.stop() }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            onRequestGpsLocation()
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdatePrayerSettings(
                prefs.prayerMethodIndex, prefs.asrHanafi, true, prefs.adhanStyleIndex,
                prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin
            )
        }
    }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(lang, "Prayer, Adhan & Qibla", "নামাজ, আজান ও কিবলা"),
                language = lang,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage,
                playingAudioLabel = playingAudioLabel,
                onStopAudio = onStopAudio
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = EmeraldDeep,
                contentColor = GoldLight
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(tr(lang, "Times & Cities", "সময় ও শহর")) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(tr(lang, "Qibla Compass", "কিবলা কম্পাস")) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(tr(lang, "Adhan & Method", "আজান ও পদ্ধতি")) }
                )
            }

            when (selectedTab) {
                0 -> PrayerTimesTab(
                    lang = lang,
                    prefs = prefs,
                    prayerTimes = prayerTimes,
                    onSelectCity = onSelectCity,
                    onUseGps = {
                        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION))
                    }
                )
                1 -> QiblaCompassTab(
                    lang = lang,
                    locationLabel = prefs.customLocationLabel,
                    qiblaBearing = prayerTimes.qiblaBearingDegrees.toFloat(),
                    deviceAzimuth = azimuth,
                    hasSensor = hasSensor
                )
                2 -> AdhanMethodSettingsTab(
                    lang = lang,
                    prefs = prefs,
                    onTestAdhan = onTestAdhan,
                    onToggleReminders = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onUpdatePrayerSettings(
                                prefs.prayerMethodIndex, prefs.asrHanafi, enable, prefs.adhanStyleIndex,
                                prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin
                            )
                        }
                    },
                    onUpdatePrayerSettings = onUpdatePrayerSettings
                )
            }
        }
    }
}

@Composable
private fun PrayerTimesTab(
    lang: AppLanguage,
    prefs: GamePreferences,
    prayerTimes: DailyPrayerTimes,
    onSelectCity: (String) -> Unit,
    onUseGps: () -> Unit
) {
    val fmt = DateTimeFormatter.ofPattern("hh:mm a")
    val now = LocalTime.now()
    val rows = listOf(
        Triple("Fajr", "ফজর", prayerTimes.fajr),
        Triple("Sunrise", "সূর্যোদয়", prayerTimes.sunrise),
        Triple("Dhuhr", "যোহর", prayerTimes.dhuhr),
        Triple("Asr (${if (prefs.asrHanafi) "Hanafi" else "Shafi"})", "আসর (${if (prefs.asrHanafi) "হানাফি" else "শাফেয়ী"})", prayerTimes.asr),
        Triple("Maghrib", "মাগরিব", prayerTimes.maghrib),
        Triple("Isha", "ইশা", prayerTimes.isha)
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldRoyal)
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(prefs.customLocationLabel, style = MaterialTheme.typography.titleMedium, color = GoldLight)
                                Text(
                                    text = tr(lang, "Astronomical calculation • Offline cached", "জ্যোতির্বৈজ্ঞানিক হিসাব • অফলাইন সংরক্ষিত"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OasisTeal
                                )
                            }
                        }
                        OutlinedButton(onClick = onUseGps, colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)) {
                            Icon(Icons.Default.MyLocation, contentDescription = "GPS", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("GPS")
                        }
                    }
                }
            }
        }

        items(rows) { (en, bn, time) ->
            val isUpcoming = time.isAfter(now)
            EmeraldGoldCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isUpcoming) GoldRoyal else GoldLight.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr(lang, en, bn), style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text(time.format(fmt), style = MaterialTheme.typography.titleLarge, color = GoldLight)
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = tr(lang, "Select Bangladesh / Global City", "বাংলাদেশ ও বিশ্বের শহর নির্বাচন করুন"),
                style = MaterialTheme.typography.titleMedium,
                color = GoldLight
            )
        }

        items(SeedIslamicCatalog.cities, key = { it.id }) { city ->
            val selected = !prefs.useGpsLocation && prefs.selectedCityId == city.id
            EmeraldGoldCard(
                onClick = { onSelectCity(city.id) },
                borderColor = if (selected) GoldRoyal else GoldLight.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${tr(lang, city.nameEn, city.nameBn)} — ${city.countryEn}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (selected) GoldLight else IvoryText
                        )
                        if (city.isBangladesh) {
                            Text(
                                text = tr(lang, "Bangladesh Division / City", "বাংলাদেশ"),
                                style = MaterialTheme.typography.labelSmall,
                                color = OasisTeal
                            )
                        }
                    }
                    if (selected) {
                        Text(tr(lang, "ACTIVE", "নির্বাচিত"), color = SuccessGreen, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassTab(
    lang: AppLanguage,
    locationLabel: String,
    qiblaBearing: Float,
    deviceAzimuth: Float,
    hasSensor: Boolean
) {
    val relativeAngle = ((qiblaBearing - deviceAzimuth) + 360f) % 360f
    val diffFromAligned = minOf(relativeAngle, 360f - relativeAngle)
    val aligned = diffFromAligned < 8f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(locationLabel, style = MaterialTheme.typography.titleMedium, color = GoldLight)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${tr(lang, "Qibla Bearing", "কিবলার দিক")}: ${qiblaBearing.toInt()}° (${tr(lang, "from North", "উত্তর থেকে")})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OasisTeal
                )
                Spacer(Modifier.height(22.dp))

                Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension * 0.46f
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(color = EmeraldDeep, radius = r)
                        drawCircle(
                            color = if (aligned) SuccessGreen else GoldRoyal,
                            radius = r,
                            style = Stroke(width = 6f)
                        )
                        // Rotate needle to Qibla relative to phone heading
                        rotate(degrees = relativeAngle, pivot = c) {
                            val arrow = Path().apply {
                                moveTo(c.x, c.y - r * 0.82f)
                                lineTo(c.x - 18f, c.y + 18f)
                                lineTo(c.x, c.y - 6f)
                                lineTo(c.x + 18f, c.y + 18f)
                                close()
                            }
                            drawPath(arrow, color = if (aligned) SuccessGreen else GoldLight)
                        }
                        drawCircle(color = GoldRoyal, radius = 10f, center = c)
                    }
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Kaaba Direction",
                        tint = GoldLight.copy(alpha = 0.25f),
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = when {
                        !hasSensor -> tr(lang, "Compass sensor unavailable on this device/emulator. Bearing is ${qiblaBearing.toInt()}°.", "এই ডিভাইসে কম্পাস সেন্সর অনুপলব্ধ। সঠিক কোণ ${qiblaBearing.toInt()}°।")
                        aligned -> tr(lang, "Aligned with Qibla!", "কিবলার দিকে সঠিকভাবে মুখ করা হয়েছে!")
                        else -> tr(lang, "Rotate device until arrow points straight up (${abs(diffFromAligned).toInt()}° off).", "তীরটি সোজা উপরের দিকে না আসা পর্যন্ত ফোন ঘোরান।")
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (aligned) SuccessGreen else IvoryText
                )
            }
        }
    }
}

@Composable
private fun AdhanMethodSettingsTab(
    lang: AppLanguage,
    prefs: GamePreferences,
    onTestAdhan: (String) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onUpdatePrayerSettings: (Int, Boolean, Boolean, Int, Int, Int, Int, Int, Int) -> Unit
) {
    val adhanStyles = listOf("Makkah Inspired", "Madinah Inspired", "Al-Aqsa Inspired")

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GoldRoyal)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "Prayer Time Notifications", "নামাজের সময় নোটিফিকেশন"), color = IvoryText)
                        }
                        Switch(checked = prefs.remindersEnabled, onCheckedChange = onToggleReminders)
                    }

                    Text(tr(lang, "Asr Juristic Method", "আসর গণনা পদ্ধতি"), color = GoldLight, style = MaterialTheme.typography.labelLarge)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = prefs.asrHanafi,
                            onClick = {
                                onUpdatePrayerSettings(
                                    prefs.prayerMethodIndex, true, prefs.remindersEnabled, prefs.adhanStyleIndex,
                                    prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin
                                )
                            },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            colors = SegmentedButtonDefaults.colors(activeContainerColor = GoldRoyal, activeContentColor = EmeraldDeep, inactiveContainerColor = EmeraldDeep, inactiveContentColor = IvoryText)
                        ) {
                            Text(tr(lang, "Hanafi (2x)", "হানাফি"))
                        }
                        SegmentedButton(
                            selected = !prefs.asrHanafi,
                            onClick = {
                                onUpdatePrayerSettings(
                                    prefs.prayerMethodIndex, false, prefs.remindersEnabled, prefs.adhanStyleIndex,
                                    prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin
                                )
                            },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            colors = SegmentedButtonDefaults.colors(activeContainerColor = GoldRoyal, activeContentColor = EmeraldDeep, inactiveContainerColor = EmeraldDeep, inactiveContentColor = IvoryText)
                        ) {
                            Text(tr(lang, "Shafi / Standard", "শাফেয়ী"))
                        }
                    }
                }
            }
        }

        item {
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr(lang, "Adhan Chime / Audio Preview", "আজান অডিও প্রিভিউ"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                    adhanStyles.forEachIndexed { idx, style ->
                        val selected = prefs.adhanStyleIndex == idx
                        Surface(
                            onClick = {
                                onUpdatePrayerSettings(
                                    prefs.prayerMethodIndex, prefs.asrHanafi, prefs.remindersEnabled, idx,
                                    prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin
                                )
                            },
                            color = if (selected) EmeraldElevated else EmeraldDeep,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(style, color = if (selected) GoldLight else IvoryText)
                                Button(
                                    onClick = { onTestAdhan(style) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "Preview", "শুনুন"))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(tr(lang, "Calculation Authority", "হিসাব পদ্ধতি"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
        }

        items(PrayerCalculator.methods, key = { it.id }) { method ->
            val selected = prefs.prayerMethodIndex == method.id
            EmeraldGoldCard(
                onClick = {
                    onUpdatePrayerSettings(
                        method.id, prefs.asrHanafi, prefs.remindersEnabled, prefs.adhanStyleIndex,
                        prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin
                    )
                },
                borderColor = if (selected) GoldRoyal else GoldLight.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tr(lang, method.nameEn, method.nameBn), color = if (selected) GoldLight else IvoryText)
                    if (selected) Text("✓", color = SuccessGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr(lang, "Manual Minute Adjustments", "মিনিট সমন্বয় (সতর্কতা)"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                    OffsetRow("Fajr", prefs.fajrOffsetMin) {
                        onUpdatePrayerSettings(prefs.prayerMethodIndex, prefs.asrHanafi, prefs.remindersEnabled, prefs.adhanStyleIndex, it, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin)
                    }
                    OffsetRow("Dhuhr", prefs.dhuhrOffsetMin) {
                        onUpdatePrayerSettings(prefs.prayerMethodIndex, prefs.asrHanafi, prefs.remindersEnabled, prefs.adhanStyleIndex, prefs.fajrOffsetMin, it, prefs.asrOffsetMin, prefs.maghribOffsetMin, prefs.ishaOffsetMin)
                    }
                    OffsetRow("Asr", prefs.asrOffsetMin) {
                        onUpdatePrayerSettings(prefs.prayerMethodIndex, prefs.asrHanafi, prefs.remindersEnabled, prefs.adhanStyleIndex, prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, it, prefs.maghribOffsetMin, prefs.ishaOffsetMin)
                    }
                    OffsetRow("Maghrib", prefs.maghribOffsetMin) {
                        onUpdatePrayerSettings(prefs.prayerMethodIndex, prefs.asrHanafi, prefs.remindersEnabled, prefs.adhanStyleIndex, prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, it, prefs.ishaOffsetMin)
                    }
                    OffsetRow("Isha", prefs.ishaOffsetMin) {
                        onUpdatePrayerSettings(prefs.prayerMethodIndex, prefs.asrHanafi, prefs.remindersEnabled, prefs.adhanStyleIndex, prefs.fajrOffsetMin, prefs.dhuhrOffsetMin, prefs.asrOffsetMin, prefs.maghribOffsetMin, it)
                    }
                }
            }
        }
    }
}

@Composable
private fun OffsetRow(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = IvoryText)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onChange((value - 1).coerceIn(-15, 15)) }) { Text("-1m", color = GoldLight) }
            Text("${if (value > 0) "+" else ""}${value}m", color = GoldLight, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { onChange((value + 1).coerceIn(-15, 15)) }) { Text("+1m", color = GoldLight) }
        }
    }
}
