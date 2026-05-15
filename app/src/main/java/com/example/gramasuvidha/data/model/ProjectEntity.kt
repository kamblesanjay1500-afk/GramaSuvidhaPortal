package com.example.gramasuvidha.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val nameKn: String,
    val location: String,
    val locationKn: String,
    val budget: String,
    val status: String,
    val description: String,
    val descriptionKn: String,
    val expectedCompletionDate: String,
    val progressPercentage: Int,
    val latitude: Double,
    val longitude: Double
)
