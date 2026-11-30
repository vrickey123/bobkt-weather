package com.example.core.network.client

import com.example.core.network.model.NetworkDetail
import com.example.core.network.model.NetworkForecast
import com.example.core.network.model.NetworkItem
import com.example.core.network.model.NetworkItemsPage
import com.example.core.network.model.NetworkOutboxActionRequest
import com.example.core.network.model.NetworkOutboxActionResponse

/**
 * Public interface for cross-feature network calls.
 */
interface RemoteDataSource {
    suspend fun getItems(cursor: String? = null, limit: Int = 20): NetworkItemsPage
    suspend fun getItemDetail(itemId: String): NetworkItem
    suspend fun getDetail(itemId: String): NetworkDetail
    suspend fun performAction(
        itemId: String,
        actionId: String,
        action: NetworkOutboxActionRequest
    ): NetworkOutboxActionResponse

    suspend fun getForecast(lat: Double, long: Double): NetworkForecast
}
