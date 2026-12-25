package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import kotlinx.coroutines.async

private val ScreenBlack = Color(0xFF090A0F)
private val SurfaceBlack = Color(0xFF151720)
private val AccentRed = Color(0xFFE50914)
private val MutedText = Color(0xFF9A9DA8)

private data class HomeGenre(val title: String, val id: Int, val isTv: Boolean = false)

private val homeGenres = listOf(
    HomeGenre("Action & Adventure", 10759, true),
    HomeGenre("Comedy", 35),
    HomeGenre("Sci-Fi & Fantasy", 10765, true),
    HomeGenre("Horror", 27),
    HomeGenre("Drama", 18),
    HomeGenre("Animation", 16)
)

private fun tmdbImage(path: String?, size: String = "w500"): String? =
    path?.takeIf { it.isNotBlank() }?.let { "https://image.tmdb.org/t/p/$size$it" }

@Composable
fun HomeScreen(onOpenTmdbSettings: () -> Unit = {}, onOpenContent: (Int, String) -> Unit = { _, _ -> }) {
    val context = LocalContext.current
    val apiKey by ApiKeyManager.getTmdbKey(context).collectAsState(initial = "")
    val activeProfileId by ApiKeyManager.getActiveProfileId(context).collectAsState(initial = "default-profile")
    val watchlist by ApiKeyManager.getWatchlist(context, activeProfileId).collectAsState(initial = emptyList())

    var trendingMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var trendingTv by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularTv by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var newMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var newSeries by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var trendingAnime by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularAnime by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var airingAnime by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var animeMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var animeYears by remember { mutableStateOf<Map<Int, List<Movie>>>(emptyMap()) }
    var movieFranchises by remember { mutableStateOf<Map<String, List<Movie>>>(emptyMap()) }
    var seriesFranchises by remember { mutableStateOf<Map<String, List<Movie>>>(emptyMap()) }
    var animeFranchises by remember { mutableStateOf<Map<String, List<Movie>>>(emptyMap()) }
    var recommendations by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var genreRows by remember { mutableStateOf<Map<String, List<Movie>>>(emptyMap()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var featuredIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(apiKey, activeProfileId, watchlist, reloadToken) {
        if (apiKey.isBlank()) {
            trendingMovies = emptyList(); trendingTv = emptyList()
            popularMovies = emptyList(); popularTv = emptyList()
            newMovies = emptyList(); newSeries = emptyList()
            trendingAnime = emptyList(); popularAnime = emptyList(); airingAnime = emptyList(); animeMovies = emptyList()
            animeYears = emptyMap(); movieFranchises = emptyMap(); seriesFranchises = emptyMap(); animeFranchises = emptyMap()
            recommendations = emptyList(); genreRows = emptyMap()
            loading = false; error = null
            return@LaunchedEffect
        }
        loading = true
        error = null
        val trendingMoviesTask = async { runCatching { TmdbApi.service.getTrendingMovies(apiKey).results }.getOrDefault(emptyList()) }
        val trendingTvTask = async { runCatching { TmdbApi.service.getTrendingTv(apiKey).results.map { it.copy(media_type = "tv") } }.getOrDefault(emptyList()) }
        val popularMoviesTask = async { runCatching { TmdbApi.service.getPopularMovies(apiKey).results }.getOrDefault(emptyList()) }
        val popularTvTask = async { runCatching { TmdbApi.service.getPopularTv(apiKey).results.map { it.copy(media_type = "tv") } }.getOrDefault(emptyList()) }
        trendingMovies = trendingMoviesTask.await()
        trendingTv = trendingTvTask.await()
        popularMovies = popularMoviesTask.await()
        popularTv = popularTvTask.await()

        val currentYear = java.time.LocalDate.now().year
        val movieReleaseTask = async { runCatching { TmdbApi.service.getMovieReleases(apiKey, "$currentYear-01-01", "$currentYear-12-31").results }.getOrDefault(emptyList()) }
        val seriesReleaseTask = async { runCatching { TmdbApi.service.getTvReleases(apiKey, "$currentYear-01-01", "$currentYear-12-31").results.map { it.copy(media_type = "tv") } }.getOrDefault(emptyList()) }
        val trendingAnimeTask = async { runCatching { AniListApi.browseAnime("TRENDING_DESC", format = "TV").take(20) }.getOrDefault(emptyList()) }
        val popularAnimeTask = async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", format = "TV").take(20) }.getOrDefault(emptyList()) }
        val airingAnimeTask = async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", status = "RELEASING", format = "TV").take(20) }.getOrDefault(emptyList()) }
        val animeMoviesTask = async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", year = currentYear, format = "MOVIE").take(20) }.getOrDefault(emptyList()) }
        val yearTasks = (2024..currentYear).reversed().associateWith { year ->
            async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", year = year, format = "TV").take(20) }.getOrDefault(emptyList()) }
        }
        val franchiseNames = listOf("Marvel", "DC", "Star Wars", "Harry Potter", "MonsterVerse")
        val tmdbFranchiseTasks = franchiseNames.associateWith { name ->
            async { runCatching { TmdbApi.service.searchMovies(apiKey, name).results.filter { it.media_type == "movie" || it.media_type == "tv" } }.getOrDefault(emptyList()) }
        }
        val animeFranchiseNames = listOf("Dragon Ball", "Naruto", "One Piece", "Demon Slayer")
        val animeFranchiseTasks = animeFranchiseNames.associateWith { name ->
            async { runCatching { AniListApi.searchAnime(name).take(20) }.getOrDefault(emptyList()) }
        }
        newMovies = movieReleaseTask.await()
        newSeries = seriesReleaseTask.await()
        trendingAnime = trendingAnimeTask.await()
        popularAnime = popularAnimeTask.await()
        airingAnime = airingAnimeTask.await()
        animeMovies = animeMoviesTask.await()
        animeYears = yearTasks.mapValues { it.value.await() }
        val franchiseResults = tmdbFranchiseTasks.mapValues { it.value.await() }
        movieFranchises = franchiseResults.mapValues { (_, list) -> list.filter { it.contentType == "movie" }.distinctBy { it.id }.take(20) }
        seriesFranchises = franchiseResults.mapValues { (_, list) -> list.filter { it.contentType == "tv" }.distinctBy { it.id }.take(20) }
        animeFranchises = animeFranchiseTasks.mapValues { it.value.await().distinctBy { movie -> movie.id }.take(20) }

        val savedTmdbItems = watchlist.filter { it.contentType == "movie" || it.contentType == "tv" }.take(3)
        val recommendationTasks = savedTmdbItems.map { saved ->
            async {
                runCatching {
                    if (saved.contentType == "tv") TmdbApi.service.getTvRecommendations(saved.id, apiKey).results.map { it.copy(media_type = "tv") }
                    else TmdbApi.service.getMovieRecommendations(saved.id, apiKey).results
                }.getOrDefault(emptyList())
            }
        }
        recommendations = recommendationTasks.flatMap { it.await() }
            .distinctBy { "${it.contentType}-${it.id}" }
            .sortedByDescending { it.vote_average ?: 0.0 }.take(20)

        val genreTasks = homeGenres.map { genre ->
            async {
                val results = runCatching {
                    if (genre.isTv) TmdbApi.service.discoverTv(apiKey, genre.id).results.map { it.copy(media_type = "tv") }
                    else TmdbApi.service.discoverMovies(apiKey, genre.id).results
                }.getOrDefault(emptyList())
                genre.title to results
            }
        }
        genreRows = genreTasks.map { it.await() }.toMap()
        if (trendingMovies.isEmpty() && trendingTv.isEmpty() && popularMovies.isEmpty() && popularTv.isEmpty()) {
            error = "Content load nahi ho paya. Internet ya TMDB API key check karke Retry karein."
        }
        loading = false
        featuredIndex = 0
    }

    val featuredItems = (trendingMovies.take(5) + trendingTv.take(5)).distinctBy { "${it.contentType}-${it.id}" }
    val safeFeaturedIndex = if (featuredItems.isEmpty()) 0 else featuredIndex.coerceIn(0, featuredItems.lastIndex)

    Column(Modifier.fillMaxSize().background(ScreenBlack)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("SM", color = AccentRed, fontSize = 27.sp, fontWeight = FontWeight.Black)
            Text("FLIX", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("DISCOVER", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 30.dp)) {
            if (apiKey.isBlank()) item { TmdbSetupPrompt(onOpenTmdbSettings) }
            else {
                if (loading && featuredItems.isEmpty()) item {
                    Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AccentRed) }
                }
                if (error != null) item {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(error.orEmpty(), color = Color.White, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { reloadToken++ }, colors = ButtonDefaults.buttonColors(containerColor = AccentRed)) { Text("Retry") }
                        TextButton(onClick = onOpenTmdbSettings) { Text("TMDB Settings", color = MutedText) }
                    }
                }
                if (featuredItems.isNotEmpty()) item {
                    FeaturedCarousel(
                        movie = featuredItems[safeFeaturedIndex], index = safeFeaturedIndex, total = featuredItems.size,
                        onPrevious = { featuredIndex = if (safeFeaturedIndex == 0) featuredItems.lastIndex else safeFeaturedIndex - 1 },
                        onNext = { featuredIndex = if (safeFeaturedIndex == featuredItems.lastIndex) 0 else safeFeaturedIndex + 1 },
                        onClick = { onOpenContent(featuredItems[safeFeaturedIndex].id, featuredItems[safeFeaturedIndex].contentType) }
                    )
                }
                if (recommendations.isNotEmpty()) item { MovieSection("Recommended For You", "Based on your saved titles", recommendations, onOpenContent) }
                if (trendingMovies.isNotEmpty()) item { MovieSection("Trending Movies", "Popular with viewers this week", trendingMovies, onOpenContent) }
                if (trendingTv.isNotEmpty()) item { MovieSection("Trending TV Shows", "Series people are watching", trendingTv, onOpenContent) }
                if (popularMovies.isNotEmpty()) item { MovieSection("Popular Movies", "More movies to discover", popularMovies, onOpenContent) }
                if (popularTv.isNotEmpty()) item { MovieSection("Popular Series", "Popular television shows", popularTv, onOpenContent) }
                if (newMovies.isNotEmpty()) item { MovieSection("New Releases • $currentYear Movies", "Movies released or scheduled in $currentYear", newMovies, onOpenContent) }
                if (newSeries.isNotEmpty()) item { MovieSection("New Releases • $currentYear Series", "Series first airing in $currentYear", newSeries, onOpenContent) }
                if (trendingAnime.isNotEmpty()) item { MovieSection("Trending Anime", "Anime trending across AniList", trendingAnime, onOpenContent) }
                if (popularAnime.isNotEmpty()) item { MovieSection("Popular Anime", "Popular anime series", popularAnime, onOpenContent) }
                if (airingAnime.isNotEmpty()) item { MovieSection("Currently Airing Anime", "Anime with releasing status", airingAnime, onOpenContent) }
                if (animeMovies.isNotEmpty()) item { MovieSection("New & Popular Anime Movies • $currentYear", "Popular anime films from $currentYear", animeMovies, onOpenContent) }
                animeYears.forEach { (year, titles) ->
                    if (titles.isNotEmpty()) item { MovieSection("Anime Series • $year", "TV anime that started in $year", titles, onOpenContent) }
                }
                if (movieFranchises.values.any { it.isNotEmpty() }) item { CollectionHeading("MOVIE UNIVERSES") }
                movieFranchises.forEach { (name, titles) ->
                    if (titles.isNotEmpty()) item { MovieSection("$name • Movies", "Explore the $name movie collection", titles, onOpenContent) }
                }
                if (seriesFranchises.values.any { it.isNotEmpty() }) item { CollectionHeading("SERIES UNIVERSES") }
                seriesFranchises.forEach { (name, titles) ->
                    if (titles.isNotEmpty()) item { MovieSection("$name • Series", "Explore $name television titles", titles, onOpenContent) }
                }
                if (animeFranchises.values.any { it.isNotEmpty() }) item { CollectionHeading("ANIME UNIVERSES") }
                animeFranchises.forEach { (name, titles) ->
                    if (titles.isNotEmpty()) item { MovieSection("$name • Anime", "Explore the $name anime collection", titles, onOpenContent) }
                }
                homeGenres.forEach { genre ->
                    val items = genreRows[genre.title].orEmpty()
                    if (items.isNotEmpty()) item { MovieSection(genre.title, "Explore ${genre.title.lowercase()}", items, onOpenContent) }
                }
                if (!loading && error == null && featuredItems.isEmpty() && popularMovies.isEmpty() && popularTv.isEmpty()) item {
                    Text("Abhi content nahi mil raha. Retry karke dekhein.", color = MutedText, modifier = Modifier.padding(24.dp))
                }
            }
        }
    }
}

