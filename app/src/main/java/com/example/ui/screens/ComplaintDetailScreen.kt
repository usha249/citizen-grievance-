package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Complaint
import com.example.ui.viewmodel.GrievanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintDetailScreen(
    complaintId: Int,
    viewModel: GrievanceViewModel,
    onNavigateBack: () -> Unit
) {
    val complaints by viewModel.allComplaints.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    val complaint = remember(complaints, complaintId) {
        complaints.find { it.id == complaintId }
    }

    var selectedRating by remember { mutableStateOf(5) }
    var feedbackComment by remember { mutableStateOf("") }
    
    // Officer action state
    var updatedStatus by remember { mutableStateOf("In Progress") }
    var officerNote by remember { mutableStateOf("") }
    var isSavingDetails by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessMessage by remember { mutableStateOf(true) }

    val scrollState = rememberScrollState()

    if (complaint == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Grievance Details") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Error: Complaint record not found.")
            }
        }
        return
    }

    // Set default values for officer inputs when complaint loaded
    LaunchedEffect(complaint) {
        updatedStatus = if (complaint.status == "Pending") "In Progress" else complaint.status
        officerNote = complaint.statusNote ?: ""
    }

    val statusColor = when (complaint.status.lowercase(Locale.getDefault())) {
        "pending" -> Color(0xFFE50914)
        "in progress" -> Color(0xFFD48D07)
        "resolved" -> Color(0xFF2E7D32)
        else -> MaterialTheme.colorScheme.primary
    }

    val formattedCreated = remember(complaint.createdAt) {
        val sdf = SimpleDateFormat("dd MMM, yyyy - hh:mm a", Locale.getDefault())
        sdf.format(Date(complaint.createdAt))
    }

    val formattedUpdated = remember(complaint.updatedAt) {
        val sdf = SimpleDateFormat("dd MMM, yyyy - hh:mm a", Locale.getDefault())
        sdf.format(Date(complaint.updatedAt))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Grievance Tracker", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
        ) {
            // Summary header card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Status Badge & Category Icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = getCategoryIcon(complaint.category),
                                contentDescription = complaint.category,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = complaint.category,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Status Badge
                        Box(
                            modifier = Modifier
                                .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = complaint.status,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Text(
                        text = complaint.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                    )

                    Text(
                        text = "UID: CGPS-${100000 + complaint.id} • Submitted by: ${complaint.citizenName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Attached Photo Banner
            val photoId = when(complaint.photoUri) {
                "img_damaged_road" -> R.drawable.img_damaged_road
                "img_broken_streetlight" -> R.drawable.img_broken_streetlight
                "img_garbage_pile" -> R.drawable.img_garbage_pile
                "img_clogged_drain" -> R.drawable.img_clogged_drain
                else -> null
            }

            if (photoId != null) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(
                        text = "Visual Documentation",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Image(
                        painter = painterResource(id = photoId),
                        contentDescription = "Visual Evidence",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Full Description Details
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Citizen Report Notes",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = complaint.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Location address
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Place, "Location", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Incident Address:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = complaint.locationAddress,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "GPS: Lat ${String.format("%.5f", complaint.latitude)}, Long ${String.format("%.5f", complaint.longitude)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action / Status Messages Panel
            if (actionMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSuccessMessage) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isSuccessMessage) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = "Message",
                            tint = if (isSuccessMessage) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = actionMessage!!,
                            color = if (isSuccessMessage) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Timeline Progress
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Resolution Steps & Timeline",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Timeline Event 1: Submitted
                TimelineNode(
                    title = "Complaint Logged",
                    timestamp = formattedCreated,
                    subtitle = "Filed cleanly in system by citizen.",
                    isCurrent = false,
                    isCompleted = true
                )

                // Timeline Event 2: Routed
                val routedSub = if (complaint.assignedOfficerName != null) {
                    "Routed to specific officer: ${complaint.assignedOfficerName} (${complaint.category} Dept)"
                } else {
                    "Pending general administrative allocation..."
                }

                TimelineNode(
                    title = "Automatic Area Routing",
                    timestamp = formattedCreated,
                    subtitle = routedSub,
                    isCurrent = complaint.status == "Pending",
                    isCompleted = complaint.status != "Pending"
                )

                // Timeline Event 3: In Progress
                val inProgressText = if (complaint.status != "Pending") {
                    "Department dispatched crews for inspection or active operations."
                } else {
                    "Awaiting municipal officer reviews..."
                }

                TimelineNode(
                    title = "Resolution In Progress",
                    timestamp = if (complaint.status != "Pending") formattedUpdated else "",
                    subtitle = inProgressText,
                    isCurrent = complaint.status == "In Progress",
                    isCompleted = complaint.status == "Resolved"
                )

                // Timeline Event 4: Resolved
                val resolvedText = if (complaint.status == "Resolved") {
                    complaint.statusNote ?: "Verified as completed."
                } else {
                    "Awaiting department operational feedback."
                }

                TimelineNode(
                    title = "Final Resolution Archived",
                    timestamp = if (complaint.status == "Resolved") formattedUpdated else "",
                    subtitle = resolvedText,
                    isCurrent = false,
                    isCompleted = complaint.status == "Resolved",
                    isLast = true
                )
            }

            // CITIZEN: Feedback Posting Area
            if (currentUser?.role == "Citizen") {
                if (complaint.status == "Resolved") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Submit Grievance Resolution Feedback",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            if (complaint.citizenRating != null) {
                                // Already rated
                                Text(
                                    text = "Thank you! You have graded this resolution:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    repeat(5) { index ->
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Star",
                                            tint = if (index < complaint.citizenRating!!) Color(0xFFF1C40F) else Color.LightGray,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "(${complaint.citizenRating} Stars)",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                if (!complaint.citizenFeedback.isNullOrBlank()) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp)
                                    ) {
                                        Text(
                                            text = "\"${complaint.citizenFeedback}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            } else {
                                // Unrated, show submission details
                                Text(
                                    text = "Grade resolution quality:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    repeat(5) { index ->
                                        Icon(
                                            imageVector = if (index < selectedRating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "Star ${index + 1}",
                                            tint = if (index < selectedRating) Color(0xFFF1C40F) else Color.Gray,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clickable { selectedRating = index + 1 }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = feedbackComment,
                                    onValueChange = { feedbackComment = it },
                                    label = { Text("Comment (optional)") },
                                    placeholder = { Text("How was the response speed, cleanliness or quality?") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                )

                                Button(
                                    onClick = {
                                        keyboardController?.hide()
                                        viewModel.submitCitizenFeedback(
                                            complaintId = complaint.id,
                                            rating = selectedRating,
                                            feedbackComment = feedbackComment,
                                            onSuccess = {
                                                actionMessage = "Feedback logged successfully! Thank you for grading."
                                                isSuccessMessage = true
                                            },
                                            onFailure = { err ->
                                                actionMessage = err
                                                isSuccessMessage = false
                                            }
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("feedback_submit_button")
                                ) {
                                    Text("Post Feedback Summary", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // OFFICER: Operational Response Actions
            if (currentUser?.role == "Officer") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Authority Response Terminal",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Text(
                            text = "Set Current Grievance Status:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val activeBtnColor = MaterialTheme.colorScheme.tertiary
                            val activeText = MaterialTheme.colorScheme.onTertiary
                            val inactiveText = MaterialTheme.colorScheme.onSurfaceVariant

                            Button(
                                onClick = { updatedStatus = "In Progress" },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (updatedStatus == "In Progress") activeBtnColor else Color.Transparent,
                                    contentColor = if (updatedStatus == "In Progress") activeText else inactiveText
                                ),
                                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp)
                            ) {
                                Icon(Icons.Default.Autorenew, "Active", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Active Work", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { updatedStatus = "Resolved" },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (updatedStatus == "Resolved") activeBtnColor else Color.Transparent,
                                    contentColor = if (updatedStatus == "Resolved") activeText else inactiveText
                                ),
                                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, "Corrected", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mark Resolved", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedTextField(
                            value = officerNote,
                            onValueChange = { officerNote = it },
                            label = { Text("Resolution Notes & Official Updates") },
                            placeholder = { Text("Describe actions taken (e.g., Road repair crews deployed on site. Heavy asphalt applied).") },
                            shape = RoundedCornerShape(12.dp),
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("officer_notes_input")
                        )

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                if (officerNote.isBlank()) {
                                    actionMessage = "Please record official work summaries."
                                    isSuccessMessage = false
                                    return@Button
                                }
                                isSavingDetails = true
                                viewModel.updateComplaintStatus(
                                    complaintId = complaint.id,
                                    newStatus = updatedStatus,
                                    responseNote = officerNote,
                                    onSuccess = {
                                        isSavingDetails = false
                                        actionMessage = "Operational status updated and citizen notified!"
                                        isSuccessMessage = true
                                    },
                                    onFailure = { err ->
                                        isSavingDetails = false
                                        actionMessage = err
                                        isSuccessMessage = false
                                    }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("officer_submit_button")
                        ) {
                            if (isSavingDetails) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.Default.Save, "Save")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Publish Update & Log Reply", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun TimelineNode(
    title: String,
    timestamp: String,
    subtitle: String,
    isCurrent: Boolean,
    isCompleted: Boolean,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp)
    ) {
        // Line column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            val indicatorColor = when {
                isCompleted -> Color(0xFF2E7D32)
                isCurrent -> Color(0xFFD48D07)
                else -> Color.LightGray
            }

            val icon = when {
                isCompleted -> Icons.Default.Check
                isCurrent -> Icons.Default.Autorenew
                else -> Icons.Default.Adjust
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(indicatorColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(56.dp)
                        .background(if (isCompleted) Color(0xFF2E7D32) else Color.LightGray)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Text details column
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isCompleted || isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            if (timestamp.isNotBlank()) {
                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCompleted || isCurrent) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}
