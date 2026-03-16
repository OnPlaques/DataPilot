package com.datapilot.collectors

import android.os.Environment
import android.util.Log
import java.io.File

class FileCollector {

    fun listDirectory(path: String = Environment.getExternalStorageDirectory().absolutePath): List<FileInfo> {
        val result = mutableListOf<FileInfo>()
        val dir = File(path)

        if (!dir.exists() || !dir.isDirectory) {
            Log.e("FileCollector", "Invalid directory: $path")
            return result
        }

        // Needs READ_EXTERNAL_STORAGE / MANAGE_EXTERNAL_STORAGE permission
        dir.listFiles()?.forEach { file ->
            result.add(
                FileInfo(
                    name = file.name,
                    path = file.absolutePath,
                    isDirectory = file.isDirectory,
                    size = if (file.isDirectory) 0 else file.length(),
                    lastModified = file.lastModified()
                )
            )
        }
        
        return result.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
    }
}

data class FileInfo(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long
)
