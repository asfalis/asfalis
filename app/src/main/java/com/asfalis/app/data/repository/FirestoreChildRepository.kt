package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.ChildProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val FAMILIES_COLLECTION = "families"
private const val CHILDREN_SUBCOLLECTION = "children"

/**
 * Phase 3: child profiles backed by Cloud Firestore, scoped to the signed-in
 * parent's family document at families/{parentUid}/children/{childId}.
 * Replaces the Phase 1/2 in-memory placeholder.
 */
@Singleton
class FirestoreChildRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth
) : ChildRepository {

    override fun observeChildren(): Flow<List<ChildProfile>> = callbackFlow {
        var childrenListener: ListenerRegistration? = null

        fun attach(uid: String?) {
            childrenListener?.remove()
            childrenListener = null
            if (uid == null) {
                trySend(emptyList())
                return
            }
            childrenListener = firestore.collection(FAMILIES_COLLECTION)
                .document(uid)
                .collection(CHILDREN_SUBCOLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    val children = snapshot?.documents?.mapNotNull { doc ->
                        val name = doc.getString("name") ?: return@mapNotNull null
                        val age = doc.getLong("ageYears")?.toInt() ?: return@mapNotNull null
                        ChildProfile(id = doc.id, name = name, ageYears = age)
                    } ?: emptyList()
                    trySend(children)
                }
        }

        attach(firebaseAuth.currentUser?.uid)
        val authListener = FirebaseAuth.AuthStateListener { auth -> attach(auth.currentUser?.uid) }
        firebaseAuth.addAuthStateListener(authListener)

        awaitClose {
            childrenListener?.remove()
            firebaseAuth.removeAuthStateListener(authListener)
        }
    }

    override suspend fun addChild(name: String, ageYears: Int) {
        val uid = firebaseAuth.currentUser?.uid ?: error("Not signed in.")
        val familyDoc = firestore.collection(FAMILIES_COLLECTION).document(uid)
        if (!familyDoc.get().await().exists()) {
            familyDoc.set(mapOf("familyName" to "Your Family", "parentId" to uid)).await()
        }
        familyDoc.collection(CHILDREN_SUBCOLLECTION)
            .add(mapOf("name" to name, "ageYears" to ageYears))
            .await()
    }

    override suspend fun removeChild(id: String) {
        val uid = firebaseAuth.currentUser?.uid ?: error("Not signed in.")
        firestore.collection(FAMILIES_COLLECTION)
            .document(uid)
            .collection(CHILDREN_SUBCOLLECTION)
            .document(id)
            .delete()
            .await()
    }
}
