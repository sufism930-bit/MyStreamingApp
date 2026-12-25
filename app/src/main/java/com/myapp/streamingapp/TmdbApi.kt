package com.myapp.streamingapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class MovieResponse(val results: List<Movie>)
data class Movie(
    val id: Int,
    val title: String,
    val poster_path: String?,
    val overview: String?
)

interface TmdbApiService {
    @GET("trending/movie/day")
    suspend fun getTrendingMovies(@Query("api_key") apiKey: String): MovieResponse

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("api_key") apiKey: String): MovieResponse
}

object TmdbApi {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.themoviedb.org/3/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val service: TmdbApiService = retrofit.create(TmdbApiService::class.java)
}
