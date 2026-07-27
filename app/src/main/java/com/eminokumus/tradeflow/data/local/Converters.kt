package com.eminokumus.tradeflow.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal

/**
 * Stores [BigDecimal] as its exact plain-string form (Room can't persist it natively).
 * [BigDecimal.toPlainString] avoids scientific notation so DB values round-trip exactly.
 */
class Converters {

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.let(::BigDecimal)
}
