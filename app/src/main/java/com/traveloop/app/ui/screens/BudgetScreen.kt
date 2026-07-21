package com.traveloop.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveloop.app.data.model.ActivityItem
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel
import kotlin.math.max

data class BudgetCategory(
    val name: String,
    val amount: Double,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: TraveloopViewModel,
    tripId: Long,
    onBack: () -> Unit
) {
    val trip by viewModel.selectedTrip.collectAsState()
    val stops by viewModel.selectedTripStops.collectAsState()
    val activities by viewModel.selectedTripActivities.collectAsState()

    var dailyBudgetLimitInput by remember { mutableStateOf("120") }
    val dailyLimit = dailyBudgetLimitInput.toDoubleOrNull() ?: 0.0

    val scrollState = rememberScrollState()

    LaunchedEffect(tripId) {
        viewModel.selectTrip(tripId)
    }

    // Calculations
    val tripDays = if (trip != null) {
        val diff = trip!!.endDate - trip!!.startDate
        max(1L, (diff / 86400000) + 1)
    } else {
        1L
    }

    // Distribute costs
    val selectedActivities = activities.filter { it.isSelected }
    val activitiesCost = selectedActivities.sumOf { it.cost }
    
    // Simulate other costs based on duration & destinations
    val accommodationCost = stops.size * 60.0 * tripDays.toDouble()
    val foodCost = tripDays.toDouble() * 35.0
    val transportCost = stops.size * 45.0
    
    val totalCost = activitiesCost + accommodationCost + foodCost + transportCost
    val averageCostPerDay = totalCost / tripDays

    val categories = listOf(
        BudgetCategory("Accommodation", accommodationCost, IndigoPrimary),
        BudgetCategory("Activities", activitiesCost, TealAccent),
        BudgetCategory("Meals & Food", foodCost, Color(0xFFF59E0B)), // Amber
        BudgetCategory("Transport", transportCost, CoralWarning)
    )

    // Estimate day-wise overruns
    val overBudgetDays = remember(activitiesCost, tripDays, dailyLimit) {
        val daysList = mutableListOf<Int>()
        for (day in 1..tripDays.toInt()) {
            // Allocate a portion of transport, stay, food + random distribution of activity costs
            val baseDayCost = (accommodationCost + foodCost + transportCost) / tripDays.toDouble()
            // Add activity costs dynamically (say, activities occur on day 2 or 3)
            val activityShare = if (day == 2 || day == 4) activitiesCost * 0.4 else activitiesCost * 0.1
            val totalDayEstimate = baseDayCost + activityShare
            
            if (totalDayEstimate > dailyLimit && dailyLimit > 0) {
                daysList.add(day)
            }
        }
        daysList
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget & Cost Breakdown", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // General Cost Summary Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Total Estimated Budget", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                    Text(
                        text = "$${String.format("%.2f", totalCost)}",
                        style = MaterialTheme.typography.headlineLarge.copy(color = TealAccent, fontWeight = FontWeight.Bold)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("TRIP DURATION", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            Text("$tripDays Days", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("AVG COST / DAY", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            Text("$${String.format("%.2f", averageCostPerDay)}", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Interactive/Custom Pie Chart using Canvas API
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Expense Allocation Share",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))

                    if (totalCost > 0) {
                        // Drawing custom Pie Chart using Canvas API
                        Canvas(
                            modifier = Modifier
                                .size(160.dp)
                                .padding(8.dp)
                        ) {
                            var startAngle = 0f
                            categories.forEach { cat ->
                                val sweepAngle = ((cat.amount / totalCost) * 360f).toFloat()
                                drawArc(
                                    color = cat.color,
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = true,
                                    size = Size(size.width, size.height)
                                )
                                startAngle += sweepAngle
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Legend Grid
                    categories.forEach { cat ->
                        val percent = if (totalCost > 0) (cat.amount / totalCost) * 100 else 0.0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(cat.color, shape = RoundedCornerShape(2.dp))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(cat.name, color = TextPrimary, fontSize = 14.sp)
                            }
                            Text(
                                text = "$${String.format("%.2f", cat.amount)} (${String.format("%.0f", percent)}%)",
                                color = TextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Target Budget Form / Warning Alerts
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Configure Budget Limits",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Set daily spending limits to receive alerts for over-budget stops.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = dailyBudgetLimitInput,
                        onValueChange = { dailyBudgetLimitInput = it },
                        label = { Text("Daily Budget Threshold ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextSecondary,
                            focusedBorderColor = IndigoPrimary,
                            unfocusedBorderColor = SlateLight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Warning Alerts list if dailyLimit is exceeded
                    if (overBudgetDays.isNotEmpty() && dailyLimit > 0) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CoralWarning.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = "Budget Exceeded", tint = CoralWarning)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Budget Overrun Alerts!",
                                        color = CoralWarning,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "The estimated spending for Day ${overBudgetDays.joinToString(", ")} exceeds your target allowance limit of $${dailyLimit}/day due to active activities schedules.",
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    } else if (dailyLimit > 0) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = TealAccent.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Awesome! You are currently on track to stay within your daily budget limit.",
                                    color = TealAccent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
