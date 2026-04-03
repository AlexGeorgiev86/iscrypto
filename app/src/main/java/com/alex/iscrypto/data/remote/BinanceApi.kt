package com.alex.iscrypto.data.remote

import com.alex.iscrypto.data.model.TickerDto
import retrofit2.http.GET

interface BinanceApi {

    @GET("api/v3/ticker/24hr")
    suspend fun getTickers(): List<TickerDto>
}