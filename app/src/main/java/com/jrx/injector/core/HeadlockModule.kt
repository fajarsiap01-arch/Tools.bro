lpackage com.jrx.injector.core

import android.content.Context
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object HeadlockModule {
    var enabled: Boolean = false
        private set

    const val LOCK_PERCENT = 8f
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

    fun lockAndInject(currentX: Float, currentY: Float, headX: Float, headY: Float): Boolean {
        if (!enabled) return false
        val now = System.currentTimeMillis()
        if (now - lastLockAt < DELAY_MIN_MS) return false
        lastLockAt = now
        val (tx, ty) = applyLock(currentX, currentY, headX, headY)
        val duration = Random.nextLong(DELAY_MIN_MS, DELAY_MAX_MS)
        return TouchInjector.tap(tx, ty, durationMs = duration)
    }

    fun smoothAim(rawDx: Float, rawDy: Float, smoothing: Float = 0.35f): Pair<Float, Float> {
        val mag = sqrt(rawDx * rawDx + rawDy * rawDy)
        if (mag < 1f) return 0f to 0f
        val step = mag * smoothing
        return (rawDx / mag * step) to (rawDy / mag * step)
    }

    fun processAimStep(
        currentX: Float, currentY: Float,
        headX: Float, headY: Float,
        smoothing: Float = 0.35f
    ): Boolean {
        if (!enabled) return false
        val (sx, sy) = smoothAim(headX - currentX, headY - currentY, smoothing)
        return lockAndInject(currentX + sx, currentY + sy, headX, headY)
    }
}