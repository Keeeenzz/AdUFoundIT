package com.example.adufoundit

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnApplyFilter = findViewById<Button>(R.id.btnApplyFilter)
        val spinnerSort = findViewById<Spinner>(R.id.spinnerSort)
        val rvPosts = findViewById<RecyclerView>(R.id.rvPosts)

        // Setup Sort Spinner
        val sortOptions = resources.getStringArray(R.array.sort_options)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sortOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSort.adapter = adapter

        // Setup RecyclerView
        rvPosts.layoutManager = LinearLayoutManager(this)
        // TODO: Set RecyclerView adapter with data from API

        // Category Filter Buttons
        val btnAll = findViewById<Button>(R.id.btnAll)
        val btnGadgets = findViewById<Button>(R.id.btnGadgets)
        val btnSchoolSupplies = findViewById<Button>(R.id.btnSchoolSupplies)
        val btnBags = findViewById<Button>(R.id.btnBags)
        val btnAccessories = findViewById<Button>(R.id.btnAccessories)
        val btnClothing = findViewById<Button>(R.id.btnClothing)
        val btnIDs = findViewById<Button>(R.id.btnIDs)

        val categoryButtons = listOf(
            btnAll, btnGadgets, btnSchoolSupplies,
            btnBags, btnAccessories, btnClothing, btnIDs
        )

        categoryButtons.forEach { button ->
            button.setOnClickListener {
                val category = button.text.toString()
                Toast.makeText(this, "Filter by: $category", Toast.LENGTH_SHORT).show()
                // TODO: Filter posts by category
            }
        }

        btnApplyFilter.setOnClickListener {
            Toast.makeText(this, "Applying filters", Toast.LENGTH_SHORT).show()
            // TODO: Apply filters and fetch data
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
