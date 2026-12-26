package com.myapp.streamingapp

import android.graphics.Color as AndroidColor
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun SmflixPrototypeScreen(modifier: Modifier = Modifier) {
    var webView by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        webView?.evaluateJavascript(
            "document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));",
            null
        )
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(AndroidColor.rgb(5, 5, 7))
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = false
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.setSupportMultipleWindows(false)
                settings.setSupportZoom(false)
                settings.builtInZoomControls = false
                settings.displayZoomControls = false
                settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val uri = request.url
                        return !(uri.scheme == "file" && uri.host == "android_asset")
                    }
                }
                webView = this
                loadUrl("file:///android_asset/smflix.html")
            }
        },
        update = { view ->
            if (webView !== view) webView = view
        }
    )

    val activeWebView = webView
    DisposableEffect(activeWebView) {
        onDispose {
            activeWebView?.stopLoading()
            activeWebView?.destroy()
        }
    }
}
