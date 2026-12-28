package com.kcx.injector

object TweaksApplier {
    fun applyPerformance(): Shell.Result = Shell.priv(
        "setprop debug.hwui.renderer skiagl; " +
        "setprop debug.egl.hw 1; " +
        "setprop debug.sf.hw 1; " +
        "setprop debug.performance.tuning 1")
    fun applyAim(): Shell.Result = Shell.priv("setprop kcx.aim.neck 0.07")
    fun applyGraphics(): Shell.Result = Shell.priv("setprop debug.hwui.renderer opengl")
    fun applyBoost(): Shell.Result = Shell.priv(
        "stop thermal-engine 2>/dev/null; " +
        "setprop persist.sys.powerhal.enable 0")
    fun applySmartTracking(): Shell.Result = Shell.priv("setprop kcx.track.smart 1")
}