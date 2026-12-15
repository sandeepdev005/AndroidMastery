package com.sandeb.androidmastery.data.repository

import com.sandeb.androidmastery.data.local.ArticleDao
import com.sandeb.androidmastery.data.local.ArticleEntity
import com.sandeb.androidmastery.data.remote.ArticleApi
import com.sandeb.androidmastery.data.remote.ArticleDto
import com.sandeb.androidmastery.data.staticdata.StaticArticles
import com.sandeb.androidmastery.domain.model.Article
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.io.IOException

class ArticleRepositoryImplTest {
    @Test fun remoteDtosAreMappedIntoDomainArticles() = runTest {
        val repository = ArticleRepositoryImpl(FakeApi(listOf(ArticleDto(7, "Title", "Body"))), FakeDao())
        assertEquals(listOf(Article(7, "Title", "Body")), repository.fetchRemote())
    }

    @Test fun networkFailuresBecomeActionableIoErrors() = runTest {
        val repository = ArticleRepositoryImpl(FakeApi(failure = IOException("socket")), FakeDao())
        try {
            repository.fetchRemote()
            throw AssertionError("Expected IOException")
        } catch (error: IOException) {
            assertEquals("Could not reach the service. Check your connection and try again.", error.message)
        }
    }

    @Test fun cancellationIsPreserved() = runTest {
        val cancellation = CancellationException("cancel")
        val repository = ArticleRepositoryImpl(FakeApi(failure = cancellation), FakeDao())
        try {
            repository.fetchRemote()
            throw AssertionError("Expected cancellation")
        } catch (error: CancellationException) {
            assertSame(cancellation, error)
        }
    }

    @Test fun roomRowsMapToDomainArticlesAndStaticDataIsAvailable() = runTest {
        val dao = FakeDao(flowOf(listOf(ArticleEntity(4, "Saved", "Locally"))))
        val repository = ArticleRepositoryImpl(FakeApi(emptyList()), dao)
        assertEquals(listOf(Article(4, "Saved", "Locally")), repository.observeLocal().first())
        assertEquals(StaticArticles.items, repository.getStatic())
    }

    private class FakeApi(
        private val response: List<ArticleDto> = emptyList(),
        private val failure: Exception? = null
    ) : ArticleApi {
        override suspend fun getArticles(): List<ArticleDto> {
            failure?.let { throw it }
            return response
        }
    }

    private class FakeDao(
        private val rows: Flow<List<ArticleEntity>> = flowOf(emptyList())
    ) : ArticleDao {
        override fun observeAll(): Flow<List<ArticleEntity>> = rows
        override suspend fun insertAll(articles: List<ArticleEntity>) = Unit
        override suspend fun clear() = Unit
    }
}
