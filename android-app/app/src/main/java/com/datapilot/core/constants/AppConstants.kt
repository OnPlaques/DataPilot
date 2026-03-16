package com.datapilot.core.constants

object AppConstants {
    const val PREFS_NAME = "DataPilotPrefs"
    const val KEY_DEVICE_TOKEN = "device_token"
    const val KEY_DEVICE_ID = "device_id"
    
    // Network Constants
    const val TIMEOUT_READ = 30L
    const val TIMEOUT_CONNECT = 30L
    
    // Commands
    const val CMD_CAPTURE_SCREENSHOT = "capture_screenshot"
    const val CMD_GET_LOCATION = "get_location"
    const val CMD_GET_STATUS = "get_device_status"
    const val CMD_LIST_FILES = "list_files"
    const val CMD_PING = "ping_device"
    
    // Notification Channel
    const val FOREGROUND_CHANNEL_ID = "monitor_service_channel"
    const val FOREGROUND_NOTIFICATION_ID = 1001
}
