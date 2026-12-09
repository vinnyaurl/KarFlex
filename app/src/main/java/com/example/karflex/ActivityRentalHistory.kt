package com.example.karflex

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.karflex.adapter.RentalHistoryAdapter
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.ActivityRentalHistoryBinding
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.SessionManager

class ActivityRentalHistory : AppCompatActivity() {

    private lateinit var binding: ActivityRentalHistoryBinding
    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var adapter: RentalHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        InsetsUtil.setupEdgeToEdge(this, darkStatusIcons = true)
        binding = ActivityRentalHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.applySystemBarsPadding(binding.headerHistory, bottom = false, sides = false)
        InsetsUtil.applySystemBarsPadding(binding.rvRentalHistory, top = false, sides = false)  // kartu terakhir tidak tertutup nav bar

        db = DatabaseHelper(this)
        session = SessionManager(this)

        adapter = RentalHistoryAdapter()
        binding.rvRentalHistory.adapter = adapter

        binding.btnBackHistory.setOnClickListener { finish() }

        // Filter langsung saat mengetik
        binding.etSearchHistory.doAfterTextChanged { loadHistory() }
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {
        // Pastikan status Active/Completed sudah terbaru
        db.refreshRentalStatuses()

        val query = binding.etSearchHistory.text.toString()
        val history = db.getRentalHistory(session.getUserId(), query)

        adapter.submit(history)

        val isEmpty = history.isEmpty()
        binding.layoutEmptyHistory.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvRentalHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
}