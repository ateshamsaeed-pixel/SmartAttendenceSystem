package com.example.smartattendencesystem

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class AttendanceActivity : AppCompatActivity() {

    private lateinit var dbHelper: StudentDatabaseHelper
    private lateinit var adapter: AttendanceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userRole = sharedPref.getString("userRole", "Student")
        
        setContentView(R.layout.activity_attendance)

        dbHelper = StudentDatabaseHelper(this)
        val rvAttendance = findViewById<RecyclerView>(R.id.rvAttendance)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnSubmit = findViewById<MaterialButton>(R.id.btnSaveAttendance)
        val tvDate = findViewById<TextView>(R.id.tvDate)

        if (userRole == "Student") {
            btnSubmit.visibility = android.view.View.GONE
            Toast.makeText(this, "View Only Mode", Toast.LENGTH_SHORT).show()
        }

        val dept = intent.getStringExtra("dept")
        val sem = intent.getStringExtra("sem")
        val sec = intent.getStringExtra("sec")

        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        tvDate.text = currentDate

        btnBack.setOnClickListener { finish() }

        val students = if (dept != null && sem != null && sec != null) {
            dbHelper.getFilteredStudents(dept, sem, sec)
        } else {
            dbHelper.getAllStudents()
        }

        if (students.isEmpty()) {
            Toast.makeText(this, "No students found in this section.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        adapter = AttendanceAdapter(students)
        rvAttendance.layoutManager = LinearLayoutManager(this)
        rvAttendance.adapter = adapter

        btnSubmit.setOnClickListener {
            val attendanceMap = adapter.getAttendance()
            attendanceMap.forEach { (rollNo, status) ->
                dbHelper.markAttendance(rollNo, currentDate, status)
            }
            Toast.makeText(this, "Attendance Submitted Successfully", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}