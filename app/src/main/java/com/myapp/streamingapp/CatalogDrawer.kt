package com.myapp.streamingapp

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class CatalogEntry(val title: String, val subtitle: String, val group: String, val icon: String)

@Composable
fun CatalogDrawer(onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    val entries = remember {
        listOf(
            CatalogEntry("Trending Movies", "What's popular right now", "MOVIES", "🔥"),
            CatalogEntry("Popular Movies", "Audience favourites", "MOVIES", "★"),
            CatalogEntry("New Releases · 2026", "Fresh movie releases", "MOVIES", "✦"),
            CatalogEntry("Recommended Movies", "Discover something new", "MOVIES", "✧"),
            CatalogEntry("Movie Genres", "Explore by genre", "MOVIES", "▦"),
            CatalogEntry("Movie Universes", "40 franchise collections", "MOVIES", "◈"),
            CatalogEntry("Trending Series", "Popular TV right now", "WEB SERIES", "▣"),
            CatalogEntry("Popular Series", "Most-watched shows", "WEB SERIES", "★"),
            CatalogEntry("New Series · 2026", "Latest series releases", "WEB SERIES", "✦"),
            CatalogEntry("Recommended Series", "Picked for discovery", "WEB SERIES", "✧"),
            CatalogEntry("Series Genres", "Browse show categories", "WEB SERIES", "▦"),
            CatalogEntry("Series Universes", "Connected story worlds", "WEB SERIES", "◈"),
            CatalogEntry("Trending Anime", "Anime everyone is watching", "ANIME", "🔥"),
            CatalogEntry("Popular Anime", "Fan favourites", "ANIME", "★"),
            CatalogEntry("Currently Airing", "Follow ongoing anime", "ANIME", "◉"),
            CatalogEntry("New & Popular Anime Movies", "Anime films to discover", "ANIME", "✦"),
            CatalogEntry("Anime Formats", "TV, Movie, OVA, ONA and more", "ANIME", "▤"),
            CatalogEntry("Anime Genres", "20 genre collections", "ANIME", "▦"),
            CatalogEntry("Anime by Year", "2024, 2025, 2026+ folders", "ANIME", "▣"),
            CatalogEntry("Anime Universes", "32 franchise collections", "ANIME", "◈"),
            CatalogEntry("My Watchlist", "Your saved titles", "YOUR LIBRARY", "♡"),
            CatalogEntry("Search Everything", "Find movies, series and anime", "YOUR LIBRARY", "⌕")
        )
    }
    var query by remember { mutableStateOf("") }
    var grid by remember { mutableStateOf(true) }
    val filtered = entries.filter { it.title.contains(query, true) || it.group.contains(query, true) || it.subtitle.contains(query, true) }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .68f)).clickable { onDismiss() }, contentAlignment = Alignment.CenterStart) {
        Surface(
            modifier = Modifier.fillMaxHeight().fillMaxWidth(.88f).clickable(enabled = false) {},
            color = Color(0xFF0B090D), shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .13f)),
            shadowElevation = 24.dp
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SMFLIX CATALOG", color = Color(0xFFF2A7B8), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("Explore your universe", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    TextButton(onClick = onDismiss) { Text("CLOSE", color = Color(0xFFF2A7B8), fontSize = 11.sp) }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search catalog...", color = Color(0xFF8D8791), fontSize = 13.sp) },
                    singleLine = true, shape = RoundedCornerShape(15.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFB84B68), unfocusedBorderColor = Color.White.copy(alpha = .15f),
                        cursorColor = Color(0xFFF2A7B8)
                    )
                )
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${filtered.size} COLLECTIONS", color = Color(0xFF8D8791), fontSize = 9.sp, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { grid = true }) { Text("GRID", color = if (grid) Color(0xFFF2A7B8) else Color.Gray, fontSize = 10.sp) }
                    TextButton(onClick = { grid = false }) { Text("LIST", color = if (!grid) Color(0xFFF2A7B8) else Color.Gray, fontSize = 10.sp) }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    filtered.groupBy { it.group }.forEach { (group, groupItems) ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(group, color = Color(0xFFB84B68), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            if (grid) {
                                groupItems.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { entry -> CatalogTile(entry, Modifier.weight(1f)) { onSelect(entry.title) } }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                groupItems.forEach { entry -> CatalogListRow(entry) { onSelect(entry.title) } }
                            }
                        }
                    }
                    if (filtered.isEmpty()) Text("No collections found", color = Color(0xFF8D8791), modifier = Modifier.padding(20.dp))
                }
                Text("Ctrl + K  ·  QUICK CATALOG", color = Color(0xFF716B75), fontSize = 9.sp, letterSpacing = 1.1.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp))
            }
        }
    }
}

@Composable
private fun CatalogTile(entry: CatalogEntry, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(86.dp).clickable(onClick = onClick), color = Color(0xFF19131A), shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .08f))) {
        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(entry.icon, color = Color(0xFFF2A7B8), fontSize = 18.sp)
            Column {
                Text(entry.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(entry.subtitle, color = Color(0xFF938B96), fontSize = 9.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CatalogListRow(entry: CatalogEntry, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).background(Color(0xFF171219), RoundedCornerShape(12.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(entry.icon, color = Color(0xFFF2A7B8), fontSize = 19.sp, modifier = Modifier.padding(end = 12.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(entry.subtitle, color = Color(0xFF938B96), fontSize = 10.sp)
        }
        Text("›", color = Color(0xFFF2A7B8), fontSize = 20.sp)
    }
}
