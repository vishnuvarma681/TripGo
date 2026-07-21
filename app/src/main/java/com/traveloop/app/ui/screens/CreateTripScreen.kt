package com.traveloop.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(
    viewModel: TraveloopViewModel,
    onBack: () -> Unit,
    onTripCreated: (Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var endTimestamp by remember { mutableStateOf(System.currentTimeMillis() + 86400000 * 3) } // +3 days
    var selectedGradientIndex by remember { mutableStateOf(0) }
    
    var showDatePickerRange by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault())
    val scrollState = rememberScrollState()

    if (showDatePickerRange) {
        val datePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = startTimestamp,
            initialSelectedEndDateMillis = endTimestamp
        )

        DatePickerDialog(
            onDismissRequest = { showDatePickerRange = false },
            confirmButton = {
                TextButton(onClick = {
                    val start = datePickerState.selectedStartDateMillis
                    val end = datePickerState.selectedEndDateMillis
                    if (start != null && end != null) {
                        startTimestamp = start
                        endTimestamp = end
                        showDatePickerRange = false
                        validationError = null
                    } else {
                        validationError = "Please select both start and end dates."
                    }
                }) {
                    Text("OK", color = TealAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerRange = false }) {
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
                    dayContentColor = TextPrimary,
                    todayContentColor = TealAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plan a New Trip", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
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
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // General settings
            Text(
                text = "Itinerary Details",
                style = MaterialTheme.typography.titleMedium.copy(color = TealAccent, fontWeight = FontWeight.Bold)
            )

            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    color = CoralWarning,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Trip Title (e.g. European Odyssey)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextSecondary,
                    focusedBorderColor = IndigoPrimary,
                    unfocusedBorderColor = SlateMedium
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short Description") },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextSecondary,
                    focusedBorderColor = IndigoPrimary,
                    unfocusedBorderColor = SlateMedium
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Date Pick Card
            Card(
                onClick = { showDatePickerRange = true },
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Duration", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${dateFormat.format(Date(startTimestamp))} to ${dateFormat.format(Date(endTimestamp))}",
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                        )
                    }
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Select Dates", tint = TealAccent)
                }
            }

            // Cover photo selection (Thematic Gradient Cards)
            Text(
                text = "Choose App Theme / Cover Style",
                style = MaterialTheme.typography.titleMedium.copy(color = TealAccent, fontWeight = FontWeight.Bold)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CoverGradients.forEachIndexed { index, gradient ->
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(gradient)
                            .border(
                                width = if (selectedGradientIndex == index) 3.dp else 0.dp,
                                color = if (selectedGradientIndex == index) TextPrimary else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedGradientIndex = index }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save Button
            Button(
                onClick = {
                    if (name.isBlank()) {
                        validationError = "Trip title cannot be blank."
                    } else if (startTimestamp > endTimestamp) {
                        validationError = "Start date must be before end date."
                    } else {
                        viewModel.createTrip(
                            name = name,
                            startDate = startTimestamp,
                            endDate = endTimestamp,
                            description = description,
                            coverIndex = selectedGradientIndex,
                            onSuccess = { newId ->
                                onTripCreated(newId)
                            }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Start Planning",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
            }
        }
    }
}
