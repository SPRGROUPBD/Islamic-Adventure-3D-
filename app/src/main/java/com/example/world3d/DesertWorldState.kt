package com.example.world3d

import com.example.core.GraphicsProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicReference

enum class InteractableType {
    IBRAHIM_PILLAR_1,
    IBRAHIM_PILLAR_2,
    IBRAHIM_PILLAR_3,
    IBRAHIM_PILLAR_4,
    MOSQUE_STATION,
    OASIS_WUDU_STATION,
    GECKO_TARGET
}

data class NearbyInteractable(
    val type: InteractableType,
    val labelEn: String,
    val labelBn: String,
    val targetIndex: Int = 0
)

data class WorldHudSnapshot(
    val timeOfDayHours: Float = 16.5f, // Golden Asr default
    val autoCycle: Boolean = true,
    val graphicsProfile: GraphicsProfile = GraphicsProfile.MEDIUM,
    val isPaused: Boolean = false,
    val nearbyInteractable: NearbyInteractable? = null,
    val geckosCleared: Int = 0,
    val totalGeckos: Int = 5,
    val discoveredPillars: Set<Int> = emptySet(),
    val visitedMosque: Boolean = false,
    val visitedOasis: Boolean = false,
    val playerHeadingDeg: Float = 0f,
    val fps: Int = 60,
    val zoneNameEn: String = "Ancient Village Courtyard",
    val zoneNameBn: String = "প্রাচীন মরু-গ্রামের প্রাঙ্গণ"
)

sealed class WorldEvent {
    data class PillarInteracted(val pillarId: Int) : WorldEvent()
    data class GeckoSealed(val clearedCount: Int, val totalCount: Int) : WorldEvent()
    data object MosqueVisited : WorldEvent()
    data object OasisVisited : WorldEvent()
    data object FootstepTick : WorldEvent()
}

class DesertWorldController {
    @Volatile var moveX: Float = 0f
    @Volatile var moveY: Float = 0f
    @Volatile private var pendingYawDelta: Float = 0f
    @Volatile private var pendingPitchDelta: Float = 0f
    @Volatile private var pendingJump: Boolean = false
    @Volatile private var pendingInteract: Boolean = false
    @Volatile private var pendingTapScreen: Pair<Float, Float>? = null

    private val _hudState = MutableStateFlow(WorldHudSnapshot())
    val hudState: StateFlow<WorldHudSnapshot> = _hudState.asStateFlow()

    private val listenerRef = AtomicReference<((WorldEvent) -> Unit)?>(null)

    fun setEventListener(listener: ((WorldEvent) -> Unit)?) {
        listenerRef.set(listener)
    }

    fun emitEvent(event: WorldEvent) {
        listenerRef.get()?.invoke(event)
    }

    fun addCameraDrag(dx: Float, dy: Float) {
        pendingYawDelta += dx * 0.25f
        pendingPitchDelta += dy * 0.18f
    }

    fun consumeCameraDelta(): Pair<Float, Float> {
        val dx = pendingYawDelta
        val dy = pendingPitchDelta
        pendingYawDelta = 0f
        pendingPitchDelta = 0f
        return dx to dy
    }

    fun requestJump() {
        pendingJump = true
    }

    fun consumeJump(): Boolean {
        val j = pendingJump
        pendingJump = false
        return j
    }

    fun requestInteract() {
        pendingInteract = true
    }

    fun consumeInteract(): Boolean {
        val i = pendingInteract
        pendingInteract = false
        return i
    }

    fun requestTapAt(x: Float, y: Float) {
        pendingTapScreen = x to y
    }

    fun consumeTap(): Pair<Float, Float>? {
        val t = pendingTapScreen
        pendingTapScreen = null
        return t
    }

    fun setPaused(paused: Boolean) {
        _hudState.update { it.copy(isPaused = paused) }
    }

    fun setTimeOfDay(hours: Float) {
        _hudState.update { it.copy(timeOfDayHours = hours.coerceIn(0f, 24f)) }
    }

    fun setAutoCycle(enabled: Boolean) {
        _hudState.update { it.copy(autoCycle = enabled) }
    }

    fun setGraphicsProfile(profile: GraphicsProfile) {
        _hudState.update { it.copy(graphicsProfile = profile) }
    }

    fun updateFromRenderer(transform: (WorldHudSnapshot) -> WorldHudSnapshot) {
        _hudState.update(transform)
    }
}
