package com.thisisbullish.grass

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class GrassApp : Application() {
    
    companion object {
        const val NOTIFICATION_CHANNEL_ID = "grass_blocking_channel"
        lateinit var instance: GrassApp
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_description)
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}


