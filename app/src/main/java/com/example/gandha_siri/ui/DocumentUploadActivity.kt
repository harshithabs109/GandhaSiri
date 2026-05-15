package com.example.gandha_siri.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gandha_siri.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

data class DocumentInfo(val name: String, val size: String, val uri: Uri)

class DocumentUploadActivity : AppCompatActivity() {

    private val PICK_DOCUMENT_REQUEST = 101
    private val documentsList = mutableListOf<DocumentInfo>()
    private lateinit var adapter: DocumentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_document_upload)

        val toolbar = findViewById<MaterialToolbar>(R.id.docToolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val btnUpload = findViewById<MaterialButton>(R.id.btnUpload)
        btnUpload.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                val mimeTypes = arrayOf("application/pdf", "image/*")
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }
            startActivityForResult(intent, PICK_DOCUMENT_REQUEST)
        }

        val recyclerView = findViewById<RecyclerView>(R.id.documentsRecycler)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = DocumentAdapter(documentsList) { doc ->
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(doc.uri, contentResolver.getType(doc.uri) ?: "*/*")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(Intent.createChooser(viewIntent, "Open Document"))
        }
        recyclerView.adapter = adapter
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_DOCUMENT_REQUEST && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                val docInfo = getDocumentDetails(uri)
                if (docInfo != null) {
                    documentsList.add(docInfo)
                    adapter.notifyItemInserted(documentsList.size - 1)
                    Toast.makeText(this, "Document added successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Failed to read document info", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getDocumentDetails(uri: Uri): DocumentInfo? {
        var result: DocumentInfo? = null
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)

                val name = if (nameIndex != -1) cursor.getString(nameIndex) else "Unknown Document"
                val size = if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                    val sizeBytes = cursor.getLong(sizeIndex)
                    formatSize(sizeBytes)
                } else {
                    "Unknown Size"
                }
                result = DocumentInfo(name, size, uri)
            }
        }
        return result
    }

    private fun formatSize(size: Long): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format("%.1f %s", size / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }

    class DocumentAdapter(
        private val documents: List<DocumentInfo>,
        private val onClick: (DocumentInfo) -> Unit
    ) : RecyclerView.Adapter<DocumentAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.docFileName)
            val tvSize: TextView = view.findViewById(R.id.docFileSize)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_document, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val doc = documents[position]
            holder.tvName.text = doc.name
            holder.tvSize.text = doc.size
            holder.itemView.setOnClickListener { onClick(doc) }
        }

        override fun getItemCount() = documents.size
    }
}
