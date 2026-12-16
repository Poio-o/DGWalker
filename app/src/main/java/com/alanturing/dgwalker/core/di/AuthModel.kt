package com.alanturing.dgwalker.core.di

import com.alanturing.dgwalker.core.data.repository.AuthRepositoryImpl
import com.alanturing.dgwalker.core.domain.repository.AuthService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModel {

    @Provides
    @Singleton
    fun provideAuthService(repository: AuthRepositoryImpl): AuthService {
        return repository
    }
}
