package com.datapilot.services

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.datapilot.database.AppDatabase
import com.datapilot.database.entities.NotificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedDeque

class NotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO)
    
    companion object {
        // Cache the top 15 WhatsApp messages in memory
        val topWhatsAppMessages = ConcurrentLinkedDeque<WhatsAppMessage>()
        const val MAX_WA_MESSAGES = 15
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)

        val notification = sbn?.notification ?: return
        val packageName = sbn.packageName ?: "unknown"
        val title = notification.extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        if (text.isNotBlank()) {
            Log.d("NotificationListener", "Intercepted: $packageName | Title: $title | Text: $text")
            
            // Core Notification Logic
            val entity = NotificationEntity(
                packageName = packageName,
                title = title,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            
            scope.launch {
                val db = AppDatabase.getDatabase(applicationContext)
                db.notificationDao().insert(entity)
            }
            
            // SPECIFIC WHATSAPP LOGIC
            if (packageName == "com.whatsapp" || packageName == "com.whatsapp.w4b") {
                // Determine if this is a group message ("Group Name: Sender Name")
                val isGroup = title.contains(":")
                val sender = if (isGroup) title.substringAfter(":").trim() else title
                val groupName = if (isGroup) title.substringBefore(":").trim() else null
                
                // Ignore "Checking for new messages" background payloads
                if (text != "Checking for new messages" && text != "WhatsApp Web is currently active") {
                    val waMessage = WhatsAppMessage(
                        sender = sender,
                        groupName = groupName,
                        text = text,
                        timestamp = System.currentTimeMillis()
                    )
                    
                    topWhatsAppMessages.addFirst(waMessage)
                    if (topWhatsAppMessages.size > MAX_WA_MESSAGES) {
                        topWhatsAppMessages.removeLast()
                    }
                    
                    Log.d("WhatsAppMonitor", "Cached recent WA Message from $sender")
                }
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        // Handle removal tracking if needed
    }
}

data class WhatsAppMessage(
    val sender: String,
    val groupName: String?,
    val text: String,
    val timestamp: Long
)
