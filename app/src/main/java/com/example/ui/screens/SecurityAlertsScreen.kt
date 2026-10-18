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
import com.example.data.model.SecurityAlert
import com.example.ui.theme.*

@Composable
fun SecurityAlertsScreen(
    alerts: List<SecurityAlert>,
    onResolveAlert: (alert: SecurityAlert, newStatus: String) -> Unit,
    onDeleteAlert: (SecurityAlert) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSeverity by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf("UNRESOLVED") }

    val filteredAlerts = remember(alerts, selectedSeverity, selectedStatus) {
        alerts.filter { alert ->
            val matchesSeverity = selectedSeverity == "All" || alert.severity == selectedSeverity
            val matchesStatus = selectedStatus == "All" || alert.reviewStatus == selectedStatus
            matchesSeverity && matchesStatus
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Status Tabs (Unresolved, All, Resolved)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavySurface, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("UNRESOLVED", "All", "RESOLVED").forEach { st ->
                val isSelected = selectedStatus == st
                val label = when (st) {
                    "UNRESOLVED" -> "Active Alerts (${alerts.count { it.reviewStatus == "UNRESOLVED" }})"
                    "RESOLVED" -> "Resolved (${alerts.count { it.reviewStatus == "RESOLVED" }})"
                    else -> "All History (${alerts.size})"
                }
                Surface(
                    color = if (isSelected) CyberCyanMuted else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedStatus = st }
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Severity Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Severity:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            listOf("All", "CRITICAL", "HIGH", "MEDIUM", "LOW").forEach { sev ->
                val chipColor = when (sev) {
                    "CRITICAL" -> AlertRed
                    "HIGH" -> WarningAmber
                    "MEDIUM" -> ElectricBlueLight
                    "LOW" -> VerifiedGreen
                    else -> CyberCyan
                }
                FilterChip(
                    selected = selectedSeverity == sev,
                    onClick = { selectedSeverity = sev },
                    label = { Text(sev, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = chipColor.copy(alpha = 0.25f),
                        selectedLabelColor = chipColor,
                        containerColor = NavySurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredAlerts.isEmpty()) {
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
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier.size(40.dp)
                    )
                    Text("No alerts match this filter.", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Perimeter surveillance is operating within normal parameters.", color = TextSecondary, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredAlerts, key = { it.id }) { alert ->
                    SecurityAlertCard(
                        alert = alert,
                        onResolve = { onResolveAlert(alert, "RESOLVED") },
                        onAcknowledge = { onResolveAlert(alert, "REVIEWED") },
                        onDelete = { onDeleteAlert(alert) }
                    )
                }
            }
        }
    }
}

@Composable
fun SecurityAlertCard(
    alert: SecurityAlert,
    onResolve: () -> Unit,
    onAcknowledge: () -> Unit,
    onDelete: () -> Unit
) {
    val isUnresolved = alert.reviewStatus == "UNRESOLVED"
    val severityColor = when (alert.severity) {
        "CRITICAL" -> AlertRed
        "HIGH" -> WarningAmber
        "MEDIUM" -> ElectricBlueLight
        else -> VerifiedGreen
    }
    val severityContainer = when (alert.severity) {
        "CRITICAL" -> AlertRedContainer
        "HIGH" -> WarningAmberContainer
        else -> NavySurfaceVariant
    }

    Surface(
        color = NavySurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isUnresolved) severityColor.copy(alpha = 0.6f) else NavyBorder),
        modifier = Modifier.fillMaxWidth()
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
                    Surface(
                        color = severityContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = alert.severity,
                            color = severityColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = alert.alertId,
                        color = CyberCyanBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = alert.formattedTime,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = alert.message,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Place, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(14.dp))
                Text(
                    text = alert.cameraLocation,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = NavyBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isUnresolved) AlertRedContainer else VerifiedGreenContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "Status: ${alert.reviewStatus}",
                        color = if (isUnresolved) AlertRed else VerifiedGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isUnresolved) {
                        OutlinedButton(
                            onClick = onAcknowledge,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Acknowledge", fontSize = 11.sp, color = ElectricBlueLight)
                        }

                        Button(
                            onClick = onResolve,
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("resolve_alert_btn")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
