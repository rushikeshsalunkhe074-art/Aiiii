package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Employee
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeFormDialog(
    employeeToEdit: Employee?,
    onDismiss: () -> Unit,
    onSave: (Employee) -> Unit
) {
    val isEditMode = employeeToEdit != null

    var employeeId by remember {
        mutableStateOf(employeeToEdit?.employeeId ?: "EMP-" + (1000 + Random().nextInt(9000)))
    }
    var fullName by remember { mutableStateOf(employeeToEdit?.fullName ?: "") }
    var department by remember { mutableStateOf(employeeToEdit?.department ?: "Engineering & AI") }
    var jobTitle by remember { mutableStateOf(employeeToEdit?.jobTitle ?: "") }
    var phoneNumber by remember { mutableStateOf(employeeToEdit?.phoneNumber ?: "") }
    var email by remember { mutableStateOf(employeeToEdit?.email ?: "") }
    var joiningDate by remember {
        mutableStateOf(
            employeeToEdit?.joiningDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
    }
    var officeLocation by remember { mutableStateOf(employeeToEdit?.officeLocation ?: "HQ - Floor 4") }
    var status by remember { mutableStateOf(employeeToEdit?.status ?: "ACTIVE") }
    var authorizedAreas by remember {
        mutableStateOf(employeeToEdit?.authorizedAreas ?: "Main Entrance, Floor 4 R&D")
    }
    var notes by remember { mutableStateOf(employeeToEdit?.notes ?: "") }

    var validationError by remember { mutableStateOf<String?>(null) }

    val departments = listOf(
        "Engineering & AI",
        "Operations & Security",
        "Human Resources",
        "Finance & Legal",
        "Logistics & Supply",
        "Executive Wing"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = NavySurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyanMuted),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberCyan.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isEditMode) Icons.Default.Edit else Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = CyberCyanBright
                            )
                        }
                        Text(
                            text = if (isEditMode) "Edit Employee Record" else "Enroll New Employee",
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Divider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                // Scrollable Form Fields
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Photo badge simulator
                    Surface(
                        color = NavySurfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(CyberCyanMuted),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fullName.take(2).uppercase().ifEmpty { "ID" },
                                    color = TextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Column {
                                Text(
                                    text = "Biometric Enrolled Photo",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Camera profile photo attached for AI verification",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Employee ID & Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = employeeId,
                            onValueChange = { employeeId = it },
                            label = { Text("Employee ID *") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = NavyBorder,
                                focusedLabelColor = CyberCyan,
                                unfocusedLabelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("employee_id_input")
                        )

                        // Status toggle
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Status", color = TextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(NavySurfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val isActive = status == "ACTIVE"
                                Surface(
                                    color = if (isActive) VerifiedGreen else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { status = "ACTIVE" }
                                ) {
                                    Text(
                                        text = "Active",
                                        color = if (isActive) Color.White else TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }

                                Surface(
                                    color = if (!isActive) AlertRed else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { status = "INACTIVE" }
                                ) {
                                    Text(
                                        text = "Inactive",
                                        color = if (!isActive) Color.White else TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Full Name
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name *") },
                        placeholder = { Text("e.g. Dr. Johnathan Doe") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder,
                            focusedLabelColor = CyberCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("employee_name_input")
                    )

                    // Department Dropdown simulation
                    Text("Department", color = TextSecondary, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        departments.take(3).forEach { dept ->
                            FilterChip(
                                selected = department == dept,
                                onClick = { department = dept },
                                label = { Text(dept.substringBefore(" &"), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyanMuted,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        departments.drop(3).forEach { dept ->
                            FilterChip(
                                selected = department == dept,
                                onClick = { department = dept },
                                label = { Text(dept.substringBefore(" &"), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyanMuted,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Job Title
                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        label = { Text("Job Title *") },
                        placeholder = { Text("e.g. Senior Security Specialist") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder,
                            focusedLabelColor = CyberCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Phone & Email
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Phone Number") },
                            placeholder = { Text("+1 (555)...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = NavyBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Company Email *") },
                            placeholder = { Text("user@safetech.org") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = NavyBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Office Location & Joining Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = officeLocation,
                            onValueChange = { officeLocation = it },
                            label = { Text("Office Location") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = NavyBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = joiningDate,
                            onValueChange = { joiningDate = it },
                            label = { Text("Joining Date") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = NavyBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Authorized Access Areas
                    OutlinedTextField(
                        value = authorizedAreas,
                        onValueChange = { authorizedAreas = it },
                        label = { Text("Authorized Access Areas") },
                        placeholder = { Text("e.g. Main Entrance, Server Room, R&D Lab") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Notes
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Security Notes & Clearance") },
                        placeholder = { Text("Optional security clearances or special shift rules") },
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError ?: "",
                            color = AlertRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Footer Actions
                Divider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (fullName.isBlank() || employeeId.isBlank() || email.isBlank()) {
                                validationError = "Please enter Employee ID, Full Name, and Company Email."
                                return@Button
                            }
                            val updated = (employeeToEdit ?: Employee(
                                employeeId = employeeId.trim(),
                                fullName = fullName.trim(),
                                department = department,
                                jobTitle = jobTitle.trim(),
                                phoneNumber = phoneNumber.trim(),
                                email = email.trim(),
                                joiningDate = joiningDate.trim(),
                                officeLocation = officeLocation.trim(),
                                status = status,
                                authorizedAreas = authorizedAreas.trim(),
                                notes = notes.trim()
                            )).copy(
                                employeeId = employeeId.trim(),
                                fullName = fullName.trim(),
                                department = department,
                                jobTitle = jobTitle.trim(),
                                phoneNumber = phoneNumber.trim(),
                                email = email.trim(),
                                joiningDate = joiningDate.trim(),
                                officeLocation = officeLocation.trim(),
                                status = status,
                                authorizedAreas = authorizedAreas.trim(),
                                notes = notes.trim()
                            )
                            onSave(updated)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.testTag("save_employee_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEditMode) "Save Changes" else "Enroll Employee", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
