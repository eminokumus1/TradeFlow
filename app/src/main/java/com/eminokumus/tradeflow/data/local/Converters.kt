package com.eminokumus.tradeflow.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal

/**
 * Room can't persist [BigDecimal] natively, so we store it as its exact plain-string form.
 *
 * [BigDecimal.toPlainString] is used deliberately over `toString()` to avoid scientific notation
 * (e.g. `"0.00000001"` rather than `"1E-8"`), keeping DB values exactly round-trippable and
 * human-readable.
 */
class Converters {

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.let(::BigDecimal)
}
