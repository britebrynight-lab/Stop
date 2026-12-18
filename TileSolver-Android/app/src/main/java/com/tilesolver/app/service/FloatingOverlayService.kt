package com.tilesolver.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.tilesolver.app.core.model.ServiceStatus
import com.tilesolver.app.core.permission.PermissionHelper
import com.tilesolver.app.overlay.FloatingOverlayManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Foreground Service responsible for hosting the floating overlay window.
 * Keeps running when the user switches to other apps or games.
 */
class FloatingOverlayService : Service() {

    private var overlayManager: FloatingOverlayManager? = null

    companion object {
        private val _serviceStatus = MutableStateFlow(ServiceStatus.STOPPED)
        val serviceStatus: StateFlow<ServiceStatus> = _serviceStatus.asStateFlow()

        fun startService(context: Context) {
            val intent = Intent(context, FloatingOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, FloatingOverlayService::class.java).apply {
                action = OverlayNotificationHelper.ACTION_STOP_SERVICE
            }
            context.startService(intent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        _serviceStatus.value = ServiceStatus.STARTING
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == OverlayNotificationHelper.ACTION_STOP_SERVICE) {
            stopSelf()
            return START_NOT_STICKY
        }

        // Validate overlay permission before proceeding
        if (!PermissionHelper.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        // Start Foreground Service with Android 14+ specialUse type
        val notification = OverlayNotificationHelper.buildNotification(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
            startForeground(
                OverlayNotificationHelper.NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(OverlayNotificationHelper.NOTIFICATION_ID, notification)
        }

        // Avoid duplicate overlay creation
        if (overlayManager == null) {
            overlayManager = FloatingOverlayManager(this) {
                stopSelf()
            }
            overlayManager?.showOverlay()
        }

        _serviceStatus.value = ServiceStatus.RUNNING
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        _serviceStatus.value = ServiceStatus.STOPPING

        // Clean up overlay views and WindowManager references
        overlayManager?.removeAllViews()
        overlayManager = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }

        _serviceStatus.value = ServiceStatus.STOPPED
    }
}