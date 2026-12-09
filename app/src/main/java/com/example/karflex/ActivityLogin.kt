package com.example.karflex

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.karflex.data.DatabaseHelper
import com.example.karflex.databinding.ActivityLoginBinding
import com.example.karflex.model.User
import com.example.karflex.util.InsetsUtil
import com.example.karflex.util.SmsHelper
import com.example.karflex.util.ViewUtils
import com.example.karflex.util.showToast

class ActivityLogin : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: DatabaseHelper

    /** User yang lolos validasi dan sedang menunggu izin SMS / pengiriman OTP. */
    private var pendingUser: User? = null

    private val smsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                sendOtpAndOpenOtpScreen()
            } else {
                showToast(R.string.msg_sms_permission_required)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        InsetsUtil.setupEdgeToEdge(this, darkStatusIcons = true)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.applySystemBarsPadding(binding.rootLogin, includeIme = true)
        db = DatabaseHelper(this)

        binding.btnTogglePassword.setOnClickListener {
            ViewUtils.togglePasswordVisibility(binding.etPassword, binding.btnTogglePassword)
        }
        binding.btnLogin.setOnClickListener { attemptLogin() }
        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, ActivityRegister::class.java))
        }
    }

    private fun attemptLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (username.isEmpty()) {
            showToast(R.string.msg_username_required)
            return
        }
        if (password.isEmpty()) {
            showToast(R.string.msg_password_required)
            return
        }
        if (!db.isUsernameTaken(username)) {
            showToast(R.string.msg_username_not_registered)
            return
        }
        val user = db.loginUser(username, password)
        if (user == null) {
            showToast(R.string.msg_password_incorrect)
            return
        }

        pendingUser = user

        val hasSmsPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasSmsPermission) {
            sendOtpAndOpenOtpScreen()
        } else {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun sendOtpAndOpenOtpScreen() {
        val user = pendingUser ?: return
        val otp = SmsHelper.generateOtp()

        if (!SmsHelper.sendOtp(this, user.phoneNumber, otp)) {
            showToast(R.string.msg_sms_failed)
            return
        }

        showToast(R.string.msg_otp_sent)
        val intent = Intent(this, ActivityOTP::class.java).apply {
            putExtra(ActivityOTP.EXTRA_USER_ID, user.userId)
            putExtra(ActivityOTP.EXTRA_PHONE, user.phoneNumber)
            putExtra(ActivityOTP.EXTRA_OTP, otp)
        }
        startActivity(intent)
    }
}