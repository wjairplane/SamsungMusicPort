package com.example.chromeclock

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast

/** Has no UI: receives clock/alarm requests and launches Chrome. */
class LaunchChromeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val chrome = packageManager.getLaunchIntentForPackage("com.android.chrome")
        try {
            if (chrome != null) startActivity(chrome)
            else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
        } catch (e: Exception) {
            Toast.makeText(this, "Chrome is not available", Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
