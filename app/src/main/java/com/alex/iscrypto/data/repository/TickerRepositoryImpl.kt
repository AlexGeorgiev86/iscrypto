package com.alex.iscrypto.data.repository

import com.alex.iscrypto.data.local.TickerDao
import com.alex.iscrypto.data.mapper.toEntity
import com.alex.iscrypto.data.model.TickerEntity
import com.alex.iscrypto.data.remote.BinanceApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TickerRepositoryImpl @Inject constructor(
    private val api: BinanceApi,
    private val dao: TickerDao
) : TickerRepository {

    override fun collectTickers(): Flow<List<TickerEntity>> = dao.collectAll()

    override suspend fun getTickerBySymbol(symbol: String): TickerEntity? =
        dao.getBySymbol(symbol)

    override suspend fun refresh() {
        val tickers = api.getTickers().map { it.toEntity() }
        dao.replaceAll(tickers)
    }
}