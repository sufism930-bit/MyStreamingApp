package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

private val LibraryBlack = Color(0xFF070709)
private val LibrarySurface = Color(0xFF141418)
private val LibraryMuted = Color(0xFFA1A1AA)

@Composable
fun LibraryScreen(onOpenMovie: (Int, String) -> Unit = { _, _ -> }, onBrowse: () -> Unit = {}) {
    val activeAccent = SmflixThemeState.accent
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hapticIntensity by SmflixUiPreferences.hapticIntensity(context).collectAsState(initial = "Strong")
    val activeProfileId by ApiKeyManager.getActiveProfileId(context).collectAsState(initial = "default-profile")
    val watchlist by ApiKeyManager.getWatchlist(context, activeProfileId).collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().background(LibraryBlack).padding(horizontal = 18.dp, vertical = 18.dp)) {
        Text("WATCHLIST", color = activeAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        Text("My Library", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("Your saved movies and anime", color = LibraryMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
        if (watchlist.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Your watchlist is empty", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Save movies and anime from their details page.", color = LibraryMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onBrowse, colors = ButtonDefaults.buttonColors(containerColor = activeAccent)) {
                        Text("Discover Movies & Anime")
                    }
                }
            }
        } else {
            Text("${watchlist.size} saved movie(s)", color = LibraryMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(watchlist, key = { "${it.media_type ?: "movie"}-${it.id}" }) { movie ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(LibrarySurface).clickable { SmflixHaptics.perform(context, hapticIntensity, strong = true); onOpenMovie(movie.id, movie.contentType) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val poster = movie.imageUrl ?: movie.poster_path?.let { "https://image.tmdb.org/t/p/w185$it" }
                        if (poster != null) {
                            AsyncImage(model = poster, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.size(72.dp, 104.dp).clip(RoundedCornerShape(7.dp)))
                        } else {
                            Box(Modifier.size(72.dp, 104.dp).background(Color(0xFF252936)), contentAlignment = Alignment.Center) {
                                Text("No poster", color = LibraryMuted, fontSize = 10.sp)
                            }
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(movie.displayTitle, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("${when (movie.contentType) { "tv", "tvmaze" -> "TV Series"; "anilist" -> "Anime"; else -> "Movie" }}  •  ${movie.displayDate?.take(4) ?: "Year N/A"}  •  ★ ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}", color = LibraryMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                            Text("View details", color = activeAccent, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                        IconButton(onClick = { SmflixHaptics.perform(context, hapticIntensity); scope.launch { ApiKeyManager.removeFromWatchlist(context, activeProfileId, movie.id, movie.contentType) } }) {
                            Text("×", color = activeAccent, fontSize = 24.sp)
                        }
                    }
                }
            }
        }
    }
}
