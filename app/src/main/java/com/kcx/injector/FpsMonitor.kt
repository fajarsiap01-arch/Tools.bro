package com.kcx.injector

import android.view.Choreographer
import kotlinx.coroutines.flow.MutableStateFlow

object FpsMonitor {
    val fps = MutableStateFlow(0)
    private var running = false
    private var frames = 0
    private var lastTick = 0L

    fun start() {
        if (running) return
        running = true
        lastTick = System.nanoTime()
        Choreographer.getInstance().postFrameCallback(object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                frames++
                val now = System.nanoTime()
                val dt = now - lastTick
                if (dt >= 500_000_000L) {
                    fps.value = (frames * 1_000_000_000L / dt).toInt()
                    frames = 0
                    lastTick = now
                }
                if (running) Choreographer.getInstance().postFrameCallback(this)
            }
        })
    }
    fun stop() { running = false; fps.value = 0 }
}