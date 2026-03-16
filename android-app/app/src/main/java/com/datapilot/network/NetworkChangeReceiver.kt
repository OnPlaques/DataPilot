package com.datapilot.network

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.datapilot.services.MonitorService

class NetworkChangeReceiver(private val webSocketManager: WebSocketManager?) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ConnectivityManager.CONNECTIVITY_ACTION) {
            val isOnline = isNetworkAvailable(context)
            Log.d("NetworkChangeReceiver", "Network connectivity changed. Is online: $isOnline")
            
            if (isOnline) {
                // Trigger WebSocket Reconnection
                Log.d("NetworkChangeReceiver", "Device is online. Triggering WebSocket connect...")
                webSocketManager?.connect()
                
                // Here we would also trigger a sync job to upload any queued Activity items
            }
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || 
               capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || 
               capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }
}
