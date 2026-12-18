package com.tilesolver.app.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.tilesolver.app.R
import com.tilesolver.app.core.model.OverlayPresentationState
import com.tilesolver.app.core.position.OverlayPositionManager
import kotlin.math.abs

/**
 * Manages the overlay WindowManager views, drag & reposition logic,
 * and seamless transition between floating icon and expanded control panel.
 */
class FloatingOverlayManager(
    private val context: Context,
    private val onCloseRequested: () -> Unit
) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var iconView: View? = null
    private var panelView: View? = null
    private var currentState = OverlayPresentationState.ICON

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false
    private val clickThresholdPx = 15f

    private val iconParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
    }

    private val panelParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.CENTER
    }

    fun showOverlay() {
        if (iconView != null || panelView != null) return

        val displayMetrics = context.resources.displayMetrics
        OverlayPositionManager.setInitialPosition(displayMetrics.widthPixels, displayMetrics.heightPixels)

        iconParams.x = OverlayPositionManager.posX
        iconParams.y = OverlayPositionManager.posY

        createIconView()
        createPanelView()

        windowManager.addView(iconView, iconParams)
        currentState = OverlayPresentationState.ICON
    }

    // Touch listener with click threshold and edge snapping...
    // See full file in android/app/src/main/java/com/tilesolver/app/overlay/FloatingOverlayManager.kt
}