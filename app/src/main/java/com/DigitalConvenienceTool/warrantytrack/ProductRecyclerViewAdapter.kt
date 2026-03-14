package com.DigitalConvenienceTool.warrantytrack

import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import com.DigitalConvenienceTool.warrantytrack.data.Product
import com.DigitalConvenienceTool.warrantytrack.databinding.FragmentProductBinding

class ProductRecyclerViewAdapter(
    private var values: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductRecyclerViewAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            FragmentProductBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = values[position]
        holder.idView.text = item.name
        holder.contentView.text = java.text.SimpleDateFormat.getDateInstance().format(java.util.Date(item.expiryDate))
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = values.size

    fun updateData(newValues: List<Product>) {
        values = newValues
        notifyDataSetChanged()
    }

    inner class ViewHolder(binding: FragmentProductBinding) :
        RecyclerView.ViewHolder(binding.root) {
        val idView: TextView = binding.itemNumber
        val contentView: TextView = binding.content
    }

}