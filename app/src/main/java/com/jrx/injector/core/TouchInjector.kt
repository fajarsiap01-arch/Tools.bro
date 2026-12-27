package com.jrx.injector.core

import android.os.SystemClock
import android.view.InputDevice
import android.view.InputEvent
import android.view.MotionEvent
import java.lang.reflect.Method
import kotlin.random.Random

/**
 * Dual-path touch injector.
 *   - PATH 1 (Shizuku): IInputManager.injectInputEvent dengan SOURCE_TOUCHSCREEN
 *   - PATH 2 (Root):    `su -c input tap/swipe` lewat PrivilegeBridge
 * Noise + jitter dipakai di dua jalur supaya kurva input tidak flat.
 */
object TouchInjector {
    private var inputManager: Any? = null
    private var injectMethod: Method? = null
    private var sourceFlag: Int = InputDevice.SOURCE_TOUCHSCREEN

    fun enforceSource() {
        sourceFlag = InputDevice.SOURCE_TOUCHSCREEN
        refresh()
    }

    fun refresh() {
        inputManager = null
        injectMethod = null
        if (PrivilegeBridge.isShizuku()) {
            inputManager = ShizukuBridge.getInputManager()
            inputManager?.let { im ->
                injectMethod = im.javaClass.getMethod(
                    "injectInputEvent",
                    InputEvent::class.java,
                    Int::class.javaPrimitiveType
                )
            }
        }
    }

    fun tap(x: Float, y: Float, durationMs: Long = 12L, jitterMs: Long = 8L): Boolean {
        return when {
            PrivilegeBridge.isShizuku() -> shizukuTap(x, y, durationMs, jitterMs)
            PrivilegeBridge.isRoot() -> rootTap(x, y, durationMs, jitterMs)
            else -> false
        }
    }

    fun swipe(
        x1: Float, y1: Float, x2: Float, y2: Float,
        steps: Int = 8, jitterMs: Long = 6L
    ): Boolean {
        return when {
            PrivilegeBridge.isShizuku() -> shizukuSwipe(x1, y1, x2, y2, steps, jitterMs)
            PrivilegeBridge.isRoot() -> rootSwipe(x1, y1, x2, y2, steps, jitterMs)
            else -> false
        }
    }

    // ---------- PATH 1: SHIZUKU ----------

    private fun shizukuTap(x: Float, y: Float, durationMs: Long, jitterMs: Long): Boolean {
        val im = inputManager ?: run { refresh(); inputManager } ?: return false
        val m = injectMethod ?: return false
        val jitter = (0..jitterMs).random()
        return try {
            val t0 = SystemClock.uptimeMillis() + jitter
            val down = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, x, y, 0)
            val up = MotionEvent.obtain(t0, t0 + durationMs, MotionEvent.ACTION_UP, x, y, 0)
            down.source = sourceFlag
            up.source = sourceFlag
            m.invoke(im, down, 0)
            m.invoke(im, up, 0)
            down.recycle(); up.recycle()
            true
        } catch (_: Exception) { false }
    }

    private fun shizukuSwipe(
        x1: Float, y1: Float, x2: Float, y2: Float,
        steps: Int, jitterMs: Long
    ): Boolean {
        val im = inputManager ?: run { refresh(); inputManager } ?: return false
        val m = injectMethod ?: return false
        return try {
            val t0 = SystemClock.uptimeMillis() + (0..jitterMs).random()
            val down = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, x1, y1, 0)
            down.source = sourceFlag
            m.invoke(im, down, 0)
            down.recycle()
            for (i in 1..steps) {
                val f = i.toFloat() / steps
                val ev = MotionEvent.obtain(t0, t0 + i * 8L, MotionEvent.ACTION_MOVE,
                    x1 + (x2 - x1) * f, y1 + (y2 - y1) * f, 0)
                ev.source = sourceFlag
                m.invoke(im, ev, 0)
                ev.recycle()
            }
            val up = MotionEvent.obtain(t0, t0 + steps * 8L + 10, MotionEvent.ACTION_UP, x2, y2, 0)
            up.source = sourceFlag
            m.invoke(im, up, 0)
            up.recycle()
            true
        } catch (_: Exception) { false }
    }

    // ---------- PATH 2: ROOT ----------

    private fun rootTap(x: Float, y: Float, durationMs: Long, jitterMs: Long): Boolean {
        val jitter = Random.nextLong(0, jitterMs + 1)
        val xi = (x + Random.nextInt(-2, 3)).toInt()
        val yi = (y + Random.nextInt(-2, 3)).toInt()
        val cmd = "sleep ${jitter}ms 2>/dev/null; input tap $xi $yi"
        // `sleep` di Android shell tidak semua support ms; pakai usleep bila ada
        val safeCmd = "usleep $((jitter * 1000)) 2>/dev/null; input tap $xi $yi"
        val out = PrivilegeBridge.shell(safeCmd)
        return out.isNotEmpty()
    }

    private fun rootSwipe(
        x1: Float, y1: Float, x2: Float, y2: Float,
        steps: Int, jitterMs: Long
    ): Boolean {
        val jitter = Random.nextLong(0, jitterMs + 1)
        val duration = (steps * 8L + Random.nextLong(10, 40)).coerceIn(50, 400)
        val cmd = "usleep $((jitter * 1000)) 2>/dev/null; " +
                  "input swipe ${x1.toInt()} ${y1.toInt()} ${x2.toInt()} ${y2.toInt()} $duration"
        val out = PrivilegeBridge.shell(cmd)
        return out.isNotEmpty()
    }

    /**
     * Fallback publik: kalau Shizuku tidak tersedia dan bukan root,
     * panggil ini hanya akan mengembalikan false (no-op).
     */
    fun rootFallbackTap(x: Float, y: Float): Boolean =
        PrivilegeBridge.isRoot() && rootTap(x, y, 12L, 8L)
}