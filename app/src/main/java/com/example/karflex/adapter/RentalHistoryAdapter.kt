package com.example.karflex.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.karflex.R
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.ItemRentalHistoryBinding
import com.example.karflex.model.RentalItem

class RentalHistoryAdapter : RecyclerView.Adapter<RentalHistoryAdapter.ViewHolder>() {

    private var items: List<RentalItem> = emptyList()

    fun submit(rentals: List<RentalItem>) {
        items = rentals
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemRentalHistoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemRentalHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val b = holder.binding
        val context = b.root.context

        b.tvHistoryBrand.text = item.brand
        b.tvHistoryName.text = item.modelName
        b.tvHistoryStartDate.text = context.getString(R.string.format_history_start, item.startDate)
        b.tvHistoryDuration.text = context.getString(R.string.format_history_duration, item.duration)

        Glide.with(b.ivHistoryVehicle)
            .load(item.image)
            .placeholder(R.drawable.bg_image_placeholder)
            .centerCrop()
            .into(b.ivHistoryVehicle)


        if (item.status == DatabaseHelper.STATUS_ACTIVE) {
            b.tvHistoryStatus.setText(R.string.status_active)
            b.tvHistoryStatus.setTextColor(ContextCompat.getColor(context, R.color.status_active))
        } else {
            b.tvHistoryStatus.setText(R.string.status_completed)
            b.tvHistoryStatus.setTextColor(ContextCompat.getColor(context, R.color.status_completed))
        }
    }
}