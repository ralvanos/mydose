package com.io.github.com.ralvanos.mydose

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.io.github.com.ralvanos.mydose.data.DoseLogEntity
import com.io.github.com.ralvanos.mydose.ui.screens.AddDoseScreen
import com.io.github.com.ralvanos.mydose.ui.screens.EditDoseScreen
import com.io.github.com.ralvanos.mydose.ui.screens.HistoryScreen
import com.io.github.com.ralvanos.mydose.ui.screens.HomeScreen
import com.io.github.com.ralvanos.mydose.ui.screens.ReminderScreen
import com.io.github.com.ralvanos.mydose.ui.screens.SettingsScreen
import com.io.github.com.ralvanos.mydose.ui.screens.StatsScreen
import com.io.github.com.ralvanos.mydose.ui.screens.SupportScreen
import com.io.github.com.ralvanos.mydose.ui.theme.MydoseTheme
import com.io.github.com.ralvanos.mydose.viewmodel.DoseViewModel
import com.io.github.com.ralvanos.mydose.viewmodel.ReminderViewModel
import com.io.github.com.ralvanos.mydose.viewmodel.SettingsViewModel

private object NavRoutes {
    const val HOME = "home"
    const val ADD = "add?doseName={doseName}"
    const val EDIT = "edit/{id}"
    const val SETTINGS = "settings"
    const val SUPPORT = "support"
    const val REMINDERS = "reminders"
    const val STATS = "stats"
    const val HISTORY = "history"
}

class MainActivity : ComponentActivity() {
    private val pendingLogDoseName = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)

        setContent {
            val logDoseName = pendingLogDoseName.value
            MydoseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    MydoseApp(
                        pendingLogDoseName = logDoseName,
                        onPendingLogDoseConsumed = { pendingLogDoseName.value = null },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_ADD_DOSE, false) == true) {
            pendingLogDoseName.value = intent.getStringExtra(EXTRA_DOSE_NAME).orEmpty()
        }
    }

    companion object {
        const val EXTRA_DOSE_NAME = "dose_name"
        const val EXTRA_OPEN_ADD_DOSE = "open_add_dose"
    }
}

@Composable
private fun MydoseApp(
    pendingLogDoseName: String?,
    onPendingLogDoseConsumed: () -> Unit,
) {
    val nav = rememberNavController()
    val doseVm: DoseViewModel = viewModel()
    val settingsVm: SettingsViewModel = viewModel()
    val reminderVm: ReminderViewModel = viewModel()

    val logs by doseVm.logs.collectAsStateWithLifecycle()
    val recentDoseNames by doseVm.recentDoseNames.collectAsStateWithLifecycle()
    val stats by doseVm.stats.collectAsStateWithLifecycle()
    val chartData by doseVm.chartData.collectAsStateWithLifecycle()

    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route.orEmpty()

    LaunchedEffect(pendingLogDoseName) {
        if (!pendingLogDoseName.isNullOrBlank()) {
            nav.navigate("add?doseName=${Uri.encode(pendingLogDoseName)}")
            onPendingLogDoseConsumed()
        }
    }

    Scaffold(
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            if (route == NavRoutes.HOME) {
                FloatingActionButton(
                    onClick = { nav.navigate("add?doseName=") },
                    containerColor = MaterialTheme.colorScheme.primary,
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Log dose")
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = NavRoutes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(NavRoutes.HOME) {
                HomeScreen(
                    logs = logs,
                    onOpenDose = { id -> nav.navigate("edit/$id") },
                    onOpenSettings = { nav.navigate(NavRoutes.SETTINGS) },
                    onOpenSupport = { nav.navigate(NavRoutes.SUPPORT) },
                    onOpenReminders = { nav.navigate(NavRoutes.REMINDERS) },
                    onOpenStats = { nav.navigate(NavRoutes.STATS) },
                    onOpenHistory = { nav.navigate(NavRoutes.HISTORY) },
                    onDeleteDose = { dose: DoseLogEntity -> doseVm.deleteDose(dose) },
                    reminderVm = reminderVm,
                    recentDoseNames = recentDoseNames,
                )
            }
            composable(
                route = NavRoutes.ADD,
                arguments = listOf(
                    navArgument("doseName") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                ),
            ) { entry ->
                val doseName = entry.arguments?.getString("doseName").orEmpty()
                AddDoseScreen(
                    initialName = doseName,
                    onBack = { nav.popBackStack() },
                    onSaved = { nav.popBackStack() },
                    doseVm = doseVm,
                    settingsVm = settingsVm,
                )
            }
            composable(
                route = NavRoutes.EDIT,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                EditDoseScreen(
                    doseId = id,
                    onBack = { nav.popBackStack() },
                    doseVm = doseVm,
                )
            }
            composable(NavRoutes.SETTINGS) {
                SettingsScreen(
                    onBack = { nav.popBackStack() },
                    settingsVm = settingsVm,
                )
            }
            composable(NavRoutes.SUPPORT) {
                SupportScreen(
                    onBack = { nav.popBackStack() },
                )
            }
            composable(NavRoutes.REMINDERS) {
                ReminderScreen(
                    onBack = { nav.popBackStack() },
                    reminderVm = reminderVm,
                    recentDoseNames = recentDoseNames,
                )
            }
            composable(NavRoutes.STATS) {
                StatsScreen(
                    onBack = { nav.popBackStack() },
                    stats = stats,
                    chartData = chartData,
                )
            }
            composable(NavRoutes.HISTORY) {
                HistoryScreen(
                    onBack = { nav.popBackStack() },
                    logs = logs,
                    onOpenDose = { id -> nav.navigate("edit/$id") },
                    onDeleteDose = { dose -> doseVm.deleteDose(dose) },
                    reminderVm = reminderVm,
                    recentDoseNames = recentDoseNames,
                )
            }
        }
    }
}
