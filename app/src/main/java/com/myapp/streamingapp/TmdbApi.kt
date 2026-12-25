package com.myapp.streamingapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class MovieResponse(val results: List<Movie> = emptyList())

data class Movie(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val overview: String? = null,
    val vote_average: Double? = null,
    val release_date: String? = null,
    val first_air_date: String? = null,
    val media_type: String? = null,
    val imageUrl: String? = null
) {
    val displayTitle: String get() = title ?: name ?: "Untitled"
    val displayDate: String? get() = release_date ?: first_air_date
    val contentType: String get() = media_type ?: "movie"
}

data class MovieGenre(val id: Int, val name: String)

data class MovieDetails(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val overview: String? = null,
    val vote_average: Double? = null,
    val release_date: String? = null,
    val first_air_date: String? = null,
    val runtime: Int? = null,
    val episode_run_time: List<Int> = emptyList(),
    val genres: List<MovieGenre> = emptyList(),
    val tagline: String? = null,
    val original_language: String? = null,
    val status: String? = null,
    val posterUrl: String? = null,
    val backdropUrl: String? = null
) {
    val displayTitle: String get() = title ?: name ?: "Title unavailable"
    val displayDate: String? get() = release_date ?: first_air_date
    val displayRuntime: Int? get() = runtime ?: episode_run_time.firstOrNull()

    fun asMovie(mediaType: String = "movie") = Movie(
        id = id, title = title, name = name, poster_path = poster_path,
        backdrop_path = backdrop_path, overview = overview, vote_average = vote_average,
        release_date = release_date, first_air_date = first_air_date, media_type = mediaType,
        imageUrl = posterUrl
    )
}

interface TmdbApiService {
    @GET("trending/movie/week")
    suspend fun getTrendingMovies(@Query("api_key") apiKey: String): MovieResponse

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("api_key") apiKey: String): MovieResponse

    @GET("trending/tv/week")
    suspend fun getTrendingTv(@Query("api_key") apiKey: String): MovieResponse

    @GET("tv/popular")
    suspend fun getPopularTv(@Query("api_key") apiKey: String): MovieResponse

    @GET("discover/movie")
    suspend fun getMovieReleases(
        @Query("api_key") apiKey: String,
        @Query("primary_release_date.gte") from: String,
        @Query("primary_release_date.lte") to: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("include_adult") includeAdult: Boolean = false
    ): MovieResponse

    @GET("discover/tv")
    suspend fun getTvReleases(
        @Query("api_key") apiKey: String,
        @Query("first_air_date.gte") from: String,
        @Query("first_air_date.lte") to: String,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): MovieResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("include_adult") includeAdult: Boolean = false
    ): MovieResponse

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): MovieResponse

    @GET("search/multi")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("page") page: Int = 1
    ): MovieResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(@Path("movie_id") movieId: Int, @Query("api_key") apiKey: String): MovieDetails

    @GET("tv/{series_id}")
    suspend fun getTvDetails(@Path("series_id") seriesId: Int, @Query("api_key") apiKey: String): MovieDetails

    @GET("movie/{movie_id}/recommendations")
    suspend fun getMovieRecommendations(@Path("movie_id") movieId: Int, @Query("api_key") apiKey: String): MovieResponse

    @GET("tv/{series_id}/recommendations")
    suspend fun getTvRecommendations(@Path("series_id") seriesId: Int, @Query("api_key") apiKey: String): MovieResponse
}

data class AniListRequest(val query: String, val variables: Map<String, Any>)
data class AniListResponse(val data: AniListData? = null)
data class AniListData(val Page: AniListPage? = null, val Media: AniListMedia? = null)
data class AniListPage(val media: List<AniListMedia> = emptyList())
data class AniListTitle(val romaji: String? = null, val english: String? = null, val native: String? = null)
data class AniListCover(val large: String? = null, val extraLarge: String? = null)
data class AniListDate(val year: Int? = null)
data class AniListMedia(
    val id: Int,
    val title: AniListTitle? = null,
    val coverImage: AniListCover? = null,
    val bannerImage: String? = null,
    val description: String? = null,
    val averageScore: Int? = null,
    val startDate: AniListDate? = null,
    val episodes: Int? = null,
    val genres: List<String> = emptyList(),
    val format: String? = null,
    val status: String? = null
) {
    val displayTitle: String get() = title?.english?.takeIf { it.isNotBlank() }
        ?: title?.romaji?.takeIf { it.isNotBlank() } ?: title?.native ?: "Untitled anime"
    fun asMovie() = Movie(
        id = id, title = displayTitle, overview = description?.replace(Regex("<[^>]*>"), "")?.replace("<br>", " "),
        vote_average = averageScore?.div(10.0), release_date = startDate?.year?.toString(),
        media_type = "anilist", imageUrl = coverImage?.extraLarge ?: coverImage?.large
    )
    fun asDetails() = MovieDetails(
        id = id, title = displayTitle,
        overview = description?.replace(Regex("<[^>]*>"), "")?.replace("<br>", " "),
        vote_average = averageScore?.div(10.0), release_date = startDate?.year?.toString(),
        episode_run_time = emptyList(), genres = genres.mapIndexed { index, name -> MovieGenre(index, name) },
        status = status, posterUrl = coverImage?.extraLarge ?: coverImage?.large, backdropUrl = bannerImage
    )
}

