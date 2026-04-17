package com.example.itinera.presentation.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.example.itinera.R
import com.example.itinera.presentation.viewmodel.PlannerViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlannerPreferencesScreen(
    viewModel: PlannerViewModel,
    onGenerateComplete: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var showDatePicker by remember { mutableStateOf(false) }

    // Loading transition side-effect
    LaunchedEffect(uiState.isGenerating, uiState.itineraryResult) {
        if (!uiState.isGenerating && uiState.itineraryResult != null) {
            onGenerateComplete()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            contentPadding = PaddingValues(top = 40.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Design your journey",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2C3E50)
                    )
                    Text(
                        text = "Tell us what you love, and let our engine craft a perfect, localized itinerary for you.",
                        fontSize = 16.sp,
                        color = Color(0xFF34495E),
                        lineHeight = 22.sp
                    )
                }
            }

            // Route & Dates Card
            item {
                PremiumCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SectionTitle("Where form & to?")
                        
                        AutoSuggestField(
                            value = uiState.source,
                            suggestions = viewModel.indianLocations,
                            onValueChange = viewModel::updateSource,
                            label = "Source (e.g. Mumbai)"
                        )
                        
                        AutoSuggestField(
                            value = uiState.destination,
                            suggestions = viewModel.indianStates,
                            onValueChange = viewModel::updateDestination,
                            label = "Destination (e.g. Udaipur)"
                        )

                        TextButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp).border(1.dp, Color.White.copy(0.6f), RoundedCornerShape(16.dp)).background(Color.White.copy(0.4f), RoundedCornerShape(16.dp))
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF2C3E50))
                            Spacer(Modifier.width(8.dp))
                            val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
                            val dateText = if (uiState.startDate != null && uiState.endDate != null) {
                                "${uiState.startDate!!.format(formatter)} - ${uiState.endDate!!.format(formatter)}"
                            } else {
                                "Select Travel Dates"
                            }
                            Text(dateText, color = Color(0xFF2C3E50), fontSize = 16.sp)
                        }
                    }
                }
            }

            // Transport Medium
            item {
                PremiumCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("Transport medium")
                        val transports = listOf(
                            "Flight" to Icons.Default.Flight,
                            "Train" to Icons.Default.DirectionsTransit,
                            "Bus" to Icons.Default.DirectionsBus,
                            "Car" to Icons.Default.DirectionsCar,
                            "Self-Drive" to Icons.Default.DirectionsCar,
                            "Ship" to Icons.Default.DirectionsBoat
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for ((label, icon) in transports) {
                                MultiSelectIconChip(
                                    label = label,
                                    icon = icon,
                                    selected = uiState.transportMediums.contains(label),
                                    onToggle = { viewModel.toggleTransport(label) }
                                )
                            }
                        }
                    }
                }
            }

            // Style & Group
            item {
                PremiumCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SectionTitle("Travel style")
                        
                        Text("Budget", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF34495E))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Low", "Medium", "High").forEach { budget ->
                                SingleSelectChip(
                                    label = budget,
                                    selected = uiState.budget == budget,
                                    onSelect = { viewModel.setBudget(budget) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        
                        Text("Pace", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF34495E))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Low", "Medium", "High").forEach { pace ->
                                SingleSelectChip(
                                    label = pace,
                                    selected = uiState.travelPace == pace,
                                    onSelect = { viewModel.setPace(pace) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.groupSize,
                            onValueChange = viewModel::setGroupSize,
                            label = { Text("Group Size") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null) },
                            colors = premiumTextFieldColors(),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }

            // Interests & Diet
            item {
                PremiumCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SectionTitle("Dietary Preferences")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Veg", "Jain", "Non-Veg", "Vegan").forEach { diet ->
                                MultiSelectChip(
                                    label = diet,
                                    selected = uiState.dietaryPreferences.contains(diet),
                                    onToggle = { viewModel.toggleDietary(diet) }
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        SectionTitle("Primary Interests")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Adventure", "Beach", "Mountains", "Relax", "Culture", "Food", "History", "Nightlife", "Wildlife").forEach { interest ->
                                MultiSelectChip(
                                    label = interest,
                                    selected = uiState.interests.contains(interest),
                                    onToggle = { viewModel.toggleInterest(interest) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Generate Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.9f))))
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.sendInstantNotification("Test Destination") },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF607D8B))
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Send Test Notification", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.generateItinerary() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .shadow(16.dp, RoundedCornerShape(32.dp), spotColor = Color(0x6600B4D8)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    enabled = !uiState.isGenerating
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    if (uiState.isGenerating) listOf(Color(0xFF9E9E9E), Color(0xFF757575)) else listOf(Color(0xFFFF9A9E), Color(0xFFFECFEF), Color(0xFF00B4D8))
                                ),
                                shape = RoundedCornerShape(32.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (uiState.isGenerating) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                Text("Curating magic...", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                                Text("Generate Itinerary", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = uiState.startDate?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli(),
            initialSelectedEndDateMillis = uiState.endDate?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val startId = datePickerState.selectedStartDateMillis
                    val endId = datePickerState.selectedEndDateMillis
                    if (startId != null && endId != null) {
                        viewModel.setDateRange(
                            Instant.ofEpochMilli(startId).atZone(ZoneId.systemDefault()).toLocalDate(),
                            Instant.ofEpochMilli(endId).atZone(ZoneId.systemDefault()).toLocalDate()
                        )
                    }
                    showDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DateRangePicker(state = datePickerState, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50))
}

@Composable
private fun PremiumCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x22000000), spotColor = Color(0x11000000))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.65f))
            .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutoSuggestField(value: String, suggestions: List<String>, onValueChange: (String) -> Unit, label: String) {
    var expanded by remember { mutableStateOf(false) }
    val filtered = suggestions.filter { it.contains(value, ignoreCase = true) && it != value }

    ExposedDropdownMenuBox(
        expanded = expanded && filtered.isNotEmpty(),
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { 
                onValueChange(it)
                expanded = true
            },
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            colors = premiumTextFieldColors(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded && filtered.isNotEmpty(),
            onDismissRequest = { expanded = false }
        ) {
            filtered.take(5).forEach { selection ->
                DropdownMenuItem(
                    text = { Text(selection) },
                    onClick = {
                        onValueChange(selection)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SingleSelectChip(label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    val bg = if (selected) Color(0xFF00B4D8).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.4f)
    val border = if (selected) Color(0xFF00B4D8) else Color.White.copy(alpha = 0.6f)
    Text(
        text = label,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable { onSelect() }
            .padding(vertical = 12.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) Color(0xFF0077B6) else Color(0xFF2C3E50)
    )
}

@Composable
private fun MultiSelectChip(label: String, selected: Boolean, onToggle: () -> Unit) {
    val bg = if (selected) Color(0xFFE83F6F).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.4f)
    val border = if (selected) Color(0xFFE83F6F) else Color.White.copy(alpha = 0.6f)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFE83F6F))
        if (selected) Spacer(Modifier.width(6.dp))
        Text(label, color = if (selected) Color(0xFFE83F6F) else Color(0xFF2C3E50), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun MultiSelectIconChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onToggle: () -> Unit) {
    val bg = if (selected) Color(0xFFF4A261).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.4f)
    val border = if (selected) Color(0xFFF4A261) else Color.White.copy(alpha = 0.6f)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) Color(0xFFD62828) else Color(0xFF34495E))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, color = if (selected) Color(0xFFD62828) else Color(0xFF34495E), fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun premiumTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White.copy(alpha = 0.8f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
    focusedBorderColor = Color(0xFF00B4D8),
    unfocusedBorderColor = Color.White.copy(alpha = 0.8f),
    focusedLabelColor = Color(0xFF0077B6),
    unfocusedLabelColor = Color(0xFF34495E)
)
