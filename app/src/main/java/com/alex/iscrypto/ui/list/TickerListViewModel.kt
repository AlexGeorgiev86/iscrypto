package com.alex.iscrypto.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alex.iscrypto.R
import com.alex.iscrypto.data.repository.TickerRepository
import com.alex.iscrypto.util.NetworkMonitor
import com.alex.iscrypto.util.UiText
import com.alex.iscrypto.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class TickerListViewModel @Inject constructor(
    private val repository: TickerRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(TickerListUiState(isLoading = true))
    val uiState: StateFlow<TickerListUiState> = _uiState.asStateFlow()

    init {
        collectTickersFromCache()
        observeNetwork()
    }

    private fun collectTickersFromCache() {
        repository.collectTickers()
            .onEach { tickers ->
                _uiState.update { it.copy(tickers = tickers, isLoading = false) }
            }
            .catch { e ->
                _uiState.update { it.copy(error = e.toUserMessage(), isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeNetwork() {
        networkMonitor.isOnline
            .onEach { isOnline ->
                _uiState.update { it.copy(isOffline = !isOnline) }
                if (isOnline) {
                    refresh()
                }
            }
            .launchIn(viewModelScope)
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            try {
                repository.refresh()
            } catch (e: IOException) {
                delay(300L)
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        isLoading = false,
                        error = if (it.tickers.isEmpty())
                            UiText.StringResource(R.string.error_no_connection)
                        else
                            UiText.StringResource(R.string.error_refresh_failed)
                    )
                }
                return@launch
            } catch (e: Exception) {
                delay(300L)
                _uiState.update { it.copy(
                    isRefreshing = false,
                    isLoading = false,
                    error = UiText.StringResource(R.string.error_generic)
                ) }
                return@launch
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}