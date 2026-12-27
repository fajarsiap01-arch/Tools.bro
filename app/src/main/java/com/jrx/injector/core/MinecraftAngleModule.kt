package com.jrx.injector.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.IBinder
import com.jrx.injector.core.IFileService
import com.jrx.injector.core.service.FileUserService

object MinecraftAngleModule {
    var enabled: Boolean = false
        private set

    private var fileSvc: IFileService? = null

    private val freeFirePackages = listOf(
        "com.dts.freefireth",
        "com.dts.freefiremax",
        "com.garena.freefire"
    )

    fun enable(ctx: Context) {
        enabled = true
        ShizukuBridge.bindUserService(ctx, FileUserService::class.java, "file", 1,
            object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                    fileSvc = IFileService.Stub.asInterface(binder)
                    applyTextureOverride()
                }
                override fun onServiceDisconnected(name: ComponentName?) { fileSvc = null }
            })
    }

    fun disable() { enabled = false }

    private fun applyTextureOverride() {
        val svc = fileSvc ?: return
        val overrides = mapOf(
            "texture.filterMode" to "0",
            "mipmap.enabled" to "false",
            "shadow.distance" to "0",
            "lod.bias" to "0.0",
            "vSyncCount" to "0",
            "anisotropicFiltering" to "0",
            "unity.player.quality" to "0"
        )
        for (pkg in freeFirePackages) {
            val path = "/data/data/$pkg/shared_prefs/${pkg}.v2.playerprefs.xml"
            if (svc.fileExists(path)) {
                overrides.forEach { (k, v) -> svc.writePref(path, k, v) }
            }
        }
    }
}