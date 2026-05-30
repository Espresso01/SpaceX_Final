package ru.fefu.spacex.ui.collections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionDetailScreen(
    collectionId: String,
    onBackClick: () -> Unit,
    onLaunchClick: (String) -> Unit,
    viewModel: CollectionDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(collectionId) { viewModel.loadCollection(collectionId) }

    val launches by viewModel.collectionLaunches.collectAsState()
    val allAvailable by viewModel.allAvailableLaunches.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Содержимое коллекции") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить миссию")
                    }
                }
            )
        }
    ) { padding ->
        if (launches.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("В этой коллекции пока пусто.")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(launches, key = { it.id }) { launch ->
                    ListItem(
                        headlineContent = { Text(launch.name) },
                        supportingContent = { Text(launch.date) },
                        trailingContent = {
                            IconButton(onClick = { viewModel.removeLaunchFromCollection(launch.id) }) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Исключить")
                            }
                        },
                        modifier = Modifier.clickable { onLaunchClick(launch.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Добавить миссию") },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(allAvailable) { launch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.addLaunchToCollection(launch.id)
                                    showAddDialog = false
                                }
                                .padding(vertical = 12.dp)
                        ) {
                            Text(launch.name)
                        }
                        HorizontalDivider()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Закрыть") }
            }
        )
    }
}