package com.alex.iscrypto.util

import com.alex.iscrypto.R
import java.io.IOException

fun Throwable.toUserMessage(): UiText = when (this) {
    is IOException -> UiText.StringResource(R.string.error_no_connection)
    else -> UiText.StringResource(R.string.error_generic)
}

fun String.formatPrice(): String =
    this.toBigDecimalOrNull()
        ?.stripTrailingZeros()
        ?.toPlainString() ?: this

fun String.formatPercent(): String =
    this.toBigDecimalOrNull()
        ?.let { "%.2f%%".format(it) } ?: this