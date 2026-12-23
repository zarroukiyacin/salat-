package com.example

import android.Manifest
import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.LayoutPreference
import com.example.ui.PrayerViewModel
import com.example.ui.components.TickerBanner
import com.example.ui.screens.LocationScreen
import com.example.ui.screens.MobileHomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TvHomeScreen
import com.example.ui.theme.AlMawaqitTheme
import com.example.ui.theme.ChampagneFocus
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistSlate
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.TwilightNavy

private enum class AppScreen {
    HOME,
    LOCATION,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AlMawaqitTheme {
                AlMawaqitApp()
            }
        }
    }
}

@Composable
private fun AlMawaqitApp(
    viewModel: PrayerViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.HOME) }

    val isSystemTv = remember(context) {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.fetchLocationViaGps()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    val requestGpsUpdate: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            viewModel.fetchLocationViaGps()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLandscape = maxWidth >= 700.dp && maxWidth > maxHeight
        val isTvLayout = when (uiState.preferences.layoutPreference) {
            LayoutPreference.TV -> true
            LayoutPreference.MOBILE -> false
            LayoutPreference.AUTO -> isSystemTv || isWideLandscape
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MidnightNavy,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                val tickerText = uiState.tickerMessage?.messageAr.orEmpty()
                if (!isTvLayout) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        TickerBanner(
                            messageAr = tickerText,
                            isTvLayout = false
                        )
                        NavigationBar(
                            containerColor = TwilightNavy.copy(alpha = 0.96f),
                            contentColor = SanctuaryGold,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.HOME,
                                onClick = { currentScreen = AppScreen.HOME },
                                icon = {
                                    Icon(
                                        imageVector = if (currentScreen == AppScreen.HOME) {
                                            Icons.Rounded.Schedule
                                        } else {
                                            Icons.Outlined.Schedule
                                        },
                                        contentDescription = stringResource(R.string.nav_home)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_home)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneFocus,
                                    selectedTextColor = ChampagneFocus,
                                    indicatorColor = SanctuaryEmerald,
                                    unselectedIconColor = MistSlate,
                                    unselectedTextColor = MistSlate
                                ),
                                modifier = Modifier.testTag("nav_home_tab")
                            )
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.LOCATION,
                                onClick = { currentScreen = AppScreen.LOCATION },
                                icon = {
                                    Icon(
                                        imageVector = if (currentScreen == AppScreen.LOCATION) {
                                            Icons.Rounded.LocationOn
                                        } else {
                                            Icons.Outlined.LocationOn
                                        },
                                        contentDescription = stringResource(R.string.nav_location)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_location)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneFocus,
                                    selectedTextColor = ChampagneFocus,
                                    indicatorColor = SanctuaryEmerald,
                                    unselectedIconColor = MistSlate,
                                    unselectedTextColor = MistSlate
                                ),
                                modifier = Modifier.testTag("nav_location_tab")
                            )
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.SETTINGS,
                                onClick = { currentScreen = AppScreen.SETTINGS },
                                icon = {
                                    Icon(
                                        imageVector = if (currentScreen == AppScreen.SETTINGS) {
                                            Icons.Rounded.Settings
                                        } else {
                                            Icons.Outlined.Settings
                                        },
                                        contentDescription = stringResource(R.string.nav_settings)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_settings)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneFocus,
                                    selectedTextColor = ChampagneFocus,
                                    indicatorColor = SanctuaryEmerald,
                                    unselectedIconColor = MistSlate,
                                    unselectedTextColor = MistSlate
                                ),
                                modifier = Modifier.testTag("nav_settings_tab")
                            )
                        }
                    }
                } else if (tickerText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 36.dp, vertical = 10.dp)
                    ) {
                        TickerBanner(
                            messageAr = tickerText,
                            isTvLayout = true
                        )
                    }
                }
            }
        ) { innerPadding ->
            val safePadding = innerPadding

            when (currentScreen) {
                AppScreen.HOME -> {
                    if (isTvLayout) {
                        TvHomeScreen(
                            uiState = uiState,
                            onRefreshGps = requestGpsUpdate,
                            onOpenLocation = { currentScreen = AppScreen.LOCATION },
                            onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                            onPrevDay = { viewModel.shiftDay(-1) },
                            onNextDay = { viewModel.shiftDay(1) },
                            onResetToday = { viewModel.resetToToday() },
                            modifier = Modifier.padding(bottom = safePadding.calculateBottomPadding())
                        )
                    } else {
                        MobileHomeScreen(
                            uiState = uiState,
                            onRefreshGps = requestGpsUpdate,
                            onOpenLocation = { currentScreen = AppScreen.LOCATION },
                            onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                            onPrevDay = { viewModel.shiftDay(-1) },
                            onNextDay = { viewModel.shiftDay(1) },
                            onResetToday = { viewModel.resetToToday() },
                            contentPadding = safePadding
                        )
                    }
                }

                AppScreen.LOCATION -> {
                    LocationScreen(
                        uiState = uiState,
                        isTvLayout = isTvLayout,
                        onRequestGps = requestGpsUpdate,
                        onSaveManual = { name, lat, lng, elev, tzId ->
                            viewModel.saveManualCoordinates(name, lat, lng, elev, tzId)
                            currentScreen = AppScreen.HOME
                        },
                        onSelectPreset = { city ->
                            viewModel.selectPresetCity(city)
                            currentScreen = AppScreen.HOME
                        },
                        onBack = { currentScreen = AppScreen.HOME },
                        contentPadding = safePadding
                    )
                }

                AppScreen.SETTINGS -> {
                    SettingsScreen(
                        uiState = uiState,
                        isTvLayout = isTvLayout,
                        onSelectMethod = viewModel::updateMethod,
                        onSelectAsr = viewModel::updateAsrMethod,
                        onSelectHighLat = viewModel::updateHighLatitudeRule,
                        onAdjustMinute = viewModel::adjustPrayerMinute,
                        onResetAdjustments = viewModel::resetAdjustments,
                        onToggle24h = { viewModel.updateDisplayOptions(use24HourFormat = it) },
                        onToggleArabicDigits = { viewModel.updateDisplayOptions(useArabicDigits = it) },
                        onToggleShowSeconds = { viewModel.updateDisplayOptions(showSeconds = it) },
                        onSelectLayout = { viewModel.updateDisplayOptions(layoutPreference = it) },
                        onBack = { currentScreen = AppScreen.HOME },
                        contentPadding = safePadding
                    )
                }
            }
        }
    }
}
