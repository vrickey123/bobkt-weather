package com.vrickey123.bobkt_weather.core.database.di

import android.content.Context
import androidx.room.Room
import com.vrickey123.bobkt_weather.core.database.AppDatabase
import com.vrickey123.bobkt_weather.core.database.dao.ForecastDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseHiltModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "weatherApp-appdatabase.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideForecastDao(database: AppDatabase): ForecastDao = database.forecastDao()
}
