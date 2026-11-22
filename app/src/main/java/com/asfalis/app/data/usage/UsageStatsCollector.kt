package com.asfalis.app.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import com.asfalis.app.domain.model.AppUsageEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads real per-app foreground usage time for the current device via
 * Android's UsageStatsManager. Requires the user-granted "Usage access"
 * special permission (PACKAGE_USAGE_STATS) — there is no runtime dialog for
 * this; the user must turn it on in Settings, which [hasPermission] checks.
 */
@Singleton
class UsageStatsCollector @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun hasPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /** Aggregates today's (local midnight to now) foreground time per app. */
    fun collectToday(): List<AppUsageEntry> {
        if (!hasPermission()) return emptyList()

        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val startOfDay = LocalDate.now(ZoneId.systemDefault())
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val now = System.currentTimeMillis()

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startOfDay,
            now
        ) ?: emptyList()

        val packageManager = context.packageManager
        return stats
            .filter { it.totalTimeInForeground > 0 }
            .groupBy { it.packageName }
            .map { (packageName, entries) -> packageName to entries.sumOf { it.totalTimeInForeground } }
            .mapNotNull { (packageName, millis) ->
                val appName = runCatching {
                    packageManager.getApplicationLabel(
                        packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
                    ).toString()
                }.getOrNull() ?: return@mapNotNull null
                AppUsageEntry(packageName = packageName, appName = appName, usageMillis = millis)
            }
            .sortedByDescending { it.usageMillis }
    }
}
