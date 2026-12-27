package com.jrx.injector.core

import android.content.Context

object RootMode {
    data class RootInfo(
        val available: Boolean,
        val uid: Int,
        val selinux: String,
        val kernelRelease: String,
        val magiskVersion: String?
    )

    fun probe(ctx: Context): RootInfo {
        val uid = PrivilegeBridge.shell("id -u").trim().toIntOrNull() ?: -1
        val selinux = PrivilegeBridge.shell("getenforce").trim()
        val kernel = PrivilegeBridge.shell("uname -r").trim()
        val magiskRaw = PrivilegeBridge.shell("magisk -v").trim()
        val magisk = if (magiskRaw.isNotEmpty() && !magiskRaw.contains("not found")) magiskRaw else null
        return RootInfo(
            available = uid == 0,
            uid = uid,
            selinux = selinux,
            kernelRelease = kernel,
            magiskVersion = magisk
        )
    }

    fun kernelSysctl(key: String, value: String): Boolean {
        return PrivilegeBridge.writeProc("/proc/sys/$key", value)
    }

    fun setCpuGovernor(gov: String): Boolean {
        val cmd = "for f in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do echo $gov > \$f; done"
        return PrivilegeBridge.shell(cmd).isNotEmpty()
    }

    fun hardenKernel(): Boolean {
        val cmd = "echo 2 > /proc/sys/kernel/kptr_restrict; " +
                  "echo 1 > /proc/sys/kernel/dmesg_restrict; " +
                  "echo 0 > /proc/sys/kernel/perf_event_paranoid"
        return PrivilegeBridge.shell(cmd).isNotEmpty()
    }

    fun setPermissive(): Boolean {
        return PrivilegeBridge.shell("setenforce 0").isNotEmpty()
    }
}
