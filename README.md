# bobkt-weather

<img src="assets/weather-app-screenshot.jpg" width="300" alt="Weather App Screenshot" />

An **AI-generated** Android Jetpack Compose Weather app built using **custom clean-architecture agent skills** ([bobkt-compose-agent-skills](https://github.com/vrickey123/bobkt-compose-agent-skills)) to **reduce architectural drift** and **token spend**. See the [Scaffolding Token Usage & Efficiency Report](SCAFFOLDING_TOKEN_REPORT.md) for metrics.

## Features
- **Architecture**: 6-layer offline-first clean architecture (`:app`, `:feature:weather-list`, `:feature:weather-data`, `:feature:weather-api`, `:core:network`, `:core:database`, `:core:design-system`, `:core:ui`, `:core:utils`, `:core:outbox-dispatcher`).
- **Data Flow**: Offline-first L1 `StateFlow` + Room L2 cache with pull-to-refresh and Open-Meteo REST API integration.
- **UI**: Jetpack Compose screen with Material 3 design tokens displaying Current, Hourly, and Daily weather forecasts.

## Project Structure

```
project-root/
├── app/                      # MainActivity, MainApplication
├── feature/                  # Weather Feature Modules
│   ├── weather-list/         # WeatherListScreen, WeatherListViewModel, WeatherCodeMapper
│   ├── weather-data/         # OfflineFirstWeatherRepository, WeatherMapper, DataModule
│   └── weather-api/          # Forecast, Coordinates, WeatherRepository, UseCases
└── core/                     # Core Platform Infrastructure
    ├── outbox-dispatcher/    # OutboxDispatcher, SyncWorker
    ├── network/              # RemoteDataSource, NetworkForecast, NetworkObserver
    ├── database/             # AppDatabase, ForecastDao, OutboxActionDao, ForecastEntity
    ├── ui/                   # CurrentWeatherCard, HourlyWeatherRow, DailyWeatherRow, Weather Icons
    ├── design-system/        # AppTheme, Material 3 color schemes
    └── utils/                # Result, DataError
```

## Open Source Libraries Used
- **[bobkt-compose-agent-skills](https://github.com/vrickey123/bobkt-compose-agent-skills)**: Clean-architecture AI agent skill catalog, modular code templates, and scaffolding prompt recipes.
- **[Open-Meteo](https://github.com/open-meteo/open-meteo)**: Weather forecast REST API providing current, hourly, and daily meteorological data.
- **[Weather Icons](https://github.com/erikflowers/weather-icons)**: Vector weather icons mapped from WMO weather codes.

## Reports
- 📊 **[Scaffolding Token Usage & Efficiency Report](SCAFFOLDING_TOKEN_REPORT.md)**: Token consumption, financial cost analysis, and prompt turn metrics.

## License
Licensed under the Apache License, Version 2.0. See [LICENSE.md](LICENSE.md) for details.
