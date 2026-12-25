package com.myapp.streamingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import kotlinx.coroutines.launch

private val SmflixColors = darkColorScheme(
    primary = Color(0xFFE50914), onPrimary = Color.White,
    background = Color(0xFF090A0F), surface = Color(0xFF11131A), onSurface = Color.White
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = SmflixColors) { AppRoot() } }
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
    val navItems = if (language == "Hindi") listOf(
        NavItem("home", "होम", Icons.Filled.Home), NavItem("search", "खोजें", Icons.Filled.Search),
        NavItem("library", "लाइब्रेरी", Icons.Filled.List), NavItem("settings", "सेटिंग्स", Icons.Filled.Settings)
    ) else listOf(
        NavItem("home", "Home", Icons.Filled.Home), NavItem("search", "Search", Icons.Filled.Search),
        NavItem("library", "Library", Icons.Filled.List), NavItem("settings", "Settings", Icons.Filled.Settings)
    )

    Scaffold(
        containerColor = Color(0xFF090A0F),
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF11131A), contentColor = Color.White) {
                val entry by navController.currentBackStackEntryAsState()
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = entry?.destination?.route == item.route,
                        onClick = { navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId); launchSingleTop = true
                        } },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White, selectedTextColor = Color(0xFFE50914),
                            indicatorColor = Color(0xFF3A151B), unselectedIconColor = Color(0xFF858894),
                            unselectedTextColor = Color(0xFF858894)
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(
                onOpenTmdbSettings = { navController.navigate("tmdb_settings") },
                onOpenContent = { id, type -> navController.navigate("details/$type/$id") }
            ) }
            composable("search") { SearchScreen(onOpenMovie = { id, type -> navController.navigate("details/$type/$id") }) }
            composable("library") { LibraryScreen(
                onOpenMovie = { id, type -> navController.navigate("details/$type/$id") },
                onBrowse = { navController.navigate("search") }
            ) }
            composable(
                route = "details/{mediaType}/{movieId}",
                arguments = listOf(navArgument("mediaType") { type = NavType.StringType }, navArgument("movieId") { type = NavType.IntType })
            ) { entry ->
                MovieDetailsScreen(
                    movieId = entry.arguments?.getInt("movieId") ?: 0,
                    mediaType = entry.arguments?.getString("mediaType") ?: "movie",
                    onBack = { navController.popBackStack() },
                    onOpenMovie = { id, type -> navController.navigate("details/$type/$id") }
                )
            }
            composable("settings") {
                IntegrationsScreen(
                    onOpenTmdb = { navController.navigate("tmdb_settings") },
                    onManageProfiles = { navController.navigate("profiles") },
                    activeProfileName = profiles.firstOrNull { it.id == activeProfileId }?.name ?: "My Profile"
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
    }
}
