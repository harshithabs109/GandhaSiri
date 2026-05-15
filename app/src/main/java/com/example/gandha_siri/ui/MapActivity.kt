package com.example.gandha_siri.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.room.Room
import com.example.gandha_siri.R
import com.example.gandha_siri.database.AppDatabase
import com.example.gandha_siri.utils.MaturityCalculator
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var db: AppDatabase
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var map: GoogleMap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "tree-db")
            .fallbackToDestructiveMigration(true)
            .build()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.treeMap) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        enableUserLocation()
        loadTreeMarkers()
    }

    private fun enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            map?.isMyLocationEnabled = true

            // Zoom to user location on launch
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val userLatLng = LatLng(location.latitude, location.longitude)
                    map?.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                } else {
                    android.widget.Toast.makeText(this, "Please turn on GPS to zoom to your location", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_REQUEST)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_REQUEST && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            enableUserLocation()
        } else {
            android.widget.Toast.makeText(this, "Location permission denied. Map will not show your location.", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadTreeMarkers() {
        Thread {
            val trees = db.treeDao().getAllTrees().filter { it.latitude != 0.0 || it.longitude != 0.0 }
            runOnUiThread {
                var firstPosition: LatLng? = null
                trees.forEachIndexed { index, tree ->
                    val position = LatLng(tree.latitude, tree.longitude)
                    if (firstPosition == null) firstPosition = position
                    val hue = when (tree.healthStatus) {
                        "Healthy" -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN
                        "Stunted" -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_YELLOW
                        else -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED
                    }

                    map?.addMarker(
                        MarkerOptions()
                            .position(position)
                            .title(tree.treeTagId)
                            .snippet(
                                getString(
                                    R.string.map_marker_snippet,
                                    tree.girthCm,
                                    tree.ageYears,
                                    MaturityCalculator.heartwoodPercent(tree.girthCm, tree.ageYears)
                                )
                            )
                            .icon(com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(hue))
                    )
                }
                // Removed fallback zoom to firstPosition to prioritize user location
            }
        }.start()
    }

    companion object {
        private const val LOCATION_REQUEST = 44
    }
}
