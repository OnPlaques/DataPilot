package com.datapilot.collectors

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File

class WhatsAppCollector(private val context: Context) {

    /**
     * Traverses the actual Android WhatsApp Media directory to fetch recent images.
     * Requires READ_EXTERNAL_STORAGE / MANAGE_EXTERNAL_STORAGE permission.
     */
    fun getRecentImages(limit: Int = 15): List<WhatsAppMedia> {
        val resultList = mutableListOf<WhatsAppMedia>()
        try {
            // Standard path for Android 11+
            val mediaDir = File(
                Environment.getExternalStorageDirectory(),
                "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Images"
            )

            if (!mediaDir.exists() || !mediaDir.isDirectory) {
                Log.w("WhatsAppCollector", "WhatsApp Images directory not found: ${mediaDir.absolutePath}")
                return resultList
            }

            // Exclude "Sent" directory if we only want incoming, or include all
            val allFiles = mediaDir.walkTopDown()
                .filter { it.isFile && it.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp") }
                .toList()
                .sortedByDescending { it.lastModified() }
                .take(limit)

            allFiles.forEach { file ->
                resultList.add(
                    WhatsAppMedia(
                        name = file.name,
                        path = file.absolutePath,
                        size = file.length(),
                        lastModified = file.lastModified()
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("WhatsAppCollector", "Error fetching WhatsApp images", e)
        }
        return resultList
    }
}

data class WhatsAppMedia(
    val name: String,
    val path: String,
    val size: Long,
    val lastModified: Long
)
