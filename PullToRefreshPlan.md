# Feature Plan: Pull-to-Refresh in Weather List

This document outlines the architectural plan to add Material 3 Pull-to-Refresh functionality to `WeatherListScreen` and wire it up to a new `RefreshForecastUseCase`.

## 1. Domain UseCase (`:feature:weather-api`)
**`RefreshForecastUseCase.kt`**
- Create a new UseCase that injects `WeatherRepository`.
- `suspend operator fun invoke(latitude: Double, longitude: Double)`
- Delegates directly to `weatherRepository.refreshForecast(latitude, longitude)`.

## 2. Presentation ViewModel (`:feature:weather-list`)
**`WeatherListViewModel.kt`**
- Inject `RefreshForecastUseCase`.
- Expose a `val isRefreshing: StateFlow<Boolean>`.
- Add `fun onRefresh(latitude: Double, longitude: Double)` that:
  1. Sets `isRefreshing.value = true`.
  2. Wraps the UseCase execution in a `try/catch` or `catchDomainError`.
  3. Uses a `finally` block to set `isRefreshing.value = false`.

## 3. UI Composition (`:feature:weather-list`)
**`WeatherListScreen.kt`**
- Collect the `isRefreshing` state in `WeatherListRoute`.
- Pass `isRefreshing: Boolean` and `onRefresh: () -> Unit` into `WeatherListScreen`.
- Wrap the main `WeatherContent` structure (or its scrolling Lazy container) in `androidx.compose.material3.pulltorefresh.PullToRefreshBox`.
  - Pass `isRefreshing = isRefreshing` and `onRefresh = onRefresh`.

## 4. UI Tests (`:feature:weather-list`)
**`WeatherListViewModelTest.kt`**
- Add a test verifying `isRefreshing` toggles from `false -> true -> false` during `onRefresh()`.
- Add a test verifying exceptions thrown during `onRefresh()` do not crash the ViewModel and correctly reset `isRefreshing`.
