package com.example.smartattendencesystem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class SignupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val etName = findViewById<EditText>(R.id.etRegName)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etPhone = findViewById<EditText>(R.id.etRegPhone)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val etRollNo = findViewById<EditText>(R.id.etRegRollNo)
        val cardRollNo = findViewById<MaterialCardView>(R.id.cardRollNo)
        val llStudentFields = findViewById<LinearLayout>(R.id.llStudentFields)
        val spDepartment = findViewById<Spinner>(R.id.spDepartment)
        val spSemester = findViewById<Spinner>(R.id.spSemester)
        val spSection = findViewById<Spinner>(R.id.spSection)
        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val btnSignup = findViewById<MaterialButton>(R.id.btnSignup)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        val userDb = UserDatabaseHelper(this)
        val studentDb = StudentDatabaseHelper(this)

        // Setup Spinners
        val departments = arrayOf(
            "Select Department", 
            "Computer Science", 
            "Software Engineering", 
            "Information Technology", 
            "Artificial Intelligence", 
            "International Relations", 
            "Mass Communication", 
            "English", 
            "Data Science",
            "Cyber Security",
            "BBA",
            "Psychology"
        )
        val semesters = arrayOf("Select Semester", "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th")
        val sections = arrayOf("Select Section", "A", "B", "C", "D")

        spDepartment.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, departments)
        spSemester.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, semesters)
        spSection.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sections)

        // Student selected by default, show Student fields
        rgRole.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbStudent) {
                cardRollNo.visibility = View.VISIBLE
                llStudentFields.visibility = View.VISIBLE
            } else {
                cardRollNo.visibility = View.GONE
                llStudentFields.visibility = View.GONE
            }
        }

        btnSignup.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val pass = etPassword.text.toString().trim()
            val rollNo = etRollNo.text.toString().trim()
            val department = spDepartment.selectedItem.toString()
            val semester = spSemester.selectedItem.toString()
            val section = spSection.selectedItem.toString()
            
            val selectedRoleId = rgRole.checkedRadioButtonId
            val role = if (selectedRoleId == R.id.rbAdmin) "Admin" else "Student"

            if (name.isEmpty() || (email.isEmpty() && phone.isEmpty()) || pass.isEmpty()) {
                Toast.makeText(this, "Please fill required fields (Name, Email/Phone, Password)!", Toast.LENGTH_SHORT).show()
            } else if (role == "Student" && (rollNo.isEmpty() || department == "Select Department" || semester == "Select Semester" || section == "Select Section")) {
                Toast.makeText(this, "Please select Department, Semester, Section and enter Roll No!", Toast.LENGTH_SHORT).show()
            } else {
                val success = userDb.registerUser(
                    name, email, phone, pass, role, 
                    if (role == "Student") rollNo else null,
                    if (role == "Student") semester else null,
                    if (role == "Student") section else null,
                    if (role == "Student") department else null
                )
                if (success) {
                    if (role == "Student") {
                        // Also add to Student table for attendance tracking
                        studentDb.insertStudent(rollNo, name, department, semester, section)
                    }
                    Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Registration Failed!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
