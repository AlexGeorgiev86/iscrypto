package com.alex.iscrypto.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alex.iscrypto.data.model.TickerEntity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.alex.iscrypto.R
import com.alex.iscrypto.util.formatPercent
import com.alex.iscrypto.util.formatPrice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TickerDetailScreen(
    onBack: () -> Unit,
    viewModel: TickerDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.ticker?.symbol ?: stringResource(R.string.detail)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.loading))
                }
            }

            uiState.ticker != null -> {
                uiState.ticker?.let { ticker ->
                    TickerDetailContent(
                        ticker = ticker,
                        modifier = Modifier.padding(padding)
                    )
                }
            }

            else -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.ticker_not_found))
                }
            }
        }
    }
}

@Composable
private fun TickerDetailContent(
    ticker: TickerEntity,
    modifier: Modifier = Modifier
) {
    val fields = remember(ticker) {
        listOf(
            "Symbol" to ticker.symbol,
            "Price change" to ticker.priceChange.formatPrice(),
            "Price change percent" to ticker.priceChangePercent.formatPercent(),
            "Weighted avg price" to ticker.weightedAvgPrice.formatPrice(),
            "Prev close price" to ticker.prevClosePrice.formatPrice(),
            "Last price" to ticker.lastPrice.formatPrice(),
            "Last qty" to ticker.lastQty.formatPrice(),
            "Bid price" to ticker.bidPrice.formatPrice(),
            "Bid qty" to ticker.bidQty.formatPrice(),
            "Ask price" to ticker.askPrice.formatPrice(),
            "Ask qty" to ticker.askQty.formatPrice(),
            "Open price" to ticker.openPrice.formatPrice(),
            "High price" to ticker.highPrice.formatPrice(),
            "Low price" to ticker.lowPrice.formatPrice(),
            "Volume" to ticker.volume.formatPrice(),
            "Quote volume" to ticker.quoteVolume.formatPrice(),
            "Open time" to ticker.openTime.toString(),
            "Close time" to ticker.closeTime.toString(),
            "First ID" to ticker.firstId.toString(),
            "Last ID" to ticker.lastId.toString(),
            "Count" to ticker.count.toString()
        )
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(fields) { (label, value) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            HorizontalDivider()
        }
    }
}