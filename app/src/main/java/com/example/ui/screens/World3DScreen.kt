package com.example.ui.screens

import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.audio.GameAudioManager
import com.example.core.AppLanguage
import com.example.core.GamePreferences
import com.example.core.GraphicsProfile
import com.example.core.tr
import com.example.data.SeedIslamicCatalog
import com.example.ui.components.EmeraldGoldCard
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldElevated
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MistText
import com.example.ui.theme.OasisTeal
import com.example.world3d.DesertWorldController
import com.example.world3d.DesertWorldRenderer
import com.example.world3d.WorldHudSnapshot
import kotlin.math.hypot

@Composable
fun World3DScreen(
    controller: DesertWorldController,
    hudState: WorldHudSnapshot,
    prefs: GamePreferences,
    audioManager: GameAudioManager,
    activePillarId: Int?,
    showGeckoHadithModal: Boolean,
    onDismissPillarModal: () -> Unit,
    onDismissGeckoModal: () -> Unit,
    onOpenGeckoHadithModal: () -> Unit,
    onOpenMissions: () -> Unit,
    onGraphicsChanged: (GraphicsProfile) -> Unit,
    onUpdateVolumes: (Float, Float, Float, Float, Float) -> Unit,
    onExitWorld: () -> Unit
) {
    val lang = prefs.language
    var glSurfaceView by remember { mutableStateOf<GLSurfaceView?>(null) }

    LaunchedEffect(Unit) {
        audioManager.startAmbientWindIfAllowed()
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> glSurfaceView?.onResume()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> glSurfaceView?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioManager.stopAmbientWind()
        }
    }

    BackHandler {
        if (hudState.isPaused) {
            controller.setPaused(false)
        } else {
            controller.setPaused(true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live OpenGL ES 3D Viewport
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(DesertWorldRenderer(controller))
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glSurfaceView = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Right-half Camera Orbit Drag & Tap-to-Seal 3D Gecko layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        controller.addCameraDrag(dragAmount.x, dragAmount.y)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        controller.requestTapAt(offset.x, offset.y)
                    }
                }
        )

        // 3. Top Gameplay HUD Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = EmeraldDeep.copy(alpha = 0.84f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = tr(lang, hudState.zoneNameEn, hudState.zoneNameBn),
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldLight
                        )
                        Text(
                            text = "${formatTimeOfDayLabel(hudState.timeOfDayHours, lang)} • ${hudState.fps} FPS • ${hudState.graphicsProfile.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistText
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onOpenGeckoHadithModal,
                        color = EmeraldDeep.copy(alpha = 0.84f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = "Hadith Info", tint = OasisTeal, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${hudState.geckosCleared}/${hudState.totalGeckos}",
                                style = MaterialTheme.typography.labelLarge,
                                color = IvoryText
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenMissions,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(EmeraldDeep.copy(alpha = 0.86f))
                            .testTag("hud_missions_button")
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = "Missions", tint = GoldLight)
                    }

                    IconButton(
                        onClick = { controller.setPaused(true) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(EmeraldDeep.copy(alpha = 0.86f))
                            .testTag("hud_pause_button")
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = GoldLight)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Ibrahim Pillar progress pill
            Surface(
                color = EmeraldDeep.copy(alpha = 0.78f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = tr(
                        lang,
                        "Ibrahim (AS) Pillars: ${hudState.discoveredPillars.size}/4 • Tap geckos directly or drag to orbit camera",
                        "ইব্রাহীম (আ.) স্তম্ভ: ${hudState.discoveredPillars.size}/৪ • টিকটিকিতে ট্যাপ করুন অথবা ক্যামেরা ঘোরান"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // 4. Bottom Controls: Virtual Joystick (left) + Context Interact & Jump (right)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            VirtualJoystick(
                onMove = { x, y ->
                    controller.moveX = x
                    controller.moveY = y
                }
            )

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                hudState.nearbyInteractable?.let { nearby ->
                    Button(
                        onClick = { controller.requestInteract() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldRoyal,
                            contentColor = EmeraldDeep
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("hud_interact_button")
                    ) {
                        Icon(Icons.Default.TouchApp, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tr(lang, nearby.labelEn, nearby.labelBn),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                FloatingActionButton(
                    onClick = { controller.requestJump() },
                    containerColor = EmeraldElevated,
                    contentColor = GoldLight,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(62.dp)
                        .testTag("hud_jump_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Jump")
                        Text(tr(lang, "JUMP", "লাফ"), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // 5. Pause Menu Overlay
        if (hudState.isPaused) {
            PauseMenuDialog(
                lang = lang,
                hudState = hudState,
                prefs = prefs,
                onResume = { controller.setPaused(false) },
                onTimeChanged = {
                    controller.setAutoCycle(false)
                    controller.setTimeOfDay(it)
                },
                onAutoCycleChanged = { controller.setAutoCycle(it) },
                onGraphicsChanged = onGraphicsChanged,
                onUpdateVolumes = onUpdateVolumes,
                onExitWorld = {
                    controller.setPaused(false)
                    onExitWorld()
                }
            )
        }

        // 6. Prophet Ibrahim (AS) Historical Pillar Modal
        if (activePillarId != null) {
            val pillar = SeedIslamicCatalog.ibrahimLorePillars.firstOrNull { it.id == activePillarId }
            if (pillar != null) {
                Dialog(onDismissRequest = onDismissPillarModal) {
                    EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ibrahim_sanctuary),
                                contentDescription = "Symbolic Sanctuary",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = tr(lang, pillar.titleEn, pillar.titleBn),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldLight
                            )
                            Text(
                                text = pillar.quranRef,
                                style = MaterialTheme.typography.labelSmall,
                                color = OasisTeal
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = EmeraldDeep,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = pillar.arabicAyah,
                                        fontFamily = AmiriArabicFontFamily,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GoldLight,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = tr(lang, pillar.quranTextEn, pillar.quranTextBn),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = IvoryText
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = tr(lang, pillar.commentaryEn, pillar.commentaryBn),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistText
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onDismissPillarModal,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep)
                            ) {
                                Text(tr(lang, "Continue Exploring", "অন্বেষণ চালিয়ে যান"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 7. Gecko Challenge Educational Hadith Panel (Sahih Muslim 2240a)
        if (showGeckoHadithModal) {
            val hadith = SeedIslamicCatalog.hadiths.first { it.id == "muslim_2240a" }
            Dialog(onDismissRequest = onDismissGeckoModal) {
                EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Book, contentDescription = null, tint = GoldLight)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr(lang, "Hadith Reference — Sahih Muslim 2240a", "হাদিস তথ্য — সহীহ মুসলিম ২২৪০ক"),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldLight
                            )
                        }
                        Spacer(Modifier.height(10.dp))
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
                            text = tr(lang, hadith.english, hadith.bengali),
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = EmeraldDeep,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tr(
                                    lang,
                                    hadith.educationalNoteEn ?: "",
                                    hadith.educationalNoteBn ?: ""
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = OasisTeal,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onDismissGeckoModal,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep)
                        ) {
                            Text(tr(lang, "Understood", "বুঝেছি"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 115f

    Box(
        modifier = Modifier
            .size(132.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val candidate = knobOffset + dragAmount
                    val dist = hypot(candidate.x, candidate.y)
                    val clamped = if (dist > maxRadiusPx) {
                        Offset(candidate.x * maxRadiusPx / dist, candidate.y * maxRadiusPx / dist)
                    } else candidate
                    knobOffset = clamped
                    onMove(clamped.x / maxRadiusPx, -clamped.y / maxRadiusPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = EmeraldDeep.copy(alpha = 0.65f),
                radius = size.minDimension * 0.48f
            )
            drawCircle(
                color = GoldRoyal.copy(alpha = 0.55f),
                radius = size.minDimension * 0.48f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = GoldLight.copy(alpha = 0.88f),
                radius = size.minDimension * 0.19f,
                center = center + knobOffset
            )
        }
    }
}

@Composable
private fun PauseMenuDialog(
    lang: AppLanguage,
    hudState: WorldHudSnapshot,
    prefs: GamePreferences,
    onResume: () -> Unit,
    onTimeChanged: (Float) -> Unit,
    onAutoCycleChanged: (Boolean) -> Unit,
    onGraphicsChanged: (GraphicsProfile) -> Unit,
    onUpdateVolumes: (Float, Float, Float, Float, Float) -> Unit,
    onExitWorld: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        EmeraldGoldCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr(lang, "Game Paused", "গেম বিরতি"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldLight
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr(lang, "Auto Day/Night Cycle", "স্বয়ংক্রিয় দিন/রাত চক্র"), color = IvoryText)
                    Switch(checked = hudState.autoCycle, onCheckedChange = onAutoCycleChanged)
                }

                Column {
                    Text(
                        text = "${tr(lang, "Sky Time", "আকাশের সময়")}: ${formatTimeOfDayLabel(hudState.timeOfDayHours, lang)}",
                        color = MistText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = hudState.timeOfDayHours,
                        onValueChange = onTimeChanged,
                        valueRange = 0f..24f,
                        colors = SliderDefaults.colors(thumbColor = GoldRoyal, activeTrackColor = GoldRoyal)
                    )
                }

                Text(tr(lang, "Graphics Quality", "গ্রাফিক্স মান"), color = IvoryText, style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    GraphicsProfile.entries.forEachIndexed { idx, profile ->
                        SegmentedButton(
                            selected = hudState.graphicsProfile == profile,
                            onClick = { onGraphicsChanged(profile) },
                            shape = SegmentedButtonDefaults.itemShape(idx, GraphicsProfile.entries.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = GoldRoyal,
                                activeContentColor = EmeraldDeep,
                                inactiveContainerColor = EmeraldDeep,
                                inactiveContentColor = IvoryText
                            )
                        ) {
                            Text(profile.name, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                var masterVol by remember { mutableFloatStateOf(prefs.masterVolume) }
                Column {
                    Text(
                        text = "${tr(lang, "Master Volume", "মাস্টার ভলিউম")}: ${(masterVol * 100).toInt()}%",
                        color = MistText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = masterVol,
                        onValueChange = {
                            masterVol = it
                            onUpdateVolumes(it, prefs.musicVolume, prefs.sfxVolume, prefs.quranVolume, prefs.adhanVolume)
                        },
                        colors = SliderDefaults.colors(thumbColor = GoldRoyal, activeTrackColor = GoldRoyal)
                    )
                }

                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal, contentColor = EmeraldDeep)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Resume Adventure", "অভিযান চালিয়ে যান"), fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onExitWorld,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                ) {
                    Text(tr(lang, "Return to Main Menu", "মূল মেনুতে ফিরুন"))
                }
            }
        }
    }
}

private fun formatTimeOfDayLabel(hours: Float, lang: AppLanguage): String {
    return when {
        hours < 5f || hours >= 20f -> tr(lang, "Starry Night", "তারাময় রাত")
        hours < 7.5f -> tr(lang, "Fajr Dawn", "ফজরের ভোর")
        hours < 15.5f -> tr(lang, "Desert Day", "মরু-দুপুর")
        hours < 18.2f -> tr(lang, "Golden Asr", "সোনালি আসর")
        else -> tr(lang, "Maghrib Dusk", "মাগরিবের সন্ধ্যা")
    }
}
