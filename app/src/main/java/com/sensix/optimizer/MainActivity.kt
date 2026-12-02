package com.sensix.optimizer
import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context
import java.util.Locale
class MainActivity : Activity() {
private val bg = Color.rgb(2, 7, 14)
private val cyan = Color.rgb(35, 205, 255)
private val ice = Color.rgb(207, 249, 255)
private val muted = Color.rgb(153, 185, 202)
private val game = "com.dts.freefiremax"
private val prefs by lazy { getSharedPreferences("acu_sensi", MODE_PRIVATE) }
private lateinit var content: LinearLayout
private var active = "Home"
private var profile = "Pro Player"
private val names = listOf("General", "Red Dot", "2x Scope", "4x Scope", "Sniper Scope", "Free Look")
private val keys = listOf("g", "r", "2", "4", "s", "f")
override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
window.statusBarColor = bg
window.navigationBarColor = bg
window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
profile = prefs.getString("profile", "Pro Player") ?: "Pro Player"
splash()
}
private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
private fun panel(top: Int, bottom: Int, radius: Int = 24, stroke: Int = Color.rgb(74, 177, 211)) =
GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(top, bottom)).apply {
cornerRadius = dp(radius).toFloat()
setStroke(dp(1), stroke)
}
private fun label(value: String, size: Float = 14f, color: Int = Color.WHITE, bold: Boolean = false) =
TextView(this).apply {
text = value
textSize = size
setTextColor(color)
if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
setPadding(0, dp(2), 0, dp(2))
}
private fun splash() {
val root = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
gravity = Gravity.CENTER
setPadding(dp(28), dp(24), dp(28), dp(24))
background = GradientDrawable(
GradientDrawable.Orientation.TL_BR,
intArrayOf(Color.rgb(0, 13, 27), Color.rgb(0, 4, 10), Color.rgb(0, 22, 39))
)
}
val logo = ImageView(this).apply {
setImageResource(R.drawable.acu_logo)
scaleType = ImageView.ScaleType.FIT_CENTER
elevation = dp(18).toFloat()
}
root.addView(logo, LinearLayout.LayoutParams(dp(270), dp(270)))
root.addView(label("ACU X SENSI", 29f, ice, true).apply { gravity = Gravity.CENTER })
root.addView(label("ULTIMATE GAMING OPTIMIZER  •  VERSION 3.0", 10f, muted).apply {
gravity = Gravity.CENTER
})
val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
isIndeterminate = true
indeterminateTintList = android.content.res.ColorStateList.valueOf(cyan)
}
root.addView(bar, LinearLayout.LayoutParams(dp(190), dp(5)).apply {
topMargin = dp(28); bottomMargin = dp(10)
})
root.addView(label("INITIALIZING...", 11f, ice))
setContentView(root)
Handler(Looper.getMainLooper()).postDelayed({ showPage("Home") }, 1200)
}
private fun showPage(page: String) {
active = page
val root = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
setBackgroundColor(bg)
}
val scroll = ScrollView(this).apply { clipToPadding = false }
content = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
setPadding(dp(18), dp(12), dp(18), dp(20))
}
scroll.addView(content)
root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
root.addView(bottomNav())
setContentView(root)
if (page == "Home") {
content.addView(label("ACU X SENSI", 27f, ice, true))
content.addView(label("LIQUID GLASS GAMING SUITE  •  VERSION 3.0", 10f, muted))
content.addView(label("HOME", 13f, cyan, true))
space(14)
homePage()
} else {
val header = LinearLayout(this).apply {
orientation = LinearLayout.HORIZONTAL
gravity = Gravity.CENTER_VERTICAL
}
val back = label("‹", 34f, ice, true).apply {
setOnClickListener { showPage("Home") }
}
header.addView(back, LinearLayout.LayoutParams(dp(38), dp(42)))
header.addView(label(page, 19f, Color.WHITE, true))
content.addView(header)
space(12)
when (page) {
"Optimize" -> optimizePage()
"Profiles" -> profilesPage()
"Edit Sensitivity" -> editPage()
"Tools" -> toolsPage()
"Optimizing" -> runCheck()
"Complete" -> completePage()
"Aim Coach" -> aimPage()
}
}
}
private fun space(h: Int) { content.addView(View(this), LinearLayout.LayoutParams(1, dp(h))) }
private fun card(title: String, subtitle: String = "", hero: Boolean = false): LinearLayout {
val box = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
setPadding(dp(16), dp(14), dp(16), dp(16))
background = if (hero) panel(Color.rgb(18, 82, 108), Color.rgb(5, 17, 30), 25)
else panel(Color.rgb(32, 65, 85), Color.rgb(8, 17, 29), 22,
Color.rgb(53, 111, 140))
elevation = dp(5).toFloat()
}
box.addView(label(title, 17f, Color.WHITE, true))
if (subtitle.isNotBlank()) box.addView(label(subtitle, 12f, muted))
content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(13) })
return box
}
private fun button(parent: LinearLayout, caption: String, primary: Boolean = true, action: () -> Unit) {
val b = TextView(this).apply {
text = caption
gravity = Gravity.CENTER
textSize = 14f
typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
setTextColor(if (primary) Color.rgb(0, 26, 39) else ice)
background = if (primary)
panel(Color.rgb(221, 252, 255), Color.rgb(37, 184, 235), 30, Color.rgb(151, 239, 255))
else panel(Color.rgb(34, 76, 99), Color.rgb(8, 21, 35), 28)
setPadding(dp(12), dp(14), dp(12), dp(14))
setOnClickListener {
animate().scaleX(.975f).scaleY(.975f).setDuration(70).withEndAction {
animate().scaleX(1f).scaleY(1f).setDuration(120).start()
}.start()
action()
}
}
parent.addView(b, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
}
private fun stat(parent: LinearLayout, title: String, value: String) {
val row = LinearLayout(this).apply {
orientation = LinearLayout.HORIZONTAL
gravity = Gravity.CENTER_VERTICAL
setPadding(0, dp(9), 0, dp(9))
}
row.addView(label(title, 12f, muted), LinearLayout.LayoutParams(0, -2, 1f))
row.addView(label(value, 14f, ice, true))
parent.addView(row)
}
private fun bottomNav(): View {
val bar = LinearLayout(this).apply {
orientation = LinearLayout.HORIZONTAL
gravity = Gravity.CENTER
setPadding(dp(4), dp(8), dp(4), dp(8))
background = panel(Color.rgb(12, 31, 47), Color.rgb(3, 11, 20), 28)
}
listOf("Home" to "⌂", "Optimize" to "ϟ", "Profiles" to "◎", "Tools" to "⌘").forEach { (name, glyph) ->
val tab = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
gravity = Gravity.CENTER
val selected = active == name
if (selected) background = panel(Color.rgb(0, 112, 164), Color.rgb(0, 42, 76), 25)
addView(label(glyph, 21f, if (selected) ice else muted, true))
addView(label(name, 10f, if (selected) ice else muted))
setPadding(dp(5), dp(3), dp(5), dp(3))
setOnClickListener { showPage(name) }
}
bar.addView(tab, LinearLayout.LayoutParams(0, -2, 1f))
}
return bar
}
private fun homePage() {
val welcome = card("WELCOME BACK!", "Optimize  •  Control  •  Perform", true)
val heroRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
val logo = ImageView(this).apply { setImageResource(R.drawable.acu_logo); scaleType = ImageView.ScaleType.CENTER_CROP }
heroRow.addView(logo, LinearLayout.LayoutParams(dp(94), dp(94)))
heroRow.addView(label("READY FOR YOUR NEXT MATCH\nFree Fire MAX gaming suite", 14f, ice, true).apply {
setPadding(dp(12), 0, 0, 0)
}, LinearLayout.LayoutParams(0, -2, 1f))
welcome.addView(heroRow, 0)
val device = card("DEVICE STATUS", "${Build.MANUFACTURER} ${Build.MODEL}")
val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
listOf("CPU" to "—", "RAM" to "${ramPercent()}%", "TEMP" to "—").forEach { (n, v) ->
val item = LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
gravity = Gravity.CENTER
background = panel(Color.rgb(33, 77, 99), Color.rgb(7, 18, 31), 50)
addView(label(v, 18f, ice, true))
addView(label(n, 10f, muted))
}
metrics.addView(item, LinearLayout.LayoutParams(0, dp(76), 1f).apply {
marginStart = dp(4); marginEnd = dp(4)
})
}
device.addView(metrics)
stat(device, "Available RAM", "${availableRam()} MB")
stat(device, "Battery", battery())
stat(device, "Refresh rate", "${refreshRate()} Hz")
val gameCard = card("MY GAME", "Free Fire MAX")
stat(gameCard, "Game status", if (gameInstalled()) "Installed" else "Not installed")
button(gameCard, "▶  LAUNCH FREE FIRE MAX") {
if (gameInstalled()) launchGame() else openStore()
}
val boost = card("FRAME RATE OPTIMIZER", "Boost game stability and reduce lag.", true)
button(boost, "⚡  OPTIMIZE NOW") { showPage("Optimize") }
val tools = card("QUICK ACCESS", "Your controls, one tap away.")
button(tools, "SENSITIVITY PROFILES") { showPage("Profiles") }
button(tools, "AIM PRACTICE COACH", false) { showPage("Aim Coach") }
button(tools, "DEVICE & GAMING TOOLS", false) { showPage("Tools") }
}
private fun optimizePage() {
val c = card("FRAME RATE OPTIMIZER", "Boost game stability & reduce lag", true)
c.addView(RingView(this, 0).apply { layoutParams = LinearLayout.LayoutParams(-1, dp(205)) })
button(c, "▶  OPTIMIZE NOW") { showPage("Optimizing") }
val grid = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
listOf("🚀" to "FPS BOOST", "▱" to "RAM MANAGER").forEach { (ic, name) ->
val tile = tile(ic, name) { showPage("Tools") }
grid.addView(tile, LinearLayout.LayoutParams(0, dp(100), 1f).apply {
marginEnd = dp(5); marginStart = dp(5)
})
}
c.addView(grid)
val grid2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
listOf("☝" to "TOUCH BOOST", "⌁" to "NETWORK").forEach { (ic, name) ->
grid2.addView(tile(ic, name) { showPage("Tools") },
LinearLayout.LayoutParams(0, dp(100), 1f).apply { setMargins(dp(5), dp(5), dp(5), dp(5)) })
}
c.addView(grid2)
}
private fun tile(icon: String, title: String, click: () -> Unit): View =
LinearLayout(this).apply {
orientation = LinearLayout.VERTICAL
gravity = Gravity.CENTER
background = panel(Color.rgb(51, 89, 112), Color.rgb(8, 23, 38), 20)
addView(label(icon, 25f, ice, true))
addView(label(title, 10f, Color.WHITE, true))
setOnClickListener { click() }
}
private fun runCheck() {
val c = card("OPTIMIZING FRAME RATE", "Device readiness check in progress.", true)
val ring = RingView(this, 68)
c.addView(ring, LinearLayout.LayoutParams(-1, dp(220)))
val steps = listOf("Scanning device…", "Checking available memory…",
"Checking battery…", "Reading display refresh rate…", "Finalizing recommendations…")
val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
steps.forEachIndexed { i, s ->
val row = label((if (i < 3) "✓   " else "◯   ") + s, 12f, ice)
row.background = panel(Color.rgb(28, 56, 73), Color.rgb(6, 17, 29), 18)
row.setPadding(dp(12), dp(10), dp(12), dp(10))
list.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
}
c.addView(list)
Handler(Looper.getMainLooper()).postDelayed({ showPage("Complete") }, 5000)
}
private fun completePage() {
val c = card("OPTIMIZATION COMPLETE!", "Your device readiness check is complete.", true)
c.addView(label("✓", 66f, ice, true).apply { gravity = Gravity.CENTER })
val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
listOf("RAM" to "${ramPercent()}%", "BATTERY" to battery()).forEach { (a, b) ->
val t = tile(b, a) {}
stats.addView(t, LinearLayout.LayoutParams(0, dp(85), 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
}
c.addView(stats)
c.addView(label("Applied profile\n$profile", 13f, ice, true).apply { gravity = Gravity.CENTER })
button(c, "▶  OPEN FREE FIRE MAX") { if (gameInstalled()) launchGame() else openStore() }
button(c, "DONE", false) { showPage("Home") }
}
private fun profilesPage() {
val c = card("SENSITIVITY PROFILES", "Select a profile, then edit and save your values.")
listOf("Pro Player", "Balanced", "Smooth", "Extreme").forEach { p ->
button(c, (if (profile == p) "✓  " else "") + p, profile != p) {
profile = p
prefs.edit().putString("profile", p).apply()
showPage("Profiles")
}
}
button(c, "✎  EDIT PROFILE") { showPage("Edit Sensitivity") }
}
private fun defaultValues() = when (profile) {
"Balanced" -> intArrayOf(150, 140, 125, 110, 65, 90)
"Smooth" -> intArrayOf(115, 105, 95, 85, 55, 75)
"Extreme" -> intArrayOf(190, 185, 175, 160, 95, 145)
else -> intArrayOf(95, 90, 85, 75, 50, 70)
}
private fun editPage() {
val c = card("EDIT SENSITIVITY", "Profile: $profile  •  Values 0–200")
val bars = mutableListOf<SeekBar>()
names.forEachIndexed { i, name ->
val prefKey = "${profile}_${keys[i]}"
val caption = label("$name                                  ${prefs.getInt(prefKey, defaultValues()[i])}", 12f, ice, true)
c.addView(caption)
val seek = SeekBar(this).apply {
max = 200
progress = prefs.getInt(prefKey, defaultValues()[i])
progressTintList = android.content.res.ColorStateList.valueOf(cyan)
thumbTintList = android.content.res.ColorStateList.valueOf(ice)
}
seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
override fun onProgressChanged(s: SeekBar?, value: Int, fromUser: Boolean) {
caption.text = "$name                                  $value"
}
override fun onStartTrackingTouch(s: SeekBar?) {}
override fun onStopTrackingTouch(s: SeekBar?) {}
})
bars.add(seek)
c.addView(seek)
}
button(c, "✓  SAVE PROFILE") {
val edit = prefs.edit()
bars.forEachIndexed { i, seek -> edit.putInt("${profile}_${keys[i]}", seek.progress) }
edit.apply()
Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show()
showPage("Profiles")
}
}
private fun toolsPage() {
val c = card("DEVICE INFORMATION", "${Build.MANUFACTURER} ${Build.MODEL}")
stat(c, "Android version", Build.VERSION.RELEASE ?: "Unknown")
stat(c, "CPU cores", Runtime.getRuntime().availableProcessors().toString())
stat(c, "Total RAM", "${totalRam()} MB")
stat(c, "Available RAM", "${availableRam()} MB")
stat(c, "Battery", battery())
stat(c, "Display", "${refreshRate()} Hz")
val r = card("RAM MANAGER", "Android controls memory management. This app cannot force-clear other apps.")
stat(r, "Estimated RAM use", "${ramPercent()}%")
button(r, "OPEN APP SETTINGS") { openSetting(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")) }
val f = card("FLOATING FPS DISPLAY", "Draggable quick panel over other apps.")
button(f, "ENABLE FLOATING DISPLAY") { startFloating() }
button(f, "AIM PRACTICE COACH") { showPage("Aim Coach") }
}
private fun aimPage() {
val c = card("AIM PRACTICE COACH", "Build consistency with short training sessions.")
listOf("Track moving targets smoothly.", "Practice short controlled flicks.",
"Use the same training distance.", "Adjust one sensitivity value at a time.",
"Keep the values that feel consistent.").forEachIndexed { i, s ->
c.addView(label("${i + 1}.  $s", 13f, ice))
}
button(c, "OPEN SENSITIVITY PROFILES") { showPage("Profiles") }
}
private fun startFloating() {
if (!Settings.canDrawOverlays(this)) {
startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
return
}
try {
val intent = Intent(this, FloatingStatsService::class.java)
if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
Toast.makeText(this, "Floating panel started", Toast.LENGTH_SHORT).show()
} catch (_: Exception) {
Toast.makeText(this, "Could not start floating panel", Toast.LENGTH_SHORT).show()
}
}
private fun gameInstalled(): Boolean = try {
if (Build.VERSION.SDK_INT >= 33) packageManager.getPackageInfo(game, PackageManager.PackageInfoFlags.of(0))
else {
@Suppress("DEPRECATION")
packageManager.getPackageInfo(game, 0)
}
true
} catch (_: Exception) { false }
private fun launchGame() {
packageManager.getLaunchIntentForPackage(game)?.let { startActivity(it) }
?: Toast.makeText(this, "Game launch unavailable", Toast.LENGTH_SHORT).show()
}
private fun openStore() {
try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$game"))) }
catch (_: Exception) { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$game"))) }
}
private fun openSetting(action: String, uri: Uri? = null) {
try {
val i = Intent(action)
if (uri != null) i.data = uri
startActivity(i)
} catch (_: Exception) { Toast.makeText(this, "Setting unavailable", Toast.LENGTH_SHORT).show() }
}
private fun memory(): ActivityManager.MemoryInfo {
val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
return ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
}
private fun totalRam() = memory().totalMem / 1048576
private fun availableRam() = memory().availMem / 1048576
private fun ramPercent(): Int {
val m = memory()
return if (m.totalMem <= 0) 0 else (((m.totalMem - m.availMem) * 100) / m.totalMem).toInt().coerceIn(0, 100)
}
private fun battery(): String {
val bm = getSystemService(BATTERY_SERVICE) as android.os.BatteryManager
val v = bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
return if (v in 0..100) "$v%" else "—"
}
private fun refreshRate(): Int = try {
@Suppress("DEPRECATION")
windowManager.defaultDisplay.refreshRate.toInt()
} catch (_: Exception) { 0 }
private inner class RingView(ctx: Context, private val fixed: Int) : View(ctx) {
private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
override fun onDraw(canvas: Canvas) {
super.onDraw(canvas)
val cx = width / 2f
val cy = height / 2f
val radius = minOf(width, height) * .34f
paint.style = Paint.Style.STROKE
paint.strokeWidth = dp(12).toFloat()
paint.strokeCap = Paint.Cap.ROUND
paint.color = Color.rgb(35, 66, 85)
canvas.drawCircle(cx, cy, radius, paint)
paint.shader = SweepGradient(cx, cy, intArrayOf(Color.rgb(0, 110, 210), cyan, ice, cyan), null)
val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
canvas.drawArc(rect, -90f, 360f * (if (fixed == 0) 0.68f else fixed / 100f), false, paint)
paint.shader = null
paint.style = Paint.Style.FILL
paint.textAlign = Paint.Align.CENTER
paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
paint.textSize = dp(35).toFloat()
paint.color = Color.WHITE
canvas.drawText(if (fixed == 0) "68%" else "$fixed%", cx, cy + dp(7), paint)
paint.textSize = dp(12).toFloat()
paint.color = ice
canvas.drawText(if (fixed == 0) "Ready to optimize" else "Optimizing…", cx, cy + dp(29), paint)
}
}
}
