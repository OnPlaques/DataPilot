package com.datapilot.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.datapilot.services.MonitorService
import com.datapilot.services.NotificationListener

// Note: Ensure Theme.AppCompat is used in manifest
class MainActivity : AppCompatActivity() {

    private val PERMISSION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Very basic programmatic layout for scaffolding
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "DataPilot Control Center"
            textSize = 24f
            setPadding(0, 0, 0, 32)
        }

        val btnPermissions = Button(this).apply {
            text = "Grant Runtime Permissions"
            setOnClickListener {
                if (!PermissionHelper.hasAllPermissions(this@MainActivity)) {
                    ActivityCompat.requestPermissions(
                        this@MainActivity,
                        PermissionHelper.REQUIRED_PERMISSIONS,
                        PERMISSION_REQUEST_CODE
                    )
                } else {
                    Toast.makeText(context, "Permissions already granted", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnNotificationAccess = Button(this).apply {
            text = "Grant Notification Access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        val btnStartService = Button(this).apply {
            text = "Start Monitor Service"
            setOnClickListener {
                if (PermissionHelper.hasAllPermissions(context)) {
                    startForegroundService(Intent(context, MonitorService::class.java))
                    Toast.makeText(context, "Service started", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please grant permissions first", Toast.LENGTH_LONG).show()
                }
            }
        }

        layout.addView(title)
        layout.addView(btnPermissions)
        layout.addView(btnNotificationAccess)
        layout.addView(btnStartService)

        setContentView(layout)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (PermissionHelper.hasAllPermissions(this)) {
                Toast.makeText(this, "All permissions granted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Some permissions were denied.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
