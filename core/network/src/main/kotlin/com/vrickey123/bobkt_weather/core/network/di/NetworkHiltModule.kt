package com.vrickey123.bobkt_weather.core.network.di

import android.content.Context
import com.vrickey123.bobkt_weather.core.network.auth.AuthTokenManager
import com.vrickey123.bobkt_weather.core.network.auth.DefaultAuthTokenManager
import com.vrickey123.bobkt_weather.core.network.client.RemoteDataSource
import com.vrickey123.bobkt_weather.core.network.client.RetrofitRemoteDataSource
import com.vrickey123.bobkt_weather.core.network.interceptor.AuthTokenInterceptor
import com.vrickey123.bobkt_weather.core.network.interceptor.RetryInterceptor
import com.vrickey123.bobkt_weather.core.network.interceptor.TokenAuthenticator
import com.vrickey123.bobkt_weather.core.network.observer.DefaultNetworkObserver
import com.vrickey123.bobkt_weather.core.network.observer.NetworkObserver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkHiltModule {

    @Provides
    @Singleton
    fun provideAuthTokenManager(): AuthTokenManager =
        DefaultAuthTokenManager()

    @Provides
    @Singleton
    fun provideAuthTokenInterceptor(
        authTokenManager: AuthTokenManager,
    ): AuthTokenInterceptor =
        AuthTokenInterceptor { authTokenManager.getToken() }

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        authTokenManager: AuthTokenManager,
    ): TokenAuthenticator =
        TokenAuthenticator(authTokenManager)

    /**
     * Exposes the shared [OkHttpClient] in [SingletonComponent]; `:core:network` declares
     * `api(libs.okhttp)` so Hilt's generated `SingletonC` in `:app` and Coil image loaders resolve it.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        authTokenInterceptor: AuthTokenInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient {
        val cacheDir = File(context.cacheDir, "https")
        val httpCache = Cache(cacheDir, maxSize = 50L * 1024 * 1024)
        return OkHttpClient.Builder()
            .cache(httpCache)
            .addInterceptor(authTokenInterceptor)
            .addInterceptor(RetryInterceptor(maxAttempts = 3))
            .authenticator(tokenAuthenticator)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofitRetrofitRemoteDataSource(
        client: OkHttpClient,
    ): RetrofitRemoteDataSource {
        val networkJson = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(
                networkJson.asConverterFactory("application/json".toMediaType()),
            )
            .build()
        
        return RetrofitRemoteDataSource(retrofit, networkJson)
    }

    @Provides
    @Singleton
    fun provideRemoteDataSource(
        impl: RetrofitRemoteDataSource,
    ): RemoteDataSource = impl

    @Provides
    @Singleton
    fun provideNetworkObserver(
        @ApplicationContext context: Context,
    ): NetworkObserver = DefaultNetworkObserver(context)
}