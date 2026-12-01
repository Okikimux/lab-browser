package com.okikimux.labbrowser

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.SafeBrowsingResponse
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private data class BrowserTab(val id: Int, val webView: WebView, var title: String = "New tab")
    private val tabs = mutableListOf<BrowserTab>()
    private var activeTabId = 0
    private var nextTabId = 1
    private lateinit var address: EditText
    private lateinit var status: TextView
    private lateinit var pageHost: FrameLayout
    private lateinit var tabCount: Button
    private val homeUrl = "https://www.google.com/"

    private fun activeTab() = tabs.firstOrNull { it.id == activeTabId }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        addTab(loadHome = true)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val web = activeTab()?.webView
                if (web?.canGoBack() == true) web.goBack()
                else if (tabs.size > 1) closeActiveTab()
                else web?.loadUrl(homeUrl)
            }
        })
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(6, 8, 6, 8)
            setBackgroundColor(Color.rgb(245, 246, 248))
        }
        address = EditText(this).apply {
            setSingleLine(true); hint = "Search or enter address"; textSize = 15f
            imeOptions = EditorInfo.IME_ACTION_GO; setPadding(14, 0, 14, 0); setBackgroundColor(Color.WHITE)
            setOnEditorActionListener { _, action, event ->
                if (action == EditorInfo.IME_ACTION_GO || event?.keyCode == KeyEvent.KEYCODE_ENTER) { navigate(text.toString()); true } else false
            }
        }
        toolbar.addView(address, LinearLayout.LayoutParams(0, dp(46), 1f))
        toolbar.addView(toolButton("Go") { navigate(address.text.toString()) })
        root.addView(toolbar)
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(Color.rgb(250, 250, 250)) }
        controls.addView(toolButton("←") { activeTab()?.webView?.let { if (it.canGoBack()) it.goBack() } })
        controls.addView(toolButton("→") { activeTab()?.webView?.let { if (it.canGoForward()) it.goForward() } })
        controls.addView(toolButton("↻") { activeTab()?.webView?.reload() })
        controls.addView(toolButton("Home") { activeTab()?.webView?.loadUrl(homeUrl) })
        tabCount = toolButton("1 tab") { showTabPicker() }
        controls.addView(tabCount)
        controls.addView(toolButton("+") { addTab(loadHome = true) })
        root.addView(controls)
        pageHost = FrameLayout(this).apply { setBackgroundColor(Color.WHITE) }
        root.addView(pageHost, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        status = TextView(this).apply { text = "Ready"; textSize = 11f; setTextColor(Color.DKGRAY); setPadding(10, 5, 10, 5) }
        root.addView(status)
        setContentView(root)
    }

    private fun toolButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label; textSize = 12f; isAllCaps = false; minWidth = dp(42); setPadding(5, 0, 5, 0); setOnClickListener { action() }
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun addTab(loadHome: Boolean) {
        val web = WebView(this)
        configureWebView(web)
        val tab = BrowserTab(nextTabId++, web)
        tabs.add(tab); activateTab(tab.id)
        if (loadHome) web.loadUrl(homeUrl)
        updateTabCount()
    }

    private fun configureWebView(web: WebView) {
        web.settings.apply {
            javaScriptEnabled = true; domStorageEnabled = true; databaseEnabled = true
            loadsImagesAutomatically = true; javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false); mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false; allowContentAccess = true; setGeolocationEnabled(false)
        }
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (uri.scheme == "http" || uri.scheme == "https") return false
                openExternalScheme(uri); return true
            }
            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                status.text = "Loading…"
                if (view == activeTab()?.webView && url != null) address.setText(url)
            }
            override fun onPageFinished(view: WebView, url: String?) {
                val tab = tabs.firstOrNull { it.webView == view }
                if (tab != null) {
                    tab.title = view.title?.takeIf { it.isNotBlank() } ?: view.url?.let { Uri.parse(it).host } ?: "Page"
                    if (view == activeTab()?.webView) { address.setText(view.url ?: ""); status.text = tab.title; updateTabCount() }
                }
            }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) status.text = "Page error: " + error.description
            }
            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: android.net.http.SslError) {
                handler.cancel(); status.text = "Secure connection blocked"
            }
            override fun onSafeBrowsingHit(view: WebView, request: WebResourceRequest, threatType: Int, callback: SafeBrowsingResponse) {
                callback.backToSafety(true); status.text = "Unsafe page blocked"
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if (view == activeTab()?.webView && newProgress < 100) status.text = "Loading " + newProgress + "%"
            }
            override fun onReceivedTitle(view: WebView, title: String?) {
                tabs.firstOrNull { it.webView == view }?.title = title ?: "Page"; updateTabCount()
            }
        }
        web.setDownloadListener(DownloadListener { url, userAgent, _, mimeType, _ ->
            try {
                val request = DownloadManager.Request(Uri.parse(url)).setMimeType(mimeType)
                    .addRequestHeader("User-Agent", userAgent)
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "LabBrowser-" + System.currentTimeMillis())
                val cookies = CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrBlank()) request.addRequestHeader("Cookie", cookies)
                (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) { Toast.makeText(this, "Unable to start this download", Toast.LENGTH_LONG).show() }
        })
    }

    private fun navigate(input: String) {
        val value = input.trim()
        if (value.isEmpty()) return
        val target = when {
            value.startsWith("https://", true) || value.startsWith("http://", true) -> value
            value.contains(" ") || !value.contains(".") -> "https://www.google.com/search?q=" + URLEncoder.encode(value, "UTF-8")
            else -> "https://$value"
        }
        activeTab()?.webView?.loadUrl(target)
        address.clearFocus()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(address.windowToken, 0)
    }

    private fun activateTab(id: Int) {
        activeTabId = id; pageHost.removeAllViews()
        val tab = activeTab() ?: return
        (tab.webView.parent as? ViewGroup)?.removeView(tab.webView)
        pageHost.addView(tab.webView, FrameLayout.LayoutParams(-1, -1))
        address.setText(tab.webView.url ?: ""); updateTabCount()
    }

    private fun closeActiveTab() {
        if (tabs.size <= 1) { activeTab()?.webView?.loadUrl(homeUrl); return }
        val index = tabs.indexOfFirst { it.id == activeTabId }
        val removed = tabs.removeAt(index)
        pageHost.removeView(removed.webView); removed.webView.stopLoading(); removed.webView.destroy()
        activateTab(tabs[(index - 1).coerceAtLeast(0)].id)
    }

    private fun showTabPicker() {
        val labels = tabs.mapIndexed { index, tab -> (index + 1).toString() + ". " + tab.title }.toTypedArray()
        android.app.AlertDialog.Builder(this).setTitle("Open tabs").setItems(labels) { _, which -> activateTab(tabs[which].id) }
            .setNegativeButton("Close current tab") { _, _ -> closeActiveTab() }.setPositiveButton("Done", null).show()
    }

    private fun updateTabCount() {
        if (::tabCount.isInitialized) tabCount.text = tabs.size.toString() + " tab" + if (tabs.size == 1) "" else "s"
    }

    private fun openExternalScheme(uri: Uri) {
        try { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
        catch (_: ActivityNotFoundException) { status.text = "No app can open this link" }
    }

    override fun onDestroy() {
        tabs.forEach { it.webView.stopLoading(); it.webView.destroy() }
        tabs.clear(); super.onDestroy()
    }
}
