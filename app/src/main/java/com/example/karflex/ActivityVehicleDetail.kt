package com.example.karflex

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.ActivityVehicleDetailBinding
import com.example.karflex.model.Vehicle
import com.example.karflex.util.DateUtils
import com.example.karflex.util.DurationValidator
import com.example.karflex.util.FormatUtils
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.SessionManager
import com.example.karflex.util.showToast

class ActivityVehicleDetail : AppCompatActivity() {

    companion object {
        const val EXTRA_VEHICLE_ID = "extra_vehicle_id"
    }

    private lateinit var binding: ActivityVehicleDetailBinding
    private lateinit var db: DatabaseHelper
    private var vehicle: Vehicle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        InsetsUtil.setupEdgeToEdge(this, darkStatusIcons = true)
        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.applySystemBarsPadding(binding.rootVehicleDetail)
        db = DatabaseHelper(this)

        binding.btnBackDetail.setOnClickListener { finish() }
        binding.btnRentVehicle.setOnClickListener { attemptRent() }

        val vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)
        vehicle = db.getVehicleById(vehicleId)

        if (vehicle == null) {
            showToast(R.string.msg_vehicle_not_found)
            finish()
            return
        }
        bindVehicle(vehicle!!)
    }

    override fun onResume() {
        super.onResume()
        vehicle?.let { applyRentalState(it.vehicleId) }
    }

    private fun bindVehicle(v: Vehicle) {
        binding.tvDetailBrand.text = v.brand
        binding.tvDetailName.text = v.modelName
        binding.tvDetailPrice.text =
            getString(R.string.format_price_per_day, FormatUtils.formatIdr(v.pricePerDay))
        binding.tvDetailType.text = v.type
        binding.tvDetailTransmission.text = v.transmission
        binding.tvDetailDescription.text = v.description

        Glide.with(this)
            .load(v.image)
            .placeholder(R.drawable.bg_image_placeholder)
            .centerCrop()
            .into(binding.ivDetailImage)

        applyRentalState(v.vehicleId)
    }

    private fun applyRentalState(vehicleId: Int) {
        db.refreshRentalStatuses()
        val isRented = db.isVehicleRented(vehicleId)

        if (isRented) {
            binding.layoutRentForm.visibility = android.view.View.GONE
            binding.layoutRentedNotice.visibility = android.view.View.VISIBLE
            binding.tvDetailStatus.setText(R.string.status_rented)
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_status_rented)
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.red_700))
        } else {
            binding.layoutRentForm.visibility = android.view.View.VISIBLE
            binding.layoutRentedNotice.visibility = android.view.View.GONE
            binding.tvDetailStatus.setText(R.string.status_available)
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_status_available)
            binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.green_600))
        }
    }

    private fun attemptRent() {
        val v = vehicle ?: return

        val days = when (val result = DurationValidator.validate(binding.etRentDuration.text.toString())) {
            is DurationValidator.Result.Invalid -> {
                showToast(result.messageRes)
                return
            }
            is DurationValidator.Result.Valid -> result.days
        }

        val userId = SessionManager(this).getUserId()
        if (userId == SessionManager.NO_USER) {
            showToast(R.string.msg_not_logged_in)
            return
        }

        db.refreshRentalStatuses()
        if (db.isVehicleRented(v.vehicleId)) {
            showToast(R.string.msg_vehicle_already_rented)
            applyRentalState(v.vehicleId)
            return
        }

        val rentalId = db.insertRental(v.vehicleId, userId, days, DateUtils.today())
        if (rentalId == -1L) {
            showToast(R.string.msg_rent_failed)
            return
        }
        showToast(R.string.msg_rent_success)
        finish()
    }
}