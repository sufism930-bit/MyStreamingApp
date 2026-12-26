package com.myapp.streamingapp

import android.content.Context
import android.webkit.JavascriptInterface

class SmflixNativeBridge(context: Context) {
    private val appContext = context.applicationContext

    @JavascriptInterface fun getSecret(name: String): String = SecureVault.getSecret(appContext, name)
    @JavascriptInterface fun setSecret(name: String, value: String): Boolean = SecureVault.setSecret(appContext, name, value)
    @JavascriptInterface fun hasAppPin(): Boolean = SecureVault.hasAppPin(appContext)
    @JavascriptInterface fun setAppPin(pin: String): Boolean = SecureVault.setAppPin(appContext, pin)
    @JavascriptInterface fun verifyAppPin(pin: String): Boolean = SecureVault.verifyAppPin(appContext, pin)
    @JavascriptInterface fun clearAppPin(currentPin: String): Boolean = SecureVault.clearAppPin(appContext, currentPin)
}
