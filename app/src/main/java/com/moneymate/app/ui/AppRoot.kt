package com.moneymate.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.moneymate.app.MoneyMateApp
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.ui.screens.accounts.AccountsScreen
import com.moneymate.app.ui.screens.add.AddTransactionScreen
import com.moneymate.app.ui.screens.analytics.AnalyticsScreen
import com.moneymate.app.ui.screens.help.HelpGuideScreen
import com.moneymate.app.ui.screens.home.HomeScreen
import com.moneymate.app.ui.screens.onboarding.OnboardingScreen
import com.moneymate.app.ui.screens.plan.PlanScreen
import com.moneymate.app.ui.screens.records.RecordsScreen
import com.moneymate.app.ui.screens.settings.SettingsScreen

private val mainTabs = setOf("home", "records", "insights", "plan", "accounts")

@Composable
fun MoneyMateRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route?.substringBefore("?")
    val repository = (LocalContext.current.applicationContext as MoneyMateApp)
        .container.repository
    val onboardingDone by repository.prefs.onboardingDone.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (route != null && route in mainTabs) {
                NavigationBar {
                    NavigationBarItem(
                        selected = route == "home",
                        onClick = { navController.navigateTab("home") },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = route == "records",
                        onClick = { navController.navigateTab("records") },
                        icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
                        label = { Text("Records") }
                    )
                    NavigationBarItem(
                        selected = route == "insights",
                        onClick = { navController.navigateTab("insights") },
                        icon = { Icon(Icons.Default.PieChart, contentDescription = null) },
                        label = { Text("Insights") }
                    )
                    NavigationBarItem(
                        selected = route == "plan",
                        onClick = { navController.navigateTab("plan") },
                        icon = { Icon(Icons.Default.TrackChanges, contentDescription = null) },
                        label = { Text("Plan") }
                    )
                    NavigationBarItem(
                        selected = route == "accounts",
                        onClick = { navController.navigateTab("accounts") },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                        label = { Text("Accounts") }
                    )
                }
            }
        },
        floatingActionButton = {
            if (route == "home" || route == "records") {
                FloatingActionButton(
                    onClick = { navController.navigate("add?type=EXPENSE") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add transaction")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (onboardingDone) "home" else "onboarding",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("onboarding") {
                OnboardingScreen(
                    repository = repository,
                    onDone = {
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                )
            }
            composable("home") {
                HomeScreen(
                    repository = repository,
                    onOpenSettings = { navController.navigate("settings") },
                    onQuickAdd = { type -> navController.navigate("add?type=${type.name}") },
                    onEditTransaction = { id -> navController.navigate("add?editId=$id") },
                    onViewAllRecords = { navController.navigateTab("records") },
                    onOpenAccountRecords = { accId ->
                        navController.navigate("records?accountId=$accId") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenAccounts = { navController.navigateTab("accounts") }
                )
            }
            composable(
                route = "records?accountId={accountId}",
                arguments = listOf(navArgument("accountId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { entry ->
                val accId = entry.arguments?.getLong("accountId")?.takeIf { it > 0L }
                RecordsScreen(
                    repository = repository,
                    initialAccountId = accId,
                    onEditTransaction = { id -> navController.navigate("add?editId=$id") }
                )
            }
            composable("insights") { AnalyticsScreen(repository = repository) }
            composable("plan") { PlanScreen(repository = repository) }
            composable("accounts") { AccountsScreen(repository = repository) }
            composable("help") { HelpGuideScreen(onBack = { navController.popBackStack() }) }
            composable("settings") {
                SettingsScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    onOpenHelp = { navController.navigate("help") },
                    onResetComplete = {
                        navController.navigate("onboarding") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = "add?type={type}&editId={editId}",
                arguments = listOf(
                    navArgument("type") {
                        type = NavType.StringType
                        defaultValue = TransactionType.EXPENSE.name
                    },
                    navArgument("editId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val initialType = transactionTypeOf(
                    entry.arguments?.getString("type") ?: TransactionType.EXPENSE.name
                )
                val editId = entry.arguments?.getLong("editId")?.takeIf { it > 0L }
                AddTransactionScreen(
                    repository = repository,
                    initialType = initialType,
                    editTransactionId = editId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
