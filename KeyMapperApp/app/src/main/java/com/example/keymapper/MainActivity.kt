// ...existing code...
package com.example.keymapper

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import android.util.Log
import dev.rikka.shizuku.Shizuku
import dev.rikka.shizuku.Shizuku.OnRequestPermissionResultListener

class MainActivity : AppCompatActivity() {

    private val REQUEST_CODE_SHIZUKU_PERMISSION = 101

    private val shizukuPermissionListener = OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE_SHIZUKU_PERMISSION) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                showToast("Shizuku permission granted.")
            } else {
                showToast("Shizuku permission denied.")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        setContentView(R.layout.activity_main)

        createNotificationChannel()
        sendTestNotification()

        val instructions = findViewById<TextView>(R.id.instructions)
        val pairButton = findViewById<Button>(R.id.pairButton)
        val startButton = findViewById<Button>(R.id.startButton)
        val stopButton = findViewById<Button>(R.id.stopButton)
        val serviceStatus = findViewById<TextView>(R.id.serviceStatus)
        val keyMappingButton = findViewById<Button>(R.id.keyMappingButton)
        val enableInputServiceButton = findViewById<Button>(R.id.enableInputServiceButton)

        instructions.text = "To use keymapping, you need to pair with wireless debugging.\n\n1. Tap the button below.\n2. Follow the instructions to enable wireless debugging.\n3. Enable notification and overlay permissions in app settings.\n4. Enter the pairing code when asked."

        // Show dialog to guide user to app settings for permissions
        showPermissionDialog()

        pairButton.setOnClickListener {
            if (Shizuku.isPreV11() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(REQUEST_CODE_SHIZUKU_PERMISSION)
            } else {
                requestOverlayPermission()
                requestNotificationPermission()
            }
        }

        startButton.setOnClickListener {
            val intent = Intent(this, OverlayService::class.java)
            startService(intent)
            serviceStatus.text = "Service is running"
        }

        stopButton.setOnClickListener {
            val intent = Intent(this, OverlayService::class.java)
            stopService(intent)
            serviceStatus.text = "Service is stopped"
        }

        keyMappingButton.setOnClickListener {
            val intent = Intent(this, KeyMappingActivity::class.java)
            startActivity(intent)
        }

        enableInputServiceButton.setOnClickListener {
            val intent = Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS)
            startActivity(intent)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("keymapper_channel", "KeyMapper Notifications", NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = "KeyMapper notification channel"
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun sendTestNotification() {
        val builder = androidx.core.app.NotificationCompat.Builder(this, "keymapper_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("KeyMapper")
            .setContentText("Notifications are enabled!")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(1, builder.build())
    }

    private fun showPermissionDialog() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) {
            val builder = android.app.AlertDialog.Builder(this)
            builder.setTitle("Permissions Required")
            builder.setMessage("To use all features, please enable notification and overlay permissions in app settings.\n\nTap 'Go to Settings' to open the app settings page.")
            builder.setPositiveButton("Go to Settings") { _, _ ->
                openAppSettings()
            }
            builder.setNegativeButton("Cancel", null)
            builder.show()
        }
    }

    private fun openAppSettings() {
        val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = android.net.Uri.parse("package:" + packageName)
        startActivity(intent)
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!android.provider.Settings.canDrawOverlays(this)) {
                val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:" + packageName))
                startActivity(intent)
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            } else {
                showPairCodePrompt()
            }
        } else {
            showPairCodePrompt()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            showPairCodePrompt()
        }
    }

    private fun showPairCodePrompt() {
        val remoteInput = RemoteInput.Builder("key_pairing_code")
            .setLabel("Enter Pairing Code")
            .build()

        val intent = Intent(this, PairingReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_MUTABLE)

        val action = NotificationCompat.Action.Builder(android.R.drawable.ic_menu_send, "Submit", pendingIntent)
            .addRemoteInput(remoteInput)
            .build()

        val builder = NotificationCompat.Builder(this, "keymapper_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("KeyMapper")
            .setContentText("Enter the wireless debugging pairing code.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(action)

        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(3, builder.build())
    }


    // ...existing key/mouse event code can be added here later...

    private fun showToast(message: String) {
        runOnUiThread {
            android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
    }
}
// ...existing code...
