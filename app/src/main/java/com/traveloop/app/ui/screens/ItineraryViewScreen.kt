package com.traveloop.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveloop.app.data.model.ActivityItem
import com.traveloop.app.data.model.Stop
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryViewScreen(
    viewModel: TraveloopViewModel,
    tripId: Long,
    onBack: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToBudget: (Long) -> Unit,
    onNavigateToChecklist: (Long) -> Unit,
    onNavigateToShare: (Long) -> Unit
) {
    val trip by viewModel.selectedTrip.collectAsState()
    val stops by viewModel.selectedTripStops.collectAsState()
    val activities by viewModel.selectedTripActivities.collectAsState()

    var isListViewMode by remember { mutableStateOf(true) }
    var selectedStopIdFilter by remember { mutableStateOf<Long?>(null) }
    
    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

    LaunchedEffect(tripId) {
        viewModel.selectTrip(tripId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(trip?.name ?: "Loading Details...", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Itinerary & Activities", color = TextSecondary, fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDark)
            )
        },
        bottomBar = {
            // Screen specific sub-navigation: Budget, Checklist, Share
            Surface(
                color = SlateMedium,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    IconButtonWithLabel(
                        icon = Icons.Default.Payments,
                        label = "Budget",
                        onClick = { onNavigateToBudget(tripId) }
                    )
                    IconButtonWithLabel(
                        icon = Icons.Default.Checklist,
                        label = "Checklist",
                        onClick = { onNavigateToChecklist(tripId) }
                    )
                    IconButtonWithLabel(
                        icon = Icons.Default.Share,
                        label = "Share",
                        onClick = { onNavigateToShare(tripId) }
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
                .padding(16.dp)
        ) {
            // View Mode Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SlateMedium)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = { isListViewMode = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isListViewMode) IndigoPrimary else Color.Transparent,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text("Timeline List", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Button(
                    onClick = { isListViewMode = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isListViewMode) IndigoPrimary else Color.Transparent,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text("Filter By Stop", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isListViewMode) {
                // City Filter Tabs
                ScrollableTabRow(
                    selectedTabIndex = if (selectedStopIdFilter == null) 0 else stops.indexOfFirst { it.id == selectedStopIdFilter } + 1,
                    containerColor = Color.Transparent,
                    edgePadding = 0.dp,
                    divider = {},
                    indicator = {}
                ) {
                    Tab(
                        selected = selectedStopIdFilter == null,
                        onClick = { selectedStopIdFilter = null },
                        text = { Text("All Cities", fontWeight = FontWeight.Bold) },
                        selectedContentColor = TealAccent,
                        unselectedContentColor = TextSecondary
                    )
                    stops.forEach { stop ->
                        Tab(
                            selected = selectedStopIdFilter == stop.id,
                            onClick = { selectedStopIdFilter = stop.id },
                            text = { Text(stop.cityName, fontWeight = FontWeight.Bold) },
                            selectedContentColor = TealAccent,
                            unselectedContentColor = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Timeline details list
            val filteredStops = if (isListViewMode || selectedStopIdFilter == null) {
                stops
            } else {
                stops.filter { it.id == selectedStopIdFilter }
            }

            if (filteredStops.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No stops in this view.", color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onNavigateToSearch,
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Text("Find Things to Do")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredStops) { stop ->
                        val stopActivities = activities.filter { it.stopId == stop.id }
                        StopItineraryGroup(
                            stop = stop,
                            activities = stopActivities,
                            dateFormat = dateFormat,
                            onToggleActivity = { viewModel.toggleActivitySelection(it) },
                            onDeleteActivity = { viewModel.deleteActivityItem(it.id) },
                            onAddActivityClick = onNavigateToSearch
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StopItineraryGroup(
    stop: Stop,
    activities: List<ActivityItem>,
    dateFormat: SimpleDateFormat,
    onToggleActivity: (ActivityItem) -> Unit,
    onDeleteActivity: (ActivityItem) -> Unit,
    onAddActivityClick: () -> Unit
) {
    val selectedActivities = activities.filter { it.isSelected }

    Column(modifier = Modifier.fillMaxWidth()) {
        // City Header
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateMedium),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = TealAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stop.cityName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${dateFormat.format(Date(stop.startDate))} - ${dateFormat.format(Date(stop.endDate))} (${stop.country})",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Activities List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp)
        ) {
            if (selectedActivities.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateMedium.copy(alpha = 0.5f))
                        .clickable { onAddActivityClick() }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("No activities selected for this stop.", color = TextSecondary, fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Add", color = TealAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.Add, contentDescription = null, tint = TealAccent, modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                selectedActivities.forEach { activity ->
                    ActivityRowItem(
                        activity = activity,
                        onToggle = { onToggleActivity(activity) },
                        onDelete = { onDeleteActivity(activity) }
                    )
                }
                
                // Quick add button row
                TextButton(
                    onClick = onAddActivityClick,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = TealAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Activity", color = TealAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ActivityRowItem(
    activity: ActivityItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateMedium.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = activity.isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = IndigoPrimary, uncheckedColor = TextSecondary)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${activity.durationMinutes} min", color = TextSecondary, fontSize = 12.sp)
                    }
                    Text(
                        text = if (activity.cost == 0.0) "Free" else "$${String.format("%.2f", activity.cost)}",
                        color = TealAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CoralWarning.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun IconButtonWithLabel(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = TextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
    }
}
