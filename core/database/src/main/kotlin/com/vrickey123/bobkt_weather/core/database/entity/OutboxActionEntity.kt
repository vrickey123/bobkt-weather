package com.vrickey123.bobkt_weather.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "outbox_actions",
    indices = [Index(value = ["itemId"])]
)
data class OutboxActionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val itemId: String,
    val kind: String,
    val payload: String? = null,
    val state: String = "PENDING",
    val createdAt: Long = System.currentTimeMillis()
)
