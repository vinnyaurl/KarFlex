package com.example.karflex

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class ActivityVehicleDetail : AppCompatActivity() {

    companion object {
        const val EXTRA_VEHICLE_ID = "extra_vehicle_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vehicle_detail)
    }
}