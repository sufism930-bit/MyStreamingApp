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
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SettingsBg = Color(0xFF050507)
private val SettingsCard = Color(0xB8171118)
private val SettingsMuted = Color(0xFFA1A1AA)
private val SettingsPurple = Color(0xFFB84B68)
private val SettingsBorder = Color.White.copy(alpha = 0.15f)

@Composable
fun SettingsScreen(
    onOpenTmdb: () -> Unit = {},
    onManageProfiles: () -> Unit = {},
    activeProfileName: String = "My Profile"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val refreshRate by SmflixUiPreferences.refreshRate(context).collectAsState(initial = "Auto")
    val hapticIntensity by SmflixUiPreferences.hapticIntensity(context).collectAsState(initial = "Strong")
    val animationMode by SmflixUiPreferences.animationMode(context).collectAsState(initial = "On")
    val logoVariant by SmflixUiPreferences.logoVariant(context).collectAsState(initial = "violet")
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf("Appearance & Personalization") }
    var accent by remember { mutableStateOf("Purple") }
    var switches by remember {
        mutableStateOf(
            mapOf(
                "OLED / Dark Theme" to true, "Dynamic Theme" to true,
                "Auto Play Next Episode" to true, "Auto Play Previews" to false,
                "Remember Playback Position" to true, "Wi-Fi Only Downloads" to true,
                "App Lock (Demo)" to false, "Hide Viewing Activity" to false,
                "Enable Notifications" to true, "New Episode Alerts" to true,
                "New Movie Releases" to true, "Anime Updates" to true,
                "App Update Notifications" to true
            )
        )
    }
    fun setSwitch(key: String, value: Boolean) {
        switches = switches.toMutableMap().apply { put(key, value) }
    }

    Column(
        Modifier.fillMaxSize().background(SettingsBg).verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("⚙", color = SettingsPurple, fontSize = 30.sp)
            Column(Modifier.weight(1f)) {
                Text("SETTINGS", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Text("Customize your SMflix experience", color = SettingsMuted, fontSize = 12.sp)
            }
            Surface(color = Color(0xFF21102F), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, SettingsPurple.copy(alpha = .45f))) {
                Text("PREVIEW", color = Color(0xFFF2A7B8), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }

        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search settings...", color = SettingsMuted, fontSize = 13.sp) },
            leadingIcon = { Text("⌕", color = SettingsMuted, fontSize = 23.sp) },
            singleLine = true, shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedBorderColor = SettingsPurple, unfocusedBorderColor = SettingsBorder,
                cursorColor = SettingsPurple
            )
        )

        Surface(
            color = Color(0xB8271820), shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, SettingsPurple.copy(alpha = .38f)),
            modifier = Modifier.fillMaxWidth().clickable { onManageProfiles() }
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = Color(0xFF3A202B), shape = RoundedCornerShape(50), modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("🎬", fontSize = 23.sp) }
                }
                Column(Modifier.weight(1f)) {
                    Text("YOUR PROFILE", color = Color(0xFFF2A7B8), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(activeProfileName, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Manage profiles · Switch profile", color = SettingsMuted, fontSize = 11.sp)
                }
                Text("›", color = Color.White, fontSize = 28.sp)
            }
        }

        val sections = listOf(
            "Appearance & Personalization" to "🎨",
            "Logo & Branding" to "✦",
            "Playback Settings" to "▶",
            "Downloads & Storage" to "⬇",
            "Privacy & Security" to "🛡",
            "API & Integrations" to "⌘",
            "Notifications" to "♧",
            "Backup & Data" to "☁",
            "Help & About" to "ⓘ"
        )
        sections.filter { query.isBlank() || it.first.contains(query, true) }.forEach { (name, icon) ->
            val isOpen = expanded == name || query.isNotBlank()
            Surface(
                color = SettingsCard, shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, if (isOpen) SettingsPurple.copy(alpha = .38f) else SettingsBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clickable { expanded = if (expanded == name) "" else name }.padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(icon, fontSize = 22.sp, color = SettingsPurple)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(sectionSubtitle(name), color = SettingsMuted, fontSize = 10.sp)
                        }
                        Text(if (isOpen) "⌃" else "›", color = SettingsMuted, fontSize = 22.sp)
                    }
                    if (isOpen) {
                        HorizontalDivider(color = SettingsBorder)
                        when (name) {
                            "Appearance & Personalization" -> {
                                Text("ACCENT COLOR", color = SettingsMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Purple", "Blue", "Pink", "Green", "Gold").forEach { colorName ->
                                        val c = when (colorName) {
                                            "Blue" -> Color(0xFF2196F3); "Pink" -> Color(0xFFEC4899)
                                            "Green" -> Color(0xFF22C55E); "Gold" -> Color(0xFFF59E0B)
                                            else -> SettingsPurple
                                        }
                                        Surface(
                                            color = c, shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(if (accent == colorName) 2.dp else 0.dp, Color.White),
                                            modifier = Modifier.size(34.dp).clickable { accent = colorName; SmflixThemeState.accent = c }
                                        ) { Box(contentAlignment = Alignment.Center) { if (accent == colorName) Text("✓", color = Color.White, fontWeight = FontWeight.Bold) } }
                                    }
                                }
                                DemoToggle("OLED / Dark Theme", switches, ::setSwitch)
                                DemoToggle("Dynamic Theme", switches, ::setSwitch)
                                DemoChoice("App Language", "English", listOf("English", "Hindi", "Japanese"))
                                DemoChoice("Poster Display Style", "Default", listOf("Default", "Compact", "Large"))
                                PersistentChoice("Animation Effects", animationMode, listOf("On", "Reduced", "Off")) { scope.launch { SmflixUiPreferences.setAnimationMode(context, it) } }
                                PersistentChoice("Display Refresh Rate", refreshRate, listOf("Auto", "60 Hz", "120 Hz")) { scope.launch { SmflixUiPreferences.setRefreshRate(context, it) } }
                                PersistentChoice("Haptic Intensity", hapticIntensity, listOf("Off", "Light", "Strong")) { scope.launch { SmflixUiPreferences.setHapticIntensity(context, it) } }
                                DemoNote("Refresh rate is a request to Android; the display and system decide which supported mode can be used.")
                                DemoAction("Reset Appearance", "Restore default theme and colors") { accent = "Purple"; SmflixThemeState.reset() }
                            }
                            "Logo & Branding" -> {
                                SmflixLogoPicker(selectedId = logoVariant) { selected ->
                                    scope.launch { SmflixUiPreferences.setLogoVariant(context, selected) }
                                }
                            }
                            "Playback Settings" -> {
                                DemoChoice("Default Video Quality", "Auto", listOf("Auto", "480p", "720p", "1080p", "4K"))
                                DemoChoice("Default Audio Language", "English", listOf("English", "Hindi", "Japanese", "Original"))
                                DemoChoice("Subtitle Language", "English", listOf("Off", "English", "Hindi", "Japanese"))
                                DemoChoice("Subtitle Size & Style", "Default", listOf("Small", "Default", "Large"))
                                DemoToggle("Auto Play Next Episode", switches, ::setSwitch)
                                DemoToggle("Auto Play Previews", switches, ::setSwitch)
                                DemoToggle("Remember Playback Position", switches, ::setSwitch)
                                DemoChoice("Playback Speed", "1.0×", listOf("0.75×", "1.0×", "1.25×", "1.5×", "2.0×"))
                                DemoChoice("Aspect Ratio", "Auto", listOf("Auto", "16:9", "4:3", "Fit"))
                                DemoNote("Playback preferences are a UI demo until an authorized video player is connected.")
                            }
                            "Downloads & Storage" -> {
                                DemoChoice("Download Quality", "1080p", listOf("480p", "720p", "1080p"))
                                DemoChoice("Download Location", "Internal Storage", listOf("Internal Storage", "External Storage"))
                                DemoToggle("Wi-Fi Only Downloads", switches, ::setSwitch)
                                DemoInfo("Storage Usage", "Demo data · 2.4 GB used")
                                DemoAction("Manage Downloads", "Offline downloads will be available with a supported source") {}
                                DemoAction("Clear Cache", "Demo action · no files will be deleted") {}
                            }
                            "Privacy & Security" -> {
                                DemoToggle("App Lock (Demo)", switches, ::setSwitch)
                                DemoChoice("Parental Controls", "Off", listOf("Off", "Basic", "Strict"))
                                DemoChoice("Age Rating Restrictions", "18+", listOf("All ages", "13+", "16+", "18+"))
                                DemoToggle("Hide Viewing Activity", switches, ::setSwitch)
                                DemoAction("Clear Search History", "Preview only · no history is deleted") {}
                                DemoAction("Clear Watch History", "Preview only · no history is deleted") {}
                            }
                            "API & Integrations" -> {
                                DemoAction("TMDB API", "Configure and verify metadata API key", onOpenTmdb)
                                DemoInfo("AniList", "Anime metadata · connected in discovery")
                                DemoInfo("TVmaze", "TV metadata · connected in discovery")
                                DemoInfo("MDBList", "Ratings integration · coming soon")
                                DemoAction("Manage API Keys", "Open provider configuration", onOpenTmdb)
                                DemoAction("Add-ons / Extensions", "Extension marketplace · coming soon") {}
                            }
                            "Notifications" -> {
                                DemoToggle("Enable Notifications", switches, ::setSwitch)
                                DemoToggle("New Episode Alerts", switches, ::setSwitch)
                                DemoToggle("New Movie Releases", switches, ::setSwitch)
                                DemoToggle("Anime Updates", switches, ::setSwitch)
                                DemoToggle("App Update Notifications", switches, ::setSwitch)
                            }
                            "Backup & Data" -> {
                                DemoAction("Backup App Settings", "Demo preview · backup not created") {}
                                DemoAction("Restore Backup", "Available when backup support is added") {}
                                DemoAction("Export Watchlist", "Export feature · coming soon") {}
                                DemoAction("Import Watchlist", "Import feature · coming soon") {}
                                DemoAction("Reset App Data", "Destructive action disabled in demo") {}
                            }
                            "Help & About" -> {
                                DemoAction("Help Center", "FAQs and usage guidance") {}
                                DemoAction("Report a Problem", "Feedback form · coming soon") {}
                                DemoAction("Privacy Policy", "Policy page · coming soon") {}
                                DemoAction("Terms & Conditions", "Terms page · coming soon") {}
                                DemoInfo("App Version", "SMflix · Demo build 1.0")
                            }
                        }
                    }
                }
            }
        }

        Text("SMFLIX  •  WATCH BEYOND LIMITS", color = SettingsMuted, fontSize = 10.sp, letterSpacing = 1.4.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

private fun sectionSubtitle(name: String): String = when (name) {
    "Appearance & Personalization" -> "Themes, colors and language"
    "Logo & Branding" -> "Choose your SMflix identity"
    "Playback Settings" -> "Quality, audio and subtitles"
    "Downloads & Storage" -> "Offline content and storage"
    "Privacy & Security" -> "Protect your profile and data"
    "API & Integrations" -> "Metadata providers and extensions"
    "Notifications" -> "Updates and alerts"
    "Backup & Data" -> "Export and restore your data"
    else -> "Support and app information"
}

@Composable
private fun PersistentChoice(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth().clickable { open = true }.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color(0xFFE4E4E7), fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("$selected  ⌄", color = Color(0xFFF2A7B8), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); open = false })
            }
        }
    }
}

@Composable
private fun DemoToggle(label: String, switches: Map<String, Boolean>, onChange: (String, Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color(0xFFE4E4E7), fontSize = 12.sp, modifier = Modifier.weight(1f))
        Switch(checked = switches[label] ?: false, onCheckedChange = { onChange(label, it) })
    }
}

@Composable
private fun DemoChoice(label: String, initial: String, options: List<String>) {
    var selected by remember { mutableStateOf(initial) }
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth().clickable { open = true }.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color(0xFFE4E4E7), fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("$selected  ⌄", color = Color(0xFFD8B4FE), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { selected = option; open = false }) }
        }
    }
}

@Composable
private fun DemoAction(label: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = Color(0xFFE4E4E7), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(detail, color = SettingsMuted, fontSize = 10.sp)
        }
        Text("›", color = SettingsPurple, fontSize = 22.sp)
    }
}

@Composable
private fun DemoInfo(label: String, detail: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color(0xFFE4E4E7), fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(detail, color = SettingsMuted, fontSize = 10.sp)
    }
}

@Composable
private fun DemoNote(text: String) {
    Text(text, color = Color(0xFFD8B4FE), fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(vertical = 9.dp))
}
