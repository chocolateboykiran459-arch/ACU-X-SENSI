package com.sensix.optimizer

import android.animation.ValueAnimator
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val bg = Color.rgb(2, 7, 14)
    private val panelTop = Color.rgb(21, 66, 88)
    private val panelBottom = Color.rgb(5, 16, 29)
    private val cyan = Color.rgb(43, 207, 255)
    private val ice = Color.rgb(220, 250, 255)
    private val muted = Color.rgb(155, 190, 207)
    private val deep = Color.rgb(3, 13, 24)
    private val gamePackage = "com.dts.freefiremax"
    private val prefs by lazy { getSharedPreferences("acu_sensi", MODE_PRIVATE) }

    private lateinit var pageContent: LinearLayout
    private var activePage = "Home"
    private var selectedProfile = "Pro Player"
    private val profileNames = listOf("Pro Player", "Balanced", "Smooth", "Extreme")
    private val settingNames = listOf("General", "Red Dot", "2x Scope", "4x Scope", "Sniper Scope", "Free Look")
    private val settingKeys = listOf("general", "red", "two", "four", "sniper", "free")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        if (Build.VERSION.SDK_INT >= 29) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        selectedProfile = prefs.getString("profile", "Pro Player") ?: "Pro Player"
        showSplash()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

    private fun rounded(
        top: Int,
        bottom: Int,
        radius: Int = 22,
        stroke: Int = Color.rgb(68, 160, 193),
        strokeWidth: Int = 1
    ) = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(top, bottom)
    ).apply {
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(strokeWidth), stroke)
    }

    private fun glowButtonDrawable() = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(Color.rgb(220, 252, 255), Color.rgb(105, 225, 255), Color.rgb(25, 169, 225))
    ).apply {
        cornerRadius = dp(32).toFloat()
        setStroke(dp(1), Color.rgb(177, 246, 255))
    }

    private fun text(
        value: String,
        size: Float = 14f,
        color: Int = Color.WHITE,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        includeFontPadding = true
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setPadding(0, dp(1), 0, dp(1))
    }

    private fun gap(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun showSplash() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(24), dp(28), dp(24))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 12, 27), Color.rgb(0, 4, 10), Color.rgb(0, 22, 40))
            )
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.acu_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            elevation = dp(18).toFloat()
        }
        root.addView(logo, LinearLayout.LayoutParams(dp(260), dp(260)))
        root.addView(text("ACU X SENSI", 30f, ice, true).apply { gravity = Gravity.CENTER })
        root.addView(text("ULTIMATE GAMING OPTIMIZER", 11f, muted).apply {
            gravity = Gravity.CENTER
        })
        val progress = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            indeterminateTintList = android.content.res.ColorStateList.valueOf(cyan)
        }
        root.addView(progress, LinearLayout.LayoutParams(dp(190), dp(5)).apply {
            topMargin = dp(28)
            bottomMargin = dp(12)
        })
        root.addView(text("INITIALIZING  •  VERSION 3.0", 10f, ice).apply { gravity = Gravity.CENTER })
        setContentView(root)
        Handler(Looper.getMainLooper()).postDelayed({ showPage("Home") }, 1000)
    }

    private fun showPage(page: String) {
        activePage = page
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply {
            clipToPadding = false
            isFillViewport = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        pageContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(13), dp(18), dp(20))
        }
        scroll.addView(pageContent)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottomNavigation())
        setContentView(root)

        when (page) {
            "Home" -> homePage()
            "Optimize" -> optimizePage()
            "Optimizing" -> optimizingPage()
            "Complete" -> completePage()
            "Profiles" -> profilesPage()
            "Edit Sensitivity" -> editSensitivityPage()
            "Tools" -> toolsPage()
            "Aim Coach" -> aimCoachPage()
        }
    }

    private fun sectionHeader(title: String, subtitle: String? = null) {
        pageContent.addView(text(title, 26f, ice, true))
        if (subtitle != null) {
            pageContent.addView(text(subtitle, 10f, muted))
            gap(10).also { pageContent.addView(it) }
        }
    }

    private fun card(title: String, subtitle: String = "", hero: Boolean = false): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(16))
            background = rounded(
                if (hero) Color.rgb(19, 80, 105) else Color.rgb(28, 61, 81),
                if (hero) Color.rgb(5, 20, 34) else Color.rgb(7, 17, 30),
                if (hero) 25 else 22,
                if (hero) Color.rgb(73, 183, 220) else Color.rgb(57, 111, 139)
            )
            elevation = dp(5).toFloat()
        }
        box.addView(text(title, 17f, Color.WHITE, true))
        if (subtitle.isNotBlank()) {
            box.addView(text(subtitle, 12f, muted))
            gap(8).also { box.addView(it) }
        }
        pageContent.addView(box, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(13)
        })
        return box
    }

    private fun primaryButton(parent: LinearLayout, caption: String, action: () -> Unit) {
        val button = TextView(this).apply {
            text = caption
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(Color.rgb(0, 28, 43))
            background = glowButtonDrawable()
            setPadding(dp(12), dp(14), dp(12), dp(14))
            elevation = dp(4).toFloat()
            setOnClickListener {
                animate().scaleX(.975f).scaleY(.975f).setDuration(65).withEndAction {
                    animate().scaleX(1f).scaleY(1f).setDuration(130).start()
                }.start()
                action()
            }
        }
        parent.addView(button, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(9)
        })
    }

    private fun secondaryButton(parent: LinearLayout, caption: String, action: () -> Unit) {
        val button = TextView(this).apply {
            text = caption
            gravity = Gravity.CENTER
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(ice)
            background = rounded(Color.rgb(38, 79, 101), Color.rgb(7, 20, 34), 28)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { action() }
        }
        parent.addView(button, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(8)
        })
    }

    private fun infoRow(parent: LinearLayout, title: String, value: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(9), 0, dp(9))
        }
        row.addView(text(title, 12f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(text(value, 13f, ice, true))
        parent.addView(row)
    }

    private fun bottomNavigation(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(7), dp(5), dp(7))
            background = rounded(Color.rgb(11, 34, 51), Color.rgb(3, 11, 20), 30, Color.rgb(67, 154, 190))
            elevation = dp(12).toFloat()
        }
        val tabs = listOf(
            Triple("Home", "⌂", "Home"),
            Triple("Optimize", "ϟ", "Optimize"),
            Triple("Profiles", "◎", "Profiles"),
            Triple("Tools", "⌘", "Tools")
        )
        tabs.forEach { (name, glyph, target) ->
            val selected = activePage == target
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(4), dp(4), dp(4))
                if (selected) background = rounded(
                    Color.rgb(0, 131, 185), Color.rgb(0, 48, 83), 26,
                    Color.rgb(67, 215, 255)
                )
                addView(text(glyph, 21f, if (selected) ice else muted, true).apply {
                    gravity = Gravity.CENTER
                })
                addView(text(name, 10f, if (selected) ice else muted).apply {
                    gravity = Gravity.CENTER
                })
                setOnClickListener { showPage(target) }
            }
            bar.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return bar
    }

    private fun homePage() {
        sectionHeader("ACU X SENSI", "LIQUID GLASS GAMING SUITE  •  VERSION 3.0")
        pageContent.addView(text("HOME", 13f, cyan, true))
        gap(12).also { pageContent.addView(it) }

        val welcome = card("WELCOME BACK!", "Optimize  •  Control  •  Perform", true)
        val heroRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.acu_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(Color.BLACK, Color.BLACK, 16, cyan)
            clipToOutline = true
        }
        heroRow.addView(logo, LinearLayout.LayoutParams(dp(94), dp(94)))
        val heroText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, 0, 0)
            addView(text("READY FOR YOUR NEXT MATCH", 14f, ice, true))
            addView(text("Free Fire MAX gaming suite", 11f, muted))
        }
        heroRow.addView(heroText, LinearLayout.LayoutParams(0, -2, 1f))
        welcome.addView(heroRow, 0)

        val device = card("DEVICE STATUS", "${Build.MANUFACTURER} ${Build.MODEL}")
        val metrics = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val batteryTemp = batteryTemperature()
        listOf(
            Triple("${ramPercent()}%", "RAM", "Estimated"),
            Triple(battery(), "BATTERY", "Power"),
            Triple("${refreshRate()} Hz", "DISPLAY", "Refresh")
        ).forEach { (value, title, hint) ->
            metrics.addView(metricPill(value, title, hint),
                LinearLayout.LayoutParams(0, dp(86), 1f).apply {
                    setMargins(dp(3), dp(4), dp(3), dp(4))
                })
        }
        device.addView(metrics)
        infoRow(device, "Available RAM", "${availableRam()} MB")
        infoRow(device, "Battery temperature", batteryTemp)

        val game = card("MY GAME", "Free Fire MAX")
        val gameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val gameIcon = try {
            packageManager.getApplicationIcon(gamePackage)
        } catch (_: Exception) { null }
        if (gameIcon != null) {
            val icon = ImageView(this).apply { setImageDrawable(gameIcon) }
            gameRow.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
        } else {
            gameRow.addView(text("FF", 18f, ice, true).apply {
                gravity = Gravity.CENTER
                background = rounded(Color.rgb(27, 93, 127), deep, 14, cyan)
            }, LinearLayout.LayoutParams(dp(48), dp(48)))
        }
        val status = if (isGameInstalled()) "●  Installed" else "Not installed"
        gameRow.addView(text("  Free Fire MAX\n  $status", 12f, ice, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        gameRow.addView(text("▶", 20f, cyan, true).apply { gravity = Gravity.CENTER })
        game.addView(gameRow)
        primaryButton(game, "▶  LAUNCH FREE FIRE MAX") { launchOrStoreGame() }

        val optimize = card("FRAME RATE OPTIMIZER", "Boost game stability and reduce lag.", true)
        primaryButton(optimize, "⚡  OPTIMIZE NOW") { showPage("Optimize") }

        val quick = card("GAMING TOOLS", "Your controls, one tap away.")
        primaryButton(quick, "SENSITIVITY PROFILES") { showPage("Profiles") }
        secondaryButton(quick, "AIM PRACTICE COACH") { showPage("Aim Coach") }
        secondaryButton(quick, "DEVICE & HARDWARE") { showPage("Tools") }
    }

    private fun metricPill(value: String, title: String, hint: String): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(28, 74, 96), Color.rgb(5, 18, 31), 48, Color.rgb(68, 177, 214))
            addView(text(value, 16f, ice, true))
            addView(text(title, 9f, muted, true))
            addView(text(hint, 8f, muted))
        }

    private fun optimizePage() {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(text("‹", 32f, ice, true).apply {
            setOnClickListener { showPage("Home") }
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        header.addView(text("Optimize", 19f, Color.WHITE, true))
        pageContent.addView(header)

        val c = card("FRAME RATE OPTIMIZER", "Boost game stability & reduce lag", true)
        val orb = OrbView(this)
        c.addView(orb, LinearLayout.LayoutParams(-1, dp(178)))
        primaryButton(c, "▶  OPTIMIZE NOW") { showPage("Optimizing") }

        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(toolTile("🚀", "FPS BOOST") {
            Toast.makeText(this, "Use the device's supported game mode for performance options.", Toast.LENGTH_LONG).show()
        }, LinearLayout.LayoutParams(0, dp(92), 1f).apply { setMargins(dp(3), dp(8), dp(5), dp(3)) })
        row1.addView(toolTile("▱", "RAM MANAGER") {
            showPage("Tools")
        }, LinearLayout.LayoutParams(0, dp(92), 1f).apply { setMargins(dp(5), dp(8), dp(3), dp(3)) })
        c.addView(row1)

        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(toolTile("☝", "TOUCH BOOST") {
            Toast.makeText(this, "Touch response depends on your device and game settings.", Toast.LENGTH_LONG).show()
        }, LinearLayout.LayoutParams(0, dp(92), 1f).apply { setMargins(dp(3), dp(5), dp(5), dp(3)) })
        row2.addView(toolTile("⌁", "NETWORK") {
            openAppDetails()
        }, LinearLayout.LayoutParams(0, dp(92), 1f).apply { setMargins(dp(5), dp(5), dp(3), dp(3)) })
        c.addView(row2)
    }

    private fun toolTile(icon: String, title: String, click: () -> Unit): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(53, 91, 114), Color.rgb(7, 22, 37), 20, Color.rgb(92, 154, 184))
            addView(text(icon, 24f, ice, true))
            addView(text(title, 10f, Color.WHITE, true))
            setOnClickListener { click() }
        }

    private fun optimizingPage() {
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(text("‹", 32f, ice, true).apply {
            setOnClickListener { showPage("Optimize") }
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        head.addView(text("Optimizing", 19f, Color.WHITE, true))
        pageContent.addView(head)

        val c = card("OPTIMIZING FRAME RATE", "Device readiness check in progress.", true)
        val ring = ProgressRing(this)
        c.addView(ring, LinearLayout.LayoutParams(-1, dp(235)))
        val tasks = listOf(
            "Scanning device…",
            "Checking available memory…",
            "Checking battery…",
            "Reading display refresh rate…",
            "Finalizing recommendations…"
        )
        val taskViews = mutableListOf<TextView>()
        tasks.forEachIndexed { index, title ->
            val row = text("○   $title", 12f, ice)
            row.background = rounded(Color.rgb(25, 55, 73), Color.rgb(5, 17, 29), 22, Color.rgb(62, 143, 174))
            row.setPadding(dp(12), dp(10), dp(12), dp(10))
            c.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(5)
            })
            taskViews.add(row)
        }
        val handler = Handler(Looper.getMainLooper())
        val stages = listOf(1000L, 1900L, 2800L, 3800L, 5000L)
        stages.forEachIndexed { i, delay ->
            handler.postDelayed({
                if (activePage == "Optimizing") {
                    taskViews[i].text = "✓   ${tasks[i]}"
                    taskViews[i].setTextColor(ice)
                    ring.setProgressValue(((i + 1) * 20).coerceAtMost(100))
                }
            }, delay)
        }
        handler.postDelayed({
            if (activePage == "Optimizing") showPage("Complete")
        }, 5350)
    }

    private fun completePage() {
        val head = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        head.addView(text("‹", 32f, ice, true).apply {
            setOnClickListener { showPage("Home") }
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        head.addView(text("Optimization Complete", 18f, Color.WHITE, true))
      
