package com.thisisbullish.grass.viewmodel

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Application
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.thisisbullish.grass.data.StorageManager
import com.thisisbullish.grass.receiver.GrassDeviceAdminReceiver
import com.thisisbullish.grass.service.BlockingOverlayService
import com.thisisbullish.grass.service.GrassAccessibilityService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

data class AppInfo(
    val packageName: String,
    val label: String,
    val isBlocked: Boolean
)

data class GrassUiState(
    val isBlocking: Boolean = false,
    val hasConfiguredApps: Boolean = false,
    val blockedApps: Set<String> = emptySet(),
    val sessionStartTime: Long? = null,
    val elapsedTime: String = "00:00:00",
    val hasAccessibilityPermission: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val isDeviceAdminEnabled: Boolean = false,
    val strictModeEnabled: Boolean = false,
    val installedApps: List<AppInfo> = emptyList(),
    val errorMessage: String? = null,
    val isWaitingForNfc: Boolean = false,  // NEW: Shows NFC scan dialog
    val isNfcAvailable: Boolean = true
)

class GrassViewModel(application: Application) : AndroidViewModel(application) {
    
    private val storageManager = StorageManager.getInstance(application)
    private val packageManager = application.packageManager
    private val devicePolicyManager = application.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    
    private val _uiState = MutableStateFlow(GrassUiState())
    val uiState: StateFlow<GrassUiState> = _uiState.asStateFlow()
    
    init {
        loadInitialState()
        observeStorageChanges()
        startTimerUpdates()
    }
    
    private fun loadInitialState() {
        viewModelScope.launch {
            sanitizeRestoredSession()
            val installedApps = loadInstalledApps()
            _uiState.update { it.copy(installedApps = installedApps) }
            checkPermissions()
        }
    }
    
    /**
     * Detects sessions that were restored from Android Auto Backup (or are
     * otherwise stale) and ends them before the UI observes the state.
     *
     * A session is considered invalid when any of:
     *   - isBlocking is true but there is no sessionStartTime
     *   - sessionStartTime is in the future
     *   - the session has been running for more than 24 hours
     */
    private suspend fun sanitizeRestoredSession() {
        val isBlocking = storageManager.isBlocking()
        if (!isBlocking) return

        val startTime = storageManager.getSessionStartTime()
        val now = System.currentTimeMillis()
        val maxSessionMs = TimeUnit.HOURS.toMillis(24)

        val isStale = startTime == null
                || startTime > now
                || (now - startTime) > maxSessionMs

        if (isStale) {
            storageManager.resetSession()
        }
    }
    
    private fun observeStorageChanges() {
        viewModelScope.launch {
            combine(
                storageManager.isBlockingFlow,
                storageManager.blockedAppsFlow,
                storageManager.hasConfiguredFlow,
                storageManager.sessionStartTimeFlow,
                storageManager.strictModeFlow
            ) { isBlocking, blockedApps, hasConfigured, sessionStartTime, strictMode ->
                _uiState.update { state ->
                    state.copy(
                        isBlocking = isBlocking,
                        blockedApps = blockedApps,
                        hasConfiguredApps = hasConfigured,
                        sessionStartTime = sessionStartTime,
                        strictModeEnabled = strictMode,
                        installedApps = state.installedApps.map { app ->
                            app.copy(isBlocked = blockedApps.contains(app.packageName))
                        }
                    )
                }
            }.collect()
        }
    }
    
    private fun startTimerUpdates() {
        viewModelScope.launch {
            while (true) {
                val startTime = _uiState.value.sessionStartTime
                if (startTime != null && _uiState.value.isBlocking) {
                    val elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(0)
                    val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(elapsed)
                        .coerceAtMost(359999) // cap at 99:59:59
                    val hours = totalSeconds / 3600
                    val minutes = (totalSeconds % 3600) / 60
                    val seconds = totalSeconds % 60
                    val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                    _uiState.update { it.copy(elapsedTime = timeString) }
                }
                kotlinx.coroutines.delay(1000)
            }
        }
    }
    
    fun checkPermissions() {
        val context = getApplication<Application>()
        
        val hasAccessibility = isAccessibilityServiceEnabled(context)
        val hasOverlay = Settings.canDrawOverlays(context)
        val isDeviceAdmin = devicePolicyManager.isAdminActive(
            GrassDeviceAdminReceiver.getComponentName(context)
        )
        
        _uiState.update {
            it.copy(
                hasAccessibilityPermission = hasAccessibility,
                hasOverlayPermission = hasOverlay,
                isDeviceAdminEnabled = isDeviceAdmin
            )
        }
    }
    
