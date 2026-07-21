package com.traveloop.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareScreen(
    viewModel: TraveloopViewModel,
    tripId: Long,
    onBack: () -> Unit
) {
    val trip by viewModel.selectedTrip.collectAsState()
    val stops by viewModel.selectedTripStops.collectAsState()
    val activities by viewModel.selectedTripActivities.collectAsState()

    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    val shareLink = "https://traveloop.app/share/$tripId"
    var showCopyFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(tripId) {
        viewModel.selectTrip(tripId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Share Itinerary", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // General Info Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Share Your Adventures!",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Generate a public web link so friends and family can view your travel itinerary online, see day plans, and copy destinations to their account.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Link visualizer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SlateLight)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = shareLink,
                            color = TealAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Traveloop Itinerary Link", shareLink)
                                clipboard.setPrimaryClip(clip)
                                showCopyFeedback = true
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Link", tint = TextPrimary)
                        }
                    }

                    if (showCopyFeedback) {
                        Text(
                            text = "Copied to clipboard!",
                            color = TealAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            // Share Preview section title
            Text(
                text = "Itinerary Summary Preview",
                style = MaterialTheme.typography.titleMedium.copy(color = TealAccent, fontWeight = FontWeight.Bold)
            )

            // Preview Itinerary Scroll
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Trip Details
                    Text(
                        text = trip?.name ?: "Loading preview...",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    if (trip != null) {
                        Text(
                            text = "${dateFormat.format(Date(trip!!.startDate))} - ${dateFormat.format(Date(trip!!.endDate))}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = SlateLight)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (stops.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No stops added yet in this preview.", color = TextSecondary)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(stops) { stop ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(IndigoPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${stops.indexOf(stop) + 1}",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = stop.cityName,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "${stop.country} (${dateFormat.format(Date(stop.startDate))} to ${dateFormat.format(Date(stop.endDate))})",
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                        
                                        val stopActivities = activities.filter { it.stopId == stop.id && it.isSelected }
                                        if (stopActivities.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            stopActivities.forEach { act ->
                                                Text(
                                                    text = "• ${act.name}",
                                                    color = TextSecondary,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
