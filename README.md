# bobkt-weather

<img src="assets/weather-app-screenshot.png" width="300" alt="Weather App Screenshot" />

Android Jetpack Compose Weather application scaffolded with [bobkt-compose-agent-skills](agents/skills/bobkt-compose-agent-skills/README.md).

## Features
- **Architecture**: 6-layer offline-first clean architecture (`:app`, `:feature:weather-list`, `:feature:weather-data`, `:feature:weather-api`, `:core:network`, `:core:database`, `:core:design-system`, `:core:ui`, `:core:utils`, `:core:outbox-dispatcher`).
- **Data Flow**: Stale-while-revalidate pattern using Room L2 cache + Open-Meteo REST API.
- **UI**: Jetpack Compose screen with Material 3 design tokens displaying location, last updated time, current weather card (temperature & wind speed), and a horizontally scrollable hourly forecast list.

## Reports & Documentation
- 📊 **[Scaffolding Token Usage & Efficiency Report](SCAFFOLDING_TOKEN_REPORT.md)**: Token consumption, financial cost analysis ($0.568 USD vs $2.685 USD unconstrained), and prompt turn metrics.
- 🛠️ **[bobkt-compose-agent-skills Agent Skills & Templates](agents/skills/bobkt-compose-agent-skills/README.md)**: Agent skills catalog and scaffolding prompt recipes.
