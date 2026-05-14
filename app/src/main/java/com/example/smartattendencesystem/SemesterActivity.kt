package com.example.smartattendencesystem

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SemesterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_selection)

        val tvTitle = findViewById<TextView>(R.id.tvSelectionTitle)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rv = findViewById<RecyclerView>(R.id.rvSelection)

        val dept = intent.getStringExtra("dept") ?: ""
        val target = intent.getStringExtra("target") ?: "students"
        tvTitle.text = "Select Semester"
        btnBack.setOnClickListener { finish() }

        val semesters = listOf("1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th")
        
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = SelectionAdapter(semesters) { sem ->
            val intent = Intent(this, SectionActivity::class.java)
            intent.putExtra("dept", dept)
            intent.putExtra("sem", sem)
            intent.putExtra("target", target)
            startActivity(intent)
        }
    }
}