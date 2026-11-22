package com.asfalis.app.di

import com.asfalis.app.data.repository.AuthRepository
import com.asfalis.app.data.repository.ChildRepository
import com.asfalis.app.data.repository.DeviceRepository
import com.asfalis.app.data.repository.FamilyOverviewRepository
import com.asfalis.app.data.repository.FamilyRepository
import com.asfalis.app.data.repository.FirebaseAuthRepository
import com.asfalis.app.data.repository.FirestoreChildRepository
import com.asfalis.app.data.repository.FirestoreDeviceRepository
import com.asfalis.app.data.repository.FirestorePairingRepository
import com.asfalis.app.data.repository.PairingRepository
import com.asfalis.app.data.repository.FirestoreUsageRepository
import com.asfalis.app.data.repository.UsageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindFamilyRepository(
        impl: FamilyOverviewRepository
    ): FamilyRepository

    @Binds
    abstract fun bindAuthRepository(
        impl: FirebaseAuthRepository
    ): AuthRepository

    @Binds
    abstract fun bindChildRepository(
        impl: FirestoreChildRepository
    ): ChildRepository

    @Binds
    abstract fun bindDeviceRepository(
        impl: FirestoreDeviceRepository
    ): DeviceRepository

    @Binds
    abstract fun bindPairingRepository(
        impl: FirestorePairingRepository
    ): PairingRepository

    @Binds
    abstract fun bindUsageRepository(
        impl: FirestoreUsageRepository
    ): UsageRepository
}
