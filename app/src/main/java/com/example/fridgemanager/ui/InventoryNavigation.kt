package com.example.fridgemanager.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.fridgemanager.R
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.ui.fridge.BarcodeScanState
import com.example.fridgemanager.ui.fridge.FridgeScreen
import com.example.fridgemanager.ui.settings.SettingsScreen
import com.example.fridgemanager.ui.statistics.StatisticsScreen
import com.example.fridgemanager.ui.theme.ThemeMode
import java.util.Calendar

private enum class InventoryTab(val label: Int, val icon: Int) {
    FRIDGE(R.string.fridge_title, R.drawable.ic_nav_fridge),
    STATISTICS(R.string.statistics_title, R.drawable.ic_nav_statistics),
    SHOPPING(R.string.shopping_tab, R.drawable.ic_nav_shopping),
    SETTINGS(R.string.settings_title, R.drawable.ic_nav_settings)
}

@Composable
internal fun InventoryNavigation(
    foods: List<Food>,
    today: Calendar,
    statusMessage: Int?,
    onAdd: () -> Unit,
    onSignOut: () -> Unit,
    onChangeQuantity: ((Food) -> Unit)? = null,
    discardedCount: Int = 0,
    onEnableReminders: (() -> Unit)? = null,
    shoppingContent: (@Composable () -> Unit)? = null,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onScan: (() -> Unit)? = null,
    barcodeScan: BarcodeScanState = BarcodeScanState()
) {
    var selectedTab by rememberSaveable { mutableStateOf(InventoryTab.FRIDGE) }
    val tabState = rememberSaveableStateHolder()

    BackHandler(enabled = selectedTab != InventoryTab.FRIDGE) {
        selectedTab = InventoryTab.FRIDGE
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
                val tabs = InventoryTab.entries.filter { it != InventoryTab.SHOPPING || shoppingContent != null }
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        ),
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            tabState.SaveableStateProvider(selectedTab.name) {
                when (selectedTab) {
                    InventoryTab.FRIDGE -> FridgeScreen(
                        foods, today, statusMessage = statusMessage, onAdd = onAdd, onSignOut = onSignOut,
                        onChangeQuantity = onChangeQuantity, onEnableReminders = onEnableReminders,
                        onScan = onScan, barcodeScan = barcodeScan
                    )
                    InventoryTab.STATISTICS -> StatisticsScreen(foods, today, statusMessage, discardedCount) {
                        selectedTab = InventoryTab.FRIDGE
                        onAdd()
                    }
                    InventoryTab.SHOPPING -> shoppingContent?.invoke()
                    InventoryTab.SETTINGS -> SettingsScreen(themeMode, onThemeModeChange)
                }
            }
        }
    }
}
