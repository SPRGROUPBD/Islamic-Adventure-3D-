package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.GamePreferences
import com.example.core.GraphicsProfile
import com.example.core.tr
import com.example.data.ContentReportEntity
import com.example.data.CustomIslamicContentEntity
import com.example.data.MissionEntity
import com.example.data.PlayerProfileEntity
import com.example.data.UnlockedBadgeEntity
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistText
import com.example.ui.theme.OasisTeal
import com.example.ui.theme.SuccessGreen

@Composable
fun RewardsScreen(
    language: AppLanguage,
    profile: PlayerProfileEntity,
    badges: List<UnlockedBadgeEntity>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Game Rewards & Badges", "গেম পুরস্কার ও ব্যাজ"),
                language = language,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${tr(language, "Explorer Level", "অভিযাত্রী লেভেল")} ${profile.level}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = GoldLight
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${profile.xp} XP • ${profile.virtualCoins} ${tr(language, "Virtual Coins", "ভার্চুয়াল কয়েন")} • ${profile.dailyStreak} ${tr(language, "Day Streak", "দিনের ধারা")}",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (profile.xp % 120) / 120f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = GoldRoyal,
                                trackColor = EmeraldDeep
                            )
                        }
                    }
                }

                item {
                    Surface(
                        color = EmeraldDeep,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Islamic Ethics Notice: XP, Virtual Coins, and Badges are purely game progression milestones. They have no cash value and are NEVER claimed to represent actual religious Sawab or spiritual rank.",
                                "ইসলামী নীতিমালা: গেমের XP, ভার্চুয়াল কয়েন ও ব্যাজ কেবল শিক্ষামূলক গেমের অগ্রগতির অংশ। এগুলোর কোনো আর্থিক মূল্য নেই এবং এগুলো প্রকৃত সওয়াব নয়।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OasisTeal,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                item {
                    Text(
                        text = tr(language, "Unlocked Achievement Badges (${badges.size})", "অর্জিত ব্যাজ (${badges.size})"),
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldLight
                    )
                }

                if (badges.isEmpty()) {
                    item {
                        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = tr(
                                    language,
                                    "Complete missions in the 3D World or finish an Islamic Quiz to unlock your first achievement badge!",
                                    "আপনার প্রথম ব্যাজ আনলক করতে ৩ডি জগতে মিশন বা ইসলামিক কুইজ সম্পন্ন করুন!"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(badges, key = { it.badgeKey }) { badge ->
                        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldRoyal, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(tr(language, badge.titleEn, badge.titleBn), style = MaterialTheme.typography.titleMedium, color = GoldLight)
                                    Text(badge.badgeId, style = MaterialTheme.typography.labelSmall, color = MistText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    language: AppLanguage,
    profile: PlayerProfileEntity,
    onSwitchProfile: () -> Unit,
    onSubmitReport: (topic: String, message: String) -> Unit,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    var topic by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Player Profile", "খেলোয়াড় প্রোফাইল"),
                language = language,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = GoldLight)
                            Text(
                                text = "${tr(language, "Level", "লেভেল")} ${profile.level} • ${profile.xp} XP • ${profile.virtualCoins} ${tr(language, "Coins", "কয়েন")}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = IvoryText
                            )
                            Text(
                                text = "${tr(language, "Ibrahim (AS) Pillars Discovered", "ইব্রাহীম (আ.) স্তম্ভ")}: ${profile.lorePillarsDiscovered} • ${tr(language, "Geckos Cleared", "টিকটিকি চিহ্নিত")}: ${profile.geckosClearedTotal} • ${tr(language, "Quizzes", "কুইজ")}: ${profile.quizzesCompleted}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onSwitchProfile,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                            ) {
                                Icon(Icons.Default.SwitchAccount, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(tr(language, "Switch / Create Local Profile", "প্রোফাইল পরিবর্তন করুন"))
                            }
                        }
                    }
                }

                item {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Report, contentDescription = null, tint = GoldRoyal)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = tr(language, "Submit Content or Bug Report", "কনটেন্ট বা বাগ রিপোর্ট পাঠান"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldLight
                                )
                            }
                            OutlinedTextField(
                                value = topic,
                                onValueChange = { topic = it },
                                label = { Text(tr(language, "Topic", "বিষয়")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldRoyal, focusedTextColor = IvoryText, unfocusedTextColor = IvoryText)
                            )
                            OutlinedTextField(
                                value = message,
                                onValueChange = { message = it },
                                label = { Text(tr(language, "Details", "বিস্তারিত")) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldRoyal, focusedTextColor = IvoryText, unfocusedTextColor = IvoryText)
                            )
                            Button(
                                onClick = {
                                    if (topic.isNotBlank() && message.isNotBlank()) {
                                        onSubmitReport(topic.trim(), message.trim())
                                        topic = ""
                                        message = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr(language, "Send Report to Admin Review", "রিপোর্ট জমা দিন"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: GamePreferences,
    onLanguageSelected: (AppLanguage) -> Unit,
    onGraphicsSelected: (GraphicsProfile) -> Unit,
    onUpdateVolumes: (Float, Float, Float, Float, Float) -> Unit,
    onBack: () -> Unit
) {
    val lang = prefs.language
    var master by remember(prefs.masterVolume) { mutableFloatStateOf(prefs.masterVolume) }
    var music by remember(prefs.musicVolume) { mutableFloatStateOf(prefs.musicVolume) }
    var sfx by remember(prefs.sfxVolume) { mutableFloatStateOf(prefs.sfxVolume) }
    var quran by remember(prefs.quranVolume) { mutableFloatStateOf(prefs.quranVolume) }
    var adhan by remember(prefs.adhanVolume) { mutableFloatStateOf(prefs.adhanVolume) }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(lang, "Game Settings", "গেম সেটিংস"),
                language = lang,
                onBack = onBack,
                onToggleLanguage = { onLanguageSelected(if (lang == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN) }
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr(lang, "Language / ভাষা", "ভাষা / Language"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = lang == AppLanguage.EN,
                                    onClick = { onLanguageSelected(AppLanguage.EN) },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                                    colors = SegmentedButtonDefaults.colors(activeContainerColor = GoldRoyal, activeContentColor = EmeraldDeep, inactiveContainerColor = EmeraldDeep, inactiveContentColor = IvoryText)
                                ) { Text("English") }
                                SegmentedButton(
                                    selected = lang == AppLanguage.BN,
                                    onClick = { onLanguageSelected(AppLanguage.BN) },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                                    colors = SegmentedButtonDefaults.colors(activeContainerColor = GoldRoyal, activeContentColor = EmeraldDeep, inactiveContainerColor = EmeraldDeep, inactiveContentColor = IvoryText)
                                ) { Text("বাংলা") }
                            }
                        }
                    }
                }

                item {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr(lang, "3D Graphics Quality Profile", "৩ডি গ্রাফিক্স প্রোফাইল"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                GraphicsProfile.entries.forEachIndexed { idx, profile ->
                                    SegmentedButton(
                                        selected = prefs.graphicsProfile == profile,
                                        onClick = { onGraphicsSelected(profile) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, GraphicsProfile.entries.size),
                                        colors = SegmentedButtonDefaults.colors(activeContainerColor = GoldRoyal, activeContentColor = EmeraldDeep, inactiveContainerColor = EmeraldDeep, inactiveContentColor = IvoryText)
                                    ) { Text(profile.name) }
                                }
                            }
                        }
                    }
                }

                item {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr(lang, "Audio Mixer", "অডিও মিক্সার"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                            VolumeSlider(tr(lang, "Master Volume", "মাস্টার ভলিউম"), master) {
                                master = it; onUpdateVolumes(master, music, sfx, quran, adhan)
                            }
                            VolumeSlider(tr(lang, "Desert Ambient", "মরু আবহ শব্দ"), music) {
                                music = it; onUpdateVolumes(master, music, sfx, quran, adhan)
                            }
                            VolumeSlider(tr(lang, "Footsteps & SFX", "পদধ্বনি ও এফেক্ট"), sfx) {
                                sfx = it; onUpdateVolumes(master, music, sfx, quran, adhan)
                            }
                            VolumeSlider(tr(lang, "Quran Recitation", "কুরআন তিলাওয়াত"), quran) {
                                quran = it; onUpdateVolumes(master, music, sfx, quran, adhan)
                            }
                            VolumeSlider(tr(lang, "Adhan Volume", "আজান ভলিউম"), adhan) {
                                adhan = it; onUpdateVolumes(master, music, sfx, quran, adhan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumeSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = IvoryText, style = MaterialTheme.typography.bodyMedium)
            Text("${(value * 100).toInt()}%", color = GoldLight, style = MaterialTheme.typography.labelLarge)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(thumbColor = GoldRoyal, activeTrackColor = GoldRoyal)
        )
    }
}

@Composable
fun AdminScreen(
    prefs: GamePreferences,
    profiles: List<PlayerProfileEntity>,
    missions: List<MissionEntity>,
    customContent: List<CustomIslamicContentEntity>,
    reports: List<ContentReportEntity>,
    onSaveMission: (MissionEntity) -> Unit,
    onDeleteMission: (String) -> Unit,
    onPublishContent: (CustomIslamicContentEntity) -> Unit,
    onDeleteContent: (Int) -> Unit,
    onResolveReport: (Int) -> Unit,
    onUpdateModules: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    val lang = prefs.language
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var tabIndex by remember { mutableIntStateOf(0) }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(lang, "Admin Dashboard", "অ্যাডমিন ড্যাশবোর্ড"),
                language = lang,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage
            )

            if (!unlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = GoldRoyal)
                                Spacer(Modifier.width(8.dp))
                                Text(tr(lang, "Administrator Verification", "অ্যাডমিন যাচাইকরণ"), style = MaterialTheme.typography.titleLarge, color = GoldLight)
                            }
                            Text(
                                text = tr(lang, "Enter Admin PIN (default: 2026) to manage missions, religious content, modules, and user reports.", "মিশন, কুরআন/হাদিস ও মডিউল পরিচালনা করতে অ্যাডমিন পিন (ডিফল্ট: 2026) লিখুন।"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { pinInput = it; pinError = false },
                                label = { Text("Admin PIN") },
                                visualTransformation = PasswordVisualTransformation(),
                                isError = pinError,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldRoyal, focusedTextColor = IvoryText, unfocusedTextColor = IvoryText)
                            )
                            if (pinError) {
                                Text(tr(lang, "Incorrect PIN. Try 2026.", "ভুল পিন। 2026 চেষ্টা করুন।"), color = CrimsonAlert, style = MaterialTheme.typography.bodyMedium)
                            }
                            Button(
                                onClick = {
                                    if (pinInput == "2026") unlocked = true else pinError = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr(lang, "Unlock Dashboard", "ড্যাশবোর্ড খুলুন"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                TabRow(selectedTabIndex = tabIndex, containerColor = EmeraldDeep, contentColor = GoldLight) {
                    Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(tr(lang, "Missions", "মিশন")) })
                    Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text(tr(lang, "Publish", "প্রকাশনা")) })
                    Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text(tr(lang, "Modules & Reports", "মডিউল ও রিপোর্ট")) })
                }

                when (tabIndex) {
                    0 -> AdminMissionsTab(lang, missions, onSaveMission, onDeleteMission)
                    1 -> AdminPublishTab(lang, customContent, onPublishContent, onDeleteContent)
                    2 -> AdminModulesAndReportsTab(lang, prefs, profiles, reports, onUpdateModules, onResolveReport)
                }
            }
        }
    }
}

