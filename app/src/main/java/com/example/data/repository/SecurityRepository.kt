package com.example.data.repository

import com.example.data.local.SecurityDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class SecurityRepository(private val db: SecurityDatabase) {
    val allEmployees: Flow<List<Employee>> = db.employeeDao().getAllEmployees()
    val allCameras: Flow<List<SecurityCamera>> = db.securityCameraDao().getAllCameras()
    val allEvents: Flow<List<VisitorEvent>> = db.visitorEventDao().getAllVisitorEvents()
    val allAlerts: Flow<List<SecurityAlert>> = db.securityAlertDao().getAllAlerts()
    val allLogs: Flow<List<AuditLog>> = db.auditLogDao().getAllLogs()
    val activeEmployeeCount: Flow<Int> = db.employeeDao().getActiveEmployeeCount()
    val unknownVisitorCount: Flow<Int> = db.visitorEventDao().getUnknownVisitorCount()
    val activeAlertCount: Flow<Int> = db.securityAlertDao().getActiveAlertCount()

    suspend fun addEmployee(employee: Employee): Long {
        val id = db.employeeDao().insertEmployee(employee)
        logAction("EMPLOYEE_ENROLLED", "Enrolled employee ${employee.fullName} (${employee.employeeId}) in ${employee.department}")
        return id
    }

    suspend fun updateEmployee(employee: Employee) {
        db.employeeDao().updateEmployee(employee)
        logAction("EMPLOYEE_UPDATED", "Updated employee record ${employee.fullName} (${employee.employeeId})")
    }

    suspend fun deleteEmployee(employee: Employee) {
        db.employeeDao().deleteEmployee(employee)
        logAction("EMPLOYEE_DELETED", "Removed employee record ${employee.fullName} (${employee.employeeId})")
    }

    suspend fun addCamera(camera: SecurityCamera): Long {
        val id = db.securityCameraDao().insertCamera(camera)
        logAction("CAMERA_ADDED", "Registered camera ${camera.name} (${camera.cameraId}) at ${camera.location}")
        return id
    }

    suspend fun updateCamera(camera: SecurityCamera) {
        db.securityCameraDao().updateCamera(camera)
        logAction("CAMERA_CONFIG_UPDATED", "Updated settings for ${camera.name}")
    }

    suspend fun toggleCameraMonitoring(cameraId: Long, enabled: Boolean) {
        db.securityCameraDao().setMonitoringEnabled(cameraId, enabled)
        logAction("MONITORING_TOGGLED", "Camera ID $cameraId monitoring set to $enabled")
    }

    suspend fun updateCameraStatus(cameraId: Long, status: String, latency: Int) {
        db.securityCameraDao().updateStatus(cameraId, status, latency)
    }

    suspend fun deleteCamera(camera: SecurityCamera) {
        db.securityCameraDao().deleteCamera(camera)
        logAction("CAMERA_DELETED", "Removed camera ${camera.name}")
    }

    suspend fun recordVisitorEvent(event: VisitorEvent): Long {
        val id = db.visitorEventDao().insertEvent(event)
        if (event.isAlertTriggered && event.verificationStatus != "VERIFIED_EMPLOYEE") {
            val alert = SecurityAlert(
                alertId = "ALT-" + (1000 + Random().nextInt(9000)),
                timestamp = System.currentTimeMillis(),
                formattedTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                cameraLocation = event.cameraLocation,
                severity = if (event.cameraLocation.contains("Server", ignoreCase = true) || event.cameraLocation.contains("Lab", ignoreCase = true)) "CRITICAL" else "HIGH",
                message = "Unverified individual detected at ${event.cameraName} (${event.cameraLocation}). Verification state: ${event.verificationStatus}.",
                type = "UNKNOWN_VISITOR",
                reviewStatus = "UNRESOLVED",
                visitorEventId = event.eventId
            )
            db.securityAlertDao().insertAlert(alert)
        }
        logAction("DETECTION_EVENT", "Event ${event.eventId} recorded at ${event.cameraName}: ${event.verificationStatus}")
        return id
    }

    suspend fun updateEventReview(event: VisitorEvent) {
        db.visitorEventDao().updateEvent(event)
        logAction("EVENT_REVIEWED", "Event ${event.eventId} status updated to ${event.reviewStatus}")
    }

    suspend fun deleteEvent(event: VisitorEvent) {
        db.visitorEventDao().deleteEvent(event)
        logAction("EVENT_DELETED", "Deleted visitor record ${event.eventId}")
    }

    suspend fun updateAlertStatus(alertId: Long, status: String) {
        db.securityAlertDao().updateAlertStatus(alertId, status)
        logAction("ALERT_STATUS_CHANGED", "Alert ID $alertId marked as $status")
    }

    suspend fun deleteAlert(alert: SecurityAlert) {
        db.securityAlertDao().deleteAlert(alert)
        logAction("ALERT_DELETED", "Alert ${alert.alertId} deleted")
    }

    suspend fun purgeOldRecords(days: Int): Int {
        val cutoff = System.currentTimeMillis() - (days.toLong() * 24 * 60 * 60 * 1000)
        val purged = db.visitorEventDao().purgeOlderThan(cutoff)
        logAction("DATA_RETENTION_PURGE", "Purged $purged visitor records older than $days days per retention policy")
        return purged
    }

    suspend fun logAction(action: String, details: String, actor: String = "SecAdmin (Chief Officer)") {
        val now = System.currentTimeMillis()
        val timeStr = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault()).format(Date(now))
        db.auditLogDao().insertLog(
            AuditLog(
                timestamp = now,
                formattedTime = timeStr,
                action = action,
                actor = actor,
                details = details
            )
        )
    }

    suspend fun checkAndSeedInitialData() {
        val count = db.employeeDao().getEmployeeByEmpId("EMP-1042")
        if (count == null) {
            seedDatabase()
        }
    }

    private suspend fun seedDatabase() {
        val now = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        val initialEmployees = listOf(
            Employee(
                employeeId = "EMP-1042",
                fullName = "Dr. Elena Rostova",
                department = "Engineering & AI",
                jobTitle = "Chief AI Architect",
                phoneNumber = "+1 (555) 234-8901",
                email = "elena.rostova@safetech.org",
                joiningDate = "2023-03-15",
                officeLocation = "HQ - Floor 4 (R&D)",
                status = "ACTIVE",
                authorizedAreas = "All Floors, Server Room, R&D Lab, Executive Wing",
                notes = "Authorized for level 4 biometric clearance and AI camera test systems."
            ),
            Employee(
                employeeId = "EMP-1055",
                fullName = "Marcus Vance",
                department = "Operations & Security",
                jobTitle = "Director of Physical Security",
                phoneNumber = "+1 (555) 456-7890",
                email = "marcus.vance@safetech.org",
                joiningDate = "2022-08-01",
                officeLocation = "HQ - Control Center (B1)",
                status = "ACTIVE",
                authorizedAreas = "Security Control, Main Gates, Server Room, Loading Docks",
                notes = "Incident Response Lead and Master Keyholder."
            ),
            Employee(
                employeeId = "EMP-1089",
                fullName = "Sarah Jenkins",
                department = "Human Resources",
                jobTitle = "HR Compliance Manager",
                phoneNumber = "+1 (555) 345-6712",
                email = "sarah.jenkins@safetech.org",
                joiningDate = "2024-01-10",
                officeLocation = "HQ - Floor 2",
                status = "ACTIVE",
                authorizedAreas = "Main Entrance, HR Wing, Executive Floor",
                notes = "Oversees workplace compliance and visitor credential audits."
            ),
            Employee(
                employeeId = "EMP-1104",
                fullName = "David Chen",
                department = "Logistics & Supply",
                jobTitle = "Warehouse Supervisor",
                phoneNumber = "+1 (555) 789-0123",
                email = "david.chen@safetech.org",
                joiningDate = "2023-11-20",
                officeLocation = "Warehouse Bay 4",
                status = "ACTIVE",
                authorizedAreas = "Loading Dock, Storage A/B, Main Gate",
                notes = "Shift hours 06:00 - 18:00."
            ),
            Employee(
                employeeId = "EMP-1120",
                fullName = "Amara Okafor",
                department = "Finance & Legal",
                jobTitle = "Senior Legal Counsel",
                phoneNumber = "+1 (555) 890-2345",
                email = "amara.okafor@safetech.org",
                joiningDate = "2024-05-18",
                officeLocation = "HQ - Floor 3",
                status = "ACTIVE",
                authorizedAreas = "Main Entrance, Legal Wing, Executive Floor",
                notes = "Biometric data privacy officer."
            ),
            Employee(
                employeeId = "EMP-0982",
                fullName = "Robert Lang",
                department = "Engineering",
                jobTitle = "Former Systems Engineer",
                phoneNumber = "+1 (555) 901-3456",
                email = "robert.l@former-contractor.org",
                joiningDate = "2021-06-12",
                officeLocation = "HQ - Floor 4",
                status = "INACTIVE",
                authorizedAreas = "None (Revoked)",
                notes = "Contract concluded. Access privileges deactivated on record."
            )
        )
        db.employeeDao().insertAll(initialEmployees)

        val initialCameras = listOf(
            SecurityCamera(
                cameraId = "CAM-01",
                name = "Main Entrance Gate A",
                location = "HQ Main Lobby / Turnstiles",
                cameraType = "RTSP Stream",
                rtspUrlOrIp = "rtsp://camera01.hq.internal:554/ch01_main",
                status = "ONLINE",
                isMonitoringEnabled = true,
                latencyMs = 18
            ),
            SecurityCamera(
                cameraId = "CAM-02",
                name = "Restricted Server Vault",
                location = "HQ Basement Level B2 - Datacenter",
                cameraType = "IP Camera",
                rtspUrlOrIp = "rtsp://camera02.datacenter.internal:554/stream",
                status = "ONLINE",
                isMonitoringEnabled = true,
                latencyMs = 14
            ),
            SecurityCamera(
                cameraId = "CAM-03",
                name = "R&D Lab Entry Corridor",
                location = "HQ Floor 4 - High Security Zone",
                cameraType = "RTSP Stream",
                rtspUrlOrIp = "rtsp://camera03.rdlab.internal:554/h265",
                status = "ONLINE",
                isMonitoringEnabled = true,
                latencyMs = 26
            ),
            SecurityCamera(
                cameraId = "CAM-04",
                name = "Logistics Loading Bay 4",
                location = "East Warehouse - Gate 4",
                cameraType = "Dome Cam",
                rtspUrlOrIp = "rtsp://camera04.warehouse.internal:554/live",
                status = "ONLINE",
                isMonitoringEnabled = true,
                latencyMs = 38
            ),
            SecurityCamera(
                cameraId = "CAM-05",
                name = "Device Front/Back Sensor",
                location = "Security Patrol Handheld Unit",
                cameraType = "Device Camera",
                rtspUrlOrIp = "internal://android.hardware.camera2",
                status = "ONLINE",
                isMonitoringEnabled = true,
                latencyMs = 4
            )
        )
        db.securityCameraDao().insertAll(initialCameras)

        val initialEvents = listOf(
            VisitorEvent(
                eventId = "EVT-2026-9041",
                timestamp = now - 1800000,
                formattedDate = dateFormat.format(Date(now - 1800000)),
                cameraName = "Main Entrance Gate A",
                cameraLocation = "HQ Main Lobby / Turnstiles",
                verificationStatus = "UNVERIFIED_PERSON",
                matchedEmployeeName = null,
                confidenceScore = 0.28f,
                reviewStatus = "PENDING",
                securityComments = "Visitor entered behind an employee badge-in. Reception alerted for manual guest badge check.",
                incidentRefNumber = "INC-881",
                isAlertTriggered = true
            ),
            VisitorEvent(
                eventId = "EVT-2026-8994",
                timestamp = now - 5400000,
                formattedDate = dateFormat.format(Date(now - 5400000)),
                cameraName = "Restricted Server Vault",
                cameraLocation = "HQ Basement Level B2 - Datacenter",
                verificationStatus = "UNVERIFIED_PERSON",
                matchedEmployeeName = null,
                confidenceScore = 0.15f,
                reviewStatus = "REVIEWED",
                securityComments = "HVAC contractor authorized for air filtration service. Verified against guest manifest by SecAdmin.",
                incidentRefNumber = "INC-879",
                isAlertTriggered = true
            ),
            VisitorEvent(
                eventId = "EVT-2026-8950",
                timestamp = now - 10800000,
                formattedDate = dateFormat.format(Date(now - 10800000)),
                cameraName = "R&D Lab Entry Corridor",
                cameraLocation = "HQ Floor 4 - High Security Zone",
                verificationStatus = "VERIFIED_EMPLOYEE",
                matchedEmployeeName = "Dr. Elena Rostova",
                matchedEmployeeId = "EMP-1042",
                confidenceScore = 0.96f,
                reviewStatus = "RESOLVED",
                securityComments = "Regular authorized morning entry confirmed via biometric match.",
                incidentRefNumber = "LOG-409",
                isAlertTriggered = false
            ),
            VisitorEvent(
                eventId = "EVT-2026-8871",
                timestamp = now - 18000000,
                formattedDate = dateFormat.format(Date(now - 18000000)),
                cameraName = "Logistics Loading Bay 4",
                cameraLocation = "East Warehouse - Gate 4",
                verificationStatus = "UNCERTAIN_MATCH",
                matchedEmployeeName = "David Chen (Suspected)",
                matchedEmployeeId = "EMP-1104",
                confidenceScore = 0.61f,
                reviewStatus = "RESOLVED",
                securityComments = "Partial face obstruction due to safety hardhat and dust mask. Confirmed on intercom.",
                incidentRefNumber = "INC-874",
                isAlertTriggered = true
            )
        )
        db.visitorEventDao().insertAll(initialEvents)

        val initialAlerts = listOf(
            SecurityAlert(
                alertId = "ALT-9041",
                timestamp = now - 1800000,
                formattedTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now - 1800000)),
                cameraLocation = "HQ Main Lobby / Turnstiles",
                severity = "HIGH",
                message = "Unverified individual entered through Gate A without enrolled badge match. Human verification queued.",
                type = "UNKNOWN_VISITOR",
                reviewStatus = "UNRESOLVED",
                visitorEventId = "EVT-2026-9041"
            ),
            SecurityAlert(
                alertId = "ALT-8994",
                timestamp = now - 5400000,
                formattedTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now - 5400000)),
                cameraLocation = "HQ Basement Level B2 - Datacenter",
                severity = "CRITICAL",
                message = "Detection in restricted datacenter perimeter. Contractor verification logged.",
                type = "RESTRICTED_ACCESS",
                reviewStatus = "REVIEWED",
                visitorEventId = "EVT-2026-8994"
            ),
            SecurityAlert(
                alertId = "ALT-8812",
                timestamp = now - 43200000,
                formattedTime = "Yesterday 21:14",
                cameraLocation = "East Warehouse - Gate 4",
                severity = "MEDIUM",
                message = "Uncertain match verification event recorded during night shift.",
                type = "UNKNOWN_VISITOR",
                reviewStatus = "RESOLVED",
                visitorEventId = "EVT-2026-8871"
            )
        )
        db.securityAlertDao().insertAll(initialAlerts)

        val initialLogs = listOf(
            AuditLog(
                timestamp = now - 86400000,
                formattedTime = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault()).format(Date(now - 86400000)),
                action = "SYSTEM_INITIALIZED",
                actor = "Root Security Officer",
                details = "AI SafetyCam Enterprise Core started with encrypted SQLite store and camera discovery."
            ),
            AuditLog(
                timestamp = now - 3600000,
                formattedTime = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault()).format(Date(now - 3600000)),
                action = "ADMIN_LOGIN",
                actor = "SecAdmin (Chief Officer)",
                details = "Session authenticated with biometrics and master credentials."
            )
        )
        db.auditLogDao().insertAll(initialLogs)
    }
}
