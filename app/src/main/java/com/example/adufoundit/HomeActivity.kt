package com.example.adufoundit

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HomeActivity : AppCompatActivity() {

    private lateinit var postAdapter: PostAdapter
    private val allPosts = mutableListOf<Post>()
    private var selectedDate: String? = null

    // Request code for notification permission
    private val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001

    // Activity result launcher for PostItemActivity
    private val postItemLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val newPost = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra("new_post", Post::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra("new_post")
            }
            newPost?.let {
                // The adapter is responsible for adding the post and notifying the RecyclerView
                postAdapter.addPost(it)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Request notification permission for Android 13+
        requestNotificationPermission()

        setupRecyclerView()
        setupSearchAndFilter()
        setupFab()
        setupSampleData()
    }

    /**
     * Request notification permission for Android 13+ (API 33+)
     */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    /**
     * Handle permission request result
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            NOTIFICATION_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted - notifications will work
                } else {
                    // Permission denied - inform user that they won't receive notifications
                    // You can show a dialog or toast here if needed
                }
            }
        }
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.rvPosts)
        postAdapter = PostAdapter(allPosts)
        recyclerView.adapter = postAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupSearchAndFilter() {
        val searchEditText = findViewById<EditText>(R.id.etSearch)
        val searchButton = findViewById<ImageButton>(R.id.btnSearch)
        val filterButton = findViewById<ImageButton>(R.id.btnFilter)
        val settingsButton = findViewById<ImageButton>(R.id.btnSettings)
        val filterLayout = findViewById<LinearLayout>(R.id.filterLayout)
        val categorySpinner = findViewById<Spinner>(R.id.spinnerCategoryFilter)
        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        val clearDateButton = findViewById<Button>(R.id.btnClearDate)
        val applyFilterButton = findViewById<Button>(R.id.btnApplyFilter)
        val noResultsTextView = findViewById<TextView>(R.id.tvNoResults)

        val categories = arrayOf("All") + resources.getStringArray(R.array.categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categorySpinner.adapter = adapter

        searchButton.setOnClickListener {
            val query = searchEditText.text.toString()
            performSearch(query, noResultsTextView)
        }

        filterButton.setOnClickListener {
            filterLayout.visibility = if (filterLayout.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        settingsButton.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = "$dayOfMonth/${month + 1}/$year"
        }

        clearDateButton.setOnClickListener {
            selectedDate = null
        }

        applyFilterButton.setOnClickListener {
            val selectedCategory = categorySpinner.selectedItem.toString()
            applyFilters(selectedCategory, selectedDate, noResultsTextView)
            filterLayout.visibility = View.GONE
        }
    }

    private fun setupFab() {
        val fab = findViewById<FloatingActionButton>(R.id.fabPostItem)
        fab.setOnClickListener {
            val intent = Intent(this, PostItemActivity::class.java)
            postItemLauncher.launch(intent)
        }
    }

    private fun setupSampleData() {
        allPosts.add(
            Post(
                itemName = "Blue Backpack",
                category = "Bags",
                itemDescription = "Found near the library",
                location = "Main Library",
                date = "1/12/2024",
                status = "Found",
                contactNumber = "09123456789",
                dropOffPoint = "Security Office"
            )
        )
        allPosts.add(
            Post(
                itemName = "Samsung Phone",
                category = "Electronics",
                itemDescription = "Lost my phone in the cafeteria",
                location = "Cafeteria",
                date = "30/11/2024",
                status = "Lost",
                contactNumber = "09187654321",
                dropOffPoint = null
            )
        )
        postAdapter.updatePosts(allPosts)
    }

    private fun performSearch(query: String, noResultsTextView: TextView) {
        val filteredPosts = if (query.isEmpty()) {
            allPosts
        } else {
            allPosts.filter {
                it.itemName.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
                        it.itemDescription.contains(query, ignoreCase = true) ||
                        it.location.contains(query, ignoreCase = true)
            }
        }
        postAdapter.updatePosts(filteredPosts)
        noResultsTextView.visibility = if (filteredPosts.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun applyFilters(category: String, date: String?, noResultsTextView: TextView) {
        var filteredPosts = allPosts.toList()

        if (category != "All") {
            filteredPosts = filteredPosts.filter { it.category == category }
        }

        if (date != null) {
            filteredPosts = filteredPosts.filter { it.date == date }
        }

        postAdapter.updatePosts(filteredPosts)
        noResultsTextView.visibility = if (filteredPosts.isEmpty()) View.VISIBLE else View.GONE
    }
}