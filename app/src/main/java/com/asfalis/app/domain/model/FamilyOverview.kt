package com.asfalis.app.domain.model

/**
 * Snapshot of a parent's family shown on the Home dashboard.
 * Populated from Firestore starting in Phase 3 — until then, repositories report
 * an honest "no family yet" state rather than placeholder numbers.
 */
data class FamilyOverview(
    val familyName: String,
    val connectedChildrenCount: Int,
    val connectedDevicesCount: Int,
    val todayScreenTimeMinutes: Int?,
    val activeSafetyAlertsCount: Int
)
