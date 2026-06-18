package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.GrievanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: GrievanceViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Citizen") } // "Citizen" or "Officer"
    
    // Dropdowns selection states
    var selectedWard by remember { mutableStateOf("Ward 4") }
    var selectedCategory by remember { mutableStateOf("Road") }
    
    var isWardExpanded by remember { mutableStateOf(false) }
    var isCategoryExpanded by remember { mutableStateOf(false) }
    
    val wards = listOf("Ward 1", "Ward 2", "Ward 3", "Ward 4", "Ward 5", "All Wards")
    val categories = listOf("Road", "Water Supply", "Drainage", "Streetlight", "Garbage", "All")

    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Account", fontWeight = FontWeight.Bold) },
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Join Civic Grievance System",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = "Provide your valid contact credentials. Officials register based on administration zone routing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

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

                // Role Selector Tab/Segment Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val activeColor = MaterialTheme.colorScheme.primary
                    val activeTextColor = MaterialTheme.colorScheme.onPrimary
                    val inactiveTextColor = MaterialTheme.colorScheme.onSecondaryContainer

                    Button(
                        onClick = { role = "Citizen" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_citizen_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (role == "Citizen") activeColor else Color.Transparent,
                            contentColor = if (role == "Citizen") activeTextColor else inactiveTextColor
                        )
                    ) {
                        Icon(Icons.Default.Person, "CitizenRole")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Citizen Account", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { role = "Officer" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_officer_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (role == "Officer") activeColor else Color.Transparent,
                            contentColor = if (role == "Officer") activeTextColor else inactiveTextColor
                        )
                    ) {
                        Icon(Icons.Default.SupervisorAccount, "OfficerRole")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Officer Portal", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Fields
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, "NameIcon") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("register_name_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, "EmailIcon") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("register_email_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; errorMessage = null },
                    label = { Text("Phone Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, "PhoneIcon") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("register_phone_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, "LockIcon") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("register_password_input")
                )

                // Ward/Area Selection (applicable for Citizens as residence, and Officers as jurisdiction)
                ExposedDropdownMenuBox(
                    expanded = isWardExpanded,
                    onExpandedChange = { isWardExpanded = it },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    OutlinedTextField(
                        value = selectedWard,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (role == "Citizen") "Local Area/Ward" else "Zone Jurisdiction") },
                        leadingIcon = { Icon(Icons.Default.Map, "WardIcon") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isWardExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = isWardExpanded,
                        onDismissRequest = { isWardExpanded = false }
                    ) {
                        wards.forEach { ward ->
                            DropdownMenuItem(
                                text = { Text(ward) },
                                onClick = {
                                    selectedWard = ward
                                    isWardExpanded = false
                                }
                            )
                        }
                    }
                }

                // Department Category (Only relevant for Officers)
                AnimatedVisibility(
                    visible = role == "Officer",
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    ExposedDropdownMenuBox(
                        expanded = isCategoryExpanded,
                        onExpandedChange = { isCategoryExpanded = it },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        OutlinedTextField(
                            value = selectedCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Service Department") },
                            leadingIcon = { Icon(Icons.Default.Category, "CategoryIcon") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = isCategoryExpanded,
                            onDismissRequest = { isCategoryExpanded = false }
                        ) {
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category) },
                                    onClick = {
                                        selectedCategory = category
                                        isCategoryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Submit Button
                Button(
                    onClick = {
                        if (name.isBlank() || email.isBlank() || password.isBlank() || phone.isBlank()) {
                            errorMessage = "Please fill in all details."
                            return@Button
                        }
                        viewModel.register(
                            name = name,
                            email = email,
                            password = password,
                            phone = phone,
                            role = role,
                            ward = selectedWard,
                            category = if (role == "Officer") selectedCategory else "",
                            onSuccess = { onRegisterSuccess() },
                            onFailure = { err -> errorMessage = err }
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("register_submit_button")
                ) {
                    Icon(Icons.Default.HowToReg, "Register")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Complete Registration", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
