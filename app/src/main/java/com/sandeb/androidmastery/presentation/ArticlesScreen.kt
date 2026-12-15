package com.sandeb.androidmastery.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sandeb.androidmastery.domain.model.Article
import com.sandeb.androidmastery.domain.model.DataSource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticlesRoute(viewModel: ArticlesViewModel) {
    val source by viewModel.source.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ArticlesScreen(source, state, viewModel::selectSource, viewModel::retry)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArticlesScreen(
    source: DataSource,
    state: ArticlesUiState,
    onSourceSelected: (DataSource) -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Data sources") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("Choose where to read from", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DataSource.entries.forEach { option ->
                    FilterChip(
                        selected = source == option,
                        onClick = { onSourceSelected(option) },
                        label = { Text(option.label) }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            if (source == DataSource.Remote) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = onRetry) { Text("Refresh") }
                }
            }
            when (state) {
                ArticlesUiState.Loading -> Column(
                    Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) { CircularProgressIndicator(); Spacer(Modifier.height(12.dp)); Text("Loading…") }
                ArticlesUiState.Empty -> Message("No articles yet", "This source returned an empty list.")
                is ArticlesUiState.Error -> Message(state.message, "Check your connection, then try again.") {
                    if (source == DataSource.Remote) Button(onClick = onRetry) { Text("Retry") }
                }
                is ArticlesUiState.Success -> LazyColumn(
                    modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items, key = Article::id) { article -> ArticleRow(article) }
                }
            }
        }
    }
}

@Composable
private fun ArticleRow(article: Article) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(article.title.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(article.body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Message(title: String, detail: String, action: @Composable () -> Unit = {}) {
    Column(
        Modifier.fillMaxWidth().heightIn(min = 280.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(detail, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        action()
    }
}
