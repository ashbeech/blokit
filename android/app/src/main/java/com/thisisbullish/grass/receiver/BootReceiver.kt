package com.thisisbullish.grass.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.thisisbullish.grass.data.StorageManager
import com.thisisbullish.grass.service.BlockingOverlayService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Boot receiver to restart blocking service if device was rebooted during a focus session.
 */
class BootReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "BootReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            
            Log.d(TAG, "Boot completed, checking if blocking was active")
            
            val storageManager = StorageManager.getInstance(context)
            
            CoroutineScope(Dispatchers.IO).launch {
                val wasBlocking = storageManager.isBlocking()
                
                if (wasBlocking) {
                    Log.d(TAG, "Blocking was active before reboot, overlay will show on blocked app launch")
                    // The AccessibilityService will automatically start and monitor apps
                    // We don't need to explicitly start anything here
                }
            }
        }
    }
}


