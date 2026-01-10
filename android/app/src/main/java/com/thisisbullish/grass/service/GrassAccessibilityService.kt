package com.thisisbullish.grass.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.thisisbullish.grass.data.StorageManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

/**
 * Accessibility Service that monitors TYPE_WINDOW_STATE_CHANGED events
 * to detect when a blocked app is opened and trigger the blocking overlay.
 */
class GrassAccessibilityService : AccessibilityService() {
    
    companion object {
        private const val TAG = "GrassAccessibility"
        
        @Volatile
        var instance: GrassAccessibilityService? = null
            private set
        
        fun isServiceEnabled(): Boolean = instance != null
    }
    
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var storageManager: StorageManager
    
    private var blockedApps: Set<String> = emptySet()
    private var isBlocking: Boolean = false
    private var lastBlockedPackage: String? = null
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        storageManager = StorageManager.getInstance(applicationContext)
        Log.d(TAG, "Accessibility Service created")
        
        // Observe blocked apps and blocking state
        serviceScope.launch {
            storageManager.blockedAppsFlow.collect { apps ->
                blockedApps = apps
                Log.d(TAG, "Blocked apps updated: ${apps.size} apps")
            }
        }
        
        serviceScope.launch {
            storageManager.isBlockingFlow.collect { blocking ->
                isBlocking = blocking
                Log.d(TAG, "Blocking state updated: $blocking")
                
                if (!blocking) {
                    // Hide overlay when blocking stops
                    hideBlockingOverlay()
                }
            }
        }
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Accessibility Service connected")
        
        serviceInfo = serviceInfo?.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!isBlocking) return
        
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                val packageName = event.packageName?.toString() ?: return
                
                // Ignore our own app and system UI
                if (packageName == applicationContext.packageName ||
                    packageName == "com.android.systemui" ||
                    packageName == "com.android.launcher" ||
                    packageName.startsWith("com.android.launcher")) {
                    return
                }
                
                Log.d(TAG, "Window state changed: $packageName")
                
                if (blockedApps.contains(packageName)) {
                    Log.d(TAG, "Blocked app detected: $packageName")
                    
                    // Avoid repeatedly showing overlay for same app
                    if (lastBlockedPackage != packageName) {
                        lastBlockedPackage = packageName
                        showBlockingOverlay(packageName)
                    }
                } else {
                    lastBlockedPackage = null
                }
            }
        }
    }
    
    override fun onInterrupt() {
        Log.d(TAG, "Accessibility Service interrupted")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        instance = null
        serviceScope.cancel()
        Log.d(TAG, "Accessibility Service destroyed")
    }
    
    private fun showBlockingOverlay(blockedPackage: String) {
        Log.d(TAG, "Showing blocking overlay for: $blockedPackage")
        
        val intent = Intent(this, BlockingOverlayService::class.java).apply {
            action = BlockingOverlayService.ACTION_SHOW
            putExtra(BlockingOverlayService.EXTRA_BLOCKED_PACKAGE, blockedPackage)
        }
        startForegroundService(intent)
    }
    
    private fun hideBlockingOverlay() {
        Log.d(TAG, "Hiding blocking overlay")
        lastBlockedPackage = null
        
        val intent = Intent(this, BlockingOverlayService::class.java).apply {
            action = BlockingOverlayService.ACTION_HIDE
        }
        startService(intent)
    }
    
    /**
     * Call this to manually trigger overlay hide (e.g., after NFC unlock)
     */
    fun forceHideOverlay() {
        hideBlockingOverlay()
    }
}


