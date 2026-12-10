package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.AppRoutes
import com.example.core.GamePreferences
import com.example.core.tr
import com.example.data.PlayerProfileEntity
import com.example.prayer.DailyPrayerTimes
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
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private data class MenuTile(
    val route: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
)

@Composable
fun MainMenuScreen(
    prefs: GamePreferences,
    profile: PlayerProfileEntity,
    prayerTimes: DailyPrayerTimes,
    playingAudioLabel: String?,
    onToggleLanguage: () -> Unit,
    onStopAudio: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val lang = prefs.language
    val tiles = buildList {
        add(MenuTile(AppRoutes.MISSIONS, "Missions", "মিশনসমূহ", "Ibrahim (AS) & Geckos", "ইব্রাহীম (আ.) ও টিকটিকি", Icons.Default.Flag, GoldRoyal, "menu_missions"))
        if (prefs.modulePrayerEnabled) {
            add(MenuTile(AppRoutes.PRAYER_DASHBOARD, "Prayer & Qibla", "নামাজ ও কিবলা", "Adhan & Compass", "আজান ও কম্পাস", Icons.Default.AccessTime, OasisTeal, "menu_prayer"))
        }
        if (prefs.moduleQuranEnabled) {
            add(MenuTile(AppRoutes.QURAN_LIBRARY, "Quran Library", "কুরআন লাইব্রেরি", "Arabic, BN & EN Audio", "আরবি, বাংলা ও অডিও", Icons.Default.MenuBook, GoldLight, "menu_quran"))
        }
        if (prefs.moduleHadithEnabled) {
            add(MenuTile(AppRoutes.HADITH_LIBRARY, "Hadith Library", "হাদিস লাইব্রেরি", "Verified Collections", "সহীহ সংকলন", Icons.Default.Book, OasisTeal, "menu_hadith"))
        }
        if (prefs.moduleQuizEnabled) {
            add(MenuTile(AppRoutes.ISLAMIC_QUIZ, "Islamic Quiz", "ইসলামিক কুইজ", "Earn 50+ Quiz XP", "কুইজ এক্সপি অর্জন", Icons.Default.Quiz, GoldRoyal, "menu_quiz"))
        }
        add(MenuTile(AppRoutes.WUDU_LEARNING, "Wudu Guide", "অজু শিক্ষা", "8 Illustrated Steps", "৮টি ধাপ ও দোয়া", Icons.Default.WaterDrop, OasisTeal, "menu_wudu"))
        add(MenuTile(AppRoutes.SALAH_LEARNING, "Salah Guide", "সালাহ শিক্ষা", "5 Daily Prayers", "৫ ওয়াক্ত ও রাকাত", Icons.Default.Mosque, GoldLight, "menu_salah"))
        add(MenuTile(AppRoutes.REWARDS, "Rewards", "পুরস্কার", "Badges & Game Coins", "ব্যাজ ও গেম কয়েন", Icons.Default.EmojiEvents, GoldRoyal, "menu_rewards"))
        add(MenuTile(AppRoutes.PROFILE, "Profile", "প্রোফাইল", "Stats & Progress", "পরিসংখ্যান", Icons.Default.Person, OasisTeal, "menu_profile"))
        add(MenuTile(AppRoutes.SETTINGS, "Settings", "সেটিংস", "Audio & Graphics", "অডিও ও গ্রাফিক্স", Icons.Default.Settings, MistText, "menu_settings"))
        add(MenuTile(AppRoutes.ADMIN, "Admin Panel", "অ্যাডমিন প্যানেল", "Content & Modules", "কনটেন্ট ব্যবস্থাপনা", Icons.Default.AdminPanelSettings, GoldMutedColor, "menu_admin"))
    }

    val nextPrayerText = computeNextPrayerSummary(prayerTimes, lang)

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = "Islamic Adventure 3D",
                language = lang,
                onToggleLanguage = onToggleLanguage,
                playingAudioLabel = playingAudioLabel,
                onStopAudio = onStopAudio
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 158.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Player stats & daily bonus bar
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${profile.displayName} • ${tr(lang, "Level", "লেভেল")} ${profile.level}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = GoldLight
                                    )
                                    Text(
                                        text = "${profile.xp} XP • ${profile.virtualCoins} ${tr(lang, "Game Coins", "গেম কয়েন")}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistText
                                    )
                                }
                                Button(
                                    onClick = onClaimDailyBonus,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldElevated,
                                        contentColor = GoldLight
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(tr(lang, "Daily +10", "দৈনিক +১০"), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            val levelProgress = (profile.xp % 120) / 120f
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = GoldRoyal,
                                trackColor = EmeraldDeep
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "$nextPrayerText • ${prefs.customLocationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OasisTeal
                            )
                        }
                    }
                }

                // 3D Desert World Launch Hero Banner
                if (prefs.moduleWorldEnabled) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmeraldGoldCard(
                            onClick = { onNavigate(AppRoutes.WORLD_3D) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("enter_3d_world_card")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(188.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_desert_hero_banner),
                                    contentDescription = "3D Desert World Banner",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, EmeraldDeep.copy(alpha = 0.92f))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Surface(
                                        color = GoldRoyal,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = tr(lang, "OPEN-WORLD 3D", "৩ডি উন্মুক্ত জগত"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldDeep
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tr(lang, "Explore Ancient Desert Village", "প্রাচীন মরু-গ্রাম অন্বেষণ করুন"),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = IvoryText
                                            )
                                            Text(
                                                text = tr(lang, "Mosque, Oasis, Ibrahim (AS) Trail & Geckos", "মসজিদ, মরূদ্যান, ইব্রাহীম (আ.) ও টিকটিকি মিশন"),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MistText
                                            )
                                        }
                                        Surface(
                                            color = GoldRoyal,
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Play 3D", tint = EmeraldDeep)
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = tr(lang, "PLAY", "খেলুন"),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = EmeraldDeep,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Feature grid tiles
                items(tiles, key = { it.route }) { tile ->
                    EmeraldGoldCard(
                        onClick = { onNavigate(tile.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                            .testTag(tile.testTag)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.titleEn,
                                tint = tile.accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = tr(lang, tile.titleEn, tile.titleBn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tr(lang, tile.subtitleEn, tile.subtitleBn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val GoldMutedColor = Color(0xFFD4AF37)

private fun computeNextPrayerSummary(times: DailyPrayerTimes, lang: AppLanguage): String {
    val now = LocalTime.now()
    val fmt = DateTimeFormatter.ofPattern("hh:mm a")
    val list = listOf(
        Triple("Fajr", "ফজর", times.fajr),
        Triple("Dhuhr", "যোহর", times.dhuhr),
        Triple("Asr", "আসর", times.asr),
        Triple("Maghrib", "মাগরিব", times.maghrib),
        Triple("Isha", "ইশা", times.isha)
    )
    val next = list.firstOrNull { it.third.isAfter(now) } ?: list.first()
    val name = if (lang == AppLanguage.BN) next.second else next.first
    return tr(lang, "Next: $name at ${next.third.format(fmt)}", "পরবর্তী: $name (${next.third.format(fmt)})")
}
