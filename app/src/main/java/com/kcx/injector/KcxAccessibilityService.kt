package com.kcx.injector

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class KcxAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString() ?: return
            if (pkg == "com.dts.freefireth" || pkg == "com.dts.freefiremax") {
                FridaLauncher(applicationContext).spawnAndAttach(pkg)
            }
        }
    }
    override fun onInterrupt() {}
}