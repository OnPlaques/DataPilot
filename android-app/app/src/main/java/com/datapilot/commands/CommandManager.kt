package com.datapilot.commands

import android.content.Context
import android.util.Log
import com.datapilot.collectors.LocationCollector
import com.datapilot.collectors.DeviceInfoCollector
import com.datapilot.core.constants.AppConstants
import com.datapilot.network.WebSocketManager
import org.json.JSONObject

class CommandManager(private val context: Context, private val webSocketManager: WebSocketManager) {

    fun executeCommand(jsonCmd: String) {
        try {
            val payload = JSONObject(jsonCmd)
            val command = payload.optString("command")
            val timestamp = payload.optLong("timestamp")

            Log.d("CommandManager", "Executing remote command: $command")
            
            when (command) {
                AppConstants.CMD_CAPTURE_SCREENSHOT -> {
                    ScreenshotService.requestScreenshot(context)
                }
                AppConstants.CMD_GET_LOCATION -> {
                    val locationCollector = LocationCollector(context)
                    locationCollector.fetchCurrentLocation { location ->
                        if (location != null) {
                            val response = JSONObject().apply {
                                put("type", "location_update")
                                put("latitude", location.latitude)
                                put("longitude", location.longitude)
                                put("timestamp", System.currentTimeMillis())
                            }
                            webSocketManager.sendData(response.toString())
                        }
                    }
                }
                AppConstants.CMD_GET_STATUS -> {
                    val statusCollector = DeviceInfoCollector(context)
                    val status = statusCollector.getDeviceStatus()
                    val response = JSONObject().apply {
                        put("type", "device_status_update")
                        put("battery", status.battery)
                        put("isCharging", status.isCharging)
                        put("networkType", status.networkType)
                    }
                    webSocketManager.sendData(response.toString())
                }
                AppConstants.CMD_PING -> {
                    val response = JSONObject().apply {
                        put("type", "ping_response")
                        put("timestamp", System.currentTimeMillis())
                    }
                    webSocketManager.sendData(response.toString())
                }
                else -> {
                    Log.w("CommandManager", "Unknown command received: $command")
                }
            }
        } catch (e: Exception) {
            Log.e("CommandManager", "Error parsing command JSON", e)
        }
    }
}
