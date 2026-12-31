package com.quantumbrowser

import android.app.Application
import android.webkit.WebView

/**
 * Each WebView-bearing process gets a distinct Chromium data directory.
 * This must happen before the first WebView is created in that process.
 */
class QuantumBrowserApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val process = Application.getProcessName()
        val suffix = when {
            process.endsWith(":soundcloud") -> "soundcloud"
            process.endsWith(":suno1") -> "suno1"
            process.endsWith(":suno2") -> "suno2"
            process.endsWith(":suno3") -> "suno3"
            else -> "main"
        }
        WebView.setDataDirectorySuffix(suffix)
    }
}
