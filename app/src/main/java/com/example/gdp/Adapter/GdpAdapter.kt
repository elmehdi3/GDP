package com.example.gdp.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gdp.DATA.Contry
import com.example.gdp.DATA.GDPItem
import com.example.gdp.R
import coil.load
import coil.request.ImageRequest


class GdpAdapter(
    private var items: List<Contry>,
    private val onItemClick: (Contry) -> Unit
) : RecyclerView.Adapter<GdpAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val countryName: TextView = view.findViewById(R.id.countryNameTextView)
        val countryCode: TextView = view.findViewById(R.id.countryCodeTextView)
        val flagImage: com.google.android.material.imageview.ShapeableImageView = view.findViewById(R.id.countryFlagImageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_country, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.countryName.text = item.name.common
        holder.countryCode.text = item.name.official
        
        // Load flag using Coil
        holder.flagImage.load(item.flags.png) {
            crossfade(true)
        }
        
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<Contry>) {
        items = newItems
        notifyDataSetChanged()
    }
}