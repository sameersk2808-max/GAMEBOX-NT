package com.gamebox.nt

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(24, 36, 24, 24)
            setBackgroundColor(Color.rgb(8, 13, 28))
        }
        fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(typeface, Typeface.BOLD)
                setPadding(0, 8, 0, 8)
            }

        root.addView(label("GAMEBOX-NT", 30f, Color.WHITE, true))
        root.addView(label("Android game library • Compatibility lab", 14f, Color.LTGRAY))
        root.addView(label("PHASE 1  /  PROJECT FOUNDATION", 12f, Color.CYAN, true))

        val library = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(20, 29, 49))
        }
        library.addView(label("Game Library", 21f, Color.WHITE, true))
        library.addView(label("Your game collection will appear here in the next phase.", 15f, Color.LTGRAY))
        root.addView(library, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 28 })

        val status = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(20, 29, 49))
        }
        status.addView(label("Compatibility status", 19f, Color.WHITE, true))
        status.addView(label(
            "Windows game engine: not integrated yet\nAndroid game launch: planned\nDevice testing: pending",
            14f, Color.LTGRAY
        ))
        root.addView(status, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 16 })

        root.addView(label(
            "PocketNT / Windows compatibility does not guarantee that every PC game or Android APK will run.",
            13f, Color.rgb(255, 196, 90)
        ).apply { setPadding(2, 22, 2, 0) })
        setContentView(root)
    }
}
