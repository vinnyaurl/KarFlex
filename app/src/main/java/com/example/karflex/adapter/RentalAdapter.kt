package com.example.karflex.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.karflex.R
import com.example.karflex.databinding.ItemRentalBinding
import com.example.karflex.model.RentalItem

class RentalAdapter(
    private val onSaveDuration: (item: RentalItem, input: String) -> Unit,
    private val onCancelRental: (item: RentalItem) -> Unit
) : RecyclerView.Adapter<RentalAdapter.ViewHolder>() {

    private var items: List<RentalItem> = emptyList()
    private var editingRentalId: Int? = null

    fun submit(rentals: List<RentalItem>) {
        items = rentals
        if (editingRentalId != null && rentals.none { it.rentalId == editingRentalId }) {
            editingRentalId = null
        }
        notifyDataSetChanged()
    }

    fun stopEditing() {
        editingRentalId = null
    }

    inner class ViewHolder(val binding: ItemRentalBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRentalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val b = holder.binding
        val context = b.root.context
        val isEditing = item.rentalId == editingRentalId

        b.tvRentalBrand.text = item.brand
        b.tvRentalName.text = item.modelName
        b.tvRentalStartDate.text = context.getString(R.string.format_start_date, item.startDate)
        b.tvRentalDuration.text = context.getString(R.string.format_duration_days, item.duration)

        Glide.with(b.ivRentalVehicle)
            .load(item.image)
            .placeholder(R.drawable.bg_image_placeholder)
            .centerCrop()
            .into(b.ivRentalVehicle)

        val editor = b.layoutUpdateRental
        b.layoutRentalActions.visibility = if (isEditing) View.GONE else View.VISIBLE
        editor.root.visibility = if (isEditing) View.VISIBLE else View.GONE

        if (isEditing) {
            if (editor.etUpdateDuration.text.isNullOrEmpty()) {
                editor.etUpdateDuration.setText(item.duration.toString())
                editor.etUpdateDuration.setSelection(editor.etUpdateDuration.text.length)
            }
        } else {
            editor.etUpdateDuration.text?.clear()
        }

        b.btnUpdateRental.setOnClickListener {
            val previous = items.indexOfFirst { it.rentalId == editingRentalId }
            editingRentalId = item.rentalId
            if (previous != -1) notifyItemChanged(previous)
            notifyItemChanged(holder.bindingAdapterPosition)
        }

        b.btnCancelRental.setOnClickListener { onCancelRental(item) }

        editor.btnSaveDuration.setOnClickListener {
            onSaveDuration(item, editor.etUpdateDuration.text.toString())
        }

        editor.btnCancelEdit.setOnClickListener {
            editingRentalId = null
            notifyItemChanged(holder.bindingAdapterPosition)
        }
    }
}