package com.alex.iscrypto.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.alex.iscrypto.data.model.TickerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TickerDao {

    @Query("SELECT * FROM tickers")
    fun collectAll(): Flow<List<TickerEntity>>

    @Query("SELECT * FROM tickers WHERE symbol = :symbol")
    suspend fun getBySymbol(symbol: String): TickerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tickers: List<TickerEntity>)

    @Query("DELETE FROM tickers")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(tickers: List<TickerEntity>) {
        deleteAll()
        insertAll(tickers)
    }
}