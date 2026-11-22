package com.asfalis.app.data.repository

import android.os.Build
import com.asfalis.app.domain.model.PairingCodeState
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

private const val PAIRING_CODES_COLLECTION = "pairingCodes"
private const val FAMILIES_COLLECTION = "families"
private const val DEVICES_SUBCOLLECTION = "devices"
private const val CODE_TTL_MILLIS = 15 * 60 * 1000L

@Singleton
class FirestorePairingRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : PairingRepository {

    override suspend fun generateCode(childId: String, childName: String): Result<String> = runCatching {
        val familyId = firebaseAuth.currentUser?.uid ?: error("Not signed in.")
        val code = (100000..999999).random().toString()
        val now = Timestamp.now()
        val expiresAt = Timestamp(Date(now.toDate().time + CODE_TTL_MILLIS))

        firestore.collection(PAIRING_CODES_COLLECTION).document(code).set(
            mapOf(
                "familyId" to familyId,
                "childId" to childId,
                "childName" to childName,
                "status" to "pending",
                "createdAt" to now,
                "expiresAt" to expiresAt
            )
        ).await()

        code
    }

    override fun observeCode(code: String): Flow<PairingCodeState> = callbackFlow {
        val listener = firestore.collection(PAIRING_CODES_COLLECTION).document(code)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot == null || !snapshot.exists()) {
                    trySend(PairingCodeState.NotFound)
                    return@addSnapshotListener
                }
                val expiresAt = snapshot.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
                val status = snapshot.getString("status") ?: "pending"
                val deviceName = snapshot.getString("claimedDeviceName") ?: "a device"
                val familyId = snapshot.getString("familyId")
                val childId = snapshot.getString("childId")

                val state = when {
                    System.currentTimeMillis() > expiresAt && status == "pending" -> PairingCodeState.Expired
                    status == "paired" && familyId != null && childId != null ->
                        PairingCodeState.Paired(deviceName, familyId, childId)
                    status == "claimed" -> PairingCodeState.Claimed(deviceName)
                    status == "expired" -> PairingCodeState.Expired
                    else -> PairingCodeState.Pending
                }
                trySend(state)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun confirmPairing(code: String): Result<Unit> = runCatching {
        val familyId = firebaseAuth.currentUser?.uid ?: error("Not signed in.")
        val codeRef = firestore.collection(PAIRING_CODES_COLLECTION).document(code)
        val snapshot = codeRef.get().await()
        if (!snapshot.exists()) error("This pairing code is no longer valid.")
        if (snapshot.getString("familyId") != familyId) error("This pairing code belongs to a different family.")
        if (snapshot.getString("status") != "claimed") error("Waiting for the child's device to enter the code first.")

        val childId = snapshot.getString("childId") ?: error("Missing child reference.")
        val claimedByDeviceAuthUid = snapshot.getString("claimedByDeviceAuthUid")
            ?: error("Missing claiming device.")
        val claimedDeviceName = snapshot.getString("claimedDeviceName") ?: "Unknown device"

        val now = Timestamp.now()
        firestore.collection(FAMILIES_COLLECTION).document(familyId)
            .collection(DEVICES_SUBCOLLECTION).document(claimedByDeviceAuthUid)
            .set(
                mapOf(
                    "childId" to childId,
                    "deviceName" to claimedDeviceName,
                    "pairedAt" to now,
                    "lastSeenAt" to now
                )
            ).await()

        codeRef.update(mapOf("status" to "paired", "pairedDeviceId" to claimedByDeviceAuthUid)).await()
    }

    override suspend fun claimCode(code: String): Result<Unit> = runCatching {
        if (code.length != 6 || code.toIntOrNull() == null) {
            error("Enter the 6-digit code shown on the parent's phone.")
        }

        val deviceAuthUid = firebaseAuth.currentUser?.uid
            ?: firebaseAuth.signInAnonymously().await().user?.uid
            ?: error("Could not prepare this device. Check your connection and try again.")

        val codeRef = firestore.collection(PAIRING_CODES_COLLECTION).document(code)
        val snapshot = codeRef.get().await()
        if (!snapshot.exists()) error("That code doesn't match any pairing request.")

        val status = snapshot.getString("status")
        val expiresAt = snapshot.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
        if (System.currentTimeMillis() > expiresAt) {
            codeRef.update(mapOf("status" to "expired")).await()
            error("This code has expired. Ask for a new one.")
        }
        if (status != "pending") error("This code was already used.")

        codeRef.update(
            mapOf(
                "status" to "claimed",
                "claimedByDeviceAuthUid" to deviceAuthUid,
                "claimedDeviceName" to (Build.MODEL ?: "Android device"),
                "claimedAt" to Timestamp.now()
            )
        ).await()
    }
}
