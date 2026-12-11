package com.example.clock

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.Toast
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val dp = resources.displayMetrics.density
        var is24 = true
        val digital = TextClock(this).apply {
            format24Hour = "HH:mm:ss"
            format12Hour = "HH:mm:ss"
            textSize = 48f
            setTextColor(Color.parseColor("#E8EAED"))
            gravity = Gravity.CENTER
        }
        val date = TextClock(this).apply {
            format24Hour = "EEEE, MMMM d, yyyy"
            format12Hour = "EEEE, MMMM d, yyyy"
            textSize = 18f
            setTextColor(Color.parseColor("#8B93A1"))
            gravity = Gravity.CENTER
        }
        val hint = TextView(this).apply {
            text = "Tap the time to switch 12/24-hour"
            textSize = 12f
            setTextColor(Color.parseColor("#8B93A1"))
            gravity = Gravity.CENTER
        }
        digital.setOnClickListener {
            is24 = !is24
            val f = if (is24) "HH:mm:ss" else "h:mm:ss a"
            digital.format24Hour = f
            digital.format12Hour = f
        }

        val music = Button(this).apply {
            text = "Switch to Samsung Music"
            setOnClickListener { openSamsungMusic() }
        }

        val pad = (24 * dp).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            addView(ClockView(this@MainActivity), LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(digital)
            addView(date)
            addView(hint)
            addView(music)
        }
        setContentView(root)
    }

    private fun openSamsungMusic() {
        val pkg = "com.sec.android.app.music"
        val launch = packageManager.getLaunchIntentForPackage(pkg)
        if (launch != null) {
            startActivity(launch)
        } else {
            Toast.makeText(this, "Samsung Music is not installed", Toast.LENGTH_SHORT).show()
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")))
            } catch (e: Exception) { /* no store available */ }
        }
    }
}
