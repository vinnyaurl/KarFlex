package com.example.karflex

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.FragmentProfileBinding
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.SessionManager

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)
        InsetsUtil.applySystemBarsPadding(binding.tvProfileTitle, bottom = false, sides = false)
        db = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        binding.btnRentalHistory.setOnClickListener {
            startActivity(Intent(requireContext(), ActivityRentalHistory::class.java))
        }
        binding.btnStoreLocation.setOnClickListener {
            startActivity(Intent(requireContext(), ActivityStoreLocation::class.java))
        }
        binding.btnLogout.setOnClickListener { logout() }
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun loadProfile() {
        val user = db.getUserById(session.getUserId())
        if (user == null) {
            logout()
            return
        }
        binding.tvProfileUsername.text = user.username
        binding.tvProfilePhone.text = user.phoneNumber
    }

    private fun logout() {
        session.logout()

        val intent = Intent(requireContext(), ActivityLogin::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}