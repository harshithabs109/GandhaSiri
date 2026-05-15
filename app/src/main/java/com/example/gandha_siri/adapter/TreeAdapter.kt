package com.example.gandha_siri.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gandha_siri.R
import com.example.gandha_siri.database.Tree
import com.example.gandha_siri.utils.MaturityCalculator

class TreeAdapter(
    private val trees: List<Tree>,
    private val onTreeClick: (Tree) -> Unit
) :
    RecyclerView.Adapter<TreeAdapter.TreeViewHolder>() {

    class TreeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val photo: ImageView = itemView.findViewById(R.id.treePhoto)
        val title: TextView = itemView.findViewById(R.id.treeTitle)
        val details: TextView = itemView.findViewById(R.id.treeDetails)
        val status: TextView = itemView.findViewById(R.id.treeStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TreeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tree, parent, false)
        return TreeViewHolder(view)
    }

    override fun onBindViewHolder(holder: TreeViewHolder, position: Int) {
        val context = holder.itemView.context
        val tree = trees[position]
        val heartwoodPercent = MaturityCalculator.heartwoodPercent(tree.girthCm, tree.ageYears)
        val photoStatus = if (tree.photoUri.isBlank()) {
            context.getString(R.string.photo_missing)
        } else {
            context.getString(R.string.photo_added)
        }

        holder.title.text = context.getString(R.string.tree_item_title, tree.treeTagId, tree.name)
        holder.details.text = context.getString(
            R.string.tree_item_details,
            tree.girthCm,
            tree.ageYears,
            tree.latitude,
            tree.longitude,
            photoStatus
        )
        holder.status.text = context.getString(R.string.tree_item_maturity, heartwoodPercent)
        holder.itemView.setOnClickListener { onTreeClick(tree) }

        if (tree.photoUri.isBlank()) {
            holder.photo.setImageResource(R.drawable.ic_launcher_foreground)
        } else {
            holder.photo.setImageURI(Uri.parse(tree.photoUri))
        }
    }

    override fun getItemCount() = trees.size
}
