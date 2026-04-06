package com.alex.iscrypto.util

import android.content.Context
import androidx.annotation.StringRes

sealed class UiText {
    data class StringResource(@StringRes val resId: Int) : UiText()
    data class DynamicString(val value: String) : UiText()

    fun asString(context: Context): String = when (this) {
        is StringResource -> context.getString(resId)
        is DynamicString -> value
    }
}