package com.eminokumus.tradeflow.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.eminokumus.tradeflow.data.local.TradeFlowDatabase
import com.eminokumus.tradeflow.data.local.dao.BalanceDao
import com.eminokumus.tradeflow.data.local.dao.OrderDao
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
    fun provideDatabase(@ApplicationContext context: Context): TradeFlowDatabase =
        Room.databaseBuilder(context, TradeFlowDatabase::class.java, TradeFlowDatabase.NAME)
            .addCallback(SeedCallback)
            .build()

    @Provides
    fun provideBalanceDao(database: TradeFlowDatabase): BalanceDao = database.balanceDao()

    @Provides
    fun provideOrderDao(database: TradeFlowDatabase): OrderDao = database.orderDao()

    /**
     * Seeds the starting $10,000 USDT balance exactly once, on first database creation. Uses raw
     * SQL so no DAO/coroutine is needed inside the callback; the value is written as text to match
     * the [BigDecimal] TypeConverter's storage format.
     */
    private object SeedCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            db.execSQL("INSERT INTO balance (id, usdt) VALUES (1, '10000')")
        }
    }
}
