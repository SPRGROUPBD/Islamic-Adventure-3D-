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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.AppRoutes
import com.example.core.tr
import com.example.data.MissionEntity
import com.example.data.MissionProgressEntity
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistText
import com.example.ui.theme.OasisTeal
import com.example.ui.theme.SuccessGreen

@Composable
fun MissionsScreen(
    language: AppLanguage,
    missions: List<MissionEntity>,
    progressList: List<MissionProgressEntity>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onLaunchMission: (String) -> Unit
) {
    val activeMissions = missions.filter { it.isEnabled }
    val progressMap = progressList.associateBy { it.missionId }

    IslamicGeometricBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            IslamicTopBar(
                title = tr(language, "Mission Selection", "মিশন নির্বাচন"),
                language = language,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(activeMissions, key = { it.missionId }) { mission ->
                    val prog = progressMap[mission.missionId]
                    val current = prog?.currentCount ?: 0
                    val done = prog?.isCompleted == true
                    val ratio = if (mission.targetCount > 0) (current.toFloat() / mission.targetCount).coerceIn(0f, 1f) else 0f

                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (done) SuccessGreen.copy(alpha = 0.22f) else EmeraldDeep,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = mission.referenceText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (done) SuccessGreen else OasisTeal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (done) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = SuccessGreen)
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr(language, "Completed", "সম্পন্ন"), color = SuccessGreen, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = tr(language, mission.titleEn, mission.titleBn),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldLight
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr(language, mission.summaryEn, mission.summaryBn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText
                            )

                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (done) SuccessGreen else GoldRoyal,
                                trackColor = EmeraldDeep
                            )
                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$current / ${mission.targetCount} • +${mission.rewardXp} XP • +${mission.rewardCoins} ${tr(language, "Coins", "কয়েন")}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MistText
                                )
                                Button(
                                    onClick = {
                                        val dest = if (mission.category == "QUIZ") AppRoutes.ISLAMIC_QUIZ else AppRoutes.WORLD_3D
                                        onLaunchMission(dest)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (mission.category == "QUIZ") tr(language, "Start Quiz", "কুইজ") else tr(language, "Play 3D", "৩ডি খেলুন"),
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
