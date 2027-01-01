package com.gamebox.nt

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 28)
    private val panel = Color.rgb(22, 31, 52)
    private val white = Color.WHITE
    private val muted = Color.LTGRAY
    private lateinit var startPanel: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.rgb(13, 20, 36)

        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val desktop = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 12)
            setBackgroundColor(bg)
        }
        root.addView(desktop, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val heading = TextView(this).apply {
            text = "GAMEBOX-NT"
            textSize = 25f
            setTextColor(white)
            setTypeface(typeface, Typeface.BOLD)
        }
        desktop.addView(heading)
        desktop.addView(TextView(this).apply {
            text = "DESKTOP  •  Android Gaming Environment"
            textSize = 11f
            setTextColor(Color.CYAN)
            setPadding(0, 3, 0, 18)
        })

        startPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 14, 14, 14)
            setBackgroundColor(panel)
            visibility = View.GONE
        }
        startPanel.addView(TextView(this).apply {
            text = "Start menu  ·  All apps"
            textSize = 19f
            setTextColor(white)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, 10)
        })
        val appScroll = ScrollView(this)
        val appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        apps.forEach { info ->
            val appName = info.loadLabel(packageManager).toString()
            val appPackage = info.activityInfo.packageName
            val row = TextView(this).apply {
                text = "▣   $appName"
                textSize = 15f
                setTextColor(white)
                setPadding(12, 12, 12, 12)
                setOnClickListener { launchApp(appPackage) }
            }
            appList.addView(row)
        }
        if (apps.isEmpty()) appList.addView(TextView(this).apply {
            text = "No launchable apps found."
            setTextColor(muted)
        })
        appScroll.addView(appList)
        startPanel.addView(appScroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        desktop.addView(startPanel, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val desktopIcons = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        apps.take(12).chunked(3).forEach { group ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
            }
            group.forEach { info ->
                val appPackage = info.activityInfo.packageName
                val appName = info.loadLabel(packageManager).toString()
                val icon = TextView(this).apply {
                    text = appName
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setTextColor(white)
                    compoundDrawablePadding = 5
                    try {
                        val drawable = packageManager.getApplicationIcon(appPackage)
                        drawable.setBounds(0, 0, 54, 54)
                        setCompoundDrawables(null, drawable, null, null)
                    } catch (_: Exception) { }
                    setPadding(4, 10, 4, 10)
                    setOnClickListener { launchApp(appPackage) }
                }
                row.addView(icon, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            }
            desktopIcons.addView(row)
        }
        if (apps.isEmpty()) desktopIcons.addView(TextView(this).apply {
            text = "Your installed apps will appear on this desktop."
            setTextColor(muted)
        })
        desktop.addView(desktopIcons)

        val spacer = View(this)
        desktop.addView(spacer, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        desktop.addView(TextView(this).apply {
            text = "PC-style desktop preview. Windows compatibility, file manager, settings and in-app game runtime are future development tasks."
            textSize = 11f
            setTextColor(Color.rgb(255, 196, 90))
            setPadding(0, 8, 0, 4)
        })

        val taskbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 8, 12, 8)
            setBackgroundColor(Color.rgb(18, 26, 43))
        }
        val start = TextView(this).apply {
            text = "⊞  START"
            textSize = 13f
            setTextColor(Color.CYAN)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(10, 10, 18, 10)
            setOnClickListener {
                startPanel.visibility = if (startPanel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
                desktopIcons.visibility = if (startPanel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
                heading.visibility = if (startPanel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
        }
        taskbar.addView(start)
        taskbar.addView(TextView(this).apply {
            text = "GAMEBOX-NT"
            textSize = 12f
            setTextColor(muted)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        taskbar.addView(TextView(this).apply {
            text = "●  READY"
            textSize = 11f
            setTextColor(Color.GREEN)
        })
        root.addView(taskbar)
        setContentView(root)
    }

    private fun launchApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
    }
}
