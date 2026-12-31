package com.quantumbrowser

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.net.http.SslError
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

abstract class BrowserActivity : Activity() {
    companion object {
        const val EXTRA_URL = "com.quantumbrowser.EXTRA_URL"
        private const val STATE_WEBVIEW = "webview_state"
    }

    protected abstract val workspaceName: String
    private lateinit var webView: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private var playbackServiceStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()

        val restored = savedInstanceState?.let { webView.restoreState(it) }
        if (restored == null) {
            val initial = intent.getStringExtra(EXTRA_URL) ?: defaultUrl()
            loadSafeUrl(initial)
        }
    }

    protected open fun defaultUrl(): String = "https://suno.com/"

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF101827.toInt())
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 6, 8, 6)
        }
        val back = Button(this).apply {
            text = "‹"
            contentDescription = "Back"
            setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        }
        address = EditText(this).apply {
            isSingleLine = true
            textSize = 13f
            hint = "https://"
            setTextColor(0xFF111827.toInt())
            setHintTextColor(0xFF64748B.toInt())
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding(10, 0, 10, 0)
            setOnEditorActionListener { _, _, _ ->
                loadSafeUrl(text.toString())
                true
            }
        }
        val go = Button(this).apply {
            text = "Go"
            setOnClickListener { loadSafeUrl(address.text.toString()) }
        }
        top.addView(back, LinearLayout.LayoutParams(44, 48))
        top.addView(address, LinearLayout.LayoutParams(0, 48, 1f).apply {
            leftMargin = 5; rightMargin = 5
        })
        top.addView(go, LinearLayout.LayoutParams(58, 48))
        root.addView(top)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(6, 0, 6, 4)
        }
        val home = Button(this).apply {
            text = "Home"
            isAllCaps = false
            setOnClickListener { loadSafeUrl(defaultUrl()) }
        }
        val google = Button(this).apply {
            text = "Google account"
            isAllCaps = false
            setOnClickListener { loadSafeUrl("https://accounts.google.com/") }
        }
        val signOut = Button(this).apply {
            text = "Sign out"
            isAllCaps = false
            setOnClickListener {
                loadSafeUrl("https://accounts.google.com/Logout?continue=https%3A%2F%2Fsuno.com%2F")
            }
        }
        actions.addView(home)
        actions.addView(google)
        actions.addView(signOut)
        root.addView(actions)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 3
        ))

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.safeBrowsingEnabled = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    return handleNavigation(uri)
                }

                override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    address.setText(url ?: "")
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    super.onPageFinished(view, url)
                    if (!url.isNullOrBlank()) address.setText(url)
                }

                override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                    handler.cancel()
                    Toast.makeText(this@BrowserActivity, "Secure connection failed; navigation blocked.", Toast.LENGTH_LONG).show()
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    this@BrowserActivity.progress.progress = newProgress
                    this@BrowserActivity.progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                }
            }
        }
        root.addView(webView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(6, 2, 6, 2)
        }
        val refresh = Button(this).apply {
            text = "Refresh"
            isAllCaps = false
            setOnClickListener { webView.reload() }
        }
        val play = Button(this).apply {
            text = "Enable background"
            isAllCaps = false
            setOnClickListener { startBackgroundPlaybackService() }
        }
        val stop = Button(this).apply {
            text = "Stop background"
            isAllCaps = false
            setOnClickListener { stopService(Intent(this@BrowserActivity, BackgroundPlaybackService::class.java)) }
        }
        bottom.addView(refresh)
        if (this is SoundCloudActivity) {
            bottom.addView(play)
            bottom.addView(stop)
        }
        root.addView(bottom)
        setContentView(root)
        title = "Quantum Browser · $workspaceName"
    }

    private fun handleNavigation(uri: Uri): Boolean {
        return when (uri.scheme?.lowercase()) {
            "https", "http" -> {
                if (uri.scheme.equals("http", true)) {
                    Toast.makeText(this, "Unencrypted HTTP navigation blocked.", Toast.LENGTH_SHORT).show()
                    true
                } else false
            }
            "mailto", "tel" -> {
                runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                true
            }
            else -> true
        }
    }

    protected fun loadSafeUrl(raw: String) {
        val candidate = raw.trim()
        if (candidate.isEmpty()) return
        val normalized = if (candidate.startsWith("https://", true)) candidate
            else if (candidate.contains("://")) candidate
            else "https://$candidate"
        val uri = runCatching { Uri.parse(normalized) }.getOrNull()
        if (uri == null || uri.scheme != "https" || uri.host.isNullOrBlank()) {
            Toast.makeText(this, "Only valid HTTPS URLs are allowed.", Toast.LENGTH_SHORT).show()
            return
        }
        webView.loadUrl(uri.toString())
    }

    private fun startBackgroundPlaybackService() {
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 4102)
            return
        }
        launchPlaybackService()
    }

    private fun launchPlaybackService() {
        val intent = Intent(this, BackgroundPlaybackService::class.java)
            .setAction(BackgroundPlaybackService.ACTION_START)
        try {
            startForegroundService(intent)
            playbackServiceStarted = true
            Toast.makeText(this, "Background playback service enabled.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not start background service: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Use permission request contract in a production UI")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 4102 && grantResults.firstOrNull() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            launchPlaybackService()
        } else if (requestCode == 4102) {
            Toast.makeText(this, "Notification permission is needed for the visible background-service notification.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) webView.onResume()
    }

    override fun onPause() {
        if (::webView.isInitialized) webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            (webView.parent as? android.view.ViewGroup)?.removeView(webView)
            webView.stopLoading()
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.destroy()
        }
        super.onDestroy()
    }
}
