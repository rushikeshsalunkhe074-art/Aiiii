package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen

data class NavDrawerItem(
    val screen: AppScreen,
    val icon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun AppDrawerContent(
    currentScreen: AppScreen,
    userRole: String,
    userName: String,
    activeAlertCount: Int,
    unknownVisitorCount: Int,
    onNavigate: (AppScreen) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        NavDrawerItem(AppScreen.DASHBOARD, Icons.Default.Dashboard),
        NavDrawerItem(AppScreen.EMPLOYEE_MANAGEMENT, Icons.Default.Badge),
        NavDrawerItem(AppScreen.LIVE_MONITORING, Icons.Default.Videocam),
        NavDrawerItem(AppScreen.UNKNOWN_VISITORS, Icons.Default.PersonSearch, unknownVisitorCount),
        NavDrawerItem(AppScreen.SECURITY_ALERTS, Icons.Default.Warning, activeAlertCount),
        NavDrawerItem(AppScreen.CAMERA_MANAGEMENT, Icons.Default.CameraIndoor),
        NavDrawerItem(AppScreen.REPORTS_ANALYTICS, Icons.Default.Analytics),
        NavDrawerItem(AppScreen.SETTINGS_PRIVACY, Icons.Default.AdminPanelSettings)
    )

    ModalDrawerSheet(
        drawerContainerColor = MidnightDark,
        drawerContentColor = TextPrimary,
        modifier = modifier
            .widthIn(max = 320.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Header
            Surface(
                color = NavySurface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NavySurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "AI SafetyCam Icon",
                            tint = CyberCyanBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI SAFETYCAM",
                            color = CyberCyanBright,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Smart Security Core",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // User Profile Card in Drawer
            Surface(
                color = NavyCard,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(VerifiedGreen)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "Role: $userRole",
                            color = CyberCyan,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "OPERATIONAL MODULES",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            // Nav item list
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                navItems.forEach { item ->
                    val isSelected = currentScreen == item.screen
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.screen.title,
                                tint = if (isSelected) CyberCyanBright else TextSecondary
                            )
                        },
                        label = {
                            Text(
                                text = item.screen.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        },
                        badge = {
                            if (item.badgeCount > 0) {
                                Surface(
                                    color = if (item.screen == AppScreen.SECURITY_ALERTS) AlertRed else WarningAmber,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = item.badgeCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        },
                        selected = isSelected,
                        onClick = { onNavigate(item.screen) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = NavySurfaceVariant,
                            unselectedContainerColor = Color.Transparent,
                            selectedTextColor = CyberCyanBright,
                            unselectedTextColor = TextPrimary
                        ),
                        modifier = Modifier.testTag("nav_item_${item.screen.name.lowercase()}")
                    )
                }
            }

            // Logout action
            Divider(color = NavyBorder, modifier = Modifier.padding(vertical = 8.dp))

            NavigationDrawerItem(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Sign Out",
                        tint = AlertRed
                    )
                },
                label = {
                    Text(
                        text = "Sign Out / Lock Console",
                        color = AlertRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = false,
                onClick = onLogout,
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = Color.Transparent
                ),
                modifier = Modifier.testTag("nav_logout_button")
            )
        }
    }
}
