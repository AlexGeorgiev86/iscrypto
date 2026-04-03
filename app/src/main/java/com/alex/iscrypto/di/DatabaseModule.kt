package com.alex.iscrypto.di

import android.content.Context
import com.alex.iscrypto.data.local.CryptoDatabase
import com.alex.iscrypto.data.local.PassphraseManager
import com.alex.iscrypto.data.local.TickerDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePassphraseManager(
        @ApplicationContext context: Context
    ): PassphraseManager = PassphraseManager(context)

    @Provides
    @Singleton
    fun provideCryptoDatabase(
        @ApplicationContext context: Context,
        passphraseManager: PassphraseManager
    ): CryptoDatabase = CryptoDatabase.create(
        context = context,
        passphrase = passphraseManager.getOrCreatePassphrase()
    )

    @Provides
    @Singleton
    fun provideTickerDao(db: CryptoDatabase): TickerDao = db.tickerDao()
}