package com.myapp.streamingapp

import android.os.Bundle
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
import androidx.compose.ui.focus.focusable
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = SmflixColors.copy(primary = SmflixThemeState.accent)) { AppRoot() } }
        lifecycleScope.launch {
            SmflixUiPreferences.refreshRate(this@MainActivity).collectLatest { preference ->
                val requested = when (preference) { "60 Hz" -> 60f; "120 Hz" -> 120f; else -> 0f }
                runOnUiThread {
                    window.attributes = window.attributes.apply { preferredRefreshRate = requested }
                }
            }
        }
        Surface(
            modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(top = 10.dp, end = 12.dp),
            color = Color(0xCC171319), shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, Color.White.copy(alpha = .18f)),
            onClick = { catalogOpen = true }
        ) {
            Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Search, contentDescription = "Open catalog")
                Text("Catalog", color = Color.White, fontSize = 11.sp)
            }
        }
        if (catalogOpen) {
            CatalogDrawer(
                onDismiss = { catalogOpen = false },
                onSelect = { catalogOpen = false; navController.navigate("search") }
            )
        }
        }
    }
}

data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingComplete by ApiKeyManager.hasCompletedOnboarding(context).collectAsState(initial = false)
    val profileSetupComplete by ApiKeyManager.hasCompletedProfileSetup(context).collectAsState(initial = false)
    val language by ApiKeyManager.getAppLanguage(context).collectAsState(initial = "English")
    val profiles by ApiKeyManager.getProfiles(context).collectAsState(initial = emptyList())
    val activeProfileId by ApiKeyManager.getActiveProfileId(context).collectAsState(initial = "default-profile")

    if (!onboardingComplete) {
        WelcomeScreen(onContinueAsGuest = { scope.launch { ApiKeyManager.completeGuestOnboarding(context) } })
        return
    }
    if (!profileSetupComplete) {
        ProfileSetupScreen { lang, name, avatar ->
            scope.launch { ApiKeyManager.saveProfileSetup(context, lang, name, avatar) }
        }
        return
    }

    val navController: NavHostController = rememberNavController()
    var catalogOpen by remember { mutableStateOf(false) }
    val hapticIntensity by SmflixUiPreferences.hapticIntensity(context).collectAsState(initial = "Strong")
    val accentHistory = remember { mutableListOf<Color>() }
    val navItems = if (language == "Hindi") listOf(
        NavItem("home", "होम", Icons.Filled.Home),
        NavItem("library", "वॉचलिस्ट", Icons.Filled.List),
        NavItem("settings", "सेटिंग्स", Icons.Filled.Settings)
    ) else listOf(
        NavItem("home", "Home", Icons.Filled.Home),
        NavItem("library", "Watchlist", Icons.Filled.List),
        NavItem("settings", "Settings", Icons.Filled.Settings)
    )

    Scaffold(
        containerColor = Color(0xFF050507),
        bottomBar = {
            val entry by navController.currentBackStackEntryAsState()
            Box(Modifier.fillMaxWidth().background(Color.Transparent).padding(bottom = 12.dp, top = 5.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Surface(
                    color = Color(0xAA171319),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    shadowElevation = 16.dp
                ) {
                    Row(Modifier.padding(5.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        navItems.forEach { item ->
                            val selected = entry?.destination?.route == item.route
                            Surface(
                                onClick = { SmflixHaptics.perform(context, hapticIntensity); accentHistory.clear(); SmflixThemeState.reset(); navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId); launchSingleTop = true
                                } },
                                color = if (selected) SmflixThemeState.accent else Color.Transparent,
                                contentColor = if (selected) Color(0xFF09090B) else Color(0xFFA1A1AA),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    Icon(item.icon, contentDescription = item.label, modifier = Modifier.size(17.dp))
                                    Text(item.label, fontSize = 11.sp, fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize()
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.K && event.isCtrlPressed) { catalogOpen = !catalogOpen; true } else false
                }
                .focusable()
        ) {
        NavHost(navController, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(
                onOpenTmdbSettings = { navController.navigate("tmdb_settings") },
                onOpenContent = { id, type -> accentHistory.add(SmflixThemeState.accent); navController.navigate("details/$type/$id") }
            ) }
            composable("search") { SearchScreen(onOpenMovie = { id, type -> accentHistory.add(SmflixThemeState.accent); navController.navigate("details/$type/$id") }) }
            composable("library") { LibraryScreen(
                onOpenMovie = { id, type -> accentHistory.add(SmflixThemeState.accent); navController.navigate("details/$type/$id") },
                onBrowse = { navController.navigate("search") }
            ) }
            composable(
                route = "details/{mediaType}/{movieId}",
                arguments = listOf(navArgument("mediaType") { type = NavType.StringType }, navArgument("movieId") { type = NavType.IntType })
            ) { entry ->
                MovieDetailsScreen(
                    movieId = entry.arguments?.getInt("movieId") ?: 0,
                    mediaType = entry.arguments?.getString("mediaType") ?: "movie",
                    onBack = { if (accentHistory.isNotEmpty()) SmflixThemeState.accent = accentHistory.removeAt(accentHistory.lastIndex) else SmflixThemeState.reset(); navController.popBackStack() },
                    onOpenMovie = { id, type -> accentHistory.add(SmflixThemeState.accent); navController.navigate("details/$type/$id") }
                )
            }
            composable("settings") {
                SettingsScreen(
                    onOpenTmdb = { navController.navigate("tmdb_settings") },
                    onManageProfiles = { navController.navigate("profiles") },
                    onOpenSection = { navController.navigate("settings_detail/$it") },
                    activeProfileName = profiles.firstOrNull { it.id == activeProfileId }?.name ?: "My Profile"
                )
            }
            composable("settings_detail/{section}") { entry ->
                SettingsDetailScreen(
                    section = entry.arguments?.getString("section") ?: "appearance",
                    onBack = { navController.popBackStack() },
                    onOpenTmdb = { navController.navigate("tmdb_settings") },
                    onManageProfiles = { navController.navigate("profiles") }
                )
            }
            composable("tmdb_settings") { TmdbSettingsScreen() }
            composable("profiles") {
                ProfilesScreen(
                    profiles, activeProfileId,
                    onAdd = { scope.launch { ApiKeyManager.addProfile(context, it) } },
                    onUpdate = { scope.launch { ApiKeyManager.updateProfile(context, it) } },
                    onDelete = { scope.launch { ApiKeyManager.deleteProfile(context, it) } },
                    onSelect = { scope.launch { ApiKeyManager.selectProfile(context, it) } }
                )
            }
        }
        Surface(
            modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(top = 10.dp, end = 12.dp),
            color = Color(0xCC171319), shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, Color.White.copy(alpha = .18f)),
            onClick = { catalogOpen = true }
        ) {
            Row(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Search, contentDescription = "Open catalog")
                Text("Catalog", color = Color.White, fontSize = 11.sp)
            }
        }
        if (catalogOpen) {
            CatalogDrawer(
                onDismiss = { catalogOpen = false },
                onSelect = { catalogOpen = false; navController.navigate("search") }
            )
        }
    }
}
