package com.sensix.optimizer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class FloatingStatsService : Service() {

    private var windowManager: WindowManager? = null
    private var bubble: LinearLayout? = null
    private var expanded = false
    private lateinit var params: WindowManager.LayoutParams

    private val cyan = Color.rgb(75, 222, 255)

    override fun onCreate() {
        super.onCreate()
        startAsForeground()
        showBubble()
    }

    private fun startAsForeground() {
        val manager =
            getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                "acu_floating",
                "ACU X SENSI Floating Display",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }

        val notification =
            if (Build.VERSION.SDK_INT >= 26) {
                Notification.Builder(this, "acu_floating")
                    .setContentTitle("ACU X SENSI is active")
                    .setContentText("Floating display is running")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .setOngoing(true)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(this)
                    .setContentTitle("ACU X SENSI")
                    .setContentText("Floating display is running")
                    .setSmallIcon(android.R.drawable.ic_menu_info_details)
                    .setOngoing(true)
                    .build()
            }

        startForeground(301, notification)
    }

    private fun panelBackground() =
        GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.rgb(24, 72, 96),
                Color.rgb(4, 15, 26)
            )
        ).apply {
            cornerRadius = 42f
            setStroke(2, cyan)
        }

    private fun showBubble() {
        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 18
            y = 240
        }

        bubble = buildPanel()
        windowManager?.addView(bubble, params)
    }

    private fun buildPanel(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 12)
            background = panelBackground()
        }

        val header = TextView(this).apply {
            text = if (expanded) "ACU  ×" else "ACU  •  FPS —"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(4, 3, 4, 8)

            setOnClickListener {
                expanded = !expanded
                redraw()
            }
        }

        root.addView(header)

        if (expanded) {
            val details = TextView(this).apply {
                text = "FPS  —\nRefresh rate  ${currentRefreshRate()} Hz\nActual game FPS is not exposed by Android's public app API on every device."
                textSize = 12f
                setTextColor(Color.rgb(190, 245, 255))
                setPadding(4, 3, 4, 8)
            }

            root.addView(details)

            val hide = TextView(this).apply {
                text = "STOP FLOATING DISPLAY"
                textSize = 10f
                setTextColor(Color.WHITE)
                setPadding(4, 8, 4, 4)
                setOnClickListener {
                    stopSelf()
                }
            }

            root.addView(hide)
        }

        root.setOnTouchListener(object : android.view.View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f

            override fun onTouch(
                view: android.view.View,
                event: MotionEvent
            ): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        params.x =
                            startX - (event.rawX - touchX).toInt()
                        params.y =
                            startY + (event.rawY - touchY).toInt()

                        windowManager?.updateViewLayout(root, params)
                        return true
                    }
                }
                return false
            }
        })

        return root
    }

    private fun currentRefreshRate(): Int {
        return try {
            @Suppress("DEPRECATION")
            val display =
                (getSystemService(WINDOW_SERVICE) as WindowManager)
                    .defaultDisplay

            display.refreshRate.toInt()
        } catch (_: Exception) {
            0
        }
    }

    private fun redraw() {
        val old = bubble ?: return

        try {
            windowManager?.removeView(old)
        } catch (_: Exception) {
        }

        bubble = buildPanel()
        windowManager?.addView(bubble, params)
    }

    override fun onDestroy() {
        try {
            bubble?.let {
                windowManager?.removeView(it)
            }
        } catch (_: Exception) {
        }

        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
