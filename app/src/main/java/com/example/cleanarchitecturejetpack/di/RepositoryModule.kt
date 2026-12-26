package com.example.cleanarchitecturejetpack.di

import com.example.cleanarchitecturejetpack.data.repository.UserRepositoryImpl
import com.example.cleanarchitecturejetpack.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}