package com.eminokumus.tradeflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.eminokumus.tradeflow.data.local.dao.BalanceDao
import com.eminokumus.tradeflow.data.local.dao.OrderDao
import com.eminokumus.tradeflow.data.local.entity.BalanceEntity
import com.eminokumus.tradeflow.data.local.entity.OrderEntity

/** Room database: the USDT balance and executed orders. */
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
