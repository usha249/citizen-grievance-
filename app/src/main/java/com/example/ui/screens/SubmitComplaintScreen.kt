package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.viewmodel.GrievanceViewModel
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitComplaintScreen(
    viewModel: GrievanceViewModel,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Road") }
    
    // Location parameters
    var address by remember { mutableStateOf(currentUser?.assignedWard?.let { "$it Main Road, Civic Area" } ?: "Main Road, Ward 4") }
    var latitude by remember { mutableStateOf(17.4124) }
    var longitude by remember { mutableStateOf(78.4725) }
    var isDetectingLocation by remember { mutableStateOf(false) }

    // Photo parameters
    var selectedPhotoResource by remember { mutableStateOf<String?>("img_damaged_road") }
    
    var isCategoryExpanded by remember { mutableStateOf(false) }
    val categories = listOf("Road", "Water Supply", "Drainage", "Streetlight", "Garbage", "Other")

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    
    val scrollState = rememberScrollState()

    // Auto-match default photo when category changes
    LaunchedEffect(category) {
        selectedPhotoResource = when(category) {
            "Road" -> "img_damaged_road"
            "Streetlight" -> "img_broken_streetlight"
            "Garbage" -> "img_garbage_pile"
            "Drainage" -> "img_clogged_drain"
            else -> null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Complaint", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (errorMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(errorMessage!!, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 14.sp)
                        }
                    }
                }

                Text(
                    text = "Grievance Classification",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Category Selection Dropdown
                ExposedDropdownMenuBox(
                    expanded = isCategoryExpanded,
                    onExpandedChange = { isCategoryExpanded = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Complaint Category") },
                        leadingIcon = { Icon(getCategoryIcon(category), "CategoryIcon", tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = isCategoryExpanded,
                        onDismissRequest = { isCategoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    isCategoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMessage = null },
                    label = { Text("Brief Subject / Title") },
                    placeholder = { Text("e.g. Large crater-like pothole outside sector B school") },
                    leadingIcon = { Icon(Icons.Default.Title, "TitleIcon") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("complaint_title_input")
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMessage = null },
                    label = { Text("Full Description of Issues") },
                    placeholder = { Text("Explain details such as how long has this issue persisted, potential damage, or risks.") },
                    minLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                        .testTag("complaint_desc_input")
                )

                Text(
                    text = "Location Identification",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Location detection Block
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GpsFixed, "GPS", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Auto Routing GPS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    isDetectingLocation = true
                                    // Generate dynamic coordinates centered in Ward 4 or general areas
                                    val wardNum = currentUser?.assignedWard?.filter { it.isDigit() }?.ifBlank { "4" } ?: "4"
                                    latitude = 17.4100 + Random.nextDouble(-0.02, 0.02)
                                    longitude = 78.4700 + Random.nextDouble(-0.02, 0.02)
                                    address = "Sector Lane ${Random.nextInt(1, 15)}, Near Public Park, Ward $wardNum"
                                    isDetectingLocation = false
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                if (isDetectingLocation) {
                                    CircularProgressIndicator(modifier = Modifier.size(12.dp), color = MaterialTheme.colorScheme.onSecondary)
                                } else {
                                    Text("Detect GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Text(
                            text = "Lat: ${String.format("%.5f", latitude)}  Long: ${String.format("%.5f", longitude)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Full Address / Nearest Landmark") },
                            leadingIcon = { Icon(Icons.Default.Map, "MapIcon", modifier = Modifier.size(16.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text(
                    text = "Attach Visual Evidence",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Photographic Preview & Template Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val photoId = when(selectedPhotoResource) {
                        "img_damaged_road" -> R.drawable.img_damaged_road
                        "img_broken_streetlight" -> R.drawable.img_broken_streetlight
                        "img_garbage_pile" -> R.drawable.img_garbage_pile
                        "img_clogged_drain" -> R.drawable.img_clogged_drain
                        else -> null
                    }

                    if (photoId != null) {
                        Image(
                            painter = painterResource(id = photoId),
                            contentDescription = "Evidence Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Selection Pill indicator
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PhotoCamera, "Evidence", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Attached", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, "No Photo", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No visual documentation bound", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Template Grid list
                Text(
                    text = "Representative Photo Templates:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryTemplatePill(
                        label = "Road",
                        isSelected = selectedPhotoResource == "img_damaged_road",
                        onClick = { selectedPhotoResource = "img_damaged_road" }
                    )
                    CategoryTemplatePill(
                        label = "Streetlight",
                        isSelected = selectedPhotoResource == "img_broken_streetlight",
                        onClick = { selectedPhotoResource = "img_broken_streetlight" }
                    )
                    CategoryTemplatePill(
                        label = "Garbage",
                        isSelected = selectedPhotoResource == "img_garbage_pile",
                        onClick = { selectedPhotoResource = "img_garbage_pile" }
                    )
                    CategoryTemplatePill(
                        label = "Drainage",
                        isSelected = selectedPhotoResource == "img_clogged_drain",
                        onClick = { selectedPhotoResource = "img_clogged_drain" }
                    )
                    CategoryTemplatePill(
                        label = "No Photo",
                        isSelected = selectedPhotoResource == null,
                        onClick = { selectedPhotoResource = null }
                    )
                }

                // Submit Button
                Button(
                    onClick = {
                        keyboardController?.hide()
                        if (title.isBlank() || description.isBlank()) {
                            errorMessage = "Subject and description fields cannot be blank."
                            return@Button
                        }
                        isSubmitting = true
                        viewModel.submitComplaint(
                            title = title,
                            category = category,
                            description = description,
                            photoUri = selectedPhotoResource,
                            latitude = latitude,
                            longitude = longitude,
                            address = address,
                            onSuccess = {
                                isSubmitting = false
                                onSubmitSuccess()
                            },
                            onFailure = { err ->
                                isSubmitting = false
                                errorMessage = err
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("submit_complaint_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.Send, "Send")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Submit Grievance to Authority",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryTemplatePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
