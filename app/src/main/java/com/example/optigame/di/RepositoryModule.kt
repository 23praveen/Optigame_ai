package com.example.optigame.di

import com.example.optigame.data.repository.OptiGameRepository
import com.example.optigame.data.repository.OptiGameRepositoryImpl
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
    abstract fun bindOptiGameRepository(
        optiGameRepositoryImpl: OptiGameRepositoryImpl
    ): OptiGameRepository
}