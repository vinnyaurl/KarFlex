package com.example.karflex.util

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import kotlin.random.Random

object SmsHelper {

    private const val TAG = "KarFlexOTP"

    fun generateOtp(): String = Random.nextInt(0, 10000).toString().padStart(4, '0')

    @Suppress("DEPRECATION")
    fun sendOtp(context: Context, phoneNumber: String, otp: String): Boolean {

        return try {
            val smsManager: SmsManager =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(SmsManager::class.java)
                } else {
                    SmsManager.getDefault()
                }
            val message = "Your KarFlex OTP code is $otp. Do not share this code with anyone."
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS", e)
            false
        }
    }
}