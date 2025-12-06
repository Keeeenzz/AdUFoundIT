package com.example.adufoundit

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnEditPicture = findViewById<Button>(R.id.btnEditPicture)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val btnProfileTab = findViewById<Button>(R.id.btnProfileTab)
        val btnSecurityTab = findViewById<Button>(R.id.btnSecurityTab)

        val layoutProfileForm = findViewById<LinearLayout>(R.id.layoutProfileForm)
        val layoutSecurityForm = findViewById<LinearLayout>(R.id.layoutSecurityForm)

        val etName = findViewById<EditText>(R.id.etName)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etContact = findViewById<EditText>(R.id.etContact)
        val btnSaveProfile = findViewById<Button>(R.id.btnSaveProfile)

        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnSavePassword = findViewById<Button>(R.id.btnSavePassword)

        // Tab Navigation
        btnProfileTab.setOnClickListener {
            layoutProfileForm.visibility = View.VISIBLE
            layoutSecurityForm.visibility = View.GONE
            btnProfileTab.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_blue))
            btnSecurityTab.setBackgroundColor(ContextCompat.getColor(this, R.color.light_blue))
        }

        btnSecurityTab.setOnClickListener {
            layoutProfileForm.visibility = View.GONE
            layoutSecurityForm.visibility = View.VISIBLE
            btnSecurityTab.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_blue))
            btnProfileTab.setBackgroundColor(ContextCompat.getColor(this, R.color.light_blue))
        }

        // Edit Picture
        btnEditPicture.setOnClickListener {
            Toast.makeText(this, "Image picker will be implemented", Toast.LENGTH_SHORT).show()
        }

        // Save Profile
        btnSaveProfile.setOnClickListener {
            val name = etName.text.toString()
            val username = etUsername.text.toString()
            val email = etEmail.text.toString()
            val contact = etContact.text.toString()

            if (name.isNotEmpty() && username.isNotEmpty() && email.isNotEmpty()) {
                // TODO: API call to update profile
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        // Save Password
        btnSavePassword.setOnClickListener {
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (password.isNotEmpty() && password == confirmPassword) {
                // TODO: API call to update password
                Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show()
                etPassword.text.clear()
                etConfirmPassword.text.clear()
            } else if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter a password", Toast.LENGTH_SHORT).show()
            }
        }

        // Logout
        btnLogout.setOnClickListener {
            // TODO: Clear session/tokens
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}