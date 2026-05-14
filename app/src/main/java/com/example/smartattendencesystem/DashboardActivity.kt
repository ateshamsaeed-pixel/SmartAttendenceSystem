package com.example.smartattendencesystem

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvTotal: TextView
    private lateinit var tvPresent: TextView
    private lateinit var tvAbsent: TextView
    private lateinit var dbHelper: StudentDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        dbHelper = StudentDatabaseHelper(this)

        // 1. UI Elements initialize karna
        val tvAdminName = findViewById<TextView>(R.id.tvAdminName)
        val btnStudentsList = findViewById<MaterialCardView>(R.id.btnStudentsList)
        val btnMarkAttendance = findViewById<MaterialCardView>(R.id.btnMarkAttendance)
        val btnHistory = findViewById<MaterialCardView>(R.id.btnHistory)
        val btnReports = findViewById<MaterialCardView>(R.id.btnReports)
        val btnMonthlyReport = findViewById<MaterialCardView>(R.id.btnMonthlyReport)
        val btnIdCard = findViewById<MaterialCardView>(R.id.btnIdCard)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        val btnLogoutHeader = findViewById<android.view.View>(R.id.btnLogout)
        val btnThemeToggle = findViewById<android.view.View>(R.id.btnThemeToggle)
        val ivThemeIcon = findViewById<ImageView>(R.id.ivThemeIcon)
        val tvThemeText = findViewById<TextView>(R.id.tvThemeText)

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        // Initialize theme UI
        val isDarkMode = sharedPref.getBoolean("isDarkMode", false)
        updateThemeUI(isDarkMode, ivThemeIcon, tvThemeText)

        btnThemeToggle.setOnClickListener {
            val newDarkMode = !sharedPref.getBoolean("isDarkMode", false)
            sharedPref.edit().putBoolean("isDarkMode", newDarkMode).apply()
            
            if (newDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            // Activity will recreate automatically to apply theme
        }
        
        btnLogoutHeader.setOnClickListener {
            sharedPref.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        tvTotal = findViewById(R.id.tvTotalCount)
        tvPresent = findViewById(R.id.tvPresentCount)
        tvAbsent = findViewById(R.id.tvAbsentCount)

        // 2. Saved Name Display karna
        val savedName = sharedPref.getString("userName", "User")
        val userRole = sharedPref.getString("userRole", "Student")
        val userRollNo = sharedPref.getString("userRollNo", "")
        
        val tvUserRole = findViewById<TextView>(R.id.tvUserRole)
        tvAdminName.text = "$savedName 😎"
        tvUserRole.text = if (userRole == "Admin") "Admin Panel" else "Student Panel"
        
        // Custom background for Admin panel indicator
        if (userRole == "Admin") {
            tvUserRole.setTextColor(resources.getColor(R.color.accent_orange, null))
        }

        // 3. Quick Action Buttons Logic
        btnStudentsList.setOnClickListener {
            val intent = Intent(this, DepartmentActivity::class.java)
            intent.putExtra("target", "students")
            startActivity(intent)
        }

        btnMarkAttendance.setOnClickListener {
            if (userRole == "Student") {
                if (!userRollNo.isNullOrEmpty()) {
                    val currentDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                    dbHelper.markAttendance(userRollNo, currentDate, "Present")
                    Toast.makeText(this, "Attendance Marked for Today!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Roll Number not found!", Toast.LENGTH_SHORT).show()
                }
            } else {
                val intent = Intent(this, DepartmentActivity::class.java)
                intent.putExtra("target", "attendance")
                startActivity(intent)
            }
        }

        btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        btnReports.setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }

        btnMonthlyReport.setOnClickListener {
            startActivity(Intent(this, StudentReportActivity::class.java))
        }

        btnIdCard.setOnClickListener {
            startActivity(Intent(this, IdCardActivity::class.java))
        }

        // 4. Bottom Navigation Menu Logic
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_students -> {
                    startActivity(Intent(this, DepartmentActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                R.id.nav_dev -> {
                    startActivity(Intent(this, DeveloperActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun updateStats() {
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userRole = sharedPref.getString("userRole", "Student")
        val userRollNo = sharedPref.getString("userRollNo", "")

        if (userRole == "Student" && !userRollNo.isNullOrEmpty()) {
            val report = dbHelper.getStudentStats(userRollNo)
            if (report != null) {
                tvTotal.text = (report.presents + report.absents).toString()
                tvPresent.text = report.presents.toString()
                tvAbsent.text = report.absents.toString()
            }
        } else {
            val stats = dbHelper.getAttendanceStats()
            tvTotal.text = stats.total.toString()
            tvPresent.text = stats.present.toString()
            tvAbsent.text = stats.absent.toString()
        }
    }

    private fun updateThemeUI(isDarkMode: Boolean, icon: ImageView, text: TextView) {
        if (isDarkMode) {
            icon.setImageResource(android.R.drawable.ic_menu_recent_history) // Moon-like icon
            text.text = "Dark"
        } else {
            icon.setImageResource(android.R.drawable.ic_menu_day)
            text.text = "Light"
        }
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }
}