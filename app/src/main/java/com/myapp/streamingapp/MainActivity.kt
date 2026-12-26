package com.myapp.streamingapp

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.Key
import androidx.compose.foundation.focusable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest

object SmflixThemeState {
    var accent by mutableStateOf(Color(0xFFF4F4F5))
    fun reset() { accent = Color(0xFFF4F4F5) }
}

private val SmflixColors = darkColorScheme(
    primary = Color(0xFFE50914), onPrimary = Color.White,
    background = Color(0xFF090A0F), surface = Color(0xFF11131A), onSurface = Color.White
)

class MainActivity : ComponentActivity() {
    private var appLocked by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appLocked = SecureVault.hasAppPin(this)

        // Keep Android's system navigation area consistent with SMflix's OLED canvas.
        window.navigationBarColor = AndroidColor.rgb(5, 5, 7)
        window.statusBarColor = AndroidColor.rgb(5, 5, 7)
        window.decorView.systemUiVisibility = window.decorView.systemUiVisibility and
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv() and
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent { MaterialTheme(colorScheme = SmflixColors.copy(primary = SmflixThemeState.accent)) { AppRoot(isLocked = appLocked, onUnlock = { appLocked = false }) } }
        lifecycleScope.launch {
            SmflixUiPreferences.refreshRate(this@MainActivity).collectLatest { preference ->
                val requested = when (preference) { "60 Hz" -> 60f; "120 Hz" -> 120f; else -> 0f }
                runOnUiThread {
                    window.attributes = window.attributes.apply { preferredRefreshRate = requested }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (SecureVault.hasAppPin(this)) appLocked = true
    }
}

data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AppRoot(isLocked: Boolean, onUnlock: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingComplete by ApiKeyManager.hasCompletedOnboarding(context).collectAsState(initial = false)
    val profileSetupComplete by ApiKeyManager.hasCompletedProfileSetup(context).collectAsState(initial = false)

    if (isLocked) {
        AppLockScreen(onUnlock = onUnlock)
        return
    }

    if (!onboardingComplete) {
        WelcomeScreen(onContinueAsGuest = {
            scope.launch { ApiKeyManager.completeGuestOnboarding(context) }
        })
        return
    }

    if (!profileSetupComplete) {
        ProfileSetupScreen { lang, name, avatar ->
            scope.launch { ApiKeyManager.saveProfileSetup(context, lang, name, avatar) }
        }
        return
    }

    SmflixPrototypeScreen()
}
