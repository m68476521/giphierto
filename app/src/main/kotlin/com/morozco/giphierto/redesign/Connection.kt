package com.morozco.giphierto.redesign

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** The default network as the redesign needs it: is there one, and is it metered (data saver). */
internal data class Connection(
    val online: Boolean,
    val metered: Boolean,
)

/** Follows the default network; callbacks arrive off the main thread, which snapshot state allows. */
@Composable
internal fun rememberConnection(): Connection {
    val context = LocalContext.current
    val connectivity = remember { context.getSystemService(ConnectivityManager::class.java) }
    var connection by remember {
        mutableStateOf(
            Connection(
                online = connectivity?.activeNetwork != null,
                metered = connectivity?.isActiveNetworkMetered ?: false,
            ),
        )
    }
    DisposableEffect(connectivity) {
        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    connection = connection.copy(online = true)
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    capabilities: NetworkCapabilities,
                ) {
                    val metered = !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
                    connection = Connection(online = true, metered = metered)
                }

                override fun onLost(network: Network) {
                    // Losing the default network while switching (Wi-Fi → mobile) is followed by onAvailable.
                    connection =
                        Connection(
                            online = connectivity?.activeNetwork != null,
                            metered = connectivity?.isActiveNetworkMetered ?: false,
                        )
                }
            }
        connectivity?.registerDefaultNetworkCallback(callback)
        onDispose { connectivity?.unregisterNetworkCallback(callback) }
    }
    return connection
}
