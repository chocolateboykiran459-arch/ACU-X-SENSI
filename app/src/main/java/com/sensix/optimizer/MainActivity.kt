
package com.sensix.optimizer

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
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
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(3, 8, 15)
    private val cyan = Color.rgb(40, 207, 255)
    private val ice = Color.rgb(207, 249, 255)
    private val white = Color.rgb(242, 250, 255)
    private val muted = Color.rgb(148, 181, 199)
    private val gamePackage = "com.dts.freefiremax"

    private val prefs by lazy {
        getSharedPreferences("acu_sensi", Context.MODE_PRIVATE)
    }

    private lateinit var content: LinearLayout
    private var profile = "Pro Player"

    private val names = listOf(
        "General", "Red Dot", "2x Scope",
        "4x Scope", "Sniper Scope", "Free Look"
    )

    private val keys = listOf(
        "general", "red", "two", "four", "sniper", "free"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        profile = prefs.getString("profile", "Pro Player") ?: "Pro Player"
        home()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun panel(
        colors: IntArray,
        radius: Int = 23
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            colors
        ).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(63, 145, 177))
        }
    }

    private fun glass() = panel(
        intArrayOf(
            Color.rgb(24, 61, 80),
            Color.rgb(8, 18, 30)
        )
    )

    private fun hero() = panel(
        intArrayOf(
            Color.rgb(18, 91, 119),
            Color.rgb(5, 20, 34)
        ),
        27
    )

    private fun blueButton() = panel(
        intArrayOf(
            Color.rgb(218, 252, 255),
            Color.rgb(47, 190, 239)
        ),
        30
    )

    private fun label(
        value: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(3), 0, dp(3))
        }
    }

    private fun page() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(17), dp(18), dp(24))
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottomBar())

        setContentView(root)
    }

    private fun header(section: String) {
        content.addView(label("ACU X SENSI", 27f, ice, true))
        content.addView(
            label("LIQUID GLASS GAMING SUITE  •  VERSION 3.0", 10f, muted)
        )
        content.addView(label(section.uppercase(Locale.getDefault()), 13f, cyan, true))
        space(10)
    }

    private fun space(height: Int) {
        val view = View(this)
        content.addView(
            view,
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun card(
        title: String,
        subtitle: String = "",
        highlight: Boolean = false
    ): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(16))
            background = if (highlight) hero() else glass()
            elevation = dp(3).toFloat()
        }

        box.addView(label(title, 17f, white, true))

        if (subtitle.isNotBlank()) {
            box.addView(label(subtitle, 12f, muted))
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(13)
        content.addView(box, params)
        return box
    }

    private fun button(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {
        val view = TextView(this).apply {
            text = title
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(2, 25, 37))
            background = blueButton()
            setPadding(dp(12), dp(14), dp(12), dp(14))

            setOnClickListener {
                animate()
                    .scaleX(0.97f)
                    .scaleY(0.97f)
                    .setDuration(70)
                    .withEndAction {
                        animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(150)
                            .start()
                    }
                    .start()

                action()
            }
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(9)
        parent.addView(view, params)
    }

    private fun info(
        parent: LinearLayout,
        key: String,
        value: String
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(7), 0, dp(7))
        }

        row.addView(
            label(key, 12f, muted),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        row.addView(label(value, 13f, ice, true))
        parent.addView(row)
    }

    private fun bottomBar(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = glass()
            setPadding(dp(4), dp(8), dp(4), dp(9))
        }

        val tabs = listOf(
            "⌂" to "Home",
            "ϟ" to "Boost",
            "◎" to "Sensi",
            "⌘" to "Tools"
        )

        tabs.forEach { item ->
            val tab = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                addView(label(item.first, 20f, ice, true))
                addView(label(item.second, 10f, muted))

                setOnClickListener {
                    when (item.second) {
                        "Home" -> home()
                        "Boost" -> optimizer()
                        "Sensi" -> profiles()
                        "Tools" -> toolsPage()
                    }
                }
            }

            bar.addView(tab, LinearLayout.LayoutParams(0, -2, 1f))
        }

        return bar
    }

    private fun home() {
        page()
        header("Home")

        val welcome = card(
            "READY FOR YOUR NEXT MATCH",
            "A focused gaming dashboard for Free Fire MAX.",
            true
        )

        welcome.addView(
            label(
                "FREE FIRE MAX  •  " +
                    if (gameInstalled()) "DETECTED" else "NOT DETECTED",
                13f,
                ice,
                true
            )
        )

        button(welcome, "LAUNCH FREE FIRE MAX  ↗") {
            if (gameInstalled()) launchGame() else openStore()
        }

        val status = card(
            "DEVICE STATUS",
            "${Build.MANUFACTURER} ${Build.MODEL}"
        )

        info(status, "CPU cores", Runtime.getRuntime().availableProcessors().toString())
        info(status, "Available RAM", "${memory().availMem / 1048576} MB")
        info(status, "Battery", batteryText())
        info(status, "Refresh rate", "${refreshRate()} Hz")

        val optimize = card(
            "QUICK OPTIMIZE",
            "Five-second device readiness check.",
            true
        )

        button(optimize, "START 5-SECOND CHECK") {
            runCheck()
        }

        val tools = card(
            "GAMING TOOLS",
            "Your controls, one tap away."
        )

        button(tools, "SENSITIVITY PROFILES") { profiles() }
        button(tools, "AIM PRACTICE COACH") { aimCoach() }
        button(tools, "DEVICE & HARDWARE") { toolsPage() }
        button(tools, "FLOATING FPS DISPLAY") { floatingPanel() }
    }

    private fun optimizer() {
        page()
        header("Frame rate optimizer")

        val box = card(
            "DEVICE READINESS",
            "Safe checks and recommendations.",
            true
        )

        info(box, "Available RAM", "${memory().availMem / 1048576} MB")
        info(box, "RAM usage estimate", "${ramUsage()}%")
        info(box, "Battery", batteryText())
        info(box, "Refresh rate", "${refreshRate()} Hz")

        button(box, "OPTIMIZE NOW") { runCheck() }

        val tips = card("PERFORMANCE RECOMMENDATIONS")

        listOf(
            "Close unused apps before playing.",
            "Keep your phone cool during gaming.",
            "Use a stable internet connection.",
            "Keep enough internal storage free.",
            "Choose graphics settings your device can sustain."
        ).forEachIndexed { index, item ->
            tips.addView(label("${index + 1}. $item", 12f, white))
        }

        val floating = card("FLOATING DISPLAY")
        button(floating, "ENABLE FLOATING DISPLAY") {
            floatingPanel()
        }
    }

    private fun runCheck() {
        page()
        content.gravity = Gravity.CENTER_HORIZONTAL

        content.addView(label("FRAME RATE OPTIMIZER", 19f, ice, true))

        val percent = label("0%", 42f, ice, true).apply {
            gravity = Gravity.CENTER
        }
        content.addView(percent)

        val status = label("Preparing device check…", 13f, muted)
        content.addView(status)

        val progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(cyan)
        }

        content.addView(
            progress,
            LinearLayout.LayoutParams(-1, dp(8))
        )

        val stages = listOf(
            "Scanning device information",
            "Checking available memory",
            "Checking battery status",
            "Reading display refresh rate",
            "Preparing recommendations"
        )

        val rows = stages.map { stage ->
            val row = label("◉  $stage", 12f, white)
            row.background = glass()
            row.setPadding(dp(12), dp(12), dp(12), dp(12))

            val params = LinearLayout.LayoutParams(-1, -2)
            params.topMargin = dp(7)
            content.addView(row, params)
            row
        }

        var step = 0
        val handler = Handler(Looper.getMainLooper())

        val task = object : Runnable {
            override fun run() {
                step++
                val value = step * 20

                progress.progress = value
                percent.text = "$value%"
                status.text =
                    if (step == 5) "Check complete" else "Checking…"

                rows.forEachIndexed { index, row ->
                    row.text =
                        if (index < step) "✓  ${stages[index]}"
                        else "◉  ${stages[index]}"

                    row.setTextColor(
                        if (index < step) ice else white
                    )
                }

                if (step < 5) {
                    handler.postDelayed(this, 1000)
                } else {
                    handler.postDelayed({
                        resultPage()
                    }, 500)
                }
            }
        }

        handler.postDelayed(task, 250)
    }

    private fun resultPage() {
        page()
        content.gravity = Gravity.CENTER_HORIZONTAL

        content.addView(
            label("✓", 65f, ice, true).apply {
                gravity = Gravity.CENTER
            }
        )

        content.addView(
            label("OPTIMIZATION CHECK COMPLETE", 20f, white, true).apply {
                gravity = Gravity.CENTER
            }
        )

        content.addView(
            label(
                "Your device readiness information has been checked.",
                13f,
                muted
            ).apply {
                gravity = Gravity.CENTER
            }
        )

        val box = card(
            "RESULT SUMMARY",
            "This check does not overclock your phone or guarantee extra FPS."
        )

        info(box, "Available RAM", "${memory().availMem / 1048576} MB")
        info(box, "Battery", batteryText())
        info(box, "Refresh rate", "${refreshRate()} Hz")

        button(box, "BACK TO HOME") { home() }

        button(box, "OPEN FREE FIRE MAX") {
            if (gameInstalled()) launchGame() else openStore()
        }
    }

    private fun profiles() {
        page()
        header("Sensitivity profiles")

        val box = card(
            "SELECT PROFILE",
            "Values are saved locally. Apply them manually in the game."
        )

        listOf(
            "Balanced",
            "Smooth",
            "Pro Player",
            "Extreme"
        ).forEach { name ->

            val item = label(
                (if (profile == name) "✓  " else "◇  ") + name,
                15f,
                if (profile == name) ice else white,
                true
            )

            item.background = glass()
            item.setPadding(dp(12), dp(13), dp(12), dp(13))

            val params = LinearLayout.LayoutParams(-1, -2)
            params.topMargin = dp(7)
            box.addView(item, params)

            item.setOnClickListener {
                profile = name
                prefs.edit().putString("profile", name).apply()
                profiles()
            }
        }

        button(box, "EDIT PROFILE") { editProfile() }

        button(box, "HOW TO APPLY") {
            AlertDialog.Builder(this)
                .setTitle("Apply sensitivity")
                .setMessage(
                    "Use these saved values as a guide. " +
                        "Enter them manually in Free Fire MAX settings."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun defaults(): IntArray {
        return when (profile) {
            "Smooth" -> intArrayOf(115, 105, 95, 85, 55, 75)
            "Pro Player" -> intArrayOf(95, 90, 85, 75, 50, 70)
            "Extreme" -> intArrayOf(190, 185, 175, 160, 95, 145)
            else -> intArrayOf(150, 140, 125, 110, 65, 90)
        }
    }

    private fun editProfile() {
        page()
        header("Edit sensitivity")

        val box = card(profile, "Adjust values from 0 to 200.")
        val sliders = mutableListOf<SeekBar>()

        names.forEachIndexed { index, name ->
            val key = "${profile}_${keys[index]}"
            val initial = prefs.getInt(key, defaults()[index])

            val caption = label(
                "$name                         $initial",
                12f,
                white,
                true
            )

            box.addView(caption)

            val slider = SeekBar(this).apply {
                max = 200
                progress = initial.coerceIn(0, 200)
                progressTintList = ColorStateList.valueOf(cyan)
                thumbTintList = ColorStateList.valueOf(ice)
            }

            slider.setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        value: Int,
                        fromUser: Boolean
                    ) {
                        caption.text = "$name                         $value"
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                }
            )

            sliders.add(slider)
            box.addView(slider)
        }

        button(box, "SAVE PROFILE") {
            val edit = prefs.edit()

            sliders.forEachIndexed { index, slider ->
                edit.putInt(
                    "${profile}_${keys[index]}",
                    slider.progress
                )
            }

            edit.apply()
            toast("Profile saved")
            profiles()
        }

        button(box, "RESET VALUES") {
            sliders.forEachIndexed { index, slider ->
                slider.progress = defaults()[index]
            }
        }
    }

    private fun aimCoach() {
        page()
        header("Aim practice coach")

        val box = card(
            "PRACTICE YOUR AIM",
            "Legitimate practice tools. No auto-aim or game modification.",
            true
        )

        val drills = listOf(
            "Warm up by tracking a moving target.",
            "Practice short, controlled flicks.",
            "Repeat smooth upward drag movements.",
            "Test one sensitivity change at a time.",
            "Keep settings that feel consistent."
        )

        drills.forEachIndexed { index, drill ->
            box.addView(label("${index + 1}. $drill", 13f, white))
        }

        button(box, "OPEN SENSITIVITY PROFILES") { profiles() }
        button(box, "START 3-MINUTE PRACTICE") { practiceTimer() }
    }

    private fun practiceTimer() {
        page()
        content.gravity = Gravity.CENTER_HORIZONTAL

        val clock = label("03:00", 48f, ice, true).apply {
            gravity = Gravity.CENTER
        }

        content.addView(clock)

        val note = label(
            "Practice smooth tracking and control.",
            13f,
            muted
        )
        content.addView(note)

        val handler = Handler(Looper.getMainLooper())
        var remaining = 180

        val tick = object : Runnable {
            override fun run() {
                clock.text = String.format(
                    Locale.US,
                    "%02d:%02d",
                    remaining / 60,
                    remaining % 60
                )

                if (remaining > 0) {
                    remaining--
                    handler.postDelayed(this, 1000)
                } else {
                    note.text = "Practice complete. Take a short break."
                    toast("Practice complete")
                    button(content, "BACK TO AIM COACH") {
                        aimCoach()
                    }
                }
            }
        }

        handler.post(tick)

        button(content, "STOP TIMER") {
            handler.removeCallbacks(tick)
            aimCoach()
        }
    }

    private fun toolsPage() {
        page()
        header("Device and hardware")

        val device = card(
            "DEVICE INFORMATION",
            "${Build.MANUFACTURER} ${Build.MODEL}"
        )

        info(device, "Android version", Build.VER
