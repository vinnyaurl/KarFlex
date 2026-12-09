package com.example.karflex

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.karflex.adapter.VehicleAdapter
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.FragmentBrowseBinding
import com.example.karflex.model.Vehicle
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.showToast
import org.json.JSONArray
import org.json.JSONException

class BrowseFragment : Fragment(R.layout.fragment_browse) {

    companion object {
        private const val JSON_URL =
            "https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/08489b2ff76e1356a6df38d09948716628024195/karflex.json"
        private const val REQUEST_TAG = "fetch_vehicles"
    }

    private var _binding: FragmentBrowseBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: VehicleAdapter
    private var requestQueue: RequestQueue? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBrowseBinding.bind(view)
        InsetsUtil.applySystemBarsPadding(binding.headerBrowse, bottom = false, sides = false)
        db = DatabaseHelper(requireContext())

        adapter = VehicleAdapter { vehicle ->
            val intent = Intent(requireContext(), ActivityVehicleDetail::class.java)
                .putExtra(ActivityVehicleDetail.EXTRA_VEHICLE_ID, vehicle.vehicleId)
            startActivity(intent)
        }
        binding.rvVehicles.adapter = adapter

        fetchVehiclesFromJson()
    }

    override fun onResume() {
        super.onResume()
        // Dipanggil juga saat kembali dari halaman lain, supaya warna kartu selalu terbaru
        loadVehiclesFromDb()
    }

    private fun fetchVehiclesFromJson() {
        requestQueue = Volley.newRequestQueue(requireContext())

        val request = JsonArrayRequest(
            Request.Method.GET, JSON_URL, null,
            { response ->
                try {
                    db.upsertVehicles(parseVehicles(response))
                } catch (e: JSONException) {
                    requireContext().showToast(R.string.msg_fetch_failed)
                }
                loadVehiclesFromDb()
            },
            {
                // Gagal (offline dll): tetap tampilkan data lama dari database
                if (_binding != null) {
                    requireContext().showToast(R.string.msg_fetch_failed)
                    loadVehiclesFromDb()
                }
            }
        )
        request.tag = REQUEST_TAG
        requestQueue?.add(request)
    }

    private fun parseVehicles(array: JSONArray): List<Vehicle> {
        val list = mutableListOf<Vehicle>()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            list.add(
                Vehicle(
                    vehicleId = o.getInt("id"),
                    modelName = o.getString("model_name"),
                    type = o.getString("type"),
                    brand = o.getString("brand"),
                    pricePerDay = o.getInt("price_per_day"),
                    transmission = o.getString("transmission"),
                    image = o.getString("image_url"),
                    description = o.getString("description")
                )
            )
        }
        return list
    }

    private fun loadVehiclesFromDb() {
        if (_binding == null) return
        db.refreshRentalStatuses()

        val rentedIds = db.getRentedVehicleIds()

        val sorted = db.getAllVehicles().sortedBy { it.vehicleId in rentedIds }

        adapter.submit(sorted, rentedIds)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requestQueue?.cancelAll(REQUEST_TAG)
        _binding = null
    }
}