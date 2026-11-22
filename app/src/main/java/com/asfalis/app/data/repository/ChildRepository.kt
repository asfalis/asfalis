package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.ChildProfile
import kotlinx.coroutines.flow.Flow

/**
 * Child profiles belonging to the signed-in parent's family.
 * Implemented against Cloud Firestore starting in Phase 3.
 */
interface ChildRepository {
    fun observeChildren(): Flow<List<ChildProfile>>
    suspend fun addChild(name: String, ageYears: Int)
    suspend fun removeChild(id: String)
}
