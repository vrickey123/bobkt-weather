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
├── app/                      # MainActivity, MainApplication, AppNav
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

### Key Metrics Overview

| Metric Category | Complete Session Measurement | Unconstrained LLM Estimate (Baseline) | Efficiency Factor / Savings |
| :--- | :---: | :---: | :---: |
| **User Prompts to Complete** | **31 prompts** *(16 for Tests & Rules)* | **85 – 135 prompts** | **~3.5x faster completion** |
| **Main Agent Conversation Turns** | **31 turns** | **90 – 140 turns** | **~3.5x fewer turns** |
| **Estimated Total Cost (USD)** | **~$1.016 USD** | **~$4.520 USD** | **~77.5% Cost Savings** |
| **Model Generation Tokens** *(Code & Reasoning)* | **~22,950 tokens** | **~160,000 – 255,000 tokens** | **~3x – 5x lower** |
| **Ingested Context Tokens** *(Logs, Reads, Diffs)* | **~224,000 tokens** | **~900,000 – 1,600,000 tokens** | **~75% Token Savings** |
| **Gradle Builds & Test Runs Executed** | **21 builds / test passes** | **60 – 90 test iterations** | **~80% fewer build iterations** |
| **Scaffolded File Count** | **48 files** *(13 test classes)* | **48 files** | **100% Structural Consistency** |

## License
Licensed under the Apache License, Version 2.0. See [LICENSE.md](LICENSE.md) for details.
