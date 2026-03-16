package com.datapilot.network

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.datapilot.core.config.AppConfig
import okhttp3.*
import org.json.JSONObject

class WebSocketManager(private val deviceToken: String) {

    private var webSocket: WebSocket? = null
    private val client = OkHttpClient()
    private var isConnected = false
    private var retryCount = 0
    private val maxRetries = 5
    private val handler = Handler(Looper.getMainLooper())

    fun connect() {
        if (isConnected) return
        
        Log.d("WebSocket", "Attempting connection to ${AppConfig.WEBSOCKET_URL}...")
        val request = Request.Builder()
            .url("${AppConfig.WEBSOCKET_URL}?token=$deviceToken")
            .build()
            
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d("WebSocket", "Connected to Server")
                isConnected = true
                retryCount = 0 // Reset retry count on successful connection
                
                // Register device with backend
                val registerPayload = JSONObject().apply {
                    put("type", "register_device")
                    put("deviceId", "device_id_placeholder") // Replace with actual ID
                }
                webSocket.send(registerPayload.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d("WebSocket", "Message received: $text")
                handleIncomingCommand(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d("WebSocket", "Closing: $reason")
                isConnected = false
                webSocket.close(1000, null)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("WebSocket", "Error: ${t.message}", t)
                isConnected = false
                scheduleReconnect()
            }
        })
    }
    
    fun sendData(payload: String) {
        if (isConnected) {
            webSocket?.send(payload)
        } else {
            Log.w("WebSocket", "Cannot send data. WebSocket is disconnected. Queuing payload for later...")
            // TODO: Implement a local queue via Room database for failed uploads
        }
    }
    
    private fun handleIncomingCommand(jsonStr: String) {
        // Routed via CommandManager in actual implementation
        // e.g. parse JSON `{"command": "capture_screenshot"}` -> trigger ScreenshotService
    }
    
    private fun scheduleReconnect() {
        if (retryCount >= maxRetries) {
            Log.e("WebSocket", "Max retries reached. Will attempt again on next network state change.")
            return
        }
        
        // Exponential backoff: 2s, 4s, 8s, 16s...
        val delayMs = (2000L * Math.pow(2.0, retryCount.toDouble())).toLong()
        retryCount++
        
        Log.d("WebSocket", "Scheduling reconnect attempt $retryCount in ${delayMs}ms")
        handler.postDelayed({
            connect()
        }, delayMs)
    }
    
    fun disconnect() {
        isConnected = false
        handler.removeCallbacksAndMessages(null) // Cancel reconnects
        webSocket?.close(1000, "Device Disconnecting")
        client.dispatcher.executorService.shutdown()
    }
}
