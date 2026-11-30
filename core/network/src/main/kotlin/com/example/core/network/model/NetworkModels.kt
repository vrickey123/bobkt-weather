package com.example.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class NetworkItem(
    val id: String,
    val title: String = "",
    val content: String = ""
)

@Serializable
data class NetworkItemsPage(
    val items: List<NetworkItem> = emptyList(),
    val nextCursor: String? = null
)

@Serializable
data class NetworkDetail(
    val id: String,
    val title: String = "",
    val body: String = ""
)

@Serializable
data class NetworkOutboxActionRequest(
    val actionId: String,
    val kind: String,
    val payload: String? = null
)

@Serializable
data class NetworkOutboxActionResponse(
    val success: Boolean = true
)
