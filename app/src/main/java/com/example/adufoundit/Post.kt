package com.example.adufoundit

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    val itemName: String,
    val category: String,
    val itemDescription: String,
    val location: String,
    val date: String,
    val status: String,
    val contactNumber: String?,
    val dropOffPoint: String?
) : Parcelable
