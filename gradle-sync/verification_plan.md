# Bottom-Up Compilation & Verification Plan for Weather

### Prerequisites (Clears Kotlin DSL & Accessor Red Lines):
1. Ensure `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` is at the top of `settings.gradle.kts`.
2. Ensure root `build.gradle.kts` declares all subproject plugins with `apply false`.
3. Ensure `gradle/libs.versions.toml` defines all required plugins and dependencies.
4. Ensure `gradle.properties` includes `kotlin.jvm.target.validation.mode=warning` and `android.disallowKotlinSourceSets=false`.
5. In Android Studio: Click the **"Sync Project with Gradle Files" elephant icon** (or run `./gradlew tasks`).

### AGP 9.x+ Compatibility Notes:
- **Built-in Kotlin Support**: In AGP 9.x+, Android modules (`com.android.library` / `com.android.application`) have native Kotlin support. Do NOT apply `alias(libs.plugins.kotlin.android)` in Android library submodules to prevent extension name collisions. Pure Kotlin JVM modules (`:core:utils`, `:core:model`, `:feature:*-api`) continue applying `alias(libs.plugins.kotlin.jvm)`.
- **Hilt KSP-First Compilation**: Library submodules process Hilt annotations via `ksp(libs.hilt.compiler)` and `implementation(libs.hilt.android)` without applying `alias(libs.plugins.hilt)`.
- **Kotlin & Java Compatibility**: Per official Android requirements (developer.android.com/build/kotlin-support), AGP 9.x+ requires Kotlin 2.3+. When running Gradle daemons on Java 25+, `kotlin.jvm.target.validation.mode=warning` is configured in `gradle.properties` to suppress bytecode target mismatch warnings.
- **KSP SourceSets**: Under AGP 9.x+, `android.disallowKotlinSourceSets=false` is configured in `gradle.properties` to allow KSP to configure sourceSets.
- **Legacy Variant API Removed**: AGP 9 completely removed `android.enableLegacyVariantApi`. Do NOT set this flag as it causes an `EvalIssueException`.

1. Compile Core Foundation Modules:
   ./gradlew :core:utils:compileKotlin
   ./gradlew :core:model:compileKotlin
   ./gradlew :core:network:compileDebugKotlin
   ./gradlew :core:database:compileDebugKotlin
   ./gradlew :core:outbox-dispatcher:compileDebugKotlin
   ./gradlew :core:ui:compileDebugKotlin

2. Compile Feature-API (Pure Kotlin Domain):
   ./gradlew :feature:weather-api:compileKotlin

3. Compile Feature-Data (Room Persistence, Mappers, Repositories):
   ./gradlew :feature:weather-data:compileDebugKotlin

4. Compile Feature List UI (ViewModels, Compose Screens, Routes):
   ./gradlew :feature:weather-list:compileDebugKotlin

5. Compile Feature Detail UI (ViewModels, Compose Screens, Routes):
   ./gradlew :feature:weather-detail:compileDebugKotlin

6. Verify Feature NavGraph Entry in AppNavHost:
   - Ensure :feature:weather-list and :feature:weather-detail have corresponding NavGraph entries registered in `AppNavHost` following `app-navigation/assets/NavHostNestedNavGraphTemplate.md`.
   - Verify that `app-integration/WeatherNavGraph.kt` or nested `navigation<WeatherGraph>` is wired into the root `AppNavHost` navigation graph.

7. Assemble Application Binary:
   ./gradlew :app:assembleDebug

### Final Post-Scaffolding Steps:
1. Stage changes with `git add .` so modifications are visible in Android Studio Version Control.
2. Run `./gradlew tasks` to sync Gradle modules and warm daemon caches.
3. Click the **"Sync Project with Gradle Files" elephant icon** in the top toolbar of Android Studio.
