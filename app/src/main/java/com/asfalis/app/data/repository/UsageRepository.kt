package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.DailyUsageSummary
import kotlinx.coroutines.flow.Flow

interface UsageRepository {
    /** Child device: uploads today's aggregated usage for itself. */
    suspend fun uploadTodayUsage(
        familyId: String,
        childId: String,
        summary: DailyUsageSummary
    ): Result<Unit>

    /** Parent device: live today's usage summary for one child, or null if none uploaded yet. */
    fun observeTodayUsage(familyId: String, childId: String): Flow<DailyUsageSummary?>
}
