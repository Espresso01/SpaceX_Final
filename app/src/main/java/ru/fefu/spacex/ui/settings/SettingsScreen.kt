package ru.fefu.spacex.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onMenuClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val isAutoSync by viewModel.isAutoSyncEnabled.collectAsState()
    val cacheTtl by viewModel.cacheTtlMinutes.collectAsState()
    val filterStatus by viewModel.filterStatus.collectAsState()

    var showTtlDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Меню")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Тёмная тема", style = MaterialTheme.typography.titleMedium)
                    Text("Принудительное включение ночного режима", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = isDarkTheme, onCheckedChange = { viewModel.setDarkTheme(it) })
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Автосинхронизация", style = MaterialTheme.typography.titleMedium)
                    Text("Фоновое обновление данных WorkManager", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = isAutoSync, onCheckedChange = { viewModel.setAutoSync(it) })
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTtlDialog = true },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Время жизни кэша (TTL)", style = MaterialTheme.typography.titleMedium)
                    Text("Сейчас: $cacheTtl минут", style = MaterialTheme.typography.bodySmall)
                }
                Text("Изменить", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Фильтр по умолчанию для запусков", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filterStatus == "ALL",
                        onClick = { viewModel.setFilterStatus("ALL") },
                        label = { Text("Все") }
                    )
                    FilterChip(
                        selected = filterStatus == "SUCCESS",
                        onClick = { viewModel.setFilterStatus("SUCCESS") },
                        label = { Text("Успешные") }
                    )
                    FilterChip(
                        selected = filterStatus == "FAILED",
                        onClick = { viewModel.setFilterStatus("FAILED") },
                        label = { Text("Неуспешные") }
                    )
                }
            }

            HorizontalDivider()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showClearCacheDialog = true },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Очистить кэш",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            "Удалить все закэшированные запуски",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Icon(
                        Icons.Default.Menu,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showTtlDialog) {
        AlertDialog(
            onDismissRequest = { showTtlDialog = false },
            title = { Text("Выберите время устаревания кэша") },
            text = {
                Column {
                    listOf(5, 15, 30, 60).forEach { minutes ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setCacheTtlMinutes(minutes)
                                    showTtlDialog = false
                                }
                                .padding(vertical = 12.dp)
                        ) {
                            Text("$minutes минут")
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text("Очистить кэш?") },
            text = {
                Text(
                    "Все закэшированные данные о запусках будут удалены.\n\n"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearCache()
                        showClearCacheDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Очистить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}