package com.myapp.streamingapp

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val ScreenBlack = Color(0xFF090A0F)
private val SurfaceBlack = Color(0xFF151720)
private val AccentRed = Color(0xFFE50914)
private val MutedText = Color(0xFF9A9DA8)

private data class MovieCardData(
    val title: String,
    val subtitle: String,
    val image: String
)

private val trendingMovies = listOf(
    MovieCardData("Dune: Part Two", "Sci-fi • 2024", "https://image.tmdb.org/t/p/w500/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg"),
    MovieCardData("The Batman", "Action • 2022", "https://image.tmdb.org/t/p/w500/74xTEgt7R36Fpooo50r9T25onhq.jpg"),
    MovieCardData("Oppenheimer", "Drama • 2023", "https://image.tmdb.org/t/p/w500/ptpr0kGAckfQkJeJIt8st5dglvd.jpg"),
    MovieCardData("Interstellar", "Sci-fi • 2014", "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6M sensations.jpg".replace(" sensations", ""))
)

private val topPicks = listOf(
    MovieCardData("Spider-Man: Across the Spider-Verse", "Animation • 2023", "https://image.tmdb.org/t/p/w500/8Vt6mWEReuy4Of61Lnj5Xj704m8.jpg"),
    MovieCardData("John Wick: Chapter 4", "Action • 2023", "https://image.tmdb.org/t/p/w500/vZloFAK7NmvMGKE7VkF5UHaz0I.jpg"),
    MovieCardData("The Creator", "Sci-fi • 2023", "https://image.tmdb.org/t/p/w500/vBZ0qva 自.jpg".replace(" 自", ""))
)

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SM", color = AccentRed, fontSize = 27.sp, fontWeight = FontWeight.Black)
            Text("FLIX", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(26.dp))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item { FeaturedHero() }
                item { MovieSection("Trending Now", "Popular this week", trendingMovies) }
                item { MovieSection("Top Picks for You", "Handpicked movies", topPicks) }
                item { ContinueWatchingSection() }
            }
        }
    }
}

@Composable
private fun FeaturedHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(440.dp)
    ) {
        AsyncImage(
            model = "https://image.tmdb.org/t/p/original/8b8R8l88Qje9dn9OE8PY05Nxl1X.jpg",
            contentDescription = "Featured movie artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.35f), ScreenBlack),
                        startY = 0f
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            Surface(color = AccentRed, shape = RoundedCornerShape(4.dp)) {
                Text("SMFLIX ORIGINAL", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text("THE DARK KNIGHT", color = Color.White, fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC857), modifier = Modifier.size(16.dp))
                Text("  9.0  •  Action  •  2008  •  2h 32m", color = Color.White.copy(alpha = 0.88f), fontSize = 12.sp)
            }
            Spacer(Modifier.height(9.dp))
            Text(
                "When the city needs a hero, one rises to face its greatest challenge.",
                color = Color.White.copy(alpha = 0.84f),
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroAction(Icons.Default.PlayArrow, "Play", true)
                HeroAction(Icons.Default.Info, "Details", false)
            }
        }
    }
}

@Composable
private fun HeroAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, primary: Boolean) {
    Surface(
        color = if (primary) Color.White else Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(7.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (primary) Color.Black else Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(label, color = if (primary) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun MovieSection(title: String, subtitle: String, movies: List<MovieCardData>) {
    Column(modifier = Modifier.padding(top = 22.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MutedText, fontSize = 11.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("SEE ALL", color = AccentRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Row(
            modifier = Modifier
                .padding(top = 13.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            movies.forEach { movie ->
                Column(modifier = Modifier.width(126.dp)) {
                    AsyncImage(
                        model = movie.image,
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(SurfaceBlack)
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(movie.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(movie.subtitle, color = MutedText, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingSection() {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text("Continue Watching", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg",
                contentDescription = "Continue watching movie",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(width = 118.dp, height = 76.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Continue your movie", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Resume where you left off", color = MutedText, fontSize = 11.sp)
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(5.dp)).background(Color.DarkGray)) {
                    Box(Modifier.fillMaxWidth(0.42f).fillMaxHeight().background(AccentRed))
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Add, contentDescription = "Add to list", tint = Color.White)
        }
    }
}
