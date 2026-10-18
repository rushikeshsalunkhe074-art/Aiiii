package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SecurityDatabase
import com.example.data.model.*
import com.example.data.repository.SecurityRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppScreen(val title: String) {
    LOGIN("Admin Authentication"),
    DASHBOARD("Security Dashboard"),
    EMPLOYEE_MANAGEMENT("Employee Directory"),
    LIVE_MONITORING("Live AI Camera Feed"),
    UNKNOWN_VISITORS("Unknown Visitor Records"),
    SECURITY_ALERTS("Active Security Alerts"),
    CAMERA_MANAGEMENT("Camera Systems"),
    REPORTS_ANALYTICS("Analytics & Incident Reports"),
    SETTINGS_PRIVACY("Settings & Compliance")
}

data class SimulatedDetection(
    val id: String,
    val x: Float, // 0.0 to 1.0
    val y: Float,
    val width: Float,
    val height: Float,
    val label: String,
    val subLabel: String,
    val confidence: Float,
    val status: String // "VERIFIED", "UNVERIFIED", "UNCERTAIN"
)

class SecurityViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SecurityRepository

    init {
        val db = SecurityDatabase.getDatabase(application)
        repository = SecurityRepository(db)
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }
    }

    // Navigation and Session
    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _screenHistory = mutableListOf<AppScreen>()

    private val _isAuthenticated = MutableStateFlow(true)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _userRole = MutableStateFlow("Administrator")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _currentUserName = MutableStateFlow("Major R. Sterling (Chief SecOps)")
    val currentUserName: StateFlow<String> = _currentUserName.asStateFlow()

    // Data streams
    val employees: StateFlow<List<Employee>> = repository.allEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cameras: StateFlow<List<SecurityCamera>> = repository.allCameras
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visitorEvents: StateFlow<List<VisitorEvent>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val securityAlerts: StateFlow<List<SecurityAlert>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Camera for Live Monitoring
    private val _selectedCamera = MutableStateFlow<SecurityCamera?>(null)
    val selectedCamera: StateFlow<SecurityCamera?> = _selectedCamera.asStateFlow()

    private val _isLiveMonitoringActive = MutableStateFlow(true)
    val isLiveMonitoringActive: StateFlow<Boolean> = _isLiveMonitoringActive.asStateFlow()

    // Active AI Detections in Camera Feed
    private val _activeDetections = MutableStateFlow<List<SimulatedDetection>>(
        listOf(
            SimulatedDetection(
                id = "det-1",
                x = 0.22f,
                y = 0.18f,
                width = 0.36f,
                height = 0.62f,
                label = "VERIFIED EMPLOYEE",
                subLabel = "Dr. Elena Rostova (EMP-1042)",
                confidence = 0.94f,
                status = "VERIFIED"
            )
        )
    )
    val activeDetections: StateFlow<List<SimulatedDetection>> = _activeDetections.asStateFlow()

    // UI Dialog & Filter States
    private val _selectedEmployee = MutableStateFlow<Employee?>(null)
    val selectedEmployee: StateFlow<Employee?> = _selectedEmployee.asStateFlow()

    private val _isEmployeeFormOpen = MutableStateFlow(false)
    val isEmployeeFormOpen: StateFlow<Boolean> = _isEmployeeFormOpen.asStateFlow()

    private val _employeeToEdit = MutableStateFlow<Employee?>(null)
    val employeeToEdit: StateFlow<Employee?> = _employeeToEdit.asStateFlow()

    private val _selectedVisitorEvent = MutableStateFlow<VisitorEvent?>(null)
    val selectedVisitorEvent: StateFlow<VisitorEvent?> = _selectedVisitorEvent.asStateFlow()

    private val _isCameraFormOpen = MutableStateFlow(false)
    val isCameraFormOpen: StateFlow<Boolean> = _isCameraFormOpen.asStateFlow()

    private val _cameraToEdit = MutableStateFlow<SecurityCamera?>(null)
    val cameraToEdit: StateFlow<SecurityCamera?> = _cameraToEdit.asStateFlow()

    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    // Settings
    private val _retentionDays = MutableStateFlow(30)
    val retentionDays: StateFlow<Int> = _retentionDays.asStateFlow()

    private val _biometricNoticeAcknowledged = MutableStateFlow(true)
    val biometricNoticeAcknowledged: StateFlow<Boolean> = _biometricNoticeAcknowledged.asStateFlow()

    private val _demoModeActive = MutableStateFlow(true)
    val demoModeActive: StateFlow<Boolean> = _demoModeActive.asStateFlow()

    // Auto-select first camera once loaded
    init {
        viewModelScope.launch {
            cameras.collect { list ->
                if (_selectedCamera.value == null && list.isNotEmpty()) {
                    _selectedCamera.value = list.first()
                }
            }
        }
        // Periodic heartbeat for live camera ping & simulated telemetry
        viewModelScope.launch {
            while (true) {
                delay(8000)
                if (_isLiveMonitoringActive.value) {
                    cycleSimulatedDetection()
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (_currentScreen.value != screen) {
            _screenHistory.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun handleBack(): Boolean {
        if (_selectedEmployee.value != null) {
            _selectedEmployee.value = null
            return true
        }
        if (_isEmployeeFormOpen.value) {
            _isEmployeeFormOpen.value = false
            return true
        }
        if (_selectedVisitorEvent.value != null) {
            _selectedVisitorEvent.value = null
            return true
        }
        if (_isCameraFormOpen.value) {
            _isCameraFormOpen.value = false
            return true
        }
        if (_screenHistory.isNotEmpty()) {
            _currentScreen.value = _screenHistory.removeAt(_screenHistory.lastIndex)
            return true
        }
        if (_currentScreen.value != AppScreen.DASHBOARD) {
            _currentScreen.value = AppScreen.DASHBOARD
            return true
        }
        return false
    }

    fun login(role: String, name: String) {
        _isAuthenticated.value = true
        _userRole.value = role
        _currentUserName.value = name
        viewModelScope.launch {
            repository.logAction("ADMIN_LOGIN", "Authenticated as $name ($role)")
        }
        navigateTo(AppScreen.DASHBOARD)
        showNotification("Welcome back, $name ($role)")
    }

    fun logout() {
        viewModelScope.launch {
            repository.logAction("ADMIN_LOGOUT", "User ${_currentUserName.value} logged out")
        }
        _isAuthenticated.value = false
        _currentScreen.value = AppScreen.LOGIN
        _screenHistory.clear()
    }

    fun selectCamera(camera: SecurityCamera) {
        _selectedCamera.value = camera
        cycleSimulatedDetection()
    }

    fun toggleMonitoring(enabled: Boolean) {
        _isLiveMonitoringActive.value = enabled
        val cam = _selectedCamera.value
        if (cam != null) {
            viewModelScope.launch {
                repository.toggleCameraMonitoring(cam.id, enabled)
            }
        }
        showNotification(if (enabled) "Camera AI person monitoring resumed" else "Monitoring paused by operator")
    }

    fun triggerManualScan() {
        cycleSimulatedDetection()
        showNotification("Manual AI frame inference complete")
    }

    private fun cycleSimulatedDetection() {
        val cam = _selectedCamera.value ?: return
        val rand = Random().nextInt(4)
        when (rand) {
            0 -> {
                // Known employee
                val emp = employees.value.firstOrNull { it.status == "ACTIVE" }
                val name = emp?.fullName ?: "Dr. Elena Rostova"
                val empId = emp?.employeeId ?: "EMP-1042"
                _activeDetections.value = listOf(
                    SimulatedDetection(
                        id = UUID.randomUUID().toString(),
                        x = 0.25f,
                        y = 0.15f,
                        width = 0.38f,
                        height = 0.65f,
                        label = "AUTHORIZED EMPLOYEE",
                        subLabel = "$name ($empId)",
                        confidence = 0.95f,
                        status = "VERIFIED"
                    )
                )
            }
            1 -> {
                // Unknown / unverified person
                _activeDetections.value = listOf(
                    SimulatedDetection(
                        id = UUID.randomUUID().toString(),
                        x = 0.30f,
                        y = 0.20f,
                        width = 0.40f,
                        height = 0.60f,
                        label = "UNKNOWN / UNVERIFIED PERSON",
                        subLabel = "No biometric match in enrolled directory",
                        confidence = 0.88f,
                        status = "UNVERIFIED"
                    )
                )
            }
            2 -> {
                // Uncertain / Verification required
                _activeDetections.value = listOf(
                    SimulatedDetection(
                        id = UUID.randomUUID().toString(),
                        x = 0.28f,
                        y = 0.22f,
                        width = 0.35f,
                        height = 0.58f,
                        label = "VERIFICATION REQUIRED",
                        subLabel = "Low confidence match (58%) - Angle obscured",
                        confidence = 0.58f,
                        status = "UNCERTAIN"
                    )
                )
            }
            else -> {
                // Multiple people
                _activeDetections.value = listOf(
                    SimulatedDetection(
                        id = "det-a",
                        x = 0.12f,
                        y = 0.20f,
                        width = 0.32f,
                        height = 0.60f,
                        label = "AUTHORIZED EMPLOYEE",
                        subLabel = "Marcus Vance (EMP-1055)",
                        confidence = 0.92f,
                        status = "VERIFIED"
                    ),
                    SimulatedDetection(
                        id = "det-b",
                        x = 0.52f,
                        y = 0.18f,
                        width = 0.34f,
                        height = 0.62f,
                        label = "UNKNOWN / UNVERIFIED PERSON",
                        subLabel = "Visitor badge required",
                        confidence = 0.89f,
                        status = "UNVERIFIED"
                    )
                )
            }
        }
    }

    fun captureAndLogEvent() {
        val cam = _selectedCamera.value ?: return
        val now = System.currentTimeMillis()
        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(now))
        val currentDet = _activeDetections.value.firstOrNull { it.status != "VERIFIED" }
            ?: _activeDetections.value.firstOrNull()

        val isUnknown = currentDet?.status == "UNVERIFIED"
        val isUncertain = currentDet?.status == "UNCERTAIN"

        val event = VisitorEvent(
            eventId = "EVT-" + SimpleDateFormat("yyyy", Locale.getDefault()).format(Date()) + "-" + (1000 + Random().nextInt(9000)),
            timestamp = now,
            formattedDate = timeFormat,
            cameraName = cam.name,
            cameraLocation = cam.location,
            verificationStatus = if (isUnknown) "UNVERIFIED_PERSON" else if (isUncertain) "UNCERTAIN_MATCH" else "VERIFIED_EMPLOYEE",
            matchedEmployeeName = if (isUnknown) null else currentDet?.subLabel,
            confidenceScore = currentDet?.confidence ?: 0.75f,
            reviewStatus = "PENDING",
            securityComments = if (isUnknown) "Automated camera detection of unverified individual. Dispatched for human verification." else "Routine camera verification log.",
            incidentRefNumber = "INC-" + (100 + Random().nextInt(900)),
            isAlertTriggered = isUnknown || isUncertain
        )

        viewModelScope.launch {
            repository.recordVisitorEvent(event)
            showNotification("Recorded event ${event.eventId} [${event.verificationStatus}]")
        }
    }

    // Employee Management Actions
    fun openEmployeeDetail(employee: Employee) {
        _selectedEmployee.value = employee
        viewModelScope.launch {
            repository.logAction("EMPLOYEE_VIEWED", "Viewed detailed profile for ${employee.fullName} (${employee.employeeId})")
        }
    }

    fun closeEmployeeDetail() {
        _selectedEmployee.value = null
    }

    fun openEmployeeForm(employee: Employee? = null) {
        _employeeToEdit.value = employee
        _isEmployeeFormOpen.value = true
    }

    fun closeEmployeeForm() {
        _isEmployeeFormOpen.value = false
        _employeeToEdit.value = null
    }

    fun saveEmployee(employee: Employee) {
        viewModelScope.launch {
            if (employee.id == 0L) {
                repository.addEmployee(employee)
                showNotification("Enrolled employee: ${employee.fullName} (${employee.employeeId})")
            } else {
                repository.updateEmployee(employee)
                showNotification("Updated employee: ${employee.fullName}")
            }
            closeEmployeeForm()
        }
    }

    fun toggleEmployeeStatus(employee: Employee) {
        viewModelScope.launch {
            val newStatus = if (employee.status == "ACTIVE") "INACTIVE" else "ACTIVE"
            val updated = employee.copy(status = newStatus)
            repository.updateEmployee(updated)
            showNotification("${employee.fullName} set to $newStatus")
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
            if (_selectedEmployee.value?.id == employee.id) {
                _selectedEmployee.value = null
            }
            showNotification("Deleted employee: ${employee.fullName}")
        }
    }

    // Visitor Event Actions
    fun openVisitorDetail(event: VisitorEvent) {
        _selectedVisitorEvent.value = event
    }

    fun closeVisitorDetail() {
        _selectedVisitorEvent.value = null
    }

    fun updateVisitorReview(event: VisitorEvent, newStatus: String, comments: String) {
        viewModelScope.launch {
            val updated = event.copy(reviewStatus = newStatus, securityComments = comments)
            repository.updateEventReview(updated)
            _selectedVisitorEvent.value = updated
            showNotification("Updated ${event.eventId} status to $newStatus")
        }
    }

    fun deleteVisitorEvent(event: VisitorEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event)
            if (_selectedVisitorEvent.value?.id == event.id) {
                _selectedVisitorEvent.value = null
            }
            showNotification("Removed visitor record ${event.eventId}")
        }
    }

    // Alert Actions
    fun resolveAlert(alert: SecurityAlert, status: String = "RESOLVED") {
        viewModelScope.launch {
            repository.updateAlertStatus(alert.id, status)
            showNotification("Alert ${alert.alertId} marked as $status")
        }
    }

    fun deleteAlert(alert: SecurityAlert) {
        viewModelScope.launch {
            repository.deleteAlert(alert)
            showNotification("Alert ${alert.alertId} deleted")
        }
    }

    // Camera Management Actions
    fun openCameraForm(camera: SecurityCamera? = null) {
        _cameraToEdit.value = camera
        _isCameraFormOpen.value = true
    }

    fun closeCameraForm() {
        _isCameraFormOpen.value = false
        _cameraToEdit.value = null
    }

    fun saveCamera(camera: SecurityCamera) {
        viewModelScope.launch {
            if (camera.id == 0L) {
                repository.addCamera(camera)
                showNotification("Registered camera: ${camera.name}")
            } else {
                repository.updateCamera(camera)
                showNotification("Updated camera: ${camera.name}")
            }
            closeCameraForm()
        }
    }

    fun testCameraConnection(camera: SecurityCamera) {
        viewModelScope.launch {
            showNotification("Testing RTSP handshake for ${camera.name}...")
            delay(1200)
            val newLatency = 12 + Random().nextInt(25)
            repository.updateCameraStatus(camera.id, "ONLINE", newLatency)
            showNotification("Connection Verified: 1080p@30fps, Latency: ${newLatency}ms")
        }
    }

    fun deleteCamera(camera: SecurityCamera) {
        viewModelScope.launch {
            repository.deleteCamera(camera)
            if (_selectedCamera.value?.id == camera.id) {
                _selectedCamera.value = cameras.value.firstOrNull { it.id != camera.id }
            }
            showNotification("Removed camera: ${camera.name}")
        }
    }

    // Settings & Retention
    fun updateRetentionDays(days: Int) {
        _retentionDays.value = days
        showNotification("Data retention policy set to $days days")
    }

    fun purgeExpiredRecords() {
        viewModelScope.launch {
            val count = repository.purgeOldRecords(_retentionDays.value)
            showNotification("Purged $count expired visitor events")
        }
    }

    fun setUserRole(role: String) {
        _userRole.value = role
        viewModelScope.launch {
            repository.logAction("ROLE_SWITCH", "User switched operating role to $role")
        }
        showNotification("Active role changed to $role")
    }

    fun setDemoMode(active: Boolean) {
        _demoModeActive.value = active
        showNotification(if (active) "Simulated camera streams active" else "Hardware RTSP stream receiver active")
    }

    fun showNotification(msg: String) {
        _notificationMessage.value = msg
        viewModelScope.launch {
            delay(3500)
            if (_notificationMessage.value == msg) {
                _notificationMessage.value = null
            }
        }
    }

    fun clearNotification() {
        _notificationMessage.value = null
    }
}
