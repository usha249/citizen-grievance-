package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.viewmodel.GrievanceViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficerDashboardScreen(
    viewModel: GrievanceViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val complaints by viewModel.officerComplaints.collectAsState()
    
    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredComplaints = remember(complaints, selectedFilter, searchQuery) {
        var baseList = if (selectedFilter == "All") complaints
        else complaints.filter { it.status.equals(selectedFilter, ignoreCase = true) }
        
        if (searchQuery.isNotBlank()) {
            baseList = baseList.filter { 
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.locationAddress.contains(searchQuery, ignoreCase = true) ||
                it.citizenName.contains(searchQuery, ignoreCase = true) ||
                "CGPS-${100000 + it.id}".contains(searchQuery, ignoreCase = true)
            }
        }
        baseList
    }

    // Work load distribution parameters
    val totalCount = complaints.size
    val pendingCount = complaints.count { it.status.equals("Pending", ignoreCase = true) }
    val progressCount = complaints.count { it.status.equals("In Progress", ignoreCase = true) }
    val resolvedCount = complaints.count { it.status.equals("Resolved", ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Resolver Dashboard",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Assigned: ${currentUser?.assignedCategory} Dept • ${currentUser?.assignedWard}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToAnalytics, modifier = Modifier.testTag("analytics_button")) {
                        Icon(Icons.Default.BarChart, contentDescription = "View Analytics", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("logout_button")) {
                        Icon(Icons.Default.Logout, contentDescription = "Log Out", tint = MaterialTheme.colorScheme.error)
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
        ) {
            // Profile & Department Details
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentUser?.name ?: "O").take(1).uppercase(),
                            color = MaterialTheme.colorScheme.onTertiary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentUser?.name ?: "Officer Portal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Operational Role: ${currentUser?.assignedCategory} Division Supervisor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Stat Counter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Assigned",
                    count = totalCount,
                    icon = Icons.Default.Assignment,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Unbound",
                    count = pendingCount,
                    icon = Icons.Default.HourglassEmpty,
                    tint = Color(0xFFE50914),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Active",
                    count = progressCount,
                    icon = Icons.Default.Autorenew,
                    tint = Color(0xFFD48D07),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Resolved",
                    count = resolvedCount,
                    icon = Icons.Default.CheckCircle,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
            }

            // Search Bar Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by subject, UID, zone, or reporter name...") },
                leadingIcon = { Icon(Icons.Default.Search, "SearchIcon") },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            )

            // Tabs/Filters for Officer List
            ScrollableTabRow(
                selectedTabIndex = when(selectedFilter) {
                    "All" -> 0
                    "Pending" -> 1
                    "In Progress" -> 2
                    "Resolved" -> 3
                    else -> 0
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                edgePadding = 16.dp,
                divider = {}
            ) {
                listOf("All", "Pending", "In Progress", "Resolved").forEach { status ->
                    Tab(
                        selected = selectedFilter == status,
                        onClick = { selectedFilter = status },
                        text = { Text(status, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            // Officer complaints loading lazy column
            if (filteredComplaints.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Default.AssignmentTurnedIn, "Completed Work", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No operational grievances found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "All clear! There are no records fitting this query. Good job keeping the roads and streetlights clear!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredComplaints) { complaint ->
                        GrievanceCard(
                            complaint = complaint,
                            onClick = { onNavigateToDetail(complaint.id) }
                        )
                    }
                }
            }

            // Quick administrative switch bar (Examiner utility footbar)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Quick Swap Officer Roles (Audit Helper)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.switchUser("road_officer@civic.gov") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentUser?.email == "road_officer@civic.gov") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                "Road Dept", 
                                fontSize = 10.sp, 
                                fontWeight = FontWeight.Bold,
                                color = if (currentUser?.email == "road_officer@civic.gov") MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = { viewModel.switchUser("light_officer@civic.gov") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentUser?.email == "light_officer@civic.gov") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                "Lights Dept", 
                                fontSize = 10.sp, 
                                fontWeight = FontWeight.Bold,
                                color = if (currentUser?.email == "light_officer@civic.gov") MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = { viewModel.switchUser("waste_officer@civic.gov") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentUser?.email == "waste_officer@civic.gov") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                "Garbage Dept", 
                                fontSize = 10.sp, 
                                fontWeight = FontWeight.Bold,
                                color = if (currentUser?.email == "waste_officer@civic.gov") MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = { viewModel.switchUser("admin@civic.gov") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentUser?.email == "admin@civic.gov") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Text(
                                "All (Chief)", 
                                fontSize = 10.sp, 
                                fontWeight = FontWeight.Bold,
                                color = if (currentUser?.email == "admin@civic.gov") MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
