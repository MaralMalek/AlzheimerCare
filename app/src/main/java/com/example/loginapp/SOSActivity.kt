package com.example.loginapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class SOSActivity : AppCompatActivity() {

    private var emergencyNumber: String? = null
    private var emergencyMessage: String? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLocation: Location? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sos)


        val prefs = getSharedPreferences("sos_prefs", MODE_PRIVATE)
        emergencyNumber = prefs.getString("emergency_number", null)
        emergencyMessage = prefs.getString("emergency_message", "This is an SOS alert.")

        val sendButton = findViewById<Button>(R.id.sendSOSButton)


        if (emergencyNumber.isNullOrBlank() || emergencyMessage.isNullOrBlank()) {
            Toast.makeText(this, "Emergency number or message not set", Toast.LENGTH_LONG).show()
            sendButton.isEnabled = false
        }


        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    currentLocation = location
                } else {
                    Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
        }


        sendButton.setOnClickListener {
            if (currentLocation == null) {
                Toast.makeText(this, "Location not available yet", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val locationUrl = "https://www.google.com/maps?q=${currentLocation!!.latitude},${currentLocation!!.longitude}"
            val finalMessage = "$emergencyMessage\n\n📍 My current location:\n$locationUrl"

            val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$emergencyNumber")
                putExtra("sms_body", finalMessage)
            }

            startActivity(smsIntent)
        }
    }
}
