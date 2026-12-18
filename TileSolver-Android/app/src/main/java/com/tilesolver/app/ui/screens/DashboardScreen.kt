package com.tilesolver.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tilesolver.app.core.model.ServiceStatus
import com.tilesolver.app.ui.components.*
import com.tilesolver.app.ui.theme.DarkBackground

@Composable
fun DashboardScreen(
    serviceStatus: ServiceStatus,
    hasOverlayPermission: Boolean,
    hasNotificationPermission: Boolean,
    onActivateFloatingButton: () -> Unit,
    onStopFloatingButton: () -> Unit,
    onRequestOverlayPermission: () -> Unit
) {
    Scaffold(containerColor = DarkBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DashboardHeader()

            StatusCard(
                serviceStatus = serviceStatus,
                onActivate = onActivateFloatingButton,
                onStop = onStopFloatingButton
            )

            PermissionStatusCard(
                hasOverlayPermission = hasOverlayPermission,
                hasNotificationPermission = hasNotificationPermission,
                onRequestOverlayPermission = onRequestOverlayPermission
            )

            ComingSoonCard(
                title = "Mechanic Library",
                tagline = "Modular registry for puzzle types & special obstacles",
                items = listOf(
                    "Three-Identical-Tile Solver Engine",
                    "Chained & Frozen Tile Recognition",
                    "Hidden Tile & Multi-Layer Depth Tracking",
                    "Manual Mechanic Teaching & Custom Rulebooks"
                )
            )

            ComingSoonCard(
                title = "Solver Settings",
                tagline = "Preferences for auto-suggestions & overlay behavior",
                items = listOf(
                    "Hint Frequency & Move Prediction Depth",
                    "Floating Icon Size & Idle Transparency",
                    "Haptic Feedback on Optimal Move Found",
                    "Capture Rate & Frame Throttling"
                )
            )

            AboutCard()
        }
    }
}