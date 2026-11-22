package com.asfalis.app.data.repository

import com.asfalis.app.domain.model.Device
import kotlinx.coroutines.flow.Flow

/**
 * Devices paired to the signed-in parent's family.
 * Implemented against Cloud Firestore starting in Phase 4 (Device Pairing).
 */
interface DeviceRepository {
    fun observeDevices(): Flow<List<Device>>
}
