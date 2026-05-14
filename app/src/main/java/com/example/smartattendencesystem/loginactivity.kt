package com.example.smartattendencesystem

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val tvSignUp = findViewById<TextView>(R.id.tvSignUp)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val etEmailOrPhone = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val userDb = UserDatabaseHelper(this)

        btnLogin.setOnClickListener {
            val identifier = etEmailOrPhone.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (identifier.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
            } else {
                val session = userDb.checkUser(identifier, pass)
                if (session != null) {
                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                    
                    // Save logged in user's details for Dashboard and features
                    val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    sharedPref.edit().apply {
                        putString("userName", session.name)
                        putString("userRole", session.role)
                        putString("userRollNo", session.rollNo)
                        putString("userSemester", session.semester)
                        putString("userSection", session.section)
                        putString("userDepartment", session.department)
                        apply()
                    }

                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                } else if (identifier == "admin@gmail.com" && pass == "admin123") {
                    Toast.makeText(this, "Admin Login Successful!", Toast.LENGTH_SHORT).show()
                    
                    val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    sharedPref.edit().apply {
                        putString("userName", "Super Admin")
                        putString("userRole", "Admin")
                        putString("userRollNo", null)
                        apply()
                    }

                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Invalid Email/Phone or Password!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }
}