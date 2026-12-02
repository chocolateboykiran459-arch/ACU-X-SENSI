package com.sensix.optimizer

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.*
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(3, 8, 15)
    private val cyan = Color.rgb(45, 205, 255)
    private val ice = Color.rgb(205, 248, 255)
    private val muted = Color.rgb(150, 185, 202)
    private val game = "com.dts.freefiremax"
    private val prefs by lazy { getSharedPreferences("acu_sensi", MODE_PRIVATE) }
    private lateinit var body: LinearLayout
    private var profile = "Pro Player"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        profile = prefs.getString("profile", "Pro Player") ?: "Pro Player"
        home()
    }

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()

    private fun shape(top: Int, bottom: Int, radius: Int = 22): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(top, bottom)).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(64, 150, 185))
        }

    private fun text(s: String, size: Float = 14f, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply {
            text = s
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(3), 0, dp(3))
        }

    private fun page(section: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(24))
        }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(nav())
        setContentView(root)
        body.addView(text("ACU X SENSI", 27f, ice, true))
        body.addView(text("LIQUID GLASS GAMING SUITE  •  VERSION 3.0", 10f, muted))
        body.addView(text(section.uppercase(Locale.US), 13f, cyan, true))
        gap(12)
    }

    private fun gap(n: Int) {
        body.addView(View(this), LinearLayout.LayoutParams(1, dp(n)))
    }

    private fun card(title: String, subtitle: String = "", hero: Boolean = false): LinearLayout {
        val c = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(16))
            background = if (hero) shape(Color.rgb(18, 83, 110), Color.rgb(5, 18, 31), 26)
                        else shape(Color.rgb(23, 54, 72), Color.rgb(8, 17, 29))
            elevation = dp(3).toFloat()
        }
        c.addView(text(title, 17f, Color.WHITE, true))
        if (subtitle.isNotBlank()) c.addView(text(subtitle, 12f, muted))
        val p = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(13) }
        body.addView(c, p)
        return c
    }

    private fun button(parent: LinearLayout, title: String, action: () -> Unit) {
        val b = TextView(this).apply {
            text = title
            gravity = Gravity.CENTER
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(2, 25, 37))
            background = shape(Color.rgb(215, 251, 255), Color.rgb(43, 187, 235), 30)
            setPadding(dp(10), dp(14), dp(10), dp(14))
            setOnClickListener {
                animate().scaleX(.97f).scaleY(.97f).setDuration(70).withEndAction {
                    animate().scaleX(1f).scaleY(1f).setDuration(130).start()
                }.start()
                action()
            }
        }
        parent.addView(b, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
    }

    private fun row(parent: LinearLayout, name: String, value: String) {
        val r = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(7), 0, dp(7))
        }
        r.addView(text(name, 12f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        r.addView(text(value, 13f, ice, true))
        parent.addView(r)
    }

    private fun nav(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = shape(Color.rgb(12, 29, 43), Color.rgb(4, 12, 22), 28)
            setPadding(dp(3), dp(8), dp(3), dp(9))
        }
        listOf("⌂" to "Home", "ϟ" to "Boost", "◎" to "Sensi", "⌘" to "Tools").forEach { item ->
            val tab = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                addView(text(item.first, 20f, ice, true))
                addView(text(item.second, 10f, muted))
                setOnClickListener {
                    when (item.second) {
                        "Home" -> home()
                        "Boost" -> optimize()
                        "Sensi" -> profiles()
                        else -> tools()
                    }
                }
            }
            bar.addView(tab, LinearLayout.LayoutParams(0, -2, 1f))
        }
        return bar
    }

    private fun home() {
        page("Home")
        val welcome = card("READY FOR YOUR NEXT MATCH",
            "A focused gaming dashboard for Free Fire MAX.", true)
        welcome.addView(text("FREE FIRE MAX  •  " + if (installed()) "DETECTED" else "NOT DETECTED", 13f, ice, true))
        button(welcome, "LAUNCH FREE FIRE MAX  ↗") {
            if (installed()) launchGame() else store()
        }
        val device = card("DEVICE STATUS", "${Build.MANUFACTURER} ${Build.MODEL}")
        row(device, "Available RAM", "${memory().availMem / 1048576} MB")
        row(device, "RAM usage estimate", "${ramPercent()}%")
        row(device, "Battery", battery())
        row(device, "Display refresh", "${refresh()} Hz")
        val quick = card("QUICK OPTIMIZE", "Five-second device readiness check.", true)
        button(quick, "START 5-SECOND CHECK") { checkDevice() }
        val tools = card("GAMING TOOLS", "Your controls, one tap away.")
        button(tools, "SENSITIVITY PROFILES") { profiles() }
        button(tools, "AIM PRACTICE COACH") { aim() }
        button(tools, "DEVICE & HARDWARE") { tools() }
        button(tools, "FLOATING FPS DISPLAY") { floating() }
    }

    private fun optimize() {
        page("Frame rate optimizer")
        val c = card("DEVICE READINESS", "Safe device checks and recommendations.", true)
        row(c, "Available RAM", "${memory().availMem / 1048576} MB")
        row(c, "Battery", battery())
        row(c, "Refresh rate", "${refresh()} Hz")
        button(c, "OPTIMIZE NOW") { checkDevice() }
        val tips = card("PERFORMANCE TIPS")
        listOf("Close unused apps before playing.", "Keep your phone cool.",
            "Use a stable network connection.", "Keep storage free.",
            "Choose sustainable in-game graphics settings.").forEachIndexed { i, s ->
            tips.addView(text("${i + 1}. $s", 12f))
        }
        button(tips, "FLOATING DISPLAY") { floating() }
    }

    private fun checkDevice() {
        page("Optimizing")
        val pct = text("0%", 40f, ice, true).apply { gravity = Gravity.CENTER }
        body.addView(pct)
        val status = text("Scanning device…", 13f, muted)
        body.addView(status)
        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(cyan)
        }
        body.addView(bar, LinearLayout.LayoutParams(-1, dp(8)))
        val stages = listOf("Scanning device", "Checking available memory",
            "Checking battery", "Reading display refresh rate", "Preparing recommendations")
        val rows = stages.map {
            text("◉  $it", 12f).also { t ->
                t.background = shape(Color.rgb(20, 48, 65), Color.rgb(5, 15, 26))
                t.setPadding(dp(12), dp(12), dp(12), dp(12))
                body.addView(t, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
            }
        }
        var step = 0
        val h = Handler(Looper.getMainLooper())
        val task = object : Runnable {
            override fun run() {
                step++
                pct.text = "${step * 20}%"
                bar.progress = step * 20
                status.text = if (step == 5) "Check complete" else "Checking…"
                rows.forEachIndexed { i, t -> t.text = (if (i < step) "✓  " else "◉  ") + stages[i] }
                if (step < 5) h.postDelayed(this, 1000) else h.postDelayed({ result() }, 500)
            }
        }
        h.postDelayed(task, 250)
    }

    private fun result() {
        page("Optimization complete")
        body.gravity = Gravity.CENTER_HORIZONTAL
        body.addView(text("✓", 65f, ice, true).apply { gravity = Gravity.CENTER })
        body.addView(text("OPTIMIZATION CHECK COMPLETE", 19f, Color.WHITE, true))
        body.addView(text("Readiness checked. No overclocking or guaranteed FPS increase.", 12f, muted))
        val c = card("RESULT SUMMARY")
        row(c, "Available RAM", "${memory().availMem / 1048576} MB")
        row(c, "Battery", battery())
        row(c, "Refresh rate", "${refresh()} Hz")
        button(c, "OPEN FREE FIRE MAX") { if (installed()) launchGame() else store() }
        button(c, "DONE") { home() }
    }

    private fun profiles() {
        page("Sensitivity profiles")
        val c = card("SELECT PROFILE", "Values are saved on this phone; apply manually in game.")
        listOf("Pro Player", "Balanced", "Smooth", "Extreme").forEach { p ->
            button(c, (if (profile == p) "✓  " else "") + p) {
                profile = p
                prefs.edit().putString("profile", p).apply()
                profiles()
            }
        }
        button(c, "EDIT SENSITIVITY") { editSensitivity() }
    }

    private val labels = listOf("General", "Red Dot", "2x Scope", "4x Scope", "Sniper Scope", "Free Look")
    private val keys = listOf("g", "r", "2", "4", "s", "f")
    private fun defaults() = when (profile) {
        "Smooth" -> intArrayOf(115, 105, 95, 85, 55, 75)
        "Extreme" -> intArrayOf(190, 185, 175, 160, 95, 145)
        "Balanced" -> intArrayOf(150, 140, 125, 110, 65, 90)
        else -> intArrayOf(95, 90, 85, 75, 50, 70)
    }

    private fun editSensitivity() {
        page("Edit sensitivity")
        val c = card(profile, "Adjust values from 0 to 200.")
        val bars = mutableListOf<SeekBar>()
        labels.forEachIndexed { i, name ->
            val k = "${profile}_${keys[i]}"
            val value = prefs.getInt(k, defaults()[i])
            val caption = text("$name                         $value", 12f, ice, true)
            c.addView(caption)
            val seek = SeekBar(this).apply {
                max = 200
                progress = value
                progressTintList = android.content.res.ColorStateList.valueOf(cyan)
                thumbTintList = android.content.res.ColorStateList.valueOf(ice)
            }
            seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, v: Int, user: Boolean) {
                    caption.text = "$name                         $v"
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
            bars.add(seek)
            c.addView(seek)
        }
        button(c, "SAVE PROFILE") {
            val e = prefs.edit()
            bars.forEachIndexed { i, s -> e.putInt("${profile}_${keys[i]}", s.progress) }
            e.apply()
            toast("Profile saved")
            profiles()
        }
        button(c, "RESET VALUES") { bars.forEachIndexed { i, s -> s.progress = defaults()[i] } }
    }

    private fun aim() {
        page("Aim practice coach")
        val c = card("PRACTICE YOUR AIM",
            "Practice guidance only. No auto-aim or game modification.", true)
        listOf("Track a moving target smoothly.", "Practice short controlled flicks.",
            "Use repeatable drag movements.", "Change one sensitivity value at a time.",
            "Keep settings that feel consistent.").forEachIndexed { i, s ->
            c.addView(text("${i + 1}. $s", 13f))
        }
        button(c, "OPEN SENSITIVITY PROFILES") { profiles() }
    }

    private fun tools() {
        page("Tools")
        val d = card("DEVICE INFORMATION", "${Build.MANUFACTURER} ${Build.MODEL}")
        row(d, "Android version", Build.VERSION.RELEASE ?: "Unknown")
        row(d, "SDK", Build.VERSION.SDK_INT.toString())
        row(d, "CPU cores", Runtime.getRuntime().availableProcessors().toString())
        row(d, "Refresh rate", "${refresh()} Hz")
        row(d, "Battery", battery())
        val r = card("RAM MANAGER", "Android controls memory; this app cannot force-clear other apps.")
        row(r, "Total RAM", "${memory().totalMem / 1048576} MB")
        row(r, "Available RAM", "${memory().availMem / 1048576} MB")
        row(r, "Estimated use", "${ramPercent()}%")
        val n = card("NETWORK")
        row(n, "Connection", network())
        val s = card("SYSTEM SHORTCUTS")
        button(s, "APP SETTINGS") { setting(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")) }
        button(s, "DISPLAY SETTINGS") { setting(Settings.ACTION_DISPLAY_SETTINGS) }
        button(s, "BATTERY SETTINGS") { setting(Settings.ACTION_BATTERY_SAVER_SETTINGS) }
        button(s, "FLOATING FPS DISPLAY") { floating() }
    }

    private fun floating() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this).setTitle("Allow floating display")
                .setMessage("Allow ACU X SENSI to display its draggable panel over other apps.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("OPEN SETTINGS") { _, _ ->
                    try {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")))
                    } catch (_: Exception) { toast("Could not open overlay settings") }
                }.show()
            return
        }
        try {
            val i = Intent(this, FloatingStatsService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            toast("Floating display started")
        } catch (_: Exception) { toast("Could not start floating display") }
    }

    private fun memory(): ActivityManager.MemoryInfo {
        val m = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        return ActivityManager.MemoryInfo().also { m.getMemoryInfo(it) }
    }

    private fun ramPercent(): Int {
        val m = memory()
        if (m.totalMem <= 0) return 0
        return (((m.totalMem - m.availMem) * 100) / m.totalMem).toInt().coerceIn(0, 100)
    }

    private fun battery(): String {
        val b = getSystemService(BATTERY_SERVICE) as BatteryManager
        val n = b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return if (n in 0..100) "$n%" else "Unavailable"
    }

    private fun refresh(): Int = try {
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.refreshRate.toInt()
    } catch (_: Exception) { 0 }

    private fun network(): String {
        return try {
            val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            val n = cm.activeNetwork
            if (n == null) {
                "Offline"
            } else {
                val c = cm.getNetworkCapabilities(n)
                when {
                    c == null -> "Unknown"
                    c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                    c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
                    else -> "Connected"
                }
            }
        } catch (_: Exception) {
            "Unavailable"
        }
    }

    private fun installed(): Boolean = try {
        if (Build.VERSION.SDK_INT >= 33) {
            packageManager.getPackageInfo(game, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(game, 0)
        }
        true
    } catch (_: Exception) { false }

    private fun launchGame() {
        val i = packageManager.getLaunchIntentForPackage(game)
        if (i != null) startActivity(i) else toast("Game could not be launched")
    }

    private fun store() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$game")))
        } catch (_: Exception) {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$game")))
        }
    }

    private fun setting(action: String, uri: Uri? = null) {
        try {
            val i = Intent(action)
            if (uri != null) i.data = uri
            startActivity(i)
        } catch (_: Exception) { toast("Setting unavailable") }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
