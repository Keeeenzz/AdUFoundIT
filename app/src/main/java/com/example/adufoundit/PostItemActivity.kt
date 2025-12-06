package com.example.adufoundit

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class PostItemActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_item)

        val categorySpinner = findViewById<Spinner>(R.id.spinnerCategory)
        val categories = resources.getStringArray(R.array.categories)
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categorySpinner.adapter = categoryAdapter

        val dropOffSpinner = findViewById<Spinner>(R.id.spinnerDropOff)
        val dropOffPoints = resources.getStringArray(R.array.drop_off_points)
        val dropOffAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, dropOffPoints)
        dropOffSpinner.adapter = dropOffAdapter

        val dateFoundEditText = findViewById<EditText>(R.id.etDateFound)
        dateFoundEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    dateFoundEditText.setText("$selectedDay/${selectedMonth + 1}/$selectedYear")
                }, year, month, day)
            datePickerDialog.show()
        }

        val statusRadioGroup = findViewById<RadioGroup>(R.id.rgItemStatus)
        val dropOffLayout = findViewById<LinearLayout>(R.id.layoutDropOff)

        statusRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbFound) {
                dropOffLayout.visibility = View.VISIBLE
            } else {
                dropOffLayout.visibility = View.GONE
            }
        }

        val postButton = findViewById<Button>(R.id.btnSubmitPost)
        postButton.setOnClickListener {
            val itemName = findViewById<EditText>(R.id.etItemName).text.toString()
            val category = categorySpinner.selectedItem.toString()
            val itemDescription = findViewById<EditText>(R.id.etItemDescription).text.toString()
            val itemLocation = findViewById<EditText>(R.id.etItemLocation).text.toString()
            val itemDate = dateFoundEditText.text.toString()
            val selectedStatusId = statusRadioGroup.checkedRadioButtonId
            val selectedStatus = findViewById<RadioButton>(selectedStatusId).text.toString()
            val contactNumber = findViewById<EditText>(R.id.etContactNumber).text.toString()
            val dropOffPoint = if (selectedStatus == "Found") dropOffSpinner.selectedItem.toString() else null

            val newPost = Post(itemName, category, itemDescription, itemLocation, itemDate, selectedStatus, contactNumber, dropOffPoint)

            val resultIntent = Intent()
            resultIntent.putExtra("new_post", newPost)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        val backButton = findViewById<ImageButton>(R.id.btnBack)
        backButton.setOnClickListener {
            finish()
        }
    }
}
