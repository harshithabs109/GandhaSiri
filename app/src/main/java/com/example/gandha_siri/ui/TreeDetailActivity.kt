package com.example.gandha_siri.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import com.example.gandha_siri.AddTreeActivity
import com.example.gandha_siri.R
import com.example.gandha_siri.database.AppDatabase
import com.example.gandha_siri.database.Tree
import com.example.gandha_siri.utils.MaturityCalculator
import com.google.android.material.button.MaterialButton

class TreeDetailActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var tree: Tree? = null
    private var treeId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tree_detail)

        treeId = intent.getIntExtra(EXTRA_TREE_ID, 0)
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tree-db"
        ).fallbackToDestructiveMigration(true).build()

        findViewById<MaterialButton>(R.id.editTreeButton).setOnClickListener {
            startActivity(
                Intent(this, AddTreeActivity::class.java)
                    .putExtra(AddTreeActivity.EXTRA_TREE_ID, treeId)
            )
        }

        findViewById<MaterialButton>(R.id.deleteTreeButton).setOnClickListener {
            val current = tree ?: return@setOnClickListener
            Thread {
                db.treeDao().delete(current)
                runOnUiThread {
                    Toast.makeText(this, R.string.tree_deleted, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }.start()
        }

        findViewById<MaterialButton>(R.id.downloadPdfButton).setOnClickListener {
            generatePdfCertificate()
        }
    }

    private fun generatePdfCertificate() {
        val currentTree = tree ?: return
        try {
            val pdfDocument = android.graphics.pdf.PdfDocument()
            val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val paint = android.graphics.Paint()

            paint.textSize = 24f
            paint.isFakeBoldText = true
            canvas.drawText("SandalGuard Ownership Certificate", 50f, 50f, paint)

            paint.textSize = 16f
            paint.isFakeBoldText = false
            canvas.drawText("Tree ID: ${currentTree.treeTagId}", 50f, 100f, paint)
            canvas.drawText("Name: ${currentTree.name}", 50f, 130f, paint)
            canvas.drawText("GPS Location: ${currentTree.latitude}, ${currentTree.longitude}", 50f, 160f, paint)
            canvas.drawText("Current Girth: ${currentTree.girthCm} cm", 50f, 190f, paint)
            canvas.drawText("Tree Age: ${currentTree.ageYears} years", 50f, 220f, paint)
            canvas.drawText("Heartwood Estimate: ${MaturityCalculator.heartwoodPercent(currentTree.girthCm, currentTree.ageYears)}%", 50f, 250f, paint)
            canvas.drawText("Health Status: ${currentTree.healthStatus}", 50f, 280f, paint)
            canvas.drawText("Legal Status: ${currentTree.legalStatus}", 50f, 310f, paint)

            paint.textSize = 12f
            paint.color = android.graphics.Color.GRAY
            canvas.drawText("Generated on: ${java.util.Date()}", 50f, 360f, paint)

            pdfDocument.finishPage(page)

            val dir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            val file = java.io.File(dir, "SandalGuard_${currentTree.treeTagId}.pdf")
            pdfDocument.writeTo(java.io.FileOutputStream(file))
            pdfDocument.close()

            Toast.makeText(this, "Certificate saved to Downloads folder!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to generate PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTree()
    }

    private fun loadTree() {
        Thread {
            val loadedTree = db.treeDao().getTreeById(treeId)
            runOnUiThread {
                if (loadedTree == null) {
                    Toast.makeText(this, R.string.tree_not_found, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    tree = loadedTree
                    bindTree(loadedTree)
                }
            }
        }.start()
    }

    private fun bindTree(tree: Tree) {
        findViewById<TextView>(R.id.detailTitle).text =
            getString(R.string.tree_item_title, tree.treeTagId, tree.name)
        findViewById<TextView>(R.id.detailInfo).text = getString(
            R.string.tree_detail_info,
            tree.treeTagId,
            tree.girthCm,
            tree.ageYears,
            tree.latitude,
            tree.longitude,
            if (tree.photoUri.isBlank()) getString(R.string.photo_missing) else getString(R.string.photo_added),
            tree.legalStatus
        )
        findViewById<TextView>(R.id.detailMaturity).text = getString(
            R.string.tree_detail_maturity,
            MaturityCalculator.heartwoodPercent(tree.girthCm, tree.ageYears),
            MaturityCalculator.estimatedAgeYears(tree.girthCm),
            MaturityCalculator.readablePrediction(tree.girthCm, tree.ageYears)
        )

        val image = findViewById<ImageView>(R.id.detailPhoto)
        if (tree.photoUri.isBlank()) {
            image.setImageResource(R.drawable.ic_launcher_foreground)
        } else {
            image.setImageURI(Uri.parse(tree.photoUri))
        }

        val qrCodeImage = findViewById<ImageView>(R.id.qrCodeImage)
        val qrContent = "Tree ID: ${tree.treeTagId}\nName: ${tree.name}\nLat: ${tree.latitude}\nLon: ${tree.longitude}\nGirth: ${tree.girthCm}cm\nAge: ${tree.ageYears} years\nHeartwood: ${MaturityCalculator.heartwoodPercent(tree.girthCm, tree.ageYears)}%\nStatus: ${tree.legalStatus}"
        try {
            val writer = com.google.zxing.qrcode.QRCodeWriter()
            val bitMatrix = writer.encode(qrContent, com.google.zxing.BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            qrCodeImage.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        const val EXTRA_TREE_ID = "tree_id"
    }
}
