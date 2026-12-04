package com.example.karflex.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.karflex.R
import com.example.karflex.databinding.ItemVehicleBinding
import com.example.karflex.model.Vehicle
import com.example.karflex.util.FormatUtils

class VehicleAdapter(
    private val onItemClick: (Vehicle) -> Unit
) : RecyclerView.Adapter<VehicleAdapter.ViewHolder>() {

    private var items: List<Vehicle> = emptyList()
    private var rentedIds: Set<Int> = emptySet()

    fun submit(vehicles: List<Vehicle>, rentedVehicleIds: Set<Int>) {
        items = vehicles
        rentedIds = rentedVehicleIds
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemVehicleBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemVehicleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val vehicle = items[position]
        val b = holder.binding
        val context = b.root.context
        val isRented = vehicle.vehicleId in rentedIds

        b.tvVehicleBrand.text = vehicle.brand
        b.tvVehicleName.text = vehicle.modelName
        b.tvVehicleTransmission.text = vehicle.transmission
        b.tvVehiclePrice.text =
            context.getString(R.string.format_price_per_day, FormatUtils.formatIdr(vehicle.pricePerDay))

        Glide.with(b.ivVehicle)
            .load(vehicle.image)
            .placeholder(R.drawable.bg_image_placeholder)
            .centerCrop()
            .into(b.ivVehicle)

        // Kendaraan sedang disewa -> kartu merah + status Rented
        if (isRented) {
            b.cardVehicle.setBackgroundResource(R.drawable.bg_card_rented)
            b.tvVehicleStatus.setBackgroundResource(R.drawable.bg_status_rented)
            b.tvVehicleStatus.setTextColor(ContextCompat.getColor(context, R.color.red_700))
            b.tvVehicleStatus.setText(R.string.status_rented)
        } else {
            b.cardVehicle.setBackgroundResource(R.drawable.bg_card)
            b.tvVehicleStatus.setBackgroundResource(R.drawable.bg_status_available)
            b.tvVehicleStatus.setTextColor(ContextCompat.getColor(context, R.color.green_600))
            b.tvVehicleStatus.setText(R.string.status_available)
        }

        b.root.setOnClickListener { onItemClick(vehicle) }
    }
}