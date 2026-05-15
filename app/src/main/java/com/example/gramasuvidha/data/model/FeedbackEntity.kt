package com.example.gramasuvidha.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback")
data class FeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val userId: String?,
    val rating: Int,
    val issue: String,
    val imagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val syncPending: Boolean = true
)
