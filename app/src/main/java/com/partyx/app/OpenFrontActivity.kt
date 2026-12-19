package com.partyx.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView

class OpenFrontActivity : Activity() {
    private lateinit var gameView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 28)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 28)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.rgb(8, 13, 28))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 10)
            setBackgroundColor(android.graphics.Color.rgb(17, 27, 45))
        }
        val title = TextView(this).apply {
            text = "🌍  جنگ‌های جهانی"
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }
        val attribution = TextView(this).apply {
            text = "OpenFront • © OpenFront and Contributors • AGPL-3.0"
            textSize = 10f
            setTextColor(android.graphics.Color.rgb(150, 170, 197))
            setPadding(0, 5, 0, 0)
        }
        header.addView(title)
        header.addView(attribution)
        root.addView(header, LinearLayout.LayoutParams(-1, -2))

        gameView = WebView(this)
        gameView.setBackgroundColor(android.graphics.Color.rgb(8, 13, 28))
        gameView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(gameView, true)
        gameView.webChromeClient = WebChromeClient()
        gameView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                return uri.scheme != "https" && uri.scheme != "http"
            }
        }
        root.addView(gameView, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        gameView.loadUrl("https://openfront.io/")
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::gameView.isInitialized && gameView.canGoBack()) gameView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::gameView.isInitialized) {
            gameView.stopLoading()
            gameView.destroy()
        }
        super.onDestroy()
    }
}