interface AniListApiService {
    @retrofit2.http.POST(".")
    suspend fun graphql(@retrofit2.http.Body body: AniListRequest): AniListResponse
}

object AniListApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://graphql.anilist.co/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: AniListApiService = retrofit.create(AniListApiService::class.java)

    suspend fun searchAnime(term: String): List<Movie> {
        val query = "query (\$search: String) { Page(page: 1, perPage: 20) { media(search: \$search, type: ANIME, sort: [SEARCH_MATCH]) { id title { romaji english native } coverImage { large extraLarge } startDate { year } averageScore description format } } }"
        val response = service.graphql(AniListRequest(query, mapOf("search" to term)))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun browseAnime(
        sort: String,
        year: Int? = null,
        status: String? = null,
        format: String? = null
    ): List<Movie> {
        val dollar = '$'
        val query = """
            query (${dollar}year: Int, ${dollar}status: MediaStatus, ${dollar}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: ${dollar}year,
                  status: ${dollar}status,
                  format: ${dollar}format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}year: Int, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}status: MediaStatus, ${'${'}' {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
}format: MediaFormat) {
              Page(page: 1, perPage: 20) {
                media(
                  type: ANIME,
                  seasonYear: $year,
                  status: $status,
                  format: $format,
                  sort: [${sort}]
                ) {
                  id title { romaji english native }
                  coverImage { large extraLarge } bannerImage description
                  averageScore startDate { year } format status
                }
              }
            }
        """.trimIndent()
        val variables = mutableMapOf<String, Any>()
        if (year != null) variables["year"] = year
        if (status != null) variables["status"] = status
        if (format != null) variables["format"] = format
        val response = service.graphql(AniListRequest(query, variables))
        return response.data?.Page?.media.orEmpty().map { it.asMovie() }
    }

    suspend fun getAnimeDetails(id: Int): MovieDetails {
        val query = "query (\$id: Int) { Media(id: \$id, type: ANIME) { id title { romaji english native } coverImage { large extraLarge } bannerImage description averageScore startDate { year } genres status format } }"
        val response = service.graphql(AniListRequest(query, mapOf("id" to id)))
        return response.data?.Media?.asDetails() ?: throw IllegalStateException("Anime details not found")
    }
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}


data class TvMazeImage(val medium: String? = null, val original: String? = null)
data class TvMazeRating(val average: Double? = null)
data class TvMazeShow(
    val id: Int,
    val name: String? = null,
    val image: TvMazeImage? = null,
    val summary: String? = null,
    val premiered: String? = null,
    val rating: TvMazeRating? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val officialSite: String? = null
) {
    private fun cleanSummary() = summary?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()
    fun asMovie() = Movie(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        media_type = "tvmaze", imageUrl = image?.original ?: image?.medium
    )
    fun asDetails() = MovieDetails(
        id = id, name = name ?: "Untitled series", overview = cleanSummary(),
        vote_average = rating?.average, first_air_date = premiered,
        genres = genres.mapIndexed { index, genre -> MovieGenre(index, genre) },
        status = status, posterUrl = image?.original ?: image?.medium
    )
}

data class TvMazeSearchResult(val score: Double = 0.0, val show: TvMazeShow)

interface TvMazeApiService {
    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<TvMazeSearchResult>

    @GET("shows/{show_id}")
    suspend fun getShow(@Path("show_id") showId: Int): TvMazeShow
}

object TvMazeApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TvMazeApiService = retrofit.create(TvMazeApiService::class.java)

    suspend fun search(query: String): List<Movie> =
        service.searchShows(query).map { it.show.asMovie() }

    suspend fun details(id: Int): MovieDetails = service.getShow(id).asDetails()
}
