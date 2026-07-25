package com.eminokumus.tradeflow.data.mapper

import com.eminokumus.tradeflow.data.local.entity.OrderEntity
import com.eminokumus.tradeflow.domain.model.Amount
import com.eminokumus.tradeflow.domain.model.CoinSymbol
import com.eminokumus.tradeflow.domain.model.Order

/** Room entity -> domain. */
fun OrderEntity.toDomain(): Order = Order(
    id = id,
    symbol = CoinSymbol(symbol),
    quantity = quantity,
    price = price,
    totalCost = Amount(totalCost),
    timestampMillis = timestampMillis,
)

/** Domain -> Room entity (id defaults to 0 so Room auto-generates it on insert). */
fun Order.toEntity(): OrderEntity = OrderEntity(
    id = id,
    symbol = symbol.value,
    quantity = quantity,
    price = price,
    totalCost = totalCost.value,
    timestampMillis = timestampMillis,
)
