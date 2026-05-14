package com.example.smartattendencesystem

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartattendencesystem.databinding.ActivityStudentReportBinding

class StudentReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentReportBinding
    private lateinit var dbHelper: StudentDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = StudentDatabaseHelper(this)

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userRole = sharedPref.getString("userRole", "Student")
        val userRollNo = sharedPref.getString("userRollNo", "")

        binding.btnBack.setOnClickListener { finish() }

        if (userRole == "Student" && !userRollNo.isNullOrEmpty()) {
            fetchStudentPerformance(userRollNo)
        }

        // Search Button ya Enter par data fetch karein
        binding.etSearchStudent.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val searchQuery = binding.etSearchStudent.text.toString().trim()
                if (searchQuery.isNotEmpty()) {
                    fetchStudentPerformance(searchQuery)
                } else {
                    Toast.makeText(this, "Please enter Name or Roll No", Toast.LENGTH_SHORT).show()
                }
                true
            } else {
                false
            }
        }
    }

    private fun fetchStudentPerformance(query: String) {
        val report = dbHelper.getStudentStats(query)

        if (report != null) {
            updateUI(report)
        } else {
            Toast.makeText(this, "Student not found in database!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUI(report: StudentReport) {
        val totalDays = report.presents + report.absents
        val percentage = if (totalDays > 0) (report.presents.toDouble() / totalDays * 100).toInt() else 0

        binding.tvReportStudentName.text = report.name
        binding.tvReportRollNo.text = "Roll No: ${report.rollNo}"
        binding.tvReportClass.text = "${report.dept} - Sem ${report.sem} (${report.sec})"
        binding.tvTotalPresents.text = report.presents.toString()
        binding.tvTotalAbsents.text = report.absents.toString()
        binding.tvAttendancePercent.text = "$percentage%"
        binding.pbAttendance.setProgress(percentage, true)

        // Low attendance par red color (under 75%)
        if (percentage < 75) {
            binding.tvAttendancePercent.setTextColor(resources.getColor(android.R.color.holo_red_light, null))
            binding.pbAttendance.setIndicatorColor(resources.getColor(android.R.color.holo_red_light, null))
        } else {
            binding.tvAttendancePercent.setTextColor(resources.getColor(android.R.color.holo_green_light, null))
            binding.pbAttendance.setIndicatorColor(resources.getColor(android.R.color.holo_green_light, null))
        }
    }
}