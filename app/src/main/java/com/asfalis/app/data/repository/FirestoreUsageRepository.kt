package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.AppUsageEntry
import com.asfalis.app.domain.model.DailyUsageSummary
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private const val FAMILIES_COLLECTION = "families"
private const val CHILDREN_SUBCOLLECTION = "children"
private const val USAGE_SUBCOLLECTION = "usage"

@Singleton
class FirestoreUsageRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : UsageRepository {

    override suspend fun uploadTodayUsage(
        familyId: String,
        childId: String,
        summary: DailyUsageSummary
    ): Result<Unit> = runCatching {
        usageDoc(familyId, childId, summary.dateKey).set(
            mapOf(
                "totalScreenTimeMillis" to summary.totalScreenTimeMillis,
                "topApps" to summary.topApps.map {
                    mapOf(
                        "packageName" to it.packageName,
                        "appName" to it.appName,
                        "usageMillis" to it.usageMillis
                    )
                },
                "updatedAt" to Timestamp.now()
            )
        ).await()
    }

    override fun observeTodayUsage(familyId: String, childId: String): Flow<DailyUsageSummary?> = callbackFlow {
        val dateKey = LocalDate.now().toString()
        val listener = usageDoc(familyId, childId, dateKey)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot == null || !snapshot.exists()) {
                    trySend(null)
                    return@addSnapshotListener
                }
                @Suppress("UNCHECKED_CAST")
                val topApps = (snapshot.get("topApps") as? List<Map<String, Any>>).orEmpty().mapNotNull { app ->
                    val packageName = app["packageName"] as? String ?: return@mapNotNull null
                    val appName = app["appName"] as? String ?: packageName
                    val usageMillis = (app["usageMillis"] as? Number)?.toLong() ?: 0L
                    AppUsageEntry(packageName, appName, usageMillis)
                }
                trySend(
                    DailyUsageSummary(
                        childId = childId,
                        dateKey = dateKey,
                        totalScreenTimeMillis = (snapshot.getLong("totalScreenTimeMillis") ?: 0L),
                        topApps = topApps,
                        updatedAt = snapshot.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                    )
                )
            }
        awaitClose { listener.remove() }
    }

    private fun usageDoc(familyId: String, childId: String, dateKey: String) =
        firestore.collection(FAMILIES_COLLECTION).document(familyId)
            .collection(CHILDREN_SUBCOLLECTION).document(childId)
            .collection(USAGE_SUBCOLLECTION).document(dateKey)
}
