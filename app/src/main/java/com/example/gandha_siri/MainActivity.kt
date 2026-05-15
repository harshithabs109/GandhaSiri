package com.example.gandha_siri

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.example.gandha_siri.adapter.TreeAdapter
import com.example.gandha_siri.auth.AuthManager
import com.example.gandha_siri.database.AlertHistory
import com.example.gandha_siri.database.AppDatabase
import com.example.gandha_siri.ui.GrowthTrackerActivity
import com.example.gandha_siri.ui.AlertHistoryActivity
import com.example.gandha_siri.ui.ChatbotActivity
import com.example.gandha_siri.ui.ContactsActivity
import com.example.gandha_siri.ui.LegalGuideActivity
import com.example.gandha_siri.ui.MapActivity
import com.example.gandha_siri.ui.SecurityChecklistActivity
import com.example.gandha_siri.ui.TreeDetailActivity
import com.example.gandha_siri.database.Tree
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recyclerView: RecyclerView
    private lateinit var totalTreesValue: TextView
    private lateinit var alertsValue: TextView
    private lateinit var avgGirthValue: TextView
    private lateinit var lastUpdateValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!AuthManager.isLoggedIn(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        val addBtn = findViewById<View>(R.id.addTreeBtn)
        val panicBtn = findViewById<Button>(R.id.panicBtn)
        val editProfileBtn = findViewById<View>(R.id.editProfileBtn)
        totalTreesValue = findViewById(R.id.totalTreesValue)
        alertsValue = findViewById(R.id.alertsValue)
        avgGirthValue = findViewById(R.id.avgGirthValue)
        lastUpdateValue = findViewById(R.id.lastUpdateValue)
        recyclerView = findViewById(R.id.treeRecycler)

        recyclerView.layoutManager = LinearLayoutManager(this)

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tree-db"
        ).fallbackToDestructiveMigration(true).build()

        addBtn.setOnClickListener {
            startActivity(Intent(this, AddTreeActivity::class.java))
        }

        panicBtn.setOnClickListener {
            sendPanicAlert()
        }

        editProfileBtn.setOnClickListener {
            startActivity(Intent(this, LegalGuideActivity::class.java))
        }

        findViewById<View>(R.id.analyticsBtn).setOnClickListener {
            startActivity(Intent(this, GrowthTrackerActivity::class.java))
        }

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_map -> {
                    startActivity(Intent(this, MapActivity::class.java))
                    false
                }
                R.id.nav_alerts -> {
                    startActivity(Intent(this, AlertHistoryActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, com.example.gandha_siri.ui.ProfileActivity::class.java))
                    false
                }
                R.id.nav_menu -> {
                    startActivity(Intent(this, MenuActivity::class.java))
                    false
                }
                else -> false
            }
        }

        createAlertNotificationChannel()
        setupBackgroundSync()
    }

    private fun setupBackgroundSync() {
        val workRequest = androidx.work.PeriodicWorkRequestBuilder<com.example.gandha_siri.worker.SyncWorker>(15, java.util.concurrent.TimeUnit.MINUTES)
            .setConstraints(androidx.work.Constraints.Builder().setRequiredNetworkType(androidx.work.NetworkType.CONNECTED).build())
            .build()
        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "SandalGuardSync",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    override fun onResume() {
        super.onResume()
        loadTrees()
    }

    private fun loadTrees() {
        Thread {
            val trees = db.treeDao().getAllTrees()
            runOnUiThread {
                bindDashboardStats(trees)
                recyclerView.adapter = TreeAdapter(trees) { tree ->
                    startActivity(
                        Intent(this, TreeDetailActivity::class.java)
                            .putExtra(TreeDetailActivity.EXTRA_TREE_ID, tree.id)
                    )
                }
            }
        }.start()
    }

    private fun bindDashboardStats(trees: List<Tree>) {
        totalTreesValue.text = trees.size.toString()
        Thread {
            val alertCount = db.alertHistoryDao().getAlertCount()
            runOnUiThread { alertsValue.text = alertCount.toString() }
        }.start()

        val averageGirth = trees.map { it.girthCm }.average()

        val emptyStateLayout = findViewById<View>(R.id.emptyStateLayout)
        val progressCircle = findViewById<android.widget.ProgressBar>(R.id.avgGirthProgress)

        if (trees.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyStateLayout.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyStateLayout.visibility = View.GONE
        }

        if (trees.isEmpty() || averageGirth.isNaN()) {
            avgGirthValue.text = "-"
            progressCircle.progress = 0
        } else {
            val avgInt = averageGirth.toInt()
            avgGirthValue.text = "$avgInt"
            progressCircle.progress = avgInt
        }

        val lastUpdateMillis = trees.maxOfOrNull { it.createdAtMillis }
        lastUpdateValue.text = if (lastUpdateMillis == null) {
            getString(R.string.stat_no_update)
        } else {
            SimpleDateFormat("dd MMM", Locale.US).format(Date(lastUpdateMillis))
        }
    }

    private fun sendPanicAlert() {
        val missingPermissions = mutableListOf<String>()
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            missingPermissions.add(Manifest.permission.SEND_SMS)
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            missingPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            missingPermissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), PANIC_PERMISSION_REQUEST)
            return
        }

        sendPanicAlertWithPermission()
    }

    @Suppress("MissingPermission")
    private fun sendPanicAlertWithPermission() {
        LocationServices.getFusedLocationProviderClient(this).lastLocation
            .addOnSuccessListener { location ->
                val latitude = location?.latitude ?: 0.0
                val longitude = location?.longitude ?: 0.0
                val mapLink = "https://maps.google.com/?q=$latitude,$longitude"
                val message = getString(R.string.panic_sms_message, mapLink)

                Thread {
                    val contacts = db.contactDao().getSelectedContacts()
                    if (contacts.isNotEmpty()) {
                        val smsManager = SmsManager.getDefault()
                        contacts.forEach { smsManager.sendTextMessage(it.phone, null, message, null, null) }
                    }
                    db.alertHistoryDao().insert(
                        AlertHistory(
                            message = message,
                            latitude = latitude,
                            longitude = longitude,
                            contactCount = contacts.size,
                            sentAtMillis = System.currentTimeMillis()
                        )
                    )
                    val alertCount = db.alertHistoryDao().getAlertCount()
                    runOnUiThread {
                        alertsValue.text = alertCount.toString()
                        showAlertNotification(contacts.size)
                        Toast.makeText(
                            this,
                            getString(R.string.alert_sent_to_contacts, contacts.size),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }.start()
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PANIC_PERMISSION_REQUEST && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            sendPanicAlertWithPermission()
        } else if (requestCode == PANIC_PERMISSION_REQUEST) {
            Toast.makeText(this, R.string.panic_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    private fun createAlertNotificationChannel() {
        val channel = NotificationChannel(
            ALERT_CHANNEL_ID,
            getString(R.string.alert_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun showAlertNotification(contactCount: Int) {
        val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(getString(R.string.alert_notification_title))
            .setContentText(getString(R.string.alert_notification_text, contactCount))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(this).notify(1001, notification)
        }
    }

    companion object {
        private const val PANIC_PERMISSION_REQUEST = 20
        private const val ALERT_CHANNEL_ID = "panic_alerts"
    }
}
