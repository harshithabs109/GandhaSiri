package com.example.gandha_siri.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gandha_siri.R
import com.example.gandha_siri.database.Contact
import com.google.android.material.button.MaterialButton

class ContactAdapter(
    private val contacts: List<Contact>,
    private val onSelectionChanged: (Contact, Boolean) -> Unit,
    private val onDelete: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val selectedCheck: CheckBox = itemView.findViewById(R.id.contactSelectedCheck)
        val name: TextView = itemView.findViewById(R.id.contactName)
        val phone: TextView = itemView.findViewById(R.id.contactPhone)
        val deleteButton: MaterialButton = itemView.findViewById(R.id.deleteContactButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.selectedCheck.setOnCheckedChangeListener(null)
        holder.selectedCheck.isChecked = contact.selected
        holder.name.text = contact.name
        holder.phone.text = contact.phone
        holder.selectedCheck.setOnCheckedChangeListener { _, isChecked ->
            onSelectionChanged(contact, isChecked)
        }
        holder.deleteButton.setOnClickListener { onDelete(contact) }
    }

    override fun getItemCount() = contacts.size
}
