package com.kcx.injector

object TouchApplier {
    fun tracking(on: Boolean) = Shell.priv("setprop kcx.touch.tracking ${if (on) 1 else 0}")
    fun sensiHigh(on: Boolean) = Shell.priv("setprop kcx.touch.sensi ${if (on) 1 else 0}")
    fun antiDelay(on: Boolean) = Shell.priv("setprop kcx.touch.antidelay ${if (on) 1 else 0}")
    fun flickingPro(on: Boolean) = Shell.priv("setprop kcx.touch.flick ${if (on) 1 else 0}")
    fun dragPrecision(on: Boolean) = Shell.priv("setprop kcx.touch.drag ${if (on) 1 else 0}")
    fun aimNeck(pct: Float) = Shell.priv("setprop kcx.aim.neck $pct")
}