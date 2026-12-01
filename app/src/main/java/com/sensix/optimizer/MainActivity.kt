
package com.sensix.optimizer

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.content.res.ColorStateList
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 12, 18)
    private val neon = Color.rgb(0, 230, 180)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 175, 190)

    private val gamePackage = "com.dts.freefiremax"
    private val prefs by lazy {
        getSharedPreferences("sensix_profiles", MODE_PRIVATE)
    }

    private lateinit var page: LinearLayout
    private var currentProfile = "Balanced"

    private val keys = listOf(
        "general", "red_dot", "scope_2x",
        "scope_4x", "sniper", "free_look"
    )

    private val names = listOf(
        "General", "Red Dot", "2X Scope",
        "4X Scope", "Sniper Scope", "Free Look"
    )

    private val bars = mutableListOf<SeekBar>()
    private val valueLabels = mutableListOf<TextView>()
    private var gpuProbe: GLSurfaceView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun preparePage() {
        val scroll = ScrollView(this)

        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(bg)
        }

        scroll.addView(page)
        setContentView(scroll)
    }

    private fun addText(
        value: String,
        size: Float = 16f,
        color: Int = white
    ): TextView {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(0, dp(8), 0, dp(8))
        }

        page.addView(view)
        return view
    }

    private fun addButton(
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.BLACK)
            backgroundTintList = ColorStateList.valueOf(neon)
            setOnClickListener { action() }
        }

        page.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }
        )
    }

    // HOME

    private fun showHome() {
        preparePage()

        addText("SENSI X", 34f, neon)
        addText("ULTIMATE GAMING OPTIMIZER", 13f, white)
        addText("VERSION 2.0", 12f, muted)

        addText("MY GAMES", 22f, neon)
        addText("FREE FIRE MAX", 21f, white)
        addText(
            if (isGameInstalled())
                "Status: Installed"
            else
                "Status: Not installed",
            14f,
            if (isGameInstalled()) neon else muted
        )

        addButton(
            if (isGameInstalled())
                "OPEN FREE FIRE MAX"
            else
                "INSTALL FREE FIRE MAX"
        ) {
            if (isGameInstalled()) {
                launchGame()
            } else {
                openGameStore()
            }
        }

        addText("GAME PROFILES", 22f, neon)

        addButton("SENSITIVITY PROFILE MANAGER") {
            showSensitivity()
        }

        addButton("FPS & PERFORMANCE CENTER") {
            showBooster()
        }

        addButton("CPU / GPU INFORMATION") {
            showDevice()
        }

        addText(
            "Your profiles are stored locally on this device.",
            13f,
            muted
        )
    }

    // FREE FIRE MAX

    private fun isGameInstalled(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= 33) {
                packageManager.getPackageInfo(
                    gamePackage,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(gamePackage, 0)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun launchGame() {
        try {
            val intent =
                packageManager.getLaunchIntentForPackage(gamePackage)

            if (intent != null) {
                startActivity(intent)
            } else {
                toast("Could not find Free Fire MAX launcher")
            }
        } catch (e: Exception) {
            toast("Unable to open Free Fire MAX")
        }
    }

    private fun openGameStore() {
        try {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$gamePackage")
                )
            )
        } catch (e: Exception) {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "https://play.google.com/store/apps/details?id=$gamePackage"
                    )
                )
            )
        }
    }

    // SENSITIVITY PROFILES

    private fun profileNames(): List<String> {
        val builtIn = listOf("Balanced", "Rush", "Sniper")
        val saved = prefs.getStringSet(
            "profile_names",
            emptySet()
        )?.toList() ?: emptyList()

        return (builtIn + saved).distinct()
    }

    private fun defaultValues(profile: String): IntArray {
        return when (profile) {
            "Rush" -> intArrayOf(185, 180, 175, 165, 90, 150)
            "Sniper" -> intArrayOf(90, 80, 70, 65, 150, 60)
            else -> intArrayOf(100, 90, 85, 75, 50, 70)
        }
    }

    private fun profileKey(profile: String, key: String): String {
        val safeName = profile.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
        return "ffmax_${safeName}_$key"
    }

    private fun loadValues() {
        val defaults = defaultValues(currentProfile)

        keys.forEachIndexed { index, key ->
            val value = prefs.getInt(
                profileKey(currentProfile, key),
                defaults[index]
            ).coerceIn(0, 200)

            if (index < bars.size) {
                bars[index].progress = value
                valueLabels[index].text =
                    "${names[index]}: $value"
            }
        }
    }

    private fun saveProfile() {
        val editor = prefs.edit()

        keys.forEachIndexed { index, key ->
            editor.putInt(
                profileKey(currentProfile, key),
                bars[index].progress
            )
        }

        editor.apply()
        toast("$currentProfile profile saved!")
    }

    private fun showSensitivity() {
        preparePage()

        bars.clear()
        valueLabels.clear()

        addText("SENSITIVITY LAB", 29f, neon)
        addText("GAME: FREE FIRE MAX", 14f, muted)
        addText("SELECT YOUR PROFILE", 17f, white)

        val profiles = profileNames()

        val spinner = Spinner(this)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            profiles
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
        page.addView(spinner)

        spinner.setSelection(
            profiles.indexOf(currentProfile).coerceAtLeast(0)
        )

        spinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    if (position < profiles.size) {
                        val selected = profiles[position]

                        if (selected != currentProfile) {
                            currentProfile = selected
                            loadValues()
                        }
                    }
                }
            }

        addText("ADJUST SENSITIVITY", 20f, neon)
        addText(
            "Range: 0–200. These are editable starting values.",
            13f,
            muted
        )

        keys.forEachIndexed { index, key ->

            val initial = prefs.getInt(
                profileKey(currentProfile, key),
                defaultValues(currentProfile)[index]
            ).coerceIn(0, 200)

            val label = addText(
                "${names[index]}: $initial",
                16f,
                white
            )

            valueLabels.add(label)

            val bar = SeekBar(this).apply {
                max = 200
                progress = initial
                progressTintList =
                    ColorStateList.valueOf(neon)
                thumbTintList =
                    ColorStateList.valueOf(neon)
            }

            bar.setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        label.text =
                            "${names[index]}: $progress"
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {}
                }
            )

            bars.add(bar)
            page.addView(bar)
        }

        addButton("SAVE PROFILE") {
            saveProfile()
        }

        addButton("RESET PROFILE") {
            val defaults = defaultValues(currentProfile)

            bars.forEachIndexed { index, bar ->
                bar.progress = defaults[index]
            }

            toast("Default values restored. Tap SAVE PROFILE.")
        }

        addButton("CREATE CUSTOM PROFILE") {
            createProfile()
        }

        addButton("BACK TO HOME") {
            showHome()
        }
    }

    private fun createProfile() {
        val input = EditText(this).apply {
            hint = "Enter profile name"
            setSingleLine(true)
        }

        AlertDialog.Builder(this)
            .setTitle("Create custom profile")
            .setView(input)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("CREATE") { _, _ ->

                val name = input.text.toString().trim()

                if (name.isEmpty()) {
                    toast("Enter a profile name")
                } else if (profileNames().any {
                        it.equals(name, ignoreCase = true)
                    }) {
                    toast("Profile already exists")
                } else {
                    val profiles =
                        (prefs.getStringSet(
                            "profile_names",
                            emptySet()
                        ) ?: emptySet()).toMutableSet()

                    profiles.add(name)

                    prefs.edit()
                        .putStringSet("profile_names", profiles)
                        .apply()

                    currentProfile = name
                    showSensitivity()
                    toast("Custom profile created")
                }
            }
            .show()
    }

    // FPS AND PERFORMANCE

    private fun showBooster() {
        preparePage()

        addText("PERFORMANCE CENTER", 27f, neon)
        addText("SAFE GAMING OPTIMIZATION", 14f, muted)

        addText("BEFORE PLAYING", 19f, white)

        addText("1. Enable your phone's performance mode.")
        addText("2. Close unnecessary background apps.")
        addText("3. Keep enough free storage.")
        addText("4. Avoid playing while your phone is overheating.")
        addText("5. Use a stable network connection.")
        addText("6. Choose suitable graphics and FPS settings in-game.")

        addText("DISPLAY SETTINGS", 19f, neon)

        addButton("OPEN DISPLAY SETTINGS") {
            try {
                startActivity(
                    Intent(Settings.ACTION_DISPLAY_SETTINGS)
                )
            } catch (e: Exception) {
                toast("Display settings unavailable")
            }
        }

        addText(
            "Note: SENSI X cannot force another game's FPS higher. " +
                "Actual FPS depends on game support and device hardware.",
            13f,
            muted
        )

        addButton("BACK TO HOME") {
            showHome()
        }
    }

    // CPU / GPU INFORMATION

    private fun showDevice() {
        preparePage()

        addText("DEVICE MONITOR", 28f, neon)

        val manager =
            getSystemService(ACTIVITY_SERVICE) as ActivityManager

        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        addText("DEVICE: ${Build.MANUFACTURER} ${Build.MODEL}")
        addText("ANDROID: ${Build.VERSION.RELEASE}")
        addText("ANDROID API: ${Build.VERSION.SDK_INT}")
        addText("HARDWARE: ${Build.HARDWARE}")
        addText(
            "CHIPSET: ${
                if (Build.VERSION.SDK_INT >= 31)
                    Build.SOC_MODEL
                else
                    Build.HARDWARE
            }"
        )

        addText(
            "CPU CORES: ${
                Runtime.getRuntime().availableProcessors()
            }"
        )

        addText(
            "TOTAL RAM: ${memory.totalMem / 1048576} MB"
        )

        addText(
            "AVAILABLE RAM: ${memory.availMem / 1048576} MB"
        )

        @Suppress("DEPRECATION")
        val refreshRate = windowManager.defaultDisplay.refreshRate

        addText(
            "DISPLAY REFRESH RATE: ${refreshRate.toInt()} Hz"
        )

        val gpuText = addText(
            "GPU: Reading graphics information...",
            15f,
            neon
        )

        val probe = GLSurfaceView(this)
        gpuProbe = probe

        probe.setEGLContextClientVersion(2)

        probe.setRenderer(
            object : GLSurfaceView.Renderer {

                override fun onSurfaceCreated(
                    gl: GL10?,
                    config: EGLConfig?
                ) {
                    val vendor =
                        GLES20.glGetString(GLES20.GL_VENDOR)
                            ?: "Unknown"

                    val renderer =
                        GLES20.glGetString(GLES20.GL_RENDERER)
                            ?: "Unavailable"

                    runOnUiThread {
                        gpuText.text =
                            "GPU: $renderer\nGPU Vendor: $vendor"

                        (probe.parent as? ViewGroup)
                            ?.removeView(probe)

                        gpuProbe = null
                    }
                }

                override fun onSurfaceChanged(
                    gl: GL10?,
                    width: Int,
                    height: Int
                ) {}

                override fun onDrawFrame(gl: GL10?) {}
            }
        )

        probe.renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY

        page.addView(
            probe,
            LinearLayout.LayoutParams(1, 1)
        )

        probe.requestRender()

        addButton("BACK TO HOME") {
            showHome()
        }
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onPause() {
        gpuProbe?.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        gpuProbe?.onResume()
    }
}
