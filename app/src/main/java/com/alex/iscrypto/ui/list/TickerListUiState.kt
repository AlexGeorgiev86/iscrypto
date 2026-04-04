package com.alex.iscrypto.ui.list

import com.alex.iscrypto.data.model.TickerEntity

data class TickerListUiState(
    val tickers: List<TickerEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val error: String? = null
)
