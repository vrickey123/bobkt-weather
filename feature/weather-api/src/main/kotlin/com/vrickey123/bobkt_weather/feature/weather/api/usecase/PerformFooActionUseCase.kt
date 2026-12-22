package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import javax.inject.Inject

/**
 * Thin business logic interactor following Return Zero Use-Case Design Rule (DD1).
 * Pure Kotlin: zero Android, Room, or Network imports.
 */
class PerformFooActionUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(
        itemId: String,
        kind: FooActionKind,
        payload: String? = null
    ): Result<Unit, DataError.Network> {
        when (kind) {
            FooActionKind.COMMENT -> {
                require(!payload.isNullOrBlank()) { "Comment body cannot be blank" }
                require(payload.length <= 500) { "Comment exceeds maximum 500 characters" }
            }
            FooActionKind.LIKE,
            FooActionKind.UNLIKE -> Unit
        }

        return weatherRepository.performAction(itemId, kind, payload)
    }
}
