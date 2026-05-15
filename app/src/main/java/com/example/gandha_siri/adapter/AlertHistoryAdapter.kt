package com.example.gandha_siri.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gandha_siri.R
import com.example.gandha_siri.database.AlertHistory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlertHistoryAdapter(private val alerts: List<AlertHistory>) :
    RecyclerView.Adapter<AlertHistoryAdapter.AlertViewHolder>() {

    class AlertViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.alertTitle)
        val details: TextView = itemView.findViewById(R.id.alertDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alert_history, parent, false)
        return AlertViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        val alert = alerts[position]
        val context = holder.itemView.context
        val time = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            .format(Date(alert.sentAtMillis))
        holder.title.text = context.getString(R.string.alert_history_title, time)
        holder.details.text = context.getString(
            R.string.alert_history_details,
            alert.contactCount,
            alert.latitude,
            alert.longitude,
            alert.message
        )
    }

    override fun getItemCount() = alerts.size
}
