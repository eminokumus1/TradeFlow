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

/**
 * Binds the domain repository interfaces to their data-layer implementations.
 *
 * `@Binds` in an abstract module is preferred over `@Provides` for interface→impl wiring: it
 * generates no factory code (Hilt just returns the injected impl), so it's leaner. This is the
 * seam that lets use cases and tests depend on the interface, not the concrete class.
 */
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
