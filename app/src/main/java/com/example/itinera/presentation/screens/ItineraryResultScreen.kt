package com.example.itinera.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WbSunny
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import android.speech.tts.TextToSpeech
import java.util.Locale
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.itinera.R
import com.example.itinera.presentation.viewmodel.PlannerViewModel
import androidx.compose.ui.platform.LocalContext

private fun launchGoogleMaps(context: Context, lat: Double, lng: Double, label: String) {
    val uri = if (lat != 0.0 && lng != 0.0) {
        "geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})"
    } else {
        "geo:0,0?q=${Uri.encode(label)}"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    intent.setPackage("com.google.android.apps.maps")
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        intent.setPackage(null)
        context.startActivity(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryResultScreen(
    viewModel: PlannerViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val itinerary = uiState.itineraryResult ?: return
    val context = LocalContext.current

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
            }
        }
        tts = textToSpeech
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (isPlaying) {
                        tts?.stop()
                        isPlaying = false
                    } else {
                        val fullPlanBuilder = StringBuilder()
                        fullPlanBuilder.append("Your journey to ${itinerary.destination}. ")
                        itinerary.days.forEach { day ->
                            fullPlanBuilder.append("Day ${day.dayNumber}. ")
                            day.activities.forEach { act ->
                                fullPlanBuilder.append("At ${act.arrivalTime}, you will visit ${act.title}. ")
                            }
                        }
                        tts?.speak(fullPlanBuilder.toString(), TextToSpeech.QUEUE_FLUSH, null, "plan_tts")
                        isPlaying = true
                    }
                },
                icon = { Icon(if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = "Play Narration") },
                text = { Text(if (isPlaying) "Stop Narration" else "Play Narration") },
                containerColor = Color(0xFFE83F6F),
                contentColor = Color.White
            )
        }
    ) { padding ->
        GradientScaffold(
            destination = itinerary.destination,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bg_travel),
                        contentDescription = "Destination Hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.3f), Color.Transparent, Color(0xFFE3F2FD).copy(0.9f))))
                    )
                    
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(8.dp)
                            .background(Color.Black.copy(0.3f), RoundedCornerShape(50))
                            .clickable { onBack() }
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(itinerary.destination, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1D263B))
                        
                        // Weather Snippet
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(0.7f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(itinerary.weather, fontSize = 14.sp, color = Color(0xFF34495E), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Summary & Details
            item {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // AI Summary Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = Color(0x33000000), spotColor = Color(0x22000000))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(0.75f))
                            .border(1.dp, Color.White.copy(0.9f), RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFE83F6F))
                                Spacer(Modifier.width(8.dp))
                                Text("AI Trip Summary", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(itinerary.summary, fontSize = 15.sp, color = Color(0xFF34495E), lineHeight = 22.sp)
                        }
                    }

                    // Place Details Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = Color(0x33000000), spotColor = Color(0x22000000))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFE0F7FA).copy(0.6f))
                            .border(1.dp, Color.White.copy(0.9f), RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFF0077B6))
                                Spacer(Modifier.width(8.dp))
                                Text("Destination Highlights", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0077B6))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(itinerary.placeDetails, fontSize = 15.sp, color = Color(0xFF34495E), lineHeight = 22.sp)
                        }
                    }
                }
            }

            // Day-wise structured plan
            item {
                Text(
                    "Your Day-wise Plan",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1D263B),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                )
            }

            items(itinerary.days) { day ->
                Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)) {
                    Text("Day ${day.dayNumber} • ${day.dateLabel}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE83F6F))
                    Text(day.headline, fontSize = 15.sp, color = Color(0xFF34495E), modifier = Modifier.padding(bottom = 12.dp))

                    day.activities.forEachIndexed { index, activity ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = Color(0x22000000))
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(0.85f))
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFE83F6F).copy(0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("${activity.arrivalTime} - ${activity.departureTime}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD62828))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Est. ${activity.timeRequiredMins} mins", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                }
                                Spacer(Modifier.height(10.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { launchGoogleMaps(context, activity.lat, activity.lng, activity.title) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(activity.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50), modifier = Modifier.weight(1f))
                                    Icon(Icons.Default.Map, contentDescription = "Open in Maps", tint = Color(0xFF00B4D8), modifier = Modifier.size(20.dp))
                                }
                                
                                Spacer(Modifier.height(4.dp))
                                Text(activity.description, fontSize = 14.sp, color = Color(0xFF34495E), lineHeight = 20.sp)
                                Spacer(Modifier.height(12.dp))
                                
                                if (activity.nearby.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp).padding(top = 2.dp), tint = Color(0xFF0077B6))
                                        Spacer(Modifier.width(4.dp))
                                        Column {
                                            Text("Nearby Points:", fontSize = 13.sp, color = Color(0xFF0077B6), fontWeight = FontWeight.Medium)
                                            Spacer(Modifier.height(4.dp))
                                            @OptIn(ExperimentalLayoutApi::class)
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                activity.nearby.forEach { nearbyPlace ->
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color(0xFFE3F2FD))
                                                            .clickable { launchGoogleMaps(context, 0.0, 0.0, "${activity.title} $nearbyPlace") }
                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(nearbyPlace, fontSize = 12.sp, color = Color(0xFF0077B6))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                
                                Spacer(Modifier.height(12.dp))
                                Divider(color = Color.LightGray.copy(0.5f))
                                Spacer(Modifier.height(8.dp))
                                Text("Activity Status:", fontSize = 13.sp, color = Color.Gray)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val isPending = activity.status == com.example.itinera.data.ActivityStatus.PENDING
                                    FilterChip(
                                        selected = isPending,
                                        onClick = { 
                                            if(activity.activityId.isNotEmpty()) {
                                                viewModel.updateActivityStatus(activity.activityId, itinerary.tripId, com.example.itinera.data.ActivityStatus.PENDING) 
                                            }
                                        },
                                        label = { Text("Pending") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFE3F2FD))
                                    )
                                    val isVisited = activity.status == com.example.itinera.data.ActivityStatus.VISITED
                                    FilterChip(
                                        selected = isVisited,
                                        onClick = { 
                                            if(activity.activityId.isNotEmpty()) {
                                                viewModel.updateActivityStatus(activity.activityId, itinerary.tripId, com.example.itinera.data.ActivityStatus.VISITED) 
                                            }
                                        },
                                        label = { Text("Visited") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFE8F5E9))
                                    )
                                    val isSkipped = activity.status == com.example.itinera.data.ActivityStatus.SKIPPED
                                    FilterChip(
                                        selected = isSkipped,
                                        onClick = { 
                                            if(activity.activityId.isNotEmpty()) {
                                                viewModel.updateActivityStatus(activity.activityId, itinerary.tripId, com.example.itinera.data.ActivityStatus.SKIPPED) 
                                            }
                                        },
                                        label = { Text("Skipped") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFEBEE))
                                    )
                                }
                            }
                        }
                        
                        // Transit Node (if not last)
                        if (index < day.activities.lastIndex) {
                            val nextActivity = day.activities[index + 1]
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.width(3.dp).height(12.dp).background(Color.Gray.copy(0.3f), RoundedCornerShape(50)))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, Color(0xFF00B4D8).copy(0.3f), RoundedCornerShape(12.dp)).background(Color.White.copy(0.8f)).padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF00B4D8))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${activity.transitTimeToNextMins} min transit to next locale", fontSize = 12.sp, color = Color(0xFF00B4D8), fontWeight = FontWeight.SemiBold)
                                }
                                Box(modifier = Modifier.width(3.dp).height(12.dp).background(Color.Gray.copy(0.3f), RoundedCornerShape(50)))
                            }
                        }
                    }
                }
            }
        }
    }
}
}
