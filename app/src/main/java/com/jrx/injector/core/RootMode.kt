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
        val magisk = PrivilegeBridge.shell("magisk -v").trim().takeIf { it.isNotEmpty() && !it.contains("not found") }
        return RootInfo(
            available = uid == 0,
            uid = uid,
            selinux = selinux,
            kernelRelease = kernel,
            magiskVersion = magisk
        )
    }

    /** Kernel-level patch: tulis ke /proc/sys/* langsung */
    fun kernelSysctl(key: String, value: String): Boolean {
        return PrivilegeBridge.writeProc("/proc/sys/$key", value)
    }

    /** Patch CPU governor + frequency */
    fun setCpuGovernor(gov: String): Boolean {
        return PrivilegeBridge.shell(
            "for f in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do echo $gov > \$f; done"
        ) == "__OK__"
    }

    /** Restrict kptr + dmesg (hindari informasi kernel bocor ke scanner) */
    fun hardenKernel(): Boolean {
        return PrivilegeBridge.shell(
            "echo 2 > /proc/sys/kernel/kptr_restrict; " +
            "echo 1 > /proc/sys/kernel/dmesg_restrict; " +
            "echo 0 > /proc/sys/kernel/perf_event_paranoid"
        ) == "__OK__"
    }

    /** Patch SELinux permissive sementara untuk inject */
    fun setPermissive(): Boolean {
        return PrivilegeBridge.shell("setenforce 0") == "__OK__"
    }
}