package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: EcoViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()

            MyApplicationTheme(darkTheme = state.currentThemeDark) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (state.currentScreen) {
                        "splash" -> {
                            SplashScreen(
                                onSplashComplete = {
                                    if (state.isLoggedIn) {
                                        viewModel.setScreen("dashboard")
                                    } else {
                                        viewModel.setScreen("login")
                                    }
                                }
                            )
                        }

                        "login" -> {
                            LoginScreen(
                                onLoginSuccess = { id, pass ->
                                    viewModel.onLogin(id, pass)
                                }
                            )
                        }

                        else -> {
                            // Main Scaffold for Dashboard, Tasks, Map, Alerts, Profile and Detail workflow views
                            Scaffold(
                                topBar = {
                                    // Top App Bar appears on general content screens but is hidden on active mapping navigation screen
                                    if (state.currentScreen != "map") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.surface.copy(0.7f))
                                                .statusBarsPadding()
                                                .height(64.dp)
                                                .padding(horizontal = 20.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                AsyncImage(
                                                    model = state.avatarUrl,
                                                    contentDescription = "Bambang Wijaya profile face avatar",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .border(2.dp, MaterialTheme.colorScheme.primary.copy(0.2f), CircleShape)
                                                        .clickable { viewModel.setScreen("profile") }
                                                )
                                                Text(
                                                    text = "EcoReport Officer",
                                                    fontSize = 20.sp,
                                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            IconButton(
                                                onClick = { viewModel.setScreen("alerts") }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Notifications,
                                                    contentDescription = "Active alarming alerts notifications menu Icon",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                    }
                                },
                                bottomBar = {
                                    // Suppressed bottom navigators on detail workflows (map, detail, complete)
                                    val hideNav = listOf("map", "task_details", "complete_task").contains(state.currentScreen)
                                    if (!hideNav) {
                                        NavigationBar(
                                            modifier = Modifier
                                                .navigationBarsPadding()
                                                .height(72.dp),
                                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            tonalElevation = 8.dp
                                        ) {
                                            // Navigation Item: Dashboard
                                            NavigationBarItem(
                                                selected = state.currentScreen == "dashboard",
                                                onClick = { viewModel.setScreen("dashboard") },
                                                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard overview feed") },
                                                label = { Text("Dashboard", style = MaterialTheme.typography.labelSmall) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(0.12f)
                                                )
                                            )

                                            // Navigation Item: Tasks
                                            NavigationBarItem(
                                                selected = state.currentScreen == "tasks",
                                                onClick = { viewModel.setScreen("tasks") },
                                                icon = { Icon(Icons.Default.Assignment, contentDescription = "Pending lists reports") },
                                                label = { Text("Tasks", style = MaterialTheme.typography.labelSmall) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(0.12f)
                                                )
                                            )

                                            // Navigation Item: Map
                                            NavigationBarItem(
                                                selected = state.currentScreen == "map",
                                                onClick = {
                                                    // Default to first pending task for navigation
                                                    val firstPending = state.listTasks.firstOrNull { it.status != TaskStatus.COMPLETED }
                                                    if (firstPending != null) {
                                                        viewModel.selectTask(firstPending.id)
                                                    }
                                                    viewModel.setScreen("map")
                                                },
                                                icon = { Icon(Icons.Default.Map, contentDescription = "Active satellite mapping navigation mode") },
                                                label = { Text("Map", style = MaterialTheme.typography.labelSmall) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(0.12f)
                                                )
                                            )

                                            // Navigation Item: Alerts
                                            NavigationBarItem(
                                                selected = state.currentScreen == "alerts",
                                                onClick = { viewModel.setScreen("alerts") },
                                                icon = { Icon(Icons.Default.NotificationsActive, contentDescription = "Dispatch emergency alarms notifications") },
                                                label = { Text("Alerts", style = MaterialTheme.typography.labelSmall) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(0.12f)
                                                )
                                            )

                                            // Navigation Item: Profile
                                            NavigationBarItem(
                                                selected = state.currentScreen == "profile",
                                                onClick = { viewModel.setScreen("profile") },
                                                icon = { Icon(Icons.Default.Person, contentDescription = "User shift settings profile card") },
                                                label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(0.12f)
                                                )
                                            )
                                        }
                                    }
                                }
                            ) { paddingValues ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            top = if (state.currentScreen == "map") 0.dp else paddingValues.calculateTopPadding(),
                                            bottom = if (listOf("map", "task_details", "complete_task").contains(state.currentScreen)) 0.dp else paddingValues.calculateBottomPadding()
                                        )
                                ) {
                                    when (state.currentScreen) {
                                        "dashboard" -> {
                                            DashboardScreen(
                                                state = state,
                                                onNavigateTask = { taskId ->
                                                    viewModel.selectTask(taskId)
                                                },
                                                onNavigateGlobalScreen = { targetScreen ->
                                                    viewModel.setScreen(targetScreen)
                                                }
                                            )
                                        }

                                        "tasks" -> {
                                            TasksScreen(
                                                state = state,
                                                onNavigateTask = { taskId ->
                                                    viewModel.selectTask(taskId)
                                                },
                                                onNavigateGlobalScreen = { targetScreen ->
                                                    viewModel.setScreen(targetScreen)
                                                },
                                                onAddNewReport = { title, category, zone ->
                                                    viewModel.addNewTask(title, category, zone)
                                                }
                                            )
                                        }

                                        "alerts" -> {
                                            AlertsScreen(
                                                state = state,
                                                onMarkAllRead = {
                                                    viewModel.markAllNotificationsRead()
                                                },
                                                onNavigateTask = { taskId ->
                                                    viewModel.selectTask(taskId)
                                                },
                                                onNavigateGlobalScreen = { targetScreen ->
                                                    viewModel.setScreen(targetScreen)
                                                }
                                            )
                                        }

                                        "profile" -> {
                                            ProfileScreen(
                                                state = state,
                                                onToggleDark = { isDark ->
                                                    viewModel.setDarkMode(isDark)
                                                },
                                                onLogout = {
                                                    viewModel.logout()
                                                },
                                                onNavigateGlobalScreen = { targetScreen ->
                                                    viewModel.setScreen(targetScreen)
                                                }
                                            )
                                        }

                                        "task_details" -> {
                                            state.selectedTaskId?.let { taskId ->
                                                TaskDetailsScreen(
                                                    taskId = taskId,
                                                    state = state,
                                                    onAccept = {
                                                        viewModel.acceptTask(taskId)
                                                    },
                                                    onProcessing = {
                                                        viewModel.setProcessingTask(taskId)
                                                    },
                                                    onNavigateNavig = {
                                                        viewModel.setScreen("map")
                                                    },
                                                    onBack = {
                                                        viewModel.setScreen("dashboard")
                                                    }
                                                )
                                            }
                                        }

                                        "complete_task" -> {
                                            state.selectedTaskId?.let { taskId ->
                                                CompleteTaskScreen(
                                                    taskId = taskId,
                                                    state = state,
                                                    onTaskFinished = { tid, notes, captured, check1, check2, check3 ->
                                                        viewModel.completeTask(tid, notes, captured, check1, check2, check3)
                                                        viewModel.setScreen("dashboard")
                                                    },
                                                    onBack = {
                                                        viewModel.setScreen("map")
                                                    }
                                                )
                                            }
                                        }

                                        "map" -> {
                                            val tid = state.selectedTaskId ?: state.listTasks.firstOrNull()?.id ?: ""
                                            MapActiveNavigationScreen(
                                                taskId = tid,
                                                state = state,
                                                onNavigateBack = {
                                                    viewModel.setScreen("task_details")
                                                },
                                                onNavigateComplete = {
                                                    viewModel.setScreen("complete_task")
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
