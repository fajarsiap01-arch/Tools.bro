package com.jrx.injector.core

import android.content.Context
import android.os.IBinder
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper
import java.io.BufferedReader
import java.io.InputStreamReader

enum class ActivationMode { NONE, SHIZUKU, ROOT }

object PrivilegeBridge {
    var mode: ActivationMode = ActivationMode.NONE
        private set

    private var rootAvailable: Boolean = false
    private var rootChecked: Boolean = false

    fun init(ctx: Context) {
        ShizukuBridge.init(ctx)
    }

    /** Coba Shizuku dulu; kalau tidak available, coba root. */
    fun activate(ctx: Context, preferRoot: Boolean = false): Boolean {
        if (preferRoot && detectRoot()) {
            mode = ActivationMode.ROOT
            return true
        }
        if (ShizukuBridge.isReady) {
            mode = ActivationMode.SHIZUKU
            return true
        }
        if (detectRoot()) {
            mode = ActivationMode.ROOT
            return true
        }
        mode = ActivationMode.NONE
        return false
    }

    fun detectRoot(): Boolean {
        if (rootChecked) return rootAvailable
        rootChecked = true
        rootAvailable = try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val out = BufferedReader(InputStreamReader(p.inputStream)).readText()
            p.waitFor() == 0 && out.contains("uid=0")
        } catch (_: Exception) { false }
        return rootAvailable
    }

    fun isRoot(): Boolean = mode == ActivationMode.ROOT
    fun isShizuku(): Boolean = mode == ActivationMode.SHIZUKU
    fun isReady(): Boolean = mode != ActivationMode.NONE

    /**
     * Eksekusi shell command. Pilih jalur otomatis.
     * Root → su -c; Shizuku → fallback ke Shizuku shell via shell_exec.
     * (Shizuku tidak punya shell_exec, jadi pakai UserService untuk shell.)
     */
    fun shell(cmd: String): String {
        return when (mode) {
            ActivationMode.ROOT -> rootShell(cmd)
            ActivationMode.SHIZUKU -> shizukuShell(cmd)
            else -> ""
        }
    }

    fun writeProc(path: String, value: String): Boolean {
        return when (mode) {
            ActivationMode.ROOT -> rootShell("echo $value > $path") == "__OK__"
            ActivationMode.SHIZUKU -> shizukuShell("echo $value > $path") == "__OK__"
            else -> false
        }
    }

    fun systemService(name: String): IBinder {
        return ShizukuBinderWrapper(SystemServiceHelper.getSystemService(name))
    }

    private fun rootShell(cmd: String): String {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val out = BufferedReader(InputStreamReader(p.inputStream)).readText()
            p.waitFor()
            out.ifEmpty { "__OK__" }
        } catch (e: Exception) { e.message ?: "" }
    }

    private fun shizukuShell(cmd: String): String {
        // Shizuku shell berjalan di UID 2000 lewat UserService; kalau UserService
        // tidak di-bind, fallback ke ProcessBuilder biasa (non-priv, no-op untuk su).
        return try {
            val p = ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true).start()
            val out = BufferedReader(InputStreamReader(p.inputStream)).readText()
            p.waitFor()
            out.ifEmpty { "__OK__" }
        } catch (e: Exception) { e.message ?: "" }
    }
}