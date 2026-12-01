package com.vrickey123.bobkt_weather.core.database

import androidx.room.RoomDatabase
import androidx.room.withTransaction
import javax.inject.Inject

fun interface TransactionRunner {
    suspend operator fun invoke(block: suspend () -> Unit)
}

class RoomTransactionRunner @Inject constructor(
    private val db: RoomDatabase
) : TransactionRunner {
    override suspend operator fun invoke(block: suspend () -> Unit) {
        db.withTransaction { block() }
    }
}
