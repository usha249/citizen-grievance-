package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    val role: String, // "Citizen" or "Officer"
    val assignedWard: String, // e.g. "Ward 1", "Ward 2", "Ward 3", "Ward 4", "Ward 5", or "All Wards"
    val assignedCategory: String // for officers: "Road", "Water Supply", "Drainage", "Streetlight", "Garbage", or "All"
)
