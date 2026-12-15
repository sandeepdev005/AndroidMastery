package com.sandeb.androidmastery.data.repository

import com.sandeb.androidmastery.data.local.ArticleDao
import com.sandeb.androidmastery.data.local.ArticleEntity
import com.sandeb.androidmastery.data.remote.ArticleApi
import com.sandeb.androidmastery.data.staticdata.StaticArticles
import com.sandeb.androidmastery.domain.model.Article
import com.sandeb.androidmastery.domain.repository.ArticleRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ArticleRepositoryImpl @Inject constructor(
    private val api: ArticleApi,
    private val dao: ArticleDao
) : ArticleRepository {
    override suspend fun fetchRemote(): List<Article> = try {
        api.getArticles().map { Article(it.id, it.title, it.body) }
    } catch (error: CancellationException) {
        throw error
    } catch (error: HttpException) {
        throw IOException("The server could not complete the request (${error.code()}).", error)
    } catch (error: IOException) {
        throw IOException("Could not reach the service. Check your connection and try again.", error)
    }

    override fun observeLocal(): Flow<List<Article>> = dao.observeAll().map { rows ->
        rows.map { Article(it.id, it.title, it.body) }
    }

    override fun getStatic(): List<Article> = StaticArticles.items
}