@Composable
private fun CollectionHeading(title: String) {
    Text(title, color = AccentRed, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(start = 20.dp, top = 28.dp, bottom = 2.dp))
}

@Composable
private fun TmdbSetupPrompt(onOpenSettings: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Your movie world starts here", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        Text("Trending movies, TV shows, recommendations aur genre discovery load karne ke liye apni TMDB API key connect karein.",
            color = MutedText, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onOpenSettings, colors = ButtonDefaults.buttonColors(containerColor = AccentRed), shape = RoundedCornerShape(8.dp)) {
            Text("Connect TMDB")
        }
    }
}

@Composable
private fun FeaturedCarousel(movie: Movie, index: Int, total: Int, onPrevious: () -> Unit, onNext: () -> Unit, onClick: () -> Unit) {
    val image = tmdbImage(movie.backdrop_path, "w780") ?: tmdbImage(movie.poster_path, "w500")
    Box(Modifier.fillMaxWidth().height(455.dp).clickable(onClick = onClick)) {
        if (image != null) AsyncImage(model = image, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Box(Modifier.fillMaxSize().background(SurfaceBlack))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.04f), Color.Black.copy(alpha = 0.45f), ScreenBlack))))
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp)) {
            Surface(color = AccentRed, shape = RoundedCornerShape(4.dp)) {
                Text("FEATURED • ${if (movie.contentType == "tv") "SERIES" else "MOVIE"}", color = Color.White, fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(movie.displayTitle, color = Color.White, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC857), modifier = Modifier.size(16.dp))
                Text("  ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}  •  ${movie.displayDate?.take(4) ?: "Year unavailable"}",
                    color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }
            if (!movie.overview.isNullOrBlank()) {
                Spacer(Modifier.height(9.dp))
                Text(movie.overview, color = Color.White.copy(alpha = 0.84f), fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous featured title", tint = Color.White) }
                Text("${index + 1} / $total", color = MutedText, fontSize = 11.sp)
                IconButton(onClick = onNext, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.ChevronRight, contentDescription = "Next featured title", tint = Color.White) }
                Spacer(Modifier.weight(1f))
                Text("VIEW DETAILS  ›", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MovieSection(title: String, subtitle: String, movies: List<Movie>, onOpenContent: (Int, String) -> Unit) {
    Column(Modifier.padding(top = 23.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MutedText, fontSize = 11.sp)
        }
        LazyRow(
            state = rememberLazyListState(),
            modifier = Modifier.fillMaxWidth().padding(top = 13.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = movies,
                key = { movie -> "${movie.contentType}-${movie.id}" }
            ) { movie ->
                Column(Modifier.width(126.dp).clickable { onOpenContent(movie.id, movie.contentType) }) {
                    val poster = movie.imageUrl ?: tmdbImage(movie.poster_path)
                    if (poster != null) AsyncImage(model = poster, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(178.dp).clip(RoundedCornerShape(9.dp)).background(SurfaceBlack))
                    else Box(Modifier.fillMaxWidth().height(178.dp).clip(RoundedCornerShape(9.dp)).background(SurfaceBlack), contentAlignment = Alignment.Center) {
                        Text("No poster", color = MutedText, fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(movie.displayTitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${if (movie.contentType == "tv") "Series" else "Movie"}  •  ★ ${movie.vote_average?.let { String.format("%.1f", it) } ?: "N/A"}",
                        color = MutedText, fontSize = 10.sp)
                }
            }
        }
    }
}
