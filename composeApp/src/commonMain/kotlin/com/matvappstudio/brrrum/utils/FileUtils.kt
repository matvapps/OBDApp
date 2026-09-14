package com.matvappstudio.brrrum.utils

import com.matvappstudio.brrrum.domain.model.PidFileInfo

expect object FileUtils {
    fun getPidFilesFromAssets(): List<PidFileInfo>
    fun getPidFilesFromInternalStorage(): List<PidFileInfo>
    fun deletePidFile(path: String): Boolean
    fun copyFileToInternalStorage(sourcePath: String, fileName: String): Boolean
    fun readFileBytes(path: String): ByteArray?
    fun getDatabasePath(name: String): String
    fun exists(path: String): Boolean
    fun writeBytes(path: String, bytes: ByteArray)
}
