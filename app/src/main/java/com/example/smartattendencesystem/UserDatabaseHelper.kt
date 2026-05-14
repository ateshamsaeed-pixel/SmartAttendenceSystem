package com.example.smartattendencesystem

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class UserDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "UserDB", null, 5) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT, phone TEXT, password TEXT, profile_pic TEXT, role TEXT, roll_no TEXT, semester TEXT, section TEXT, department TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 5) {
            db.execSQL("DROP TABLE IF EXISTS users")
            onCreate(db)
        }
    }

    fun registerUser(name: String, email: String, phone: String, pass: String, role: String, rollNo: String?, semester: String? = null, section: String? = null, department: String? = null): Boolean {
        val db = this.writableDatabase
        val v = ContentValues()
        v.put("name", name)
        v.put("email", email)
        v.put("phone", phone)
        v.put("password", pass)
        v.put("role", role)
        v.put("roll_no", rollNo)
        v.put("semester", semester)
        v.put("section", section)
        v.put("department", department)
        val result = db.insert("users", null, v)
        return result != -1L
    }

    fun checkUser(emailOrPhone: String, pass: String): UserSession? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT name, role, roll_no, semester, section, department FROM users WHERE (email = ? OR phone = ?) AND password = ?",
            arrayOf(emailOrPhone, emailOrPhone, pass)
        )
        var session: UserSession? = null
        if (cursor.moveToFirst()) {
            session = UserSession(
                cursor.getString(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getString(4),
                cursor.getString(5)
            )
        }
        cursor.close()
        return session
    }

    fun getUserDetails(name: String): UserProfile? {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT name, email, phone, profile_pic, role, roll_no, semester, section, department FROM users WHERE name = ?", arrayOf(name))
        var profile: UserProfile? = null
        if (cursor.moveToFirst()) {
            profile = UserProfile(
                cursor.getString(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getString(4),
                cursor.getString(5),
                cursor.getString(6),
                cursor.getString(7),
                cursor.getString(8)
            )
        }
        cursor.close()
        return profile
    }

    fun updateProfile(oldName: String, newName: String, imageUri: String?): Boolean {
        val db = this.writableDatabase
        val v = ContentValues()
        v.put("name", newName)
        if (imageUri != null) v.put("profile_pic", imageUri)
        val res = db.update("users", v, "name = ?", arrayOf(oldName))
        return res > 0
    }
}

data class UserSession(
    val name: String,
    val role: String,
    val rollNo: String?,
    val semester: String? = null,
    val section: String? = null,
    val department: String? = null
)

data class UserProfile(
    val name: String,
    val email: String,
    val phone: String,
    val profilePic: String?,
    val role: String,
    val rollNo: String?,
    val semester: String? = null,
    val section: String? = null,
    val department: String? = null
)
