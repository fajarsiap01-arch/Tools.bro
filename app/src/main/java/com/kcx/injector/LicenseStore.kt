package com.kcx.injector

import android.content.Context

class LicenseStore(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("kcx", Context.MODE_PRIVATE)
    private val validKeys = setOf(
        "putzi", "kcx", "Kcx2024", "KCX-PRO-2024", "KCX-VIP-LIFETIME"
    )
    fun isLicensed(): Boolean = prefs.getBoolean("licensed", false)
    fun attemptLicense(key: String): Boolean {
        val k = key.trim()
        val ok = validKeys.contains(k) || k.startsWith("KCX-")
        if (ok) prefs.edit().putBoolean("licensed", true).apply()
        return ok
    }
    fun clear() { prefs.edit().clear().apply() }
}