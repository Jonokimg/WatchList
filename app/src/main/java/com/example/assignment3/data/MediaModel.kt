package com.example.assignment3.data

import com.google.firebase.firestore.DocumentId

data class MediaModel(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val director: String = "",
    val year: String = "",
    val genre: String = "",
    val status: String = "Plan to Watch",   // "Plan to Watch" | "In Progress" | "Completed"
    val rating: Float = 0f,
    val posterUrl: String = "",
    val notes: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

