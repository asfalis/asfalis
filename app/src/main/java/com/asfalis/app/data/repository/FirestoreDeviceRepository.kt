package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.Device
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val FAMILIES_COLLECTION = "families"
private const val DEVICES_SUBCOLLECTION = "devices"

@Singleton
class FirestoreDeviceRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : DeviceRepository {

    override fun observeDevices(): Flow<List<Device>> = callbackFlow {
        var devicesListener: ListenerRegistration? = null

        fun attach(uid: String?) {
            devicesListener?.remove()
            devicesListener = null
            if (uid == null) {
                trySend(emptyList())
                return
            }
            devicesListener = firestore.collection(FAMILIES_COLLECTION)
                .document(uid)
                .collection(DEVICES_SUBCOLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    val devices = snapshot?.documents?.mapNotNull { doc ->
                        val childId = doc.getString("childId") ?: return@mapNotNull null
                        val deviceName = doc.getString("deviceName") ?: return@mapNotNull null
                        val pairedAt = doc.getTimestamp("pairedAt")?.toDate()?.time ?: 0L
                        val lastSeenAt = doc.getTimestamp("lastSeenAt")?.toDate()?.time ?: pairedAt
                        Device(
                            id = doc.id,
                            childId = childId,
                            deviceName = deviceName,
                            pairedAt = pairedAt,
                            lastSeenAt = lastSeenAt
                        )
                    } ?: emptyList()
                    trySend(devices)
                }
        }

        attach(firebaseAuth.currentUser?.uid)
        val authListener = FirebaseAuth.AuthStateListener { auth -> attach(auth.currentUser?.uid) }
        firebaseAuth.addAuthStateListener(authListener)

        awaitClose {
            devicesListener?.remove()
            firebaseAuth.removeAuthStateListener(authListener)
        }
    }
}
