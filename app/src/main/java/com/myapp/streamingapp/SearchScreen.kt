package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import kotlinx.coroutines.async
import kotlinx.coroutines.delay

private val SearchBackground = Color(0xFF090A0F)
private val SearchSurface = Color(0xFF151720)
private val SearchMuted = Color(0xFF9A9DA8)

@Composable
fun SearchScreen(onOpenMovie: (Int, String) -> Unit = { _, _ -> }) {
    val context = LocalContext.current
    val dynamicAccent = SmflixThemeState.accent
    val hapticIntensity by SmflixUiPreferences.hapticIntensity(context).collectAsState(initial = "Strong")
    val apiKey by ApiKeyManager.getTmdbKey(context).collectAsState(initial = "")
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf("Relevance") }

    LaunchedEffect(query, apiKey) {
        val term = query.trim()
        if (term.length < 2) {
            results = emptyList()
            loading = false
            error = null
            return@LaunchedEffect
        }
        delay(400)
        loading = true
        error = null
        val tmdbTask = async {
            if (apiKey.isNotBlank()) runCatching {
                TmdbApi.service.searchMovies(apiKey, term, includeAdult = false).results
                    .filter { it.media_type == "movie" || it.media_type == "tv" }
            }.getOrDefault(emptyList()) else emptyList()
        }
        val animeTask = async { runCatching { AniListApi.searchAnime(term) }.getOrDefault(emptyList()) }
        val tvmazeTask = async { runCatching { TvMazeApi.search(term) }.getOrDefault(emptyList()) }
        val tmdb = tmdbTask.await()
        val anime = animeTask.await()
        val tvmaze = tvmazeTask.await()
        val seen = mutableSetOf<String>()
        results = (tmdb + anime + tvmaze).filter { item ->
            val normalizedTitle = item.displayTitle.trim().lowercase()
            val year = item.displayDate?.take(4).orEmpty()
            seen.add("$normalizedTitle-$year")
        }
        if (results.isEmpty()) {
            error = if (apiKey.isBlank()) {
                "TMDB results ke liye Settings mein API key add karein. AniList aur TVmaze par bhi result nahi mila."
            } else "Koi result nahi mila. Spelling check karke dobara try karein."
        }
        loading = false
    }

    val filteredResults = results.filter { item ->
        when (selectedFilter) {
            "Movies" -> item.contentType == "movie"
            "Series" -> item.contentType == "tv" || item.contentType == "tvmaze"
            "Anime" -> item.contentType == "anilist"
            else -> true
        }
    }.let { list ->
        when (selectedSort) {
            "Rating" -> list.sortedByDescending { it.vote_average ?: -1.0 }
            "Newest" -> list.sortedByDescending { it.displayDate.orEmpty() }
            "A–Z" -> list.sortedBy { it.displayTitle.lowercase() }
            else -> list
        }
    }

    Column(Modifier.fillMaxSize().background(SearchBackground).padding(horizontal = 18.dp, vertical = 16.dp)) {
        Text("Universal Discovery", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text("Movies • TV Shows • Anime", color = SearchMuted, fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("Search title, movie, anime or series...", color = SearchMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SearchMuted) },
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = SearchMuted)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = dynamicAccent,
                focusedBorderColor = dynamicAccent, unfocusedBorderColor = SearchSurface,
                focusedContainerColor = SearchSurface, unfocusedContainerColor = SearchSurface
            )
        )
        if (query.trim().length >= 2) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Movies", "Series", "Anime").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter, onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = dynamicAccent.copy(alpha = 0.24f),
                            selectedLabelColor = Color.White, labelColor = SearchMuted
                        )
                    )
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Sort:", color = SearchMuted, fontSize = 12.sp)
                listOf("Relevance", "Rating", "Newest", "A–Z").forEach { sort ->
                    FilterChip(selected = selectedSort == sort, onClick = { selectedSort = sort },
                        label = { Text(sort, fontSize = 11.sp) })
                }
            }
        }
        when {
            query.trim().length < 2 -> SearchMessage("Search ke liye kam se kam 2 letters likhein.")
            loading -> Box(Modifier.fillMaxWidth().padding(top = 36.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = dynamicAccent)
            }
            error != null -> SearchMessage(error.orEmpty())
            filteredResults.isEmpty() -> SearchMessage("Is category mein koi result nahi mila.")
            else -> {
                Text("${filteredResults.size} results  •  TMDB + AniList + TVmaze",
                    color = SearchMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredResults, key = { "${it.contentType}-${it.id}" }) { item ->
                        SearchResultRow(item) { SmflixHaptics.perform(context, hapticIntensity, strong = true); onOpenMovie(item.id, item.contentType) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchMessage(message: String) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 36.dp), contentAlignment = Alignment.Center) {
        Text(message, color = SearchMuted, fontSize = 14.sp)
    }
}

@Composable
private fun SearchResultRow(item: Movie, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SearchSurface)
            .clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        val poster = item.imageUrl ?: item.poster_path?.takeIf { it.isNotBlank() }?.let { "https://image.tmdb.org/t/p/w342$it" }
        if (poster != null) AsyncImage(
            model = poster, contentDescription = item.displayTitle, contentScale = ContentScale.Crop,
            modifier = Modifier.size(92.dp, 132.dp).clip(RoundedCornerShape(8.dp))
        ) else Box(Modifier.size(92.dp, 132.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF252936)), contentAlignment = Alignment.Center) {
            Text("No poster", color = SearchMuted, fontSize = 11.sp)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp, top = 3.dp)) {
            Text(item.displayTitle, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            val typeLabel = when (item.contentType) {
                "tv" -> "TV Series"
                "tvmaze" -> "TV Series • TVmaze"
                "anilist" -> "Anime • AniList"
                else -> "Movie"
            }
            Text("$typeLabel  •  ${item.displayDate?.take(4) ?: "Year unavailable"}  •  ★ ${item.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}",
                color = Color(0xFFFFC857), fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            if (!item.overview.isNullOrBlank()) Text(
                item.overview, color = SearchMuted, fontSize = 11.sp, lineHeight = 16.sp,
                maxLines = 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
