package com.myapp.streamingapp

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlinx.coroutines.delay

private val ScreenBlack = Color(0xFF070709)
private val SurfaceBlack = Color(0xFF141418)
private val AccentRed = Color(0xFFF4F4F5)
private val MutedText = Color(0xFFA1A1AA)
private val MovieAccent = Color(0xFFD97706)
private val SeriesAccent = Color(0xFF0EA5E9)
private val AnimeAccent = Color(0xFFF472B6)
private val YearAccent = Color(0xFF818CF8)

private fun sectionAccent(title: String): Color = when {
    title.contains("anime", ignoreCase = true) -> AnimeAccent
    title.contains("year", ignoreCase = true) -> YearAccent
    title.contains("series", ignoreCase = true) || title.contains("TV", ignoreCase = true) -> SeriesAccent
    title.contains("movie", ignoreCase = true) -> MovieAccent
    else -> SmflixThemeState.accent
}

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
    val activeAccent = SmflixThemeState.accent
    val context = LocalContext.current
    val animationMode by SmflixUiPreferences.animationMode(context).collectAsState(initial = "On")
    val logoVariant by SmflixUiPreferences.logoVariant(context).collectAsState(initial = "violet")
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
    var selectedFolder by remember { mutableStateOf<Pair<String, List<Movie>>?>(null) }
    var animeFormats by remember { mutableStateOf<Map<String, List<Movie>>>(emptyMap()) }
    var animeGenres by remember { mutableStateOf<Map<String, List<Movie>>>(emptyMap()) }
    var genreRows by remember { mutableStateOf<Map<String, List<Movie>>>(emptyMap()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var featuredIndex by remember { mutableIntStateOf(0) }
    val currentYear = java.time.LocalDate.now().year

    LaunchedEffect(apiKey, activeProfileId, watchlist, reloadToken) {
        if (apiKey.isBlank()) {
            trendingMovies = emptyList(); trendingTv = emptyList()
            popularMovies = emptyList(); popularTv = emptyList()
            newMovies = emptyList(); newSeries = emptyList()
            trendingAnime = emptyList(); popularAnime = emptyList(); airingAnime = emptyList(); animeMovies = emptyList()
            animeYears = emptyMap(); animeFormats = emptyMap(); animeGenres = emptyMap(); movieFranchises = emptyMap(); seriesFranchises = emptyMap(); animeFranchises = emptyMap()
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

        val movieReleaseTask = async { runCatching { TmdbApi.service.getMovieReleases(apiKey, "$currentYear-01-01", "$currentYear-12-31").results }.getOrDefault(emptyList()) }
        val seriesReleaseTask = async { runCatching { TmdbApi.service.getTvReleases(apiKey, "$currentYear-01-01", "$currentYear-12-31").results.map { it.copy(media_type = "tv") } }.getOrDefault(emptyList()) }
        val trendingAnimeTask = async { runCatching { AniListApi.browseAnime("TRENDING_DESC", format = "TV").take(20) }.getOrDefault(emptyList()) }
        val popularAnimeTask = async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", format = "TV").take(20) }.getOrDefault(emptyList()) }
        val airingAnimeTask = async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", status = "RELEASING", format = "TV").take(20) }.getOrDefault(emptyList()) }
        val animeMoviesTask = async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", year = currentYear, format = "MOVIE").take(20) }.getOrDefault(emptyList()) }
        val yearTasks = (2024..currentYear).reversed().associateWith { year ->
            async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", year = year, format = "TV").take(30) }.getOrDefault(emptyList()) }
        }
        val animeFormatNames = listOf("TV", "TV_SHORT", "MOVIE", "OVA", "ONA", "SPECIAL", "MUSIC")
        val animeFormatTasks = animeFormatNames.associateWith { format ->
            async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", format = format).take(30) }.getOrDefault(emptyList()) }
        }
        val animeGenreNames = listOf("Action", "Adventure", "Comedy", "Drama", "Fantasy", "Horror", "Mystery", "Psychological", "Romance", "Sci-Fi", "Slice of Life", "Sports", "Supernatural", "Thriller", "Mecha", "Music", "Historical", "School", "Mahou Shoujo", "Isekai")
        val animeGenreTasks = animeGenreNames.associateWith { genre ->
            async { runCatching { AniListApi.browseAnime("POPULARITY_DESC", genre = genre).take(30) }.getOrDefault(emptyList()) }
        }
        val franchiseNames = listOf(
            "Marvel", "DC", "Star Wars", "Harry Potter", "MonsterVerse", "Fast & Furious", "Jurassic Park",
            "Transformers", "Avatar", "Alien", "Predator", "Terminator", "Mission: Impossible", "James Bond",
            "Rocky", "Creed", "The Lord of the Rings", "The Hobbit", "Dune", "The Hunger Games", "Twilight",
            "The Maze Runner", "The Matrix", "John Wick", "Pirates of the Caribbean", "The Mummy", "Resident Evil",
            "Planet of the Apes", "Mad Max", "Toy Story", "Shrek", "Kung Fu Panda", "How to Train Your Dragon",
            "Despicable Me", "Ice Age", "Hotel Transylvania", "The Conjuring", "Insidious", "Saw", "Scream",
            "The Walking Dead", "Star Trek", "Game of Thrones", "House of the Dragon", "The Witcher",
            "Breaking Bad", "Yellowstone", "Power Rangers", "The Karate Kid", "The Expendables"
        )
        val tmdbFranchiseTasks = franchiseNames.associateWith { name ->
            async { runCatching { TmdbApi.service.searchMovies(apiKey, name).results.filter { it.media_type == "movie" || it.media_type == "tv" } }.getOrDefault(emptyList()) }
        }
        val animeFranchiseNames = listOf(
            "Dragon Ball", "Naruto", "Boruto", "One Piece", "Bleach", "Pokémon", "Digimon", "Gundam",
            "Fate", "JoJo's Bizarre Adventure", "Attack on Titan", "Demon Slayer", "My Hero Academia",
            "Jujutsu Kaisen", "Sword Art Online", "Neon Genesis Evangelion", "Sailor Moon", "Yu-Gi-Oh!",
            "Detective Conan", "Fullmetal Alchemist", "Hunter x Hunter", "Tokyo Ghoul", "Black Clover",
            "Fairy Tail", "Haikyu!!", "Chainsaw Man", "Spy x Family", "One Punch Man", "Inuyasha",
            "Beyblade", "Doraemon", "Crayon Shin-chan"
        )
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
        animeFormats = animeFormatTasks.mapValues { it.value.await() }
        animeGenres = animeGenreTasks.mapValues { it.value.await() }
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

    val featuredItems = (newMovies.take(4) + newSeries.take(4) + trendingMovies.take(4) + trendingTv.take(4)).distinctBy { "${it.contentType}-${it.id}" }
    val safeFeaturedIndex = if (featuredItems.isEmpty()) 0 else featuredIndex.coerceIn(0, featuredItems.lastIndex)

    LaunchedEffect(featuredItems.size, animationMode) {
        if (featuredItems.size > 1 && animationMode != "Off") {
            while (true) {
                delay(if (animationMode == "Reduced") 10000L else 6500L)
                featuredIndex = (featuredIndex + 1) % featuredItems.size
            }
        }
    }

    SmflixAmbientBackground(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            SmflixLogoMark(logoVariant, iconSize = 32.dp)
            Spacer(Modifier.width(7.dp))
            Text("SMFLIX", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) { Text("CINEMA • SERIES • ANIME", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.width(8.dp)); TextButton(onClick = { SmflixThemeState.reset() }, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp)) { Text("RESET", color = activeAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold) } }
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
                    AnimatedContent(
                        targetState = safeFeaturedIndex,
                        transitionSpec = {
                            if (animationMode == "Off") EnterTransition.None togetherWith ExitTransition.None
                            else if (animationMode == "Reduced") fadeIn(tween(250)) togetherWith fadeOut(tween(250))
                            else (fadeIn(tween(480)) + scaleIn(initialScale = 0.985f, animationSpec = tween(480))) togetherWith fadeOut(tween(360))
                        },
                        label = "SMflix spotlight"
                    ) { currentIndex ->
                        FeaturedCarousel(
                            movie = featuredItems[currentIndex], index = currentIndex, total = featuredItems.size, animationMode = animationMode,
                            onPrevious = { featuredIndex = if (currentIndex == 0) featuredItems.lastIndex else currentIndex - 1 },
                            onNext = { featuredIndex = if (currentIndex == featuredItems.lastIndex) 0 else currentIndex + 1 },
                            onClick = { onOpenContent(featuredItems[currentIndex].id, featuredItems[currentIndex].contentType) }
                        )
                    }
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

                if (animeFormats.values.any { it.isNotEmpty() }) item {
                    FolderSection("ANIME TYPES / FORMATS", animeFormats.toList().filter { it.second.isNotEmpty() }) { selectedFolder = it }
                }
                if (animeGenres.values.any { it.isNotEmpty() }) item {
                    FolderSection("ANIME GENRES & THEMES", animeGenres.toList().filter { it.second.isNotEmpty() }) { selectedFolder = it }
                }
                if (animeYears.values.any { it.isNotEmpty() }) item {
                    FolderSection("ANIME YEAR-WISE COLLECTIONS", animeYears.toList().sortedByDescending { it.first }.map { it.first.toString() to it.second }.filter { it.second.isNotEmpty() }) { selectedFolder = it }
                }
                if (movieFranchises.values.any { it.isNotEmpty() }) item {
                    FolderSection("MOVIE UNIVERSES & FRANCHISES", movieFranchises.toList().filter { it.second.isNotEmpty() }) { selectedFolder = it }
                }
                if (seriesFranchises.values.any { it.isNotEmpty() }) item {
                    FolderSection("SERIES UNIVERSES & FRANCHISES", seriesFranchises.toList().filter { it.second.isNotEmpty() }) { selectedFolder = it }
                }
                if (animeFranchises.values.any { it.isNotEmpty() }) item {
                    FolderSection("ANIME UNIVERSES & FRANCHISES", animeFranchises.toList().filter { it.second.isNotEmpty() }) { selectedFolder = it }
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
        selectedFolder?.let { folder ->
            FolderContentsDialog(folder.first, folder.second, onDismiss = { selectedFolder = null }, onOpenContent = onOpenContent)
        }
    }
    }
}

@Composable
private fun FolderSection(title: String, folders: List<Pair<String, List<Movie>>>, onOpen: (Pair<String, List<Movie>>) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 24.dp)) {
        Text(title, color = sectionAccent(title), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 10.dp))
        folders.forEach { folder ->
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onOpen(folder) },
                color = SurfaceBlack, shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("📁", fontSize = 22.sp)
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(folder.first, color = sectionAccent(title), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(folder.second.size.toString() + " titles available", color = MutedText, fontSize = 10.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Open folder", tint = MutedText)
                }
            }
        }
    }
}