    private fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        )
        val grassComponent = ComponentName(context, GrassAccessibilityService::class.java)
        return enabledServices.any { info ->
            info.resolveInfo?.serviceInfo?.let {
                ComponentName(it.packageName, it.name) == grassComponent
            } == true
        }
    }
    
    fun setNfcAvailable(available: Boolean) {
        _uiState.update { it.copy(isNfcAvailable = available) }
    }
    
    private fun loadInstalledApps(): List<AppInfo> {
        val blockedApps = _uiState.value.blockedApps
        
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledApplications(
                PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        }
        
        return apps
            .filter { appInfo ->
                // Only show launchable apps (user-facing apps)
                packageManager.getLaunchIntentForPackage(appInfo.packageName) != null &&
                // Exclude system apps without launcher activity
                (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0 ||
                // But include popular system apps
                isPopularSystemApp(appInfo.packageName)
            }
            .map { appInfo ->
                AppInfo(
                    packageName = appInfo.packageName,
                    label = packageManager.getApplicationLabel(appInfo).toString(),
                    isBlocked = blockedApps.contains(appInfo.packageName)
                )
            }
            .sortedBy { it.label.lowercase() }
    }
    
    private fun isPopularSystemApp(packageName: String): Boolean {
        val popularApps = setOf(
            "com.android.chrome",
            "com.google.android.youtube",
            "com.google.android.apps.photos",
            "com.google.android.gm",
            "com.google.android.apps.maps"
        )
        return popularApps.contains(packageName)
    }
    
    fun toggleAppBlocked(packageName: String) {
        viewModelScope.launch {
            val currentBlocked = storageManager.getBlockedApps().toMutableSet()
            if (currentBlocked.contains(packageName)) {
                currentBlocked.remove(packageName)
            } else {
                currentBlocked.add(packageName)
            }
            storageManager.saveBlockedApps(currentBlocked)
        }
    }
    
    /**
     * Called when user taps the main action button.
     * Shows NFC scan dialog and waits for tag.
     */
    fun requestNfcScan() {
        // Check permissions first
        if (!_uiState.value.hasAccessibilityPermission) {
            _uiState.update { it.copy(errorMessage = "Accessibility permission required") }
            return
        }
        if (!_uiState.value.hasOverlayPermission) {
            _uiState.update { it.copy(errorMessage = "Overlay permission required") }
            return
        }
        if (!_uiState.value.isBlocking && !_uiState.value.hasConfiguredApps) {
            _uiState.update { it.copy(errorMessage = "Please configure apps to block first") }
            return
        }
        
        // If NFC is not available (emulator), just toggle directly
        if (!_uiState.value.isNfcAvailable) {
            toggle()
            return
        }
        
        // Show NFC waiting dialog
        _uiState.update { it.copy(isWaitingForNfc = true) }
    }
    
    /**
     * Called when user cancels NFC scan dialog.
     */
    fun cancelNfcScan() {
        _uiState.update { it.copy(isWaitingForNfc = false) }
    }
    
    /**
     * Called when NFC tag is actually scanned.
     */
    fun onNfcTagScanned(tagId: String) {
        // Dismiss the waiting dialog
        _uiState.update { it.copy(isWaitingForNfc = false) }
        
        // Perform the toggle
        toggle()
    }
    
    private fun startBlocking() {
        viewModelScope.launch {
            storageManager.setBlocking(true)
        }
    }
    
    private fun stopBlocking() {
        viewModelScope.launch {
            storageManager.endSession()
            
            // Hide overlay
            val context = getApplication<Application>()
            val intent = Intent(context, BlockingOverlayService::class.java).apply {
                action = BlockingOverlayService.ACTION_HIDE
            }
            context.startService(intent)
            
            // Also tell accessibility service to hide overlay
            GrassAccessibilityService.instance?.forceHideOverlay()
        }
    }
    
    private fun toggle() {
        if (_uiState.value.isBlocking) {
            stopBlocking()
        } else {
            startBlocking()
        }
    }
    
    fun setStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            storageManager.setStrictMode(enabled)
        }
    }
    
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
    
    fun getAccessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }
    
    fun getOverlaySettingsIntent(): Intent {
        val context = getApplication<Application>()
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
    }
    
    fun getDeviceAdminIntent(): Intent {
        val context = getApplication<Application>()
        return Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(
                DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                GrassDeviceAdminReceiver.getComponentName(context)
            )
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                context.getString(com.thisisbullish.grass.R.string.device_admin_description)
            )
        }
    }
}
