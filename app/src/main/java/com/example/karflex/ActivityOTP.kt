package com.example.karflex

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.databinding.ActivityOtpBinding
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.SessionManager
import com.example.karflex.util.showToast

class ActivityOTP : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_PHONE = "extra_phone"
        const val EXTRA_OTP = "extra_otp"
    }

    private lateinit var binding: ActivityOtpBinding
    private var userId = SessionManager.NO_USER
    private var expectedOtp: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        InsetsUtil.setupEdgeToEdge(this, darkStatusIcons = true)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.applySystemBarsPadding(binding.rootOtp, includeIme = true)
        userId = intent.getIntExtra(EXTRA_USER_ID, SessionManager.NO_USER)
        expectedOtp = intent.getStringExtra(EXTRA_OTP)
        val phone = intent.getStringExtra(EXTRA_PHONE).orEmpty()

        // Halaman ini hanya valid jika dibuka dari proses login
        if (userId == SessionManager.NO_USER || expectedOtp == null) {
            finish()
            return
        }

        binding.tvOtpPhone.text = phone
        binding.btnVerify.setOnClickListener { verifyOtp() }
    }

    private fun verifyOtp() {
        val input = binding.etOtp.text.toString().trim()

        if (input.isEmpty()) {
            showToast(R.string.msg_otp_required)
            return
        }
        if (input != expectedOtp) {
            showToast(R.string.msg_otp_invalid)
            return
        }

        // OTP benar -> user resmi login
        SessionManager(this).saveUserId(userId)

        val intent = Intent(this, ActivityHome::class.java).apply {
            // Bersihkan Login & OTP dari back stack
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finish()
    }
}