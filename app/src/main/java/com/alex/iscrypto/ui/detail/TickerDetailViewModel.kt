package com.alex.iscrypto.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alex.iscrypto.R
import com.alex.iscrypto.data.repository.TickerRepository
import com.alex.iscrypto.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TickerDetailViewModel @Inject constructor(
    private val repository: TickerRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val symbol: String = checkNotNull(savedStateHandle["symbol"])

    private val _uiState = MutableStateFlow(TickerDetailUiState())
    val uiState: StateFlow<TickerDetailUiState> = _uiState.asStateFlow()

    init {
        loadTicker()
    }

    private fun loadTicker() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val ticker = repository.getTickerBySymbol(symbol)
                _uiState.update { it.copy(ticker = ticker, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    error = UiText.StringResource(R.string.error_generic),
                    isLoading = false
                ) }
            }
        }
    }
}