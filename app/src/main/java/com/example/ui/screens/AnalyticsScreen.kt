package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Complaint
import com.example.ui.viewmodel.GrievanceViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: GrievanceViewModel,
    onNavigateBack: () -> Unit
) {
    val complaints by viewModel.allComplaints.collectAsState()
    val scrollState = rememberScrollState()

    // Analytical metrics calculations
    val total = complaints.size
    val pending = complaints.count { it.status.equals("Pending", ignoreCase = true) }
    val progress = complaints.count { it.status.equals("In Progress", ignoreCase = true) }
    val resolved = complaints.count { it.status.equals("Resolved", ignoreCase = true) }

    // Average resolution score
    val ratedComplaints = complaints.filter { it.citizenRating != null && it.citizenRating!! > 0 }
    val averageRating = if (ratedComplaints.isNotEmpty()) {
        ratedComplaints.map { it.citizenRating!! }.average()
    } else {
        0.0
    }

    // Resolution % rate
    val resolutionRate = if (total > 0) (resolved.toFloat() / total * 100).toInt() else 0

    // Categoric metrics computation
    val categories = listOf("Road", "Streetlight", "Garbage", "Drainage", "Water Supply", "Other")
    val categoryColors = listOf(
        Color(0xFFE53935), // Red
        Color(0xFFFFB300), // Amber
        Color(0xFF3949AB), // Blue
        Color(0xFF00ACC1), // Cyan
        Color(0xFF43A047), // Green
        Color(0xFF8E24AA)  // Purple
    )
    val categoryCounts = categories.associateWith { cat ->
        complaints.count { it.category.equals(cat, ignoreCase = true) }
    }

    // Ward performance comparison
    val wards = listOf("Ward 1", "Ward 2", "Ward 3", "Ward 4", "Ward 5")
    val wardData = wards.associateWith { ward ->
        val totalInWard = complaints.count { it.locationAddress.contains(ward, ignoreCase = true) }
        val resolvedInWard = complaints.count { 
            it.locationAddress.contains(ward, ignoreCase = true) && 
            it.status.equals("Resolved", ignoreCase = true)
        }
        Pair(totalInWard, resolvedInWard)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports & Analytics", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // General performance summary card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.TrendingUp, "Metrics", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Overall Resolution Velocity",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$resolutionRate% of cataloged public grievances resolved successfully.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Progress donut indicator + citizen feedback star card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Circular Resolution Donut Chart
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Resolution Rate",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(84.dp)
                        ) {
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            val progressColor = Color(0xFF2E7D32) // Green success
                            
                            Canvas(modifier = Modifier.size(72.dp)) {
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = progressColor,
                                    startAngle = -90f,
                                    sweepAngle = (resolutionRate / 100f) * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                "$resolutionRate%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "$resolved / $total Grievances",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Customer Satisfaction Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Citizen Rating",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(84.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Star, "Rank", tint = Color(0xFFF1C40F), modifier = Modifier.size(36.dp))
                                Text(
                                    text = if (averageRating > 0) String.format("%.1f", averageRating) else "N/A",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "${ratedComplaints.size} verified audits",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Pie Chart of Complaint Categories
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Categorical Distribution Breakdown",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (total == 0) {
                        Text("No data to illustrate category slices", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Pie chart drawing Canvas
                            Canvas(
                                modifier = Modifier
                                    .size(120.dp)
                                    .weight(1f)
                            ) {
                                var currentAngle = -90f
                                categoryCounts.forEach { (cat, count) ->
                                    val index = categories.indexOf(cat)
                                    val color = categoryColors.getOrElse(index) { Color.Gray }
                                    if (count > 0) {
                                        val sweep = (count.toFloat() / total) * 360f
                                        drawArc(
                                            color = color,
                                            startAngle = currentAngle,
                                            sweepAngle = sweep,
                                            useCenter = true,
                                            size = Size(size.width, size.height)
                                        )
                                        currentAngle += sweep
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Legend Column
                            Column(
                                modifier = Modifier.weight(1.3f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                categoryCounts.forEach { (cat, count) ->
                                    val index = categories.indexOf(cat)
                                    val color = categoryColors.getOrElse(index) { Color.Gray }
                                    val pct = if (total > 0) (count.toFloat() / total * 100).toInt() else 0
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(color, RoundedCornerShape(2.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "$cat: $count ($pct%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Ward Performance compliance list (horizontal bar charts)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Area Ward Resolution Audit",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        wards.forEach { ward ->
                            val totals = wardData[ward]?.first ?: 0
                            val resolveds = wardData[ward]?.second ?: 0
                            val ratio = if (totals > 0) (resolveds.toFloat() / totals) else 0f
                            val pct = (ratio * 100).toInt()

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ward,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$resolveds resolved of $totals filed ($pct%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                // Horizontal progress bar
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = if (pct >= 80) Color(0xFF2E7D32) else if (pct >= 40) Color(0xFFD48D07) else Color(0xFFE50914),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
