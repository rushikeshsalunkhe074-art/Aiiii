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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SecurityCamera
import com.example.ui.theme.*

@Composable
fun CameraManagementScreen(
    cameras: List<SecurityCamera>,
    onAddCamera: () -> Unit,
    onEditCamera: (SecurityCamera) -> Unit,
    onTestConnection: (SecurityCamera) -> Unit,
    onToggleMonitoring: (cameraId: Long, enabled: Boolean) -> Unit,
    onDeleteCamera: (SecurityCamera) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddCamera,
                containerColor = CyberCyan,
                contentColor = Color.Black,
                modifier = Modifier.testTag("add_camera_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Register New Camera")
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

            // Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REGISTERED SURVEILLANCE STREAMS (${cameras.size})",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "${cameras.count { it.status == "ONLINE" }} Active Feeds",
                    color = VerifiedGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cameras, key = { it.id }) { cam ->
                    CameraCard(
                        camera = cam,
                        onEdit = { onEditCamera(cam) },
                        onTest = { onTestConnection(cam) },
                        onToggle = { onToggleMonitoring(cam.id, !cam.isMonitoringEnabled) },
                        onDelete = { onDeleteCamera(cam) }
                    )
                }
            }
        }
    }
}

@Composable
fun CameraCard(
    camera: SecurityCamera,
    onEdit: () -> Unit,
    onTest: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val isOnline = camera.status == "ONLINE"

    Surface(
        color = NavySurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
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
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isOnline) VerifiedGreen else AlertRed)
                    )
                    Text(
                        text = camera.name,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = if (isOnline) VerifiedGreenContainer else AlertRedContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isOnline) "ONLINE • ${camera.latencyMs}ms" else "OFFLINE",
                        color = if (isOnline) VerifiedGreen else AlertRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "📍 ${camera.location} • Type: ${camera.cameraType}",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Text(
                text = "Endpoint: ${camera.rtspUrlOrIp.take(45)}...",
                color = TextMuted,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = NavyBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Switch(
                        checked = camera.isMonitoringEnabled,
                        onCheckedChange = { onToggle() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CyberCyan,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = NavySurfaceVariant
                        )
                    )
                    Text(
                        text = if (camera.isMonitoringEnabled) "Monitoring ON" else "Monitoring OFF",
                        color = if (camera.isMonitoringEnabled) CyberCyanBright else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalButton(
                        onClick = onTest,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = NavySurfaceVariant,
                            contentColor = CyberCyanBright
                        )
                    ) {
                        Icon(Icons.Default.Sensors, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Ping", fontSize = 11.sp)
                    }

                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Settings, contentDescription = "Edit Camera", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove Camera", tint = AlertRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
