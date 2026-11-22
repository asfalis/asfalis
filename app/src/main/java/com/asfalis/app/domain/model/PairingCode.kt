package com.asfalis.app.domain.model

/**
 * State of a device-pairing code, shared by the parent (who generates and
 * confirms it) and the child device (who claims it). Backed by a single
 * Firestore document at pairingCodes/{code} in Phase 4.
 */
sealed interface PairingCodeState {
    data object Pending : PairingCodeState
    data class Claimed(val claimedDeviceName: String) : PairingCodeState
    data class Paired(
        val claimedDeviceName: String,
        val familyId: String,
        val childId: String
    ) : PairingCodeState
    data object Expired : PairingCodeState
    data object NotFound : PairingCodeState
}
