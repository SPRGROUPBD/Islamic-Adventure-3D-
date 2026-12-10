package com.example.world3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.core.GraphicsProfile
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class DesertWorldRenderer(
    private val controller: DesertWorldController
) : GLSurfaceView.Renderer {

    private var program = 0
    private var aPosLoc = 0
    private var aNormLoc = 0
    private var aColorLoc = 0
    private var uMvpLoc = 0
    private var uModelLoc = 0
    private var uLightDirLoc = 0
    private var uSunColorLoc = 0
    private var uAmbientColorLoc = 0
    private var uFogColorLoc = 0
    private var uFogDensityLoc = 0

    // Static world meshes
    private lateinit var terrainMesh: MeshData
    private lateinit var architectureMesh: MeshData
    private lateinit var foliageAndMountainsMesh: MeshData
    private lateinit var mosqueMesh: MeshData

    // Dynamic meshes
    private lateinit var fireOuterMesh: MeshData
    private lateinit var fireInnerMesh: MeshData
    private lateinit var sanctuaryAuraMesh: MeshData
    private lateinit var pillarCrystalMesh: MeshData
    private lateinit var geckoMesh: MeshData
    private lateinit var sparkleRingMesh: MeshData
    private lateinit var avatarTorsoHeadMesh: MeshData
    private lateinit var avatarLimbMesh: MeshData
    private lateinit var oasisWaterMesh: MeshData

    // Matrices
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val invVpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var viewportW = 1
    private var viewportH = 1

    // Player & Camera state
    private var playerX = 0f
    private var playerY = 0f
    private var playerZ = 14f
    private var playerVelX = 0f
    private var playerVelZ = 0f
    private var playerVelY = 0f
    private var playerYawDeg = 180f
    private var walkCycle = 0f
    private var isGrounded = true
    private var footstepAccum = 0f

    private var camYawDeg = 0f
    private var camPitchDeg = 22f
    private var smoothCamX = 0f
    private var smoothCamY = 4.2f
    private var smoothCamZ = 21.5f
    private val camDistance = 7.5f

    // World interactables
    private data class PillarNode(val id: Int, val x: Float, val z: Float, var discovered: Boolean = false)
    private val pillars = listOf(
        PillarNode(1, -6.5f, -3.5f),
        PillarNode(2, 6.5f, -3.5f),
        PillarNode(3, -6.5f, -15.5f),
        PillarNode(4, 6.5f, -15.5f)
    )

    private data class GeckoActor(
        val index: Int,
        val anchorX: Float,
        val anchorZ: Float,
        val radius: Float,
        val speed: Float,
        var phase: Float,
        var x: Float = anchorX,
        var z: Float = anchorZ,
        var headingDeg: Float = 0f,
        var cleared: Boolean = false,
        var sealTimer: Float = 0f
    )

    private val geckos = listOf(
        GeckoActor(0, -10.5f, 6.0f, 2.2f, 1.1f, 0.2f),
        GeckoActor(1, 10.5f, 5.5f, 2.5f, 1.3f, 1.7f),
        GeckoActor(2, -12.0f, -10.0f, 2.0f, 1.2f, 2.9f),
        GeckoActor(3, 11.5f, -11.5f, 2.3f, 1.0f, 4.1f),
        GeckoActor(4, 0.0f, 3.0f, 2.8f, 1.4f, 5.2f)
    )

    private val mosquePos = Vec3(-17f, 0f, 0f)
    private val oasisPos = Vec3(16f, 0f, 3f)
    private val sanctuaryCenter = Vec3(0f, 0f, -9.5f)

    private val colliders = listOf(
        // Mosque main building
        Aabb2D(-22.5f, -13.5f, -4.5f, 4.5f, 7f),
        // Sandstone village houses
        Aabb2D(-17.5f, -11.5f, 10.5f, 15.5f, 4f),
        Aabb2D(11.5f, 17.5f, 10.5f, 15.5f, 4f),
        Aabb2D(-18.5f, -12.5f, -17.5f, -12.5f, 4.2f),
        Aabb2D(12.5f, 18.5f, -17.5f, -12.5f, 4.2f),
        // Fire hearth center
        Aabb2D(-1.9f, 1.9f, -11.4f, -7.6f, 1.6f)
    )

    private var lastFrameNanos = System.nanoTime()
    private var elapsedAnim = 0f
    private var fpsAccumTime = 0f
    private var fpsFrames = 0
    private var currentFps = 60

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        program = buildShaderProgram()
        aPosLoc = GLES20.glGetAttribLocation(program, "aPosition")
        aNormLoc = GLES20.glGetAttribLocation(program, "aNormal")
        aColorLoc = GLES20.glGetAttribLocation(program, "aColor")
        uMvpLoc = GLES20.glGetUniformLocation(program, "uMvpMatrix")
        uModelLoc = GLES20.glGetUniformLocation(program, "uModelMatrix")
        uLightDirLoc = GLES20.glGetUniformLocation(program, "uLightDir")
        uSunColorLoc = GLES20.glGetUniformLocation(program, "uSunColor")
        uAmbientColorLoc = GLES20.glGetUniformLocation(program, "uAmbientColor")
        uFogColorLoc = GLES20.glGetUniformLocation(program, "uFogColor")
        uFogDensityLoc = GLES20.glGetUniformLocation(program, "uFogDensity")

        buildStaticWorldMeshes()
        buildDynamicMeshes()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportW = width.coerceAtLeast(1)
        viewportH = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportW, viewportH)
        val ratio = viewportW.toFloat() / viewportH.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 56f, ratio, 0.25f, 140f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNanos) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastFrameNanos = now

        val hud = controller.hudState.value
        if (!hud.isPaused) {
            elapsedAnim += dt
            updateSimulation(dt, hud)
        }

        // FPS counter
        fpsAccumTime += dt
        fpsFrames++
        if (fpsAccumTime >= 0.6f) {
            currentFps = (fpsFrames / fpsAccumTime).toInt().coerceIn(1, 120)
            fpsAccumTime = 0f
            fpsFrames = 0
            controller.updateFromRenderer { it.copy(fps = currentFps) }
        }

        val skyTime = controller.hudState.value.timeOfDayHours
        val lighting = computeLightingForTime(skyTime)

        GLES20.glClearColor(lighting.skyR, lighting.skyG, lighting.skyB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Camera position with collision/obstruction clamping
        val yawRad = Math.toRadians(camYawDeg.toDouble()).toFloat()
        val pitchRad = Math.toRadians(camPitchDeg.toDouble()).toFloat()
        val horizDist = camDistance * cos(pitchRad)
        var camX = playerX - sin(yawRad) * horizDist
        var camZ = playerZ + cos(yawRad) * horizDist
        var camY = (playerY + 1.4f + camDistance * sin(pitchRad)).coerceAtLeast(0.9f)

        // Camera obstruction handling: pull camera inward if intersecting a building
        for (box in colliders) {
            if (camX > box.minX - 0.5f && camX < box.maxX + 0.5f &&
                camZ > box.minZ - 0.5f && camZ < box.maxZ + 0.5f &&
                camY < box.height + 0.5f
            ) {
                camX = playerX - sin(yawRad) * 2.8f
                camZ = playerZ + cos(yawRad) * 2.8f
                camY = (playerY + 3.2f).coerceAtLeast(camY)
            }
        }

        val camLerp = (dt * 12f).coerceIn(0.05f, 1f)
        smoothCamX += (camX - smoothCamX) * camLerp
        smoothCamY += (camY - smoothCamY) * camLerp
        smoothCamZ += (camZ - smoothCamZ) * camLerp

        Matrix.setLookAtM(
            viewMatrix, 0,
            smoothCamX, smoothCamY, smoothCamZ,
            playerX, playerY + 1.15f, playerZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        Matrix.invertM(invVpMatrix, 0, vpMatrix, 0)

        // Handle tap-to-seal 3D gecko ray picking
        controller.consumeTap()?.let { (tx, ty) ->
            handleWorldTap(tx, ty)
        }

        GLES20.glUseProgram(program)
        GLES20.glUniform3f(uLightDirLoc, lighting.lightDirX, lighting.lightDirY, lighting.lightDirZ)
        GLES20.glUniform3f(uSunColorLoc, lighting.sunR, lighting.sunG, lighting.sunB)
        GLES20.glUniform3f(uAmbientColorLoc, lighting.ambR, lighting.ambG, lighting.ambB)
        GLES20.glUniform3f(uFogColorLoc, lighting.skyR, lighting.skyG, lighting.skyB)
        val fogDensity = when (hud.graphicsProfile) {
            GraphicsProfile.LOW -> 0.015f
            GraphicsProfile.MEDIUM -> 0.011f
            GraphicsProfile.HIGH -> 0.0085f
        }
        GLES20.glUniform1f(uFogDensityLoc, fogDensity)

        // Draw static world
        Matrix.setIdentityM(modelMatrix, 0)
        drawMesh(terrainMesh, modelMatrix)
        drawMesh(architectureMesh, modelMatrix)
        drawMesh(foliageAndMountainsMesh, modelMatrix)
        drawMesh(mosqueMesh, modelMatrix)

        // Draw animated oasis water shimmer
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, oasisPos.x, 0.08f + sin(elapsedAnim * 2.5f) * 0.025f, oasisPos.z)
        drawMesh(oasisWaterMesh, modelMatrix)

        // Draw Ibrahim Sanctuary aura & symbolic flame
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, sanctuaryCenter.x, 0.1f, sanctuaryCenter.z)
        val auraScale = 1f + sin(elapsedAnim * 2.0f) * 0.04f
        Matrix.scaleM(modelMatrix, 0, auraScale, 1f, auraScale)
        drawMesh(sanctuaryAuraMesh, modelMatrix)

        // Outer & inner symbolic fire cones
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, sanctuaryCenter.x, 0.55f, sanctuaryCenter.z)
        Matrix.rotateM(modelMatrix, 0, elapsedAnim * 38f, 0f, 1f, 0f)
        val flameScaleY = 0.92f + sin(elapsedAnim * 7.5f) * 0.14f
        Matrix.scaleM(modelMatrix, 0, 1f, flameScaleY, 1f)
        drawMesh(fireOuterMesh, modelMatrix)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, sanctuaryCenter.x, 0.55f, sanctuaryCenter.z)
        Matrix.rotateM(modelMatrix, 0, -elapsedAnim * 55f, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, 0.72f, 0.85f + cos(elapsedAnim * 9f) * 0.16f, 0.72f)
        drawMesh(fireInnerMesh, modelMatrix)

        // Draw 4 Storytelling Pillars' floating golden emblems
        for (p in pillars) {
            Matrix.setIdentityM(modelMatrix, 0)
            val bob = sin(elapsedAnim * 2.6f + p.id) * 0.16f
            Matrix.translateM(modelMatrix, 0, p.x, 2.35f + bob, p.z)
            Matrix.rotateM(modelMatrix, 0, elapsedAnim * 45f + p.id * 35f, 0f, 1f, 0f)
            val s = if (p.discovered) 0.65f else 1.0f
            Matrix.scaleM(modelMatrix, 0, s, s, s)
            drawMesh(pillarCrystalMesh, modelMatrix)
        }

        // Draw 3D Geckos & golden seal sparkle rings
        for (g in geckos) {
            if (!g.cleared) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, g.x, 0.14f, g.z)
                Matrix.rotateM(modelMatrix, 0, g.headingDeg, 0f, 1f, 0f)
                val wiggle = sin(elapsedAnim * 12f + g.phase) * 6f
                Matrix.rotateM(modelMatrix, 0, wiggle, 0f, 1f, 0f)
                drawMesh(geckoMesh, modelMatrix)
            } else if (g.sealTimer > 0f) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, g.x, 0.3f + (1f - g.sealTimer) * 1.4f, g.z)
                val ringScale = 1f + (1f - g.sealTimer) * 1.8f
                Matrix.scaleM(modelMatrix, 0, ringScale, ringScale, ringScale)
                Matrix.rotateM(modelMatrix, 0, elapsedAnim * 180f, 0f, 1f, 0f)
                drawMesh(sparkleRingMesh, modelMatrix)
            }
        }

        // Draw Third-Person Explorer Avatar (player traveler)
        drawPlayerAvatar()
    }

    private fun drawPlayerAvatar() {
        // Torso & Turbaned Head
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, playerX, playerY, playerZ)
        Matrix.rotateM(modelMatrix, 0, playerYawDeg, 0f, 1f, 0f)
        drawMesh(avatarTorsoHeadMesh, modelMatrix)

        // Animated legs
        val swing = sin(walkCycle) * 28f
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, playerX, playerY + 0.55f, playerZ)
        Matrix.rotateM(modelMatrix, 0, playerYawDeg, 0f, 1f, 0f)
        Matrix.translateM(modelMatrix, 0, -0.14f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, swing, 1f, 0f, 0f)
        drawMesh(avatarLimbMesh, modelMatrix)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, playerX, playerY + 0.55f, playerZ)
        Matrix.rotateM(modelMatrix, 0, playerYawDeg, 0f, 1f, 0f)
        Matrix.translateM(modelMatrix, 0, 0.14f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, -swing, 1f, 0f, 0f)
        drawMesh(avatarLimbMesh, modelMatrix)
    }

    private fun updateSimulation(dt: Float, hud: WorldHudSnapshot) {
        // Day/night progression
        if (hud.autoCycle) {
            val nextTime = (hud.timeOfDayHours + dt * 0.12f) % 24f
            controller.updateFromRenderer { it.copy(timeOfDayHours = nextTime) }
        }

        // Camera drag
        val (dYaw, dPitch) = controller.consumeCameraDelta()
        camYawDeg = (camYawDeg + dYaw) % 360f
        camPitchDeg = (camPitchDeg + dPitch).coerceIn(8f, 52f)

        // Movement relative to camera yaw with smooth acceleration/deceleration
        val jx = controller.moveX.coerceIn(-1f, 1f)
        val jy = controller.moveY.coerceIn(-1f, 1f)
        val mag = sqrt(jx * jx + jy * jy)
        var targetVx = 0f
        var targetVz = 0f
        if (mag > 0.08f) {
            val speed = 6.4f
            val camRad = Math.toRadians(camYawDeg.toDouble()).toFloat()
            val forwardX = sin(camRad)
            val forwardZ = -cos(camRad)
            val rightX = cos(camRad)
            val rightZ = sin(camRad)

            val moveDirX = rightX * jx + forwardX * jy
            val moveDirZ = rightZ * jx + forwardZ * jy
            val normLen = sqrt(moveDirX * moveDirX + moveDirZ * moveDirZ).coerceAtLeast(1e-4f)
            targetVx = (moveDirX / normLen) * speed * mag.coerceAtMost(1f)
            targetVz = (moveDirZ / normLen) * speed * mag.coerceAtMost(1f)
        }

        val accelLerp = (dt * 14f).coerceIn(0.05f, 1f)
        playerVelX += (targetVx - playerVelX) * accelLerp
        playerVelZ += (targetVz - playerVelZ) * accelLerp

        val actualSpeed = sqrt(playerVelX * playerVelX + playerVelZ * playerVelZ)
        if (actualSpeed > 0.12f) {
            tryMovePlayer(playerVelX * dt, playerVelZ * dt)
            val targetYaw = Math.toDegrees(atan2(playerVelX.toDouble(), playerVelZ.toDouble())).toFloat()
            var yawDiff = targetYaw - playerYawDeg
            if (yawDiff > 180f) yawDiff -= 360f
            if (yawDiff < -180f) yawDiff += 360f
            playerYawDeg += yawDiff * (dt * 12f).coerceIn(0.05f, 1f)
            walkCycle += dt * (6f + actualSpeed * 0.9f)
            footstepAccum += dt
            if (isGrounded && footstepAccum > 0.42f) {
                footstepAccum = 0f
                controller.emitEvent(WorldEvent.FootstepTick)
            }
        } else {
            walkCycle = 0f
        }

        // Jump physics
        if (controller.consumeJump() && isGrounded) {
            playerVelY = 6.8f
            isGrounded = false
        }
        if (!isGrounded) {
            playerVelY -= 18.5f * dt
            playerY += playerVelY * dt
            if (playerY <= 0f) {
                playerY = 0f
                playerVelY = 0f
                isGrounded = true
            }
        }

        // Update Geckos
        for (g in geckos) {
            if (!g.cleared) {
                val angle = elapsedAnim * g.speed + g.phase
                val nextX = g.anchorX + cos(angle) * g.radius
                val nextZ = g.anchorZ + sin(angle * 1.3f) * g.radius * 0.7f
                g.headingDeg = Math.toDegrees(atan2((nextX - g.x).toDouble(), (nextZ - g.z).toDouble())).toFloat()
                g.x = nextX
                g.z = nextZ
            } else if (g.sealTimer > 0f) {
                g.sealTimer = (g.sealTimer - dt * 1.4f).coerceAtLeast(0f)
            }
        }

        // Determine nearest interactable
        val nearby = findNearestInteractable()
        val (zoneEn, zoneBn) = resolveZoneName()
        controller.updateFromRenderer {
            it.copy(
                nearbyInteractable = nearby,
                playerHeadingDeg = (camYawDeg + 360f) % 360f,
                zoneNameEn = zoneEn,
                zoneNameBn = zoneBn
            )
        }

        if (controller.consumeInteract() && nearby != null) {
            triggerInteractable(nearby)
        }
    }

    private fun tryMovePlayer(dx: Float, dz: Float) {
        val nextX = (playerX + dx).coerceIn(-25f, 25f)
        val nextZ = (playerZ + dz).coerceIn(-25f, 25f)
        val r = 0.55f

        var blockedX = false
        var blockedZ = false
        for (box in colliders) {
            if (nextX + r > box.minX && nextX - r < box.maxX && playerZ + r > box.minZ && playerZ - r < box.maxZ) {
                blockedX = true
            }
            if (playerX + r > box.minX && playerX - r < box.maxX && nextZ + r > box.minZ && nextZ - r < box.maxZ) {
                blockedZ = true
            }
        }
        if (!blockedX) playerX = nextX
        if (!blockedZ) playerZ = nextZ
    }

    private fun handleWorldTap(touchX: Float, touchY: Float) {
        val (origin, dir) = screenPointToWorldRay(touchX, touchY, viewportW, viewportH, invVpMatrix) ?: return
        for (g in geckos) {
            if (!g.cleared) {
                val center = Vec3(g.x, 0.35f, g.z)
                if (rayIntersectsSphere(origin, dir, center, 1.35f)) {
                    sealGecko(g)
                    return
                }
            }
        }
    }

    private fun sealGecko(g: GeckoActor) {
        if (g.cleared) return
        g.cleared = true
        g.sealTimer = 1.0f
        val clearedCount = geckos.count { it.cleared }
        controller.updateFromRenderer { it.copy(geckosCleared = clearedCount) }
        controller.emitEvent(WorldEvent.GeckoSealed(clearedCount, geckos.size))
    }

    private fun triggerInteractable(nearby: NearbyInteractable) {
        when (nearby.type) {
            InteractableType.IBRAHIM_PILLAR_1,
            InteractableType.IBRAHIM_PILLAR_2,
            InteractableType.IBRAHIM_PILLAR_3,
            InteractableType.IBRAHIM_PILLAR_4 -> {
                val p = pillars.first { it.id == nearby.targetIndex }
                p.discovered = true
                val discoveredIds = pillars.filter { it.discovered }.map { it.id }.toSet()
                controller.updateFromRenderer { it.copy(discoveredPillars = discoveredIds) }
                controller.emitEvent(WorldEvent.PillarInteracted(p.id))
            }
            InteractableType.MOSQUE_STATION -> {
                controller.updateFromRenderer { it.copy(visitedMosque = true) }
                controller.emitEvent(WorldEvent.MosqueVisited)
            }
            InteractableType.OASIS_WUDU_STATION -> {
                controller.updateFromRenderer { it.copy(visitedOasis = true) }
                controller.emitEvent(WorldEvent.OasisVisited)
            }
            InteractableType.GECKO_TARGET -> {
                geckos.firstOrNull { it.index == nearby.targetIndex }?.let { sealGecko(it) }
            }
        }
    }

    private fun findNearestInteractable(): NearbyInteractable? {
        for (p in pillars) {
            val d = dist2D(playerX, playerZ, p.x, p.z)
            if (d < 3.2f) {
                val type = when (p.id) {
                    1 -> InteractableType.IBRAHIM_PILLAR_1
                    2 -> InteractableType.IBRAHIM_PILLAR_2
                    3 -> InteractableType.IBRAHIM_PILLAR_3
                    else -> InteractableType.IBRAHIM_PILLAR_4
                }
                return NearbyInteractable(
                    type = type,
                    labelEn = "Read Ibrahim (AS) Pillar ${p.id}",
                    labelBn = "ইব্রাহীম (আ.) স্তম্ভ ${p.id} পড়ুন",
                    targetIndex = p.id
                )
            }
        }
        for (g in geckos) {
            if (!g.cleared && dist2D(playerX, playerZ, g.x, g.z) < 3.4f) {
                return NearbyInteractable(
                    type = InteractableType.GECKO_TARGET,
                    labelEn = "Seal Gecko (Tap or Interact)",
                    labelBn = "টিকটিকি চিহ্নিত করুন",
                    targetIndex = g.index
                )
            }
        }
        if (dist2D(playerX, playerZ, mosquePos.x + 4.5f, mosquePos.z) < 4.5f) {
            return NearbyInteractable(
                type = InteractableType.MOSQUE_STATION,
                labelEn = "Enter Mosque & Salah Guide",
                labelBn = "মসজিদ ও সালাহ গাইড"
            )
        }
        if (dist2D(playerX, playerZ, oasisPos.x, oasisPos.z) < 4.4f) {
            return NearbyInteractable(
                type = InteractableType.OASIS_WUDU_STATION,
                labelEn = "Oasis Fountain & Wudu Guide",
                labelBn = "মরূদ্যান ও অজু শিক্ষা"
            )
        }
        return null
    }

    private fun resolveZoneName(): Pair<String, String> {
        return when {
            dist2D(playerX, playerZ, sanctuaryCenter.x, sanctuaryCenter.z) < 9.5f ->
                "Historical Sanctuary Courtyard" to "ঐতিহাসিক শান্তিময় প্রাঙ্গণ"
            dist2D(playerX, playerZ, mosquePos.x + 2f, mosquePos.z) < 8f ->
                "Village Mosque & Prayer Area" to "গ্রাম্য মসজিদ ও নামাজের স্থান"
            dist2D(playerX, playerZ, oasisPos.x, oasisPos.z) < 7.5f ->
                "Desert Water Oasis" to "মরূদ্যান ও জলাধার"
            else ->
                "Ancient Arabian Desert Village" to "প্রাচীন আরবীয় মরু-গ্রাম"
        }
    }

    private fun dist2D(x1: Float, z1: Float, x2: Float, z2: Float): Float {
        val dx = x1 - x2; val dz = z1 - z2
        return sqrt(dx * dx + dz * dz)
    }

    private fun drawMesh(mesh: MeshData, model: FloatArray) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, model, 0)
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelLoc, 1, false, model, 0)

        val stride = 9 * 4
        mesh.buffer.position(0)
        GLES20.glEnableVertexAttribArray(aPosLoc)
        GLES20.glVertexAttribPointer(aPosLoc, 3, GLES20.GL_FLOAT, false, stride, mesh.buffer)

        mesh.buffer.position(3)
        GLES20.glEnableVertexAttribArray(aNormLoc)
        GLES20.glVertexAttribPointer(aNormLoc, 3, GLES20.GL_FLOAT, false, stride, mesh.buffer)

        mesh.buffer.position(6)
        GLES20.glEnableVertexAttribArray(aColorLoc)
        GLES20.glVertexAttribPointer(aColorLoc, 3, GLES20.GL_FLOAT, false, stride, mesh.buffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    }

    private fun buildStaticWorldMeshes() {
        // 1. Desert terrain, historical pathways, courtyard tiles, oasis rim
        val t = MeshBuilder()
        // Main desert sand floor
        t.addQuad(-48f, 0f, 48f, 48f, 0f, 48f, 48f, 0f, -48f, -48f, 0f, -48f, 0.82f, 0.69f, 0.48f)
        // Central stone pathway from village entrance to sanctuary & mosque
        t.addBox(0f, 0.02f, 4f, 4.2f, 0.04f, 28f, 0.72f, 0.60f, 0.43f)
        t.addBox(-5f, 0.02f, 0f, 22f, 0.04f, 3.6f, 0.70f, 0.58f, 0.42f)
        // Sanctuary paved circular/octagonal courtyard
        t.addCylinder(0f, 0f, -9.5f, 8.8f, 8.8f, 0.06f, 12, 0.66f, 0.55f, 0.40f)
        // Oasis stone basin rim
        t.addCylinder(oasisPos.x, 0f, oasisPos.z, 3.4f, 3.2f, 0.28f, 12, 0.64f, 0.54f, 0.42f)
        terrainMesh = t.build()

        // 2. Sandstone village houses, arches, hearth, lore pillars
        val a = MeshBuilder()
        // Four sandstone village houses
        fun addSandstoneHouse(cx: Float, cz: Float, w: Float, h: Float, d: Float) {
            a.addBox(cx, h * 0.5f, cz, w, h, d, 0.84f, 0.71f, 0.51f)
            // Roof parapet
            a.addBox(cx, h + 0.2f, cz, w + 0.25f, 0.4f, d + 0.25f, 0.76f, 0.62f, 0.42f)
            // Dark timber doorway accent
            a.addBox(cx, 1.1f, cz + d * 0.5f + 0.03f, 1.3f, 2.2f, 0.08f, 0.34f, 0.22f, 0.14f)
        }
        addSandstoneHouse(-14.5f, 13f, 5.2f, 3.4f, 4.4f)
        addSandstoneHouse(14.5f, 13f, 5.2f, 3.2f, 4.4f)
        addSandstoneHouse(-15.5f, -15f, 5.4f, 3.8f, 4.4f)
        addSandstoneHouse(15.5f, -15f, 5.4f, 3.6f, 4.4f)

        // Courtyard archway columns along central road
        for (z in listOf(9f, 3f)) {
            a.addCylinder(-3.2f, 0f, z, 0.35f, 0.32f, 3.2f, 8, 0.79f, 0.66f, 0.47f)
            a.addCylinder(3.2f, 0f, z, 0.35f, 0.32f, 3.2f, 8, 0.79f, 0.66f, 0.47f)
            a.addBox(0f, 3.35f, z, 7.2f, 0.45f, 0.7f, 0.75f, 0.60f, 0.42f)
        }

        // Symbolic Fire Hearth base in sanctuary
        a.addCylinder(sanctuaryCenter.x, 0.06f, sanctuaryCenter.z, 2.2f, 1.85f, 0.65f, 10, 0.45f, 0.36f, 0.28f)
        a.addCylinder(sanctuaryCenter.x, 0.6f, sanctuaryCenter.z, 1.4f, 1.2f, 0.25f, 10, 0.22f, 0.16f, 0.14f)

        // 4 Historical Storytelling Pillars
        for (p in pillars) {
            a.addBox(p.x, 0.25f, p.z, 1.1f, 0.5f, 1.1f, 0.68f, 0.55f, 0.38f)
            a.addCylinder(p.x, 0.5f, p.z, 0.35f, 0.30f, 1.6f, 8, 0.85f, 0.74f, 0.52f)
        }
        architectureMesh = a.build()

        // 3. Mosque & Prayer Area
        val m = MeshBuilder()
        // Main prayer hall
        m.addBox(-18f, 2.4f, 0f, 8.2f, 4.8f, 8.2f, 0.89f, 0.79f, 0.60f)
        // Emerald frieze band
        m.addBox(-18f, 4.95f, 0f, 8.5f, 0.4f, 8.5f, 0.08f, 0.36f, 0.28f)
        // Grand emerald-gold dome
        m.addDome(-18f, 5.15f, 0f, 2.9f, 8, 14, 0.10f, 0.44f, 0.34f)
        // Golden dome finial
        m.addCone(-18f, 8.0f, 0f, 0.22f, 0.85f, 8, 0.88f, 0.72f, 0.22f)
        // Tall Minaret
        m.addCylinder(-14.5f, 0f, -3.5f, 0.85f, 0.65f, 9.2f, 8, 0.86f, 0.75f, 0.54f)
        m.addCylinder(-14.5f, 6.8f, -3.5f, 1.1f, 1.05f, 0.4f, 8, 0.82f, 0.68f, 0.28f)
        m.addCone(-14.5f, 9.2f, -3.5f, 0.72f, 1.6f, 8, 0.85f, 0.70f, 0.22f)
        // Prayer courtyard carpet/mats facing Qibla
        m.addBox(-12.2f, 0.06f, 0f, 3.2f, 0.05f, 5.2f, 0.09f, 0.42f, 0.30f)
        mosqueMesh = m.build()

        // 4. Palm trees & Desert Mountain Ring
        val f = MeshBuilder()
        val palmCoords = listOf(
            -9f to 15f, 9f to 15f,
            19f to 6f, 19.5f to -1f, 13f to 0f,
            -11f to -8f, 11f to -8f,
            -9f to -20f, 9f to -20f, 0f to -22f
        )
        for ((px, pz) in palmCoords) {
            f.addPalmTree(px, pz, 5.0f + ((px.toInt() + pz.toInt()) and 1) * 0.8f)
        }
        // Distant desert mountains around perimeter
        val mountainCount = 24
        for (i in 0 until mountainCount) {
            val angle = (2.0 * PI * i / mountainCount).toFloat()
            val dist = 36f + (i % 3) * 4f
            val mx = cos(angle) * dist
            val mz = sin(angle) * dist
            val mh = 7f + (i % 4) * 3.2f
            val mr = 6.5f + (i % 3) * 1.8f
            f.addCone(mx, -0.2f, mz, mr, mh, 5, 0.72f, 0.49f, 0.32f)
        }
        foliageAndMountainsMesh = f.build()
    }

    private fun buildDynamicMeshes() {
        val fo = MeshBuilder()
        fo.addCone(0f, 0f, 0f, 1.15f, 2.5f, 7, 0.94f, 0.42f, 0.14f)
        fireOuterMesh = fo.build()

        val fi = MeshBuilder()
        fi.addCone(0f, 0f, 0f, 0.75f, 2.1f, 7, 0.99f, 0.82f, 0.28f)
        fireInnerMesh = fi.build()

        val sa = MeshBuilder()
        sa.addCylinder(0f, 0f, 0f, 4.2f, 4.0f, 0.04f, 16, 0.18f, 0.75f, 0.58f)
        sanctuaryAuraMesh = sa.build()

        val pc = MeshBuilder()
        pc.addCone(0f, 0f, 0f, 0.34f, 0.55f, 4, 0.92f, 0.76f, 0.24f)
        pc.addCone(0f, 0f, 0f, 0.34f, -0.55f, 4, 0.82f, 0.64f, 0.18f)
        pillarCrystalMesh = pc.build()

        val gk = MeshBuilder()
        // Stylized desert gecko body, head, tail, and legs
        gk.addBox(0f, 0.12f, 0f, 0.32f, 0.14f, 0.72f, 0.64f, 0.56f, 0.26f)
        gk.addBox(0f, 0.15f, 0.44f, 0.28f, 0.15f, 0.24f, 0.72f, 0.62f, 0.30f)
        gk.addCone(0f, 0.10f, -0.35f, 0.10f, -0.55f, 5, 0.56f, 0.48f, 0.22f)
        gk.addBox(-0.22f, 0.07f, 0.20f, 0.16f, 0.08f, 0.10f, 0.58f, 0.48f, 0.22f)
        gk.addBox(0.22f, 0.07f, 0.20f, 0.16f, 0.08f, 0.10f, 0.58f, 0.48f, 0.22f)
        gk.addBox(-0.22f, 0.07f, -0.20f, 0.16f, 0.08f, 0.10f, 0.58f, 0.48f, 0.22f)
        gk.addBox(0.22f, 0.07f, -0.20f, 0.16f, 0.08f, 0.10f, 0.58f, 0.48f, 0.22f)
        geckoMesh = gk.build()

        val sr = MeshBuilder()
        sr.addCylinder(0f, 0f, 0f, 0.65f, 0.45f, 0.08f, 8, 0.96f, 0.84f, 0.32f)
        sparkleRingMesh = sr.build()

        val av = MeshBuilder()
        // Explorer cloak & torso
        av.addCylinder(0f, 0.45f, 0f, 0.36f, 0.26f, 0.92f, 8, 0.10f, 0.42f, 0.32f)
        // Golden sash
        av.addCylinder(0f, 0.88f, 0f, 0.31f, 0.30f, 0.14f, 8, 0.86f, 0.70f, 0.22f)
        // Head & traditional traveler turban
        av.addDome(0f, 1.44f, 0f, 0.22f, 5, 8, 0.82f, 0.65f, 0.50f)
        av.addCylinder(0f, 1.56f, 0f, 0.27f, 0.25f, 0.18f, 8, 0.94f, 0.90f, 0.82f)
        avatarTorsoHeadMesh = av.build()

        val lb = MeshBuilder()
        lb.addBox(0f, -0.26f, 0f, 0.16f, 0.52f, 0.16f, 0.28f, 0.22f, 0.16f)
        avatarLimbMesh = lb.build()

        val ow = MeshBuilder()
        ow.addCylinder(0f, 0f, 0f, 2.95f, 2.95f, 0.06f, 12, 0.18f, 0.72f, 0.74f)
        oasisWaterMesh = ow.build()
    }

    private data class LightingState(
        val skyR: Float, val skyG: Float, val skyB: Float,
        val sunR: Float, val sunG: Float, val sunB: Float,
        val ambR: Float, val ambG: Float, val ambB: Float,
        val lightDirX: Float, val lightDirY: Float, val lightDirZ: Float
    )

    private fun computeLightingForTime(hour: Float): LightingState {
        // Map 0..24 hour to sun elevation and desert sky colors
        val dayPhase = ((hour - 6f) / 12f) * PI.toFloat()
        val sunY = sin(dayPhase)
        val sunX = cos(dayPhase) * 0.8f
        val sunZ = -0.45f

        return when {
            hour < 5.0f || hour >= 19.8f -> LightingState(
                0.04f, 0.11f, 0.14f,
                0.26f, 0.34f, 0.48f,
                0.15f, 0.22f, 0.26f,
                0.3f, 0.85f, 0.4f
            )
            hour < 7.2f -> LightingState(
                0.42f, 0.36f, 0.45f,
                0.95f, 0.68f, 0.48f,
                0.34f, 0.28f, 0.32f,
                sunX, max(0.25f, sunY), sunZ
            )
            hour < 15.8f -> LightingState(
                0.46f, 0.74f, 0.90f,
                1.00f, 0.95f, 0.86f,
                0.44f, 0.44f, 0.42f,
                sunX, max(0.45f, sunY), sunZ
            )
            hour < 18.2f -> LightingState(
                0.78f, 0.56f, 0.36f,
                1.00f, 0.78f, 0.48f,
                0.42f, 0.34f, 0.28f,
                sunX, max(0.28f, sunY), sunZ
            )
            else -> LightingState(
                0.20f, 0.20f, 0.28f,
                0.85f, 0.52f, 0.36f,
                0.24f, 0.22f, 0.26f,
                sunX, 0.35f, sunZ
            )
        }
    }

    private fun buildShaderProgram(): Int {
        val vShaderCode = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec3 aColor;
            varying vec3 vNormal;
            varying vec3 vColor;
            varying float vDist;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vNormal = mat3(uModelMatrix) * aNormal;
                vColor = aColor;
                vec4 pos = uMvpMatrix * vec4(aPosition, 1.0);
                vDist = length(pos.xyz);
                gl_Position = pos;
            }
        """.trimIndent()

        val fShaderCode = """
            precision mediump float;
            uniform vec3 uLightDir;
            uniform vec3 uSunColor;
            uniform vec3 uAmbientColor;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            varying vec3 vNormal;
            varying vec3 vColor;
            varying float vDist;
            void main() {
                vec3 n = normalize(vNormal);
                float diff = max(dot(n, normalize(uLightDir)), 0.0);
                vec3 lit = vColor * (uAmbientColor + uSunColor * diff * 0.88);
                float fogFactor = clamp(exp(-uFogDensity * vDist), 0.0, 1.0);
                vec3 finalColor = mix(uFogColor, lit, fogFactor);
                gl_FragColor = vec4(finalColor, 1.0);
            }
        """.trimIndent()

        val vShader = compileShader(GLES20.GL_VERTEX_SHADER, vShaderCode)
        val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fShaderCode)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vShader)
        GLES20.glAttachShader(prog, fShader)
        GLES20.glLinkProgram(prog)
        return prog
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        return shader
    }
}
