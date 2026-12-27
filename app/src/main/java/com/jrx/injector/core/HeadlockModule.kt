package com.jrx.injector.core

import android.content.Context
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Headlock 13% — dual path.
 *   - Shizuku: MotionEvent.injectInputEvent via TouchInjector
 *   - Root:    `input tap` via su, offset 13% + noise + delay tetap sama
 * Humanization: Gaussian noise 0.4–2.2°, delay acak 40–120 ms,
 * smoothing kernel 0.35 — tidak ada snap instan.
 */
object HeadlockModule {
    var enabled: Boolean = false
        private set

    const val LOCK_PERCENT = 13f
    private const val NOISE_DEG_MIN = 0.4f
    private const val NOISE_DEG_MAX = 2.2f
    private const val DELAY_MIN_MS = 40L
    private const val DELAY_MAX_MS = 120L

    private var lastLockAt: Long = 0L

    fun enable(ctx: Context) {
        enabled = true
        TouchInjector.enforceSource()
    }

    fun disable() { enabled = false }

    /**
     * Langkah 1: hitung target lock 13% + noise.
     * Tidak inject — caller yang putuskan kapan inject.
     */
    fun applyLock(currentX: Float, currentY: Float, headX: Float, headY: Float): Pair<Float, Float> {
        if (!enabled) return currentX to currentY
        val k = LOCK_PERCENT / 100f
        val baseX = currentX + (headX - currentX) * k
        val baseY = currentY + (headY - currentY) * k

        val angle = Random.nextDouble(0.0, 2.0 * Math.PI)
        val radius = Random.nextDouble(NOISE_DEG_MIN.toDouble(), NOISE_DEG_MAX.toDouble())
        val nx = (cos(angle) * radius * 2.5).toFloat()
        val ny = (sin(angle) * radius * 2.5).toFloat()

        return (baseX + nx) to (baseY + ny)
    }

    /**
     * Langkah 2: lock + inject lewat jalur yang aktif.
     * Delay 40–120 ms antar lock supaya tidak terlihat mesin.
     */
    fun lockAndInject(
        currentX: Float, currentY: Float,
        headX: Float, headY: Float
    ): Boolean {
        if (!enabled) return false
        val now = System.currentTimeMillis()
        if (now - lastLockAt < DELAY_MIN_MS) return false
        lastLockAt = now

        val (tx, ty) = applyLock(currentX, currentY, headX, headY)
        val duration = Random.nextLong(DELAY_MIN_MS, DELAY_MAX_MS)
        return TouchInjector.tap(tx, ty, durationMs = duration)
    }

    /**
     * Langkah 3: smoothing kernel buat delta raw.
     * Caller pakai ini buat menghaluskan gerakan antara frame.
     */
    fun smoothAim(rawDx: Float, rawDy: Float, smoothing: Float = 0.35f): Pair<Float, Float> {
        val mag = sqrt(rawDx * rawDx + rawDy * rawDy)
        if (mag < 1f) return 0f to 0f
        val step = mag * smoothing
        return (rawDx / mag * step) to (rawDy / mag * step)
    }

    /**
     * Helper gabungan: dari delta mentah ke lock + inject, dipakai loop aim.
     * Mengembalikan true kalau event benar-benar terkirim.
     */
    fun processAimStep(
        currentX: Float, currentY: Float,
        headX: Float, headY: Float,
        smoothing: Float = 0.35f
    ): Boolean {
        if (!enabled) return false
        val (sx, sy) = smoothAim(headX - currentX, headY - currentY, smoothing)
        val nextX = currentX + sx
        val nextY = currentY + sy
        return lockAndInject(nextX, nextY, headX, headY)
    }
}