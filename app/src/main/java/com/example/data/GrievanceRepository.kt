package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GrievanceRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val complaintDao = db.complaintDao()

    val allComplaints: Flow<List<Complaint>> = complaintDao.getAllComplaintsFlow()
    val allOfficers: Flow<List<User>> = userDao.getAllOfficersFlow()

    fun getComplaintsByCitizen(citizenId: Int): Flow<List<Complaint>> = 
        complaintDao.getComplaintsByCitizenFlow(citizenId)

    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)

    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)

    suspend fun getComplaintById(id: Int): Complaint? = complaintDao.getComplaintById(id)

    suspend fun registerUser(user: User): Long = userDao.insertUser(user)

    suspend fun insertComplaint(complaint: Complaint): Long {
        // Automatically route to an appropriate officer based on Category & Ward
        val routed = routeComplaint(complaint)
        return complaintDao.insertComplaint(routed)
    }

    suspend fun updateComplaint(complaint: Complaint) {
        complaintDao.updateComplaint(complaint)
    }

    private suspend fun routeComplaint(complaint: Complaint): Complaint {
        val officers = userDao.getAllOfficers()
        // Try to match the exact Category and Ward
        var matched = officers.find { 
            it.assignedCategory.equals(complaint.category, ignoreCase = true) && 
            it.assignedWard.equals(complaint.assignedWard, ignoreCase = true)
        }
        // If not found, match category in "All Wards" 
        if (matched == null) {
            matched = officers.find { 
                it.assignedCategory.equals(complaint.category, ignoreCase = true) && 
                it.assignedWard.equals("All Wards", ignoreCase = true)
            }
        }
        // If still not found, match "All" category / "All Wards"
        if (matched == null) {
            matched = officers.find { 
                it.assignedCategory.equals("All", ignoreCase = true)
            }
        }

        return if (matched != null) {
            complaint.copy(
                assignedOfficerId = matched.id,
                assignedOfficerName = matched.name
            )
        } else {
            complaint
        }
    }

    // Call this on app startup from the viewmodel to prepopulate if database is empty
    suspend fun checkAndPrepopulate() {
        val allUsers = userDao.getAllOfficers() // will be empty if db is new
        if (allUsers.isEmpty() && userDao.getUserByEmail("citizen@gmail.com") == null) {
            // 1. Insert default Citizen
            val citizenId = userDao.insertUser(User(
                name = "Rahul Kumar",
                email = "citizen@gmail.com",
                password = "citizen123",
                phone = "9876543210",
                role = "Citizen",
                assignedWard = "Ward 4",
                assignedCategory = ""
            )).toInt()

            // 2. Insert default Officers
            val adminId = userDao.insertUser(User(
                name = "Chief Comm. Municipal Officer (Admin)",
                email = "admin@civic.gov",
                password = "admin123",
                phone = "9000011111",
                role = "Officer",
                assignedWard = "All Wards",
                assignedCategory = "All"
            )).toInt()

            val roadId = userDao.insertUser(User(
                name = "Engr. M. K. Sharma (Road Dept)",
                email = "road_officer@civic.gov",
                password = "road123",
                phone = "9222233333",
                role = "Officer",
                assignedWard = "Ward 4",
                assignedCategory = "Road"
            )).toInt()

            val lightId = userDao.insertUser(User(
                name = "Insp. L. Prasad (Streetlights)",
                email = "light_officer@civic.gov",
                password = "light123",
                phone = "9444455555",
                role = "Officer",
                assignedWard = "Ward 4",
                assignedCategory = "Streetlight"
            )).toInt()

            val drainId = userDao.insertUser(User(
                name = "Insp. C. R. Rao (Drainage Dept)",
                email = "drain_officer@civic.gov",
                password = "drain123",
                phone = "9666677777",
                role = "Officer",
                assignedWard = "Ward 1",
                assignedCategory = "Drainage"
            )).toInt()

            val wasteId = userDao.insertUser(User(
                name = "Insp. S. Patil (Sanitation)",
                email = "waste_officer@civic.gov",
                password = "waste123",
                phone = "9888899999",
                role = "Officer",
                assignedWard = "Ward 4",
                assignedCategory = "Garbage"
            )).toInt()

            // 3. Prepopulate Complaints
            val now = System.currentTimeMillis()
            
            // Complaint A: Road Pothole (In Progress)
            complaintDao.insertComplaint(Complaint(
                citizenId = citizenId,
                citizenName = "Rahul Kumar",
                title = "Deep Crater on High Street Lane 3",
                category = "Road",
                description = "There is a massive pothole in front of public school. It's causing severe traffic blockages and bike accidents, especially during nights.",
                photoUri = "img_damaged_road",
                latitude = 17.4124,
                longitude = 78.4725,
                locationAddress = "High Street Cross, Ward 4",
                assignedOfficerId = roadId,
                assignedOfficerName = "Engr. M. K. Sharma (Road Dept)",
                status = "In Progress",
                statusNote = "Inspected by engineering team. Asphalt mixing order and contractors are scheduled to reconstruct the patch on Friday morning.",
                createdAt = now - (3 * 24 * 3600 * 1000L), // 3 days ago
                updatedAt = now - (1 * 24 * 3600 * 1000L)
            ))

            // Complaint B: Clogged Drain in Ward 1 (Resolved)
            // Reported by someone else
            complaintDao.insertComplaint(Complaint(
                citizenId = citizenId,
                citizenName = "Rahul Kumar",
                title = "Sewer Gutter Clogged with Leaves",
                category = "Drainage",
                description = "Rainwater is pooling in the street because the concrete gutter is entirely blocked by garbage bags and dry leaves.",
                photoUri = "img_clogged_drain",
                latitude = 17.4355,
                longitude = 78.4489,
                locationAddress = "VRO Colony Main Crossing, Ward 1",
                assignedOfficerId = drainId,
                assignedOfficerName = "Insp. C. R. Rao (Drainage Dept)",
                status = "Resolved",
                statusNote = "Clearing crew dispatched. Silt and organic debris were cleared. Drainage flow has returned to normal speeds.",
                createdAt = now - (5 * 24 * 3600 * 1000L), // 5 days ago
                updatedAt = now - (4 * 24 * 3600 * 1000L),
                citizenRating = 5,
                citizenFeedback = "Excellent! They came within 8 hours. The street is completely dry now. Thank you!"
            ))

            // Complaint C: Dark Street Light on Lane 2 (Pending)
            complaintDao.insertComplaint(Complaint(
                citizenId = citizenId,
                citizenName = "Rahul Kumar",
                title = "Broken Light Column next to Park Gate",
                category = "Streetlight",
                description = "Three streetlights in a row are totally black. Area is extremely dark at night, creating safety and security risks for residents.",
                photoUri = "img_broken_streetlight",
                latitude = 17.4111,
                longitude = 78.4711,
                locationAddress = "Sector B Park lane, Ward 4",
                assignedOfficerId = lightId,
                assignedOfficerName = "Insp. L. Prasad (Streetlights)",
                status = "Pending",
                statusNote = null,
                createdAt = now - (12 * 3600 * 1000L), // 12 hours ago
                updatedAt = now - (12 * 3600 * 1000L)
            ))

            // Complaint D: Heavy Garbage accumulation near Metro pillar (Pending)
            complaintDao.insertComplaint(Complaint(
                citizenId = citizenId,
                citizenName = "Rahul Kumar",
                title = "Overloaded Dumpster on Footpath",
                category = "Garbage",
                description = "Commercial waste is dumped on the pedestrian walkway, causing strong odors and stray dog nuisance. Needs immediate clearing.",
                photoUri = "img_garbage_pile",
                latitude = 17.4199,
                longitude = 78.4799,
                locationAddress = "Pillar 120, Metro Market Road, Ward 4",
                assignedOfficerId = wasteId,
                assignedOfficerName = "Insp. S. Patil (Sanitation)",
                status = "Pending",
                statusNote = null,
                createdAt = now - (2 * 3600 * 1000L), // 2 hours ago
                updatedAt = now - (2 * 3600 * 1000L)
            ))
        }
    }
}
