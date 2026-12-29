package com.example.monettv

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val packageMap = mapOf(
        "NetMirror" to "com.netmirror.tv",
        "YouTube" to "com.amazon.firetv.youtube",
        "Appstore" to "com.amazon.venezia",
        "JioHotstar" to "in.startv.hotstar"
    )

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(TvBridge(), "AndroidTv")
        webView.loadUrl("file:///android_asset/monet-tv.html")
    }

    inner class TvBridge {
        @JavascriptInterface
        fun launchApp(name: String) {
            runOnUiThread {
                if (name == "Settings") {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                    return@runOnUiThread
                }
                val pkg = packageMap[name]
                val intent = pkg?.let { packageManager.getLaunchIntentForPackage(it) }
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }
            }
        }
    }
}
