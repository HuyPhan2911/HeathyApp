package com.example.fitapp.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectivityObserver @Inject constructor(
    @ApplicationContext private val context: Context
) {
    enum class Status {
        AVAILABLE,
        UNAVAILABLE
    }

    fun observe(): Flow<Status> = callbackFlow {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(Status.AVAILABLE)
            }

            override fun onLost(network: Network) {
                trySend(currentStatus(connectivityManager))
            }

            override fun onUnavailable() {
                trySend(Status.UNAVAILABLE)
            }
        }

        trySend(currentStatus(connectivityManager))
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

    fun isConnected(): Boolean {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        return currentStatus(connectivityManager) == Status.AVAILABLE
    }

    private fun currentStatus(connectivityManager: ConnectivityManager): Status {
        val network = connectivityManager.activeNetwork ?: return Status.UNAVAILABLE
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        return if (capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true) {
            Status.AVAILABLE
        } else {
            Status.UNAVAILABLE
        }
    }
}
