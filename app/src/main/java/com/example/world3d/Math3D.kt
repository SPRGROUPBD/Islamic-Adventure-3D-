package com.example.world3d

import android.opengl.Matrix
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-5f) Vec3(x / len, y / len, z / len) else Vec3(0f, 0f, 0f)
    }
    fun dot(o: Vec3): Float = x * o.x + y * o.y + z * o.z
}

data class Aabb2D(val minX: Float, val maxX: Float, val minZ: Float, val maxZ: Float, val height: Float)

fun screenPointToWorldRay(
    touchX: Float,
    touchY: Float,
    viewportWidth: Int,
    viewportHeight: Int,
    invVpMatrix: FloatArray
): Pair<Vec3, Vec3>? {
    if (viewportWidth <= 0 || viewportHeight <= 0) return null
    val ndcX = (2f * touchX) / viewportWidth - 1f
    val ndcY = 1f - (2f * touchY) / viewportHeight

    val nearPointNdc = floatArrayOf(ndcX, ndcY, -1f, 1f)
    val farPointNdc = floatArrayOf(ndcX, ndcY, 1f, 1f)

    val nearWorld = FloatArray(4)
    val farWorld = FloatArray(4)

    Matrix.multiplyMV(nearWorld, 0, invVpMatrix, 0, nearPointNdc, 0)
    Matrix.multiplyMV(farWorld, 0, invVpMatrix, 0, farPointNdc, 0)

    if (kotlin.math.abs(nearWorld[3]) < 1e-5f || kotlin.math.abs(farWorld[3]) < 1e-5f) return null

    val near = Vec3(nearWorld[0] / nearWorld[3], nearWorld[1] / nearWorld[3], nearWorld[2] / nearWorld[3])
    val far = Vec3(farWorld[0] / farWorld[3], farWorld[1] / farWorld[3], farWorld[2] / farWorld[3])
    val dir = (far - near).normalized()
    return near to dir
}

fun rayIntersectsSphere(
    rayOrigin: Vec3,
    rayDir: Vec3,
    sphereCenter: Vec3,
    radius: Float
): Boolean {
    val oc = rayOrigin - sphereCenter
    val b = oc.dot(rayDir)
    val c = oc.dot(oc) - radius * radius
    val discriminant = b * b - c
    if (discriminant < 0f) return false
    val t1 = -b - sqrt(discriminant)
    val t2 = -b + sqrt(discriminant)
    return t1 > 0f || t2 > 0f
}
