package com.sensix.optimizer

import android.app.*
import android.os.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.provider.Settings
import android.view.*
import android.view.animation.OvershootInterpolator
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(2, 7, 13)
    private val cyan = Color.rgb(0, 195, 255)
    private val ice = Color.rgb(175, 245, 255)
    private val white = Color.rgb(240, 250, 255)
    private val muted = Color.rgb(145, 172, 190)
    private val game = "com.dts.freefiremax"
    private val prefs by lazy {
        getSharedPreferences("acu_profiles", MODE_PRIVATE)
    }

    private lateinit var body: LinearLayout
    private var profile = "Pro Player"
    private val names = listOf(
        "General", "Red Dot", "2x Scope",
        "4x Scope", "Sniper Scope", "Free Look"
    )
    private val keys = listOf(
        "general", "red", "two", "four", "sniper", "look"
    )
    private val bars = mutableListOf<SeekBar>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        splash()
    }

    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    private fun glass() =
        GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.rgb(28, 65, 88),
                Color.rgb(7, 19, 32)
            )
        ).apply {
            cornerRadius = dp(23).toFloat()
            setStroke(dp(1), Color.rgb(58, 135, 165))
        }

    private fun hero() =
        GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.rgb(18, 72, 96),
                Color.rgb(5, 17, 30)
            )
        ).apply {
            cornerRadius = dp(25).toFloat()
            setStroke(dp(1), Color.rgb(75, 190, 225))
        }

    private fun blueButton() =
        GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.rgb(215, 251, 255),
                Color.rgb(45, 199, 245)
            )
        ).apply {
            cornerRadius = dp(30).toFloat()
            setStroke(dp(1), ice)
        }

    private fun txt(
        value: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface =
            Typeface.create("sans-serif-medium", 0)
        setPadding(0, dp(3), 0, dp(3))
    }

    private fun base(title: String, nav: Boolean = true) {
        val root = LinearLayout(this).apply {
            orientation = 1
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        body = LinearLayout(this).apply {
            orientation = 1
            setPadding(dp(18), dp(18), dp(18), dp(20))
        }

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        if (nav) root.addView(bottomNav())
        setContentView(root)
    }

    private fun header(title: String) {
        body.addView(txt("ACU X SENSI  3.0", 23f, ice, true))
        body.addView(txt(
            "ULTIMATE GAMING OPTIMIZER",
            10f, muted, true
        ))
        body.addView(txt(title.uppercase(), 13f, cyan, true))
    }

    private fun card(
        title: String,
        subtitle: String = "",
        big: Boolean = false
    ): LinearLayout {
        val c = LinearLayout(this).apply {
            orientation = 1
            setPadding(dp(16), dp(15), dp(16), dp(16))
            background = if (big) hero() else glass()
            elevation = dp(5).toFloat()
        }

        c.addView(txt(title, 16f, white, true))
        if (subtitle.isNotEmpty())
            c.addView(txt(subtitle, 12f, muted))

        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = dp(13)
        body.addView(c, lp)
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
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(2, 20, 30))
            background = blueButton()
            setPadding(dp(12), dp(14), dp(12), dp(14))
            setOnClickListener {
                animate().scaleX(.96f).scaleY(.96f)
                    .setDuration(70)
                    .withEndAction {
                        animate().scaleX(1f).scaleY(1f)
                            .setDuration(180)
                            .setInterpolator(OvershootInterpolator())
                            .start()
                    }.start()
                action()
            }
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = dp(9)
        parent.addView(b, lp)
    }

    private fun bottomNav(): View {
        val nav = LinearLayout(this).apply {
            orientation = 0
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(9), dp(5), dp(10))
            background = glass()
        }

        listOf(
            "Home" to "⌂",
            "Optimize" to "ϟ",
            "Profiles" to "◎",
            "Tools" to "⌘"
        ).forEach { (name, icon) ->
            val item = LinearLayout(this).apply {
                orientation = 1
                gravity = Gravity.CENTER
                addView(txt(icon, 19f, ice, true))
                addView(txt(name, 10f, muted))
                setOnClickListener {
                    when (name) {
                        "Home" -> home()
                        "Optimize" -> optimize()
                        "Profiles" -> profiles()
                        "Tools" -> tools()
                    }
                }
            }
            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return nav
    }

    private fun splash() {
        base("Splash", false)
        body.gravity = Gravity.CENTER

        val logo = TextView(this).apply {
            text = "♛\nA X\nACU X SENSI\n3.0"
            gravity = Gravity.CENTER
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ice)
            background = hero()
            setPadding(dp(25), dp(25), dp(25), dp(25))
        }

        body.addView(logo, LinearLayout.LayoutParams(dp(245), dp(245)))
        body.addView(txt(
            "ULTIMATE GAMING OPTIMIZER",
            11f, white, true
        ).apply { gravity = Gravity.CENTER })

        body.postDelayed({ home() }, 1000)
    }

    private fun home() {
        base("Home")
        header("HOME")

        val welcome = card(
            "WELCOME BACK!",
            "Optimize  •  Control  •  Perform",
            true
        )
        welcome.addView(txt(
            "Your ultimate gaming control center",
            12f, ice
        ))

        val device = card(
            "DEVICE STATUS",
            "${Build.MANUFACTURER} ${Build.MODEL}"
        )

        val am = getSystemService(ACTIVITY_SERVICE)
                as android.app.ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)

        val used = if (mem.totalMem > 0)
            ((mem.totalMem - mem.availMem) * 100 / mem.totalMem).toInt()
        else 0

        device.addView(txt(
            "CPU: —       RAM: $used%       TEMP: —",
            13f, ice, true
        ))

        val gameCard = card("MY GAME", "Free Fire MAX")
        val installed = gameInstalled()

        gameCard.addView(txt(
            if (installed) "● Installed" else "○ Not detected",
            12f, ice
        ))

        button(
            gameCard,
            "▶  LAUNCH FREE FIRE MAX"
        ) {
            if (installed) launchGame() else openStore()
        }

        val quick = card(
            "FRAME RATE OPTIMIZER",
            "Safe device readiness check.",
            true
        )
        button(quick, "START OPTIMIZATION") {
            optimize()
        }

        val shortcuts = card(
            "GAMING TOOLS",
            "Your controls, one tap away."
        )
        button(shortcuts, "SENSITIVITY PROFILES") { profiles() }
        button(shortcuts, "AIM PRACTICE COACH") { aim() }
        button(shortcuts, "DEVICE INFORMATION") { tools() }
    }

    private fun optimize() {
        base("Optimize")
        header("OPTIMIZE")

        val c = card(
            "FRAME RATE OPTIMIZER",
            "Boost game stability & reduce lag",
            true
        )

        val orb = txt("ϟ", 55f, ice, true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(8, 70, 105))
                setStroke(dp(3), cyan)
            }
        }

        c.addView(orb, LinearLayout.LayoutParams(
            dp(130), dp(130)
        ).apply { gravity = Gravity.CENTER })

        button(c, "▶  OPTIMIZE NOW") {
            optimizing()
        }

        val tools = card("QUICK TOOLS")
        listOf(
            "🚀  FPS BOOST",
            "▱  RAM CLEANER",
            "☝  TOUCH BOOST",
            "⌁  NETWORK OPTIMIZER"
        ).forEach {
            val row = txt(it, 14f, white, true)
            row.gravity = Gravity.CENTER
            row.background = glass()
            row.setPadding(dp(10), dp(18), dp(10), dp(18))
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.bottomMargin = dp(8)
            tools.addView(row, lp)
        }

        button(tools, "FLOATING DISPLAY SETTINGS") {
            floatingInfo()
        }
    }

    private fun optimizing() {
        base("Optimizing", false)

        val percent = txt("0%", 42f, white, true)
        percent.gravity = Gravity.CENTER
        body.addView(percent)

        val status = txt("Optimizing…", 14f, muted)
        status.gravity = Gravity.CENTER
        body.addView(status)

        val progress = ProgressBar(
            this, null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progressTintList =
                android.content.res.ColorStateList.valueOf(cyan)
        }

        body.addView(progress, LinearLayout.LayoutParams(
            -1, dp(8)
        ).apply {
            topMargin = dp(20)
            bottomMargin = dp(20)
        })

        val stages = listOf(
            "Scanning device…",
            "Checking available memory…",
            "Reviewing display settings…",
            "Preparing performance profile…",
            "Finalizing…"
        )

        val rows = mutableListOf<TextView>()

        stages.forEach {
            val row = txt("◉  $it", 12f, white)
            row.background = glass()
            row.setPadding(dp(12), dp(13), dp(12), dp(13))
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.bottomMargin = dp(7)
            body.addView(row, lp)
            rows.add(row)
        }

        var step = 0
        val handler = Handler(Looper.getMainLooper())

        val task = object : Runnable {
            override fun run() {
                step++
                progress.progress = step * 20
                percent.text = "${step * 20}%"

                rows.forEachIndexed { i, row ->
                    row.text = if (i < step)
                        "✓  ${stages[i]}"
                    else "◉  ${stages[i]}"
                    row.setTextColor(if (i < step) ice else white)
                }

                if (step < 5) {
                    handler.postDelayed(this, 700)
                } else {
                    status.text = "Readiness check complete"
                    handler.postDelayed({ complete() }, 500)
                }
            }
        }

        handler.postDelayed(task, 300)
    }

    private fun complete() {
        base("Complete", false)
        body.gravity = Gravity.CENTER

        val check = txt("✓", 65f, ice, true).apply {
            gravity = Gravity.CENTER
            background = hero()
        }
        body.addView(check, LinearLayout.LayoutParams(
            dp(135), dp(135)
        ))

        body.addView(txt(
            "OPTIMIZATION COMPLETE!",
            21f, white, true
        ).apply { gravity = Gravity.CENTER })

        body.addView(txt(
            "Your device readiness check is complete.",
            13f, muted
        ).apply { gravity = Gravity.CENTER })

        val result = card(
            "CHECK RESULT",
            "No FPS increase or RAM reduction is claimed. Android controls these system functions."
        )

        button(result, "OPEN FREE FIRE MAX") {
            if (gameInstalled()) launchGame() else openStore()
        }

        button(result, "DONE") { home() }
    }

    private fun profiles() {
        base("Profiles")
        header("SENSITIVITY PROFILES")

        val c = card(
            "FREE FIRE MAX",
            "Choose your preferred profile."
        )

        listOf(
            "Pro Player",
            "Balanced",
            "Smooth",
            "Extreme"
        ).forEach { name ->
            val row = txt(
                (if (profile == name) "✓  " else "◇  ") + name,
                15f, if (profile == name) ice else white, true
            )
            row.background = glass()
            row.setPadding(dp(15), dp(17), dp(15), dp(17))
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.bottomMargin = dp(8)
            c.addView(row, lp)

            row.setOnClickListener {
                profile = name
                prefs.edit().putString("active", name).apply()
                profiles()
            }
        }

        button(c, "✎  EDIT PROFILE") {
            editSensitivity()
        }

        button(c, "✓  APPLY PROFILE") {
            toast("$profile selected. Enter values manually in game.")
        }
    }

    private fun editSensitivity() {
        base("Edit Sensitivity")
        header("EDIT SENSITIVITY")
        bars.clear()

        val c = card(
            profile,
            "Adjust each value from 0 to 200."
        )

        names.forEachIndexed { i, name ->
            val value = prefs.getInt(
                "${profile}_${keys[i]}",
                defaults()[i]
            )

            val caption = txt(
                "$name                         $value",
                12f, white, true
            )
            c.addView(caption)

            val seek = SeekBar(this).apply {
                max = 200
                progress = value.coerceIn(0, 200)
                progressTintList =
                    android.content.res.ColorStateList.valueOf(cyan)
                thumbTintList =
                    android.content.res.ColorStateList.valueOf(ice)
            }

            seek.setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        s: SeekBar?, p: Int, user: Boolean
                    ) {
                        caption.text = "$name                         $p"
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                }
            )

            bars.add(seek)
            c.addView(seek)
        }

        button(c, "✓  SAVE PROFILE") {
            val edit = prefs.edit()
            bars.forEachIndexed { i, bar ->
                edit.putInt(
                    "${profile}_${keys[i]}",
                    bar.progress
                )
            }
            edit.apply()
            toast("Profile saved")
        }

        button(c, "RESET VALUES") {
            bars.forEachIndexed { i, bar ->
                bar.progress = defaults()[i]
            }
        }
    }

    private fun aim() {
        base("Aim")
        header("AIM PRACTICE COACH")

        val c = card(
            "AIM TRAINING",
            "Practice guidance without auto-aim or game modification.",
            true
        )

        listOf(
            "Warm up with slow tracking for two minutes.",
            "Practice short flicks while controlling your crosshair.",
            "Adjust General and Red Dot in small steps.",
            "Repeat drills and keep settings that feel consistent."
        ).forEachIndexed { i, s ->
            c.addView(txt("${i + 1}. $s", 13f, white))
        }

        button(c, "OPEN SENSITIVITY PROFILES") {
            profiles()
        }
    }

    private fun tools() {
        base("Tools")
        header("TOOLS")

        val info = card(
            "DEVICE INFORMATION",
            "${Build.MANUFACTURER} ${Build.MODEL}"
        )

        val am = getSystemService(ACTIVITY_SERVICE)
                as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)

        info.addView(txt(
            "Android ${Build.VERSION.RELEASE}",
            13f, white
        ))
        info.addView(txt(
            "RAM: ${mem.availMem / 1048576} MB available",
            13f, ice
        ))
        info.addView(txt(
            "CPU cores: ${Runtime.getRuntime().availableProcessors()}",
            13f, white
        ))

        val c = card("GAMING TOOLKIT")

        listOf(
            "CPU / GPU INFO",
            "RAM MANAGER",
            "BATTERY HEALTH",
            "GAME BOOSTER",
            "APP MANAGER",
            "STORAGE SETTINGS",
            "FLOATING FPS DISPLAY"
        ).forEach { item ->
            button(c, item) {
                when (item) {
                    "APP MANAGER" -> openSettings(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName")
                    )
                    "STORAGE SETTINGS" -> openSettings(
                        Settings.ACTION_INTERNAL_STORAGE_SETTINGS
                    )
                    "FLOATING FPS DISPLAY" -> floatingInfo()
                    else -> AlertDialog.Builder(this)
                        .setTitle(item)
                        .setMessage(
                            "Android only exposes limited device information to ordinary apps."
                        )
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }
    }

    private fun floatingInfo() {
        AlertDialog.Builder(this)
            .setTitle("FLOATING DISPLAY")
            .setMessage(
                "The floating panel needs Android's Display over other apps permission. It can show display refresh rate in Hz. Actual game FPS may not be available."
            )
            .setPositiveButton("OPEN PERMISSION") { _, _ ->
                try {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                } catch (_: Exception) {
                    toast("Permission settings unavailable")
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    
private fun floatingInfo() {
    if (!Settings.canDrawOverlays(this)) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
        toast("Allow Display over other apps, then return.")
        return
    }

    try {
        val intent = Intent(this, FloatingStatsService::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        toast("Floating display enabled")
    } catch (e: Exception) {
        toast("Could not start floating display")
    }
}

private fun defaults() = when (profile) {
    "Smooth" -> intArrayOf(115, 105, 95, 85, 55, 75)
    "Pro Player" -> intArrayOf(95, 90, 85, 75, 50, 70)
    "Extreme" -> intArrayOf(190, 185, 175, 160, 95, 145)
    else -> intArrayOf(150, 140, 125, 110, 65, 90)
}

private fun gameInstalled(): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= 33) {
            packageManager.getPackageInfo(
                game,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(game, 0)
        }
        true
    } catch (_: Exception) {
        false
    }
}

private fun launchGame() {
    val intent = packageManager.getLaunchIntentForPackage(game)
    if (intent != null) {
        startActivity(intent)
    } else {
        toast("Game launch unavailable")
    }
}

private fun openStore() {
    try {
        startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=$game")
            )
        )
    } catch (_: Exception) {
        startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$game")
            )
        )
    }
}

private fun openSettings(action: String, uri: Uri? = null) {
    try {
        val intent = Intent(action)
        if (uri != null) intent.data = uri
        startActivity(intent)
    } catch (_: Exception) {
        toast("Setting unavailable")
    }
}

private fun toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
}
