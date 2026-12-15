package com.sandeb.androidmastery.domain.repository

import com.sandeb.androidmastery.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {
    suspend fun fetchRemote(): List<Article>
    fun observeLocal(): Flow<List<Article>>
    fun getStatic(): List<Article>
}
