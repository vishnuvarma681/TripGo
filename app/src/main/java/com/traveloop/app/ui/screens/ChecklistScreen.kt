package com.traveloop.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveloop.app.data.model.PackingItem
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(
    viewModel: TraveloopViewModel,
    tripId: Long,
    onBack: () -> Unit
) {
    val items by viewModel.selectedTripPackingItems.collectAsState()
    
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var newItemName by remember { mutableStateOf("") }
    
    // Add custom item category dropdown selection
    val categories = listOf("Clothing", "Toiletries", "Documents", "Electronics", "Other")
    var selectedNewCategory by remember { mutableStateOf("Clothing") }
    var expandedDropdown by remember { mutableStateOf(false) }

    LaunchedEffect(tripId) {
        viewModel.selectTrip(tripId)
    }

    val filteredItems = if (selectedCategoryFilter == "All") {
        items
    } else {
        items.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Packing Checklist", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.resetPackingChecklist() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset Checklist", tint = TealAccent)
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
            // Category scroll filters
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                val filters = listOf("All") + categories
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedCategoryFilter == filter,
                        onClick = { selectedCategoryFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndigoPrimary,
                            selectedLabelColor = TextPrimary,
                            containerColor = SlateMedium,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            // Checklist list items
            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No packing items in this category.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredItems) { item ->
                        PackingRowItem(
                            item = item,
                            onToggle = { viewModel.togglePackingItem(item) },
                            onDelete = { viewModel.removePackingItem(item) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Custom Item Form
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Add Custom Packing Item", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newItemName,
                            onValueChange = { newItemName = it },
                            placeholder = { Text("e.g. Hiking shoes", fontSize = 14.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextSecondary,
                                focusedBorderColor = IndigoPrimary,
                                unfocusedBorderColor = SlateLight
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        // Dropdown selection for category
                        Box {
                            Button(
                                onClick = { expandedDropdown = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SlateLight)
                            ) {
                                Text(selectedNewCategory, color = TextPrimary, fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = expandedDropdown,
                                onDismissRequest = { expandedDropdown = false },
                                modifier = Modifier.background(SlateMedium)
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat, color = TextPrimary) },
                                        onClick = {
                                            selectedNewCategory = cat
                                            expandedDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                if (newItemName.isNotBlank()) {
                                    viewModel.addCustomPackingItem(newItemName, selectedNewCategory)
                                    newItemName = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = IndigoPrimary)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Item", tint = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PackingRowItem(
    item: PackingItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (item.isPacked) SlateMedium.copy(alpha = 0.5f) else SlateMedium
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isPacked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = TealAccent, uncheckedColor = TextSecondary)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.itemName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (item.isPacked) TextSecondary else TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (item.isPacked) TextDecoration.LineThrough else null
                    )
                )
                Text(
                    text = item.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "Delete", tint = CoralWarning.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
            }
        }
    }
}
