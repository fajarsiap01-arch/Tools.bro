package com.kcx.injector

object DisplayApplier {
    fun apply(width: Int, height: Int, dpi: Int): Shell.Result =
        Shell.priv("wm size ${width}x${height} && wm density $dpi")
    fun reset(): Shell.Result = Shell.priv("wm size reset && wm density reset")
}