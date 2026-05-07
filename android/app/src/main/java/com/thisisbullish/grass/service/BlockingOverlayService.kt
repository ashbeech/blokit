package com.thisisbullish.grass.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.thisisbullish.grass.GrassApp
import com.thisisbullish.grass.MainActivity
import com.thisisbullish.grass.R
import com.thisisbullish.grass.data.StorageManager
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit

/**
 * Foreground service that displays a fullscreen blocking overlay
 * when a blocked app is detected.
 * 
 * UX Flow (like Brick app):
 * - Overlay appears over blocked app
 * - User can tap "Go Home" to dismiss overlay and return to launcher
 * - User can tap NFC to fully deactivate blocking session
 * - Overlay is touchable and interactive
 */
class BlockingOverlayService : Service() {
    
    companion object {
        private const val TAG = "BlockingOverlay"
        private const val NOTIFICATION_ID = 1001
        
        const val ACTION_SHOW = "com.thisisbullish.grass.action.SHOW_OVERLAY"
        const val ACTION_HIDE = "com.thisisbullish.grass.action.HIDE_OVERLAY"
        const val EXTRA_BLOCKED_PACKAGE = "blocked_package"
    }
    
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var isOverlayShowing = false
    
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var storageManager: StorageManager
    private var timerJob: Job? = null
    
    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        storageManager = StorageManager.getInstance(applicationContext)
        Log.d(TAG, "Blocking Overlay Service created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW -> {
                val blockedPackage = intent.getStringExtra(EXTRA_BLOCKED_PACKAGE)
                startForeground(NOTIFICATION_ID, createNotification())
                showOverlay(blockedPackage)
            }
            ACTION_HIDE -> {
                hideOverlay()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        hideOverlay()
        timerJob?.cancel()
        serviceScope.cancel()
        Log.d(TAG, "Blocking Overlay Service destroyed")
    }
    
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        
        return NotificationCompat.Builder(this, GrassApp.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.blocking_active))
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
    
    private fun showOverlay(blockedPackage: String?) {
        if (isOverlayShowing) {
            Log.d(TAG, "Overlay already showing, updating")
            return
        }
        
        // Haptic feedback
        vibrateDevice()
        
        try {
            val inflater = getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater
            overlayView = inflater.inflate(R.layout.overlay_blocking, null)
            
            // KEY FIX: Remove FLAG_NOT_FOCUSABLE so overlay can receive touch events
            // Use FLAG_LAYOUT_IN_SCREEN to cover status bar
            // Use FLAG_WATCH_OUTSIDE_TOUCH to detect touches but not consume all of them
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                },
                // REMOVED FLAG_NOT_FOCUSABLE - overlay needs to receive touches!
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }
            
            // Show which app was blocked
            if (blockedPackage != null) {
                val appLabel = try {
                    val appInfo = packageManager.getApplicationInfo(blockedPackage, 0)
                    packageManager.getApplicationLabel(appInfo).toString()
                } catch (_: Exception) {
                    blockedPackage
                }
                overlayView?.findViewById<TextView>(R.id.blockedAppText)?.text =
                    "$appLabel is blocked during this session"
            }
            
            // Set up click listeners for buttons
            setupOverlayButtons()
            
            // Start timer updates
            startTimerUpdates()
            
            windowManager?.addView(overlayView, params)
            isOverlayShowing = true
            Log.d(TAG, "Overlay shown for: $blockedPackage")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error showing overlay", e)
        }
    }
    
    private fun setupOverlayButtons() {
        // "Go Home" button - dismisses overlay and goes to home screen
        overlayView?.findViewById<View>(R.id.goHomeButton)?.setOnClickListener {
            Log.d(TAG, "Go Home button tapped")
            goToHomeScreen()
        }
        
        // The NFC circle area - tapping it opens the main app for NFC scan
        overlayView?.findViewById<View>(R.id.nfcArea)?.setOnClickListener {
            Log.d(TAG, "NFC area tapped - opening app for NFC")
            openMainAppForNfc()
        }
    }
    
    private fun goToHomeScreen() {
        // Hide the overlay temporarily
        hideOverlay()
        
        // Send user to home screen
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        
        Log.d(TAG, "Sent user to home screen")
    }
    
    private fun openMainAppForNfc() {
        // Hide overlay temporarily 
        hideOverlay()
        
        // Open our main app so user can use NFC to deactivate
        val mainIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_for_nfc", true)
        }
        startActivity(mainIntent)
        
        Log.d(TAG, "Opened main app for NFC deactivation")
    }
    
    private fun hideOverlay() {
        if (!isOverlayShowing) return
        
        try {
            overlayView?.let {
                windowManager?.removeView(it)
                overlayView = null
            }
            isOverlayShowing = false
            timerJob?.cancel()
            Log.d(TAG, "Overlay hidden")
        } catch (e: Exception) {
            Log.e(TAG, "Error hiding overlay", e)
        }
    }
    
    private fun startTimerUpdates() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (isActive && isOverlayShowing) {
                updateTimer()
                delay(1000)
            }
        }
    }
    
    private suspend fun updateTimer() {
        val startTime = storageManager.getSessionStartTime() ?: return
        val elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(0)
        val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(elapsed)
            .coerceAtMost(359999) // cap at 99:59:59
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        
        val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
        
        withContext(Dispatchers.Main) {
            overlayView?.findViewById<TextView>(R.id.timerText)?.text = timeString
        }
    }
    
    private fun vibrateDevice() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                val vibrator = vibratorManager.defaultVibrator
                vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(200)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error vibrating device", e)
        }
    }
}
