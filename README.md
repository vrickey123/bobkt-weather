# bobkt-weather

<img src="assets/weather-app-screenshot.jpg" width="300" alt="Weather App Screenshot" />

Demo Android Jetpack Compose Weather application built to exercise the clean architecture [bobkt-compose-agent-skills](https://github.com/vrickey123/bobkt-compose-agent-skills)
towards the goal of reducing architectural drift and token spend; see [Scaffolding Token Usage & Efficiency Report](SCAFFOLDING_TOKEN_REPORT.md).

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
- **[Open-Meteo](https://github.com/open-meteo/open-meteo)**: Weather forecast REST API providing current, hourly, and daily meteorological data.
- **[Weather Icons](https://github.com/erikflowers/weather-icons)**: Vector weather icons mapped from WMO weather codes.

## Reports & Documentation
- 📊 **[Scaffolding Token Usage & Efficiency Report](SCAFFOLDING_TOKEN_REPORT.md)**: Token consumption, financial cost analysis, and prompt turn metrics.
- 🛠️ **[bobkt-compose-agent-skills Agent Skills & Templates](agents/skills/bobkt-compose-agent-skills/README.md)**: Local skill catalog and scaffolding prompt recipes.

## License
Licensed under the Apache License, Version 2.0. See [LICENSE.md](LICENSE.md) for details.
