package com.DigitalConvenienceTool.warrantytrack

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WarrantyAdapter(private val items: List<WarrantyItem>) : RecyclerView.Adapter<WarrantyAdapter.VH>() {

    data class VH(val view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.item_title)
        val subtitle: TextView = view.findViewById(R.id.item_subtitle)
        val meta: TextView = view.findViewById(R.id.item_meta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.warranty_item, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.name
        holder.subtitle.text = "${item.vendor} · ${item.purchaseDate}"
        holder.meta.text = item.expiryInfo
    }

    override fun getItemCount(): Int = items.size
}

data class WarrantyItem(
    val name: String,
    val vendor: String,
    val purchaseDate: String,
    val expiryInfo: String
)
