package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppDrawerContent
import com.example.ui.components.TopSecurityBar
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.SecurityViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: SecurityViewModel = viewModel()
                MainSecurityApp(viewModel)
            }
        }
    }
}

@Composable
fun MainSecurityApp(viewModel: SecurityViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val userName by viewModel.currentUserName.collectAsStateWithLifecycle()

    val employees by viewModel.employees.collectAsStateWithLifecycle()
    val cameras by viewModel.cameras.collectAsStateWithLifecycle()
    val visitorEvents by viewModel.visitorEvents.collectAsStateWithLifecycle()
    val alerts by viewModel.securityAlerts.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()

    val selectedCamera by viewModel.selectedCamera.collectAsStateWithLifecycle()
    val isMonitoringActive by viewModel.isLiveMonitoringActive.collectAsStateWithLifecycle()
    val activeDetections by viewModel.activeDetections.collectAsStateWithLifecycle()

    val selectedEmployee by viewModel.selectedEmployee.collectAsStateWithLifecycle()
    val isEmployeeFormOpen by viewModel.isEmployeeFormOpen.collectAsStateWithLifecycle()
    val employeeToEdit by viewModel.employeeToEdit.collectAsStateWithLifecycle()

    val selectedVisitorEvent by viewModel.selectedVisitorEvent.collectAsStateWithLifecycle()
    val isCameraFormOpen by viewModel.isCameraFormOpen.collectAsStateWithLifecycle()
    val cameraToEdit by viewModel.cameraToEdit.collectAsStateWithLifecycle()

    val notificationMessage by viewModel.notificationMessage.collectAsStateWithLifecycle()
    val retentionDays by viewModel.retentionDays.collectAsStateWithLifecycle()
    val demoModeActive by viewModel.demoModeActive.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    BackHandler {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            val handled = viewModel.handleBack()
            if (!handled) {
                // System default back behavior
            }
        }
    }

    if (!isAuthenticated) {
        LoginScreen(
            onLoginSuccess = { role, name ->
                viewModel.login(role, name)
            }
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                AppDrawerContent(
                    currentScreen = currentScreen,
                    userRole = userRole,
                    userName = userName,
                    activeAlertCount = alerts.count { it.reviewStatus == "UNRESOLVED" },
                    unknownVisitorCount = visitorEvents.count { it.reviewStatus == "PENDING" },
                    onNavigate = { screen ->
                        coroutineScope.launch { drawerState.close() }
                        viewModel.navigateTo(screen)
                    },
                    onLogout = {
                        coroutineScope.launch { drawerState.close() }
                        viewModel.logout()
                    }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    TopSecurityBar(
                        currentScreen = currentScreen,
                        userRole = userRole,
                        activeAlertCount = alerts.count { it.reviewStatus == "UNRESOLVED" },
                        onMenuClick = { coroutineScope.launch { drawerState.open() } },
                        onAlertsClick = { viewModel.navigateTo(AppScreen.SECURITY_ALERTS) },
                        onProfileClick = { viewModel.navigateTo(AppScreen.SETTINGS_PRIVACY) }
                    )
                },
                containerColor = MidnightDark
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentScreen) {
                        AppScreen.LOGIN -> {
                            LoginScreen(
                                onLoginSuccess = { role, name ->
                                    viewModel.login(role, name)
                                }
                            )
                        }
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                employees = employees,
                                cameras = cameras,
                                visitorEvents = visitorEvents,
                                alerts = alerts,
                                onNavigate = { viewModel.navigateTo(it) },
                                onInspectEvent = { viewModel.openVisitorDetail(it) },
                                onInspectAlert = { viewModel.navigateTo(AppScreen.SECURITY_ALERTS) }
                            )
                        }
                        AppScreen.EMPLOYEE_MANAGEMENT -> {
                            EmployeeManagementScreen(
                                employees = employees,
                                onAddEmployee = { viewModel.openEmployeeForm() },
                                onSelectEmployee = { viewModel.openEmployeeDetail(it) },
                                onEditEmployee = { viewModel.openEmployeeForm(it) },
                                onToggleStatus = { viewModel.toggleEmployeeStatus(it) }
                            )
                        }
                        AppScreen.LIVE_MONITORING -> {
                            LiveCameraMonitoringScreen(
                                cameras = cameras,
                                selectedCamera = selectedCamera,
                                isMonitoringActive = isMonitoringActive,
                                detections = activeDetections,
                                onSelectCamera = { viewModel.selectCamera(it) },
                                onToggleMonitoring = { viewModel.toggleMonitoring(it) },
                                onTriggerScan = { viewModel.triggerManualScan() },
                                onCaptureEvent = { viewModel.captureAndLogEvent() }
                            )
                        }
                        AppScreen.UNKNOWN_VISITORS -> {
                            UnknownVisitorsScreen(
                                visitorEvents = visitorEvents,
                                onSelectEvent = { viewModel.openVisitorDetail(it) }
                            )
                        }
                        AppScreen.SECURITY_ALERTS -> {
                            SecurityAlertsScreen(
                                alerts = alerts,
                                onResolveAlert = { alert, status -> viewModel.resolveAlert(alert, status) },
                                onDeleteAlert = { viewModel.deleteAlert(it) }
                            )
                        }
                        AppScreen.CAMERA_MANAGEMENT -> {
                            CameraManagementScreen(
                                cameras = cameras,
                                onAddCamera = { viewModel.openCameraForm() },
                                onEditCamera = { viewModel.openCameraForm(it) },
                                onTestConnection = { viewModel.testCameraConnection(it) },
                                onToggleMonitoring = { id, enabled -> viewModel.toggleMonitoring(enabled) },
                                onDeleteCamera = { viewModel.deleteCamera(it) }
                            )
                        }
                        AppScreen.REPORTS_ANALYTICS -> {
                            ReportsAnalyticsScreen(
                                employees = employees,
                                cameras = cameras,
                                visitorEvents = visitorEvents,
                                alerts = alerts
                            )
                        }
                        AppScreen.SETTINGS_PRIVACY -> {
                            SettingsPrivacyScreen(
                                userRole = userRole,
                                retentionDays = retentionDays,
                                auditLogs = auditLogs,
                                demoModeActive = demoModeActive,
                                onRoleChange = { viewModel.setUserRole(it) },
                                onRetentionChange = { viewModel.updateRetentionDays(it) },
                                onPurgeRecords = { viewModel.purgeExpiredRecords() },
                                onDemoModeChange = { viewModel.setDemoMode(it) }
                            )
                        }
                    }

                    // Floating In-App HUD Toast notification
                    AnimatedVisibility(
                        visible = notificationMessage != null,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 16.dp, start = 20.dp, end = 20.dp)
                    ) {
                        Surface(
                            color = NavySurfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan),
                            shadowElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                Text(
                                    text = notificationMessage ?: "",
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialogs
    selectedEmployee?.let { emp ->
        EmployeeDetailDialog(
            employee = emp,
            onDismiss = { viewModel.closeEmployeeDetail() },
            onEdit = {
                viewModel.closeEmployeeDetail()
                viewModel.openEmployeeForm(it)
            },
            onToggleStatus = { viewModel.toggleEmployeeStatus(it) },
            onDelete = { viewModel.deleteEmployee(it) }
        )
    }

    if (isEmployeeFormOpen) {
        EmployeeFormDialog(
            employeeToEdit = employeeToEdit,
            onDismiss = { viewModel.closeEmployeeForm() },
            onSave = { viewModel.saveEmployee(it) }
        )
    }

    selectedVisitorEvent?.let { event ->
        VisitorDetailDialog(
            event = event,
            onDismiss = { viewModel.closeVisitorDetail() },
            onUpdateReview = { ev, status, comments ->
                viewModel.updateVisitorReview(ev, status, comments)
            },
            onDelete = { viewModel.deleteVisitorEvent(it) }
        )
    }

    if (isCameraFormOpen) {
        CameraFormDialog(
            cameraToEdit = cameraToEdit,
            onDismiss = { viewModel.closeCameraForm() },
            onSave = { viewModel.saveCamera(it) }
        )
    }
}
