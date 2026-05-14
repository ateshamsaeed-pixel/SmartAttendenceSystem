package com.example.smartattendencesystem

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.io.OutputStream

class IdCardActivity : AppCompatActivity() {

    private lateinit var dbHelper: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_id_card)

        dbHelper = UserDatabaseHelper(this)

        val idCardContainer = findViewById<View>(R.id.idCardContainer)
        val ivProfile = findViewById<ImageView>(R.id.ivIdProfile)
        val tvName = findViewById<TextView>(R.id.tvIdName)
        val tvRole = findViewById<TextView>(R.id.tvIdRole)
        val tvIdNo = findViewById<TextView>(R.id.tvIdNo)
        val tvDept = findViewById<TextView>(R.id.tvIdDept)
        
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnDownload = findViewById<MaterialButton>(R.id.btnDownload)

        btnBack.setOnClickListener { finish() }
        
        btnDownload.setOnClickListener {
            saveCardAsImage(idCardContainer)
        }

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val currentUserName = sharedPref.getString("userName", "") ?: ""
        
        loadCardData(currentUserName, ivProfile, tvName, tvRole, tvIdNo, tvDept)
    }

    private fun saveCardAsImage(view: View) {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        val fileName = "ID_Card_${System.currentTimeMillis()}.png"
        
        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/AttendanceSystem")
                }
            }

            val uri: Uri? = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                val outputStream: OutputStream? = contentResolver.openOutputStream(it)
                outputStream?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                Toast.makeText(this, "ID Card Saved to Gallery!", Toast.LENGTH_LONG).show()
            } ?: run {
                Toast.makeText(this, "Failed to save ID Card", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadCardData(
        name: String,
        ivProfile: ImageView,
        tvName: TextView,
        tvRole: TextView,
        tvIdNo: TextView,
        tvDept: TextView
    ) {
        val user = dbHelper.getUserDetails(name)
        user?.let {
            tvName.text = it.name.uppercase()
            tvRole.text = it.role.uppercase()
            
            if (it.role == "Admin") {
                tvIdNo.text = "ADM-FUUAST-001"
                tvDept.text = "ADMINISTRATION"
            } else {
                tvIdNo.text = it.rollNo ?: "N/A"
                tvDept.text = it.department?.uppercase() ?: "N/A"
            }

            if (!it.profilePic.isNullOrEmpty()) {
                try {
                    ivProfile.setImageURI(Uri.parse(it.profilePic))
                } catch (e: Exception) {
                    ivProfile.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
        }
    }
}
