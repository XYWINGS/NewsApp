package com.example.newsapp.data.remote.service

import com.example.newsapp.BuildConfig
import retrofit2.http.Query
import com.example.newsapp.data.remote.dto.NewsResponseDto
import retrofit2.http.GET

interface NewsApiService {

    @GET("v2/everything?sortBy=publishedAt&apiKey=${BuildConfig.NEWS_API_KEY}")
    suspend fun loadArticles(
        @Query("q") topic: String,
//        @Query("language") language: String
    ): NewsResponseDto
}
