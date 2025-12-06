package com.example.adufoundit

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class PostAdapter(private var posts: MutableList<Post>) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.bind(post)
    }

    override fun getItemCount() = posts.size

    fun addPost(post: Post) {
        posts.add(0, post)
        notifyItemInserted(0)
    }

    fun updatePosts(newPosts: List<Post>) {
        posts.clear()
        posts.addAll(newPosts)
        notifyDataSetChanged()
    }

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val userNameTextView: TextView = itemView.findViewById(R.id.tvUserName)
        private val itemNameTextView: TextView = itemView.findViewById(R.id.tvItemName)
        private val categoryTextView: TextView = itemView.findViewById(R.id.tvCategory)
        private val locationTextView: TextView = itemView.findViewById(R.id.tvLocation)
        private val postContentTextView: TextView = itemView.findViewById(R.id.tvPostContent)
        private val actionButton: Button = itemView.findViewById(R.id.btnAction)

        fun bind(post: Post) {
            userNameTextView.text = "Anonymous" // Replace with actual user name
            itemNameTextView.text = post.itemName
            categoryTextView.text = post.category
            locationTextView.text = post.location
            postContentTextView.text = post.itemDescription

            if (post.status == "Found") {
                actionButton.text = itemView.context.getString(R.string.claim_it)
                actionButton.setOnClickListener {
                    showClaimItDialog(post)
                }
            } else {
                actionButton.text = itemView.context.getString(R.string.found_it)
                actionButton.setOnClickListener {
                    showFoundItDialog(post)
                }
            }
        }

        private fun showClaimItDialog(post: Post) {
            val message = "${itemView.context.getString(R.string.claim_instructions)}\n\n${post.dropOffPoint}\n\n${itemView.context.getString(R.string.contact_for_details)}\n${post.contactNumber}"
            AlertDialog.Builder(itemView.context)
                .setTitle(R.string.claim_it)
                .setMessage(message)
                .setPositiveButton("OK") { _, _ ->
                    // Trigger notification to the original poster
                    val notificationHelper = NotificationHelper(itemView.context)
                    notificationHelper.sendClaimNotification(post)

                    Toast.makeText(
                        itemView.context,
                        "The owner has been notified of your claim request",
                        Toast.LENGTH_LONG
                    ).show()

                    // TODO: When backend is ready, send this data to server:
                    // - Post ID
                    // - Claimer user ID
                    // - Timestamp
                    // The backend will then send push notification to the original poster
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        private fun showFoundItDialog(post: Post) {
            val dialogView = LayoutInflater.from(itemView.context).inflate(R.layout.dialog_found_item, null)
            val contactNumberEditText = dialogView.findViewById<EditText>(R.id.etContactNumber)
            val dropOffSpinner = dialogView.findViewById<Spinner>(R.id.spinnerDropOff)

            val adapter = ArrayAdapter.createFromResource(
                itemView.context,
                R.array.drop_off_points,
                android.R.layout.simple_spinner_item
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            dropOffSpinner.adapter = adapter

            AlertDialog.Builder(itemView.context)
                .setTitle(R.string.found_it)
                .setView(dialogView)
                .setPositiveButton(R.string.submit) { _, _ ->
                    val contactNumber = contactNumberEditText.text.toString()
                    val dropOffPoint = dropOffSpinner.selectedItem.toString()

                    if (contactNumber.isNotEmpty()) {
                        // Trigger notification to the original poster
                        val notificationHelper = NotificationHelper(itemView.context)
                        notificationHelper.sendFoundItemNotification(post, contactNumber, dropOffPoint)

                        Toast.makeText(
                            itemView.context,
                            "The owner has been notified that you found their item!",
                            Toast.LENGTH_LONG
                        ).show()

                        // TODO: When backend is ready, send this data to server:
                        // - Post ID
                        // - Finder user ID
                        // - Contact number
                        // - Drop-off point
                        // - Timestamp
                        // The backend will then send push notification to the original poster
                    } else {
                        Toast.makeText(
                            itemView.context,
                            "Please provide a contact number",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}