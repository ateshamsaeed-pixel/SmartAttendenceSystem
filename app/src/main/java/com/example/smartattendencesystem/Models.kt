package com.example.smartattendencesystem

data class AttendanceRecord(
    val name: String,
    val rollNo: String,
    val status: String
)

data class AttendanceStats(
    val total: Int,
    val present: Int,
    val absent: Int
)

data class StudentReport(
    val name: String,
    val rollNo: String,
    val presents: Int,
    val absents: Int,
    val dept: String? = null,
    val sem: String? = null,
    val sec: String? = null
)

data class ExportRecord(
    val name: String,
    val rollNo: String,
    val date: String,
    val status: String,
    val dept: String,
    val sem: String,
    val sec: String
)