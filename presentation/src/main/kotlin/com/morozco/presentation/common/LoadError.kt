package com.morozco.presentation.common

import java.io.IOException

/** Why a screen's first load failed: offline gets its own copy and icon. */
enum class LoadError {
    OFFLINE,
    GENERIC,
    ;

    companion object {
        fun from(error: Throwable): LoadError = if (error is IOException) OFFLINE else GENERIC
    }
}
