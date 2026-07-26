package com.eminokumus.tradeflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.eminokumus.tradeflow.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    /** Reactive order history, newest first — drives the portfolio list. */
    @Query("SELECT * FROM orders ORDER BY timestampMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(order: OrderEntity): Long

    @Query("DELETE FROM orders")
    suspend fun deleteAll()
}
