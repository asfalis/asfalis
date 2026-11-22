package com.asfalis.app.domain.model

data class AppUsageEntry(
    val packageName: String,
    val appName: String,
    val usageMillis: Long
)

data class DailyUsageSummary(
    val childId: String,
    val dateKey: String,
    val totalScreenTimeMillis: Long,
    val topApps: List<AppUsageEntry>,
    val updatedAt: Long
)
