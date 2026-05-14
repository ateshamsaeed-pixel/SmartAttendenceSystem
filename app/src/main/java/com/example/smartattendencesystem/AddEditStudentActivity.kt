package com.example.smartattendencesystem

import android.content.Context
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class AddEditStudentActivity : AppCompatActivity() {

    private lateinit var etRoll: EditText
    private lateinit var etName: EditText
    private lateinit var etDept: EditText
    private lateinit var etSem: EditText
    private lateinit var etSec: EditText
    private lateinit var dbHelper: StudentDatabaseHelper
    private var isEditMode = false
    private var oldRollNo: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userRole = sharedPref.getString("userRole", "Student")

        if (userRole != "Admin") {
            Toast.makeText(this, "Access Denied!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_add_edit_student)

        dbHelper = StudentDatabaseHelper(this)
        
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        etRoll = findViewById(R.id.etRollNo)
        etName = findViewById(R.id.etName)
        etDept = findViewById(R.id.etDept)
        etSem = findViewById(R.id.etSem)
        etSec = findViewById(R.id.etSec)
        val btnSave = findViewById<MaterialButton>(R.id.btnSave)

        // Check if we are editing
        if (intent.hasExtra("roll_no")) {
            isEditMode = true
            tvTitle.text = "Edit Student"
            oldRollNo = intent.getStringExtra("roll_no")
            etRoll.setText(oldRollNo)
            etName.setText(intent.getStringExtra("name"))
            // In real app, we'd fetch the full student details from DB here
            // For now, let's just prefill from Intent if available
        } else {
            // Pre-fill from selection flow
            etDept.setText(intent.getStringExtra("dept"))
            etSem.setText(intent.getStringExtra("sem"))
            etSec.setText(intent.getStringExtra("sec"))
        }

        btnSave.setOnClickListener {
            saveStudent()
        }
    }

    private fun saveStudent() {
        val roll = etRoll.text.toString().trim()
        val name = etName.text.toString().trim()
        val dept = etDept.text.toString().trim()
        val sem = etSem.text.toString().trim()
        val sec = etSec.text.toString().trim()

        if (roll.isEmpty() || name.isEmpty() || dept.isEmpty() || sem.isEmpty() || sec.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (isEditMode) {
            dbHelper.updateStudent(oldRollNo!!, roll, name, dept, sem, sec)
            Toast.makeText(this, "Student Updated", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            val existing = dbHelper.searchStudents(roll)
            val alreadyExists = existing.any { it.id.equals(roll, ignoreCase = true) }
            
            if (alreadyExists) {
                Toast.makeText(this, "Roll No already exists!", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.insertStudent(roll, name, dept, sem, sec)
                Toast.makeText(this, "Student Added", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}