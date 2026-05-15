package com.example.gandha_siri

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gandha_siri.adapter.FeatureMenuAdapter
import com.example.gandha_siri.adapter.MenuItem
import com.example.gandha_siri.ui.*

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val recyclerView = findViewById<RecyclerView>(R.id.menuRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val menuItems = listOf(
            MenuItem("Dashboard Home", android.R.drawable.ic_menu_agenda) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            },
            MenuItem("Add / View Trees", android.R.drawable.ic_input_add) {
                startActivity(Intent(this, AddTreeActivity::class.java))
            },
            MenuItem("Growth Tracker", android.R.drawable.ic_menu_sort_by_size) {
                startActivity(Intent(this, GrowthTrackerActivity::class.java))
            },
            MenuItem("Legal Instructions", android.R.drawable.ic_menu_info_details) {
                startActivity(Intent(this, LegalGuideActivity::class.java))
            },
            MenuItem("Upload Documents", android.R.drawable.ic_menu_upload) {
                startActivity(Intent(this, DocumentUploadActivity::class.java))
            },
            MenuItem("Safety Instructions", android.R.drawable.ic_menu_manage) {
                startActivity(Intent(this, SecurityChecklistActivity::class.java))
            },
            MenuItem("Map View (Tree Locations)", android.R.drawable.ic_dialog_map) {
                startActivity(Intent(this, MapActivity::class.java))
            },
            MenuItem("Contacts (Neighbors)", android.R.drawable.ic_menu_call) {
                startActivity(Intent(this, ContactsActivity::class.java))
            },
            MenuItem("Alert Messages", android.R.drawable.ic_dialog_alert) {
                startActivity(Intent(this, AlertHistoryActivity::class.java))
            },
            MenuItem("Chatbot Assistant", android.R.drawable.ic_menu_help) {
                startActivity(Intent(this, ChatbotActivity::class.java))
            }
        )

        recyclerView.adapter = FeatureMenuAdapter(menuItems)
    }
}
