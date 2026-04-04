package com.alex.iscrypto.di

import com.alex.iscrypto.data.repository.TickerRepository
import com.alex.iscrypto.data.repository.TickerRepositoryImpl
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
    abstract fun bindTickerRepository(
        impl: TickerRepositoryImpl
    ): TickerRepository
}