package com.vrickey123.bobkt_weather.core.outbox

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface OutboxDispatcher {
    fun kick()
}

class WorkManagerOutboxDispatcher @Inject constructor(
    @ApplicationContext private val context: Context
) : OutboxDispatcher {
    override fun kick() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val work = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork("sync", ExistingWorkPolicy.KEEP, work)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object OutboxHiltModule {
    @Provides
    @Singleton
    fun provideOutboxDispatcher(
        @ApplicationContext context: Context
    ): OutboxDispatcher = WorkManagerOutboxDispatcher(context)
}
