package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.tr
import com.example.data.PlayerProfileEntity
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldElevated
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistText
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isOnboarded: Boolean,
    language: AppLanguage,
    onFinished: (Boolean) -> Unit
) {
    val progress = remember { Animatable(0f) }
    val scale = remember { Animatable(1.04f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.tween(durationMillis = 1600)
        )
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 0.35f,
            animationSpec = androidx.compose.animation.core.tween(durationMillis = 450)
        )
        progress.animateTo(
            targetValue = 0.78f,
            animationSpec = androidx.compose.animation.core.tween(durationMillis = 600)
        )
        progress.animateTo(
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.tween(durationMillis = 550)
        )
        delay(180)
        onFinished(isOnboarded)
    }

    val percent = (progress.value * 100).toInt().coerceIn(0, 100)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_splash_screen),
            contentDescription = "Islamic Adventure 3D Splash Screen",
            modifier = Modifier
                .fillMaxSize()
                .scale(scale.value),
            contentScale = ContentScale.Crop
        )

        androidx.compose.material3.Surface(
            color = EmeraldDeep.copy(alpha = 0.88f),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, GoldRoyal),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(language, "Loading...", "লোড হচ্ছে..."),
                        style = MaterialTheme.typography.labelLarge,
                        color = IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress.value },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = GoldRoyal,
                    trackColor = EmeraldElevated
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    language: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onGuestContinue: () -> Unit,
    onSwitchProfile: () -> Unit
) {
    IslamicGeometricBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = language == AppLanguage.EN,
                        onClick = { onLanguageSelected(AppLanguage.EN) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = GoldRoyal,
                            activeContentColor = EmeraldDeep,
                            inactiveContainerColor = EmeraldElevated,
                            inactiveContentColor = IvoryText
                        )
                    ) {
                        Text("English", fontWeight = FontWeight.Bold)
                    }
                    SegmentedButton(
                        selected = language == AppLanguage.BN,
                        onClick = { onLanguageSelected(AppLanguage.BN) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = GoldRoyal,
                            activeContentColor = EmeraldDeep,
                            inactiveContainerColor = EmeraldElevated,
                            inactiveContentColor = IvoryText
                        )
                    ) {
                        Text("বাংলা", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(18.dp))

                EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_desert_hero_banner),
                        contentDescription = "Ancient Arabian Desert Village",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = tr(language, "Welcome, Explorer", "স্বাগতম, অভিযাত্রী"),
                            style = MaterialTheme.typography.headlineLarge,
                            color = GoldLight
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr(
                                language,
                                "Step into a 3D historical Arabian desert village. Discover lessons from Surah Al-Anbiya (21:68–70), learn verified Hadith, practice Wudu & Salah, and track daily prayer times.",
                                "প্রাচীন আরবীয় মরু-গ্রামের ৩ডি জগতে প্রবেশ করুন। সূরা আল-আম্বিয়া (২১:৬৮–৭০) থেকে শিক্ষা নিন, সহীহ হাদিস পড়ুন, অজু ও সালাহ শিখুন এবং নামাজের সময়সূচি দেখুন।"
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = IvoryText
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onGuestContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("guest_start_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldRoyal,
                        contentColor = EmeraldDeep
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr(language, "Start Adventure (Offline Profile)", "অভিযান শুরু করুন (অফলাইন প্রোফাইল)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onSwitchProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("switch_profile_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr(language, "Choose / Create Traveler Profile", "ট্রাভেলার প্রোফাইল নির্বাচন / তৈরি করুন"),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = tr(
                        language,
                        "Note: Running in local offline mode (cloud sync disabled).",
                        "নোট: অ্যাপটি অফলাইন লোকাল মোডে চলছে (ক্লাউড সিঙ্ক নিষ্ক্রিয়)।"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun GuestLoginScreen(
    language: AppLanguage,
    initialName: String,
    onBack: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(if (initialName == "Traveler") "" else initialName) }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Traveler Name", "অভিযাত্রীর নাম"),
                language = language,
                onBack = onBack
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmeraldGoldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = tr(language, "Create Your Local Explorer Profile", "আপনার লোকাল প্রোফাইল তৈরি করুন"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldLight
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr(
                                language,
                                "All XP, virtual coins, badges, and mission progress are saved safely on your device.",
                                "আপনার সকল XP, ভার্চুয়াল কয়েন, ব্যাজ এবং মিশনের অগ্রগতি নিরাপদে আপনার ডিভাইসে সংরক্ষিত থাকবে।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistText
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(tr(language, "Traveler Name", "অভিযাত্রীর নাম")) },
                            placeholder = { Text(tr(language, "e.g., Tariq / Fatima", "যেমন: তারেক / ফাতিমা")) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("traveler_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldRoyal,
                                unfocusedBorderColor = MistText.copy(alpha = 0.4f),
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText,
                                focusedLabelColor = GoldLight,
                                unfocusedLabelColor = MistText
                            )
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = { onConfirm(name.ifBlank { "Traveler" }) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("confirm_guest_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldRoyal,
                                contentColor = EmeraldDeep
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = tr(language, "Enter Main Menu", "মূল মেনুতে প্রবেশ করুন"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileSwitchScreen(
    language: AppLanguage,
    profiles: List<PlayerProfileEntity>,
    onSelectProfile: (PlayerProfileEntity) -> Unit,
    onCreateNew: () -> Unit,
    onBack: () -> Unit
) {
    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Select Explorer Profile", "প্রোফাইল নির্বাচন করুন"),
                language = language,
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(profiles, key = { it.id }) { profile ->
                    EmeraldGoldCard(
                        onClick = { onSelectProfile(profile) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profile.displayName, style = MaterialTheme.typography.titleLarge, color = IvoryText)
                                Text(
                                    text = "Lvl ${profile.level} • ${profile.xp} XP • ${profile.virtualCoins} Coins",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistText
                                )
                            }
                            Icon(Icons.Default.PlayArrow, contentDescription = "Select", tint = GoldRoyal)
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onCreateNew,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(language, "Create New Traveler Profile", "নতুন প্রোফাইল তৈরি করুন"))
                    }
                }
            }
        }
    }
}
