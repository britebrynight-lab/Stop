package com.tilesolver.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tilesolver.app.core.model.ServiceStatus
import com.tilesolver.app.core.permission.PermissionHelper
import com.tilesolver.app.service.FloatingOverlayService
import com.tilesolver.app.ui.screens.DashboardScreen
import com.tilesolver.app.ui.theme.TileSolverTheme

class MainActivity : ComponentActivity() {

    private var hasOverlayPermission by mutableStateOf(false)
    private var hasNotificationPermission by mutableStateOf(false)

    private val overlaySettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        checkPermissions()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkPermissions()

        setContent {
            TileSolverTheme {
                val serviceStatus by FloatingOverlayService.serviceStatus.collectAsStateWithLifecycle()

                DashboardScreen(
                    serviceStatus = serviceStatus,
                    hasOverlayPermission = hasOverlayPermission,
                    hasNotificationPermission = hasNotificationPermission,
                    onActivateFloatingButton = {
                        handleActivateFloatingButton()
                    },
                    onStopFloatingButton = {
                        FloatingOverlayService.stopService(this)
                    },
                    onRequestOverlayPermission = {
                        openOverlaySettings()
                    }
                )
            }
        }
    }

    private fun handleActivateFloatingButton() {
        if (!PermissionHelper.canDrawOverlays(this)) {
            openOverlaySettings()
            return
        }
        FloatingOverlayService.startService(this)
    }
}