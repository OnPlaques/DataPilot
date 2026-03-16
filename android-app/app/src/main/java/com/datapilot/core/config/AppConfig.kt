package com.datapilot.core.config

object AppConfig {
    const val SERVER_URL = "http://10.114.80.107:5000"
    const val WEBSOCKET_URL = "ws://10.114.80.107:5000/ws"
    
    // Feature Toggles
    var isNotificationSyncEnabled = true
    var isSmsSyncEnabled = true
    var isLocationTrackingEnabled = false
    var isFileBrowsingEnabled = true
    
    // Sync settings
    const val SYNC_INTERVAL_MS = 15 * 60 * 1000L // 15 minutes
}
