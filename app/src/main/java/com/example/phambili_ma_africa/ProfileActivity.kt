package com.example.phambili_ma_africa

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.button.MaterialButton

class ProfileActivity : BaseActivity() {

    private lateinit var editPhoto: ImageView
    private lateinit var editProfileBtn: MaterialButton
    private lateinit var profileName: TextView
    private lateinit var profileEmail: TextView
    private lateinit var profilePhone: TextView
    private lateinit var profileAddress: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ✅ Fixed
        setContentView(R.layout.profile)

        initializeViews()
        setupClickListeners()
        loadUserProfile()
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun initializeViews() {
        editPhoto = findViewById(R.id.edit_photo)
        editProfileBtn = findViewById(R.id.edit_profile_btn)
        profileName = findViewById(R.id.profile_name)
        profileEmail = findViewById(R.id.profile_email)
        profilePhone = findViewById(R.id.profile_phone)
        profileAddress = findViewById(R.id.profile_address)
    }

    private fun setupClickListeners() {
        val backArrow = findViewById<ImageView>(R.id.back_arrow)
        backArrow.setOnClickListener { finish() }

        editPhoto.setOnClickListener { navigateToEditProfile() }
        editProfileBtn.setOnClickListener { navigateToEditProfile() }
    }

    private fun navigateToEditProfile() {
        startActivity(Intent(this, EditProfileActivity::class.java))
    }

    private fun loadUserProfile() {
        val username = prefs.getString("username", "Fatena Tareq") ?: "Fatena Tareq"
        val email = prefs.getString("email", "faten.tarek.abdallah@gmail.com") ?: "faten.tarek.abdallah@gmail.com"
        val phone = prefs.getString("phone", "0111111111") ?: "0111111111"
        val address = prefs.getString("address", "Cairo, Egypt") ?: "Cairo, Egypt"

        profileName.text = username
        profileEmail.text = email
        profilePhone.text = formatPhoneNumber(phone)
        profileAddress.text = address
    }

    private fun formatPhoneNumber(phone: String): String {
        val digitsOnly = phone.replace("\\D".toRegex(), "")
        return when {
            digitsOnly.length == 10 && digitsOnly.startsWith("0") ->
                "${digitsOnly.substring(0, 3)} ${digitsOnly.substring(3, 6)} ${digitsOnly.substring(6)}"
            digitsOnly.length >= 11 && digitsOnly.startsWith("27") ->
                "+${digitsOnly.substring(0, 2)} ${digitsOnly.substring(2, 4)} ${digitsOnly.substring(4, 7)} ${digitsOnly.substring(7)}"
            else -> phone
        }
    }
}
