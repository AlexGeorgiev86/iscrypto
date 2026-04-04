package com.alex.iscrypto.util

import java.io.IOException

fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "Couldn't load data. Check your connection."
    else -> "Something went wrong. Please try again."
}