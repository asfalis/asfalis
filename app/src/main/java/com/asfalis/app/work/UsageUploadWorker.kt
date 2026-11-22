package com.asfalis.app.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.asfalis.app.data.local.ChildDeviceSessionStore
import com.asfalis.app.data.repository.UsageRepository
import com.asfalis.app.data.usage.UsageStatsCollector
import com.asfalis.app.domain.model.DailyUsageSummary
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * Phase 5: periodically reads this device's real app-usage stats (if the
 * user has granted "Usage access") and uploads a daily aggregate to
 * Firestore for the paired parent to see. Runs only on a device that has
 * completed Phase 4 pairing (a familyId/childId is stored locally).
 */
@HiltWorker
class UsageUploadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sessionStore: ChildDeviceSessionStore,
    private val usageStatsCollector: UsageStatsCollector,
    private val usageRepository: UsageRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val familyId = sessionStore.familyId() ?: return Result.success()
        val childId = sessionStore.childId() ?: return Result.success()
        if (!usageStatsCollector.hasPermission()) return Result.success()

        val topApps = usageStatsCollector.collectToday()
        val summary = DailyUsageSummary(
            childId = childId,
            dateKey = LocalDate.now().toString(),
            totalScreenTimeMillis = topApps.sumOf { it.usageMillis },
            topApps = topApps.take(10),
            updatedAt = System.currentTimeMillis()
        )

        return usageRepository.uploadTodayUsage(familyId, childId, summary)
            .fold(onSuccess = { Result.success() }, onFailure = { Result.retry() })
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "usage_upload_worker"

        fun schedule(workManager: WorkManager) {
            val request = PeriodicWorkRequestBuilder<UsageUploadWorker>(15, TimeUnit.MINUTES).build()
            workManager.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
