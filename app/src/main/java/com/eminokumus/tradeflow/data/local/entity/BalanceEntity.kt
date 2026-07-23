package com.eminokumus.tradeflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

/**
 * Single-row table holding the user's USDT balance.
 *
 * The primary key is fixed to [SINGLETON_ID] so there is always exactly one balance row — writes
 * target `id = 1`, and there's no way to accidentally create a second wallet.
 */
@Entity(tableName = "balance")
data class BalanceEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val usdt: BigDecimal,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
