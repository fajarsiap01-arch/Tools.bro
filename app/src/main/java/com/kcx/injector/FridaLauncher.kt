package com.kcx.injector

import android.content.Context
import java.io.File
import java.io.FileOutputStream

class FridaLauncher(private val ctx: Context) {
    private val port: Int = 27042 + (System.nanoTime().toInt() and 7)

    fun spawnAndAttach(packageName: String) {
        val binary = extract("frida-server", "k_" + Integer.toHexString(packageName.hashCode())) ?: return
        val script = extract("script.js", "s.js") ?: return
        val aimNeck = readProp("kcx.aim.neck", "0.07")
        val tracking = readProp("kcx.touch.tracking", "1")
        val sensi = readProp("kcx.touch.sensi", "1")
        val antiDelay = readProp("kcx.touch.antidelay", "1")
        val flick = readProp("kcx.touch.flick", "1")
        val drag = readProp("kcx.touch.drag", "1")

        val inject = """
            (function(){
              var CFG = { aimNeck: $aimNeck, tracking: $tracking, sensiHigh: $sensi,
                          antiDelay: $antiDelay, flickingPro: $flick, dragPrecision: $drag };
              send('kcx.cfg', CFG);
            })();
        """.trimIndent()
        val combined = File(ctx.filesDir, "s.js")
        try { combined.writeText(inject + "\n" + script.readText()) } catch (_: Throwable) {}

        val cmd = if (Shell.hasRoot()) {
            "su -c '${binary.absolutePath} -l 127.0.0.1:$port -D -f $packageName -l ${combined.absolutePath} &'"
        } else {
            "${binary.absolutePath} -l 127.0.0.1:$port -D -f $packageName -l ${combined.absolutePath}"
        }
        val p = ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true).start()
        Thread {
            try { p.inputStream.bufferedReader().use { r -> while (r.readLine() != null) {} } } catch (_: Throwable) {}
        }.start()
    }

    private fun readProp(name: String, def: String): String {
        val r = Shell.priv("getprop $name").out.trim()
        return r.ifEmpty { def }
    }

    private fun extract(asset: String, name: String): File? {
        val out = File(ctx.filesDir, name)
        if (out.exists() && out.canExecute() && out.length() > 0) return out
        return try {
            ctx.assets.open(asset).use { ins -> FileOutputStream(out).use { outs -> ins.copyTo(outs) } }
            out.setExecutable(true, true)
            out
        } catch (_: Throwable) { null }
    }
}