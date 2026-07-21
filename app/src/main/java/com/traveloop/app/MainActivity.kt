package com.traveloop.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.traveloop.app.ui.navigation.BottomNavigationItems
import com.traveloop.app.ui.navigation.Screen
import com.traveloop.app.ui.screens.*
import com.traveloop.app.ui.theme.SlateMedium
import com.traveloop.app.ui.theme.TealAccent
import com.traveloop.app.ui.theme.TextMuted
import com.traveloop.app.ui.theme.TextPrimary
import com.traveloop.app.ui.theme.TraveloopTheme
import com.traveloop.app.ui.viewmodel.TraveloopViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: TraveloopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TraveloopTheme {
                val currentUser by viewModel.currentUser.collectAsState()
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (currentUser == null) {
                        AuthScreen(
                            viewModel = viewModel,
                            onAuthSuccess = {} // Automatic bottom navigation triggers upon auth update
                        )
                    } else {
                        MainAppNavigation(viewModel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppNavigation(viewModel: TraveloopViewModel) {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            // Check if current route is a bottom navigation tab.
            // If we are inside detailed screens (like builder, budget), we hide the bottom bar for maximum workspace size.
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val isBottomBarVisible = BottomNavigationItems.any { it.route == currentRoute }

            if (isBottomBarVisible) {
                NavigationBar(
                    containerColor = SlateMedium,
                    contentColor = TealAccent
                ) {
                    BottomNavigationItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title, fontSize = 11.sp) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        // Pop up to the start destination of the graph to
                                        // avoid building up a large stack of destinations
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        // Avoid multiple copies of the same destination when
                                        // reselecting the same item
                                        launchSingleTop = true
                                        // Restore state when reselecting a previously selected item
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SlateMedium,
                                selectedTextColor = TealAccent,
                                indicatorColor = TealAccent,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Bottom bar destinations
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onPlanNewTrip = { navController.navigate(Screen.CreateTrip.route) },
                    onViewTripDetails = { tripId ->
                        viewModel.selectTrip(tripId)
                        navController.navigate(Screen.ItineraryView.createRoute(tripId))
                    },
                    onSearchDestinations = { navController.navigate(Screen.Search.route) }
                )
            }
            
            composable(Screen.MyTrips.route) {
                MyTripsScreen(
                    viewModel = viewModel,
                    onTripClick = { tripId ->
                        viewModel.selectTrip(tripId)
                        navController.navigate(Screen.ItineraryView.createRoute(tripId))
                    },
                    onPlanNewTrip = { navController.navigate(Screen.CreateTrip.route) }
                )
            }
            
            composable(Screen.Search.route) {
                SearchScreen(viewModel = viewModel)
            }
            
            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onLogoutSuccess = {
                        // The user session changes stateFlow, triggering MainActivity composition refresh back to AuthScreen
                    }
                )
            }

            // Detail destinations
            composable(Screen.CreateTrip.route) {
                CreateTripScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onTripCreated = { tripId ->
                        // On trip creation, take the user directly to add stops inside the Builder
                        navController.navigate(Screen.ItineraryBuilder.createRoute(tripId)) {
                            popUpTo(Screen.CreateTrip.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.ItineraryBuilder.route,
                arguments = listOf(navArgument("tripId") { type = NavType.LongType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
                ItineraryBuilderScreen(
                    viewModel = viewModel,
                    tripId = tripId,
                    onBack = { navController.popBackStack(Screen.Dashboard.route, false) },
                    onViewItineraryDetails = {
                        navController.navigate(Screen.ItineraryView.createRoute(tripId))
                    }
                )
            }

            composable(
                route = Screen.ItineraryView.route,
                arguments = listOf(navArgument("tripId") { type = NavType.LongType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
                ItineraryViewScreen(
                    viewModel = viewModel,
                    tripId = tripId,
                    onBack = { navController.popBackStack() },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToBudget = { id -> navController.navigate(Screen.Budget.createRoute(id)) },
                    onNavigateToChecklist = { id -> navController.navigate(Screen.Checklist.createRoute(id)) },
                    onNavigateToShare = { id -> navController.navigate(Screen.Share.createRoute(id)) }
                )
            }

            composable(
                route = Screen.Budget.route,
                arguments = listOf(navArgument("tripId") { type = NavType.LongType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
                BudgetScreen(
                    viewModel = viewModel,
                    tripId = tripId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Checklist.route,
                arguments = listOf(navArgument("tripId") { type = NavType.LongType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
                ChecklistScreen(
                    viewModel = viewModel,
                    tripId = tripId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Share.route,
                arguments = listOf(navArgument("tripId") { type = NavType.LongType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
                ShareScreen(
                    viewModel = viewModel,
                    tripId = tripId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
