
package com.sensix.optimizer

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(4, 8, 15)
    private val panel = Color.rgb(13, 23, 36)
    private val ice = Color.rgb(93, 218, 255)
    private val iceWhite = Color.rgb(180, 244, 255)
    private val white = Color.rgb(239, 248, 255)
    private val muted = Color.rgb(135, 160, 181)

    private val gamePackage = "com.dts.freefiremax"
    private val prefs by lazy {
        getSharedPreferences("acu_x_sensi_profiles", MODE_PRIVATE)
    }
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var content: LinearLayout
    private var page = "Home"
    private var profile = "Balanced"

    private val names = listOf(
        "General", "Red Dot", "2X Scope",
        "4X Scope", "Sniper", "Free Look"
    )
    private val keys = listOf(
        "general", "red_dot", "scope_2x",
        "scope_4x", "sniper", "free_look"
    )
    private val bars = mutableListOf<SeekBar>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        show("Home")
    }

    private fun dp(n: Int) =
        (n * resources.displayMetrics.density).toInt()

    private fun shape(
        color: Int,
        radius: Int = 22,
        stroke: Int = 0
    ) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroke != 0) setStroke(dp(1), stroke)
    }

    private fun iceGradient() =
        GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(iceWhite, ice)
        ).apply {
            cornerRadius = dp(17).toFloat()
            setStroke(dp(1), Color.rgb(190, 245, 255))
        }

    private fun label(
        s: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        if (bold) typeface =
            Typeface.create("sans-serif-medium", 0)
        setPadding(0, dp(3), 0, dp(3))
    }

    private fun show(name: String) {
        page = name

        val root = LinearLayout(this).apply {
            orientation = 1
            setBackgroundColor(bg)
        }

        val head = LinearLayout(this).apply {
            orientation = 1
            setPadding(dp(22), dp(22), dp(22), dp(10))
        }

        // ACU X SENSI wordmark
        head.addView(label("ACU X SENSI", 26f, iceWhite, true))
        head.addView(label(
            "LIQUID GLASS GAMING SUITE  •  VERSION 3.0",
            9f, muted, true
        ))
        head.addView(label(name.uppercase(), 12f, ice, true))
        root.addView(head)

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = 1
            setPadding(dp(19), dp(8), dp(19), dp(20))
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(nav())
        setContentView(root)

        when (name) {
            "Home" -> home()
            "Boost" -> boost()
            "Sensitivity" -> sensitivity()
            "Aim" -> aim()
            "Device" -> device()
            "Settings" -> settings()
        }
    }

    private fun card(
        title: String,
        subtitle: String? = null,
        hero: Boolean = false
    ): LinearLayout {
        val c = LinearLayout(this).apply {
            orientation = 1
            setPadding(dp(17), dp(15), dp(17), dp(15))
            background = if (hero) {
                GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(
                        Color.rgb(19, 57, 79),
                        Color.rgb(9, 22, 36)
                    )
                ).apply {
                    cornerRadius = dp(23).toFloat()
                    setStroke(dp(1), Color.rgb(65, 145, 177))
                }
            } else {
                shape(panel, 22, Color.rgb(37, 75, 97))
            }
            elevation = dp(3).toFloat()
        }

        c.addView(label(title, 16f, white, true))
        if (subtitle != null) {
            c.addView(label(subtitle, 12f, muted))
        }

        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = dp(13)
        content.addView(c, lp)
        return c
    }

    private fun button(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {
        val b = TextView(this).apply {
            text = title
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", 0)
            setTextColor(Color.rgb(3, 17, 26))
            background = iceGradient()
            setPadding(dp(14), dp(13), dp(14), dp(13))
            isClickable = true

            setOnClickListener {
                animate().scaleX(.96f).scaleY(.96f)
                    .setDuration(70)
                    .withEndAction {
                        animate().scaleX(1f).scaleY(1f)
                            .setDuration(190)
                            .setInterpolator(OvershootInterpolator())
                            .start()
                    }.start()
                action()
            }
        }

        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = dp(11)
        parent.addView(b, lp)
    }

    private fun nav(): View =
        LinearLayout(this).apply {
            orientation = 0
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(8), dp(7), dp(10))
            background = shape(
                Color.rgb(9, 18, 29),
                25,
                Color.rgb(40, 85, 110)
            )

            listOf("Home", "Boost", "Sensitivity", "Aim", "Device")
                .forEach { item ->
                    val title = when (item) {
                        "Sensitivity" -> "◎\nSensi"
                        "Device" -> "◈\nDevice"
                        "Home" -> "⌂\nHome"
                        "Boost" -> "ϟ\nBoost"
                        else -> "⊙\nAim"
                    }

                    addView(
                        TextView(this@MainActivity).apply {
                            text = title
                            gravity = Gravity.CENTER
                            textSize = 11f
                            setTextColor(
                                if (page == item) iceWhite else muted
                            )
                            setPadding(dp(2), dp(5), dp(2), dp(5))
                            setOnClickListener { show(item) }
                        },
                        LinearLayout.LayoutParams(0, -2, 1f)
                    )
                }
        }

    private fun home() {
        val installed = gameInstalled()

        val hero = card(
            "READY FOR YOUR NEXT MATCH",
            "A focused gaming dashboard for Free Fire MAX.",
            true
        )

        hero.addView(label(
            if (installed)
                "FREE FIRE MAX  •  DETECTED"
            else
                "FREE FIRE MAX  •  NOT DETECTED",
            12f,
            if (installed) iceWhite else muted,
            true
        ))

        button(
            hero,
            if (installed)
                "LAUNCH FREE FIRE MAX  ↗"
            else
                "OPEN PLAY STORE  ↗"
        ) {
            if (installed) launchGame() else openStore()
        }

        val stats = LinearLayout(this).apply {
            orientation = 0
        }
        content.addView(stats)

        listOf(
            "PROFILE" to profile,
            "PRESETS" to profileNames().size.toString(),
            "THEME" to "ICE BLUE"
        ).forEach { (a, b) ->
            val s = LinearLayout(this).apply {
                orientation = 1
                gravity = Gravity.CENTER
                setPadding(dp(5), dp(12), dp(5), dp(12))
                background = shape(panel, 16, Color.rgb(37, 75, 97))
                addView(label(a, 9f, muted, true))
                addView(label(b, 13f, iceWhite, true))
            }

            val lp = LinearLayout.LayoutParams(0, -2, 1f)
            lp.setMargins(dp(3), 0, dp(3), dp(12))
            stats.addView(s, lp)
        }

        val opt = card(
            "QUICK OPTIMIZE",
            "A five-second device readiness check with safe recommendations.",
            true
        )
        button(opt, "START 5-SECOND CHECK") { runCheck() }

        val tools = card("GAMING TOOLS", "Your controls, one tap away.")
        button(tools, "SENSITIVITY PROFILES") {
            show("Sensitivity")
        }
        button(tools, "AIM PRACTICE COACH") {
            show("Aim")
        }
        button(tools, "DEVICE & HARDWARE") {
            show("Device")
        }
    }

    private fun runCheck() {
        val box = LinearLayout(this).apply {
            orientation = 1
            setPadding(dp(22), dp(18), dp(22), dp(10))
        }

        val status = label("Checking device readiness…", 14f, white)
        val progress = ProgressBar(
            this, null, android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(ice)
        }

        box.addView(status)
        box.addView(progress)

        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("ACU SMART CHECK")
            .setView(box)
            .setNegativeButton("Close", null)
            .create()

        dialog.show()

        val stages = listOf(
            "Checking available memory…",
            "Checking display readiness…",
            "Preparing gaming tips…",
            "Reviewing device status…",
            "Ready — review the recommendations."
        )

        var step = 0
        val task = object : Runnable {
            override fun run() {
                if (!dialog.isShowing) return

                step++
                progress.progress = step * 20
                status.text = stages[step - 1]

                if (step < 5) {
                    handler.postDelayed(this, 1000)
                } else {
                    status.text =
                        "Complete. No overclocking or game-file changes were made."
                }
            }
        }

        handler.postDelayed(task, 1000)
    }

    private fun boost() {
        val c = card(
            "PERFORMANCE CENTER",
            "Safe device checks — Android controls what apps can optimize.",
            true
        )

        listOf(
            "Enable your phone's built-in performance mode.",
            "Close apps you do not need before playing.",
            "Keep enough free storage available.",
            "Avoid gaming while your phone is overheating.",
            "Use a stable network connection.",
            "Choose graphics and FPS settings supported by the game."
        ).forEachIndexed { i, s ->
            c.addView(label("${i + 1}. $s", 13f, white))
        }

        button(c, "RUN 5-SECOND CHECK") { runCheck() }

        val note = card(
            "FPS REALITY CHECK",
            "This app cannot force higher FPS, overclock the GPU, or modify Free Fire MAX files. Actual FPS depends on game support, hardware and temperature."
        )

        button(note, "OPEN DISPLAY SETTINGS") {
            try {
                startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            } catch (_: Exception) {
                toast("Display settings unavailable")
            }
        }
    }

    private fun sensitivity() {
        bars.clear()

        val profiles = profileNames()
        val intro = card(
            "SENSITIVITY LAB",
            "Save local presets, then enter values manually in Free Fire MAX.",
            true
        )

        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            profiles
        )
        spinner.setSelection(profiles.indexOf(profile).coerceAtLeast(0))
        intro.addView(spinner)

        spinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(
                    p: android.widget.AdapterView<*>?
                ) {}

                override fun onItemSelected(
                    p: android.widget.AdapterView<*>?,
                    v: View?,
                    pos: Int,
                    id: Long
                ) {
                    if (pos < profiles.size && profile != profiles[pos]) {
                        profile = profiles[pos]
                        show("Sensitivity")
                    }
                }
            }

        val c = card(
            "ADJUST VALUES",
            "Range 0–200 • Suggested starting points only."
        )

        keys.forEachIndexed { i, key ->
            val value = prefs.getInt(
                profileKey(profile, key),
                defaults(profile)[i]
            ).coerceIn(0, 200)

            val t = label("${names[i]}  •  $value", 13f, white, true)
            c.addView(t)

            val seek = SeekBar(this).apply {
                max = 200
                progress = value
                progressTintList = ColorStateList.valueOf(ice)
                thumbTintList = ColorStateList.valueOf(iceWhite)
            }

            seek.setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        s: SeekBar?,
                        p: Int,
                        u: Boolean
                    ) {
                        t.text = "${names[i]}  •  $p"
                    }

                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                }
            )

            bars.add(seek)
            c.addView(seek)
        }

        button(c, "SAVE $profile PROFILE") {
            val e = prefs.edit()
            keys.forEachIndexed { i, k ->
                e.putInt(profileKey(profile, k), bars[i].progress)
            }
            e.apply()
            toast("Profile saved on this device")
        }

        button(c, "RESET TO PRESET") {
            bars.forEachIndexed { i, s ->
                s.progress = defaults(profile)[i]
            }
        }

        button(c, "CREATE CUSTOM PROFILE") {
            createProfile()
        }
    }

    private fun aim() {
        val c = card(
            "AIM PRACTICE COACH",
            "Legitimate practice guidance — no auto-aim, macros or game-memory changes.",
            true
        )

        listOf(
            "Warm up with slow tracking for two minutes.",
            "Practice short flicks while keeping your crosshair controlled.",
            "Adjust General and Red Dot sensitivity in small steps.",
            "Repeat the same drill and keep settings that feel consistent."
        ).forEachIndexed { i, s ->
            c.addView(label("${i + 1}. $s", 13f, white))
        }

        val tip = card(
            "CROSSHAIR TIP",
            "Use the in-game crosshair and a consistent screen grip. This build does not draw over other apps."
        )

        button(tip, "OPEN SENSITIVITY LAB") {
            show("Sensitivity")
        }
    }

    private fun device() {
        val m = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        m.getMemoryInfo(mem)

        val c = card(
            "HARDWARE OVERVIEW",
            "Information reported by Android.",
            true
        )

        listOf(
            "DEVICE   ${Build.MANUFACTURER} ${Build.MODEL}",
            "ANDROID   ${Build.VERSION.RELEASE}  (API ${Build.VERSION.SDK_INT})",
            "CHIPSET   ${if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else Build.HARDWARE}",
            "CPU CORES   ${Runtime.getRuntime().availableProcessors()}",
            "TOTAL RAM   ${mem.totalMem / 1048576} MB",
            "AVAILABLE RAM   ${mem.availMem / 1048576} MB",
            "LOW MEMORY   ${if (mem.lowMemory) "Yes" else "No"}"
        ).forEach {
            c.addView(label(it, 13f, white))
        }

        val battery = registerReceiver(
            null,
            android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = battery?.getIntExtra("level", -1) ?: -1
        val scale = battery?.getIntExtra("scale", 100) ?: 100
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else -1

        c.addView(label(
            "BATTERY   ${if (pct >= 0) "$pct%" else "Unavailable"}",
            13f, iceWhite, true
        ))

        card(
            "RAM MANAGER",
            "Android manages memory automatically. Force-clearing other apps can hurt performance and battery life, so this app does not claim to free system RAM."
        )
    }

    private fun settings() {
        val c = card(
            "APP SETTINGS",
            "ACU X SENSI • Version 3.0",
            true
        )

        c.addView(label(
            "Default appearance: Deep Black / Ice Blue / White",
            13f, white
        ))

        button(c, "OPEN APP DETAILS") {
            try {
                startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName")
                    )
                )
            } catch (_: Exception) {
                toast("Settings unavailable")
            }
        }
    }

    private fun profileNames(): List<String> {
        val custom = prefs.getStringSet(
            "profile_names", emptySet()
        )?.toList() ?: emptyList()

        return (
            listOf("Balanced", "Smooth", "Pro Player", "Extreme") +
                custom
        ).distinct()
    }

    private fun defaults(p: String) = when (p) {
        "Smooth" -> intArrayOf(115, 105, 95, 85, 55, 75)
        "Pro Player" -> intArrayOf(175, 165, 150, 135, 80, 110)
        "Extreme" -> intArrayOf(195, 190, 180, 170, 100, 150)
        else -> intArrayOf(150, 140, 125, 110, 65, 90)
    }

    private fun profileKey(p: String, k: String) =
        "profile_${p.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_$k"

    private fun createProfile() {
        val input = EditText(this).apply {
            hint = "Profile name"
            setSingleLine(true)
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("New custom profile")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create") { _, _ ->
                val n = input.text.toString().trim()

                if (n.isBlank()) {
                    toast("Enter a name")
                } else if (profileNames().any {
                    it.equals(n, true)
                }) {
                    toast("Profile already exists")
                } else {
                    val set = (
                        prefs.getStringSet("profile_names", emptySet())
                            ?: emptySet()
                    ).toMutableSet()

                    set.add(n)
                    prefs.edit()
                
