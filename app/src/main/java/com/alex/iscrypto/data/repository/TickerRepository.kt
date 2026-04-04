package com.alex.iscrypto.data.repository

import com.alex.iscrypto.data.model.TickerEntity
import kotlinx.coroutines.flow.Flow

interface TickerRepository {
    fun collectTickers(): Flow<List<TickerEntity>>
    suspend fun getTickerBySymbol(symbol: String): TickerEntity?
    suspend fun refresh()
}