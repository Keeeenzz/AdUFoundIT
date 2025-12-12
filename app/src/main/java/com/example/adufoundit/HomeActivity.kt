package com.example.adufoundit

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.adufoundit.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var postAdapter: PostAdapter
    private val postsViewModel: PostsViewModel by viewModels()

    private val currentUserId = "user_123" // Simulated current user ID
    private val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001

    private val postItemLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            if (data != null) {
                if (data.hasExtra("new_post")) {
                    val newPost = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        data.getParcelableExtra("new_post", Post::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        data.getParcelableExtra("new_post")
                    }
                    newPost?.let { postsViewModel.addPost(it) }
                } else if (data.hasExtra("updated_post")) {
                    val updatedPost = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        data.getParcelableExtra("updated_post", Post::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        data.getParcelableExtra("updated_post")
                    }
                    updatedPost?.let { postsViewModel.updatePost(it) }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NotificationHelper.createNotificationChannel(this)
        requestNotificationPermission()
        setupRecyclerView()
        setupObservers()
        setupUI()
    }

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

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
            } else {
                // Permission denied
            }
        }
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(currentUserId, {
            // On Edit
            val intent = Intent(this, PostItemActivity::class.java).apply {
                putExtra("edit_mode", true)
                putExtra("post_to_edit", it)
            }
            postItemLauncher.launch(intent)
        }, {
            // On Delete
            postsViewModel.deletePost(it.postId)
        })
        binding.rvPosts.adapter = postAdapter
        binding.rvPosts.layoutManager = LinearLayoutManager(this)
    }

    private fun setupObservers() {
        postsViewModel.posts.observe(this) { posts ->
            postAdapter.submitList(posts)
            binding.tvNoResults.visibility = if (posts.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun setupUI() {
        val categories = arrayOf("All") + resources.getStringArray(R.array.categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        binding.spinnerCategoryFilter.adapter = adapter

        binding.btnSearch.setOnClickListener {
            val query = binding.etSearch.text.toString()
            performSearch(query)
        }

        binding.btnFilter.setOnClickListener {
            binding.filterLayout.visibility = if (binding.filterLayout.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        var selectedDate: String? = null
        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = "$dayOfMonth/${month + 1}/$year"
        }

        binding.btnClearDate.setOnClickListener {
            selectedDate = null
        }

        binding.btnApplyFilter.setOnClickListener {
            val selectedCategory = binding.spinnerCategoryFilter.selectedItem.toString()
            applyFilters(selectedCategory, selectedDate)
            binding.filterLayout.visibility = View.GONE
        }

        binding.fabPostItem.setOnClickListener {
            val intent = Intent(this, PostItemActivity::class.java)
            postItemLauncher.launch(intent)
        }
    }

    private fun performSearch(query: String) {
        val filteredPosts = if (query.isEmpty()) {
            postsViewModel.getPosts()
        } else {
            postsViewModel.getPosts().filter {
                it.itemName.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
                        it.itemDescription.contains(query, ignoreCase = true) ||
                        it.location.contains(query, ignoreCase = true)
            }
        }
        postAdapter.submitList(filteredPosts)
        binding.tvNoResults.visibility = if (filteredPosts.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun applyFilters(category: String, date: String?) {
        var filteredPosts = postsViewModel.getPosts().toList()

        if (category != "All") {
            filteredPosts = filteredPosts.filter { it.category == category }
        }

        if (date != null) {
            filteredPosts = filteredPosts.filter { it.date == date }
        }

        postAdapter.submitList(filteredPosts)
        binding.tvNoResults.visibility = if (filteredPosts.isEmpty()) View.VISIBLE else View.GONE
    }
}
