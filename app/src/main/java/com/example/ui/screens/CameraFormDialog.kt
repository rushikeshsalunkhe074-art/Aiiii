package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.model.SecurityCamera
import com.example.ui.theme.*
import java.util.*

@Composable
fun CameraFormDialog(
    cameraToEdit: SecurityCamera?,
    onDismiss: () -> Unit,
    onSave: (SecurityCamera) -> Unit
) {
    val isEdit = cameraToEdit != null

    var cameraId by remember {
        mutableStateOf(cameraToEdit?.cameraId ?: "CAM-0" + (5 + Random().nextInt(5)))
    }
    var name by remember { mutableStateOf(cameraToEdit?.name ?: "") }
    var location by remember { mutableStateOf(cameraToEdit?.location ?: "") }
    var cameraType by remember { mutableStateOf(cameraToEdit?.cameraType ?: "RTSP Stream") }
    var rtspUrlOrIp by remember {
        mutableStateOf(cameraToEdit?.rtspUrlOrIp ?: "rtsp://stream.security.internal:554/ch01")
    }

    var validationError by remember { mutableStateOf<String?>(null) }

    val cameraTypes = listOf("RTSP Stream", "IP Camera", "Dome Cam", "Device Camera")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = NavySurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.80f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEdit) "Configure Camera Node" else "Register Security Camera",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Divider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = cameraId,
                        onValueChange = { cameraId = it },
                        label = { Text("Camera ID") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Camera Name *") },
                        placeholder = { Text("e.g. North Gate Inspection Post") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("camera_name_input")
                    )

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Physical Location / Sector *") },
                        placeholder = { Text("e.g. Perimeter Fence B4") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Camera Type", color = TextSecondary, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cameraTypes.forEach { type ->
                            FilterChip(
                                selected = cameraType == type,
                                onClick = { cameraType = type },
                                label = { Text(type, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyanMuted,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = rtspUrlOrIp,
                        onValueChange = { rtspUrlOrIp = it },
                        label = { Text("Secure RTSP / IP Stream URI") },
                        placeholder = { Text("rtsp://admin:***@192.168.1.1:554/live") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = NavyBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Stream passwords and tokens are hashed with Android KeyStore encryption before transmission.",
                            color = TextMuted,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    if (validationError != null) {
                        Text(text = validationError ?: "", color = AlertRed, fontSize = 12.sp)
                    }
                }

                Divider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank() || location.isBlank()) {
                                validationError = "Camera name and location are required."
                                return@Button
                            }
                            val updated = (cameraToEdit ?: SecurityCamera(
                                cameraId = cameraId.trim(),
                                name = name.trim(),
                                location = location.trim(),
                                cameraType = cameraType,
                                rtspUrlOrIp = rtspUrlOrIp.trim(),
                                status = "ONLINE",
                                isMonitoringEnabled = true,
                                latencyMs = 20
                            )).copy(
                                cameraId = cameraId.trim(),
                                name = name.trim(),
                                location = location.trim(),
                                cameraType = cameraType,
                                rtspUrlOrIp = rtspUrlOrIp.trim()
                            )
                            onSave(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black),
                        modifier = Modifier.testTag("save_camera_button")
                    ) {
                        Text(if (isEdit) "Save Settings" else "Add Camera", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
