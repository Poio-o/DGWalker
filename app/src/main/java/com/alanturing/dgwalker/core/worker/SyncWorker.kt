package com.alanturing.dgwalker.core.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.alanturing.dgwalker.features.domain.repository.DigimonRepository
import com.alanturing.dgwalker.features.domain.repository.IncubatorRepository
import com.alanturing.dgwalker.features.domain.repository.InventoryRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val digimonRepository: DigimonRepository,
    private val inventoryRepository: InventoryRepository,
    private val incubatorRepository: IncubatorRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            digimonRepository.syncTeamFromRemote()
            inventoryRepository.syncInventoryFromRemote()
            incubatorRepository.syncPendingStepsAndState()
            Result.success()
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
