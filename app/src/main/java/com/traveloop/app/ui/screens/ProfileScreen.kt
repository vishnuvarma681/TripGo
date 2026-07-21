package com.traveloop.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.traveloop.app.ui.theme.*
import com.traveloop.app.ui.viewmodel.TraveloopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: TraveloopViewModel,
    onLogoutSuccess: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val scrollState = rememberScrollState()

    var showLanguageDropdown by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English (US)") }
    
    var showDeleteAccountWarning by remember { mutableStateOf(false) }

    if (showDeleteAccountWarning) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountWarning = false },
            title = { Text("Delete Account?", color = TextPrimary) },
            text = { Text("Are you absolutely sure you want to delete your Traveloop account? This action is permanent and all your custom itineraries will be lost forever.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAccount {
                        onLogoutSuccess()
                    }
                    showDeleteAccountWarning = false
                }) {
                    Text("Delete Account", color = CoralWarning, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountWarning = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SlateMedium
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
            // Profile details card
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(IndigoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(32.dp))
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column {
                        Text(
                            text = currentUser?.displayName ?: "Explorer",
                            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = currentUser?.email ?: "no-email@traveloop.com",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }
            }

            // General Settings options
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Preferences", style = MaterialTheme.typography.titleMedium.copy(color = TealAccent, fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 12.dp))
                    
                    // Language settings selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLanguageDropdown = true }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = TextPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Application Language", color = TextPrimary)
                        }
                        
                        Box {
                            Text(selectedLanguage, color = TealAccent, fontWeight = FontWeight.Bold)
                            DropdownMenu(
                                expanded = showLanguageDropdown,
                                onDismissRequest = { showLanguageDropdown = false },
                                modifier = Modifier.background(SlateMedium)
                            ) {
                                val languages = listOf("English (US)", "Español", "Français", "Deutsch")
                                languages.forEach { lang ->
                                    DropdownMenuItem(
                                        text = { Text(lang, color = TextPrimary) },
                                        onClick = {
                                            selectedLanguage = lang
                                            showLanguageDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Divider(color = SlateLight, modifier = Modifier.padding(vertical = 4.dp))

                    // Account Actions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.logout {
                                    onLogoutSuccess()
                                }
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, tint = CoralWarning)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Log Out Session", color = CoralWarning, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Favorite list card
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Saved Locations", style = MaterialTheme.typography.titleMedium.copy(color = TealAccent, fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 12.dp))
                    
                    val favorites = listOf("Paris, France", "Tokyo, Japan", "Rome, Italy")
                    favorites.forEach { fav ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color.Yellow, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(fav, color = TextPrimary)
                            }
                            Text("Favorited", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Danger settings area
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Danger Zone", style = MaterialTheme.typography.titleMedium.copy(color = CoralWarning, fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 12.dp))
                    
                    Button(
                        onClick = { showDeleteAccountWarning = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralWarning),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Permanently Delete Account", fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}
