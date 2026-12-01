
package com.sensix.optimizer

import android.app.Activity
import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 12, 18)
    private val neon = Color.rgb(0, 230, 180)
    private val white = Color.WHITE

    private lateinit var layout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val scroll = ScrollView(this)

        layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 30)
            setBackgroundColor(bg)
        }

        scroll.addView(layout)
        setContentView(scroll)

        addText("SENSI X", 32f, neon)
        addText("ULTIMATE GAMING OPTIMIZER", 13f, white)
        addText("${Build.MANUFACTURER} ${Build.MODEL}", 16f, white)

        addButton("SENSITIVITY OPTIMIZER") {
            showSensitivity()
        }

        addButton("FPS BOOSTER") {
            showBooster()
        }

        addButton("CPU / GPU INFORMATION") {
            showDevice()
        }
    }

    private fun showSensitivity() {
        layout.removeAllViews()

        addText("SENSITIVITY LAB", 25f, neon)

        val names = arrayOf(
            "General", "Red Dot", "2x Scope",
            "4x Scope", "Sniper Scope", "Free Look"
        )

        val values = intArrayOf(95, 90, 85, 75, 50, 70)

        names.forEachIndexed { index, name ->
            addText("$name: ${values[index]}", 16f, white)

            val seek = SeekBar(this)
            seek.max = 200
            seek.progress = values[index]
            seek.progressTintList =
                android.content.res.ColorStateList.valueOf(neon)

            layout.addView(seek)

            seek.setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        bar: SeekBar?, progress: Int,
                        fromUser: Boolean
                    ) {
                        if (fromUser) {
                            (layout.getChildAt(index * 2 + 1) as TextView)
                                .text = "$name: $progress"
                        }
                    }

                    override fun onStartTrackingTouch(bar: SeekBar?) {}
                    override fun onStopTrackingTouch(bar: SeekBar?) {}
                }
            )
        }

        addButton("BACK") { showHome() }
    }

    private fun showBooster() {
        layout.removeAllViews()

        addText("FPS BOOSTER", 25f, neon)

        addText("Gaming optimization tips", 18f, white)
        addText("• Enable your phone's performance mode", 15f, white)
        addText("• Close unused background apps", 15f, white)
        addText("• Use stable in-game FPS settings", 15f, white)
        addText("• Reduce graphics if FPS drops", 15f, white)
        addText("• Keep your phone cool", 15f, white)

        addButton("BACK") { showHome() }
    }

    private fun showDevice() {
        layout.removeAllViews()

        val manager =
            getSystemService(ACTIVITY_SERVICE) as ActivityManager

        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        addText("DEVICE MONITOR", 25f, neon)

        addText("Device: ${Build.MODEL}", 16f, white)
        addText("Brand: ${Build.MANUFACTURER}", 16f, white)
        addText("Android: ${Build.VERSION.RELEASE}", 16f, white)
        addText("Chipset: ${Build.HARDWARE}", 16f, white)

        addText(
            "CPU Cores: ${Runtime.getRuntime().availableProcessors()}",
            16f, white
        )

        addText(
            "Total RAM: ${memory.totalMem / 1048576} MB",
            16f, white
        )

        addText(
            "Available RAM: ${memory.availMem / 1048576} MB",
            16f, white
        )

        addText(
            "GPU: Detailed GPU information depends on device support",
            14f, white
        )

        addText(
            "Display: ${windowManager.defaultDisplay.refreshRate} Hz",
            16f, white
        )

        addButton("BACK") { showHome() }
    }

    private fun addText(
        value: String,
        size: Float,
        color: Int
    ) {
        val text = TextView(this).apply {
            this.text = value
            textSize = size
            setTextColor(color)
            setPadding(0, 12, 0, 12)
        }

        layout.addView(text)
    }

    private fun addButton(
        name: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = name
            setTextColor(Color.BLACK)
            setBackgroundColor(neon)
            gravity = Gravity.CENTER
            setOnClickListener { action() }
        }

        layout.addView(button)
    }
}
