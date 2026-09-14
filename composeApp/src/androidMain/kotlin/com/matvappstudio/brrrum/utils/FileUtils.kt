package com.matvappstudio.brrrum.utils

import android.content.Context
import com.matvappstudio.brrrum.domain.model.PidFileInfo
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File

actual object FileUtils : KoinComponent {
    private val context: Context by inject()

    actual fun getPidFilesFromAssets(): List<PidFileInfo> {
        val allPidFiles = mutableListOf<PidFileInfo>()
        try {
            context.assets.list("")?.filter { it.endsWith(".csv") && it != "obd2_std_PIDs.csv" }?.forEach { name ->
                allPidFiles.add(PidFileInfo(name, true))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return allPidFiles
    }

    actual fun getPidFilesFromInternalStorage(): List<PidFileInfo> {
        val files = context.filesDir.listFiles()?.filter { it.extension == "csv" } ?: emptyList()
        return files.map { file ->
            PidFileInfo(file.name, false, file.lastModified(), file.absolutePath)
        }
    }

    actual fun deletePidFile(path: String): Boolean {
        return File(path).delete()
    }

    actual fun copyFileToInternalStorage(sourcePath: String, fileName: String): Boolean {
        return try {
            val sourceFile = File(sourcePath)
            if (!sourceFile.exists()) return false
            
            val destFile = File(context.filesDir, fileName)
            sourceFile.inputStream().use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    actual fun readFileBytes(path: String): ByteArray? {
        return try {
            File(path).readBytes()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    actual fun getDatabasePath(name: String): String {
        return context.getDatabasePath(name).absolutePath
    }

    actual fun exists(path: String): Boolean {
        return File(path).exists()
    }

    actual fun writeBytes(path: String, bytes: ByteArray) {
        try {
            val file = File(path)
            file.parentFile?.mkdirs()
            file.writeBytes(bytes)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
