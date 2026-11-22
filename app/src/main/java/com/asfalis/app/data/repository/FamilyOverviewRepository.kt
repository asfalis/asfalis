package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.DailyUsageSummary
import com.asfalis.app.domain.model.FamilyOverview
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Derives the family overview from the Firestore-backed child, device, and
 * usage repositories. Screen time comes from Phase 5's real per-device usage
 * uploads; it is null (reported honestly as "—") until a paired device has
 * actually synced usage data.
 */
@Singleton
class FamilyOverviewRepository @Inject constructor(
    private val childRepository: ChildRepository,
    private val deviceRepository: DeviceRepository,
    private val usageRepository: UsageRepository,
    private val firebaseAuth: FirebaseAuth
) : FamilyRepository {

    override fun observeFamilyOverview(): Flow<FamilyOverview?> =
        combine(
            childRepository.observeChildren(),
            deviceRepository.observeDevices()
        ) { children, devices -> children to devices }
            .flatMapLatest { (children, devices) ->
                if (children.isEmpty()) {
                    flowOf(null)
                } else {
                    val familyId = firebaseAuth.currentUser?.uid
                    val usageFlows: List<Flow<DailyUsageSummary?>> = if (familyId != null) {
                        children.map { child -> usageRepository.observeTodayUsage(familyId, child.id) }
                    } else {
                        emptyList()
                    }
                    val usageCombined: Flow<List<DailyUsageSummary?>> = if (usageFlows.isEmpty()) {
                        flowOf(emptyList())
                    } else {
                        combine(usageFlows) { it.toList() }
                    }
                    usageCombined.map { summaries ->
                        val knownSummaries = summaries.filterNotNull()
                        FamilyOverview(
                            familyName = "Your Family",
                            connectedChildrenCount = children.size,
                            connectedDevicesCount = devices.size,
                            todayScreenTimeMinutes = if (knownSummaries.isEmpty()) {
                                null
                            } else {
                                (knownSummaries.sumOf { it.totalScreenTimeMillis } / 60_000L).toInt()
                            },
                            activeSafetyAlertsCount = 0
                        )
                    }
                }
            }
}
