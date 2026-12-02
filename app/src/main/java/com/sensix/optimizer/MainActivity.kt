from pathlib import Path

code = r'''package com.sensix.optimizer

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(2, 7, 13)
    private val cyan = Color.rgb(0, 195, 255)
    private val ice = Color.rgb(190, 247, 255)
    private val white = Color.rgb(240, 250, 255)
    private val muted = Color.rgb(139, 169, 188)
    private val gamePackage = "com.dts.freefiremax"

    private val prefs by lazy {
        getSharedPreferences("acu_x_sensi_settings", Context.MODE_PRIVATE)
    }

    private lateinit var body: LinearLayout
    private var activeProfile = "Pro Player"
    private val seekBars = mutableListOf<SeekBar>()

    private val sensitivityNames = listOf(
        "General", "Red Dot", "2x Scope",
        "4x Scope", "Sniper Scope", "Free Look"
    )
    private val sensitivityKeys = listOf(
        "general", "red_dot", "scope_2x",
        "scope_4x", "sniper", "free_look"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        activeProfile = prefs.getString("active_profile", "Pro Player") ?: "Pro Player"
        showHome()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun roundedBackground(
        colors: IntArray,
        radius: Int,
        strokeColor: Int = Color.TRANSPARENT
    ) = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        colors
    ).apply {
        cornerRadius = dp(radius).toFloat()
        if (strokeColor != Color.TRANSPARENT) {
            setStroke(dp(1), strokeColor)
        }
    }

    private fun glassBackground() = roundedBackground(
        intArrayOf(Color.rgb(25, 66, 88), Color.rgb(6, 18, 31)),
        22,
        Color.rgb(57, 139, 170)
    )

    private fun heroBackground() = roundedBackground(
        intArrayOf(Color.rgb(18, 83, 111), Color.rgb(3, 17, 30)),
        26,
        Color.rgb(77, 194, 226)
    )

    private fun buttonBackground() = roundedBackground(
        intArrayOf(Color.rgb(220, 253, 255), Color.rgb(38, 190, 239)),
        28,
        ice
    )

    private fun label(
        value: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setPadding(0, dp(3), 0, dp(3))
    }

    private fun makePage(pageTitle: String, showNavigation: Boolean = true) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }

        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(22))
        }

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        if (showNavigation) {
            root.addView(bottomNavigation())
        }
        setContentView(root)
    }

    private fun addHeader(section: String) {
        body.addView(label("ACU X SENSI", 24f, ice, true))
        body.addView(label("3.0  •  GAMING CONTROL CENTER", 10f, muted, true))
        val heading = label(section.uppercase(Locale.getDefault()), 13f, cyan, true)
        heading.setPadding(0, dp(17), 0, dp(12))
        body.addView(heading)
    }

    private fun addCard(
        title: String,
        subtitle: String = "",
        hero: Boolean = false
    ): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(16))
            background = if (hero) heroBackground() else glassBackground()
            elevation = dp(4).toFloat()
        }
        card.addView(label(title, 16f, white, true))
        if (subtitle.isNotBlank()) {
            card.addView(label(subtitle, 12f, muted))
        }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(13)
        body.addView(card, params)
        return card
    }

    private fun addButton(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {
        val button = TextView(this).apply {
            text = title
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(2, 22, 32))
            background = buttonBackground()
            setPadding(dp(12), dp(14), dp(12), dp(14))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                animate().scaleX(0.97f).scaleY(0.97f).setDuration(65)
                    .withEndAction {
                        animate().scaleX(1f).scaleY(1f).setDuration(180)
                            .setInterpolator(OvershootInterpolator()).start()
                    }.start()
                action()
            }
        }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(9)
        parent.addView(button, params)
    }

    private fun addInfoRow(parent: LinearLayout, title: String, value: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(7), 0, dp(7))
        }
        row.addView(label(title, 13f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(label(value, 13f, ice, true))
        parent.addView(row)
    }

    private fun bottomNavigation(): View {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(9))
            background = glassBackground()
        }
        val destinations = listOf(
            Triple("Home", "⌂", ::showHome),
            Triple("Boost", "ϟ", ::showOptimizer),
            Triple("Sensi", "◎", ::showProfiles),
            Triple("Tools", "⌘", ::showTools)
        )
        destinations.forEach { destination ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(3), dp(4), dp(3))
                addView(label(destination.second, 20f, ice, true))
                addView(label(destination.first, 10f, muted))
                setOnClickListener { destination.third.invoke() }
            }
            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return nav
    }

    private fun showHome() {
        makePage("Home")
        addHeader("Dashboard")

        val welcome = addCard("WELCOME BACK", "Optimize • Practice • Personalize", true)
        welcome.addView(label("Your gaming settings companion", 13f, ice))

        val device = addCard("DEVICE OVERVIEW", "${Build.MANUFACTURER} ${Build.MODEL}")
        val memory = getMemoryInfo()
        addInfoRow(device, "Android version", Build.VERSION.RELEASE ?: "Unknown")
        addInfoRow(device, "Available RAM", "${memory.availMem / 1048576L} MB")
        addInfoRow(device, "CPU cores", Runtime.getRuntime().availableProcessors().toString())
        addInfoRow(device, "Game status", if (isGameInstalled()) "Installed" else "Not detected")

        val game = addCard("FREE FIRE MAX", "Package detection and quick launch")
        addButton(game, if (isGameInstalled()) "▶  LAUNCH GAME" else "OPEN PLAY STORE") {
            if (isGameInstalled()) launchGame() else openGameStore()
        }

        val boost = addCard("PERFORMANCE CHECK", "A safe device-readiness checklist", true)
        boost.addView(label("No root • No game-file modification • No fake FPS claims", 11f, ice))
        addButton(boost, "START 5-SECOND CHECK") { runOptimization() }

        val quick = addCard("QUICK ACCESS", "Jump directly to your tools")
        addButton(quick, "SENSITIVITY PROFILES") { showProfiles() }
        addButton(quick, "AIM PRACTICE COACH") { showAimCoach() }
        addButton(quick, "FLOATING DISPLAY") { showFloatingPanelInfo() }
    }

    private fun showOptimizer() {
        makePage("Optimizer")
        addHeader("Performance optimizer")

        val card = addCard("DEVICE READINESS", "Check memory, battery and display information", true)
        val memory = getMemoryInfo()
        val battery = getBatteryPercent()
        addInfoRow(card, "Available memory", "${memory.availMem / 1048576L} MB")
        addInfoRow(card, "RAM usage estimate", "${ramUsagePercent()}%")
        addInfoRow(card, "Battery level", if (battery >= 0) "$battery%" else "Unavailable")
        addInfoRow(card, "Display refresh rate", "${refreshRate()} Hz")
        addButton(card, "RUN READINESS CHECK") { runOptimization() }

        val tips = addCard("SAFE PERFORMANCE TIPS")
        listOf(
            "Close unused apps before launching the game.",
            "Keep the phone cool and avoid playing while charging if it overheats.",
            "Use a stable Wi-Fi or mobile-data connection.",
            "Choose a graphics setting your phone can sustain.",
            "Keep enough free storage for updates and temporary files."
        ).forEachIndexed { index, tip ->
            tips.addView(label("${index + 1}. $tip", 12f, white))
        }

        val floating = addCard("FLOATING DISPLAY", "A draggable on-screen information panel")
        addButton(floating, "ENABLE FLOATING DISPLAY") { showFloatingPanelInfo() }
    }

    private fun runOptimization() {
        makePage("Readiness check", false)
        body.gravity = Gravity.CENTER_HORIZONTAL

        val percentage = label("0%", 42f, ice, true).apply { gravity = Gravity.CENTER }
        body.addView(percentage)
        val status = label("Preparing device check…", 13f, muted).apply {
            gravity = Gravity.CENTER
        }
        body.addView(status)

        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(cyan)
        }
        val progressParams = LinearLayout.LayoutParams(-1, dp(8))
        progressParams.setMargins(0, dp(22), 0, dp(22))
        body.addView(progress, progressParams)

        val stages = listOf(
            "Checking device information",
            "Reading available memory",
            "Checking battery status",
            "Checking display refresh rate",
            "Preparing recommendations"
        )
        val stageViews = stages.map { stage ->
            val row = label("◉  $stage", 12f, white)
            row.background = glassBackground()
            row.setPadding(dp(12), dp(13), dp(12), dp(13))
            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(8)
            body.addView(row, params)
            row
        }

        var step = 0
        val handler = Handler(Looper.getMainLooper())
        val runner = object : Runnable {
            override fun run() {
                step += 1
                val value = step * 20
                progress.progress = value
                percentage.text = "$value%"
                status.text = if (step < 5) "Checking…"
                else "Readiness check complete"
                stageViews.forEachIndexed { index, view ->
                    view.text = if (index < step) "✓  ${stages[index]}" else "◉  ${stages[index]}"
                    view.setTextColor(if (index < step) ice else white)
                }
                if (step < 5) handler.postDelayed(this, 700)
                else handler.postDelayed({ showOptimizationResult() }, 500)
            }
        }
        handler.postDelayed(runner, 250)
    }

    private fun showOptimizationResult() {
        makePage("Results", false)
        body.gravity = Gravity.CENTER_HORIZONTAL
        body.addView(label("✓", 64f, ice, true).apply { gravity = Gravity.CENTER })
        body.addView(label("CHECK COMPLETE", 22f, white, true).apply {
            gravity = Gravity.CENTER
        })
        body.addView(label("Your device information has been checked.", 13f, muted).apply {
            gravity = Gravity.CENTER
        })

        val result = addCard("RESULT SUMMARY",
            "This app does not overclock the CPU, change game files, or guarantee extra FPS.")
        addInfoRow(result, "Available RAM", "${getMemoryInfo().availMem / 1048576L} MB")
        addInfoRow(result, "Battery", if (getBatteryPercent() >= 0) "${getBatteryPercent()}%" else "Unavailable")
        addInfoRow(result, "Refresh rate", "${refreshRate()} Hz")
        addButton(result, "BACK TO HOME") { showHome() }
        addButton(result, "OPEN GAME") {
            if (isGameInstalled()) launchGame() else openGameStore()
        }
    }

    private fun showProfiles() {
        makePage("Sensitivity")
        addHeader("Sensitivity profiles")

        val card = addCard("SELECT YOUR PROFILE",
            "Profiles are saved on this device. Apply values manually inside the game.")
        val profiles = listOf("Balanced", "Smooth", "Pro Player", "Extreme")
        profiles.forEach { name ->
            val row = label(
                (if (activeProfile == name) "✓  " else "◇  ") + name,
                15f,
                if (activeProfile == name) ice else white,
                true
            )
            row.background = glassBackground()
            row.setPadding(dp(14), dp(15), dp(14), dp(15))
            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(8)
            card.addView(row, params)
            row.setOnClickListener {
                activeProfile = name
                prefs.edit().putString("active_profile", name).apply()
                showProfiles()
            }
        }
        addButton(card, "EDIT SELECTED PROFILE") { editProfile() }
        addButton(card, "HOW TO APPLY") {
            AlertDialog.Builder(this)
                .setTitle("Apply sensitivity")
                .setMessage("Save your preferred values here, then open Free Fire MAX and enter the values manually in its sensitivity settings.")
                .setPositiveButton("GOT IT", null)
                .show()
        }

        val custom = addCard("PROFILE MANAGEMENT", "Keep a separate saved set for each preset.")
        addButton(custom, "RESET CURRENT PROFILE") {
            AlertDialog.Builder(this)
                .setTitle("Reset $activeProfile?")
                .setMessage("This restores the recommended starting values for this profile.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("RESET") { _, _ ->
                    val editor = prefs.edit()
                    sensitivityKeys.forEachIndexed { index, key ->
                        editor.putInt("${activeProfile}_$key", defaultsForProfile()[index])
                    }
                    editor.apply()
                    showProfiles()
                }.show()
        }
    }

    private fun editProfile() {
        makePage("Edit profile")
        addHeader("Customize sensitivity")
        seekBars.clear()
        val card = addCard(activeProfile.uppercase(Locale.getDefault()),
            "Adjust from 0 to 200. Your values are stored locally.")

        sensitivityNames.forEachIndexed { index, name ->
            val key = "${activeProfile}_${sensitivityKeys[index]}"
            val current = prefs.getInt(key, defaultsForProfile()[index]).coerceIn(0, 200)
            val caption = label("$name                         $current", 12f, white, true)
            card.addView(caption)

            val seek = SeekBar(this).apply {
                max = 200
                progress = current
                progressTintList = android.content.res.ColorStateList.valueOf(cyan)
                thumbTintList = android.content.res.ColorStateList.valueOf(ice)
            }
            seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                    caption.text = "$name                         $value"
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
            seekBars.add(seek)
            card.addView(seek)
        }

        addButton(card, "SAVE PROFILE") {
            val editor = prefs.edit()
            seekBars.forEachIndexed { index, seek ->
                editor.putInt("${activeProfile}_${sensitivityKeys[index]}", seek.progress)
            }
            editor.apply()
            toast("Profile saved on this device")
            showProfiles()
        }
        addButton(card, "RESET SLIDERS") {
            seekBars.forEachIndexed { index, seek -> seek.progress = defaultsForProfile()[index] }
        }
    }

    private fun defaultsForProfile(): IntArray = when (activeProfile) {
        "Smooth" -> intArrayOf(115, 105, 95, 85, 55, 75)
        "Pro Player" -> intArrayOf(95, 90, 85, 75, 50, 70)
        "Extreme" -> intArrayOf(190, 185, 175, 160, 95, 145)
        else -> intArrayOf(150, 140, 125, 110, 65, 90)
    }

    private fun showAimCoach() {
        makePage("Aim coach")
        addHeader("Aim practice coach")
        val card = addCard("TRAIN YOUR AIM", "Practice ideas only — no auto-aim or game modification.", true)
        val drills = listOf(
            "Warm up: track a moving target for 2 minutes.",
            "Flick drill: make short, controlled movements between targets.",
            "Drag practice: repeat a consistent upward drag without rushing.",
            "Red Dot drill: test one small sensitivity change at a time.",
            "Review: keep settings that feel repeatable, not just fast."
        )
        drills.forEachIndexed { index, drill ->
            card.addView(label("${index + 1}. $drill", 13f, white))
        }
        addButton(card, "OPEN SENSITIVITY SETTINGS") { showProfiles() }

        val timerCard = addCard("3-MINUTE PRACTICE PLAN")
        addButton(timerCard, "START PRACTICE TIMER") { startPracticeTimer() }
    }

    private fun startPracticeTimer() {
        makePage("Practice timer", false)
        val time = label("03:00", 46f, ice, true).apply { gravity = Gravity.CENTER }
        body.addView(time)
        val note = label("Focus on smooth tracking and control.", 13f, muted).apply {
            gravity = Gravity.CENTER
        }
        body.addView(note)
        val handler = Handler(Looper.getMainLooper())
        var remaining = 180
        val tick = object : Runnable {
            override fun run() {
                time.text = String.format(Loca