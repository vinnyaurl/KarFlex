package com.example.karflex

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.karflex.adapter.RentalAdapter
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.DialogCancelRentalBinding
import com.example.karflex.databinding.FragmentMyRentalBinding
import com.example.karflex.model.RentalItem
import com.example.karflex.util.DurationValidator
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.SessionManager
import com.example.karflex.util.showToast

class MyRentalFragment : Fragment(R.layout.fragment_my_rental) {

    private var _binding: FragmentMyRentalBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager
    private lateinit var adapter: RentalAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMyRentalBinding.bind(view)
        InsetsUtil.applySystemBarsPadding(binding.tvMyRentalTitle, bottom = false, sides = false)
        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        adapter = RentalAdapter(
            onSaveDuration = { item, input -> saveDuration(item, input) },
            onCancelRental = { item -> showCancelDialog(item) }
        )
        binding.rvActiveRentals.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadRentals()
    }

    private fun loadRentals() {
        if (_binding == null) return

        db.refreshRentalStatuses()

        val rentals = db.getActiveRentals(session.getUserId())
        adapter.submit(rentals)

        val isEmpty = rentals.isEmpty()
        binding.layoutEmptyRental.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvActiveRentals.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun saveDuration(item: RentalItem, input: String) {
        val days = when (val result = DurationValidator.validate(input)) {
            is DurationValidator.Result.Invalid -> {
                requireContext().showToast(result.messageRes)
                return
            }
            is DurationValidator.Result.Valid -> result.days
        }

        if (db.updateRentalDuration(item.rentalId, days) > 0) {
            requireContext().showToast(R.string.msg_update_success)
            adapter.stopEditing()
            loadRentals()
        } else {
            requireContext().showToast(R.string.msg_update_failed)
        }
    }

    private fun showCancelDialog(item: RentalItem) {
        val dialogBinding = DialogCancelRentalBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.btnDialogNo.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnDialogYes.setOnClickListener {
            dialog.dismiss()
            cancelRental(item)
        }

        dialog.show()
    }

    private fun cancelRental(item: RentalItem) {
        if (db.deleteRental(item.rentalId) > 0) {
            requireContext().showToast(R.string.msg_cancel_success)
            loadRentals()
        } else {
            requireContext().showToast(R.string.msg_cancel_failed)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}