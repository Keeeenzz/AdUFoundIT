package com.example.adufoundit

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class PostAdapter(
    private val currentUserId: String,
    private val onEdit: (Post) -> Unit,
    private val onDelete: (Post) -> Unit
) : ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view, currentUserId, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = getItem(position)
        holder.bind(post)
    }

    class PostViewHolder(
        itemView: View,
        private val currentUserId: String,
        private val onEdit: (Post) -> Unit,
        private val onDelete: (Post) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val userNameTextView: TextView = itemView.findViewById(R.id.tvUserName)
        private val itemNameTextView: TextView = itemView.findViewById(R.id.tvItemName)
        private val categoryTextView: TextView = itemView.findViewById(R.id.tvCategory)
        private val locationTextView: TextView = itemView.findViewById(R.id.tvLocation)
        private val postContentTextView: TextView = itemView.findViewById(R.id.tvPostContent)
        private val actionButton: Button = itemView.findViewById(R.id.btnAction)
        private val editDeleteLayout: LinearLayout = itemView.findViewById(R.id.editDeleteLayout)
        private val editButton: Button = itemView.findViewById(R.id.btnEdit)
        private val deleteButton: Button = itemView.findViewById(R.id.btnDelete)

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

            // Show edit/delete options if the post belongs to the current user
            if (post.userId == currentUserId) {
                editDeleteLayout.visibility = View.VISIBLE
                editButton.setOnClickListener { onEdit(post) }
                deleteButton.setOnClickListener { 
                    AlertDialog.Builder(itemView.context)
                        .setTitle("Delete Post")
                        .setMessage("Are you sure you want to delete this post?")
                        .setPositiveButton("Delete") { _, _ ->
                            onDelete(post)
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            } else {
                editDeleteLayout.visibility = View.GONE
            }
        }

        private fun showClaimItDialog(post: Post) {
            val context = itemView.context
            val message = "${context.getString(R.string.claim_instructions)}\n\n${post.dropOffPoint}\n\n${context.getString(R.string.contact_for_details)}\n${post.contactNumber}"
            AlertDialog.Builder(context)
                .setTitle(R.string.claim_it)
                .setMessage(message)
                .setPositiveButton("OK") { _, _ ->
                    // --- NOTIFICATION SIMULATION ---
                    NotificationHelper.showNotification(
                        context,
                        "Original Poster Notified (Simulation)",
                        "A notification has been sent to the owner of the ${post.itemName}."
                    )
                }
                .show()
        }

        private fun showFoundItDialog(post: Post) {
            val context = itemView.context
            val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_found_item, null)
            val contactNumberEditText = dialogView.findViewById<EditText>(R.id.etContactNumber)
            val dropOffSpinner = dialogView.findViewById<Spinner>(R.id.spinnerDropOff)

            val adapter = ArrayAdapter.createFromResource(
                context,
                R.array.drop_off_points,
                android.R.layout.simple_spinner_item
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            dropOffSpinner.adapter = adapter

            AlertDialog.Builder(context)
                .setTitle(R.string.found_it)
                .setView(dialogView)
                .setPositiveButton(R.string.submit) { _, _ ->
                    val contactNumber = contactNumberEditText.text.toString()
                    val dropOffPoint = dropOffSpinner.selectedItem.toString()
                    
                    // --- NOTIFICATION SIMULATION ---
                    NotificationHelper.showNotification(
                        context,
                        "Item Reported as Found (Simulation)",
                        "The owner of the ${post.itemName} has been notified with your details."
                    )
                    Toast.makeText(context, "Thank you! The owner has been notified.", Toast.LENGTH_LONG).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}

class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
    override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem.postId == newItem.postId
    }

    override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem == newItem
    }
}