@Composable
private fun AdminMissionsTab(
    lang: AppLanguage,
    missions: List<MissionEntity>,
    onSaveMission: (MissionEntity) -> Unit,
    onDeleteMission: (String) -> Unit
) {
    var titleEn by remember { mutableStateOf("") }
    var titleBn by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr(lang, "Add Custom Mission", "নতুন মিশন যোগ করুন"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Title (BN)") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Quran/Hadith Reference") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    Button(
                        onClick = {
                            if (titleEn.isNotBlank() && ref.isNotBlank()) {
                                onSaveMission(
                                    MissionEntity(
                                        missionId = "custom_${System.currentTimeMillis()}",
                                        titleEn = titleEn.trim(),
                                        titleBn = titleBn.ifBlank { titleEn.trim() },
                                        summaryEn = "Explore the desert village and reflect on $ref.",
                                        summaryBn = "$ref নিয়ে চিন্তা করুন ও অন্বেষণ করুন।",
                                        category = "HISTORICAL",
                                        targetCount = 1,
                                        rewardXp = 75,
                                        rewardCoins = 20,
                                        badgeId = "badge_custom_scholar",
                                        referenceText = ref.trim(),
                                        isEnabled = true,
                                        sortOrder = missions.size + 1
                                    )
                                )
                                titleEn = ""; titleBn = ""; ref = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "Save Mission", "মিশন সংরক্ষণ"))
                    }
                }
            }
        }

        items(missions, key = { it.missionId }) { m ->
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr(lang, m.titleEn, m.titleBn), color = IvoryText, style = MaterialTheme.typography.titleMedium)
                        Text("${m.referenceText} • ${m.rewardXp} XP", color = MistText, style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = m.isEnabled, onCheckedChange = { onSaveMission(m.copy(isEnabled = it)) })
                    if (m.missionId.startsWith("custom_")) {
                        IconButton(onClick = { onDeleteMission(m.missionId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPublishTab(
    lang: AppLanguage,
    customContent: List<CustomIslamicContentEntity>,
    onPublish: (CustomIslamicContentEntity) -> Unit,
    onDelete: (Int) -> Unit
) {
    var contentType by remember { mutableStateOf("HADITH") }
    var titleEn by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var english by remember { mutableStateOf("") }
    var bengali by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr(lang, "Publish Verified Quran / Hadith Content", "যাচাইকৃত কুরআন / হাদিস প্রকাশ করুন"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(selected = contentType == "QURAN", onClick = { contentType = "QURAN" }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Quran") }
                        SegmentedButton(selected = contentType == "HADITH", onClick = { contentType = "HADITH" }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Hadith") }
                    }
                    OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title / Topic") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text("Arabic Text") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    OutlinedTextField(value = bengali, onValueChange = { bengali = it }, label = { Text("Bengali Translation") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    OutlinedTextField(value = english, onValueChange = { english = it }, label = { Text("English Translation") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Verified Reference & URL") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = IvoryText, unfocusedTextColor = IvoryText))
                    Button(
                        onClick = {
                            if (titleEn.isNotBlank() && arabic.isNotBlank() && ref.isNotBlank()) {
                                onPublish(
                                    CustomIslamicContentEntity(
                                        contentType = contentType,
                                        titleEn = titleEn.trim(),
                                        titleBn = titleEn.trim(),
                                        arabicText = arabic.trim(),
                                        englishText = english.trim(),
                                        bengaliText = bengali.trim(),
                                        reference = ref.trim(),
                                        authenticityOrSurah = "Admin Reviewed",
                                        sourceUrl = "https://sunnah.com",
                                        isReviewed = true
                                    )
                                )
                                titleEn = ""; arabic = ""; english = ""; bengali = ""; ref = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep)
                    ) {
                        Text(tr(lang, "Review & Publish", "পর্যালোচনা ও প্রকাশ করুন"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(customContent, key = { it.id }) { item ->
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("[${item.contentType}] ${item.titleEn}", color = GoldLight)
                        Text(item.reference, color = OasisTeal, style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { onDelete(item.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminModulesAndReportsTab(
    lang: AppLanguage,
    prefs: GamePreferences,
    profiles: List<PlayerProfileEntity>,
    reports: List<ContentReportEntity>,
    onUpdateModules: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onResolveReport: (Int) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr(lang, "Module Visibility Controls", "মডিউল নিয়ন্ত্রণ"), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                    ModuleSwitch("3D Adventure World", prefs.moduleWorldEnabled) {
                        onUpdateModules(it, prefs.moduleQuizEnabled, prefs.modulePrayerEnabled, prefs.moduleQuranEnabled, prefs.moduleHadithEnabled)
                    }
                    ModuleSwitch("Islamic Quiz", prefs.moduleQuizEnabled) {
                        onUpdateModules(prefs.moduleWorldEnabled, it, prefs.modulePrayerEnabled, prefs.moduleQuranEnabled, prefs.moduleHadithEnabled)
                    }
                    ModuleSwitch("Prayer & Qibla", prefs.modulePrayerEnabled) {
                        onUpdateModules(prefs.moduleWorldEnabled, prefs.moduleQuizEnabled, it, prefs.moduleQuranEnabled, prefs.moduleHadithEnabled)
                    }
                    ModuleSwitch("Quran Library", prefs.moduleQuranEnabled) {
                        onUpdateModules(prefs.moduleWorldEnabled, prefs.moduleQuizEnabled, prefs.modulePrayerEnabled, it, prefs.moduleHadithEnabled)
                    }
                    ModuleSwitch("Hadith Library", prefs.moduleHadithEnabled) {
                        onUpdateModules(prefs.moduleWorldEnabled, prefs.moduleQuizEnabled, prefs.modulePrayerEnabled, prefs.moduleQuranEnabled, it)
                    }
                }
            }
        }

        item {
            Text("${tr(lang, "Registered Local Players", "খেলোয়াড় তালিকা")} (${profiles.size})", color = GoldLight, style = MaterialTheme.typography.titleMedium)
        }
        items(profiles, key = { it.id }) { p ->
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${p.displayName} — Lvl ${p.level} (${p.xp} XP, ${p.virtualCoins} Coins)",
                    color = IvoryText,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        item {
            Text("${tr(lang, "User Content Reports", "ব্যবহারকারীর রিপোর্ট")} (${reports.size})", color = GoldLight, style = MaterialTheme.typography.titleMedium)
        }
        items(reports, key = { it.id }) { r ->
            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${r.topic} (${r.status})", color = GoldLight, style = MaterialTheme.typography.titleMedium)
                        Text("${r.reporterName}: ${r.message}", color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (r.status != "REVIEWED") {
                        IconButton(onClick = { onResolveReport(r.id) }) {
                            Icon(Icons.Default.Check, contentDescription = "Mark Reviewed", tint = SuccessGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleSwitch(title: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = IvoryText)
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}
