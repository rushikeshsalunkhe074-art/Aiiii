package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: String,
    val fullName: String,
    val photoUri: String = "",
    val department: String,
    val jobTitle: String,
    val phoneNumber: String,
    val email: String,
    val joiningDate: String,
    val officeLocation: String,
    val status: String = "ACTIVE", // "ACTIVE", "INACTIVE"
    val authorizedAreas: String = "Main Entrance, Cafeteria",
    val notes: String = "",
    val biometricHash: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_cameras")
data class SecurityCamera(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cameraId: String,
    val name: String,
    val location: String,
    val cameraType: String = "RTSP Stream", // "RTSP Stream", "IP Camera", "Device Camera", "Dome Cam"
    val rtspUrlOrIp: String = "rtsp://admin:***@192.168.1.100:554/live",
    val status: String = "ONLINE", // "ONLINE", "OFFLINE", "CONNECTING"
    val isMonitoringEnabled: Boolean = true,
    val lastConnectedTime: String = "Just now",
    val latencyMs: Int = 24
)

@Entity(tableName = "visitor_events")
data class VisitorEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: String,
    val photoUri: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String,
    val cameraName: String,
    val cameraLocation: String,
    val verificationStatus: String = "UNVERIFIED_PERSON", // "VERIFIED_EMPLOYEE", "UNVERIFIED_PERSON", "UNCERTAIN_MATCH", "FACE_OBSCURED"
    val matchedEmployeeName: String? = null,
    val matchedEmployeeId: String? = null,
    val confidenceScore: Float = 0.0f,
    val reviewStatus: String = "PENDING", // "PENDING", "REVIEWED", "RESOLVED"
    val securityComments: String = "",
    val incidentRefNumber: String = "",
    val isAlertTriggered: Boolean = true
)

@Entity(tableName = "security_alerts")
data class SecurityAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alertId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val formattedTime: String,
    val cameraLocation: String,
    val severity: String = "HIGH", // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    val message: String,
    val type: String = "UNKNOWN_VISITOR", // "UNKNOWN_VISITOR", "CAMERA_DISCONNECT", "RESTRICTED_ACCESS", "SYSTEM"
    val reviewStatus: String = "UNRESOLVED", // "UNRESOLVED", "REVIEWED", "RESOLVED"
    val visitorEventId: String? = null
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val formattedTime: String,
    val action: String,
    val actor: String = "SecAdmin (Chief Officer)",
    val details: String
)
