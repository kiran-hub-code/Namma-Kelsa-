package com.nammakelsa.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigation = findViewById(R.id.bottom_navigation)

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.nav_workers -> {
                    replaceFragment(WorkersFragment())
                    true
                }
                R.id.nav_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        // Handle initial selection from Intent
        val startTab = intent.getIntExtra("START_TAB", R.id.nav_home)
        bottomNavigation.selectedItemId = startTab
        
        // Initial fragment if none selected via selectedItemId (safety)
        if (savedInstanceState == null && bottomNavigation.selectedItemId == R.id.nav_home) {
            replaceFragment(HomeFragment())
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun setSelectedTab(itemId: Int) {
        bottomNavigation.selectedItemId = itemId
    }
}
