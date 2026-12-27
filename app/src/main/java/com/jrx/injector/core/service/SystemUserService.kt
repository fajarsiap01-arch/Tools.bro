package com.jrx.injector.core.service

import com.jrx.injector.core.ISystemService
import java.io.File

class SystemUserService : ISystemService.Stub() {
    override fun getTotalRam(): Long = try {
        File("/proc/meminfo").readLines().first { it.startsWith("MemTotal") }
            .filter { it.isDigit() }.toLong() * 1024L
    } catch (_: Exception) { 0L }

    override fun getFreeRam(): Long = try {
        File("/proc/meminfo").readLines().first { it.startsWith("MemAvailable") }
            .filter { it.isDigit() }.toLong() * 1024L
    } catch (_: Exception) { 0L }

    override fun getCpuTemp(): Float = try {
        listOf("/sys/class/thermal/thermal_zone0/temp", "/sys/class/thermal/thermal_zone1/temp")
            .firstNotNullOfOrNull { p ->
                val f = File(p)
                if (f.exists()) f.readText().trim().toFloatOrNull()?.div(1000f) else null
            } ?: 0f
    } catch (_: Exception) { 0f }

    override fun getBatteryLevel(): Int = try {
        File("/sys/class/power_supply/battery/capacity").readText().trim().toInt()
    } catch (_: Exception) { 0 }

    override fun setAppOp(packageName: String, op: String, mode: Int): Boolean = try {
        Runtime.getRuntime().exec(arrayOf("sh", "-c", "appops set $packageName $op $mode")).waitFor() == 0
    } catch (_: Exception) { false }
}