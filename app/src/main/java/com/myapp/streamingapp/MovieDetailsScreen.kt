package com.myapp.streamingapp

import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.request.ImageRequest
import coil.compose.AsyncImage
import androidx.palette.graphics.Palette
import kotlinx.coroutines.launch
import retrofit2.HttpException

private val DetailsBlack = Color(0xFF090A0F)
private val DetailsRed = Color(0xFFE50914)
private val DetailsMuted = Color(0xFF9A9DA8)
private val DetailsSurface = Color(0xFF151720)

@Composable
fun MovieDetailsScreen(movieId: Int, mediaType: String = "movie", onBack: () -> Unit, onOpenMovie: (Int, String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val imageLoader = remember { ImageLoader(context) }
    val apiKey by ApiKeyManager.getTmdbKey(context).collectAsState(initial = "")
    val activeProfileId by ApiKeyManager.getActiveProfileId(context).collectAsState(initial = "default-profile")
    val watchlist by ApiKeyManager.getWatchlist(context, activeProfileId).collectAsState(initial = emptyList())
    var details by remember(movieId, mediaType) { mutableStateOf<MovieDetails?>(null) }
    var recommendations by remember(movieId, mediaType) { mutableStateOf<List<Movie>>(emptyList()) }
    var loading by remember(movieId, mediaType) { mutableStateOf(false) }
    var error by remember(movieId, mediaType) { mutableStateOf<String?>(null) }
    val saved = watchlist.any { it.id == movieId && (it.media_type ?: "movie") == mediaType }

    LaunchedEffect(details?.id, mediaType) {
        val current = details ?: return@LaunchedEffect
        val imageUrl = current.backdropUrl ?: current.posterUrl
            ?: current.backdrop_path?.let { "https://image.tmdb.org/t/p/w780$it" }
            ?: current.poster_path?.let { "https://image.tmdb.org/t/p/w500$it" }
        if (!imageUrl.isNullOrBlank()) {
            runCatching {
                val request = ImageRequest.Builder(context).data(imageUrl).allowHardware(false).build()
                val drawable = imageLoader.execute(request).drawable
                val bitmap = (drawable as? BitmapDrawable)?.bitmap
                if (bitmap != null) {
                    val palette = Palette.from(bitmap).generate()
                    val rgb = palette.vibrantSwatch?.rgb ?: palette.mutedSwatch?.rgb ?: palette.dominantSwatch?.rgb
                    if (rgb != null) SmflixThemeState.accent = Color(rgb)
                }
            }
        }
    }

    LaunchedEffect(movieId, mediaType, apiKey) {
        if (apiKey.isBlank() && mediaType != "anilist" && mediaType != "tvmaze") {
            error = "Movie details ke liye Settings mein TMDB API key connect karein."
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            details = when (mediaType) {
                "tv" -> TmdbApi.service.getTvDetails(movieId, apiKey)
                "anilist" -> AniListApi.getAnimeDetails(movieId)
                "tvmaze" -> TvMazeApi.details(movieId)
                else -> TmdbApi.service.getMovieDetails(movieId, apiKey)
            }
            recommendations = if (mediaType == "tv") TmdbApi.service.getTvRecommendations(movieId, apiKey).results
                else if (mediaType == "movie") TmdbApi.service.getMovieRecommendations(movieId, apiKey).results
                else emptyList()
        } catch (exception: HttpException) {
            error = when (exception.code()) {
                401, 403 -> "TMDB API key invalid hai. Settings mein verify karein."
                404 -> "Movie details nahi mil sake."
                429 -> "Request limit reach ho gayi. Thodi der baad try karein."
                else -> "TMDB error (${exception.code()}). Dobara try karein."
            }
        } catch (_: Exception) {
            error = "Internet connection check karein aur dobara try karein."
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(DetailsBlack).verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp, top = 4.dp)) {
            Text("‹  Back", color = Color.White, fontSize = 16.sp)
        }
        if (loading && details == null) {
            Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SmflixThemeState.accent)
            }
        }
        error?.let { Text(it, color = Color.White, modifier = Modifier.padding(24.dp)) }
        details?.let { movie ->
            val backdrop = movie.backdropUrl ?: movie.posterUrl ?: movie.backdrop_path?.let { "https://image.tmdb.org/t/p/w780$it" }
            Box(Modifier.fillMaxWidth().height(300.dp)) {
                if (backdrop != null) {
                    AsyncImage(model = backdrop, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else Box(Modifier.fillMaxSize().background(DetailsSurface))
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, DetailsBlack.copy(alpha = 0.6f), DetailsBlack))))
                Text(movie.displayTitle, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.BottomStart).padding(20.dp))
            }
            Column(Modifier.padding(horizontal = 20.dp)) {
                if (!movie.tagline.isNullOrBlank()) {
                    Text(movie.tagline, color = DetailsMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(10.dp))
                }
                Text("★ ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}   •   ${movie.displayDate?.take(4) ?: "Year N/A"}   •   ${movie.displayRuntime?.let { if (mediaType == "tv") "$it min/episode" else "$it min" } ?: "Runtime N/A"}",
                    color = Color(0xFFFFC857), fontSize = 12.sp)
                if (movie.genres.isNotEmpty()) Text(movie.genres.joinToString("  •  ") { it.name }, color = DetailsMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 9.dp))
                Spacer(Modifier.height(18.dp))
                Button(onClick = {
                    scope.launch {
                        if (saved) ApiKeyManager.removeFromWatchlist(context, activeProfileId, movieId, mediaType)
                        else ApiKeyManager.addToWatchlist(context, activeProfileId, movie.asMovie(mediaType))
                    }
                }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (saved) DetailsSurface else SmflixThemeState.accent),
                    shape = RoundedCornerShape(9.dp)) {
                    Text(if (saved) "✓  Added to Watchlist" else "+  Add to Watchlist", color = Color.White)
                }
                Spacer(Modifier.height(22.dp))
                Text("Overview", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(movie.overview?.takeIf { it.isNotBlank() } ?: "No overview available.", color = DetailsMuted,
                    fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 8.dp))
                if (recommendations.isNotEmpty()) {
                    Spacer(Modifier.height(26.dp))
                    Text("You May Also Like", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    recommendations.forEach { RecommendationRow(it) { onOpenMovie(it.id, mediaType) } }
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun RecommendationRow(movie: Movie, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        val poster = movie.poster_path?.let { "https://image.tmdb.org/t/p/w185$it" }
        if (poster != null) AsyncImage(model = poster, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.size(62.dp, 88.dp))
        else Box(Modifier.size(62.dp, 88.dp).background(DetailsSurface))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(movie.displayTitle, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${movie.displayDate?.take(4) ?: "Year N/A"}  •  ★ ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}",
                color = DetailsMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
        }
        TextButton(onClick = onClick) { Text("View", color = SmflixThemeState.accent) }
    }
}
