package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditLog
import com.example.ui.theme.*

@Composable
fun SettingsPrivacyScreen(
    userRole: String,
    retentionDays: Int,
    auditLogs: List<AuditLog>,
    demoModeActive: Boolean,
    onRoleChange: (String) -> Unit,
    onRetentionChange: (Int) -> Unit,
    onPurgeRecords: () -> Unit,
    onDemoModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("SETTINGS") } // "SETTINGS" or "AUDIT_LOGS"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top Sub-tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavySurface, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("SETTINGS" to "Security & Privacy", "AUDIT_LOGS" to "Audit Trail (${auditLogs.size})").forEach { (tabId, label) ->
                val isSelected = selectedTab == tabId
                Surface(
                    color = if (isSelected) CyberCyanMuted else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = tabId }
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == "SETTINGS") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Role-Based Permissions
                Surface(
                    color = NavySurface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CyberCyan)
                            Text("ROLE-BASED ACCESS CONTROL", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Active security privileges:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        listOf(
                            "Administrator" to "Full Access (Enroll, Edit, Delete, Configure)",
                            "Security Staff" to "Monitoring, Verification & Incident Review",
                            "Read-only Viewer" to "View Dashboard & Incident Reports"
                        ).forEach { (role, desc) ->
                            val isSelected = userRole == role
                            Surface(
                                color = if (isSelected) NavySurfaceVariant else NavyCard,
                                shape = RoundedCornerShape(8.dp),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, CyberCyan) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { onRoleChange(role) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(role, color = if (isSelected) CyberCyanBright else TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(desc, color = TextSecondary, fontSize = 11.sp)
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Data Retention & Auto-Purge
                Surface(
                    color = NavySurface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AutoDelete, contentDescription = null, tint = WarningAmber)
                            Text("INCIDENT & IMAGE RETENTION POLICY", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Configured retention period for detected person snapshots and event metadata:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(7, 30, 90, 365).forEach { days ->
                                FilterChip(
                                    selected = retentionDays == days,
                                    onClick = { onRetentionChange(days) },
                                    label = { Text("$days Days", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = WarningAmberContainer,
                                        selectedLabelColor = WarningAmber
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onPurgeRecords,
                            colors = ButtonDefaults.buttonColors(containerColor = AlertRedContainer, contentColor = AlertRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("purge_records_btn")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Purge Records Older Than $retentionDays Days", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Privacy, Biometric Consent & Compliance Card
                Surface(
                    color = NavySurface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Gavel, contentDescription = null, tint = VerifiedGreen)
                            Text("LEGAL & BIOMETRIC COMPLIANCE", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ComplianceBullet("1. Non-Criminalization Policy: An unverified visitor is simply someone not currently found in the employee directory; never labeled as a threat.")
                            ComplianceBullet("2. Mandatory Human Verification: Automated facial similarity is an aid; human operators verify all access control anomalies.")
                            ComplianceBullet("3. Data Minimization & Encryption: Enrolled face feature vectors are hashed; raw video frames stay in local encrypted storage.")
                        }
                    }
                }

                // Demo Mode Toggle
                Surface(
                    color = NavySurface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hardware Simulation Demo Mode", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Simulates RTSP surveillance feeds when external physical IP cameras are unavailable.", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = demoModeActive,
                            onCheckedChange = onDemoModeChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CyberCyan
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        } else {
            // Audit Logs List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(auditLogs, key = { it.id }) { log ->
                    AuditLogRow(log = log)
                }
            }
        }
    }
}

@Composable
fun ComplianceBullet(text: String) {
    Text(
        text = text,
        color = TextSecondary,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
}

@Composable
fun AuditLogRow(log: AuditLog) {
    Surface(
        color = NavySurface,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(log.action, color = CyberCyanBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(log.formattedTime, color = TextMuted, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(log.details, color = TextPrimary, fontSize = 12.sp)
            Text("Actor: ${log.actor}", color = TextSecondary, fontSize = 10.sp)
        }
    }
}
