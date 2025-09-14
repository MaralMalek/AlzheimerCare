package com.example.loginapp

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.slider.Slider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.Locale

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var geofencingClient: GeofencingClient

    private lateinit var searchField: EditText
    private lateinit var radiusSlider: Slider
    private lateinit var zoneNameInput: EditText
    private lateinit var saveButton: Button
    private lateinit var zoomButton: ImageButton

    private var selectedLocation: LatLng? = null
    private var circle: Circle? = null

    private val LOCATION_PERMISSION_REQUEST_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        searchField = findViewById(R.id.searchField)
        radiusSlider = findViewById(R.id.radiusSlider)
        zoneNameInput = findViewById(R.id.zoneNameInput)
        saveButton = findViewById(R.id.saveZoneButton)
        zoomButton = findViewById(R.id.btnMyLocation)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        geofencingClient = LocationServices.getGeofencingClient(this)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)


        searchField.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(searchField.text.toString())
                true
            } else false
        }

        saveButton.setOnClickListener {
            saveSafeZone()
        }

        zoomButton.setOnClickListener {
            zoomToCurrentLocation()
        }

        radiusSlider.addOnChangeListener { _, value, _ ->
            selectedLocation?.let {
                drawSafeZone(it, value)
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        enableMyLocation()
    }

    private fun enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.isMyLocationEnabled = true
            zoomToCurrentLocation()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun zoomToCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                location?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
                } ?: Toast.makeText(this, "Location unavailable", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performSearch(location: String) {
        val geocoder = Geocoder(this, Locale.getDefault())
        val addresses = geocoder.getFromLocationName(location, 1)

        if (!addresses.isNullOrEmpty()) {
            val latLng = LatLng(addresses[0].latitude, addresses[0].longitude)
            selectedLocation = latLng
            mMap.clear()
            mMap.addMarker(MarkerOptions().position(latLng).title(location))
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
            drawSafeZone(latLng, radiusSlider.value)
        } else {
            Toast.makeText(this, "❌ Location not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun drawSafeZone(center: LatLng, radiusMeters: Float) {
        circle?.remove()
        circle = mMap.addCircle(
            CircleOptions()
                .center(center)
                .radius(radiusMeters.toDouble())
                .strokeColor(ContextCompat.getColor(this, R.color.cb_primary))
                .fillColor(ContextCompat.getColor(this, R.color.cb_selected))
                .strokeWidth(3f)
        )
    }

    private fun saveSafeZone() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        val zoneName = zoneNameInput.text.toString().trim()
        val radius = radiusSlider.value
        val location = selectedLocation

        if (userId == null) {
            Log.e("MapActivity", "❌ User is not logged in. Cannot save safe zone.")
            Toast.makeText(this, "You must be logged in to save a safe zone.", Toast.LENGTH_LONG).show()
            return
        }

        if (zoneName.isEmpty()) {
            Toast.makeText(this, "Please enter a name for the safe zone.", Toast.LENGTH_SHORT).show()
            return
        }

        if (location == null) {
            Toast.makeText(this, "Please select a location first.", Toast.LENGTH_SHORT).show()
            return
        }

        val data = mapOf(
            "label" to zoneName,
            "lat" to location.latitude,
            "lng" to location.longitude,
            "radius" to radius
        )

        FirebaseDatabase.getInstance()
            .getReference("safeZones")
            .child(userId)
            .push() // ✅ Allow multiple zones
            .setValue(data)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Safe zone saved", Toast.LENGTH_SHORT).show()
                Log.d("MapActivity", "Safe zone saved for user $userId")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Save failed: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("MapActivity", "Firebase error saving safe zone", e)
            }
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation()
            } else {
                Toast.makeText(this, "Location permission is required", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
