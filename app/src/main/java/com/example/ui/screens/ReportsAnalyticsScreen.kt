package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*

@Composable
fun ReportsAnalyticsScreen(
    employees: List<Employee>,
    cameras: List<SecurityCamera>,
    visitorEvents: List<VisitorEvent>,
    alerts: List<SecurityAlert>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTimeframe by remember { mutableStateOf("Today") }
    var showExportToast by remember { mutableStateOf(false) }

    val totalDetections = visitorEvents.size
    val verifiedDetections = visitorEvents.count { it.verificationStatus == "VERIFIED_EMPLOYEE" }
    val unknownDetections = visitorEvents.count { it.verificationStatus == "UNVERIFIED_PERSON" }
    val uncertainDetections = visitorEvents.count { it.verificationStatus == "UNCERTAIN_MATCH" }

    val pendingIncidents = visitorEvents.count { it.reviewStatus == "PENDING" }
    val verifiedRate = if (totalDetections > 0) ((verifiedDetections.toFloat() / totalDetections) * 100).toInt() else 0
    val unknownRate = if (totalDetections > 0) ((unknownDetections.toFloat() / totalDetections) * 100).toInt() else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Timeframe selector & Export Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Today", "Last 7 Days", "Last 30 Days").forEach { period ->
                    FilterChip(
                        selected = selectedTimeframe == period,
                        onClick = { selectedTimeframe = period },
                        label = { Text(period, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyanMuted,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Button(
                onClick = {
                    val csvReport = buildString {
                        appendLine("AI SafetyCam Executive Security Analytics Report")
                        appendLine("Timeframe: $selectedTimeframe")
                        appendLine("Total Detections: $totalDetections")
                        appendLine("Verified Enrolled Employee Matches: $verifiedDetections ($verifiedRate%)")
                        appendLine("Unverified Person Events: $unknownDetections ($unknownRate%)")
                        appendLine("Uncertain / Incomplete Matches: $uncertainDetections")
                        appendLine("Pending Staff Reviews: $pendingIncidents")
                        appendLine("Active Cameras: ${cameras.count { it.status == "ONLINE" }} / ${cameras.size}")
                    }
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("AI SafetyCam Analytics", csvReport))
                    showExportToast = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("export_analytics_csv")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (showExportToast) {
            Surface(
                color = VerifiedGreenContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = VerifiedGreen)
                    Text("Audit Analytics CSV generated and copied to clipboard!", color = VerifiedGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Summary KPI Banner
        Surface(
            color = NavySurface,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DETECTION METRICS OVERVIEW",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(totalDetections.toString(), color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Text("Total Detection Events", color = TextSecondary, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$verifiedRate%", color = VerifiedGreen, fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Text("Enrolled Verification Rate", color = TextSecondary, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Multi-colored proportional breakdown bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                ) {
                    val weightVerified = if (totalDetections > 0) verifiedDetections.toFloat() / totalDetections else 0.5f
                    val weightUnknown = if (totalDetections > 0) unknownDetections.toFloat() / totalDetections else 0.3f
                    val weightUncertain = if (totalDetections > 0) uncertainDetections.toFloat() / totalDetections else 0.2f

                    Box(
                        modifier = Modifier
                            .weight(weightVerified.coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .background(VerifiedGreen)
                    )
                    Box(
                        modifier = Modifier
                            .weight(weightUnknown.coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .background(AlertRed)
                    )
                    Box(
                        modifier = Modifier
                            .weight(weightUncertain.coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .background(WarningAmber)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendItem("Verified: $verifiedDetections", VerifiedGreen)
                    LegendItem("Unknown: $unknownDetections", AlertRed)
                    LegendItem("Uncertain: $uncertainDetections", WarningAmber)
                }
            }
        }

        // Camera Uptime & Location Breakdown
        Surface(
            color = NavySurface,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "EVENTS BY CAMERA LOCATION",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                cameras.forEach { cam ->
                    val eventCount = visitorEvents.count { it.cameraName == cam.name }
                    val percent = if (totalDetections > 0) (eventCount.toFloat() / totalDetections) else 0.1f

                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cam.name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("$eventCount events (${(percent * 100).toInt()}%)", color = CyberCyan, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { percent },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberCyanBright,
                            trackColor = NavySurfaceVariant,
                        )
                    }
                }
            }
        }

        // Mandatory AI Precision & Privacy Statement as required by prompt
        Surface(
            color = NavyCard,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Methodology & Privacy Safeguards",
                    color = CyberCyanBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Detection counts reflect unique trigger events across monitored frames, not unique individuals. Facial verification results are assistive and non-punitive, mandating secondary verification by security personnel.",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, color = TextSecondary, fontSize = 11.sp)
    }
}
