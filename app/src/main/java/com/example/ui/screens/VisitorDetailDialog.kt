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
import com.example.data.model.VisitorEvent
import com.example.ui.theme.*

@Composable
fun VisitorDetailDialog(
    event: VisitorEvent,
    onDismiss: () -> Unit,
    onUpdateReview: (event: VisitorEvent, newStatus: String, comments: String) -> Unit,
    onDelete: (VisitorEvent) -> Unit
) {
    var reviewStatus by remember { mutableStateOf(event.reviewStatus) }
    var securityComments by remember { mutableStateOf(event.securityComments) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isVerified = event.verificationStatus == "VERIFIED_EMPLOYEE"
    val isUncertain = event.verificationStatus == "UNCERTAIN_MATCH"
    val badgeColor = if (isVerified) VerifiedGreen else if (isUncertain) WarningAmber else AlertRed
    val badgeContainer = if (isVerified) VerifiedGreenContainer else if (isUncertain) WarningAmberContainer else AlertRedContainer

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = NavySurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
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
                    Column {
                        Text(
                            text = "INCIDENT EVENT RECORD",
                            color = CyberCyanBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = event.eventId,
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

                // Body content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Frame snapshot mockup
                    Surface(
                        color = Color.Black,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(badgeContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isVerified) Icons.Default.VerifiedUser else Icons.Default.PersonSearch,
                                        contentDescription = null,
                                        tint = badgeColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "ENCRYPTED CAPTURE FRAME",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Ref: ${event.incidentRefNumber} • ${(event.confidenceScore * 100).toInt()}% Match Confidence",
                                    color = CyberCyan,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    // Metadata details
                    DetailRow("Detection Timestamp", event.formattedDate, Icons.Default.AccessTime)
                    DetailRow("Camera Name", event.cameraName, Icons.Default.Videocam)
                    DetailRow("Camera Location", event.cameraLocation, Icons.Default.Place)
                    DetailRow(
                        label = "Verification Outcome",
                        value = if (isVerified) "Matched: ${event.matchedEmployeeName ?: "Employee"}" else "Unverified / Unknown Individual",
                        icon = Icons.Default.Shield
                    )

                    // Review status selector chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Security Review Status",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PENDING", "REVIEWED", "RESOLVED").forEach { st ->
                                val isSelected = reviewStatus == st
                                val color = when (st) {
                                    "RESOLVED" -> VerifiedGreen
                                    "REVIEWED" -> ElectricBlueLight
                                    else -> WarningAmber
                                }
                                Surface(
                                    color = if (isSelected) color.copy(alpha = 0.2f) else NavySurfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, color) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { reviewStatus = st }
                                ) {
                                    Text(
                                        text = st,
                                        color = if (isSelected) color else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Security Staff Comments
                    OutlinedTextField(
                        value = securityComments,
                        onValueChange = { securityComments = it },
                        label = { Text("Security Staff Comments & Resolution Notes") },
                        placeholder = { Text("Enter investigation observations or visitor badge notes...") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder,
                            focusedLabelColor = CyberCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("security_comments_field")
                    )

                    // Notice
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Per system privacy policy, images are automatically purged after the configured retention period.",
                            color = TextMuted,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Divider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                // Bottom Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showDeleteConfirm = true }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Event", tint = AlertRed)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) {
                            Text("Close", color = TextSecondary)
                        }

                        Button(
                            onClick = {
                                onUpdateReview(event, reviewStatus, securityComments.trim())
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberCyan,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier.testTag("save_event_review_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Review", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Purge Incident Record?") },
            text = { Text("Are you sure you want to permanently delete event ${event.eventId}? This action is logged.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(event)
                    }
                ) {
                    Text("Delete", color = AlertRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = NavySurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }
}
