package com.jrx.injector.core.service

import com.jrx.injector.core.IFileService
import java.io.File

class FileUserService : IFileService.Stub() {
    override fun writePref(path: String, key: String, value: String) {
        try {
            val file = File(path)
            if (!file.exists()) return
            val content = file.readText()
            val regex = Regex("(<string name=\"${Regex.escape(key)}\">)(.*?)(</string>)")
            val updated = if (regex.containsMatchIn(content))
                regex.replace(content) { m -> m.groupValues[1] + value + m.groupValues[3] }
            else
                content.replace("</map>", "    <string name=\"$key\">$value</string>\n</map>")
            file.writeText(updated)
        } catch (_: Exception) {}
    }

    override fun readPref(path: String, key: String): String = try {
        val content = File(path).readText()
        Regex("<string name=\"${Regex.escape(key)}\">(.*?)</string>")
            .find(content)?.groupValues?.get(1) ?: ""
    } catch (_: Exception) { "" }

    override fun fileExists(path: String): Boolean = try { File(path).exists() } catch (_: Exception) { false }
    override fun deleteFile(path: String) { try { File(path).delete() } catch (_: Exception) {} }
}