package com.example.adufoundit

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID

@Parcelize
data class Post(
    val postId: String = UUID.randomUUID().toString(), // Unique ID for each post
    val userId: String, // ID of the user who created the post
    val itemName: String,
    val category: String,
    val itemDescription: String,
    val location: String,
    val date: String,
    val status: String,
    val contactNumber: String?,
    val dropOffPoint: String?
) : Parcelable
