package com.sandeb.androidmastery.data.remote

import retrofit2.http.GET

data class ArticleDto(val id: Int, val title: String, val body: String)

interface ArticleApi {
    @GET("posts")
    suspend fun getArticles(): List<ArticleDto>
}
