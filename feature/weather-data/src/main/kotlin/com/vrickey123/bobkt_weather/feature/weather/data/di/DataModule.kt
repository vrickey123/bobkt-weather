package com.vrickey123.bobkt_weather.feature.weather.data.di

import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeathersRepository
import com.vrickey123.bobkt_weather.feature.weather.data.repository.OfflineFirstWeathersRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindWeathersRepository(
        impl: OfflineFirstWeathersRepository
    ): WeathersRepository
}
