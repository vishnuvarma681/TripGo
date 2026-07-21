package com.traveloop.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.traveloop.app.data.model.Trip
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTripsScreen(
    viewModel: TraveloopViewModel,
    onTripClick: (Long) -> Unit,
    onPlanNewTrip: () -> Unit
) {
    val trips by viewModel.trips.collectAsState()
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    var tripToDelete by remember { mutableStateOf<Trip?>(null) }

    if (tripToDelete != null) {
        AlertDialog(
            onDismissRequest = { tripToDelete = null },
            title = { Text("Delete Trip?", color = TextPrimary) },
            text = { Text("Are you sure you want to delete '${tripToDelete?.name}'? This will erase all stops, budgets, and checklist details forever.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    tripToDelete?.let { viewModel.deleteTrip(it) }
                    tripToDelete = null
                }) {
                    Text("Delete", color = CoralWarning)
                }
            },
            dismissButton = {
                TextButton(onClick = { tripToDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SlateMedium
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Journeys", color = TextPrimary, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onPlanNewTrip) {
                        Icon(Icons.Default.Add, contentDescription = "New Trip", tint = TealAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDark)
            )
        },
        containerColor = SlateDark
    ) { paddingValues ->
        if (trips.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Your itinerary list is empty",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onPlanNewTrip,
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                    ) {
                        Text("Create Your First Trip", color = TextPrimary)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(trips) { trip ->
                    TripListCard(
                        trip = trip,
                        onView = { onTripClick(trip.id) },
                        onDelete = { tripToDelete = trip },
                        dateFormat = dateFormat
                    )
                }
            }
        }
    }
}

@Composable
fun TripListCard(
    trip: Trip,
    onView: () -> Unit,
    onDelete: () -> Unit,
    dateFormat: SimpleDateFormat
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateMedium),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Visual decorative header card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(CoverGradients[trip.coverGradientIndex % CoverGradients.size])
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )
                Text(
                    text = trip.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Description and Info Body
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (trip.description.isBlank()) "No description added yet." else trip.description,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                HorizontalDivider(color = SlateLight, modifier = Modifier.padding(bottom = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DATES",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${dateFormat.format(Date(trip.startDate))} - ${dateFormat.format(Date(trip.endDate))}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        )
                    }
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onView,
                            colors = IconButtonDefaults.iconButtonColors(containerColor = IndigoPrimary)
                        ) {
                            Icon(Icons.Default.Map, contentDescription = "View Trip", tint = TextPrimary)
                        }
                        IconButton(
                            onClick = onDelete,
                            colors = IconButtonDefaults.iconButtonColors(containerColor = SlateLight)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CoralWarning)
                        }
                    }
                }
            }
        }
    }
}
