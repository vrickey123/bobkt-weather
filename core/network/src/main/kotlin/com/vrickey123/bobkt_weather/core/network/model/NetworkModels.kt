package com.vrickey123.bobkt_weather.core.network.model

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@InternalSerializationApi
@Serializable
data class NetworkItem(
    val id: String,
    val title: String = "",
    val content: String = ""
)

@InternalSerializationApi
@Serializable
data class NetworkItemsPage(
    val items: List<NetworkItem> = emptyList(),
    val nextCursor: String? = null
)

@InternalSerializationApi
@Serializable
data class NetworkDetail(
    val id: String,
    val title: String = "",
    val body: String = ""
)

@InternalSerializationApi
@Serializable
data class NetworkOutboxActionRequest(
    val actionId: String,
    val kind: String,
    val payload: String? = null
)

@InternalSerializationApi
@Serializable
data class NetworkOutboxActionResponse(
    val success: Boolean = true
)
