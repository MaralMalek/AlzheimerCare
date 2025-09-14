package com.example.loginapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return

        if (geofencingEvent.hasError()) {
            Log.e("GeofenceReceiver", "Error: ${geofencingEvent.errorCode}")
            return
        }

        if (geofencingEvent.geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT) {
            Log.d("GeofenceReceiver", "User exited the safe zone!")


            showNotification(context)


            playSiren(context)


            sendEmergencySMS(context)


            startLiveLocationService(context)
        }
    }

    private fun showNotification(context: Context) {
        val channelId = "care_alerts"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Care Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "Alerts when patient exits safe zone"
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⚠️ Alert")
            .setContentText("Patient exited safe zone!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(1001, notification)
    }

    private fun playSiren(context: Context) {
        try {
            val mediaPlayer = MediaPlayer.create(context, R.raw.siren)
            mediaPlayer?.start()
        } catch (e: Exception) {
            Log.e("GeofenceReceiver", "Siren error: ${e.message}")
        }
    }

    private fun sendEmergencySMS(context: Context) {
        val prefs = context.getSharedPreferences("info_prefs", Context.MODE_PRIVATE)
        val number = prefs.getString("emergency_number", null)
        val message = prefs.getString("emergency_message", "🚨 I left the safe zone!")

        if (number.isNullOrBlank()) {
            Log.w("GeofenceReceiver", "No emergency number set")
            return
        }

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w("GeofenceReceiver", "SMS permission not granted")
            return
        }

        try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(number, null, message, null, null)
            Log.d("GeofenceReceiver", "SMS sent to $number")
        } catch (e: Exception) {
            Log.e("GeofenceReceiver", "Failed to send SMS: ${e.message}")
        }
    }

    private fun startLiveLocationService(context: Context) {
        val liveIntent = Intent(context, LiveLocationService::class.java)
        ContextCompat.startForegroundService(context, liveIntent)
    }
}
