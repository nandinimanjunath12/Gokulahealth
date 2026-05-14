package com.example.gokulahealth

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CowAdapter(
    private var cows: List<Cow>,
    private val onItemClick: (Cow) -> Unit
) : RecyclerView.Adapter<CowAdapter.CowViewHolder>() {

    class CowViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCow: ImageView = view.findViewById(R.id.imgCowItem)
        val tvName: TextView = view.findViewById(R.id.tvCowNameItem)
        val tvTag: TextView = view.findViewById(R.id.tvEarTagItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CowViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cow, parent, false)
        return CowViewHolder(view)
    }

    override fun onBindViewHolder(holder: CowViewHolder, position: Int) {
        val cow = cows[position]
        holder.tvName.text = cow.name
        holder.tvTag.text = "Tag: #${cow.earTag}"
        
        if (cow.imageUri != null) {
            holder.imgCow.setImageURI(Uri.parse(cow.imageUri))
        } else {
            holder.imgCow.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.itemView.setOnClickListener { onItemClick(cow) }
    }

    override fun getItemCount() = cows.size

    fun updateList(newList: List<Cow>) {
        cows = newList
        notifyDataSetChanged()
    }
}
