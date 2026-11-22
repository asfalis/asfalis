package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.FamilyOverview
import kotlinx.coroutines.flow.Flow

/**
 * Source of truth for the signed-in parent's family data.
 * Implemented against Cloud Firestore starting in Phase 3 (Firebase Backend).
 */
interface FamilyRepository {
    fun observeFamilyOverview(): Flow<FamilyOverview?>
}
