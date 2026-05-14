package com.example.smartattendencesystem

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class StudentDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "StudentDB", null, 3) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE students (id INTEGER PRIMARY KEY AUTOINCREMENT, roll_no TEXT UNIQUE, name TEXT, department TEXT, semester TEXT, section TEXT)")
        db.execSQL("CREATE TABLE attendance (id INTEGER PRIMARY KEY AUTOINCREMENT, roll_no TEXT, date TEXT, status TEXT, FOREIGN KEY(roll_no) REFERENCES students(roll_no))")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            db.execSQL("DROP TABLE IF EXISTS students")
            db.execSQL("DROP TABLE IF EXISTS attendance")
            onCreate(db)
        }
    }

    fun markAttendance(rollNo: String, date: String, status: String) {
        val db = this.writableDatabase
        db.delete("attendance", "roll_no = ? AND date = ?", arrayOf(rollNo, date))
        val v = ContentValues()
        v.put("roll_no", rollNo)
        v.put("date", date)
        v.put("status", status)
        db.insert("attendance", null, v)
    }

    fun getAttendanceByDate(date: String): List<AttendanceRecord> {
        val list = mutableListOf<AttendanceRecord>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT s.name, a.roll_no, a.status FROM attendance a JOIN students s ON a.roll_no = s.roll_no WHERE a.date = ?",
            arrayOf(date)
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(AttendanceRecord(cursor.getString(0), cursor.getString(1), cursor.getString(2)))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // Excel export ke liye sara data
    fun getAllAttendanceRecords(): List<ExportRecord> {
        val list = mutableListOf<ExportRecord>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT s.name, a.roll_no, a.date, a.status, s.department, s.semester, s.section FROM attendance a JOIN students s ON a.roll_no = s.roll_no ORDER BY a.date DESC",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(ExportRecord(
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getFilteredAttendanceRecords(dept: String, sem: String, sec: String): List<ExportRecord> {
        val list = mutableListOf<ExportRecord>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT s.name, a.roll_no, a.date, a.status, s.department, s.semester, s.section FROM attendance a JOIN students s ON a.roll_no = s.roll_no WHERE s.department = ? AND s.semester = ? AND s.section = ? ORDER BY a.date DESC",
            arrayOf(dept, sem, sec)
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(ExportRecord(
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAttendanceStats(): AttendanceStats {
        val db = this.readableDatabase
        val totalCursor = db.rawQuery("SELECT COUNT(*) FROM students", null)
        val presentCursor = db.rawQuery("SELECT COUNT(*) FROM attendance WHERE status = 'Present' AND date = date('now')", null)
        val absentCursor = db.rawQuery("SELECT COUNT(*) FROM attendance WHERE status = 'Absent' AND date = date('now')", null)
        
        var total = 0
        var present = 0
        var absent = 0
        
        if (totalCursor.moveToFirst()) total = totalCursor.getInt(0)
        if (presentCursor.moveToFirst()) present = presentCursor.getInt(0)
        if (absentCursor.moveToFirst()) absent = absentCursor.getInt(0)
        
        totalCursor.close()
        presentCursor.close()
        absentCursor.close()
        
        return AttendanceStats(total, present, absent)
    }

    fun getStudentStats(query: String): StudentReport? {
        val db = this.readableDatabase
        val studentCursor = db.rawQuery("SELECT name, roll_no, department, semester, section FROM students WHERE roll_no = ? OR name LIKE ?", arrayOf(query, "%$query%"))

        if (studentCursor.moveToFirst()) {
            val name = studentCursor.getString(0)
            val rollNo = studentCursor.getString(1)
            val dept = studentCursor.getString(2)
            val sem = studentCursor.getString(3)
            val sec = studentCursor.getString(4)
            
            val presentCursor = db.rawQuery("SELECT COUNT(*) FROM attendance WHERE roll_no = ? AND status = 'Present'", arrayOf(rollNo))
            val absentCursor = db.rawQuery("SELECT COUNT(*) FROM attendance WHERE roll_no = ? AND status = 'Absent'", arrayOf(rollNo))

            var presents = 0
            var absents = 0
            if (presentCursor.moveToFirst()) presents = presentCursor.getInt(0)
            if (absentCursor.moveToFirst()) absents = absentCursor.getInt(0)

            presentCursor.close()
            absentCursor.close()
            studentCursor.close()

            return StudentReport(name, rollNo, presents, absents, dept, sem, sec)
        }
        studentCursor.close()
        return null
    }

    fun searchStudents(query: String): List<Student> {
        val list = mutableListOf<Student>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM students WHERE name LIKE ? OR roll_no LIKE ?", arrayOf("%$query%", "%$query%"))
        if (cursor.moveToFirst()) {
            do {
                list.add(Student(
                    cursor.getString(1),
                    cursor.getString(2),
                    "${cursor.getString(3)} - Sem ${cursor.getString(4)}${cursor.getString(5)}"
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun searchFilteredStudents(query: String, dept: String?, sem: String?, sec: String?): List<Student> {
        val list = mutableListOf<Student>()
        val db = this.readableDatabase
        
        val sql: String
        val args: Array<String>
        
        if (dept != null && sem != null && sec != null) {
            sql = "SELECT * FROM students WHERE (name LIKE ? OR roll_no LIKE ?) AND department = ? AND semester = ? AND section = ?"
            args = arrayOf("%$query%", "%$query%", dept, sem, sec)
        } else {
            sql = "SELECT * FROM students WHERE name LIKE ? OR roll_no LIKE ?"
            args = arrayOf("%$query%", "%$query%")
        }

        val cursor = db.rawQuery(sql, args)
        if (cursor.moveToFirst()) {
            do {
                list.add(Student(
                    cursor.getString(1),
                    cursor.getString(2),
                    "${cursor.getString(3)} - Sem ${cursor.getString(4)}${cursor.getString(5)}"
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getFilteredStudents(dept: String, sem: String, sec: String): List<Student> {
        val list = mutableListOf<Student>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM students WHERE department = ? AND semester = ? AND section = ?", arrayOf(dept, sem, sec))
        if (cursor.moveToFirst()) {
            do {
                list.add(Student(
                    cursor.getString(1),
                    cursor.getString(2),
                    "$dept - Sem $sem$sec"
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAllStudents(): List<Student> {
        val list = mutableListOf<Student>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM students", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(Student(
                    cursor.getString(1),
                    cursor.getString(2),
                    "${cursor.getString(3)} - Sem ${cursor.getString(4)}${cursor.getString(5)}"
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun insertStudent(roll: String, name: String, dept: String, sem: String, sec: String) {
        val db = this.writableDatabase
        val v = ContentValues()
        v.put("roll_no", roll)
        v.put("name", name)
        v.put("department", dept)
        v.put("semester", sem)
        v.put("section", sec)
        db.insertWithOnConflict("students", null, v, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun updateStudent(oldRoll: String, newRoll: String, name: String, dept: String, sem: String, sec: String) {
        val db = this.writableDatabase
        val v = ContentValues()
        v.put("roll_no", newRoll)
        v.put("name", name)
        v.put("department", dept)
        v.put("semester", sem)
        v.put("section", sec)
        db.update("students", v, "roll_no = ?", arrayOf(oldRoll))
    }

    fun deleteStudent(roll: String) {
        val db = this.writableDatabase
        db.delete("students", "roll_no = ?", arrayOf(roll))
    }
}