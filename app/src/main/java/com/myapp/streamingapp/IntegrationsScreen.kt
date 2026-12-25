package com.myapp.streamingapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AccentOption(val name: String, val color: Color)

@Composable
fun IntegrationsScreen(
    onOpenTmdb: () -> Unit,
    onManageProfiles: () -> Unit,
    activeProfileName: String
) {
    val options = listOf(
        AccentOption("Default", Color(0xFFF4F4F5)),
        AccentOption("Movie", Color(0xFFD97706)),
        AccentOption("Series", Color(0xFF0EA5E9)),
        AccentOption("Anime", Color(0xFFF472B6)),
        AccentOption("Years", Color(0xFF818CF8))
    )
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF070709))
            .padding(horizontal = 18.dp, vertical = 22.dp)
    ) {
        Text("SMFLIX", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
        Text("Settings", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 5.dp, bottom = 5.dp))
        Text("Personalize your cinema experience", color = Color(0xFFA1A1AA), fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 22.dp))

        Text("DYNAMIC ACCENT", color = Color(0xFFA1A1AA), fontSize = 10.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier.fillMaxWidth().background(Color(0xFF141418), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            options.forEach { option ->
                Row(
                    Modifier.fillMaxWidth().clickable { SmflixThemeState.accent = option.color }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(color = option.color, shape = RoundedCornerShape(50), modifier = Modifier.size(18.dp)) {}
                        Text(option.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    if (SmflixThemeState.accent == option.color) Text("ACTIVE", color = option.color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            TextButton(onClick = { SmflixThemeState.reset() }) { Text("Reset dynamic theme", color = Color(0xFFA1A1AA)) }
        }

        Spacer(Modifier.height(22.dp))
        Text("ACCOUNT & CONTENT", color = Color(0xFFA1A1AA), fontSize = 10.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier.fillMaxWidth().background(Color(0xFF141418), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp)
        ) {
            SettingsAction("Profiles", "Active: $activeProfileName · Manage profiles", onManageProfiles)
            HorizontalDivider(color = Color.White.copy(alpha = 0.07f))
            SettingsAction("TMDB Enrichment", "Movie & show metadata, posters", onOpenTmdb)
            HorizontalDivider(color = Color.White.copy(alpha = 0.07f))
            SettingsAction("MDBList Ratings", "External ratings provider · Coming soon", {})
        }
        Spacer(Modifier.height(18.dp))
        Text("SMflix uses metadata providers for discovery. Streaming availability depends on authorized content sources.",
            color = Color(0xFF777780), fontSize = 11.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun SettingsAction(title: String, subtitle: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 15.dp)) {
        Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Color(0xFFA1A1AA), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
