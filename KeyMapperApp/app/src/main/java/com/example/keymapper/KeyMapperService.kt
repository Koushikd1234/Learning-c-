package com.example.keymapper

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class KeyMapperService : Service() {

    override fun onCreate() {
        super.onCreate()
        startForeground(1, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // This is where you would implement the actual key and mouse event listening.
        // For now, we'll just log a message to indicate that the service is running.
        android.util.Log.i("KeyMapperService", "KeyMapperService is running.")
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("keymapper_service_channel", "KeyMapper Service", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        return androidx.core.app.NotificationCompat.Builder(this, "keymapper_service_channel")
            .setContentTitle("KeyMapper Active")
            .setContentText("Listening for key and mouse events.")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }
}
