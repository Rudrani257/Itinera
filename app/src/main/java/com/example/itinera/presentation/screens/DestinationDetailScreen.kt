@file:OptIn(ExperimentalLayoutApi::class)

package com.example.itinera.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.itinera.data.local.OfflinePlacesProvider
import com.example.itinera.data.local.StateImageRepository
import com.example.itinera.presentation.viewmodel.ThemeViewModel

@Composable
fun DestinationDetailScreen(
    themeViewModel: ThemeViewModel,
    destinationId: String,
    onBack: () -> Unit
) {
    val stateName = destinationId
    val context = LocalContext.current

    val stateDashboardItem = remember(stateName) {
        dashboardStates.find { it.name.equals(stateName, ignoreCase = true) }
    }
    val stateImages by produceState(initialValue = StateImageRepository.headerImagesFor(stateName), key1 = stateName) {
        value = StateImageRepository.resolveImagesFor(stateName).ifEmpty {
            StateImageRepository.headerImagesFor(stateName)
        }
    }
    val categorizedPlaces = remember(stateName) {
        OfflinePlacesProvider.getPlacesForState(stateName).groupBy { it.category }
    }

    val uiState by themeViewModel.uiState.collectAsState()

    GradientScaffold(destination = uiState.destinationTheme, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    DetailCarousel(
                        images = stateImages,
                        requestSource = "state-detail|${stateName.lowercase()}|header",
                        fallbackTitle = stateName
                    )

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopStart)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(24.dp)
                    ) {
                        Text(
                            text = stateName,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        stateDashboardItem?.let { item ->
                            Text(
                                text = "${item.region} | ${item.tag}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SeasonalityIndicator(
                            status = "Best Time to Visit",
                            period = "Sept - March",
                            modifier = Modifier.weight(1f)
                        )

                        GlassCard(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "★ ${stateDashboardItem?.rating ?: "4.7"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Heritage", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            if (categorizedPlaces.isNotEmpty()) {
                categorizedPlaces.entries.forEach { (categoryName, places) ->
                    item(key = categoryName) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = categoryName.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                places.forEach { place ->
                                    key(place.id) {
                                        ExplorerPlaceCard(
                                            place = place,
                                            onMapClick = { openSearchInMaps(context, "${place.name}, ${place.city}") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No data available", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}
