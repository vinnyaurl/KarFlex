package com.example.karflex.util

import android.content.Context
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.annotation.StringRes
import com.example.karflex.R

fun Context.showToast(@StringRes messageRes: Int) {
    Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
}

object ViewUtils {

    /** Tampilkan/sembunyikan isi password sambil mengganti ikon mata. */
    fun togglePasswordVisibility(editText: EditText, toggleButton: ImageButton) {
        val isCurrentlyVisible =
            editText.transformationMethod is HideReturnsTransformationMethod

        if (isCurrentlyVisible) {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
            toggleButton.setImageResource(R.drawable.ic_visibility)
        } else {
            editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            toggleButton.setImageResource(R.drawable.ic_visibility_off)
        }
        // Kursor tetap di akhir teks
        editText.setSelection(editText.text.length)
    }
}