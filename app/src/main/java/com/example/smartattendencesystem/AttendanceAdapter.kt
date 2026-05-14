package com.example.smartattendencesystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AttendanceAdapter(private val studentList: List<Student>) :
    RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {

    private val attendanceData = mutableMapOf<String, String>() // RollNo -> Status

    init {
        // Default present
        studentList.forEach { attendanceData[it.id] = "Present" }
    }

    class AttendanceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudentName)
        val tvRoll: TextView = view.findViewById(R.id.tvRollNo)
        val rgStatus: RadioGroup = view.findViewById(R.id.rgStatus)
        val rbPresent: RadioButton = view.findViewById(R.id.rbPresent)
        val rbAbsent: RadioButton = view.findViewById(R.id.rbAbsent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attendance, parent, false)
        return AttendanceViewHolder(view)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        val student = studentList[position]
        holder.tvName.text = student.name
        holder.tvRoll.text = student.id

        // Set state
        if (attendanceData[student.id] == "Present") holder.rbPresent.isChecked = true
        else holder.rbAbsent.isChecked = true

        holder.rgStatus.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbPresent) {
                attendanceData[student.id] = "Present"
            } else {
                attendanceData[student.id] = "Absent"
            }
        }
    }

    override fun getItemCount(): Int = studentList.size

    fun getAttendance(): Map<String, String> = attendanceData
}