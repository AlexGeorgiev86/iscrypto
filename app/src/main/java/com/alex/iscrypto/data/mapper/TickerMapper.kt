package com.alex.iscrypto.data.mapper

import com.alex.iscrypto.data.model.TickerDto
import com.alex.iscrypto.data.model.TickerEntity

fun TickerDto.toEntity() = TickerEntity(
    symbol = symbol,
    priceChange = priceChange,
    priceChangePercent = priceChangePercent,
    weightedAvgPrice = weightedAvgPrice,
    prevClosePrice = prevClosePrice,
    lastPrice = lastPrice,
    lastQty = lastQty,
    bidPrice = bidPrice,
    bidQty = bidQty,
    askPrice = askPrice,
    askQty = askQty,
    openPrice = openPrice,
    highPrice = highPrice,
    lowPrice = lowPrice,
    volume = volume,
    quoteVolume = quoteVolume,
    openTime = openTime,
    closeTime = closeTime,
    firstId = firstId,
    lastId = lastId,
    count = count
)