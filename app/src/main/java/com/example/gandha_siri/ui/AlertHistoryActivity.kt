package com.example.gandha_siri.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.example.gandha_siri.R
import com.example.gandha_siri.adapter.AlertHistoryAdapter
import com.example.gandha_siri.database.AppDatabase

class AlertHistoryActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alert_history)

        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "tree-db")
            .fallbackToDestructiveMigration(true)
            .build()
        recyclerView = findViewById(R.id.alertHistoryRecycler)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val sentinelSwitch = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.sentinelSwitch)
        
        val sensorManager = getSystemService(android.content.Context.SENSOR_SERVICE) as android.hardware.SensorManager
        val accelerometer = sensorManager.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER)
        
        val sensorListener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent?) {
                if (event != null) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    
                    val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble()) - android.hardware.SensorManager.GRAVITY_EARTH
                    if (acceleration > 5) {
                        android.widget.Toast.makeText(this@AlertHistoryActivity, "Motion Detected! Triggering Alarm...", android.widget.Toast.LENGTH_SHORT).show()
                        sentinelSwitch.isChecked = false // Reset after trigger to avoid spam
                    }
                }
            }
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) {}
        }

        sentinelSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                sensorManager.registerListener(sensorListener, accelerometer, android.hardware.SensorManager.SENSOR_DELAY_NORMAL)
                android.widget.Toast.makeText(this, "Sentinel Mode Activated. Device armed.", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                sensorManager.unregisterListener(sensorListener)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Thread {
            val alerts = db.alertHistoryDao().getAllAlerts()
            runOnUiThread { recyclerView.adapter = AlertHistoryAdapter(alerts) }
        }.start()
    }
}