@Composable
private fun FolderContentsDialog(title: String, movies: List<Movie>, onDismiss: () -> Unit, onOpenContent: (Int, String) -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(color = SurfaceBlack, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp)) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📁  " + title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Close", color = AccentRed) }
                }
                Text(movies.size.toString() + " titles", color = MutedText, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(movies, key = { it.contentType + "-" + it.id }) { movie ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF20232D))
                                .clickable { onOpenContent(movie.id, movie.contentType) }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val poster = movie.imageUrl ?: tmdbImage(movie.poster_path, "w185")
                            if (poster != null) AsyncImage(model = poster, contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.size(48.dp, 66.dp).clip(RoundedCornerShape(5.dp)))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(movie.displayTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text((movie.displayDate?.take(4) ?: "Year unknown") + " • " + movie.contentType.uppercase(), color = MutedText, fontSize = 10.sp)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedText)
                        }
                    }
                }
            }
        }
    }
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
private fun FeaturedCarousel(movie: Movie, index: Int, total: Int, animationMode: String, onPrevious: () -> Unit, onNext: () -> Unit, onClick: () -> Unit) {
    val context = LocalContext.current
    val hapticIntensity by SmflixUiPreferences.hapticIntensity(context).collectAsState(initial = "Strong")
    val image = tmdbImage(movie.backdrop_path, "w780") ?: tmdbImage(movie.poster_path, "w500")
    val kenBurns = rememberInfiniteTransition(label = "spotlight-ken-burns")
    val zoom by kenBurns.animateFloat(
        initialValue = 1f, targetValue = if (animationMode == "Off") 1f else 1.12f,
        animationSpec = infiniteRepeatable(tween(if (animationMode == "Reduced") 16000 else 9000), RepeatMode.Reverse),
        label = "spotlight-image-zoom"
    )
    val progress = remember(index) { Animatable(0f) }
    LaunchedEffect(index, total, animationMode) {
        if (animationMode == "Off") progress.snapTo(1f)
        else {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(if (animationMode == "Reduced") 10000 else 6500))
        }
    }
    Box(Modifier.fillMaxWidth().height(450.dp).clickable { SmflixHaptics.perform(context, hapticIntensity, strong = true); onClick() }) {
        if (image != null) AsyncImage(
            model = image, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = zoom; scaleY = zoom }
        ) else Box(Modifier.fillMaxSize().background(SurfaceBlack))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.02f), Color.Black.copy(alpha = 0.42f), ScreenBlack))))
        Box(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)
                .height(2.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.20f))
        ) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(progress.value).background(SmflixThemeState.accent))
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp)) {
            Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                Text("SPOTLIGHT • ${if (movie.contentType == "tv") "SERIES" else "MOVIE"}", color = Color(0xFF09090B), fontSize = 10.sp,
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
                Button(onClick = { SmflixHaptics.perform(context, hapticIntensity); onClick() }, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = SmflixThemeState.accent, contentColor = Color(0xFF09090B)), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 7.dp)) { Text("Explore  ›", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun MovieSection(title: String, subtitle: String, movies: List<Movie>, onOpenContent: (Int, String) -> Unit) {
    var focusedMovieId by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.padding(top = 23.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(title, color = sectionAccent(title), fontSize = 19.sp, fontWeight = FontWeight.Bold)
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
                val context = LocalContext.current
                val hapticIntensity by SmflixUiPreferences.hapticIntensity(context).collectAsState(initial = "Strong")
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val glow by animateDpAsState(if (pressed) 14.dp else 0.dp, label = "poster glow")
                val blurRadius by animateDpAsState(if (focusedMovieId != null && focusedMovieId != movie.id) 1.dp else 0.dp, label = "poster focus blur")
                LaunchedEffect(pressed) {
                    if (pressed) focusedMovieId = movie.id
                    else if (focusedMovieId == movie.id) focusedMovieId = null
                }
                Column(
                    Modifier.width(126.dp)
                        .blur(blurRadius)
                        .shadow(glow, RoundedCornerShape(12.dp))
                        .clickable(interactionSource = interaction, indication = null) {
                            SmflixHaptics.perform(context, hapticIntensity, strong = true)
                            onOpenContent(movie.id, movie.contentType)
                        }
                ) {
                    val poster = movie.imageUrl ?: tmdbImage(movie.poster_path)
                    if (poster != null) AsyncImage(model = poster, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(178.dp).clip(RoundedCornerShape(12.dp)).border(if (pressed) 1.8.dp else 1.dp, if (pressed) SmflixThemeState.accent.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp)).background(SurfaceBlack))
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
