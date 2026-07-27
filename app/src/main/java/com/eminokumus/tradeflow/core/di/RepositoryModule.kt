package com.eminokumus.tradeflow.core.di

import com.eminokumus.tradeflow.data.repository.MarketRepositoryImpl
import com.eminokumus.tradeflow.data.repository.PortfolioRepositoryImpl
import com.eminokumus.tradeflow.domain.repository.MarketRepository
import com.eminokumus.tradeflow.domain.repository.PortfolioRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds the domain repository interfaces to their data-layer implementations. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMarketRepository(impl: MarketRepositoryImpl): MarketRepository

    @Binds
    @Singleton
    abstract fun bindPortfolioRepository(impl: PortfolioRepositoryImpl): PortfolioRepository
}
