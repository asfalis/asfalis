package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.PairingCodeState
import kotlinx.coroutines.flow.Flow

/**
 * Device-pairing handshake between a parent's account and a child's device.
 * Implemented against Cloud Firestore (plus Firebase Anonymous Auth for the
 * unauthenticated child device) starting in Phase 4.
 */
interface PairingRepository {
    /** Parent side: creates a new pairing code for [childId] and returns it. */
    suspend fun generateCode(childId: String, childName: String): Result<String>

    /** Parent side: observes a previously generated code's live status. */
    fun observeCode(code: String): Flow<PairingCodeState>

    /** Parent side: approves a claimed code, creating the paired device record. */
    suspend fun confirmPairing(code: String): Result<Unit>

    /** Child side: signs in anonymously (if needed) and claims [code]. */
    suspend fun claimCode(code: String): Result<Unit>
}
