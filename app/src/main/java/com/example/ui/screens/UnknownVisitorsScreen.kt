package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VisitorEvent
import com.example.ui.theme.*

@Composable
fun UnknownVisitorsScreen(
    visitorEvents: List<VisitorEvent>,
    onSelectEvent: (VisitorEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("All") }
    var showExportDialog by remember { mutableStateOf(false) }

    val filteredEvents = remember(visitorEvents, searchQuery, selectedStatus) {
        visitorEvents.filter { event ->
            val matchesSearch = event.eventId.contains(searchQuery, ignoreCase = true) ||
                    event.cameraName.contains(searchQuery, ignoreCase = true) ||
                    event.cameraLocation.contains(searchQuery, ignoreCase = true) ||
                    (event.matchedEmployeeName ?: "").contains(searchQuery, ignoreCase = true)

            val matchesStatus = selectedStatus == "All" || event.reviewStatus == selectedStatus
            matchesSearch && matchesStatus
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Search and Export row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by Event ID, Camera, or Location...", color = TextSecondary, fontSize = 12.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = CyberCyan)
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
                    .weight(1f)
                    .testTag("visitor_search_field")
            )

            FilledTonalButton(
                onClick = { showExportDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = NavySurfaceVariant,
                    contentColor = CyberCyanBright
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("export_report_button")
            ) {
                Icon(Icons.Default.Download, contentDescription = "Export Report", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Status Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "PENDING", "REVIEWED", "RESOLVED").forEach { status ->
                val count = if (status == "All") visitorEvents.size else visitorEvents.count { it.reviewStatus == status }
                FilterChip(
                    selected = selectedStatus == status,
                    onClick = { selectedStatus = status },
                    label = { Text("$status ($count)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyanMuted,
                        selectedLabelColor = Color.White,
                        containerColor = NavySurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Section Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SECURITY INCIDENT LOGS (${filteredEvents.size})",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredEvents.isEmpty()) {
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
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier.size(40.dp)
                    )
                    Text("No records match the selected filter", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredEvents, key = { it.id }) { event ->
                    VisitorRecordCard(
                        event = event,
                        onClick = { onSelectEvent(event) }
                    )
                }
            }
        }
    }

    if (showExportDialog) {
        val exportText = buildString {
            appendLine("=== AI SAFETYCAM INCIDENT AUDIT EXPORT ===")
            appendLine("Generated: ${java.util.Date()}")
            appendLine("Total Records: ${visitorEvents.size}")
            appendLine("--------------------------------------------")
            visitorEvents.forEach { ev ->
                appendLine("ID: ${ev.eventId} | Date: ${ev.formattedDate} | Cam: ${ev.cameraName}")
                appendLine("Location: ${ev.cameraLocation} | Status: ${ev.verificationStatus} | Review: ${ev.reviewStatus}")
                appendLine("Comments: ${ev.securityComments}")
                appendLine("--------------------------------------------")
            }
        }

        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Incident Report", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Incident logs formatted as audit-ready report. You can copy the export directly to clipboard.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Surface(
                        color = NavySurfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        Text(
                            text = exportText,
                            fontSize = 10.sp,
                            color = CyberCyanBright,
                            modifier = Modifier
                                .padding(10.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("AI SafetyCam Incidents", exportText)
                        clipboard.setPrimaryClip(clip)
                        showExportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy to Clipboard", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            },
            containerColor = NavySurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }
}

@Composable
fun VisitorRecordCard(
    event: VisitorEvent,
    onClick: () -> Unit
) {
    val isVerified = event.verificationStatus == "VERIFIED_EMPLOYEE"
    val isUncertain = event.verificationStatus == "UNCERTAIN_MATCH"
    val badgeColor = if (isVerified) VerifiedGreen else if (isUncertain) WarningAmber else AlertRed
    val badgeContainer = if (isVerified) VerifiedGreenContainer else if (isUncertain) WarningAmberContainer else AlertRedContainer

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                    )
                    Text(
                        text = event.eventId,
                        color = CyberCyanBright,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = badgeContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = event.reviewStatus,
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isVerified) "Enrolled Employee: ${event.matchedEmployeeName}" else "Unknown / Unverified Individual",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "📍 ${event.cameraName} • ${event.cameraLocation}",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (event.securityComments.isNotBlank()) {
                Surface(
                    color = NavySurfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Note: ${event.securityComments}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        maxLines = 2
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ref: ${event.incidentRefNumber} • ${event.formattedDate}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
                Text(
                    text = "Inspect Details →",
                    color = CyberCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
