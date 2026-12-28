package com.kcx.injector

import java.io.DataOutputStream

object Shell {
    data class Result(val code: Int, val out: String, val err: String)

    fun hasRoot(): Boolean = run("su", "-c", "id").let { it.code == 0 && it.out.contains("uid=0") }
    fun hasShizuku(): Boolean = try {
        Runtime.getRuntime().exec(arrayOf("sh", "-c", "command -v rish")).waitFor() == 0
    } catch (_: Throwable) { false }

    fun run(vararg cmd: String): Result = try {
        val p = ProcessBuilder(*cmd).redirectErrorStream(false).start()
        val out = p.inputStream.bufferedReader().readText()
        val err = p.errorStream.bufferedReader().readText()
        val code = p.waitFor()
        Result(code, out, err)
    } catch (t: Throwable) { Result(-1, "", t.message ?: "") }

    fun root(cmd: String): Result {
        if (!hasRoot()) return Result(-1, "", "no root")
        return try {
            val p = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(p.outputStream)
            os.writeBytes(cmd + "\nexit\n")
            os.flush()
            val out = p.inputStream.bufferedReader().readText()
            val code = p.waitFor()
            Result(code, out, "")
        } catch (t: Throwable) { Result(-1, "", t.message ?: "") }
    }

    fun shizuku(cmd: String): Result = run("rish", "-c", cmd)

    fun priv(cmd: String): Result {
        val r = root(cmd)
        if (r.code == 0) return r
        return shizuku(cmd)
    }
}