package com.thisisbullish.grass.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.thisisbullish.grass.R

/**
 * Device Admin Receiver for Strict Mode functionality.
 * When enabled, prevents the app from being uninstalled during focus sessions.
 */
class GrassDeviceAdminReceiver : DeviceAdminReceiver() {
    
    companion object {
        private const val TAG = "GrassDeviceAdmin"
        
        fun getComponentName(context: Context): ComponentName {
            return ComponentName(context, GrassDeviceAdminReceiver::class.java)
        }
    }
    
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d(TAG, "Device Admin enabled - Strict Mode activated")
        Toast.makeText(context, "Strict Mode enabled", Toast.LENGTH_SHORT).show()
    }
    
    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d(TAG, "Device Admin disabled - Strict Mode deactivated")
        Toast.makeText(context, "Strict Mode disabled", Toast.LENGTH_SHORT).show()
    }
    
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        Log.d(TAG, "Device Admin disable requested")
        return "Disabling Strict Mode will allow Grass to be uninstalled during focus sessions. Are you sure?"
    }
}


