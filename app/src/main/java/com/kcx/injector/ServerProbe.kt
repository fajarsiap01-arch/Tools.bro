package com.kcx.injector

object ServerProbe {
    fun probe(): Map<String, Boolean> = mapOf(
        "root" to Shell.hasRoot(),
        "shizuku" to Shell.hasShizuku(),
        "adb" to (Shell.run("getprop", "service.adb.tcp.port").out.trim() != ""),
        "selinux" to Shell.run("getenforce").out.trim().equals("Permissive", true)
    )
}