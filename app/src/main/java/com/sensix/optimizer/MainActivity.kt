package com.sensix.optimizer

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val bg = Color.rgb(2, 7, 14)
    private val cyan = Color.rgb(40, 210, 255)
    private val ice = Color.rgb(220, 250, 255)
    private val muted = Color.rgb(155, 190, 207)
    private val gamePackage = "com.dts.freefiremax"

    private val prefs by lazy {
        getSharedPreferences("acu_sensi", MODE_PRIVATE)
    }

    private lateinit var content: LinearLayout
    private var activePage = "Home"
    private var selectedProfile = "Pro Player"

    private val settingNames = listOf(
        "General", "Red Dot", "2x Scope",
        "4x Scope", "Sniper Scope", "Free Look"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        selectedProfile = prefs.getString(
            "profile", "Pro Player"
        ) ?: "Pro Player"

        showPage("Home")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun panel(
        top: Int = Color.rgb(25, 75, 98),
        bottom: Int = Color.rgb(5, 17, 30),
        radius: Int = 23
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(top, bottom)
        ).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(66, 174, 210))
        }
    }

    private fun label(
        value: String,
        size: Float = 14f,
        color: Int = Color.WHITE,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) {
                typeface = Typeface.create(
                    "sans-serif", Typeface.BOLD
                )
            }
            setPadding(0, dp(2), 0, dp(2))
        }
    }

    private fun gap(height: Int) {
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun showPage(page: String) {
        activePage = page

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this).apply {
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(18))
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottomBar())

        setContentView(root)

        when (page) {
            "Home" -> homePage()
            "Optimize" -> optimizePage()
            "Optimizing" -> optimizingPage()
            "Complete" -> completePage()
            "Profiles" -> profilesPage()
            "Tools" -> toolsPage()
            "Aim Coach" -> aimCoachPage()
        }
    }

    private fun header(title: String, subtitle: String = "") {
        content.addView(label(title, 27f, ice, true))
        if (subtitle.isNotEmpty()) {
            content.addView(label(subtitle, 11f, muted))
        }
        gap(12)
    }

    private fun card(
        title: String,
        subtitle: String = "",
        highlighted: Boolean = false
    ): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(16))
            background = panel(
                if (highlighted) Color.rgb(17, 85, 111)
                else Color.rgb(27, 65, 84),
                Color.rgb(5, 17, 30)
            )
            elevation = dp(4).toFloat()
        }

        box.addView(label(title, 17f, Color.WHITE, true))

        if (subtitle.isNotEmpty()) {
            box.addView(label(subtitle, 12f, muted))
            gapInside(box, 7)
        }

        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(13)
        })

        return box
    }

    private fun gapInside(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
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
            setTextColor(Color.rgb(0, 28, 43))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.rgb(220, 252, 255),
                    Color.rgb(95, 221, 255),
                    Color.rgb(20, 165, 220)
                )
            ).apply {
                cornerRadius = dp(32).toFloat()
                setStroke(dp(1), ice)
            }
            setPadding(dp(12), dp(14), dp(12), dp(14))
            setOnClickListener {
                animate().scaleX(.97f).scaleY(.97f)
                    .setDuration(70).withEndAction {
                        animate().scaleX(1f).scaleY(1f)
                            .setDuration(120).start()
                    }.start()
                action()
            }
        }

        parent.addView(view, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(9)
        })
    }

    private fun secondary(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {
        val view = label(title, 13f, ice, true).apply {
            gravity = Gravity.CENTER
            background = panel()
            setPadding(dp(12), dp(13), dp(12), dp(13))
            setOnClickListener { action() }
        }

        parent.addView(view, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(8)
        })
    }

    private fun infoRow(
        parent: LinearLayout,
        name: String,
        value: String
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(9), 0, dp(9))
        }

        row.addView(label(name, 12f, muted),
            LinearLayout.LayoutParams(0, -2, 1f))

        row.addView(label(value, 13f, ice, true))
        parent.addView(row)
    }

    private fun bottomBar(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = panel(
                Color.rgb(12, 38, 57),
                Color.rgb(2, 10, 20),
                30
            )
            setPadding(dp(5), dp(7), dp(5), dp(7))
            elevation = dp(12).toFloat()
        }

        val tabs = listOf(
            Triple("⌂", "Home", "Home"),
            Triple("ϟ", "Optimize", "Optimize"),
            Triple("◎", "Profiles", "Profiles"),
            Triple("⌘", "Tools", "Tools")
        )

        tabs.forEach { (symbol, name, target) ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))

                if (activePage == target) {
                    background = panel(
                        Color.rgb(0, 130, 185),
                        Color.rgb(0, 48, 83),
                        25
                    )
                }

                addView(label(symbol, 22f, ice, true).apply {
                    gravity = Gravity.CENTER
                })

                addView(label(name, 10f, muted).apply {
                    gravity = Gravity.CENTER
                })

                setOnClickListener { showPage(target) }
            }

            bar.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }

        return bar
    }

    // CUSTOM ACU LOGO — no external drawable required

    private inner class LogoView(context: Context) : View(context) {
        private val paint = Paint(3)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val w = width.toFloat()
            val h = height.toFloat()

            paint.style = Paint.Style.FILL
            paint.shader = null
            paint.color = Color.rgb(2, 10, 22)

            canvas.drawRoundRect(
                RectF(2f, 2f, w - 2f, h - 2f),
                30f, 30f, paint
            )

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 5f
            paint.color = cyan
            canvas.drawRoundRect(
                RectF(5f, 5f, w - 5f, h - 5f),
                30f, 30f, paint
            )

            paint.style = Paint.Style.FILL
            paint.color = ice
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(
                "sans-serif", Typeface.BOLD
            )
            paint.textSize = w * .37f

            canvas.drawText("AX", w / 2f, h * .57f, paint)

            paint.textSize = w * .09f
            canvas.drawText("ACU X SENSI", w / 2f, h * .78f, paint)

            paint.textSize = w * .06f
            canvas.drawText("3.0", w / 2f, h * .89f, paint)
        }
    }

    private fun homePage() {
        header("ACU X SENSI", "LIQUID GLASS GAMING SUITE  •  VERSION 3.0")
        content.addView(label("HOME", 14f, cyan, true))
        gap(12)

        val welcome = card(
            "WELCOME BACK!",
            "Optimize  •  Control  •  Perform",
            true
        )

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        hero.addView(LogoView(this), LinearLayout.LayoutParams(dp(105), dp(105)))

        val words = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            gravity = Gravity.CENTER_VERTICAL
            addView(label("READY FOR YOUR NEXT MATCH", 14f, ice, true))
            addView(label("Free Fire MAX gaming suite", 11f, muted))
        }

        hero.addView(words, LinearLayout.LayoutParams(0, -2, 1f))
        welcome.addView(hero, 0)

        val device = card("DEVICE STATUS", "${Build.MANUFACTURER} ${Build.MODEL}")

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val values = listOf(
            Pair("${ramPercent()}%", "RAM"),
            Pair(batteryLevel(), "BATTERY"),
            Pair("${refreshRate()} Hz", "DISPLAY")
        )

        values.forEach { (value, name) ->
            val pill = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = panel(
                    Color.rgb(31, 80, 103),
                    Color.rgb(4, 18, 31),
                    45
                )
                addView(label(value, 16f, ice, true))
                addView(label(name, 9f, muted))
            }

            stats.addView(pill, LinearLayout.LayoutParams(0, dp(82), 1f).apply {
                setMargins(dp(3), dp(5), dp(3), dp(5))
            })
        }

        device.addView(stats)
        infoRow(device, "Available RAM", "${availableRam()} MB")
        infoRow(device, "Battery temperature", batteryTemperature())

        val game = card("MY GAME", "Free Fire MAX")
        infoRow(game, "Game status", if (isGameInstalled()) "Installed" else "Not installed")

        button(game, "▶  LAUNCH FREE FIRE MAX") {
            launchGame()
        }

        val optimize = card(
            "FRAME RATE OPTIMIZER",
            "Device readiness and gaming recommendations.",
            true
        )

        button(optimize, "⚡  OPTIMIZE NOW") {
            showPage("Optimize")
        }

        val tools = card("GAMING TOOLS", "Your controls, one tap away.")
        button(tools, "SENSITIVITY PROFILES") { showPage("Profiles") }
        secondary(tools, "AIM PRACTICE COACH") { showPage("Aim Coach") }
        secondary(tools, "DEVICE & HARDWARE") { showPage("Tools") }
    }

    private fun optimizePage() {
        header("OPTIMIZE", "FRAME RATE AND DEVICE READINESS")

        val c = card(
            "FRAME RATE OPTIMIZER",
            "Check your device and view recommendations.",
            true
        )

        val orb = TextView(this).apply {
            text = "⚡"
            textSize = 65f
            gravity = Gravity.CENTER
            setTextColor(ice)
        }

        c.addView(orb, LinearLayout.LayoutParams(-1, dp(145)))

        button(c, "▶  OPTIMIZE NOW") {
            showPage("Optimizing")
        }

        val first = card("PERFORMANCE TOOLS")
        secondary(first, "FPS DISPLAY / FLOATING BUBBLE") {
            enableFloatingBubble()
        }
        secondary(first, "DEVICE INFORMATION") {
            showPage("Tools")
        }
        secondary(first, "SENSITIVITY PROFILES") {
            showPage("Profiles")
        }
    }

    private fun optimizingPage() {
        header("OPTIMIZING", "DEVICE READINESS CHECK")

        val c = card(
            "OPTIMIZING FRAME RATE",
            "Scanning your device. This is a readiness check.",
            true
        )

        val progress = ProgressView(this)
        c.addView(progress, LinearLayout.LayoutParams(-1, dp(220)))

        val steps = listOf(
            "Scanning device...",
            "Checking available memory...",
            "Checking battery...",
            "Reading display refresh rate...",
            "Finalizing recommendations..."
        )

        val rows = mutableListOf<TextView>()

        steps.forEach { step ->
            val row = label("○   $step", 12f, ice)
            row.background = panel(
                Color.rgb(26, 57, 75),
                Color.rgb(5, 17, 29),
                22
            )
            row.setPadding(dp(12), dp(11), dp(12), dp(11))

            c.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(5)
            })

            rows.add(row)
        }

        val handler = Handler(Looper.getMainLooper())

        steps.forEachIndexed { index, _ ->
            handler.postDelayed({
                if (activePage == "Optimizing") {
                    rows[index].text = "✓   ${steps[index]}"
                    progress.setValue((index + 1) * 20)
                }
            }, (index + 1) * 1000L)
        }

        handler.postDelayed({
            if (activePage == "Optimizing") {
                showPage("Complete")
            }
        }, 5500)
    }

    private fun completePage() {
        header("OPTIMIZATION COMPLETE", "Your device readiness check is finished.")

        val c = card(
            "✓  CHECK COMPLETE",
            "Here is your current device status.",
            true
        )

        infoRow(c, "Available RAM", "${availableRam()} MB")
        infoRow(c, "Battery", batteryLevel())
        infoRow(c, "Display refresh", "${refreshRate()} Hz")

        button(c, "OPEN FREE FIRE MAX") { launchGame() }
        secondary(c, "DONE") { showPage("Home") }
    }

    private inner class ProgressView(context: Context) : View(context) {
        private val paint = Paint(3)
        private var progress = 0

        fun setValue(value: Int) {
            progress = value.coerceIn(0, 100)
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val cx = width / 2f
            val cy = height / 2f
            val radius = dp(68).toFloat()

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(12).toFloat()
            paint.strokeCap = Paint.Cap.ROUND
            paint.color = Color.rgb(30, 60, 78)

            canvas.drawCircle(cx, cy, radius, paint)

            paint.color = cyan
            canvas.drawArc(
                RectF(cx - radius, cy - radius, cx + radius, cy + radius),
                -90f, progress * 3.6f, false, paint
            )

            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.CENTER
            paint.color = ice
            paint.textSize = dp(34).toFloat()
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText("$progress%", cx, cy + dp(8), paint)

            paint.textSize = dp(12).toFloat()
            canvas.drawText("Checking...", cx, cy + dp(30), paint)
        }
    }

    private fun profilesPage() {
        header("SENSITIVITY PROFILES", "Choose a profile or customize your controls.")

        val profiles = listOf(
            "Pro Player" to "High control & accuracy",
            "Balanced" to "Stable all-round profile",
            "Smooth" to "Comfortable control",
            "Extreme" to "Higher responsiveness"
        )

        profiles.forEach { (name, description) ->
            val c = card(
                if (selectedProfile == name) "✓  $name" else name,
                description,
                selectedProfile == name
            )

            button(c, "SELECT $name") {
                selectedProfile = name
                prefs.edit().putString("profile", name).apply()
                showPage("Profiles")
            }
        }

        val custom = card("CUSTOM SENSITIVITY", "Adjust values and save locally.")
        button(custom, "EDIT PROFILE") {
            editSensitivityPage()
        }
    }

    private fun editSensitivityPage() {
        showPageWithoutNavigation("EDIT SENSITIVITY", "Custom Free Fire MAX values")

        settingNames.forEachIndexed { index, name ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(7), 0, dp(7))
            }

            val key = "setting_$index"
            val saved = prefs.getInt(key, 80)

            val valueLabel = label("$name     $saved", 13f, ice, true)
            row.addView(valueLabel)

            val seek = SeekBar(this).apply {
                max = 100
                progress = saved
                progressTintList = android.content.res.ColorStateList.valueOf(cyan)
                thumbTintList = android.content.res.ColorStateList.valueOf(ice)

                setOnSeekBarChangeListener(object :
                    SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        value: Int,
                        fromUser: Boolean
                    ) {
                        valueLabel.text = "$name     $value"
                        if (fromUser) {
                            prefs.edit().putInt(key, value).apply()
                        }
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })
            }

            row.addView(seek)
            content.addView(row)
 
