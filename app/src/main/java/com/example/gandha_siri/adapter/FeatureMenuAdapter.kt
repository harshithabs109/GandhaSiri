package com.example.gandha_siri.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gandha_siri.R

data class MenuItem(val title: String, val iconResId: Int, val onClick: () -> Unit)

class FeatureMenuAdapter(private val items: List<MenuItem>) : RecyclerView.Adapter<FeatureMenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.menuTitle)
        val icon: ImageView = view.findViewById(R.id.menuIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_feature_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.icon.setImageResource(item.iconResId)
        holder.itemView.setOnClickListener { item.onClick() }
    }

    override fun getItemCount() = items.size
}
