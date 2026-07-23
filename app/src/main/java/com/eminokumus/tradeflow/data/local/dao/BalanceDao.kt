package com.eminokumus.tradeflow.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

/**
 * DAO for the single-row balance table. Queries target `id = 1` directly (see
 * `BalanceEntity.SINGLETON_ID`) since there is only ever one balance row.
 */
@Dao
interface BalanceDao {

    /** Reactive balance — re-emits whenever the balance row changes (e.g. after a buy). */
    @Query("SELECT usdt FROM balance WHERE id = 1")
    fun observeBalance(): Flow<BigDecimal?>

    /** One-shot read, used for pre-trade fund validation inside a transaction. */
    @Query("SELECT usdt FROM balance WHERE id = 1")
    suspend fun getBalance(): BigDecimal?

    @Query("UPDATE balance SET usdt = :newBalance WHERE id = 1")
    suspend fun updateBalance(newBalance: BigDecimal)
}
