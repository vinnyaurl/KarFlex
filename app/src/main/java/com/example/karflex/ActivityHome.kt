package com.example.karflex

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.karflex.util.InsetsUtil
import com.google.android.material.bottomnavigation.BottomNavigationView

class ActivityHome : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        InsetsUtil.setupEdgeToEdge(this, darkStatusIcons = false)
        setContentView(R.layout.activity_home)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_browse -> showFragment(BrowseFragment())
                R.id.nav_my_rental -> showFragment(MyRentalFragment())
                R.id.nav_profile -> showFragment(ProfileFragment())
                else -> return@setOnItemSelectedListener false
            }
            updateStatusBarIcons(item.itemId)
            true
        }


        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_browse
        } else {
            updateStatusBarIcons(bottomNav.selectedItemId)
        }
    }


    private fun updateStatusBarIcons(selectedItemId: Int) {
        InsetsUtil.setStatusBarIconsDark(this, selectedItemId == R.id.nav_my_rental)
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}