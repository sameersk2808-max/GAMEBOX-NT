package com.gamebox.nt

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val white = Color.WHITE
    private val muted = Color.LTGRAY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 20)
            setBackgroundColor(Color.rgb(8, 13, 28))
        }

        fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(typeface, Typeface.BOLD)
                setPadding(0, 7, 0, 7)
            }

        root.addView(label("GAMEBOX-NT", 29f, white, true))
        root.addView(label("Your Android app & game launcher", 14f, muted))
        root.addView(label("INSTALLED APPS", 12f, Color.CYAN, true))

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        if (apps.isEmpty()) {
            list.addView(label("No launchable apps were found.", 15f, muted))
        } else {
            apps.forEach { info ->
                val appName = info.loadLabel(packageManager).toString()
                val packageName = info.activityInfo.packageName
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(14, 12, 14, 12)
                    setBackgroundColor(Color.rgb(20, 29, 49))
                    val lp = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 8 }
                    layoutParams = lp
                }
                val name = TextView(this).apply {
                    text = appName
                    textSize = 16f
                    setTextColor(white)
                    setTypeface(typeface, Typeface.BOLD)
                }
                item.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                val open = TextView(this).apply {
                    text = "OPEN"
                    textSize = 13f
                    setTextColor(Color.CYAN)
                    setPadding(14, 10, 4, 10)
                    setOnClickListener {
                        val launch = packageManager.getLaunchIntentForPackage(packageName)
                        if (launch != null) startActivity(launch)
                    }
                }
                item.addView(open)
                item.setOnClickListener {
                    packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
                }
                list.addView(item)
            }
        }

        root.addView(label(
            "YouTube, Instagram, Snapchat and other installed apps appear here when Android exposes a launchable app entry. OPEN launches the original app; it does not run inside a Windows emulator.",
            12f, Color.rgb(255, 196, 90)
        ))
        setContentView(root)
    }
}
