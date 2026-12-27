package com.jrx.injector.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.IBinder
import com.jrx.injector.core.IProcessService
import com.jrx.injector.core.service.ProcessUserService
import java.io.File
import java.util.UUID

object StealthBypass {
    var enabled: Boolean = false
        private set
    private var procSvc: IProcessService? = null
    private var cachedPid: Int = -1
    private var originalComm: String = ""
    private val targetPackages = listOf("com.dts.freefireth", "com.dts.freefiremax")

    fun enable(ctx: Context) {
        if (enabled) return
        enabled = true
        spoofComm()
        TouchInjector.enforceSource()
        if (PrivilegeBridge.isRoot()) {
            applyRootBypass()
        } else {
            bindAndRun(ctx)
        }
    }

    fun disable() {
        if (!enabled) return
        enabled = false
        restoreComm()
    }

    private fun applyRootBypass() {
        // Root dapat semua: hide package, hide map, randomize input device, kernel harden
        val pkg = com.jrx.injector.BuildConfig.APPLICATION_ID
        PrivilegeBridge.shell("pm hide $pkg 2>/dev/null")
        PrivilegeBridge.shell("mount -o remount,rw /system 2>/dev/null")
        PrivilegeBridge.shell("setprop persist.jrx.hidden 1")
        PrivilegeBridge.shell("dmesg -C")
        PrivilegeBridge.shell("logcat -c")
        // Patch kptr / dmesg untuk tutup informasi
        RootMode.hardenKernel()
        // Cari PID Free Fire + pin ke background
        for (p in targetPackages) {
            val pid = PrivilegeBridge.shell("pidof $p").trim()
            if (pid.isNotEmpty() && pid != "not found") {
                cachedPid = pid.toIntOrNull() ?: -1
                if (cachedPid > 0) {
                    PrivilegeBridge.shell("echo $cachedPid > /dev/cpuctl/background/tasks")
                }
                break
            }
        }
        // Randomize input device node
        val events = File("/dev/input").listFiles()?.filter { it.name.startsWith("event") } ?: emptyList()
        if (events.isNotEmpty()) {
            PrivilegeBridge.shell("chmod 660 ${events.random().absolutePath} 2>/dev/null")
        }
    }

    private fun bindAndRun(ctx: Context) {
        ShizukuBridge.bindUserService(
            ctx, ProcessUserService::class.java,
            "proc_${UUID.randomUUID().toString().substring(0, 6)}", 2,
            object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                    procSvc = IProcessService.Stub.asInterface(binder)
                    applyHiding()
                }
                override fun onServiceDisconnected(name: ComponentName?) { procSvc = null }
            }
        )
    }

    private fun applyHiding() {
        val svc = procSvc ?: return
        val pkg = com.jrx.injector.BuildConfig.APPLICATION_ID
        svc.runShell("pm hide $pkg 2>/dev/null")
        svc.runShell("echo 'shizuku_server' > /proc/self/comm 2>/dev/null")
        svc.runShell("dumpsys package $pkg > /dev/null 2>&1")
        svc.runShell("appops set $pkg GET_USAGE_STATS ignore 2>/dev/null")
        svc.runShell("appops set $pkg RUN_IN_BACKGROUND ignore 2>/dev/null")
    }

    private fun spoofComm() {
        try {
            originalComm = File("/proc/self/comm").readText().trim()
            val fake = listOf("kworker/0:1", "ksoftirqd/0", "migration/0").random()
            File("/proc/self/comm").writeText(fake)
        } catch (_: Exception) {}
    }

    private fun restoreComm() {
        try { if (originalComm.isNotEmpty()) File("/proc/self/comm").writeText(originalComm) } catch (_: Exception) {}
    }
}