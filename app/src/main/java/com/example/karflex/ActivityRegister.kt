package com.example.karflex

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.ActivityRegisterBinding
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.ViewUtils
import com.example.karflex.util.showToast

class ActivityRegister : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.setupEdgeToEdge(this, darkStatusIcons = true)
        db = DatabaseHelper(this)
        InsetsUtil.applySystemBarsPadding(binding.rootRegister, includeIme = true)
        binding.btnToggleRegPassword.setOnClickListener {
            ViewUtils.togglePasswordVisibility(binding.etRegPassword, binding.btnToggleRegPassword)
        }
        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.tvGoToLogin.setOnClickListener { goToLogin() }
    }

    private fun attemptRegister() {
        val username = binding.etRegUsername.text.toString().trim()
        val password = binding.etRegPassword.text.toString()
        val phone = binding.etPhone.text.toString().trim()

        // 1. Semua field wajib diisi
        if (username.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            showToast(R.string.msg_all_fields_required)
            return
        }
        // 2. Username harus unik
        if (db.isUsernameTaken(username)) {
            showToast(R.string.msg_username_taken)
            return
        }
        // 3. Password minimal 6 karakter
        if (password.length < 6) {
            showToast(R.string.msg_password_min_length)
            return
        }
        // 4. Nomor HP minimal 10 digit (dan hanya angka)
        if (!phone.all { it.isDigit() }) {
            showToast(R.string.msg_phone_digits_only)
            return
        }
        if (phone.length < 10) {
            showToast(R.string.msg_phone_min_length)
            return
        }

        val newId = db.registerUser(username, password, phone)
        if (newId == -1L) {
            showToast(R.string.msg_register_failed)
            return
        }

        showToast(R.string.msg_register_success)
        goToLogin()
    }

    private fun goToLogin() {
        val intent = Intent(this, ActivityLogin::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }
}