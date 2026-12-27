package com.jrx.injector.core.service

import com.jrx.injector.core.IProcessService
import java.io.BufferedReader
import java.io.InputStreamReader

class ProcessUserService : IProcessService.Stub() {
    override fun getPid(packageName: String): Int {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", "pidof $packageName"))
            val out = BufferedReader(InputStreamReader(p.inputStream)).readLine()?.trim() ?: ""
            out.split(" ").firstOrNull()?.toIntOrNull() ?: -1
        } catch (_: Exception) { -1 }
    }

    override fun killProcess(pid: Int): Boolean {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", "kill -9 $pid"))
            p.waitFor() == 0
        } catch (_: Exception) { false }
    }

    override fun hidePackage(packageName: String): Boolean {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", "pm hide $packageName"))
            p.waitFor() == 0
        } catch (_: Exception) { false }
    }

    override fun unhidePackage(packageName: String): Boolean {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", "pm unhide $packageName"))
            p.waitFor() == 0
        } catch (_: Exception) { false }
    }

    override fun runShell(command: String): String {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val out = BufferedReader(InputStreamReader(p.inputStream)).readText()
            out
        } catch (e: Exception) { e.message ?: "" }
    }
}