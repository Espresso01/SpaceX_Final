package ru.fefu.spacex.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ru.fefu.spacex.ui.state.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchDetailScreen(
    id: String,
    onBackClick: () -> Unit,
    viewModel: LaunchDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(id) { viewModel.load(id) }

    val state by viewModel.state.collectAsState()
    val noteState by viewModel.noteState.collectAsState()
    var noteText by remember { mutableStateOf("") }

    LaunchedEffect(noteState) {
        noteText = noteState?.noteText ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали миссии") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Empty -> Text("Данные о миссии не найдены", modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(currentState.message)
                    Button(onClick = { viewModel.load(id) }) { Text("Повторить") }
                }
                is UiState.Content -> {
                    val launch = currentState.data
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(launch.name, style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Дата: ${launch.date}")
                        Text("Статус успеха: ${launch.success ?: "Неизвестно"}")

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = viewModel::toggleFavorite) {
                            Icon(if (launch.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (launch.isFavorite) "В избранном" else "Добавить в избранное")
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Мои заметки к миссии", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            placeholder = { Text("Напишите что-нибудь об этом запуске...") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { viewModel.saveNote(noteText) }) {
                                Text("Сохранить")
                            }
                            if (noteState != null) {
                                TextButton(onClick = { viewModel.deleteNote() }) {
                                    Text("Удалить заметку", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}