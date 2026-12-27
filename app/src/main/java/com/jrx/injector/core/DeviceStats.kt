package com.jrx.injector.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import java.io.File

object DeviceStats {
    data class Snapshot(
        val batteryPct: Int,
        val batteryTemp: Float,
        val ramUsedPct: Int,
        val ramUsedGb: Int,
        val ramTotalGb: Int,
        val storagePct: Int,
        val storageUsedGb: Int,
        val storageTotalGb: Int,
        val cpuGhz: Float,
        val cpuState: String
    )

    fun read(ctx: Context): Snapshot {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val totalGb = (mi.totalMem / 1024 / 1024 / 1024).toInt().coerceAtLeast(1)
        val usedGb = ((mi.totalMem - mi.availMem) / 1024 / 1024 / 1024).toInt()
        val ramPct = ((mi.totalMem - mi.availMem) * 100 / mi.totalMem).toInt()

        val stat = StatFs(Environment.getDataDirectory().path)
        val storageTotalGb = ((stat.blockCountLong * stat.blockSizeLong) / 1024 / 1024 / 1024).toInt().coerceAtLeast(1)
        val storageUsedGb = ((stat.blockCountLong * stat.blockSizeLong - stat.availableBlocksLong * stat.blockSizeLong) / 1024 / 1024 / 1024).toInt()
        val storagePct = ((stat.blockCountLong * stat.blockSizeLong - stat.availableBlocksLong * stat.blockSizeLong) * 100 / (stat.blockCountLong * stat.blockSizeLong)).toInt()

        val batt = readBattery(ctx)
        val cpu = readCpu()

        return Snapshot(
            batteryPct = batt.first,
            batteryTemp = batt.second,
            ramUsedPct = ramPct,
            ramUsedGb = usedGb,
            ramTotalGb = totalGb,
            storagePct = storagePct,
            storageUsedGb = storageUsedGb,
            storageTotalGb = storageTotalGb,
            cpuGhz = cpu,
            cpuState = if (cpu > 1.5f) "HIGH" else "NORMAL"
        )
    }

    private fun readBattery(ctx: Context): Pair<Int, Float> {
        val intent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val temp = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val pct = if (scale > 0) level * 100 / scale else 0
        return pct to temp
    }

    private fun readCpu(): Float {
        return try {
            val first = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
            if (first.exists()) first.readText().trim().toFloat() / 1_000_000f else 0f
        } catch (_: Exception) { 0f }
    }
}