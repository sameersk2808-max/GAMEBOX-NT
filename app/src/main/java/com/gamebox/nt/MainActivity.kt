package com.gamebox.nt

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 28)
    private val panel = Color.rgb(22, 31, 52)
    private val white = Color.WHITE
    private val muted = Color.LTGRAY
    private lateinit var content: LinearLayout
    private lateinit var title: TextView
    private var windowCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.rgb(13, 20, 36)
        buildDesktop()
        showDesktop()
    }

    private fun buildDesktop() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 12)
        }
        title = TextView(this).apply {
            text = "GAMEBOX-NT"
            textSize = 25f
            setTextColor(white)
            setTypeface(typeface, Typeface.BOLD)
        }
        header.addView(title)
        header.addView(TextView(this).apply {
            text = "PC DESKTOP EXPERIENCE  •  Android host"
            textSize = 11f
            setTextColor(Color.CYAN)
        })
        root.addView(header)

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 8, 16, 16)
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val taskbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(6, 6, 6, 6)
            setBackgroundColor(Color.rgb(18, 26, 43))
        }
        taskbar.addView(taskButton("⊞ Start") { showDesktop() })
        taskbar.addView(taskButton("Files") { openFileExplorer() })
        taskbar.addView(taskButton("Settings") { showSettings() })
        taskbar.addView(taskButton("Windows") { showWindows() })
        root.addView(taskbar)
        setContentView(root)
    }

    private fun taskButton(text: String, action: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 12f
            setTextColor(Color.CYAN)
            setPadding(10, 12, 10, 12)
            setOnClickListener { action() }
        }

    private fun card(heading: String, description: String, action: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 13, 15, 13)
            setBackgroundColor(panel)
            isFocusable = true
            isFocusableInTouchMode = true
            setOnClickListener { action() }
        }
        box.addView(TextView(this).apply {
            text = heading
            textSize = 17f
            setTextColor(white)
            setTypeface(typeface, Typeface.BOLD)
        })
        box.addView(TextView(this).apply {
            text = description
            textSize = 12f
            setTextColor(muted)
            setPadding(0, 5, 0, 0)
        })
        content.addView(box, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 10 })
    }

    private fun heading(text: String) {
        content.addView(TextView(this).apply {
            this.text = text
            textSize = 12f
            setTextColor(Color.CYAN)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 10, 0, 9)
        })
    }

    private fun showDesktop() {
        title.text = "GAMEBOX-NT"
        content.removeAllViews()
        heading("DESKTOP")
        card("📁  File Explorer", "Browse files and folders on this Android device") { openFileExplorer() }
        card("⚙  Desktop Settings", "Display options and desktop preferences") { showSettings() }
        card("▣  My Windows", "Manage GAMEBOX panels; Android split-screen resizing is supported where the device allows it") { showWindows() }
        card("🎮  PC Games Library", "Browse the planned PC game compatibility library") { showGames() }
        heading("INSTALLED ANDROID APPS")
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcher, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        apps.take(30).forEach { info ->
            val appName = info.loadLabel(packageManager).toString()
            val appPackage = info.activityInfo.packageName
            card(appName, "Launch Android app") {
                packageManager.getLaunchIntentForPackage(appPackage)?.let { startActivity(it) }
            }
        }
        card("Compatibility engine status", "Windows runtime is not installed. PC games cannot run yet.") {
            showEngineInfo()
        }
    }

    private fun openFileExplorer() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        try {
            startActivityForResult(intent, 410)
        } catch (_: Exception) {
            Toast.makeText(this, "No file picker is available on this device.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showSettings() {
        title.text = "Desktop Settings"
        content.removeAllViews()
        heading("SETTINGS")
        card("Display", "GAMEBOX uses the available Android screen. Rotate your phone for landscape view.") {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR
            Toast.makeText(this, "Screen rotation follows device settings.", Toast.LENGTH_SHORT).show()
        }
        card("Input", "Touch is supported. A connected Bluetooth/USB keyboard and mouse use Android input support; full PC input mapping is not implemented.") {
            Toast.makeText(this, "Connect keyboard or mouse through Android Settings.", Toast.LENGTH_LONG).show()
        }
        card("Back to Desktop", "Return to the desktop") { showDesktop() }
    }

    private fun showWindows() {
        title.text = "My Windows"
        content.removeAllViews()
        heading("OPEN GAMEBOX PANELS")
        card("File Explorer panel", "Open the Android system file picker") { openFileExplorer() }
        card("Settings panel", "Open desktop settings") { showSettings() }
        card("Games panel", "Open the PC game library") { showGames() }
        card("Open another panel", "Create another in-app panel entry") {
            windowCount++
            Toast.makeText(this, "Panel entry $windowCount created. True resizable multi-window support is not implemented.", Toast.LENGTH_LONG).show()
        }
        card("Back to Desktop", "Return to desktop") { showDesktop() }
    }

    private fun showGames() {
        title.text = "PC Games Library"
        content.removeAllViews()
        heading("GAME LIBRARY")
        card("Add game files", "Choose a local file. This only selects a file; it does not install or run a Windows game.") { openFileExplorer() }
        card("Windows compatibility", "Not available yet: Wine/Box64 or another compatible runtime, graphics translation, input mapping and per-game testing are still required.") { showEngineInfo() }
        card("Android games", "Use the installed Android app list on the desktop to launch Android games and apps.") { showDesktop() }
        card("Back to Desktop", "Return to desktop") { showDesktop() }
    }

    private fun showEngineInfo() {
        title.text = "Compatibility Status"
        content.removeAllViews()
        heading("WINDOWS RUNTIME")
        card("Not integrated", "No Windows runtime is bundled. Wine/Box64, a Linux userspace, x86/x64 translation, graphics/audio/input bridges and per-game compatibility work are still required. A label or installer screen cannot make arbitrary Windows software run.") { }
        card("What works now", "Desktop shell, Android app launcher, Android file picker, settings, panel navigation and Android OS split-screen resizing where supported.") { }
        card("Back to Desktop", "Return to desktop") { showDesktop() }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK) {
            showDesktop()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
