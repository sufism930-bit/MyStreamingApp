package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import retrofit2.HttpException

private val ScreenBlack = Color(0xFF090A0F)
private val SurfaceBlack = Color(0xFF151720)
private val AccentRed = Color(0xFFE50914)
private val MutedText = Color(0xFF9A9DA8)

private fun tmdbImage(path: String?, size: String = "w500"): String? =
    path?.takeIf { it.isNotBlank() }?.let { "https://image.tmdb.org/t/p/$size$it" }

@Composable
fun HomeScreen(onOpenTmdbSettings: () -> Unit = {}, onOpenMovie: (Int) -> Unit = {}) {
    val context = LocalContext.current
    val apiKey by ApiKeyManager.getTmdbKey(context).collectAsState(initial = "")
    var trending by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popular by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(apiKey, reloadToken) {
        if (apiKey.isBlank()) {
            trending = emptyList()
            popular = emptyList()
            loading = false
            error = null
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            trending = TmdbApi.service.getTrendingMovies(apiKey).results
            popular = TmdbApi.service.getPopularMovies(apiKey).results
        } catch (exception: HttpException) {
            error = when (exception.code()) {
                401, 403 -> "TMDB API key invalid hai. Settings mein key verify karein."
                429 -> "TMDB request limit reach ho gayi. Thodi der baad try karein."
                in 500..599 -> "TMDB server abhi unavailable hai. Dobara try karein."
                else -> "TMDB error (${exception.code()}). Dobara try karein."
            }
        } catch (_: Exception) {
            error = "Internet connection check karein aur dobara try karein."
        } finally {
            loading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ScreenBlack)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SM", color = AccentRed, fontSize = 27.sp, fontWeight = FontWeight.Black)
            Text("FLIX", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("MOVIES & SERIES", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp)) {
            if (apiKey.isBlank()) {
                item { TmdbSetupPrompt(onOpenSettings = onOpenTmdbSettings) }
            } else {
                if (loading && trending.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AccentRed)
                        }
                    }
                }
                if (error != null) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(error.orEmpty(), color = Color.White, fontSize = 14.sp)
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { reloadToken++ },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                            ) { Text("Retry") }
                            TextButton(onClick = onOpenTmdbSettings) {
                                Text("TMDB Settings", color = MutedText)
                            }
                        }
                    }
                }
                trending.firstOrNull()?.let { featured -> item { FeaturedHero(featured) { onOpenMovie(featured.id) } } }
                if (trending.isNotEmpty()) {
                    item { MovieSection("Trending This Week", "Popular with viewers right now", trending, onOpenMovie) }
                }
                if (popular.isNotEmpty()) {
                    item { MovieSection("Popular Movies", "More movies to discover", popular, onOpenMovie) }
                }
                if (!loading && error == null && trending.isEmpty() && popular.isEmpty()) {
                    item {
                        Text(
                            "Abhi movies nahi mil rahi hain. Thodi der baad refresh karein.",
                            color = MutedText,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TmdbSetupPrompt(onOpenSettings: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Your movie world starts here", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Real trending movies, posters, ratings aur details load karne ke liye pehle apni TMDB API key connect karein.",
            color = MutedText,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onOpenSettings,
            colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
            shape = RoundedCornerShape(8.dp)
        ) { Text("Connect TMDB") }
    }
}

@Composable
private fun FeaturedHero(movie: Movie, onClick: () -> Unit) {
    val image = tmdbImage(movie.backdrop_path, "w780") ?: tmdbImage(movie.poster_path, "w500")
    Box(modifier = Modifier.fillMaxWidth().height(440.dp).clickable(onClick = onClick)) {
        if (image != null) {
            AsyncImage(
                model = image,
                contentDescription = movie.title ?: "Featured movie",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(Modifier.fillMaxSize().background(SurfaceBlack))
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.42f), ScreenBlack)
                )
            )
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 22.dp, vertical = 24.dp)) {
            Surface(color = AccentRed, shape = RoundedCornerShape(4.dp)) {
                Text(
                    "TRENDING NOW",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                movie.title ?: "Featured Movie",
                color = Color.White,
                fontSize = 29.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC857), modifier = Modifier.size(16.dp))
                Text(
                    "  ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}  •  ${movie.release_date?.take(4) ?: "Release date unavailable"}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp
                )
            }
            if (!movie.overview.isNullOrBlank()) {
                Spacer(Modifier.height(9.dp))
                Text(
                    movie.overview,
                    color = Color.White.copy(alpha = 0.84f),
                    fontSize = 13.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MovieSection(title: String, subtitle: String, movies: List<Movie>, onOpenMovie: (Int) -> Unit) {
    Column(modifier = Modifier.padding(top = 22.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MutedText, fontSize = 11.sp)
            }
        }
        Row(
            modifier = Modifier.padding(top = 13.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            movies.forEach { movie ->
                Column(modifier = Modifier.width(126.dp).clickable { onOpenMovie(movie.id) }) {
                    val poster = tmdbImage(movie.poster_path)
                    if (poster != null) {
                        AsyncImage(
                            model = poster,
                            contentDescription = movie.title ?: "Movie poster",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(178.dp).clip(RoundedCornerShape(9.dp)).background(SurfaceBlack)
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(178.dp).clip(RoundedCornerShape(9.dp)).background(SurfaceBlack),
                            contentAlignment = Alignment.Center
                        ) { Text("No poster", color = MutedText, fontSize = 11.sp) }
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        movie.title ?: "Untitled",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "★ ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}  •  ${movie.release_date?.take(4) ?: "—"}",
                        color = MutedText,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
