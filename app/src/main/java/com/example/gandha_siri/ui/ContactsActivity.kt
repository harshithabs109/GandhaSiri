package com.example.gandha_siri.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.example.gandha_siri.R
import com.example.gandha_siri.adapter.ContactAdapter
import com.example.gandha_siri.database.AppDatabase
import com.example.gandha_siri.database.Contact
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ContactsActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)

        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "tree-db")
            .fallbackToDestructiveMigration(true)
            .build()

        val nameInput = findViewById<TextInputEditText>(R.id.contactNameInput)
        val phoneInput = findViewById<TextInputEditText>(R.id.contactPhoneInput)
        val addButton = findViewById<MaterialButton>(R.id.addContactButton)
        recyclerView = findViewById(R.id.contactsRecycler)
        recyclerView.layoutManager = LinearLayoutManager(this)

        addButton.setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val phone = phoneInput.text?.toString()?.trim().orEmpty()
            if (name.isBlank() || phone.isBlank()) {
                Toast.makeText(this, R.string.contact_validation, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Thread {
                db.contactDao().insert(Contact(name = name, phone = phone))
                runOnUiThread {
                    nameInput.setText("")
                    phoneInput.setText("")
                    loadContacts()
                }
            }.start()
        }
    }

    override fun onResume() {
        super.onResume()
        loadContacts()
    }

    private fun loadContacts() {
        Thread {
            val contacts = db.contactDao().getAllContacts()
            runOnUiThread {
                recyclerView.adapter = ContactAdapter(
                    contacts = contacts,
                    onSelectionChanged = { contact, selected ->
                        Thread {
                            db.contactDao().update(contact.copy(selected = selected))
                        }.start()
                    },
                    onDelete = { contact ->
                        Thread {
                            db.contactDao().delete(contact)
                            runOnUiThread { loadContacts() }
                        }.start()
                    }
                )
            }
        }.start()
    }
}
