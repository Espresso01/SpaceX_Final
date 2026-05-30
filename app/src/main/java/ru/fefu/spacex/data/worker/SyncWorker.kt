package ru.fefu.spacex.data.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import ru.fefu.spacex.data.local.dao.SpaceXDao
import ru.fefu.spacex.data.local.prefs.SettingsManager
import ru.fefu.spacex.domain.repository.LaunchRepository

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: LaunchRepository,
    private val dao: SpaceXDao,
    private val settingsManager: SettingsManager
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("SyncWorker", "Фоновая синхронизация запусков SpaceX запущена...")

        val isAutoSyncEnabled = settingsManager.isAutoSyncEnabled.first()
        if (!isAutoSyncEnabled) {
            Log.d("SyncWorker", "Автосинхронизация отключена пользователем в настройках.")
            return Result.success()
        }

        return try {
            val syncResult = repository.refreshLaunches()

            if (syncResult.isSuccess) {
                val ttlMinutes = settingsManager.cacheTtlMinutes.first()
                val ttlMillis = ttlMinutes * 60 * 1000L
                val expirationTime = System.currentTimeMillis() - ttlMillis

                dao.clearOldCache(expirationTime)
                Log.d("SyncWorker", "Синхронизация успешно завершена. Старый кэш очищен.")
                Result.success()
            } else {
                Log.e("SyncWorker", "Не удалось обновить данные: ${syncResult.exceptionOrNull()?.message}")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e("SyncWorker", "Критическая ошибка выполнения фоновой задачи", e)
            Result.failure()
        }
    }
}