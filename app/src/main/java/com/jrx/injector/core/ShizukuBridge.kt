package com.jrx.injector.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper
import rikka.shizuku.SystemServiceHelper
import java.util.concurrent.atomic.AtomicBoolean

object ShizukuBridge {
    private const val PERM_CODE = 1001
    private val ready = AtomicBoolean(false)
    private val granted = AtomicBoolean(false)

    val isReady: Boolean get() = ready.get() && granted.get()

    fun init(ctx: Context) {
        Shizuku.addBinderReceivedListenerSticky {
            if (Shizuku.isPreV11()) return@addBinderReceivedListenerSticky
            granted.set(Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED)
            if (!granted.get()) Shizuku.requestPermission(PERM_CODE)
            ready.set(true)
        }
        Shizuku.addBinderDeadListener {
            ready.set(false); granted.set(false)
        }
        Shizuku.addRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == PERM_CODE) granted.set(grantResult == PackageManager.PERMISSION_GRANTED)
        }
    }

    fun requestPermission() {
        if (!Shizuku.isPreV11() && !granted.get()) Shizuku.requestPermission(PERM_CODE)
    }

    fun getSystemService(name: String): IBinder =
        ShizukuBinderWrapper(SystemServiceHelper.getSystemService(name))

    fun getInputManager(): Any? = try {
        val b = getSystemService("input")
        val cls = Class.forName("android.hardware.input.IInputManager\$Stub")
        cls.getMethod("asInterface", IBinder::class.java).invoke(null, b)
    } catch (_: Exception) { null }

    fun getPackageManager(): Any? = try {
        val b = getSystemService("package")
        val cls = Class.forName("android.content.pm.IPackageManager\$Stub")
        cls.getMethod("asInterface", IBinder::class.java).invoke(null, b)
    } catch (_: Exception) { null }

    fun bindUserService(
        ctx: Context,
        clazz: Class<*>,
        suffix: String,
        version: Int,
        cb: ServiceConnection
    ) {
        val args = Shizuku.UserServiceArgs(ComponentName(ctx.packageName, clazz.name))
            .daemon(false)
            .processNameSuffix(suffix)
            .debuggable(false)
            .version(version)
        Shizuku.bindUserService(args, cb)
    }
}