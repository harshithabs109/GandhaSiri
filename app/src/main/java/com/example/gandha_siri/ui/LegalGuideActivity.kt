package com.example.gandha_siri.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.gandha_siri.R
import com.google.android.material.button.MaterialButton

class LegalGuideActivity : AppCompatActivity() {

    private lateinit var landRecordPreview: ImageView
    private lateinit var permissionPreview: ImageView
    private var isPickingLandRecord = true

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val prefs = getSharedPreferences("legal_docs", Context.MODE_PRIVATE)
            if (isPickingLandRecord) {
                prefs.edit().putString("land_record_uri", it.toString()).apply()
                loadImages()
            } else {
                prefs.edit().putString("permission_uri", it.toString()).apply()
                loadImages()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_legal_guide)

        landRecordPreview = findViewById(R.id.landRecordPreview)
        permissionPreview = findViewById(R.id.permissionPreview)

        findViewById<MaterialButton>(R.id.uploadLandRecordBtn).setOnClickListener {
            isPickingLandRecord = true
            pickImageLauncher.launch("image/*")
        }

        findViewById<MaterialButton>(R.id.uploadPermissionBtn).setOnClickListener {
            isPickingLandRecord = false
            pickImageLauncher.launch("image/*")
        }

        loadImages()
    }

    private fun loadImages() {
        val prefs = getSharedPreferences("legal_docs", Context.MODE_PRIVATE)
        val landRecordUri = prefs.getString("land_record_uri", null)
        val permissionUri = prefs.getString("permission_uri", null)

        if (landRecordUri != null) {
            landRecordPreview.visibility = View.VISIBLE
            landRecordPreview.setImageURI(Uri.parse(landRecordUri))
        }
        if (permissionUri != null) {
            permissionPreview.visibility = View.VISIBLE
            permissionPreview.setImageURI(Uri.parse(permissionUri))
        }
    }
}
