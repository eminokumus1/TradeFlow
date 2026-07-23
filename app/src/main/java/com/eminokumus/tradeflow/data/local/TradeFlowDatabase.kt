package com.eminokumus.tradeflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.eminokumus.tradeflow.data.local.dao.BalanceDao
import com.eminokumus.tradeflow.data.local.dao.OrderDao
import com.eminokumus.tradeflow.data.local.entity.BalanceEntity
import com.eminokumus.tradeflow.data.local.entity.OrderEntity

/**
 * Room database: the USDT balance and executed orders.
 *
 * Price ticks are intentionally **not** stored here — they stay in RAM/StateFlow to avoid hammering
 * disk with high-frequency writes (a core requirement of the brief).
 *
 * `exportSchema = false` keeps the sample lean; a production app would export schemas to VCS and
 * ship migrations. The initial $10,000 balance is seeded via a `RoomDatabase.Callback` at build
 * time (see `DatabaseModule`).
 */
@Database(
    entities = [BalanceEntity::class, OrderEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class TradeFlowDatabase : RoomDatabase() {

    abstract fun balanceDao(): BalanceDao
    abstract fun orderDao(): OrderDao

    companion object {
        const val NAME = "tradeflow.db"
    }
}
