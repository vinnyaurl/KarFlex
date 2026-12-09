package com.example.karflex.util

import android.app.Activity
import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

object InsetsUtil {

    private val navigationScrim = Color.argb(0x80, 0x1B, 0x1B, 0x1B)

    fun setupEdgeToEdge(activity: ComponentActivity, darkStatusIcons: Boolean) {
        activity.enableEdgeToEdge(
            statusBarStyle = if (darkStatusIcons) {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            } else {
                SystemBarStyle.dark(Color.TRANSPARENT)
            },
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, navigationScrim)
        )
    }

    fun setStatusBarIconsDark(activity: Activity, dark: Boolean) {
        WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            .isAppearanceLightStatusBars = dark
    }

    fun applySystemBarsPadding(
        view: View,
        top: Boolean = true,
        bottom: Boolean = true,
        sides: Boolean = true,
        includeIme: Boolean = false
    ) {
        val startLeft = view.paddingLeft
        val startTop = view.paddingTop
        val startRight = view.paddingRight
        val startBottom = view.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            var types = WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout()
            if (includeIme) types = types or WindowInsetsCompat.Type.ime()

            val bars = insets.getInsets(types)
            v.setPadding(
                startLeft + if (sides) bars.left else 0,
                startTop + if (top) bars.top else 0,
                startRight + if (sides) bars.right else 0,
                startBottom + if (bottom) bars.bottom else 0
            )
            insets
        }
        ViewCompat.requestApplyInsets(view)
    }
}