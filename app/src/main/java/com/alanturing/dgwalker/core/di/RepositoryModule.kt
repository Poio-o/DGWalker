package com.alanturing.dgwalker.core.di

import com.alanturing.dgwalker.core.data.repository.DigimonRepositoryImpl
import com.alanturing.dgwalker.core.data.repository.IncubatorRepositoryImpl
import com.alanturing.dgwalker.core.data.repository.InventoryRepositoryImpl
import com.alanturing.dgwalker.core.data.repository.LocalFriendRepositoryImpl
import com.alanturing.dgwalker.core.data.repository.SyncRepositoryImpl
import com.alanturing.dgwalker.core.domain.repository.DigimonRepository
import com.alanturing.dgwalker.core.domain.repository.FriendRepository
import com.alanturing.dgwalker.core.domain.repository.IncubatorRepository
import com.alanturing.dgwalker.core.domain.repository.InventoryRepository
import com.alanturing.dgwalker.core.domain.repository.SyncRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDigimonRepository(impl: DigimonRepositoryImpl): DigimonRepository

    @Binds
    @Singleton
    abstract fun bindInventoryRepository(impl: InventoryRepositoryImpl): InventoryRepository

    @Binds
    @Singleton
    abstract fun bindFriendRepository(impl: LocalFriendRepositoryImpl): FriendRepository

    @Binds
    @Singleton
    abstract fun bindIncubatorRepository(impl: IncubatorRepositoryImpl): IncubatorRepository

    @Binds
    @Singleton
    abstract fun bindSyncRepository(impl: SyncRepositoryImpl): SyncRepository
}