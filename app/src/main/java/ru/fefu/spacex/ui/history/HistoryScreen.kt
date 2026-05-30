package ru.fefu.spacex.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import ru.fefu.spacex.ui.state.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onMenuClick: () -> Unit,
    onLaunchClick: (String) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("История просмотров") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Меню")
                    }
                },
                actions = {
                    if (state is UiState.Content) {
                        IconButton(onClick = viewModel::clearHistory) {
                            Icon(Icons.Default.Delete, contentDescription = "Очистить")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Empty -> Text("История пуста", modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Text(currentState.message, modifier = Modifier.align(Alignment.Center))
                is UiState.Content -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(currentState.data, key = { it.id }) { launch ->
                            ListItem(
                                headlineContent = { Text(launch.name) },
                                supportingContent = { Text(launch.date) },
                                modifier = Modifier.clickable { onLaunchClick(launch.id) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}