package com.example.gdp.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.gdp.DATA.GDPItem
import com.example.gdp.R
import java.util.*

class GdpHistoryAdapter(private var items: List<GDPItem>) : RecyclerView.Adapter<GdpHistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val year: TextView = view.findViewById(R.id.historyYearTextView)
        val value: TextView = view.findViewById(R.id.historyGdpTextView)
        val trendIcon: ImageView = view.findViewById(R.id.trendIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gdp_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.year.text = item.date
        
        // Format GDP value (e.g., $120.5 B)
        val gdpVal = item.value
        if (gdpVal != null) {
            holder.value.text = formatGdpValue(gdpVal)
        }

        // Trend calculation
        if (position < items.size - 1) {
            val previousGdp = items[position + 1].value
            if (previousGdp != null && gdpVal != null) {
                if (gdpVal > previousGdp) {
                    holder.trendIcon.setImageResource(android.R.drawable.arrow_up_float)
                    holder.trendIcon.setColorFilter(android.graphics.Color.GREEN)
                } else {
                    holder.trendIcon.setImageResource(android.R.drawable.arrow_down_float)
                    holder.trendIcon.setColorFilter(android.graphics.Color.RED)
                }
            }
        } else {
            holder.trendIcon.visibility = View.INVISIBLE
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<GDPItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun formatGdpValue(value: Double): String {
        return when {
            value >= 1_000_000_000_000 -> String.format(Locale.US, "$%.2f T", value / 1_000_000_000_000)
            value >= 1_000_000_000 -> String.format(Locale.US, "$%.2f B", value / 1_000_000_000)
            value >= 1_000_000 -> String.format(Locale.US, "$%.2f M", value / 1_000_000)
            else -> String.format(Locale.US, "$%.2f", value)
        }
    }
}
