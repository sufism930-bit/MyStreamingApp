package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.coroutines.delay
import retrofit2.HttpException

private val SearchBackground = Color(0xFF090A0F)
private val SearchSurface = Color(0xFF151720)
private val SearchRed = Color(0xFFE50914)
private val SearchMuted = Color(0xFF9A9DA8)

@Composable
fun SearchScreen(onOpenMovie: (Int) -> Unit = {}) {
    val context = LocalContext.current
    val apiKey by ApiKeyManager.getTmdbKey(context).collectAsState(initial = "")
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query, apiKey) {
        val searchTerm = query.trim()
        if (searchTerm.length < 2 || apiKey.isBlank()) {
            results = emptyList()
            loading = false
            error = null
            return@LaunchedEffect
        }

        delay(400)
        loading = true
        error = null
        try {
            results = TmdbApi.service.searchMovies(
                apiKey = apiKey,
                query = searchTerm,
                includeAdult = false
            ).results
        } catch (exception: HttpException) {
            error = when (exception.code()) {
                401, 403 -> "TMDB API key invalid hai. Settings mein key verify karein."
                429 -> "Search limit reach ho gayi. Thodi der baad try karein."
                in 500..599 -> "TMDB server abhi unavailable hai. Dobara try karein."
                else -> "Search error (${exception.code()}). Dobara try karein."
            }
            results = emptyList()
        } catch (_: Exception) {
            error = "Internet connection check karein aur dobara try karein."
            results = emptyList()
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SearchBackground)
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(
            "Discover Movies",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "Find your next favourite movie",
            color = SearchMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search movies...", color = SearchMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SearchMuted) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = SearchMuted)
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = SearchRed,
                focusedBorderColor = SearchRed,
                unfocusedBorderColor = SearchSurface,
                focusedContainerColor = SearchSurface,
                unfocusedContainerColor = SearchSurface
            )
        )

        when {
            apiKey.isBlank() -> SearchMessage("Pehle Settings mein TMDB API key connect karein.")
            query.trim().length < 2 -> SearchMessage("Movie search karne ke liye kam se kam 2 letters likhein.")
            loading -> Box(
                modifier = Modifier.fillMaxWidth().padding(top = 36.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = SearchRed) }
            error != null -> SearchMessage(error.orEmpty())
            results.isEmpty() -> SearchMessage("Koi movie nahi mili. Spelling check karke dobara try karein.")
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(results, key = { it.id }) { movie ->
                    MovieSearchResult(movie) { onOpenMovie(movie.id) }
                }
            }
        }
    }
}

@Composable
private fun SearchMessage(message: String) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 36.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = SearchMuted, fontSize = 14.sp)
    }
}

@Composable
private fun MovieSearchResult(movie: Movie, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SearchSurface)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        val poster = movie.poster_path?.takeIf { it.isNotBlank() }
            ?.let { "https://image.tmdb.org/t/p/w342$it" }

        if (poster != null) {
            AsyncImage(
                model = poster,
                contentDescription = movie.title ?: "Movie poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(width = 92.dp, height = 132.dp).clip(RoundedCornerShape(8.dp))
            )
        } else {
            Box(
                modifier = Modifier.size(width = 92.dp, height = 132.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF252936)),
                contentAlignment = Alignment.Center
            ) {
                Text("No poster", color = SearchMuted, fontSize = 11.sp)
            }
        }

        Column(
            modifier = Modifier.weight(1f).padding(start = 12.dp, top = 3.dp)
        ) {
            Text(
                movie.title ?: "Untitled",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${movie.release_date?.take(4) ?: "Release year unavailable"}  •  ★ ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}",
                color = Color(0xFFFFC857),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            if (!movie.overview.isNullOrBlank()) {
                Text(
                    movie.overview,
                    color = SearchMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
