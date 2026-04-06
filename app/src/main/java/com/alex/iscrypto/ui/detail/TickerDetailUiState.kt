package com.alex.iscrypto.ui.detail

import com.alex.iscrypto.data.model.TickerEntity
import com.alex.iscrypto.util.UiText

data class TickerDetailUiState(
    val ticker: TickerEntity? = null,
    val isLoading: Boolean = true,
    val error: UiText? = null
)