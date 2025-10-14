package com.example.cryptoapp.di

import android.app.Application
import com.example.cryptoapp.data.database.AppDatabase
import com.example.cryptoapp.data.database.CoinInfoDao
import com.example.cryptoapp.data.network.ApiFactory
import com.example.cryptoapp.data.repository.CoinRepositoryImpl
import com.example.cryptoapp.domain.CoinRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import ru.pavel.zubko.apps.cryptoapp2.data.network.ApiService

@Module
interface DataModule {
    @ApplicationScope
    @Binds
    fun bindsCoinRepository(impl: CoinRepositoryImpl): CoinRepository

    companion object {

        // --- AppDatabase ---
        @Provides
        @ApplicationScope
        fun provideAppDatabase(application: Application): AppDatabase {
            return AppDatabase.getInstance(application)
        }

        // --- CoinInfoDao ---
        @Provides
        @ApplicationScope
        fun provideCoinInfoDao(database: AppDatabase): CoinInfoDao {
            return database.coinPriceInfoDao()
        }

        // --- ApiFactory ---
        @Provides
        @ApplicationScope
        fun provideApiFactory(): ApiFactory {
            return ApiFactory
        }

        // --- ApiService ---
        @Provides
        @ApplicationScope
        fun provideApiService(): ApiService {
            return ApiFactory.apiService
        }
    }


}