package com.example.world3d

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Vertex format: x, y, z, nx, ny, nz, r, g, b (9 floats = 36 bytes)
 */
class MeshData(val buffer: FloatBuffer, val vertexCount: Int)

class MeshBuilder {
    private val data = ArrayList<Float>(4096)

    fun addTriangle(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        r: Float, g: Float, b: Float
    ) {
        val ux = x2 - x1; val uy = y2 - y1; val uz = z2 - z1
        val vx = x3 - x1; val vy = y3 - y1; val vz = z3 - z1
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        val len = sqrt(nx * nx + ny * ny + nz * nz)
        if (len > 1e-5f) {
            nx /= len; ny /= len; nz /= len
        } else {
            nx = 0f; ny = 1f; nz = 0f
        }
        pushVertex(x1, y1, z1, nx, ny, nz, r, g, b)
        pushVertex(x2, y2, z2, nx, ny, nz, r, g, b)
        pushVertex(x3, y3, z3, nx, ny, nz, r, g, b)
    }

    private fun pushVertex(
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float
    ) {
        data.add(x); data.add(y); data.add(z)
        data.add(nx); data.add(ny); data.add(nz)
        data.add(r); data.add(g); data.add(b)
    }

    fun addQuad(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        x4: Float, y4: Float, z4: Float,
        r: Float, g: Float, b: Float
    ) {
        addTriangle(x1, y1, z1, x2, y2, z2, x3, y3, z3, r, g, b)
        addTriangle(x1, y1, z1, x3, y3, z3, x4, y4, z4, r, g, b)
    }

    fun addBox(
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float
    ) {
        val hx = sx * 0.5f; val hy = sy * 0.5f; val hz = sz * 0.5f
        val x0 = cx - hx; val x1 = cx + hx
        val y0 = cy - hy; val y1 = cy + hy
        val z0 = cz - hz; val z1 = cz + hz
        // Front (+Z)
        addQuad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, r, g, b)
        // Back (-Z)
        addQuad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, r, g, b)
        // Left (-X)
        addQuad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, r * 0.94f, g * 0.94f, b * 0.94f)
        // Right (+X)
        addQuad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, r * 0.94f, g * 0.94f, b * 0.94f)
        // Top (+Y)
        addQuad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, (r * 1.05f).coerceAtMost(1f), (g * 1.05f).coerceAtMost(1f), (b * 1.05f).coerceAtMost(1f))
        // Bottom (-Y)
        addQuad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, r * 0.7f, g * 0.7f, b * 0.7f)
    }

    fun addCylinder(
        cx: Float, yBottom: Float, cz: Float,
        radiusBottom: Float, radiusTop: Float, height: Float,
        segments: Int, r: Float, g: Float, b: Float
    ) {
        val yTop = yBottom + height
        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val bx0 = cx + cos(a0) * radiusBottom; val bz0 = cz + sin(a0) * radiusBottom
            val bx1 = cx + cos(a1) * radiusBottom; val bz1 = cz + sin(a1) * radiusBottom
            val tx0 = cx + cos(a0) * radiusTop; val tz0 = cz + sin(a0) * radiusTop
            val tx1 = cx + cos(a1) * radiusTop; val tz1 = cz + sin(a1) * radiusTop
            addQuad(bx0, yBottom, bz0, bx1, yBottom, bz1, tx1, yTop, tz1, tx0, yTop, tz0, r, g, b)
            addTriangle(cx, yTop, cz, tx0, yTop, tz0, tx1, yTop, tz1, r, g, b)
        }
    }

    fun addDome(
        cx: Float, cy: Float, cz: Float,
        radius: Float, rings: Int, segments: Int,
        r: Float, g: Float, b: Float
    ) {
        for (ring in 0 until rings) {
            val theta0 = (PI * 0.5 * ring / rings).toFloat()
            val theta1 = (PI * 0.5 * (ring + 1) / rings).toFloat()
            val y0 = cy + sin(theta0) * radius
            val y1 = cy + sin(theta1) * radius
            val r0 = cos(theta0) * radius
            val r1 = cos(theta1) * radius
            for (seg in 0 until segments) {
                val phi0 = (2.0 * PI * seg / segments).toFloat()
                val phi1 = (2.0 * PI * (seg + 1) / segments).toFloat()
                val x00 = cx + cos(phi0) * r0; val z00 = cz + sin(phi0) * r0
                val x10 = cx + cos(phi1) * r0; val z10 = cz + sin(phi1) * r0
                val x01 = cx + cos(phi0) * r1; val z01 = cz + sin(phi0) * r1
                val x11 = cx + cos(phi1) * r1; val z11 = cz + sin(phi1) * r1
                addQuad(x00, y0, z00, x10, y0, z10, x11, y1, z11, x01, y1, z01, r, g, b)
            }
        }
    }

    fun addCone(
        cx: Float, yBottom: Float, cz: Float,
        radius: Float, height: Float, segments: Int,
        r: Float, g: Float, b: Float
    ) {
        val apexY = yBottom + height
        for (i in 0 until segments) {
            val a0 = (2.0 * PI * i / segments).toFloat()
            val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
            val x0 = cx + cos(a0) * radius; val z0 = cz + sin(a0) * radius
            val x1 = cx + cos(a1) * radius; val z1 = cz + sin(a1) * radius
            addTriangle(x0, yBottom, z0, x1, yBottom, z1, cx, apexY, cz, r, g, b)
        }
    }

    fun addPalmTree(cx: Float, cz: Float, height: Float, rTrunk: Float = 0.56f, gTrunk: Float = 0.40f, bTrunk: Float = 0.24f) {
        addCylinder(cx, 0f, cz, 0.28f, 0.16f, height, 7, rTrunk, gTrunk, bTrunk)
        val crownY = height
        val frondCount = 7
        for (i in 0 until frondCount) {
            val angle = (2.0 * PI * i / frondCount).toFloat()
            val dx = cos(angle)
            val dz = sin(angle)
            val px = -dz * 0.28f
            val pz = dx * 0.28f
            val tipX = cx + dx * 2.1f
            val tipZ = cz + dz * 2.1f
            val midX = cx + dx * 1.1f
            val midZ = cz + dz * 1.1f
            addTriangle(cx, crownY, cz, midX + px, crownY + 0.35f, midZ + pz, midX - px, crownY + 0.35f, midZ - pz, 0.16f, 0.52f, 0.26f)
            addTriangle(midX + px, crownY + 0.35f, midZ + pz, tipX, crownY - 0.45f, tipZ, midX - px, crownY + 0.35f, midZ - pz, 0.12f, 0.44f, 0.22f)
        }
    }

    fun build(): MeshData {
        val arr = FloatArray(data.size)
        for (i in data.indices) arr[i] = data[i]
        val bb = ByteBuffer.allocateDirect(arr.size * 4).order(ByteOrder.nativeOrder())
        val fb = bb.asFloatBuffer()
        fb.put(arr)
        fb.position(0)
        return MeshData(fb, arr.size / 9)
    }
}
