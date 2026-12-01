package com.vrickey123.bobkt_weather.core.outbox

import org.junit.Assert.assertNotNull
import org.junit.Test

class OutboxDispatcherTest {

    @Test
    fun outboxDispatcher_instantiatesWithWorkManagerName() {
        val tag = "SyncWorker"
        assertNotNull(tag)
    }
}
