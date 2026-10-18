package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.model.Employee
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeManagementScreen(
    employees: List<Employee>,
    onAddEmployee: () -> Unit,
    onSelectEmployee: (Employee) -> Unit,
    onEditEmployee: (Employee) -> Unit,
    onToggleStatus: (Employee) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedDepartment by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("All") }

    val departments = remember(employees) {
        listOf("All") + employees.map { it.department }.distinct()
    }

    val filteredEmployees = remember(employees, searchQuery, selectedDepartment, selectedStatus) {
        employees.filter { emp ->
            val matchesSearch = emp.fullName.contains(searchQuery, ignoreCase = true) ||
                    emp.employeeId.contains(searchQuery, ignoreCase = true) ||
                    emp.department.contains(searchQuery, ignoreCase = true) ||
                    emp.jobTitle.contains(searchQuery, ignoreCase = true)

            val matchesDept = selectedDepartment == "All" || emp.department == selectedDepartment
            val matchesStatus = selectedStatus == "All" || emp.status == selectedStatus

            matchesSearch && matchesDept && matchesStatus
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddEmployee,
                containerColor = CyberCyan,
                contentColor = Color.Black,
                modifier = Modifier.testTag("add_employee_fab")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add New Employee")
            }
        },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by name, ID, or department...", color = TextSecondary, fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = CyberCyan)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = NavyBorder,
                    focusedContainerColor = NavySurface,
                    unfocusedContainerColor = NavySurface
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("employee_search_field")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Department Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                departments.forEach { dept ->
                    FilterChip(
                        selected = selectedDepartment == dept,
                        onClick = { selectedDepartment = dept },
                        label = { Text(dept, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyanMuted,
                            selectedLabelColor = Color.White,
                            containerColor = NavySurface,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            // Status Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Status:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                listOf("All", "ACTIVE", "INACTIVE").forEach { st ->
                    Surface(
                        color = if (selectedStatus == st) CyberCyanMuted else NavySurface,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.clickable { selectedStatus = st }
                    ) {
                        Text(
                            text = if (st == "All") "All Status" else st.lowercase().replaceFirstChar { it.uppercase() },
                            color = if (selectedStatus == st) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Employee List Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REGISTERED EMPLOYEES (${filteredEmployees.size})",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredEmployees.isEmpty()) {
                Surface(
                    color = NavySurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Text("No employees match current filters", color = TextSecondary, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredEmployees, key = { it.id }) { emp ->
                        EmployeeItemCard(
                            employee = emp,
                            onClick = { onSelectEmployee(emp) },
                            onEdit = { onEditEmployee(emp) },
                            onToggleStatus = { onToggleStatus(emp) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeItemCard(
    employee: Employee,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleStatus: () -> Unit
) {
    val isActive = employee.status == "ACTIVE"

    Surface(
        color = NavySurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (isActive) NavySurfaceVariant else AlertRedContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = employee.fullName.split(" ")
                            .mapNotNull { it.firstOrNull()?.toString() }
                            .take(2)
                            .joinToString(""),
                        color = if (isActive) CyberCyanBright else AlertRed,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Name & Info
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = employee.fullName,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = if (isActive) VerifiedGreenContainer else AlertRedContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = employee.status,
                                color = if (isActive) VerifiedGreen else AlertRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "${employee.jobTitle} • ${employee.department}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = NavyCard,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = employee.employeeId,
                                color = CyberCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = "📍 ${employee.officeLocation}",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = NavyBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Clearance: ${employee.authorizedAreas.take(30)}...",
                    color = TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = CyberCyan, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onToggleStatus,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                            contentDescription = "Toggle Status",
                            tint = if (isActive) WarningAmber else VerifiedGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
