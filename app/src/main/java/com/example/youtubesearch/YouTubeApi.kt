package com.example.youtubesearch

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApi {
    // Retrofit runs suspend functions off the main thread.
    // A null parameter is left out of the URL.
    @GET("youtube/v3/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("key") apiKey: String,
        @Query("order") order: String,
        @Query("videoDuration") duration: String,
        @Query("publishedAfter") publishedAfter: String?,
        @Query("part") part: String = "snippet",
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 25
    ): SearchResponse

    companion object {
        val instance: YouTubeApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://www.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(YouTubeApi::class.java)
        }
    }
}
