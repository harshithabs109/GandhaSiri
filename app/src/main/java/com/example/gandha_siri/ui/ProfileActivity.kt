package com.example.gandha_siri.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.gandha_siri.R
import com.google.android.gms.location.LocationServices
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ProfileActivity : AppCompatActivity() {

    private val LOCATION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val toolbar = findViewById<MaterialToolbar>(R.id.profileToolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val btnAutoGps = findViewById<ImageButton>(R.id.btnAutoGps)
        btnAutoGps.setOnClickListener {
            fetchLocation()
        }

        val btnSave = findViewById<MaterialButton>(R.id.btnSaveProfile)
        btnSave.setOnClickListener {
            saveProfile()
        }

        loadProfile()
    }

    private fun fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_REQUEST_CODE)
            return
        }
        LocationServices.getFusedLocationProviderClient(this).lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val locString = "${location.latitude}, ${location.longitude}"
                findViewById<TextInputEditText>(R.id.editLocation).setText(locString)
                Toast.makeText(this, "Location fetched successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Could not fetch location. Turn on GPS.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_REQUEST_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchLocation()
        } else {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfile() {
        val prefs = getSharedPreferences("FarmerProfile", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("fullName", findViewById<TextInputEditText>(R.id.editFullName).text.toString())
            putString("phone", findViewById<TextInputEditText>(R.id.editPhone).text.toString())
            putString("email", findViewById<TextInputEditText>(R.id.editEmail).text.toString())
            putString("farmName", findViewById<TextInputEditText>(R.id.editFarmName).text.toString())
            putString("location", findViewById<TextInputEditText>(R.id.editLocation).text.toString())
            putString("landSize", findViewById<TextInputEditText>(R.id.editLandSize).text.toString())
            putString("aadhaar", findViewById<TextInputEditText>(R.id.editAadhaar).text.toString())
            putBoolean("profileExists", true)
            apply()
        }
        Toast.makeText(this, "Profile Saved Successfully", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun loadProfile() {
        val prefs = getSharedPreferences("FarmerProfile", Context.MODE_PRIVATE)
        if (prefs.getBoolean("profileExists", false)) {
            findViewById<TextInputEditText>(R.id.editFullName).setText(prefs.getString("fullName", ""))
            findViewById<TextInputEditText>(R.id.editPhone).setText(prefs.getString("phone", ""))
            findViewById<TextInputEditText>(R.id.editEmail).setText(prefs.getString("email", ""))
            findViewById<TextInputEditText>(R.id.editFarmName).setText(prefs.getString("farmName", ""))
            findViewById<TextInputEditText>(R.id.editLocation).setText(prefs.getString("location", ""))
            findViewById<TextInputEditText>(R.id.editLandSize).setText(prefs.getString("landSize", ""))
            findViewById<TextInputEditText>(R.id.editAadhaar).setText(prefs.getString("aadhaar", ""))
        }
        // Auto-generate farmer ID
        val farmerId = "FMR-" + (prefs.getString("phone", "XXXX") ?: "XXXX").takeLast(4) + "-2026"
        findViewById<TextInputEditText>(R.id.editFarmerId).setText(farmerId)
    }
}
