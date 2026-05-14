package com.example.smartattendencesystem

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_selection)

        val tvTitle = findViewById<TextView>(R.id.tvSelectionTitle)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rv = findViewById<RecyclerView>(R.id.rvSelection)

        val dept = intent.getStringExtra("dept") ?: ""
        val sem = intent.getStringExtra("sem") ?: ""
        val target = intent.getStringExtra("target") ?: "students"
        
        tvTitle.text = "Select Section"
        btnBack.setOnClickListener { finish() }

        val sections = listOf("A", "B", "C", "D")
        
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = SelectionAdapter(sections) { sec ->
            val intent = if (target == "attendance") {
                Intent(this, AttendanceActivity::class.java)
            } else {
                Intent(this, StudentListActivity::class.java)
            }
            intent.putExtra("dept", dept)
            intent.putExtra("sem", sem)
            intent.putExtra("sec", sec)
            startActivity(intent)
        }
    }
}