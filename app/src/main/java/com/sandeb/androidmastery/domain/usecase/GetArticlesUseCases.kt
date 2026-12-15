package com.sandeb.androidmastery.domain.usecase

import com.sandeb.androidmastery.domain.model.Article
import com.sandeb.androidmastery.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRemoteArticles @Inject constructor(private val repository: ArticleRepository) {
    suspend operator fun invoke(): List<Article> = repository.fetchRemote()
}
class ObserveLocalArticles @Inject constructor(private val repository: ArticleRepository) {
    operator fun invoke(): Flow<List<Article>> = repository.observeLocal()
}
class GetStaticArticles @Inject constructor(private val repository: ArticleRepository) {
    operator fun invoke(): List<Article> = repository.getStatic()
}
