package com.signage.player

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Full-screen signage player: shows one web page, keeps the screen on,
 * and keeps itself showing that page through network drops and page crashes.
 */
class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var root: FrameLayout
    private var webView: WebView? = null
    private lateinit var statusText: TextView
    private val chromeClient = SignageChromeClient()

    private val handler = Handler(Looper.getMainLooper())
    private var pageFailed = false
    private var lastBackPress = 0L
    /** The link last asked for (not webView.url, which changes when the site redirects). */
    private var loadedUrl: String? = null
    // Set when a new page (or the welcome screen) is loaded, so Back can't return to
    // whatever was showing before it.
    private var forgetHistoryOnFinish = false
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var legacyNetworkReceiver: BroadcastReceiver? = null

    private val retryLoad = Runnable { loadPage() }
    private val timedReload = object : Runnable {
        override fun run() {
            Log.i(TAG, "Timed reload")
            loadPage()
            scheduleTimedReload()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        applyUrlFromIntent(intent)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        statusText = TextView(this).apply {
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.BLACK) // hides the browser's own error page underneath
            gravity = android.view.Gravity.CENTER
            textSize = 22f
            setPadding(48, 48, 48, 48)
            visibility = View.GONE
        }
        setContentView(root)
        createWebView()
        root.addView(statusText, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        hideSystemBars()
        registerNetworkWatcher()
        loadPage()

        // First run: go straight to set-up. Backing out leaves the welcome screen,
        // which explains how to get back here.
        if (savedInstanceState == null && !prefs.isConfigured) {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (applyUrlFromIntent(intent)) loadPage()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        webView?.onResume()
        // Settings may have changed while SettingsActivity was open.
        if (loadedUrl != prefs.url) loadPage()
        applyDesktopMode()
        scheduleTimedReload()
    }

    override fun onPause() {
        handler.removeCallbacks(timedReload)
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        unregisterNetworkWatcher()
        webView?.destroy()
        webView = null
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    // --- Remote control ------------------------------------------------------

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                return true
            }
            KeyEvent.KEYCODE_BACK -> {
                // Back first leaves full-screen video, if a video went full-screen.
                if (chromeClient.isShowingVideo) {
                    chromeClient.onHideCustomView()
                    return true
                }
                // Go back inside the page if it navigated somewhere.
                webView?.let {
                    if (it.canGoBack()) {
                        it.goBack()
                        return true
                    }
                }
                // A single accidental press must not close the sign, but people must be
                // able to leave without Home (Amazon Fire TV test criteria): a second
                // press within a few seconds closes the app.
                val now = SystemClock.elapsedRealtime()
                if (now - lastBackPress < BACK_EXIT_WINDOW_MS) {
                    finish()
                } else {
                    lastBackPress = now
                    Toast.makeText(this, R.string.back_again_to_exit, Toast.LENGTH_SHORT).show()
                }
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    // --- Page loading --------------------------------------------------------

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView() {
        val wv = WebView(this)
        wv.setBackgroundColor(Color.BLACK)
        wv.isFocusable = true
        wv.isFocusableInTouchMode = true
        wv.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = false
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }
        wv.webChromeClient = chromeClient
        wv.webViewClient = SignageWebViewClient()
        root.addView(wv, 0, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        webView = wv
        applyDesktopMode()
    }

    private var defaultUserAgent: String? = null

    private fun applyDesktopMode() {
        val s = webView?.settings ?: return
        if (defaultUserAgent == null) defaultUserAgent = s.userAgentString
        val wanted = if (prefs.desktopMode) DESKTOP_USER_AGENT else defaultUserAgent
        if (s.userAgentString != wanted) {
            s.userAgentString = wanted
            webView?.reload()
        }
    }

    private fun loadPage() {
        handler.removeCallbacks(retryLoad)
        if (!prefs.isConfigured) {
            // Not set up yet: show the built-in "press Menu" screen (works offline).
            Log.i(TAG, "No page set; showing welcome screen")
            pageFailed = false
            loadedUrl = prefs.url
            statusText.visibility = View.GONE
            forgetHistoryOnFinish = true
            webView?.loadUrl(WELCOME_URL)
            return
        }
        val url = prefs.url
        Log.i(TAG, "Loading $url")
        pageFailed = false
        loadedUrl = url
        forgetHistoryOnFinish = true
        webView?.loadUrl(url)
    }

    private fun scheduleTimedReload() {
        handler.removeCallbacks(timedReload)
        val minutes = prefs.reloadMinutes
        if (minutes > 0 && prefs.isConfigured) handler.postDelayed(timedReload, minutes * 60_000L)
    }

    private fun showError(message: String) {
        pageFailed = true
        statusText.text = getString(R.string.status_retrying, message)
        statusText.visibility = View.VISIBLE
        handler.removeCallbacks(retryLoad)
        handler.postDelayed(retryLoad, RETRY_DELAY_MS)
    }

    private inner class SignageWebViewClient : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            if (!pageFailed) statusText.visibility = View.GONE
            if (forgetHistoryOnFinish) {
                forgetHistoryOnFinish = false
                view.clearHistory()
            }
        }

        @android.annotation.TargetApi(23)
        override fun onReceivedError(
            view: WebView, request: WebResourceRequest, error: WebResourceError
        ) {
            // Only a failure of the page itself matters, not one image or script on it.
            if (Build.VERSION.SDK_INT >= 23 && request.isForMainFrame) {
                showError(error.description.toString())
            }
        }

        @Deprecated("Needed for Fire OS 5 (API 22)")
        override fun onReceivedError(
            view: WebView, errorCode: Int, description: String, failingUrl: String
        ) {
            if (Build.VERSION.SDK_INT < 23) showError(description)
        }

        @android.annotation.TargetApi(26)
        override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
            // The page's engine crashed or was killed for memory: rebuild it and carry on.
            Log.w(TAG, "WebView renderer gone (crash=${detail.didCrash()}); recreating")
            root.removeView(view)
            view.destroy()
            if (webView === view) webView = null
            createWebView()
            loadPage()
            return true
        }
    }

    /** Handles video players that ask to go full-screen, and protected (DRM) video. */
    private inner class SignageChromeClient : WebChromeClient() {
        private var customView: View? = null
        private var customViewCallback: CustomViewCallback? = null
        val isShowingVideo get() = customView != null

        override fun onShowCustomView(view: View, callback: CustomViewCallback) {
            if (customView != null) {
                callback.onCustomViewHidden()
                return
            }
            customView = view
            customViewCallback = callback
            view.setBackgroundColor(Color.BLACK)
            root.addView(view, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
            hideSystemBars()
        }

        override fun onHideCustomView() {
            customView?.let { root.removeView(it) }
            customView = null
            customViewCallback?.onCustomViewHidden()
            customViewCallback = null
            hideSystemBars()
        }

        /**
         * Grants protected-video playback (e.g. Widevine) only. Camera, microphone and
         * other requests are refused: a signage screen should never turn those on.
         */
        @android.annotation.TargetApi(21)
        override fun onPermissionRequest(request: PermissionRequest) {
            val allowed = request.resources.filter {
                it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID
            }.toTypedArray()
            if (allowed.isNotEmpty()) request.grant(allowed) else request.deny()
        }
    }

    // --- Network -------------------------------------------------------------

    private fun onNetworkAvailable() {
        handler.post {
            if (pageFailed) {
                Log.i(TAG, "Network back; reloading")
                loadPage()
            }
        }
    }

    private fun registerNetworkWatcher() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= 24) {
            val cb = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = onNetworkAvailable()
            }
            cm.registerDefaultNetworkCallback(cb)
            networkCallback = cb
        } else {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    @Suppress("DEPRECATION")
                    if (cm.activeNetworkInfo?.isConnected == true) onNetworkAvailable()
                }
            }
            @Suppress("DEPRECATION")
            registerReceiver(receiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
            legacyNetworkReceiver = receiver
        }
    }

    private fun unregisterNetworkWatcher() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        networkCallback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
        legacyNetworkReceiver?.let { runCatching { unregisterReceiver(it) } }
        networkCallback = null
        legacyNetworkReceiver = null
    }

    // --- Helpers -------------------------------------------------------------

    /** Lets the link be set over ADB: am start ... --es url https://... */
    private fun applyUrlFromIntent(intent: Intent?): Boolean {
        val url = Prefs.normalizeUrl(intent?.getStringExtra(EXTRA_URL) ?: return false)
        if (!Prefs.isValidUrl(url)) {
            Log.w(TAG, "Ignoring invalid url extra: $url")
            return false
        }
        prefs.url = url
        return true
    }

    @Suppress("DEPRECATION")
    private fun hideSystemBars() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
    }

    companion object {
        private const val TAG = "SignagePlayer"
        const val EXTRA_URL = "url"
        private const val RETRY_DELAY_MS = 30_000L
        private const val BACK_EXIT_WINDOW_MS = 3_000L
        private const val WELCOME_URL = "file:///android_asset/welcome.html"
        private const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }
}
