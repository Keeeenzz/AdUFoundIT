package com.example.adufoundit

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.adufoundit.databinding.ActivityPostItemBinding
import java.util.Calendar

class PostItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostItemBinding
    private var isEditMode = false
    private var postToEdit: Post? = null
    private val currentUserId = "user_123" // Simulated current user ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check if we're in edit mode
        isEditMode = intent.getBooleanExtra("edit_mode", false)
        if (isEditMode) {
            postToEdit = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("post_to_edit", Post::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra("post_to_edit")
            }
        }

        setupSpinners()
        setupDatePicker()
        setupStatusRadioGroup()
        setupButtons()

        // If edit mode, pre-fill the form
        if (isEditMode) {
            prefillForm()
            // Change title to indicate edit mode
            binding.tvTitle.text = "Edit Post"
        }
    }

    private fun setupSpinners() {
        val categories = resources.getStringArray(R.array.categories)
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        binding.spinnerCategory.adapter = categoryAdapter

        val dropOffPoints = resources.getStringArray(R.array.drop_off_points)
        val dropOffAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, dropOffPoints)
        binding.spinnerDropOff.adapter = dropOffAdapter
    }

    private fun setupDatePicker() {
        binding.etDateFound.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    binding.etDateFound.setText("$selectedDay/${selectedMonth + 1}/$selectedYear")
                }, year, month, day)
            datePickerDialog.show()
        }
    }

    private fun setupStatusRadioGroup() {
        binding.rgItemStatus.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbFound) {
                binding.layoutDropOff.visibility = View.VISIBLE
            } else {
                binding.layoutDropOff.visibility = View.GONE
            }
        }
    }

    private fun setupButtons() {
        // Change button text based on mode
        if (isEditMode) {
            binding.btnSubmitPost.text = "Update Post"
        }

        binding.btnSubmitPost.setOnClickListener {
            submitPost()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun prefillForm() {
        postToEdit?.let { post ->
            binding.etItemName.setText(post.itemName)
            binding.etItemDescription.setText(post.itemDescription)
            binding.etItemLocation.setText(post.location)
            binding.etDateFound.setText(post.date)
            binding.etContactNumber.setText(post.contactNumber)

            // Set category spinner
            val categories = resources.getStringArray(R.array.categories)
            val categoryPosition = categories.indexOf(post.category)
            if (categoryPosition >= 0) {
                binding.spinnerCategory.setSelection(categoryPosition)
            }

            // Set status radio button
            if (post.status == "Found") {
                binding.rbFound.isChecked = true

                // Set drop-off point if available
                post.dropOffPoint?.let { dropOff ->
                    val dropOffPoints = resources.getStringArray(R.array.drop_off_points)
                    val dropOffPosition = dropOffPoints.indexOf(dropOff)
                    if (dropOffPosition >= 0) {
                        binding.spinnerDropOff.setSelection(dropOffPosition)
                    }
                }
            } else {
                binding.rbLost.isChecked = true
            }
        }
    }

    private fun submitPost() {
        val itemName = binding.etItemName.text.toString()
        val category = binding.spinnerCategory.selectedItem.toString()
        val itemDescription = binding.etItemDescription.text.toString()
        val itemLocation = binding.etItemLocation.text.toString()
        val itemDate = binding.etDateFound.text.toString()
        val selectedStatusId = binding.rgItemStatus.checkedRadioButtonId
        val selectedStatus = if (selectedStatusId == R.id.rbFound) "Found" else "Lost"
        val contactNumber = binding.etContactNumber.text.toString()
        val dropOffPoint = if (selectedStatus == "Found")
            binding.spinnerDropOff.selectedItem.toString()
        else null

        val resultIntent = Intent()

        if (isEditMode && postToEdit != null) {
            // Update existing post
            val updatedPost = postToEdit!!.copy(
                itemName = itemName,
                category = category,
                itemDescription = itemDescription,
                location = itemLocation,
                date = itemDate,
                status = selectedStatus,
                contactNumber = contactNumber,
                dropOffPoint = dropOffPoint
            )
            resultIntent.putExtra("updated_post", updatedPost)

        } else {
            // Create new post
            val newPost = Post(
                userId = currentUserId,
                itemName = itemName,
                category = category,
                itemDescription = itemDescription,
                location = itemLocation,
                date = itemDate,
                status = selectedStatus,
                contactNumber = contactNumber,
                dropOffPoint = dropOffPoint
            )
            resultIntent.putExtra("new_post", newPost)
        }

        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}
