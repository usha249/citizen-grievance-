package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val citizenId: Int,
    val citizenName: String,
    val title: String,
    val category: String, // "Road", "Water Supply", "Drainage", "Streetlight", "Garbage", "Other"
    val description: String,
    val photoUri: String?, // Resource name e.g. "img_damaged_road" or system path
    val latitude: Double,
    val longitude: Double,
    val locationAddress: String,
    val assignedWard: String = "Ward 4",
    val assignedOfficerId: Int?,
    val assignedOfficerName: String?,
    val status: String, // "Pending", "In Progress", "Resolved"
    val statusNote: String?, // Officer remarks/resolution summary
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val citizenRating: Int? = null, // Feedback rating: 1-5 stars
    val citizenFeedback: String? = null // Short review comment from citizen
)
