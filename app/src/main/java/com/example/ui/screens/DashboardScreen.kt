package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen

@Composable
fun DashboardScreen(
    employees: List<Employee>,
    cameras: List<SecurityCamera>,
    visitorEvents: List<VisitorEvent>,
    alerts: List<SecurityAlert>,
    onNavigate: (AppScreen) -> Unit,
    onInspectEvent: (VisitorEvent) -> Unit,
    onInspectAlert: (SecurityAlert) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeEmpCount = employees.count { it.status == "ACTIVE" }
    val onlineCamCount = cameras.count { it.status == "ONLINE" }
    val unknownEventsCount = visitorEvents.count { it.verificationStatus != "VERIFIED_EMPLOYEE" }
    val unresolvedAlerts = alerts.count { it.reviewStatus == "UNRESOLVED" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // System Status Banner
        item {
            Surface(
                color = NavyCard,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(VerifiedGreen)
                        )
                        Column {
                            Text(
                                text = "SYSTEM SURVEILLANCE ACTIVE",
                                color = VerifiedGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "AI Person Detection & Verification Online",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = { onNavigate(AppScreen.LIVE_MONITORING) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = NavySurfaceVariant,
                            contentColor = CyberCyanBright
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("dashboard_live_feed_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Live Feed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Overview Cards Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricOverviewCard(
                        title = "Registered Employees",
                        value = "${employees.size}",
                        subtext = "$activeEmpCount Active Enrolled",
                        icon = Icons.Default.Badge,
                        accentColor = CyberCyan,
                        onClick = { onNavigate(AppScreen.EMPLOYEE_MANAGEMENT) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricOverviewCard(
                        title = "Security Cameras",
                        value = "$onlineCamCount / ${cameras.size}",
                        subtext = "Online Streams",
                        icon = Icons.Default.CameraIndoor,
                        accentColor = VerifiedGreen,
                        onClick = { onNavigate(AppScreen.CAMERA_MANAGEMENT) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricOverviewCard(
                        title = "Unknown Visitors",
                        value = "$unknownEventsCount",
                        subtext = "${visitorEvents.count { it.reviewStatus == "PENDING" }} Pending Review",
                        icon = Icons.Default.PersonSearch,
                        accentColor = WarningAmber,
                        onClick = { onNavigate(AppScreen.UNKNOWN_VISITORS) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricOverviewCard(
                        title = "Security Alerts",
                        value = "$unresolvedAlerts",
                        subtext = "${alerts.count { it.severity == "CRITICAL" }} Critical Incidents",
                        icon = Icons.Default.Warning,
                        accentColor = AlertRed,
                        onClick = { onNavigate(AppScreen.SECURITY_ALERTS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Live Camera Preview Teaser
        item {
            Surface(
                color = NavySurface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(AppScreen.LIVE_MONITORING) }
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
                            Icon(
                                imageVector = Icons.Default.Sensors,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "MONITORED CAMERA MATRIX",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "View All (${cameras.size}) →",
                            color = CyberCyanBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mini camera list
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        cameras.take(3).forEach { cam ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(NavySurfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (cam.status == "ONLINE") VerifiedGreen else AlertRed)
                                    )
                                    Column {
                                        Text(
                                            text = cam.name,
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${cam.location} • ${cam.cameraType}",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Surface(
                                    color = if (cam.isMonitoringEnabled) VerifiedGreenContainer else AlertRedContainer,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (cam.isMonitoringEnabled) "${cam.latencyMs}ms" else "PAUSED",
                                        color = if (cam.isMonitoringEnabled) VerifiedGreen else AlertRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Detection Activity
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT DETECTION ACTIVITY",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                TextButton(
                    onClick = { onNavigate(AppScreen.UNKNOWN_VISITORS) },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("All Logs →", color = CyberCyanBright, fontSize = 12.sp)
                }
            }
        }

        if (visitorEvents.isEmpty()) {
            item {
                Surface(
                    color = NavySurface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No recent detection events logged.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(visitorEvents.take(5)) { event ->
                RecentEventRow(
                    event = event,
                    onClick = { onInspectEvent(event) }
                )
            }
        }
    }
}

@Composable
fun MetricOverviewCard(
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NavySurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtext,
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun RecentEventRow(
    event: VisitorEvent,
    onClick: () -> Unit
) {
    val isVerified = event.verificationStatus == "VERIFIED_EMPLOYEE"
    val isUncertain = event.verificationStatus == "UNCERTAIN_MATCH"
    val badgeColor = if (isVerified) VerifiedGreen else if (isUncertain) WarningAmber else AlertRed
    val badgeContainer = if (isVerified) VerifiedGreenContainer else if (isUncertain) WarningAmberContainer else AlertRedContainer

    Surface(
        color = NavySurface,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isVerified) Icons.Default.VerifiedUser else Icons.Default.Person,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = event.eventId,
                        color = CyberCyanBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = event.formattedDate.substringAfter(" "),
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = if (isVerified) event.matchedEmployeeName ?: "Authorized Employee" else "Unknown / Unverified Person",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${event.cameraName} • ${event.cameraLocation}",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1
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
    }
}
