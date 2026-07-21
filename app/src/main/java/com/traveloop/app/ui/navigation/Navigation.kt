package com.traveloop.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String = "", val icon: ImageVector? = null) {
    object Auth : Screen("auth", "Welcome")
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object MyTrips : Screen("my_trips", "My Trips", Icons.Default.Flight)
    object Search : Screen("search", "Explore", Icons.Default.Explore)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    
    object CreateTrip : Screen("create_trip")
    object ItineraryBuilder : Screen("itinerary_builder/{tripId}") {
        fun createRoute(tripId: Long) = "itinerary_builder/$tripId"
    }
    object ItineraryView : Screen("itinerary_view/{tripId}") {
        fun createRoute(tripId: Long) = "itinerary_view/$tripId"
    }
    object Budget : Screen("budget/{tripId}") {
        fun createRoute(tripId: Long) = "budget/$tripId"
    }
    object Checklist : Screen("checklist/{tripId}") {
        fun createRoute(tripId: Long) = "checklist/$tripId"
    }
    object Share : Screen("share/{tripId}") {
        fun createRoute(tripId: Long) = "share/$tripId"
    }
}

val BottomNavigationItems = listOf(
    Screen.Dashboard,
    Screen.MyTrips,
    Screen.Search,
    Screen.Profile
)
