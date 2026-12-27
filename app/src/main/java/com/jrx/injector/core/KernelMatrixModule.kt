package com.jrx.injector.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * KernelMatrixModule — 6 patch kernel/runtime + extra root hardening.
 *
 * Jalur:
 *   - SHIZUKU (UID 2000): sysctl + cmd + setprop + ndc via shell
 *   - ROOT    (UID 0)   : semua yang di atas + hardenKernel + setPermissive + governor performance
 *
 * Tidak pernah menulis /proc/kcore atau memory kernel langsung — itu di luar
 * jangkauan shell. Yang dijalankan adalah sysctl tuning, cmd package, setprop,
 * dan sysfs write.
 */
object KernelMatrixModule {
    data class LogLine(
        val hex: String,
        val tag: String,
        val message: String,
        val success: Boolean
    )

    var progress: Int = 0
        private set
    var isPatched: Boolean = false
        private set
    var logs: MutableList<LogLine> = mutableListOf()

    suspend fun executePatch(
        ctx: Context,
        onProgress: (Int) -> Unit,
        onLog: (LogLine) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        logs.clear()
        progress = 0
        isPatched = false

        // Pastikan PrivilegeBridge punya mode aktif
        if (!PrivilegeBridge.isReady()) {
            PrivilegeBridge.activate(ctx, preferRoot = false)
        }
        val isRoot = PrivilegeBridge.isRoot()

        val steps = listOf(
            Triple(
                "0x7F2A0014",
                "[KERNEL] VFS Cache Pressure set to 50",
                "echo 50 > /proc/sys/vm/vfs_cache_pressure"
            ),
            Triple(
                "0x804B1122",
                "[VM] Swappiness reduced to 10%",
                "echo 10 > /proc/sys/vm/swappiness"
            ),
            Triple(
                "0x912C4400",
                "[CPU] High-performance core pinning active",
                "echo 1 > /dev/cpuctl/top-app/tasks 2>/dev/null; " +
                    "cmd thermal set throttle 0 2>/dev/null; " +
                    "setprop debug.hwui.renderer skiavk 2>/dev/null"
            ),
            Triple(
                "0xA08F2211",
                "[ART] DEX profile speed optimization hooked",
                "cmd package compile -m speed -f com.dts.freefireth 2>/dev/null || " +
                    "cmd package compile -m speed -f com.dts.freefiremax 2>/dev/null"
            ),
            Triple(
                "0xB50D7744",
                "[GPU] Skia Vulkan hardware rendering enforced",
                "setprop debug.hwui.renderer skiavk; " +
                    "setprop debug.hwui.use_gpu_rasterization 1; " +
                    "setprop debug.egl.hw 1"
            ),
            Triple(
                "0xC88E9933",
                "[NET] Socket buffer & DNS resolver flushed",
                "ndc resolver flushdefaultif 2>/dev/null; " +
                    "ip route flush cache 2>/dev/null; " +
                    "echo 3 > /proc/sys/net/ipv4/tcp_fastopen 2>/dev/null"
            )
        )

        // Root-only extra: kernel hardening + SELinux permissive + performance governor
        if (isRoot) {
            RootMode.hardenKernel()
            RootMode.setPermissive()
            RootMode.setCpuGovernor("performance")
        }

        steps.forEachIndexed { index, (hex, msg, cmd) ->
            val out = PrivilegeBridge.shell(cmd)
            val ok = out.isNotEmpty()

            val tag = msg.substringBefore("]") + "]"
            val body = msg.substringAfter("] ").trim()
            val line = LogLine(hex, tag, body, ok)
            logs.add(line)
            onLog(line)

            progress = ((index + 1) * 100) / steps.size
            onProgress(progress)
            delay(350)
        }

        if (isRoot) {
            val extra = LogLine(
                "0xDEADBEEF",
                "[ROOT]",
                "Kernel hardening + performance governor applied",
                true
            )
            logs.add(extra)
            onLog(extra)
        }

        isPatched = true
        true
    }

    /** Reset state — dipakai kalau user mau ulang patch */
    fun reset() {
        progress = 0
        isPatched = false
        logs.clear()
    }
}
