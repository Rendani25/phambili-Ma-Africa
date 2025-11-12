package com.example.phambili_ma_africa

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.google.android.material.button.MaterialButton

class EditProfileActivity : BaseActivity() {
    private val PICK_IMAGE_REQUEST = 1

    private lateinit var editPhoto: ImageView
    private lateinit var profilePhoto: ImageView
    private lateinit var saveBtn: MaterialButton
    private lateinit var cancelBtn: MaterialButton
    private lateinit var editName: EditText
    private lateinit var editEmail: EditText
    private lateinit var editPhone: EditText
    private lateinit var editAddress: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentLayout(R.layout.edit_profile)

        initializeViews()
        loadCurrentProfileData()
        setupClickListeners()
    }

    private fun initializeViews() {
        editPhoto = findViewById(R.id.edit_photo)
        profilePhoto = findViewById(R.id.profile_photo)
        saveBtn = findViewById(R.id.save_btn)
        cancelBtn = findViewById(R.id.cancel_btn)
        editName = findViewById(R.id.edit_name)
        editEmail = findViewById(R.id.edit_email)
        editPhone = findViewById(R.id.edit_phone)
        editAddress = findViewById(R.id.edit_address)

        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow.setOnClickListener {
            finish()
        }
    }

    private fun loadCurrentProfileData() {
        editName.setText(prefs.getString("username", ""))
        editEmail.setText(prefs.getString("email", ""))
        editPhone.setText(prefs.getString("phone", ""))
        editAddress.setText(prefs.getString("address", ""))
    }

    private fun setupClickListeners() {
        editPhoto.setOnClickListener {
            openImagePicker()
        }

        saveBtn.setOnClickListener {
            saveProfileChanges()
        }

        cancelBtn.setOnClickListener {
            finish()
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        try {
            startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST)
        } catch (e: Exception) {
            Toast.makeText(this, "No file picker available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfileChanges() {
        val username = editName.text.toString().trim()
        val email = editEmail.text.toString().trim()
        val phone = editPhone.text.toString().trim()
        val address = editAddress.text.toString().trim()

        if (!validateInputs(username, email, phone, address)) {
            return
        }

        prefs.edit().apply {
            putString("username", username)
            putString("email", email)
            putString("phone", phone)
            putString("address", address)
            apply()
        }

        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
        setResult(Activity.RESULT_OK)
        finish()
    }

    private fun validateInputs(username: String, email: String, phone: String, address: String): Boolean {
        if (username.isEmpty()) {
            editName.error = "Name cannot be empty"
            editName.requestFocus()
            return false
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.error = "Enter a valid email address"
            editEmail.requestFocus()
            return false
        }
        if (phone.isEmpty()) {
            editPhone.error = "Phone number cannot be empty"
            editPhone.requestFocus()
            return false
        }
        if (address.isEmpty()) {
            editAddress.error = "Address cannot be empty"
            editAddress.requestFocus()
            return false
        }
        return true
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                handleSelectedImage(uri)
            }
        }
    }

    private fun handleSelectedImage(uri: Uri) {
        try {
            profilePhoto.setImageURI(uri)
            prefs.edit().putString("profile_image_uri", uri.toString()).apply()
            Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
        }
    }
}