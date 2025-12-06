package com.example.adufoundit

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LinkEmailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_link_email)

        val btnLinkEmail = findViewById<Button>(R.id.btnLinkEmail)
        btnLinkEmail.setOnClickListener {
            val studentNumber = findViewById<EditText>(R.id.etStudentNumber).text.toString()
            val schoolEmail = findViewById<EditText>(R.id.etSchoolEmail).text.toString()
            val password = findViewById<EditText>(R.id.etCreatePassword).text.toString()

            if (studentNumber.isNotEmpty() && schoolEmail.isNotEmpty() && password.isNotEmpty()) {
                // TODO: Implement email linking logic
                Toast.makeText(this, "Email linked successfully!", Toast.LENGTH_SHORT).show()
                finish() // Go back to the main activity
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
