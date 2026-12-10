package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.tr
import com.example.data.CustomIslamicContentEntity
import com.example.data.SeedIslamicCatalog
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldElevated
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistText
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.OasisTeal
import com.example.ui.theme.SuccessGreen

@Composable
fun QuranLibraryScreen(
    language: AppLanguage,
    customContent: List<CustomIslamicContentEntity>,
    playingAudioLabel: String?,
    onPlayAyah: (audioUrl: String, arabicText: String, label: String) -> Unit,
    onStopAudio: () -> Unit,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedSurahNumber by remember { mutableIntStateOf(21) }
    val customQuran = customContent.filter { it.contentType == "QURAN" && it.isReviewed }

    val filteredSurahs = SeedIslamicCatalog.surahs.filter {
        query.isBlank() ||
            it.nameEn.contains(query, ignoreCase = true) ||
            it.nameBn.contains(query, ignoreCase = true) ||
            it.ayahs.any { a -> a.english.contains(query, true) || a.bengali.contains(query, true) }
    }
    val activeSurah = filteredSurahs.firstOrNull { it.number == selectedSurahNumber } ?: filteredSurahs.firstOrNull()

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Quran Library", "কুরআন লাইব্রেরি"),
                language = language,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage,
                playingAudioLabel = playingAudioLabel,
                onStopAudio = onStopAudio
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldLight) },
                        placeholder = { Text(tr(language, "Search Surah or Ayah...", "সূরা বা আয়াত খুঁজুন...")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldRoyal,
                            unfocusedBorderColor = MistText.copy(alpha = 0.4f),
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                }

                // Surah selector chips
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeedIslamicCatalog.surahs.take(4).forEach { surah ->
                            val selected = activeSurah?.number == surah.number
                            Surface(
                                onClick = { selectedSurahNumber = surah.number },
                                color = if (selected) GoldRoyal else EmeraldElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${surah.number}. ${surah.nameArabic}",
                                    fontFamily = AmiriArabicFontFamily,
                                    color = if (selected) EmeraldDeep else IvoryText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeedIslamicCatalog.surahs.drop(4).forEach { surah ->
                            val selected = activeSurah?.number == surah.number
                            Surface(
                                onClick = { selectedSurahNumber = surah.number },
                                color = if (selected) GoldRoyal else EmeraldElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${surah.number}. ${surah.nameArabic}",
                                    fontFamily = AmiriArabicFontFamily,
                                    color = if (selected) EmeraldDeep else IvoryText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (activeSurah != null) {
                    item {
                        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${activeSurah.nameArabic} — ${tr(language, activeSurah.nameEn, activeSurah.nameBn)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GoldLight
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Recitation stops ambient game audio automatically. Source: Mishary Rashid Alafasy.",
                                        "তিলাওয়াত চলার সময় ব্যাকগ্রাউন্ড শব্দ স্বয়ংক্রিয়ভাবে বন্ধ থাকে।"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OasisTeal
                                )
                            }
                        }
                    }

                    items(activeSurah.ayahs, key = { it.globalAyahNumber }) { ayah ->
                        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = EmeraldDeep, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "Surah ${ayah.surahNumber}:${ayah.ayahNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldLight,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onPlayAyah(
                                                ayah.audioUrl,
                                                ayah.arabic,
                                                "Surah ${ayah.surahNumber}:${ayah.ayahNumber}"
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Recite Ayah", tint = GoldRoyal)
                                    }
                                }
                                Text(
                                    text = ayah.arabic,
                                    fontFamily = AmiriArabicFontFamily,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldLight,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = ayah.bengali,
                                    fontFamily = NotoBengaliFontFamily,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = IvoryText
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = ayah.english,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistText
                                )
                            }
                        }
                    }
                }

                if (customQuran.isNotEmpty()) {
                    item {
                        Text(
                            text = tr(language, "Admin Published Quran Notes", "অ্যাডমিন প্রকাশিত কুরআন অংশ"),
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldLight
                        )
                    }
                    items(customQuran, key = { "cq_${it.id}" }) { item ->
                        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(tr(language, item.titleEn, item.titleBn), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                                Text(item.reference, color = OasisTeal, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(6.dp))
                                Text(item.arabicText, fontFamily = AmiriArabicFontFamily, color = IvoryText, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                Text(item.bengaliText, fontFamily = NotoBengaliFontFamily, color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                                Text(item.englishText, color = MistText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HadithLibraryScreen(
    language: AppLanguage,
    customContent: List<CustomIslamicContentEntity>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val customHadiths = customContent.filter { it.contentType == "HADITH" && it.isReviewed }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Hadith Library", "হাদিস লাইব্রেরি"),
                language = language,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(SeedIslamicCatalog.hadiths, key = { it.id }) { hadith ->
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = EmeraldDeep, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "${tr(language, hadith.collectionEn, hadith.collectionBn)} #${hadith.hadithNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldLight,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(color = SuccessGreen.copy(alpha = 0.20f), shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = tr(language, hadith.authenticityEn, hadith.authenticityBn),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = tr(language, hadith.topicEn, hadith.topicBn),
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldLight
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = hadith.arabic,
                                fontFamily = AmiriArabicFontFamily,
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = hadith.bengali,
                                fontFamily = NotoBengaliFontFamily,
                                style = MaterialTheme.typography.bodyLarge,
                                color = IvoryText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = hadith.english,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                            if (!hadith.educationalNoteEn.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Surface(color = EmeraldDeep, shape = RoundedCornerShape(10.dp)) {
                                    Text(
                                        text = tr(language, hadith.educationalNoteEn, hadith.educationalNoteBn ?: ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OasisTeal,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { runCatching { uriHandler.openUri(hadith.sourceUrl) } },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${tr(language, "Verified Source", "যাচাইকৃত সূত্র")}: ${hadith.sourceUrl}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                items(customHadiths, key = { "ch_${it.id}" }) { item ->
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(tr(language, item.titleEn, item.titleBn), color = GoldLight, style = MaterialTheme.typography.titleMedium)
                            Text("${item.reference} • ${item.authenticityOrSurah}", color = SuccessGreen, style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(6.dp))
                            Text(item.arabicText, fontFamily = AmiriArabicFontFamily, color = IvoryText, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Text(item.bengaliText, fontFamily = NotoBengaliFontFamily, color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                            Text(item.englishText, color = MistText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IslamicQuizScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onQuizCompleted: (score: Int, total: Int) -> Unit,
    onBack: () -> Unit
) {
    val questions = SeedIslamicCatalog.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var answered by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Islamic Knowledge Quiz", "ইসলামিক জ্ঞান কুইজ"),
                language = language,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage
            )

            if (finished) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = tr(language, "Quiz Completed!", "কুইজ সম্পন্ন হয়েছে!"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = GoldLight
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = tr(
                                    language,
                                    "Score: $score / ${questions.size} • Earned Game XP & Coins",
                                    "স্কোর: $score / ${questions.size} • গেম XP ও কয়েন অর্জিত"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            Spacer(Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    currentIndex = 0
                                    selectedOption = -1
                                    answered = false
                                    score = 0
                                    finished = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr(language, "Play Again", "আবার খেলুন"), fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)) {
                                Text(tr(language, "Back to Menu", "মেনুতে ফিরুন"))
                            }
                        }
                    }
                }
            } else {
                val q = questions[currentIndex]
                val options = if (language == AppLanguage.BN) q.optionsBn else q.optionsEn

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1f) / questions.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = GoldRoyal,
                            trackColor = EmeraldDeep
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${tr(language, q.categoryEn, q.categoryBn)} • ${currentIndex + 1}/${questions.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = OasisTeal
                        )
                    }

                    item {
                        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = tr(language, q.questionEn, q.questionBn),
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }

                    items(options.indices.toList()) { idx ->
                        val isCorrect = idx == q.correctIndex
                        val isSelected = idx == selectedOption
                        val borderCol = when {
                            !answered -> if (isSelected) GoldRoyal else GoldLight.copy(alpha = 0.25f)
                            isCorrect -> SuccessGreen
                            isSelected -> CrimsonAlert
                            else -> GoldLight.copy(alpha = 0.2f)
                        }
                        EmeraldGoldCard(
                            onClick = {
                                if (!answered) {
                                    selectedOption = idx
                                    answered = true
                                    if (isCorrect) score++
                                }
                            },
                            borderColor = borderCol,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${'A' + idx}. ${options[idx]}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = IvoryText
                                )
                            }
                        }
                    }

                    if (answered) {
                        item {
                            EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = if (selectedOption == q.correctIndex) {
                                            tr(language, "Correct!", "সঠিক উত্তর!")
                                        } else {
                                            tr(language, "Review Explanation", "সঠিক ব্যাখ্যা")
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selectedOption == q.correctIndex) SuccessGreen else GoldLight
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = tr(language, q.explanationEn, q.explanationBn),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryText
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${tr(language, "Reference", "সূত্র")}: ${q.reference}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OasisTeal
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            if (currentIndex < questions.lastIndex) {
                                                currentIndex++
                                                selectedOption = -1
                                                answered = false
                                            } else {
                                                finished = true
                                                onQuizCompleted(score, questions.size)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (currentIndex < questions.lastIndex) {
                                                tr(language, "Next Question", "পরবর্তী প্রশ্ন")
                                            } else {
                                                tr(language, "Finish & Claim Quiz XP", "সমাপ্ত করুন ও XP সংগ্রহ করুন")
                                            },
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
    }
}

@Composable
fun WuduLearningScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    val completedSteps = remember { mutableStateListOf<Int>() }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Wudu Learning Guide", "অজু শিক্ষা গাইড"),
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
                        Image(
                            painter = painterResource(id = R.drawable.img_wudu_courtyard),
                            contentDescription = "Courtyard Wudu Fountain",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = tr(language, "Step-by-Step Ablution (Wudu)", "ধাপে ধাপে অজু করার নিয়ম"),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldLight
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Follow these 8 authentic steps cleanly without wasting water.",
                                    "পানি অপচয় না করে নিচের ৮টি ধাপ অনুসরণ করে সুন্দরভাবে অজু সম্পন্ন করুন।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                        }
                    }
                }

                items(SeedIslamicCatalog.wuduSteps, key = { it.stepNumber }) { step ->
                    val checked = completedSteps.contains(step.stepNumber)
                    EmeraldGoldCard(
                        onClick = {
                            if (checked) completedSteps.remove(step.stepNumber) else completedSteps.add(step.stepNumber)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (checked) completedSteps.remove(step.stepNumber) else completedSteps.add(step.stepNumber)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = GoldRoyal, checkmarkColor = EmeraldDeep)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${step.stepNumber}. ${tr(language, step.titleEn, step.titleBn)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldLight
                                    )
                                    Surface(color = EmeraldDeep, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "${step.repetitions}x",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OasisTeal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = tr(language, step.instructionEn, step.instructionBn),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryText
                                )
                                if (!step.arabicPhrase.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = step.arabicPhrase,
                                        fontFamily = AmiriArabicFontFamily,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = GoldLight,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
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
fun SalahLearningScreen(
    language: AppLanguage,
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
                title = tr(language, "Salah Learning Guide", "সালাহ শিক্ষা গাইড"),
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
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = tr(language, "The Five Daily Prayers (Salah)", "দৈনিক পাঁচ ওয়াক্ত সালাহ"),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldLight
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Key postures: Niyyah & Takbir (Allahu Akbar) → Qiyam (Al-Fatihah) → Ruku → Sujood → Tashahhud → Salam.",
                                    "মূল ধাপ: নিয়ত ও তাকবির → কিয়াম (সূরা ফাতিহা) → রুকু → সিজদা → তাশাহহুদ → সালাম।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                        }
                    }
                }

                items(SeedIslamicCatalog.salahGuides, key = { it.id }) { prayer ->
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(language, prayer.nameEn, prayer.nameBn),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GoldLight
                                )
                                Text(
                                    text = prayer.nameArabic,
                                    fontFamily = AmiriArabicFontFamily,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldRoyal
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RakatChip("${prayer.fardRakats} Fard")
                                if (prayer.sunnahBefore > 0) RakatChip("${prayer.sunnahBefore} Sunnah Pre")
                                if (prayer.sunnahAfter > 0) RakatChip("${prayer.sunnahAfter} Sunnah Post")
                                if (prayer.witrRakats > 0) RakatChip("${prayer.witrRakats} Witr")
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${tr(language, "Window", "সময়")}: ${tr(language, prayer.timeWindowEn, prayer.timeWindowBn)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = OasisTeal
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr(language, prayer.stepsSummaryEn, prayer.stepsSummaryBn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RakatChip(text: String) {
    Surface(color = EmeraldDeep, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = GoldLight,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
