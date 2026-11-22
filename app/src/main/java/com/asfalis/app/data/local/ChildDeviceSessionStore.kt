package com.asfalis.app.data.local

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the family/child this device was paired to in Phase 4, so the
 * background usage-upload worker (Phase 5) knows where to write without
 * needing the pairing UI or Firestore pairing-code document again.
 */
@Singleton
class ChildDeviceSessionStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("child_device_session", Context.MODE_PRIVATE)

    fun save(familyId: String, childId: String) {
        prefs.edit {
            putString(KEY_FAMILY_ID, familyId)
            putString(KEY_CHILD_ID, childId)
        }
    }

    fun familyId(): String? = prefs.getString(KEY_FAMILY_ID, null)

    fun childId(): String? = prefs.getString(KEY_CHILD_ID, null)

    fun isPaired(): Boolean = familyId() != null && childId() != null

    private companion object {
        const val KEY_FAMILY_ID = "family_id"
        const val KEY_CHILD_ID = "child_id"
    }
}
