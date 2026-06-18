package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Complaint
import com.example.data.GrievanceRepository
import com.example.data.User
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GrievanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GrievanceRepository
    
    // Auth Sessions State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Database pre-population status
    val isDatabaseReady = MutableStateFlow(false)

    // Flow of all complaints in the database
    val allComplaints: StateFlow<List<Complaint>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GrievanceRepository(database)
        
        // Load all complaints
        allComplaints = repository.allComplaints
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Initialize and seed DB with official officers & complaints
        viewModelScope.launch {
            repository.checkAndPrepopulate()
            isDatabaseReady.value = true
            
            // Auto login the dummy citizen to make preview and testing instantly accessible!
            val dummyCitizen = repository.getUserByEmail("citizen@gmail.com")
            if (dummyCitizen != null && _currentUser.value == null) {
                _currentUser.value = dummyCitizen
            }
        }
    }

    // Filtered Complaints for Citizen (submitted by current user)
    val citizenComplaints: StateFlow<List<Complaint>> = combine(allComplaints, _currentUser) { complaints, user ->
        if (user == null || user.role != "Citizen") emptyList()
        else complaints.filter { it.citizenId == user.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Complaints for Officer (belonging to their Area/Ward AND Specialty Department)
    val officerComplaints: StateFlow<List<Complaint>> = combine(allComplaints, _currentUser) { complaints, user ->
        if (user == null || user.role != "Officer") emptyList()
        else {
            complaints.filter { complaint ->
                val matchesWard = user.assignedWard == "All Wards" || complaint.locationAddress.contains(user.assignedWard, ignoreCase = true)
                val matchesCategory = user.assignedCategory == "All" || complaint.category.equals(user.assignedCategory, ignoreCase = true)
                matchesWard && matchesCategory
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Login logic
    fun login(email: String, password: String, onSuccess: (User) -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user == null) {
                onFailure("Incorrect email or password.")
            } else if (user.password != password) {
                onFailure("Incorrect email or password.")
            } else {
                _currentUser.value = user
                onSuccess(user)
            }
        }
    }

    // Fast switch user for development/demo ease
    fun switchUser(email: String) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user != null) {
                _currentUser.value = user
            }
        }
    }

    // Registration logic
    fun register(
        name: String,
        email: String,
        password: String,
        phone: String,
        role: String,
        ward: String,
        category: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                onFailure("An account with this email already exists.")
                return@launch
            }

            if (name.isBlank() || email.isBlank() || password.isBlank() || phone.isBlank()) {
                onFailure("Please fill in all layout details.")
                return@launch
            }

            val newUser = User(
                name = name,
                email = email,
                password = password,
                phone = phone,
                role = role,
                assignedWard = if (role == "Citizen") ward else ward,
                assignedCategory = if (role == "Officer") category else ""
            )

            val newId = repository.registerUser(newUser)
            if (newId > 0) {
                val fullUser = newUser.copy(id = newId.toInt())
                _currentUser.value = fullUser
                onSuccess()
            } else {
                onFailure("Registration failed due to local database error.")
            }
        }
    }

    // Submission logic
    fun submitComplaint(
        title: String,
        category: String,
        description: String,
        photoUri: String?,
        latitude: Double,
        longitude: Double,
        address: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val user = _currentUser.value
        if (user == null) {
            onFailure("User session missing. Please re-authenticate.")
            return
        }

        if (title.isBlank() || description.isBlank() || category.isBlank() || address.isBlank()) {
            onFailure("All fields are mandatory. Please fill in details.")
            return
        }

        viewModelScope.launch {
            val complaint = Complaint(
                citizenId = user.id,
                citizenName = user.name,
                title = title,
                category = category,
                description = description,
                photoUri = photoUri,
                latitude = latitude,
                longitude = longitude,
                locationAddress = address,
                assignedWard = user.assignedWard,
                assignedOfficerId = null, // Will be auto-loaded in repository.insertComplaint
                assignedOfficerName = null,
                status = "Pending",
                statusNote = null
            )
            val resultId = repository.insertComplaint(complaint)
            if (resultId > 0) {
                onSuccess()
            } else {
                onFailure("Failed to record grievance. Please retry.")
            }
        }
    }

    // Resolution update logic (Officers)
    fun updateComplaintStatus(
        complaintId: Int,
        newStatus: String,
        responseNote: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val officer = _currentUser.value
        if (officer == null || officer.role != "Officer") {
            onFailure("Unauthorized operation.")
            return
        }

        if (responseNote.isBlank()) {
            onFailure("Please provide a status note explaining the resolution update.")
            return
        }

        viewModelScope.launch {
            val existing = repository.getComplaintById(complaintId)
            if (existing != null) {
                val updated = existing.copy(
                    status = newStatus,
                    statusNote = responseNote,
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateComplaint(updated)
                onSuccess()
            } else {
                onFailure("Complaint record not found.")
            }
        }
    }

    // Feedback logic (Citizens)
    fun submitCitizenFeedback(
        complaintId: Int,
        rating: Int,
        feedbackComment: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val citizen = _currentUser.value
        if (citizen == null || citizen.role != "Citizen") {
            onFailure("Unauthorized access.")
            return
        }

        viewModelScope.launch {
            val existing = repository.getComplaintById(complaintId)
            if (existing != null) {
                val updated = existing.copy(
                    citizenRating = rating,
                    citizenFeedback = feedbackComment.takeIf { it.isNotBlank() },
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateComplaint(updated)
                onSuccess()
            } else {
                onFailure("Grievance reference missing.")
            }
        }
    }

    // Logout
    fun logout() {
        _currentUser.value = null
    }
}
