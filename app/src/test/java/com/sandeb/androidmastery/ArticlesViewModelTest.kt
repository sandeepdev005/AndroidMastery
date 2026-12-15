package com.sandeb.androidmastery

import com.sandeb.androidmastery.domain.model.Article
import com.sandeb.androidmastery.domain.model.DataSource
import com.sandeb.androidmastery.domain.repository.ArticleRepository
import com.sandeb.androidmastery.domain.usecase.GetRemoteArticles
import com.sandeb.androidmastery.domain.usecase.GetStaticArticles
import com.sandeb.androidmastery.domain.usecase.ObserveLocalArticles
import com.sandeb.androidmastery.presentation.ArticlesUiState
import com.sandeb.androidmastery.presentation.ArticlesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArticlesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeArticleRepository
    private lateinit var viewModel: ArticlesViewModel
    private val article = Article(1, "Title", "Body")

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeArticleRepository()
        viewModel = ArticlesViewModel(
            GetRemoteArticles(repository), ObserveLocalArticles(repository), GetStaticArticles(repository)
        )
    }
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun remoteSuccessIsExposed() = runTest(dispatcher) {
        repository.remoteResult = listOf(article)
        viewModel.retry()
        advanceUntilIdle()
        assertEquals(ArticlesUiState.Success(listOf(article)), viewModel.uiState.value)
    }

    @Test fun emptyRemoteResponseIsExposed() = runTest(dispatcher) {
        repository.remoteResult = emptyList()
        viewModel.retry()
        advanceUntilIdle()
        assertEquals(ArticlesUiState.Empty, viewModel.uiState.value)
    }

    @Test fun remoteFailureIsRecoverable() = runTest(dispatcher) {
        repository.failure = IOException("Could not reach the service. Check your connection and try again.")
        viewModel.retry()
        advanceUntilIdle()
        assertEquals(ArticlesUiState.Error("Could not reach the service. Check your connection and try again."), viewModel.uiState.value)
    }

    @Test fun switchingSourcesShowsTheirOwnData() = runTest(dispatcher) {
        repository.local.value = listOf(article.copy(id = 2))
        viewModel.selectSource(DataSource.Database)
        runCurrent()
        assertEquals(ArticlesUiState.Success(listOf(article.copy(id = 2))), viewModel.uiState.value)
        viewModel.selectSource(DataSource.Static)
        advanceUntilIdle()
        assertEquals(ArticlesUiState.Success(repository.staticResult), viewModel.uiState.value)
    }

    @Test fun retryRunsRemoteRequestAgain() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.failure = IOException("Could not reach the service. Check your connection and try again.")
        viewModel.retry()
        advanceUntilIdle()
        repository.failure = null
        repository.remoteResult = listOf(article)
        viewModel.retry()
        advanceUntilIdle()
        assertEquals(ArticlesUiState.Success(listOf(article)), viewModel.uiState.value)
        assertEquals(3, repository.remoteCalls) // initial request and two retries
    }

    private class FakeArticleRepository : ArticleRepository {
        var remoteResult = listOf(Article(1, "Remote", "Data"))
        var failure: Exception? = null
        var remoteCalls = 0
        val local = MutableStateFlow(listOf(Article(1, "Local", "Data")))
        val staticResult = listOf(Article(3, "Static", "Data"))
        override suspend fun fetchRemote(): List<Article> {
            remoteCalls++
            failure?.let { throw it }
            return remoteResult
        }
        override fun observeLocal(): Flow<List<Article>> = local
        override fun getStatic(): List<Article> = staticResult
    }
}
