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
    val media_type: String? = null
) {
    val displayTitle: String get() = title ?: name ?: "Untitled"
    val displayDate: String? get() = release_date ?: first_air_date
    val contentType: String get() = if (media_type == "tv") "tv" else "movie"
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
    val status: String? = null
) {
    val displayTitle: String get() = title ?: name ?: "Title unavailable"
    val displayDate: String? get() = release_date ?: first_air_date
    val displayRuntime: Int? get() = runtime ?: episode_run_time.firstOrNull()

    fun asMovie(mediaType: String = "movie") = Movie(
        id = id, title = title, name = name, poster_path = poster_path,
        backdrop_path = backdrop_path, overview = overview, vote_average = vote_average,
        release_date = release_date, first_air_date = first_air_date, media_type = mediaType
    )
}

interface TmdbApiService {
    @GET("trending/movie/week")
    suspend fun getTrendingMovies(@Query("api_key") apiKey: String): MovieResponse

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("api_key") apiKey: String): MovieResponse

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

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}
