package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.ShiftPhase
import com.example.ui.screens.ManualScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TapesScreen
import com.example.ui.theme.CrtBezelDark
import com.example.ui.theme.CrtSurfaceElevated
import com.example.ui.theme.CrtVoidBlack
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.Senal47Theme
import com.example.ui.theme.StaticMuted
import com.example.viewmodel.GameViewModel

private object Routes {
    const val MONITOR = "monitor"
    const val TAPES = "tapes"
    const val MANUAL = "manual"
    const val SETTINGS = "settings"
}

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(CrtVoidBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(CrtBezelDark.toArgb())
        )
        setContent {
            Senal47Theme {
                Senal47App()
            }
        }
    }
}

@Composable
fun Senal47App(
    viewModel: GameViewModel = viewModel()
) {
    val navController = rememberNavController()
    val monitorState by viewModel.monitorState.collectAsStateWithLifecycle()
    val tapeState by viewModel.tapeState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()

    val navItems = listOf(
        NavDestinationItem(
            route = Routes.MONITOR,
            labelRes = R.string.nav_monitor,
            selectedIcon = Icons.Filled.Tv,
            unselectedIcon = Icons.Outlined.Tv,
            testTag = "nav_monitor"
        ),
        NavDestinationItem(
            route = Routes.TAPES,
            labelRes = R.string.nav_tapes,
            selectedIcon = Icons.Filled.Videocam,
            unselectedIcon = Icons.Outlined.Videocam,
            testTag = "nav_tapes"
        ),
        NavDestinationItem(
            route = Routes.MANUAL,
            labelRes = R.string.nav_manual,
            selectedIcon = Icons.Filled.MenuBook,
            unselectedIcon = Icons.Outlined.MenuBook,
            testTag = "nav_manual"
        ),
        NavDestinationItem(
            route = Routes.SETTINGS,
            labelRes = R.string.nav_settings,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            testTag = "nav_settings"
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val hideChromeDuringActiveShift = monitorState.phase == ShiftPhase.ACTIVE &&
        currentDestination?.route == Routes.MONITOR

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CrtVoidBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !hideChromeDuringActiveShift) {
                    NavigationBar(
                        containerColor = CrtBezelDark,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PhosphorGreen,
                                    selectedTextColor = PhosphorGreen,
                                    indicatorColor = CrtSurfaceElevated,
                                    unselectedIconColor = StaticMuted,
                                    unselectedTextColor = StaticMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !hideChromeDuringActiveShift) {
                    NavigationRail(containerColor = CrtBezelDark) {
                        navItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PhosphorGreen,
                                    selectedTextColor = PhosphorGreen,
                                    indicatorColor = CrtSurfaceElevated,
                                    unselectedIconColor = StaticMuted,
                                    unselectedTextColor = StaticMuted
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.MONITOR,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.MONITOR) {
                        MonitorScreen(
                            state = monitorState,
                            preferences = preferences,
                            onSelectShift = viewModel::selectShiftConfig,
                            onStartShift = viewModel::startShift,
                            onAbortShift = viewModel::abortShift,
                            onSelectChannel = viewModel::selectChannel,
                            onUpdateTracking = viewModel::updateTracking,
                            onSelectKind = viewModel::selectAnomalyKind,
                            onPurge = viewModel::purgeCurrentChannel,
                            onToggleBlackout = viewModel::toggleBlackout,
                            onDegauss = viewModel::triggerDegauss,
                            onToggleMute = { viewModel.setSoundEnabled(!preferences.soundEnabled) }
                        )
                    }
                    composable(Routes.TAPES) {
                        TapesScreen(
                            state = tapeState,
                            preferences = preferences,
                            onSelectTape = viewModel::selectTape,
                            onTogglePlay = viewModel::toggleTapePlay,
                            onScrub = viewModel::scrubTape,
                            onSetPosition = viewModel::setTapePosition,
                            onUpdateTracking = viewModel::updateTapeTracking,
                            onInspectFrame = viewModel::inspectTapeFrame
                        )
                    }
                    composable(Routes.MANUAL) {
                        ManualScreen()
                    }
                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            onSoundChange = viewModel::setSoundEnabled,
                            onScanlinesChange = viewModel::setScanlinesEnabled,
                            onThreatFlashChange = viewModel::setHighThreatFlash,
                            onTestEasAlarm = viewModel::triggerAudioTest
                        )
                    }
                }
            }
        }
    }
}
