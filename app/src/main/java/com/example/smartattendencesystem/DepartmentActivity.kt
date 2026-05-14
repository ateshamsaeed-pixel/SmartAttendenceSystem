package com.example.smartattendencesystem

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DepartmentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_selection)

        val tvTitle = findViewById<TextView>(R.id.tvSelectionTitle)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rv = findViewById<RecyclerView>(R.id.rvSelection)

        tvTitle.text = "Select Department"
        btnBack.setOnClickListener { finish() }

        val departments = listOf(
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
        
        val target = intent.getStringExtra("target") ?: "students"
        
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = SelectionAdapter(departments) { dept ->
            val intent = Intent(this, SemesterActivity::class.java)
            intent.putExtra("dept", dept)
            intent.putExtra("target", target)
            startActivity(intent)
        }
    }
}

class SelectionAdapter(
    private val items: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<SelectionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvItemName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_selection, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvName.text = items[position]
        holder.itemView.setOnClickListener { onClick(items[position]) }
    }

    override fun getItemCount() = items.size
}