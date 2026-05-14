package com.example.smartattendencesystem

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class StudentListActivity : AppCompatActivity() {

    private lateinit var rvStudents: RecyclerView
    private lateinit var adapter: StudentAdapter
    private lateinit var dbHelper: StudentDatabaseHelper
    private lateinit var etSearch: EditText
    private lateinit var tvEmptyState: TextView
    
    private var dept: String? = null
    private var sem: String? = null
    private var sec: String? = null
    private var userRole: String? = "Student"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_list)

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        userRole = sharedPref.getString("userRole", "Student")

        dbHelper = StudentDatabaseHelper(this)
        rvStudents = findViewById(R.id.rvStudents)
        etSearch = findViewById(R.id.etSearch)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnAdd = findViewById<ImageView>(R.id.btnAddStudent)
        val tvTitle = findViewById<TextView>(R.id.tvTitle)

        if (userRole == "Student") {
            btnAdd.visibility = View.GONE
        }

        dept = intent.getStringExtra("dept")
        sem = intent.getStringExtra("sem")
        sec = intent.getStringExtra("sec")

        if (dept != null && sem != null && sec != null) {
            tvTitle.text = "$dept ($sem$sec)"
        }

        btnBack.setOnClickListener { finish() }
        btnAdd.setOnClickListener {
            val intent = Intent(this, AddEditStudentActivity::class.java)
            intent.putExtra("dept", dept)
            intent.putExtra("sem", sem)
            intent.putExtra("sec", sec)
            startActivity(intent)
        }

        setupRecyclerView()
        loadStudents()
        setupSearch()
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    val filteredList = dbHelper.searchFilteredStudents(query, dept, sem, sec)
                    updateUIList(filteredList)
                } else {
                    loadStudents()
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupRecyclerView() {
        adapter = StudentAdapter(
            emptyList(),
            isAdmin = (userRole == "Admin"),
            onEditClick = { student ->
                val intent = Intent(this, AddEditStudentActivity::class.java)
                intent.putExtra("roll_no", student.id)
                intent.putExtra("name", student.name)
                // Extracting info from display class name is risky, but let's just pass the student id and reload in edit screen
                startActivity(intent)
            },
            onDeleteClick = { student ->
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Delete Student")
                    .setMessage("Are you sure you want to delete this student?")
                    .setPositiveButton("Yes") { _, _ ->
                        dbHelper.deleteStudent(student.id)
                        Toast.makeText(this, "Student Deleted", Toast.LENGTH_SHORT).show()
                        loadStudents()
                    }
                    .setNegativeButton("No", null)
                    .show()
            }
        )
        rvStudents.layoutManager = LinearLayoutManager(this)
        rvStudents.adapter = adapter
    }

    private fun loadStudents() {
        val list = if (dept != null && sem != null && sec != null) {
            dbHelper.getFilteredStudents(dept!!, sem!!, sec!!)
        } else {
            dbHelper.getAllStudents()
        }
        updateUIList(list)
    }

    private fun updateUIList(list: List<Student>) {
        if (list.isEmpty()) {
            rvStudents.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
            tvEmptyState.text = "No student found in $dept - $sem ($sec)"
        } else {
            rvStudents.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
            adapter.updateList(list)
        }
    }

    override fun onResume() {
        super.onResume()
        loadStudents()
    }
}