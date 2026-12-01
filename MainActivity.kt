package com.sensix.optimizer

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.opengl.GLSurfaceView
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.io.RandomAccessFile
import java.util.Locale
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import android.opengl.GLSurfaceView.Renderer

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 12, 18)
    private val panel = Color.rgb(22, 26, 36)
    private val neon = Color.rgb(0, 230, 180)
    private val muted = Color.rgb(165, 174, 190)
    private lateinit var root: LinearLayout
    private var sensitivityValues = intArrayOf(95, 90, 85, 75, 50, 70)
    private val labels = arrayOf("General", "Red Dot", "2x Scope", "4x Scope", "Sniper Scope", "Free Look")
    private var cpuRenderer = "Reading GPU information…"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildHome()
        readGpuInfo()
    }

    private fun buildHome() {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            setBackgroundColor(bg)
        }
        scroll.addView(root)
        setContentView(scroll)

        text(root, "SENSI X", 30f, Color.WHITE, true)
        text(root, "MOBILE GAMING CONTROL CENTER", 11f, neon, true)
        text(root, "Optimize your setup. Understand your device.", 13f, muted, false)
        space(root, 18)

        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        root.addView(nav)
        button(nav, "SENSI LAB") { showSensitivity() }
        button(nav, "FPS BOOST") { showBooster() }
        button(nav, "DEVICE") { showDevice() }

        space(root, 16)
        section("QUICK OVERVIEW")
        infoCard("Device", "${Build.MANUFACTURER} ${Build.MODEL}")
        infoCard("Android", "Android ${Build.VERSION.RELEASE}  •  API ${Build.VERSION.SDK_INT}")
        infoCard("Display refresh rate", "${windowManager.defaultDisplay.refreshRate.toInt()} Hz (current display mode)")
        space(root, 10)
        section("YOUR GAMING TOOLKIT")
        actionCard("🎯  Sensitivity Optimizer", "Build a starting profile for your game and playstyle.") { showSensitivity() }
        actionCard("⚡  FPS & Performance", "Safe Android settings and performance guidance.") { showBooster() }
        actionCard("📊  CPU / GPU / RAM", "View device hardware details and available live metrics.") { showDevice() }
        space(root, 12)
        text(root, "SENSI X  •  VERSION 1.0", 10f, muted, true)
    }

    private fun clearContent() {
        root.removeAllViews()
        text(root, "‹  SENSI X", 22f, Color.WHITE, true)
        space(root, 12)
    }

    private fun showSensitivity() {
        clearContent()
        section("SENSITIVITY LAB")
        text(root, "A starting point, not a guaranteed headshot setting. Tune in Training Ground.", 13f, muted, false)
        space(root, 12)
        val profile = Spinner(this)
        val options = arrayOf("Balanced", "Aggressive drag", "Precision control", "Low-end device")
        profile.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
        root.addView(profile)
        profile.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                sensitivityValues = when(position) {
                    1 -> intArrayOf(100, 96, 90, 82, 55, 75)
                    2 -> intArrayOf(88, 82, 78, 68, 42, 60)
                    3 -> intArrayOf(92, 88, 82, 72, 48, 65)
                    else -> intArrayOf(95, 90, 85, 75, 50, 70)
                }
                renderSliders()
            }
        }
        val sliders = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(sliders)
        fun render() {
            sliders.removeAllViews()
            labels.forEachIndexed { index, name ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(8), dp(12), dp(8)); setBackgroundColor(panel) }
                val label = TextView(this).apply { setTextColor(Color.WHITE); textSize = 14f; text = "$name  •  ${sensitivityValues[index]}" }
                row.addView(label)
                val seek = SeekBar(this).apply { max = 200; progress = sensitivityValues[index] }
                seek.progressTintList = android.content.res.ColorStateList.valueOf(neon)
                seek.thumbTintList = android.content.res.ColorStateList.valueOf(neon)
                seek.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { if(fromUser) { sensitivityValues[index]=p; label.text="$name  •  $p" } }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
                row.addView(seek)
                val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(8); sliders.addView(row, lp)
            }
            val copy = TextView(this).apply { text = "Copy settings"; gravity = Gravity.CENTER; setTextColor(bg); setBackgroundColor(neon); setPadding(0, dp(12), 0, dp(12)); setOnClickListener {
                val result = labels.indices.joinToString("\n") { "${labels[it]}: ${sensitivityValues[it]}" }
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("SENSI X settings", result))
                Toast.makeText(this@MainActivity, "Sensitivity profile copied", Toast.LENGTH_SHORT).show()
            } }
            sliders.addView(copy)
        }
        // Initial slider rendering; spinner changes refresh the list.
        renderSlidersCallback = { render() }
        render()
        space(root, 10)
        text(root, "Tip: Change one slider at a time and test your aim for a few minutes before adjusting again.", 12f, muted, false)
    }
    private var renderSlidersCallback: (() -> Unit)? = null
    private fun renderSliders() { renderSlidersCallback?.invoke() }

    private fun showBooster() {
        clearContent()
        section("FPS BOOSTER")
        infoCard("Refresh rate", "Use the highest refresh-rate option supported by your phone and game.")
        infoCard("Battery mode", "For gaming, try the phone's built-in performance mode. It may increase heat and battery use.")
        infoCard("Background activity", "Close apps you are not using. Avoid force-stopping system services or using unknown booster apps.")
        infoCard("Game graphics", "If frames drop, lower shadows/effects and choose a stable in-game FPS option.")
        infoCard("Thermals", "Remove a thick case, avoid charging during long sessions, and let the phone cool if it gets hot.")
        space(root, 12)
        actionCard("Open display settings", "Look for refresh rate / motion smoothness options.") {
            try { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) } catch (_: Exception) { toast("Settings unavailable") }
        }
        actionCard("Open app settings", "Manage battery use and permissions for individual apps.") {
            try { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) } catch (_: Exception) { toast("Settings unavailable") }
        }
        space(root, 10)
        text(root, "Important: SENSI X does not overclock the CPU/GPU, unlock hidden FPS, or guarantee higher in-game FPS. Android restricts these controls for safety.", 12f, muted, false)
    }

    private fun showDevice() {
        clearContent()
        section("DEVICE MONITOR")
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)
        val total = mem.totalMem / (1024L*1024L)
        val avail = mem.availMem / (1024L*1024L)
        infoCard("Manufacturer / model", "${Build.MANUFACTURER} ${Build.MODEL}")
        infoCard("Chipset identifier", "${Build.HARDWARE}  •  ${Build.BOARD}")
        infoCard("CPU architecture", Build.SUPPORTED_ABIS.joinToString())
        infoCard("CPU cores", Runtime.getRuntime().availableProcessors().toString())
        infoCard("RAM", "${total} MB total  •  ${avail} MB available")
        infoCard("GPU renderer", cpuRenderer)
        infoCard("Display refresh rate", "${windowManager.defaultDisplay.refreshRate} Hz")
        infoCard("Thermal status", thermalStatus())
        space(root, 12)
        val refresh = TextView(this).apply {
            text = "REFRESH METRICS"; gravity = Gravity.CENTER; setTextColor(bg); setBackgroundColor(neon); setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { showDevice() }
        }
        root.addView(refresh)
        space(root, 10)
        text(root, "Notes: Android does not expose reliable per-game FPS or detailed CPU/GPU utilization to ordinary apps on every device. GPU name is read from the OpenGL renderer when available. Temperature is a system thermal status, not a precise chip temperature.", 12f, muted, false)
    }

    private fun readGpuInfo() {
        try {
            val gl = GLSurfaceView(this)
            gl.setEGLContextClientVersion(2)
            gl.setRenderer(object: Renderer {
                override fun onSurfaceCreated(g: GL10?, c: EGLConfig?) {
                    val vendor = g?.glGetString(GL10.GL_VENDOR) ?: "Unknown vendor"
                    val renderer = g?.glGetString(GL10.GL_RENDERER) ?: "Unknown renderer"
                    runOnUiThread { cpuRenderer = "$renderer ($vendor)" }
                    gl.onPause()
                }
                override fun onSurfaceChanged(g: GL10?, w: Int, h: Int) {}
                override fun onDrawFrame(g: GL10?) {}
            })
            // Attach a tiny, non-visible surface so Android creates the GL context.
            root.addView(gl, LinearLayout.LayoutParams(1, 1))
        } catch (_: Exception) { cpuRenderer = "Not available on this device" }
    }

    private fun thermalStatus(): String {
        if (Build.VERSION.SDK_INT >= 29) {
            val pm = getSystemService(POWER_SERVICE) as android.os.PowerManager
            return when(pm.currentThermalStatus) {
                0 -> "None"
                1 -> "Light"
                2 -> "Moderate"
                3 -> "Severe"
                4 -> "Critical"
                5 -> "Emergency"
                else -> "Unknown"
            }
        }
        return "Not exposed by this Android version"
    }

    private fun section(s: String) { text(root, s, 17f, neon, true); space(root, 8) }
    private fun infoCard(title: String, value: String) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); setBackgroundColor(panel) }
        text(box, title.uppercase(Locale.getDefault()), 10f, muted, true)
        text(box, value, 15f, Color.WHITE, false)
        val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(8); root.addView(box, lp)
    }
    private fun actionCard(title: String, desc: String, action: () -> Unit) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); setBackgroundColor(panel); isClickable = true; isFocusable = true; setOnClickListener { action() } }
        text(box, title, 16f, Color.WHITE, true); text(box, desc, 12f, muted, false)
        val lp = LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(9); root.addView(box, lp)
    }
    private fun button(parent: LinearLayout, label: String, action: () -> Unit) {
        val b = TextView(this).apply { text = label; gravity = Gravity.CENTER; textSize = 10f; setTextColor(neon); setPadding(dp(8), dp(12), dp(8), dp(12)); setBackgroundColor(panel); setOnClickListener { action() } }
        val lp = LinearLayout.LayoutParams(0, -2, 1f); lp.marginEnd = dp(5); parent.addView(b, lp)
    }
    private fun text(parent: LinearLayout, value: String, size: Float, color: Int, bold: Boolean) {
        val t = TextView(this).apply { text = value; textSize = size; setTextColor(color); if(bold) setTypeface(null, android.graphics.Typeface.BOLD) }
        parent.addView(t)
    }
    private fun space(parent: LinearLayout, h: Int) { val v=View(this); parent.addView(v, LinearLayout.LayoutParams(1, dp(h))) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
