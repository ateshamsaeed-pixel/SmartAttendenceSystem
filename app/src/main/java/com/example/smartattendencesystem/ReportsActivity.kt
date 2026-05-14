package com.example.smartattendencesystem

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.OutputStream

class ReportsActivity : AppCompatActivity() {
    
    private lateinit var dbHelper: StudentDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_reports)

        dbHelper = StudentDatabaseHelper(this)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        val tvPresent = findViewById<TextView>(R.id.tvPresent)
        val tvAbsent = findViewById<TextView>(R.id.tvAbsent)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnIndividualReport = findViewById<Button>(R.id.btnIndividualReport)
        val btnExport = findViewById<Button>(R.id.btnExportExcel)

        btnBack.setOnClickListener { finish() }

        btnIndividualReport.setOnClickListener {
            startActivity(Intent(this, StudentReportActivity::class.java))
        }

        btnExport.setOnClickListener {
            showExportFilterDialog()
        }

        val stats = dbHelper.getAttendanceStats()
        tvTotal.text = "Total Students: ${stats.total}"
        tvPresent.text = "Present Today: ${stats.present}"
        tvAbsent.text = "Absent Today: ${stats.absent}"
    }

    private fun showExportFilterDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_export_filter, null)
        val spinnerDept = dialogView.findViewById<Spinner>(R.id.spinnerDept)
        val spinnerSem = dialogView.findViewById<Spinner>(R.id.spinnerSem)
        val spinnerSec = dialogView.findViewById<Spinner>(R.id.spinnerSec)

        val departments = listOf(
            "Computer Science", "Software Engineering", "Information Technology",
            "Artificial Intelligence", "International Relations", "Mass Communication",
            "English", "Data Science", "Cyber Security", "BBA", "Psychology"
        )
        val semesters = listOf("1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th")
        val sections = listOf("A", "B", "C", "D")

        spinnerDept.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, departments)
        spinnerSem.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, semesters)
        spinnerSec.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sections)

        MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton("Download") { _, _ ->
                val dept = spinnerDept.selectedItem.toString()
                val sem = spinnerSem.selectedItem.toString()
                val sec = spinnerSec.selectedItem.toString()
                exportAttendanceToCSV(dept, sem, sec)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun exportAttendanceToCSV(dept: String, sem: String, sec: String) {
        val records = dbHelper.getFilteredAttendanceRecords(dept, sem, sec)
        if (records.isEmpty()) {
            Toast.makeText(this, "No records found for $dept - Sem $sem ($sec)", Toast.LENGTH_SHORT).show()
            return
        }

        val fileName = "${dept}_Sem${sem}_Sec${sec}_Report_${System.currentTimeMillis()}.csv"
        val csvHeader = "Name,Roll No,Date,Status,Department,Semester,Section\n"
        val csvData = StringBuilder()
        csvData.append(csvHeader)

        for (record in records) {
            csvData.append("${record.name},${record.rollNo},${record.date},${record.status},${record.dept},${record.sem},${record.sec}\n")
        }

        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/AttendanceSystem")
                }
            }

            val uri: Uri? = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                val outputStream: OutputStream? = contentResolver.openOutputStream(it)
                outputStream?.use { stream ->
                    stream.write(csvData.toString().toByteArray())
                }
                Toast.makeText(this, "File saved: $fileName", Toast.LENGTH_LONG).show()
            } ?: run {
                Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}