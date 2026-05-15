package com.example.gandha_siri

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.room.Room
import com.example.gandha_siri.database.AppDatabase
import com.example.gandha_siri.database.Tree
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.app.DatePickerDialog
import android.widget.ArrayAdapter
import android.widget.Spinner
import java.util.Calendar

class AddTreeActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var photoPreview: ImageView
    private lateinit var locationStatus: TextView
    private lateinit var treeIdText: TextView

    private var editingTreeId: Int = 0
    private var editingTree: Tree? = null
    private var lat: Double = 0.0
    private var lon: Double = 0.0
    private var selectedPhotoUri: Uri? = null
    private var pendingCameraUri: Uri? = null
    private lateinit var generatedTreeId: String

    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) {
            selectedPhotoUri = pendingCameraUri
            photoPreview.setImageURI(selectedPhotoUri)
        }
    }

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            contentResolver.takePersistableUriPermissionIfPossible(uri)
            selectedPhotoUri = uri
            photoPreview.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_tree)

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tree-db"
        ).fallbackToDestructiveMigration(true).build()

        editingTreeId = intent.getIntExtra(EXTRA_TREE_ID, 0)
        generatedTreeId = generateTreeId()

        val nameInput = findViewById<TextInputEditText>(R.id.treeNameInput)
        val girthInput = findViewById<TextInputEditText>(R.id.girthInput)
        val ageYearsInput = findViewById<TextInputEditText>(R.id.ageYearsInput)
        val capturePhotoButton = findViewById<MaterialButton>(R.id.capturePhotoButton)
        val uploadPhotoButton = findViewById<MaterialButton>(R.id.uploadPhotoButton)
        val saveButton = findViewById<MaterialButton>(R.id.saveBtn)
        photoPreview = findViewById(R.id.photoPreview)
        locationStatus = findViewById(R.id.locationStatus)
        treeIdText = findViewById(R.id.generatedTreeIdText)

        val healthStatusSpinner = findViewById<Spinner>(R.id.healthStatusSpinner)
        val hostTreeInput = findViewById<TextInputEditText>(R.id.hostTreeInput)
        val lastCareDateInput = findViewById<TextInputEditText>(R.id.lastCareDateInput)
        val arGirthBtn = findViewById<MaterialButton>(R.id.arGirthBtn)

        val healthOptions = arrayOf("Healthy", "Stunted", "Signs of Disease")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, healthOptions)
        healthStatusSpinner.adapter = adapter

        var selectedDateMillis: Long = 0L

        lastCareDateInput.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                calendar.set(year, month, day)
                selectedDateMillis = calendar.timeInMillis
                lastCareDateInput.setText(SimpleDateFormat("dd MMM yyyy", Locale.US).format(calendar.time))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        arGirthBtn.setOnClickListener {
            Toast.makeText(this, "Opening AR Core Camera... (Simulated)", Toast.LENGTH_SHORT).show()
            girthInput.setText("45.5")
        }

        if (editingTreeId > 0) {
            Thread {
                val tree = db.treeDao().getTreeById(editingTreeId)
                runOnUiThread {
                    if (tree == null) {
                        Toast.makeText(this, R.string.tree_not_found, Toast.LENGTH_SHORT).show()
                        finish()
                        return@runOnUiThread
                    }
                    editingTree = tree
                    generatedTreeId = tree.treeTagId
                    lat = tree.latitude
                    lon = tree.longitude
                    selectedPhotoUri = tree.photoUri.takeIf { it.isNotBlank() }?.let(Uri::parse)
                    treeIdText.text = getString(R.string.add_generated_tree_id, generatedTreeId)
                    nameInput.setText(tree.name)
                    girthInput.setText(tree.girthCm.toString())
                    ageYearsInput.setText(tree.ageYears.toString())
                    locationStatus.text = getString(R.string.add_location_ready, lat, lon)
                    if (selectedPhotoUri != null) {
                        photoPreview.setImageURI(selectedPhotoUri)
                    }
                    val healthIndex = healthOptions.indexOf(tree.healthStatus)
                    if (healthIndex >= 0) healthStatusSpinner.setSelection(healthIndex)
                    hostTreeInput.setText(tree.hostTree)
                    selectedDateMillis = tree.lastCareDateMillis
                    if (selectedDateMillis > 0) {
                        lastCareDateInput.setText(SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(selectedDateMillis)))
                    }
                }
            }.start()
        } else {
            treeIdText.text = getString(R.string.add_generated_tree_id, generatedTreeId)
        }

        capturePhotoButton.setOnClickListener {
            val uri = createImageUri()
            pendingCameraUri = uri
            takePicture.launch(uri)
        }

        uploadPhotoButton.setOnClickListener {
            pickPhoto.launch("image/*")
        }

        loadLocationOrRequestPermission()

        saveButton.setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val girth = girthInput.text?.toString()?.toFloatOrNull()
            val ageYears = ageYearsInput.text?.toString()?.toIntOrNull()

            if (name.isBlank() || girth == null || girth <= 0f || ageYears == null || ageYears < 0) {
                Toast.makeText(this, R.string.add_validation, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Thread {
                val current = editingTree
                if (current == null) {
                    db.treeDao().insert(
                        Tree(
                            treeTagId = generatedTreeId,
                            name = name,
                            latitude = lat,
                            longitude = lon,
                            girthCm = girth,
                            ageYears = ageYears,
                            photoUri = selectedPhotoUri?.toString().orEmpty(),
                            createdAtMillis = System.currentTimeMillis(),
                            healthStatus = healthStatusSpinner.selectedItem.toString(),
                            hostTree = hostTreeInput.text?.toString()?.trim().orEmpty(),
                            lastCareDateMillis = selectedDateMillis
                        )
                    )
                } else {
                    db.treeDao().update(
                        current.copy(
                            name = name,
                            latitude = lat,
                            longitude = lon,
                            girthCm = girth,
                            ageYears = ageYears,
                            photoUri = selectedPhotoUri?.toString().orEmpty(),
                            healthStatus = healthStatusSpinner.selectedItem.toString(),
                            hostTree = hostTreeInput.text?.toString()?.trim().orEmpty(),
                            lastCareDateMillis = selectedDateMillis
                        )
                    )
                }
                runOnUiThread {
                    Toast.makeText(this, R.string.add_tree_saved, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }.start()
        }
    }

    private fun loadLocationOrRequestPermission() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            loadLastKnownLocation()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
        }
    }

    @Suppress("MissingPermission")
    private fun loadLastKnownLocation() {
        locationStatus.text = getString(R.string.add_location_fetching)
        LocationServices.getFusedLocationProviderClient(this).lastLocation
            .addOnSuccessListener {
                if (it != null) {
                    lat = it.latitude
                    lon = it.longitude
                    locationStatus.text = getString(R.string.add_location_ready, lat, lon)
                } else {
                    locationStatus.text = getString(R.string.add_location_unavailable)
                }
            }
            .addOnFailureListener {
                locationStatus.text = getString(R.string.add_location_unavailable)
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (
            requestCode == LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            loadLastKnownLocation()
        } else {
            locationStatus.text = getString(R.string.add_location_permission_denied)
        }
    }

    private fun createImageUri(): Uri {
        val imagesDir = File(filesDir, "tree_photos").apply { mkdirs() }
        val photoFile = File(imagesDir, "${generatedTreeId}_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            photoFile
        )
    }

    private fun generateTreeId(): String {
        return "SDL-" + java.util.UUID.randomUUID().toString().substring(0, 8).uppercase(Locale.US)
    }

    private fun android.content.ContentResolver.takePersistableUriPermissionIfPossible(uri: Uri) {
        try {
            takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: Exception) {
            // Some providers do not offer persistable grants.
        }
    }

    companion object {
        const val EXTRA_TREE_ID = "tree_id"
        private const val LOCATION_PERMISSION_REQUEST = 1
    }
}
