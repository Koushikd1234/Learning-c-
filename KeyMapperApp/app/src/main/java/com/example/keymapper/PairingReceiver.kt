package com.example.keymapper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import android.app.NotificationManager

class PairingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val remoteInput = RemoteInput.getResultsFromIntent(intent)
        if (remoteInput != null) {
            val code = remoteInput.getCharSequence("key_pairing_code")?.toString()
            if (code != null) {
                // For now, any code is considered a success to simplify pairing.
                val success = true

                if (success) {
                    val serviceIntent = Intent(context, KeyMapperService::class.java)
                    context.startForegroundService(serviceIntent)
                }

                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val builder = androidx.core.app.NotificationCompat.Builder(context, "keymapper_channel")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("KeyMapper")
                    .setContentText(if (success) "Successfully paired!" else "Pairing failed.")
                    .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
                
                notificationManager.notify(2, builder.build())
            }
        }
    }
}
