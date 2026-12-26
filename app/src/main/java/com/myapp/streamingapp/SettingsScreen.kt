package com.myapp.streamingapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val SettingsBg = Color(0xFF050507)
private val SettingsCard = Color(0xB8171118)
private val SettingsMuted = Color(0xFFA1A1AA)
private val SettingsAccent = Color(0xFFB84B68)
private val SettingsBorder = Color.White.copy(alpha = 0.13f)

private data class SettingsSection(val id: String, val title: String, val subtitle: String, val icon: String)

private val settingsSections = listOf(
    SettingsSection("account", "Account & Profiles", "Profiles, avatars and family spaces", "◉"),
    SettingsSection("appearance", "Appearance & Personalization", "OLED theme, colors and branding", "✧"),
    SettingsSection("playback", "Playback", "Quality, audio and subtitles", "▶"),
    SettingsSection("downloads", "Downloads & Storage", "Storage preferences and offline options", "↓"),
    SettingsSection("privacy", "Privacy & Security", "App protection and viewing privacy", "◇"),
    SettingsSection("integrations", "API & Integrations", "Metadata providers and add-ons", "⌘"),
    SettingsSection("notifications", "Notifications", "New releases and episode alerts", "♧"),
    SettingsSection("backup", "Backup & Data", "Export, restore and app data", "☁"),
    SettingsSection("help", "Help & About", "Support, policies and version", "ⓘ")
)

