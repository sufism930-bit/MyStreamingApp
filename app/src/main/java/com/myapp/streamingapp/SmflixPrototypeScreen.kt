package com.myapp.streamingapp

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import android.graphics.Color as AndroidColor
import android.os.Build
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.webkit.WebViewAssetLoader

private const val APP_ASSET_HOST = "appassets.androidplatform.net"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SmflixPrototypeScreen(modifier: Modifier = Modifier) {
    var webView by remember { mutableStateOf<WebView?>(null) }
    val context = LocalContext.current

    val activity = context as? ComponentActivity

    // Register directly with the Activity dispatcher so Android system Back gestures
    // and the three-button Back control reach the WebView navigation handler.
    val currentWebView = webView
    DisposableEffect(activity, currentWebView) {
        if (activity == null) return@DisposableEffect onDispose { }
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val current = currentWebView
                if (current == null) {
                    activity.finish()
                    return
                }
                current.post {
                    current.evaluateJavascript(
                        "(function(){try{return window.smflixHandleBack ? window.smflixHandleBack() : false;}catch(e){return false;}})()"
                    ) { handled ->
                        if (handled != "true") activity.runOnUiThread { activity.finish() }
                    }
                }
            }
        }
        activity.onBackPressedDispatcher.addCallback(activity, callback)
        onDispose { callback.remove() }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            val assetLoader = WebViewAssetLoader.Builder()
                .setDomain(APP_ASSET_HOST)
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                .build()

            WebView(context).apply {
                setBackgroundColor(AndroidColor.rgb(5, 5, 7))
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                overScrollMode = android.view.View.OVER_SCROLL_NEVER
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                // Load bundled content through WebViewAssetLoader, not the file:// origin.
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.allowFileAccessFromFileURLs = false
                settings.allowUniversalAccessFromFileURLs = false
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.setSupportMultipleWindows(false)
                settings.setSupportZoom(false)
                settings.builtInZoomControls = false
                settings.displayZoomControls = false
                settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    settings.safeBrowsingEnabled = true
                }
                addJavascriptInterface(SmflixNativeBridge(context), "SmflixNative")
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest
                    ) = assetLoader.shouldInterceptRequest(request.url)

                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val uri = request.url
                        return uri.scheme != "https" || uri.host != APP_ASSET_HOST
                    }
                }
                webView = this
                loadUrl("https://$APP_ASSET_HOST/assets/smflix.html")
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
