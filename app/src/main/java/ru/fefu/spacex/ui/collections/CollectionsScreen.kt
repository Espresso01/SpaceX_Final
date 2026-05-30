package ru.fefu.spacex.ui.collections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import ru.fefu.spacex.ui.state.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionsScreen(
    onMenuClick: () -> Unit,
    onCollectionClick: (String) -> Unit,
    viewModel: CollectionsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Коллекции") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Меню")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Создать коллекцию")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Empty -> Text("Коллекций нет. Создайте первую!", modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Text(currentState.message, modifier = Modifier.align(Alignment.Center))
                is UiState.Content -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(currentState.data, key = { it.collectionId }) { collection ->
                            ListItem(
                                headlineContent = { Text(collection.title) },
                                supportingContent = { Text("Запусков внутри: ${collection.launchesCount}") },
                                trailingContent = {
                                    IconButton(onClick = { viewModel.deleteCollection(collection.collectionId) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                    }
                                },
                                modifier = Modifier.clickable { onCollectionClick(collection.collectionId) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Новая коллекция") },
            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Название коллекции") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createCollection(newTitle)
                    newTitle = ""
                    showCreateDialog = false
                }) { Text("Создать") }
            }
        )
    }
}