@Composable
fun SettingsScreen(
    onOpenTmdb: () -> Unit = {},
    onManageProfiles: () -> Unit = {},
    onOpenSection: (String) -> Unit = {},
    activeProfileName: String = "My Profile"
) {
    var query by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(SettingsBg).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("⚙", color = SettingsAccent, fontSize = 29.sp)
            Column(Modifier.weight(1f)) {
                Text("SETTINGS", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Text("Customize your SMflix experience", color = SettingsMuted, fontSize = 12.sp)
            }
            Surface(color = Color(0xFF211018), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, SettingsAccent.copy(alpha = .45f))) {
                Text("SMFLIX", color = Color(0xFFF2A7B8), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search settings...", color = SettingsMuted, fontSize = 13.sp) },
            leadingIcon = { Text("⌕", color = SettingsMuted, fontSize = 22.sp) },
            singleLine = true, shape = RoundedCornerShape(15.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = SettingsAccent, unfocusedBorderColor = SettingsBorder, cursorColor = SettingsAccent)
        )
        Surface(
            color = Color(0xB8271820), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, SettingsAccent.copy(alpha = .35f)),
            modifier = Modifier.fillMaxWidth().clickable { onManageProfiles() }
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = Color(0xFF3A202B), shape = RoundedCornerShape(50), modifier = Modifier.size(46.dp)) { Box(contentAlignment = Alignment.Center) { Text("🎬", fontSize = 22.sp) } }
                Column(Modifier.weight(1f)) {
                    Text("ACTIVE PROFILE", color = Color(0xFFF2A7B8), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(activeProfileName, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Manage profiles · Switch profile", color = SettingsMuted, fontSize = 11.sp)
                }
                Text("›", color = Color.White, fontSize = 27.sp)
            }
        }
        settingsSections.filter { query.isBlank() || it.title.contains(query, true) || it.subtitle.contains(query, true) }.forEach { section ->
            Surface(
                color = SettingsCard, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, SettingsBorder),
                modifier = Modifier.fillMaxWidth().clickable { onOpenSection(section.id) }
            ) {
                Row(Modifier.padding(horizontal = 15.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    Surface(color = Color(0xFF2A1720), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                        Box(contentAlignment = Alignment.Center) { Text(section.icon, color = Color(0xFFF2A7B8), fontSize = 20.sp) }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(section.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(section.subtitle, color = SettingsMuted, fontSize = 10.sp)
                    }
                    Text("›", color = SettingsAccent, fontSize = 24.sp)
                }
            }
        }
        Text("SMFLIX  •  WATCH BEYOND LIMITS", color = SettingsMuted, fontSize = 10.sp, letterSpacing = 1.4.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

private data class PreferenceItem(
    val key: String, val title: String, val kind: String = "choice", val default: String = "",
    val options: List<String> = emptyList(), val detail: String = "", val comingSoon: Boolean = false
)

private fun itemsFor(section: String): List<PreferenceItem> = when (section) {
    "account" -> listOf(
        PreferenceItem("account_profiles", "Manage Profiles", "action", detail = "Add, edit, delete and switch profiles"),
        PreferenceItem("account_kids", "Kids Profile", "choice", "Off", listOf("Off", "Kids profile label only"), detail = "Age filtering is not enforced yet"),
        PreferenceItem("account_signin", "Account Sign-in", "info", detail = "Guest mode is active · cloud accounts coming later")
    )
    "appearance" -> listOf(
        PreferenceItem("oled", "OLED Black Theme", "toggle", "On"),
        PreferenceItem("dynamic_theme", "Dynamic Artwork Colors", "toggle", "On"),
        PreferenceItem("custom_accent", "Accent Color", "choice", "Burgundy", listOf("Burgundy", "Blush", "Indigo", "Cyan", "Emerald", "Gold")),
        PreferenceItem("app_language", "App Language", "choice", "English", listOf("English", "Hindi", "Japanese")),
        PreferenceItem("poster_style", "Poster Display Style", "choice", "Default", listOf("Default", "Compact", "Large")),
        PreferenceItem("animations", "Animation Effects", "choice", "On", listOf("On", "Reduced", "Off")),
        PreferenceItem("refresh_rate", "Display Refresh Rate", "choice", "Auto", listOf("Auto", "60 Hz", "120 Hz")),
        PreferenceItem("haptics", "Haptic Intensity", "choice", "Strong", listOf("Off", "Light", "Strong")),
        PreferenceItem("logo_picker", "Logo & Branding", "info", detail = "Choose one of five SMflix logo themes below")
    )
    "playback" -> listOf(
        PreferenceItem("video_quality", "Default Video Quality", "choice", "Auto", listOf("Auto", "480p", "720p", "1080p", "4K")),
        PreferenceItem("audio_language", "Default Audio Language", "choice", "English", listOf("English", "Hindi", "Japanese", "Original")),
        PreferenceItem("subtitle_language", "Subtitle Language", "choice", "English", listOf("Off", "English", "Hindi", "Japanese", "Original")),
        PreferenceItem("subtitle_size", "Subtitle Size", "choice", "Default", listOf("Small", "Default", "Large")),
        PreferenceItem("autoplay_next", "Auto Play Next Episode", "toggle", "On"),
        PreferenceItem("autoplay_preview", "Auto Play Previews", "toggle", "Off"),
        PreferenceItem("skip_intro", "Skip Intro Automatically", "toggle", "Off"),
        PreferenceItem("playback_speed", "Playback Speed", "choice", "1.0×", listOf("0.75×", "1.0×", "1.25×", "1.5×", "2.0×")),
        PreferenceItem("remember_position", "Remember Playback Position", "toggle", "On"),
        PreferenceItem("aspect_ratio", "Aspect Ratio", "choice", "Auto", listOf("Auto", "16:9", "4:3", "Fit")),
        PreferenceItem("playback_note", "Player status", "info", detail = "These preferences will apply when an authorized video player is connected.")
    )
    "downloads" -> listOf(
        PreferenceItem("download_quality", "Download Quality", "choice", "1080p", listOf("480p", "720p", "1080p")),
        PreferenceItem("download_location", "Download Location", "info", detail = "Android-managed storage path · Coming Soon"),
        PreferenceItem("wifi_only", "Wi-Fi Only", "toggle", "On"),
        PreferenceItem("auto_delete", "Auto-delete Watched Downloads", "toggle", "Off"),
        PreferenceItem("storage_usage", "Storage Usage", "info", detail = "No offline media stored"),
        PreferenceItem("manage_downloads", "Manage Downloads", "action", detail = "Requires a supported, authorized offline source", comingSoon = true),
        PreferenceItem("clear_cache", "Clear Cache", "action", detail = "Cache management is not connected yet", comingSoon = true)
    )
    "privacy" -> listOf(
        PreferenceItem("app_lock", "App PIN / Biometric Lock", "action", detail = "Native secure lock integration · Coming Soon", comingSoon = true),
        PreferenceItem("profile_pin", "Profile PIN", "action", detail = "Coming Soon", comingSoon = true),
        PreferenceItem("parental_controls", "Parental Controls", "choice", "Off", listOf("Off", "Basic", "Strict"), detail = "Preference only; content filtering is not enforced yet"),
        PreferenceItem("hide_activity", "Hide Viewing Activity", "toggle", "Off"),
        PreferenceItem("clear_search", "Clear Search History", "action", detail = "History deletion is not wired yet", comingSoon = true),
        PreferenceItem("clear_watch", "Clear Watch History", "action", detail = "History deletion is not wired yet", comingSoon = true),
        PreferenceItem("privacy_info", "Privacy Information", "info", detail = "Your preferences are stored locally with Android DataStore.")
    )
    "integrations" -> listOf(
        PreferenceItem("tmdb_api", "TMDB Metadata API", "action", detail = "Configure and verify your API key"),
        PreferenceItem("anilist", "AniList", "info", detail = "Anime metadata provider · integration status depends on API setup"),
        PreferenceItem("tvmaze", "TVmaze", "info", detail = "TV metadata provider · discovery integration"),
        PreferenceItem("mdblist", "MDBList", "info", detail = "Ratings provider · Coming Soon"),
        PreferenceItem("addons", "Add-ons / Extensions", "action", detail = "Manifest manager · Coming Soon", comingSoon = true)
    )
    "notifications" -> listOf(
        PreferenceItem("notifications_master", "Enable Notifications", "toggle", "On"),
        PreferenceItem("new_episodes", "New Episode Alerts", "toggle", "On"),
        PreferenceItem("new_movies", "New Movie Releases", "toggle", "On"),
        PreferenceItem("anime_updates", "Anime Updates", "toggle", "On"),
        PreferenceItem("app_updates", "App Update Notifications", "toggle", "On")
    )
    "backup" -> listOf(
        PreferenceItem("backup_export", "Create JSON Backup", "action", detail = "Backup and restore engine · Coming Soon", comingSoon = true),
        PreferenceItem("backup_restore", "Restore Backup", "action", detail = "Coming Soon", comingSoon = true),
        PreferenceItem("watchlist_export", "Export Watchlist", "action", detail = "Coming Soon", comingSoon = true),
        PreferenceItem("watchlist_import", "Import Watchlist", "action", detail = "Coming Soon", comingSoon = true),
        PreferenceItem("reset_data", "Reset App Data", "action", detail = "Disabled until a safe reset flow is implemented", comingSoon = true)
    )
    else -> listOf(
        PreferenceItem("help_center", "Help Center & FAQs", "info", detail = "SMflix help content will be added here."),
        PreferenceItem("report_issue", "Report a Problem", "action", detail = "Feedback workflow · Coming Soon", comingSoon = true),
        PreferenceItem("privacy_policy", "Privacy Policy", "info", detail = "Policy document · Coming Soon"),
        PreferenceItem("terms", "Terms & Conditions", "info", detail = "Terms document · Coming Soon"),
        PreferenceItem("app_version", "App Version", "info", detail = "SMflix · Version 1.0")
    )
}

private fun sectionTitle(section: String): String = settingsSections.firstOrNull { it.id == section }?.title ?: "Help & About"

@Composable
fun SettingsDetailScreen(section: String, onBack: () -> Unit, onOpenTmdb: () -> Unit, onManageProfiles: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(SettingsBg).verticalScroll(rememberScrollState()).padding(18.dp)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Text("‹  SETTINGS", color = Color(0xFFF2A7B8), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        Text(sectionTitle(section), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 10.dp))
        Text("SMflix preferences", color = SettingsMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp, bottom = 18.dp))
        itemsFor(section).forEach { item ->
            SettingPreferenceRow(item = item, onAction = {
                when (item.key) {
                    "account_profiles" -> onManageProfiles()
                    "tmdb_api" -> onOpenTmdb()
                    "logo_picker" -> { }
                }
            })
        }
        if (section == "appearance") {
            val contextScope = rememberCoroutineScope()
            val logoVariant by SmflixUiPreferences.logoVariant(context).collectAsState(initial = "violet")
            Spacer(Modifier.height(10.dp))
            Text("LOGO THEMES", color = SettingsMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            SmflixLogoPicker(selectedId = logoVariant) { selected -> contextScope.launch { SmflixUiPreferences.setLogoVariant(context, selected) } }
        }
        if (section == "integrations") Text("Metadata APIs provide discovery information only; they do not grant streaming or download rights.", color = SettingsMuted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun SettingPreferenceRow(item: PreferenceItem, onAction: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stored by SmflixSettingsStore.value(context, item.key, item.default).collectAsState(initial = item.default)
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp),
        color = SettingsCard, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, SettingsBorder)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                Text(item.title, color = Color(0xFFF4F4F5), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (item.detail.isNotBlank()) Text(item.detail, color = SettingsMuted, fontSize = 10.sp, lineHeight = 14.sp, modifier = Modifier.padding(top = 3.dp))
                if (item.comingSoon) Text("COMING SOON", color = Color(0xFFF2A7B8), fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
            }
            when (item.kind) {
                "toggle" -> Switch(checked = stored == "On", onCheckedChange = { value -> scope.launch { SmflixSettingsStore.set(context, item.key, if (value) "On" else "Off") } })
                "choice" -> Box {
                    TextButton(onClick = { menuOpen = true }) { Text("$stored  ⌄", color = Color(0xFFF2A7B8), fontSize = 10.sp) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        item.options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { scope.launch { SmflixSettingsStore.set(context, item.key, option) }; menuOpen = false } ) }
                    }
                }
                "action" -> TextButton(onClick = { if (!item.comingSoon) onAction() }, enabled = !item.comingSoon) { Text(if (item.comingSoon) "Soon" else "Open", color = if (item.comingSoon) SettingsMuted else Color(0xFFF2A7B8), fontSize = 10.sp) }
                else -> Text(" ", color = SettingsMuted)
            }
        }
    }
}
