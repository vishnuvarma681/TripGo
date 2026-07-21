package com.traveloop.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveloop.app.data.model.Stop
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryBuilderScreen(
    viewModel: TraveloopViewModel,
    tripId: Long,
    onBack: () -> Unit,
    onViewItineraryDetails: () -> Unit
) {
    val trip by viewModel.selectedTrip.collectAsState()
    val stops by viewModel.selectedTripStops.collectAsState()

    var showAddStopDialog by remember { mutableStateOf(false) }
    var cityName by remember { mutableStateOf("") }
    var countryName by remember { mutableStateOf("") }
    var stopStartMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var stopEndMillis by remember { mutableStateOf(System.currentTimeMillis() + 86400000 * 2) }

    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    // Load active trip details in view model
    LaunchedEffect(tripId) {
        viewModel.selectTrip(tripId)
    }

    if (showDatePicker) {
        val datePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = stopStartMillis,
            initialSelectedEndDateMillis = stopEndMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val s = datePickerState.selectedStartDateMillis
                    val e = datePickerState.selectedEndDateMillis
                    if (s != null && e != null) {
                        stopStartMillis = s
                        stopEndMillis = e
                        showDatePicker = false
                    }
                }) {
                    Text("OK", color = TealAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = SlateMedium)
        ) {
            DateRangePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = SlateMedium,
                    titleContentColor = TextPrimary,
                    headlineContentColor = TextPrimary,
                    selectedDayContainerColor = IndigoPrimary,
                    dayContentColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
            )
        }
    }

    if (showAddStopDialog) {
        AlertDialog(
            onDismissRequest = { showAddStopDialog = false },
            title = { Text("Add Travel Stop", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = cityName,
                        onValueChange = { cityName = it },
                        label = { Text("City Name (e.g. Paris)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextSecondary,
                            focusedBorderColor = IndigoPrimary,
                            unfocusedBorderColor = SlateLight
                        )
                    )
                    OutlinedTextField(
                        value = countryName,
                        onValueChange = { countryName = it },
                        label = { Text("Country") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextSecondary,
                            focusedBorderColor = IndigoPrimary,
                            unfocusedBorderColor = SlateLight
                        )
                    )
                    
                    // Date pick line
                    Card(
                        onClick = { showDatePicker = true },
                        colors = CardDefaults.cardColors(containerColor = SlateLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Dates for Stop", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                Text(
                                    "${dateFormat.format(Date(stopStartMillis))} - ${dateFormat.format(Date(stopEndMillis))}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                                )
                            }
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = TealAccent)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cityName.isNotBlank()) {
                            viewModel.addStopToTrip(
                                cityName = cityName,
                                country = countryName.ifBlank { "Unknown" },
                                startDate = stopStartMillis,
                                endDate = stopEndMillis
                            )
                            cityName = ""
                            countryName = ""
                            showAddStopDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Text("Add Stop")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStopDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SlateMedium
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Itinerary Builder", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(trip?.name ?: "Loading...", color = TextSecondary, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    Button(
                        onClick = onViewItineraryDetails,
                        colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, tint = SlateDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View Plan", color = SlateDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDark)
            )
        },
        containerColor = SlateDark
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Explanation
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Build your route by adding travel stops.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Use the Up/Down arrows to reorder stops and plan the flow of your vacation.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }

            // Stop Lists
            if (stops.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No stops added yet.", color = TextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showAddStopDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add First Stop")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(stops) { index, stop ->
                        StopReorderItem(
                            stop = stop,
                            index = index,
                            totalCount = stops.size,
                            dateFormat = dateFormat,
                            onMoveUp = {
                                if (index > 0) {
                                    val list = stops.toMutableList()
                                    val temp = list[index]
                                    list[index] = list[index - 1]
                                    list[index - 1] = temp
                                    viewModel.reorderStops(list)
                                }
                            },
                            onMoveDown = {
                                if (index < stops.size - 1) {
                                    val list = stops.toMutableList()
                                    val temp = list[index]
                                    list[index] = list[index + 1]
                                    list[index + 1] = temp
                                    viewModel.reorderStops(list)
                                }
                            },
                            onDelete = {
                                viewModel.removeStop(stop.id)
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { showAddStopDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Next Stop", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StopReorderItem(
    stop: Stop,
    index: Int,
    totalCount: Int,
    dateFormat: SimpleDateFormat,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateMedium),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Drag indicator visual indicator
            Icon(Icons.Default.Menu, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(16.dp))
            
            // Name/Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${index + 1}. ${stop.cityName}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = stop.country,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
                Text(
                    text = "${dateFormat.format(Date(stop.startDate))} - ${dateFormat.format(Date(stop.endDate))}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TealAccent)
                )
            }

            // Up/Down reorder controls
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onMoveUp, enabled = index > 0) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Move Up",
                        tint = if (index > 0) TextPrimary else TextMuted
                    )
                }
                IconButton(onClick = onMoveDown, enabled = index < totalCount - 1) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Move Down",
                        tint = if (index < totalCount - 1) TextPrimary else TextMuted
                    )
                }
            }

            // Delete
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "Delete stop", tint = CoralWarning)
            }
        }
    }
}
