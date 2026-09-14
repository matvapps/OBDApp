package com.matvappstudio.brrrum.utils

import com.matvappstudio.brrrum.domain.model.PidFileInfo
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataWithBytes
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class)
actual object FileUtils {
    actual fun getPidFilesFromAssets(): List<PidFileInfo> {
        return emptyList()
    }

    actual fun getPidFilesFromInternalStorage(): List<PidFileInfo> {
        return emptyList()
    }

    actual fun deletePidFile(path: String): Boolean {
        return NSFileManager.defaultManager.removeItemAtPath(path, null)
    }

    actual fun copyFileToInternalStorage(sourcePath: String, fileName: String): Boolean {
        return NSFileManager.defaultManager.copyItemAtPath(sourcePath, getDatabasePath(fileName), null)
    }

    actual fun readFileBytes(path: String): ByteArray? {
        val data = NSData.dataWithContentsOfFile(path) ?: return null
        return data.bytes?.readBytes(data.length.toInt())
    }

    actual fun getDatabasePath(name: String): String {
        val paths = NSFileManager.defaultManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
        val documentsDirectory = paths.first() as NSURL
        return documentsDirectory.path + "/$name"
    }

    actual fun exists(path: String): Boolean {
        return NSFileManager.defaultManager.fileExistsAtPath(path)
    }

    actual fun writeBytes(path: String, bytes: ByteArray) {
        bytes.usePinned { pinned ->
            val data = NSData.dataWithBytes(pinned.addressOf(0), bytes.size.toULong())
            data.writeToFile(path, true)
        }
    }
}
