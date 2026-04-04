package com.alex.iscrypto.ui.detail

import com.alex.iscrypto.data.model.TickerEntity

data class TickerDetailUiState(
    val ticker: TickerEntity? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)