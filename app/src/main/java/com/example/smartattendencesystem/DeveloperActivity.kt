package com.example.smartattendencesystem

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class DeveloperActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_developer)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnInsta = findViewById<MaterialButton>(R.id.btnInstagram)
        val btnEmail = findViewById<MaterialButton>(R.id.btnEmail)
        val btnWhatsApp = findViewById<MaterialButton>(R.id.btnWhatsApp)

        btnBack.setOnClickListener { finish() }

        btnInsta.setOnClickListener {
            openUrl("https://www.instagram.com/theglobaledge_/")
        }

        btnEmail.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:edgetheglobal@gmail.com")
                putExtra(Intent.EXTRA_SUBJECT, "Contact from Attendance App")
            }
            startActivity(intent)
        }

        btnWhatsApp.setOnClickListener {
            openUrl("https://wa.me/923134489923")
        }
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }
}