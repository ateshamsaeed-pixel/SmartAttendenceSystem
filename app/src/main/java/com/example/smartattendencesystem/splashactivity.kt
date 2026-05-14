package com.example.smartattendencesystem

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import android.content.Context

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Theme apply karne ke liye layout load hone se pehle check karna hoga
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val isDarkMode = sharedPref.getBoolean("isDarkMode", false)
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // 3 seconds ka delay
        Handler(Looper.getMainLooper()).postDelayed({
            // Splash ke baad LoginActivity par jayenge
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Taake user back button dabaye toh wapis splash na aaye
        }, 3000)
    }
}