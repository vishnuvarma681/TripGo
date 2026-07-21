package com.traveloop.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveloop.app.data.local.PredefinedActivity
import com.traveloop.app.data.local.PredefinedCity
import com.traveloop.app.data.local.TraveloopDatabase
import com.traveloop.app.data.model.Stop
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: TraveloopViewModel
) {
    val trips by viewModel.trips.collectAsState()
    val activeTrip by viewModel.selectedTrip.collectAsState()
    val activeStops by viewModel.selectedTripStops.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Cities, 1: Activities

    // Search filters
    var selectedCategory by remember { mutableStateOf("All") }

    var selectedCityForTripDialog by remember { mutableStateOf<PredefinedCity?>(null) }
    var selectedActivityForStopDialog by remember { mutableStateOf<PredefinedActivity?>(null) }
    
    // Popup state warning
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    // Dialog: Select Active Trip to add Stop to
    if (selectedCityForTripDialog != null) {
        val city = selectedCityForTripDialog!!
        AlertDialog(
            onDismissRequest = { selectedCityForTripDialog = null },
            title = { Text("Add ${city.name} to Trip", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select which trip to add this stop to:", color = TextSecondary)
                    if (trips.isEmpty()) {
                        Text("No active trips! Please create a trip first.", color = CoralWarning, fontWeight = FontWeight.Bold)
                    } else {
                        trips.forEach { trip ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (activeTrip?.id == trip.id) IndigoPrimary.copy(alpha = 0.3f) else SlateLight
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectTrip(trip.id)
                                        // Auto-append Stop with next 3 days
                                        val start = System.currentTimeMillis()
                                        val end = start + 86400000 * 3
                                        viewModel.addStopToTrip(city.name, city.country, start, end)
                                        snackbarMessage = "Added ${city.name} to '${trip.name}'!"
                                        selectedCityForTripDialog = null
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = trip.name,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(16.dp),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedCityForTripDialog = null }) {
                    Text("Close", color = TextSecondary)
                }
            },
            containerColor = SlateMedium
        )
    }

    // Dialog: Select active Stop to add Activity to
    if (selectedActivityForStopDialog != null) {
        val act = selectedActivityForStopDialog!!
        AlertDialog(
            onDismissRequest = { selectedActivityForStopDialog = null },
            title = { Text("Add ${act.name}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeTrip == null) {
                        Text("Please select a trip first from the Dashboard/Trips.", color = CoralWarning, fontWeight = FontWeight.Bold)
                    } else {
                        Text("Select which stop in '${activeTrip?.name}' to add this activity to:", color = TextSecondary)
                        if (activeStops.isEmpty()) {
                            Text("No stops added in this trip yet! Please add a city first.", color = CoralWarning, fontWeight = FontWeight.Bold)
                        } else {
                            activeStops.forEach { stop ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SlateLight),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.addNewCustomActivity(
                                                stopId = stop.id,
                                                name = act.name,
                                                category = act.category,
                                                cost = act.cost,
                                                duration = act.durationMinutes
                                            )
                                            snackbarMessage = "Added activity to ${stop.cityName}!"
                                            selectedActivityForStopDialog = null
                                        }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = stop.cityName,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(16.dp),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedActivityForStopDialog = null }) {
                    Text("Close", color = TextSecondary)
                }
            },
            containerColor = SlateMedium
        )
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateDark)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Explore Destinations",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search cities or activities...", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextSecondary,
                        focusedBorderColor = IndigoPrimary,
                        unfocusedBorderColor = SlateMedium,
                        focusedContainerColor = SlateMedium,
                        unfocusedContainerColor = SlateMedium
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Tabs: Cities vs Activities
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color.Transparent,
                    contentColor = TealAccent,
                    divider = {}
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Global Cities", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                        selectedContentColor = TealAccent,
                        unselectedContentColor = TextSecondary
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text("Things to Do", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                        selectedContentColor = TealAccent,
                        unselectedContentColor = TextSecondary
                    )
                }
            }
        },
        containerColor = SlateDark
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Snack success message alert
            AnimatedVisibility(visible = snackbarMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TealAccent.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(snackbarMessage ?: "", color = TealAccent, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { snackbarMessage = null }) {
                            Text("Dismiss", color = TextPrimary)
                        }
                    }
                }
            }

            if (activeTab == 0) {
                // Cities List
                val citiesFiltered = TraveloopDatabase.predefinedCities.filter {
                    it.name.contains(searchQuery, ignoreCase = true) || it.country.contains(searchQuery, ignoreCase = true)
                }

                if (citiesFiltered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No matching cities found.", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(citiesFiltered) { city ->
                            CitySearchCard(
                                city = city,
                                onAddClick = { selectedCityForTripDialog = city }
                            )
                        }
                    }
                }
            } else {
                // Activities List with filters
                Column(modifier = Modifier.fillMaxSize()) {
                    // Quick category list filters
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        val categories = listOf("All", "Sightseeing", "Food", "Adventure", "Shopping")
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IndigoPrimary,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SlateMedium,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    // Preload all actions and filter
                    val allActivities = TraveloopDatabase.predefinedCities.flatMap { city ->
                        TraveloopDatabase.getActivitiesForCity(city.id)
                    }.distinctBy { it.name }

                    val filteredActivities = allActivities.filter { act ->
                        val queryMatches = act.name.contains(searchQuery, ignoreCase = true) || act.description.contains(searchQuery, ignoreCase = true)
                        val categoryMatches = selectedCategory == "All" || act.category.equals(selectedCategory, ignoreCase = true)
                        queryMatches && categoryMatches
                    }

                    if (filteredActivities.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No activities match your filters.", color = TextSecondary)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(filteredActivities) { activity ->
                                ActivitySearchCard(
                                    activity = activity,
                                    onAddClick = { selectedActivityForStopDialog = activity }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CitySearchCard(
    city: PredefinedCity,
    onAddClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateMedium),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Visual decorative header gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(IndigoPrimary, TealAccent)
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.2f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = city.name,
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = city.country,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary.copy(alpha = 0.8f))
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = city.description,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Cost index indicator
                        Row {
                            repeat(city.costIndex) {
                                Text("$", color = TealAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        // Popularity indicator
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.Yellow, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${city.popularity}/10", color = TextSecondary, fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = onAddClick,
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Stop", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ActivitySearchCard(
    activity: PredefinedActivity,
    onAddClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateMedium),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.name,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = activity.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(color = TealAccent, fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SlateLight),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = TealAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", color = TealAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            HorizontalDivider(color = SlateLight, modifier = Modifier.padding(bottom = 8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Price: ${if (activity.cost == 0.0) "Free" else "$${activity.cost}"}",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Duration: ${activity.durationMinutes} min",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
