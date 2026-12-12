package it.wizzrich.finanze.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import it.wizzrich.finanze.feature.budget.navigation.BudgetRoute
import it.wizzrich.finanze.feature.budget.ui.BudgetRoute as BudgetScreenRoute
import it.wizzrich.finanze.feature.coach.navigation.CoachRoute
import it.wizzrich.finanze.feature.coach.ui.CoachStubScreen
import it.wizzrich.finanze.feature.debts.navigation.DebtsRoute
import it.wizzrich.finanze.feature.debts.ui.DebtsStubScreen
import it.wizzrich.finanze.feature.home.navigation.HomeRoute
import it.wizzrich.finanze.feature.home.ui.HomeRoute as HomeScreenRoute
import it.wizzrich.finanze.feature.investments.navigation.InvestmentsRoute
import it.wizzrich.finanze.feature.investments.ui.InvestmentsStubScreen
import it.wizzrich.finanze.feature.onboarding.navigation.OnboardingRoute
import it.wizzrich.finanze.feature.onboarding.ui.OnboardingRoute as OnboardingScreenRoute
import it.wizzrich.finanze.feature.savings.navigation.SavingsRoute
import it.wizzrich.finanze.feature.savings.ui.SavingsStubScreen
import it.wizzrich.finanze.feature.settings.navigation.SettingsRoute
import it.wizzrich.finanze.feature.settings.ui.SettingsRoute as SettingsScreenRoute
import it.wizzrich.finanze.feature.transactions.navigation.TransactionsRoute
import it.wizzrich.finanze.feature.transactions.ui.AggiungiEntrataRoute
import it.wizzrich.finanze.feature.transactions.ui.AggiungiSpesaRoute
import it.wizzrich.finanze.feature.transactions.ui.CategorieRoute
import it.wizzrich.finanze.feature.transactions.ui.EntrateRoute
import it.wizzrich.finanze.feature.transactions.ui.SpeseRoute
import it.wizzrich.finanze.feature.transactions.ui.TransactionsHubScreen
import it.wizzrich.finanze.feature.wealth.navigation.WealthRoute
import it.wizzrich.finanze.feature.wealth.ui.WealthStubScreen

private data class Destinazione(
    val route: String,
    val label: String,
)

private val destinazioniPrimarie = listOf(
    Destinazione(HomeRoute.ROOT, "Home"),
    Destinazione(SettingsRoute.ROOT, "Impostazioni"),
)

private val destinazioniStub = listOf(
    Destinazione(TransactionsRoute.ROOT, "Spese"),
    Destinazione(BudgetRoute.ROOT, "Budget"),
    Destinazione(DebtsRoute.ROOT, "Debiti"),
)

@Composable
fun WizzRichNavHost(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
) {
    val navState by viewModel.navState.collectAsStateWithLifecycle()
    if (!navState.pronto) {
        return
    }

    val navController = rememberNavController()
    val startDestination = if (navState.mostraOnboarding) OnboardingRoute.ROOT else HomeRoute.ROOT

    Scaffold(
        modifier = modifier,
        bottomBar = {
            val backStack by navController.currentBackStackEntryAsState()
            val current = backStack?.destination
            val sullaOnboarding = current?.route == OnboardingRoute.ROOT
            if (!sullaOnboarding) {
                NavigationBar {
                    (destinazioniPrimarie + destinazioniStub).forEach { dest ->
                        NavigationBarItem(
                            selected = current?.hierarchy?.any {
                                it.route == dest.route ||
                                    (dest.route == TransactionsRoute.ROOT &&
                                        it.route?.startsWith("transactions") == true)
                            } == true,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (dest.route) {
                                        HomeRoute.ROOT -> Icons.Default.Home
                                        SettingsRoute.ROOT -> Icons.Default.Settings
                                        TransactionsRoute.ROOT -> Icons.Default.Payments
                                        BudgetRoute.ROOT -> Icons.Default.PieChart
                                        DebtsRoute.ROOT -> Icons.Default.AccountBalance
                                        else -> Icons.Default.Home
                                    },
                                    contentDescription = dest.label,
                                )
                            },
                            label = { Text(dest.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding),
        ) {
            composable(OnboardingRoute.ROOT) {
                OnboardingScreenRoute(
                    onFinished = {
                        navController.navigate(HomeRoute.ROOT) {
                            popUpTo(OnboardingRoute.ROOT) { inclusive = true }
                        }
                    },
                )
            }
            composable(HomeRoute.ROOT) {
                HomeScreenRoute(
                    onCompletaProfilo = {
                        navController.navigate(OnboardingRoute.ROOT)
                    },
                )
            }
            composable(SettingsRoute.ROOT) {
                SettingsScreenRoute(
                    onRipetiOnboarding = {
                        navController.navigate(OnboardingRoute.ROOT) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(TransactionsRoute.ROOT) {
                TransactionsHubScreen(
                    onSpese = { navController.navigate(TransactionsRoute.SPESE) },
                    onEntrate = { navController.navigate(TransactionsRoute.ENTRATE) },
                    onCategorie = { navController.navigate(TransactionsRoute.CATEGORIE) },
                    onAggiungiSpesa = { navController.navigate(TransactionsRoute.AGGIUNGI_SPESA) },
                )
            }
            composable(TransactionsRoute.SPESE) {
                SpeseRoute(
                    onAggiungi = { navController.navigate(TransactionsRoute.AGGIUNGI_SPESA) },
                )
            }
            composable(TransactionsRoute.ENTRATE) {
                EntrateRoute(
                    onAggiungi = { navController.navigate(TransactionsRoute.AGGIUNGI_ENTRATA) },
                )
            }
            composable(TransactionsRoute.AGGIUNGI_SPESA) {
                AggiungiSpesaRoute(
                    onSalvato = {
                        navController.popBackStack()
                        navController.navigate(TransactionsRoute.SPESE) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(TransactionsRoute.AGGIUNGI_ENTRATA) {
                AggiungiEntrataRoute(
                    onSalvato = {
                        navController.popBackStack()
                        navController.navigate(TransactionsRoute.ENTRATE) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(TransactionsRoute.CATEGORIE) {
                CategorieRoute()
            }
            composable(BudgetRoute.ROOT) { BudgetScreenRoute() }
            composable(DebtsRoute.ROOT) { DebtsStubScreen() }
            composable(SavingsRoute.ROOT) { SavingsStubScreen() }
            composable(WealthRoute.ROOT) { WealthStubScreen() }
            composable(CoachRoute.ROOT) { CoachStubScreen() }
            composable(InvestmentsRoute.ROOT) { InvestmentsStubScreen() }
        }
    }
}
