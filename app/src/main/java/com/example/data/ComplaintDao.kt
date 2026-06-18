package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun getAllComplaintsFlow(): Flow<List<Complaint>>

    @Query("SELECT * FROM complaints WHERE citizenId = :citizenId ORDER BY createdAt DESC")
    fun getComplaintsByCitizenFlow(citizenId: Int): Flow<List<Complaint>>

    @Query("SELECT * FROM complaints WHERE id = :id LIMIT 1")
    suspend fun getComplaintById(id: Int): Complaint?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: Complaint): Long

    @Update
    suspend fun updateComplaint(complaint: Complaint)

    @Query("DELETE FROM complaints")
    suspend fun deleteAllComplaints()
}
