package com.example.ui.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TaskStatus {
    PENDING,
    ACCEPTED,
    PROCESSING,
    COMPLETED
}

data class TaskItem(
    val id: String,
    val serverId: Int? = null, // Maps to report ID on server
    val title: String,
    val zone: String,
    val latLngText: String,
    val category: String,
    val description: String,
    val imageUrl: String,
    val distanceText: String,
    val isUrgent: Boolean,
    val status: TaskStatus = TaskStatus.PENDING,
    val notes: String = "",
    val photoCaptured: Boolean = false,
    val check1: Boolean = false,
    val check2: Boolean = false,
    val check3: Boolean = false
)

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val isUrgent: Boolean,
    val bannerType: String = "INFO", // "URGENT", "TASK", "DONE", "INFO", "WEATHER"
    val isRead: Boolean = false
)

data class EcoUiState(
    val isLoggedIn: Boolean = false,
    val badgeIdInput: String = "OFF-7721",
    val passwordInput: String = "••••••••••••",
    val officerName: String = "Bambang Wijaya",
    val officerId: String = "OFF-7721",
    val officerLocation: String = "Jakarta Pusat",
    val avatarUrl: String = "https://lh3.googleusercontent.com/aida-public/AB6AXuBy5U_rn0lbAXXU9baP99fGmjKz6LNur6YDIGG1F2gj18yBn5rpgkQNnp9UB-MHxaDPDcHz9AExRXddYzGf2MvqId-flnWQvedRMZIQ_438CAFsh4Qb2QTFKlVrN0Wp1xL9kUlVMqqdMnbDJJBoeFq6xvGlIjhPcobcVdP-WVdMRBFs555_kozKogrGjO1JjunNymjqdakSq9R4zonTRPq1LDcC9yh2ZJ5sFxeaLf_6vtgeoSEv6aP-eLMNK60RR69jFF0nbustr1o",
    val currentThemeDark: Boolean = false,
    val currentScreen: String = "splash",
    val selectedTaskId: String? = null,
    val listTasks: List<TaskItem> = emptyList(),
    val listNotifications: List<NotificationItem> = emptyList(),
    val totalCompletedCount: Int = 152,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class EcoViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(EcoUiState())
    val uiState: StateFlow<EcoUiState> = _uiState.asStateFlow()

    companion object {
        private const val TAG = "OfficerViewModel"
    }

    init {
        OfficerApiClient.init(application.applicationContext)

        // If already logged in, restore session and fetch data
        if (OfficerApiClient.isLoggedIn()) {
            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    officerName = OfficerApiClient.getOfficerName().ifBlank { "Officer" },
                    currentScreen = "dashboard"
                )
            }
            fetchTasksFromServer()
            fetchNotificationsFromServer()
        }

        resetData()
    }

    fun resetData() {
        // Load local fallback data (used when offline or on first launch)
        val initialTasks = listOf(
            TaskItem(
                id = "#ECO-294-881",
                title = "Overflowing Bin #428",
                zone = "Central Park North Entrance",
                latLngText = "Lat: 40.7850, Long: -73.9682",
                category = "Plastic / Non-Organic",
                description = "Overflowing bin near the park entrance. Multiple plastic containers spilling onto the walkway.",
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDq79Bx92qAqZCf9ADpgXIMPDLast9P3POWjO3RJgb3ue48JhkyQgMSEptAXchRCKwkngrMXw14-eSDMfy3JPum7JCPnwUVdnJ9zuuDYBDFrO4xPplCCkaaohmdPKSu-3lhSy1kLjydOppnJ6EyX0BJFsCHWWC_pUAQ14i8XlehQfT5I6CgKpyEW_hykhHnIUmiwm10MlizM8uXe7m50eaEdZdZBileXJ-uD-dUES1IJ2QhtYPTfj_Ldr1y7AzyyOkiqGZXsCyw4GY",
                distanceText = "250m",
                isUrgent = true,
                status = TaskStatus.PENDING
            ),
            TaskItem(
                id = "#TASK-8291",
                title = "Greenbelt Zone C Inspection",
                zone = "Zone 4: Greenbelt Sector C",
                latLngText = "Lat: -6.2146, Long: 106.8451",
                category = "Cardboard / Organic",
                description = "Scheduled ecological patrol inspection to verify hazardous debris reporting and check sensor telemetry.",
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDuhEiVcLgUAEnNOV-6emYWTF_bMAGkZBZH5ZVMQngvyz3SX5LRu0vHl8AcU0AskhCQUXRVofnvy3EQr1EOK-KEDxXXHDItciNMjEVvwJVp2Mhg4kKyZKCO5_b6xNTdGhl8J9SKbEvl_nqBvvAJOrh-ttvYkZoBTR264i7tT1ZW6GRodNRptuGdWpJz5Fncd1DW7ArIgpe1UPDm87xVpCRPQxgRVkGLdTAvLTEezAkY3gh62v21V72r82-p_aAOAl6uAiQiyscToZw",
                distanceText = "1.2km",
                isUrgent = false,
                status = TaskStatus.PROCESSING
            ),
            TaskItem(
                id = "#ECO-112-409",
                title = "Ciliwung River Sensor Check",
                zone = "Sector A2 - Waterway Area",
                latLngText = "Lat: -6.2297, Long: 106.8294",
                category = "Sensors / Water Quality",
                description = "Verify physical telemetry sensor node. Inspect clean drainage blockages.",
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCV1m2INNhyv3IjutvEvjKZJOmaJVnMN5v2nf6EV7vAr3I21C2Ix0HQjJ1nh-2hdFEUvqOOHJc3Wb-hmVq_x92boBrAx0Pc3AX4OhPIA-MMqQeYDDF6yVg5_i3atz0SoNM2TmisnpEhdKKsHxy4zf4Eqjn4I0nfNH2kXNMolC4t0vYqrwCMhYrgVg31hqCz4g6G4c5vbht3KFDDwbLl-CiM35Ot0jNDxYu2Llc3qQkpEzaD3ayTKm1UBn8eFot0TSxFk75JZGPu1uQ",
                distanceText = "200m",
                isUrgent = true,
                status = TaskStatus.PENDING
            ),
            TaskItem(
                id = "#DONE-4501",
                title = "Sudirman Central Plaza Clearance",
                zone = "Sudirman Plaza Walkway",
                latLngText = "Lat: -6.2112, Long: 106.8118",
                category = "Clean Sidewalk",
                description = "Sidewalk garbage pile reports. Dispatch confirmed clean.",
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAr94x-sgVSXV8uAkyAB_pWiMEePMvg285Zv6zid-jmmmkVH01DA5qKjNPIqq6aZWgB6Lg83psZGheeew0XWaV39Eg8kPrrGHHgz5f0W_YbGONRQgn6NNFKrFs1sqWfAGeoLg9ZzPtO3uijZ5QA6ntqBJnLcWSZUEZmuXzAsgx0XRZYUGRzBo0TJibALYR6uMID3VGmi2a30xM-ed_Lqvviwf200H1WxuLIb_5NqdSXJeHwBOIe04KjOASQSowCruawzsDb7pf_Njs",
                distanceText = "Completed",
                isUrgent = false,
                status = TaskStatus.COMPLETED
            )
        )

        val initialNotifs = listOf(
            NotificationItem("notif-1", "Urgent: Clogged Drainage at Kuningan", "Critical blockage reported near Kuningan intersection. High flood risk.", "Just now", true, "URGENT"),
            NotificationItem("notif-2", "New Task Assigned", "Scheduled inspection for Greenbelt Zone C. Priority: Medium.", "12m ago", false, "TASK"),
            NotificationItem("notif-3", "Task Verified", "Your report for 'Sudirman Park Light Repair' has been verified.", "2h ago", false, "DONE"),
            NotificationItem("notif-4", "System Update", "EcoReport v4.2 is now live with enhanced mapping layers.", "4h ago", false, "INFO"),
            NotificationItem("notif-5", "Weather Advisory", "Heavy rainfall expected between 16:00 - 19:00.", "6h ago", false, "WEATHER"),
            NotificationItem("notif-6", "Weekly Summary Ready", "You completed 14 tasks this week with a 98% verification rate.", "Yesterday", false, "DONE")
        )

        // Only set fallback if no tasks loaded yet
        if (_uiState.value.listTasks.isEmpty()) {
            _uiState.update {
                it.copy(listTasks = initialTasks, listNotifications = initialNotifs, totalCompletedCount = 152)
            }
        }
    }

    // ─── Authentication ──────────────────────────────────────

    fun onLogin(badgeId: String, pass: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                // Map badge ID to email for API login (e.g., OFF-026 -> dimas@ecoreport.test)
                val email = mapBadgeToEmail(badgeId)
                val response = OfficerApiClient.api.login(OfficerLoginRequest(email, pass))

                if (response.isSuccessful && response.body()?.data != null) {
                    val authData = response.body()!!.data!!
                    OfficerApiClient.setToken(authData.token)
                    OfficerApiClient.saveOfficerInfo(authData.user, authData.role)

                    _uiState.update {
                        it.copy(
                            isLoggedIn = true,
                            isLoading = false,
                            officerName = authData.user.fullName,
                            badgeIdInput = badgeId,
                            currentScreen = "dashboard"
                        )
                    }

                    // Fetch tasks and profile from server
                    fetchProfileFromServer()
                    fetchTasksFromServer()
                    fetchNotificationsFromServer()

                    Log.d(TAG, "Login successful: ${authData.user.fullName}")
                } else {
                    // Fallback to local mode
                    loginFallback(badgeId, pass)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Login error: ${e.message}", e)
                loginFallback(badgeId, pass)
            }
        }
    }

    private fun loginFallback(badgeId: String, pass: String) {
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                isLoading = false,
                badgeIdInput = badgeId,
                passwordInput = pass,
                currentScreen = "dashboard",
                errorMessage = "Offline mode — using local data"
            )
        }
    }

    private fun mapBadgeToEmail(badgeId: String): String {
        return when (badgeId.uppercase()) {
            "OFF-026" -> "dimas@ecoreport.test"
            "OFF-031" -> "sari@ecoreport.test"
            else -> "dimas@ecoreport.test"
        }
    }

    fun logout() {
        OfficerApiClient.clearAuth()
        _uiState.update { it.copy(isLoggedIn = false, currentScreen = "login") }
    }

    // ─── Server Data Fetching ────────────────────────────────

    private fun fetchProfileFromServer() {
        viewModelScope.launch {
            try {
                val response = OfficerApiClient.api.getProfile()
                if (response.isSuccessful && response.body()?.data != null) {
                    val profile = response.body()!!.data!!
                    val officerDetail = profile.officerProfile
                    if (officerDetail != null) {
                        OfficerApiClient.setOfficerProfileId(officerDetail.id)
                    }
                    _uiState.update {
                        it.copy(
                            officerName = profile.fullName,
                            officerId = officerDetail?.badgeNumber ?: it.officerId
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Fetch profile error: ${e.message}")
            }
        }
    }

    private fun fetchTasksFromServer() {
        val officerId = OfficerApiClient.getOfficerId()
        if (officerId <= 0) return

        viewModelScope.launch {
            try {
                val response = OfficerApiClient.api.getTasks(officerId)
                if (response.isSuccessful && response.body()?.data != null) {
                    val serverTasks = response.body()!!.data!!
                    val mapped = serverTasks.map { t ->
                        TaskItem(
                            id = t.reportNumber ?: "#ECO-${t.id}",
                            serverId = t.id,
                            title = t.title,
                            zone = t.districtName ?: "Unknown Zone",
                            latLngText = "Lat: ${t.latitude ?: 0.0}, Long: ${t.longitude ?: 0.0}",
                            category = t.categoryName ?: "General",
                            description = t.description ?: "",
                            imageUrl = "",
                            distanceText = "",
                            isUrgent = t.priority == "high" || t.priority == "critical",
                            status = when (t.status) {
                                "pending" -> TaskStatus.PENDING
                                "processing" -> TaskStatus.PROCESSING
                                "completed" -> TaskStatus.COMPLETED
                                else -> TaskStatus.PENDING
                            }
                        )
                    }
                    if (mapped.isNotEmpty()) {
                        _uiState.update { it.copy(listTasks = mapped + it.listTasks.filter { t -> t.serverId == null }) }
                    }
                    Log.d(TAG, "Fetched ${mapped.size} tasks from server")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Fetch tasks error: ${e.message}")
            }
        }
    }

    private fun fetchNotificationsFromServer() {
        viewModelScope.launch {
            try {
                val response = OfficerApiClient.api.getNotifications()
                if (response.isSuccessful && response.body()?.data != null) {
                    val serverNotifs = response.body()!!.data!!.data
                    val mapped = serverNotifs.map { n ->
                        NotificationItem(
                            id = "server-${n.id}",
                            title = n.title,
                            body = n.message,
                            time = n.createdAt ?: "",
                            isUrgent = n.priority == "high",
                            bannerType = when (n.type) {
                                "report" -> "TASK"
                                "asset" -> "INFO"
                                else -> "INFO"
                            },
                            isRead = n.readAt != null
                        )
                    }
                    if (mapped.isNotEmpty()) {
                        _uiState.update { it.copy(listNotifications = mapped + it.listNotifications.filter { n -> !n.id.startsWith("server-") }) }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Fetch notifications error: ${e.message}")
            }
        }
    }

    // ─── Navigation ──────────────────────────────────────────

    fun setScreen(screenRoute: String) {
        _uiState.update { it.copy(currentScreen = screenRoute) }
    }

    fun selectTask(taskId: String) {
        _uiState.update { it.copy(selectedTaskId = taskId, currentScreen = "task_details") }
    }

    fun setDarkMode(dark: Boolean) {
        _uiState.update { it.copy(currentThemeDark = dark) }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(listNotifications = state.listNotifications.map { it.copy(isRead = true) })
        }
        // Also mark on server
        viewModelScope.launch {
            try { OfficerApiClient.api.markAllNotificationsRead() } catch (_: Exception) {}
        }
    }

    // ─── Task Actions ────────────────────────────────────────

    fun updateTask(taskId: String, block: (TaskItem) -> TaskItem) {
        _uiState.update { state ->
            state.copy(listTasks = state.listTasks.map { if (it.id == taskId) block(it) else it })
        }
    }

    fun acceptTask(taskId: String) {
        updateTask(taskId) { it.copy(status = TaskStatus.ACCEPTED) }
        // Update status on server
        val task = _uiState.value.listTasks.find { it.id == taskId }
        task?.serverId?.let { reportId ->
            viewModelScope.launch {
                try {
                    OfficerApiClient.api.updateReportStatus(reportId, OfficerStatusUpdate("processing", "Task accepted by officer."))
                } catch (e: Exception) {
                    Log.e(TAG, "Accept task API error: ${e.message}")
                }
            }
        }
    }

    fun setProcessingTask(taskId: String) {
        updateTask(taskId) { it.copy(status = TaskStatus.PROCESSING) }
    }

    fun completeTask(taskId: String, completionNotes: String, captured: Boolean, check1: Boolean, check2: Boolean, check3: Boolean) {
        updateTask(taskId) {
            it.copy(status = TaskStatus.COMPLETED, notes = completionNotes, photoCaptured = captured, check1 = check1, check2 = check2, check3 = check3)
        }
        _uiState.update { it.copy(totalCompletedCount = it.totalCompletedCount + 1) }

        // Update status on server
        val task = _uiState.value.listTasks.find { it.id == taskId }
        task?.serverId?.let { reportId ->
            viewModelScope.launch {
                try {
                    OfficerApiClient.api.updateReportStatus(reportId, OfficerStatusUpdate("completed", completionNotes))
                } catch (e: Exception) {
                    Log.e(TAG, "Complete task API error: ${e.message}")
                }
            }
        }
    }

    fun addNewTask(title: String, category: String, zone: String) {
        val randId = (1000..9999).random()
        val newTask = TaskItem(
            id = "#ECO-$randId",
            title = title,
            zone = zone,
            latLngText = "Lat: -6.2230, Long: 106.8115",
            category = category,
            description = "Self-reported field event. Action priority: Medium.",
            imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDuhEiVcLgUAEnNOV-6emYWTF_bMAGkZBZH5ZVMQngvyz3SX5LRu0vHl8AcU0AskhCQUXRVofnvy3EQr1EOK-KEDxXXHDItciNMjEVvwJVp2Mhg4kKyZKCO5_b6xNTdGhl8J9SKbEvl_nqBvvAJOrh-ttvYkZoBTR264i7tT1ZW6GRodNRptuGdWpJz5Fncd1DW7ArIgpe1UPDm87xVpCRPQxgRVkGLdTAvLTEezAkY3gh62v21V72r82-p_aAOAl6uAiQiyscToZw",
            distanceText = "300m",
            isUrgent = false,
            status = TaskStatus.PENDING
        )
        _uiState.update { state -> state.copy(listTasks = listOf(newTask) + state.listTasks) }

        val randNotif = NotificationItem(
            id = "notif-new-$randId",
            title = "Assigned New Task",
            body = "Task added at $zone category $category.",
            time = "Just now",
            isUrgent = false,
            bannerType = "TASK"
        )
        _uiState.update { state -> state.copy(listNotifications = listOf(randNotif) + state.listNotifications) }
    }

    // ─── Location Push ───────────────────────────────────────

    fun pushLocation(latitude: Double, longitude: Double) {
        val officerId = OfficerApiClient.getOfficerId()
        if (officerId <= 0) return

        viewModelScope.launch {
            try {
                OfficerApiClient.api.pushLocation(officerId, OfficerLocationPush(latitude, longitude))
                Log.d(TAG, "Location pushed: $latitude, $longitude")
            } catch (e: Exception) {
                Log.e(TAG, "Push location error: ${e.message}")
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
