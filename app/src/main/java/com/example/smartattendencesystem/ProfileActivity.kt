package com.example.smartattendencesystem

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.yalantis.ucrop.UCrop
import java.io.File

class ProfileActivity : AppCompatActivity() {

    private lateinit var dbHelper: UserDatabaseHelper
    private var selectedImageUri: Uri? = null
    private lateinit var ivProfile: ImageView
    private lateinit var etName: EditText
    private lateinit var rowRollNo: View
    private lateinit var rowProgram: View
    private lateinit var rowDept: View
    private lateinit var rowValid: View

    private lateinit var tvBarcodeText: TextView
    private lateinit var ivBarcode: ImageView

    private val cropImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val resultUri = UCrop.getOutput(result.data!!)
            selectedImageUri = resultUri
            ivProfile.setImageURI(selectedImageUri)
        } else if (result.resultCode == UCrop.RESULT_ERROR) {
            val cropError = UCrop.getError(result.data!!)
            Toast.makeText(this, "Crop Error: ${cropError?.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val sourceUri = result.data?.data
            sourceUri?.let { uri ->
                startCrop(uri)
            }
        }
    }

    private fun startCrop(uri: Uri) {
        val destinationUri = Uri.fromFile(File(cacheDir, "cropped_image_${System.currentTimeMillis()}.jpg"))
        val options = UCrop.Options().apply {
            setCompressionQuality(80)
            setToolbarColor(Color.parseColor("#002147"))
            setStatusBarColor(Color.parseColor("#002147"))
            setToolbarWidgetColor(Color.WHITE)
            setCircleDimmedLayer(true) // For circle crop preview
        }
        
        val uCropIntent = UCrop.of(uri, destinationUri)
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(1000, 1000)
            .withOptions(options)
            .getIntent(this)
            
        cropImage.launch(uCropIntent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        dbHelper = UserDatabaseHelper(this)

        ivProfile = findViewById(R.id.ivProfile)
        etName = findViewById(R.id.etProfileName)

        rowRollNo = findViewById(R.id.rowRollNo)
        rowProgram = findViewById(R.id.rowProgram)
        rowDept = findViewById(R.id.rowDept)
        rowValid = findViewById(R.id.rowValid)

        tvBarcodeText = findViewById(R.id.tvBarcodeText)
        ivBarcode = findViewById(R.id.ivBarcode)

        setupRow(rowRollNo, getString(R.string.roll_no_label), "Not Assigned", android.R.drawable.ic_menu_myplaces)
        setupRow(rowProgram, getString(R.string.program_label), "BS COMPUTER SCIENCE", android.R.drawable.ic_menu_agenda)
        setupRow(rowDept, getString(R.string.dept_label), "COMPUTER SCIENCE", android.R.drawable.ic_menu_view)
        setupRow(rowValid, getString(R.string.valid_thru_label), "JUNE 2029", android.R.drawable.ic_menu_day)

        val btnUpdate = findViewById<MaterialButton>(R.id.btnUpdateProfile)
        val btnChangePic = findViewById<FloatingActionButton>(R.id.btnChangePic)
        val btnViewIdCard = findViewById<View>(R.id.btnViewIdCard)
        
        btnViewIdCard.setOnClickListener {
            startActivity(Intent(this, IdCardActivity::class.java))
        }

        // Find the back button if it exists or use a default
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val currentUserName = sharedPref.getString("userName", "") ?: ""

        loadUserData(currentUserName)

        findViewById<View>(R.id.btnBack)?.setOnClickListener { finish() }

        btnChangePic.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            pickImage.launch(intent)
        }

        btnUpdate.setOnClickListener {
            val newName = etName.text.toString().trim()
            if (newName.isEmpty()) {
                Toast.makeText(this, "Name cannot be empty!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imageUriString = selectedImageUri?.toString()
            val success = dbHelper.updateProfile(currentUserName, newName, imageUriString)

            if (success) {
                sharedPref.edit().putString("userName", newName).apply()
                Toast.makeText(this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRow(row: View, label: String, value: String, iconRes: Int) {
        row.findViewById<TextView>(R.id.tvDetailLabel).text = label
        row.findViewById<TextView>(R.id.tvDetailValue).text = value
        row.findViewById<ImageView>(R.id.ivDetailIcon).setImageResource(iconRes)
    }

    private fun loadUserData(name: String) {
        val profile = dbHelper.getUserDetails(name)
        profile?.let {
            etName.setText(it.name)
            findViewById<TextView>(R.id.tvProfileNameDisplay).text = it.name
            findViewById<TextView>(R.id.tvDisplayRole).text = it.role
            
            setupRow(rowProgram, getString(R.string.program_label), it.role, android.R.drawable.ic_menu_agenda)
            setupRow(rowDept, getString(R.string.dept_label), it.department ?: "N/A", android.R.drawable.ic_menu_view)
            setupRow(rowRollNo, getString(R.string.roll_no_label), it.rollNo ?: "N/A", android.R.drawable.ic_menu_myplaces)
            
            if (!it.profilePic.isNullOrEmpty()) {
                selectedImageUri = Uri.parse(it.profilePic)
                ivProfile.setImageURI(selectedImageUri)
            }
        }
    }
}