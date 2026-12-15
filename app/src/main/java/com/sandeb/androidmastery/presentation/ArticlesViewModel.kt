package com.sandeb.androidmastery.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandeb.androidmastery.domain.model.Article
import com.sandeb.androidmastery.domain.model.DataSource
import com.sandeb.androidmastery.domain.usecase.GetRemoteArticles
import com.sandeb.androidmastery.domain.usecase.GetStaticArticles
import com.sandeb.androidmastery.domain.usecase.ObserveLocalArticles
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ArticlesUiState {
    data object Loading : ArticlesUiState
    data class Success(val items: List<Article>) : ArticlesUiState
    data object Empty : ArticlesUiState
    data class Error(val message: String) : ArticlesUiState
}

@HiltViewModel
class ArticlesViewModel @Inject constructor(
    private val getRemoteArticles: GetRemoteArticles,
    private val observeLocalArticles: ObserveLocalArticles,
    private val getStaticArticles: GetStaticArticles
) : ViewModel() {
    private val _source = MutableStateFlow(DataSource.Remote)
    val source: StateFlow<DataSource> = _source.asStateFlow()

    private val _uiState = MutableStateFlow<ArticlesUiState>(ArticlesUiState.Loading)
    val uiState: StateFlow<ArticlesUiState> = _uiState.asStateFlow()

    private var observationJob: Job? = null
    private var requestJob: Job? = null

    init { loadRemote() }

    fun selectSource(source: DataSource) {
        if (_source.value == source) return
        _source.value = source
        observationJob?.cancel()
        requestJob?.cancel()
        when (source) {
            DataSource.Remote -> loadRemote()
            DataSource.Database -> observationJob = viewModelScope.launch {
                _uiState.value = ArticlesUiState.Loading
                try {
                    observeLocalArticles().collectLatest(::showItems)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    _uiState.value = ArticlesUiState.Error("Local data could not be loaded.")
                }
            }
            DataSource.Static -> {
                _uiState.value = ArticlesUiState.Loading
                try { showItems(getStaticArticles()) }
                catch (_: Exception) { _uiState.value = ArticlesUiState.Error("Static data could not be loaded.") }
            }
        }
    }

    fun retry() {
        if (_source.value == DataSource.Remote) loadRemote()
    }

    private fun loadRemote() {
        requestJob = viewModelScope.launch {
            _uiState.value = ArticlesUiState.Loading
            try { showItems(getRemoteArticles()) }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                val message = if (error is IOException) error.message
                    ?: "Could not reach the service. Check your connection and try again."
                else "Something went wrong. Please try again."
                _uiState.value = ArticlesUiState.Error(message)
            }
        }
    }

    private fun showItems(items: List<Article>) {
        _uiState.value = if (items.isEmpty()) ArticlesUiState.Empty else ArticlesUiState.Success(items)
    }
}
