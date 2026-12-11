package com.morozco.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/**
 * Connectivity as the app root sees it. [retryRequests] counts taps on the "Connection lost · Retry" snackbar
 * (mocks/11-states.svg); screens retry what failed when it changes or when [online] comes back.
 */
@Immutable
data class NetworkStatus(
    val online: Boolean = true,
    val retryRequests: Int = 0,
)

val LocalNetworkStatus = compositionLocalOf { NetworkStatus() }

/**
 * Calls [onRetry] when the network comes back or the user taps Retry, if the screen [hasError]. Nothing happens on
 * first composition: a screen opened while online retries through its own error state.
 */
@Composable
internal fun RetryWhenBackOnline(
    hasError: Boolean,
    onRetry: () -> Unit,
) {
    val status = LocalNetworkStatus.current
    val currentHasError by rememberUpdatedState(hasError)
    val currentOnRetry by rememberUpdatedState(onRetry)
    val previous = remember { arrayOf(status) }
    LaunchedEffect(status) {
        val before = previous[0]
        previous[0] = status
        val reconnected = !before.online && status.online
        val retryTapped = status.retryRequests != before.retryRequests
        if ((reconnected || retryTapped) && currentHasError) currentOnRetry()
    }
}
