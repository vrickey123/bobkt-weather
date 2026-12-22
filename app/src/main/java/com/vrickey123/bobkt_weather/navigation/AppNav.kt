package com.vrickey123.bobkt_weather.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.vrickey123.bobkt_weather.feature.weather.ui.WeatherListRoute
import kotlinx.serialization.Serializable

@Serializable
data object WeatherListNavKey : NavKey

/**
 * Root Navigation 3 container following `app-navigation/assets/AppNavComposableTemplate_Navigation3.md`:
 * - Uses [rememberNavBackStack] for observable, config-change-resilient backstack state.
 * - Single root [Scaffold] hosts app-level insets without nested scaffold conflicts.
 * - Pairs [rememberSaveableStateHolderNavEntryDecorator] with [rememberViewModelStoreNavEntryDecorator]
 *   so ViewModels scope per [androidx.navigation3.runtime.NavEntry].
 */
@Composable
fun AppNav(
    modifier: Modifier = Modifier,
    backStack: NavBackStack<NavKey> = rememberNavBackStack(WeatherListNavKey),
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding),
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<WeatherListNavKey> {
                    WeatherListRoute()
                }
            },
        )
    }
}
