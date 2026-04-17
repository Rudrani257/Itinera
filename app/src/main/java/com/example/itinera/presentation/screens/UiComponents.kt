package com.example.itinera.presentation.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.CachePolicy
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import com.example.itinera.R
import com.example.itinera.data.DestinationCard
import com.example.itinera.data.local.PlaceImageResolver
import com.example.itinera.domain.models.PlaceCategory
import com.example.itinera.domain.models.PlaceEntity
import com.example.itinera.ui.theme.*

@Composable
fun ExplorerPlaceCard(
    place: PlaceEntity,
    onMapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val requestIdentity = remember(place.id, place.name, place.city, place.state, place.clusterRegion) {
        buildItemIdentity(
            source = "place",
            keys = listOf(place.id, place.name, place.city, place.state, place.clusterRegion)
        )
    }
    Card(
        modifier = modifier
            .width(220.dp)
            .height(280.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        val imageUrl by produceState<String?>(initialValue = null, key1 = requestIdentity) {
            value = PlaceImageResolver.resolve(place) ?: place.imageUrl.takeIf { it.isNotBlank() }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            PlaceImageFallback(place = place, modifier = Modifier.fillMaxSize())
            ItemScopedRemoteImage(
                imageUrl = imageUrl,
                requestIdentity = requestIdentity,
                contentDescription = place.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                fallbackContent = {
                    PlaceImageFallback(place = place, modifier = Modifier.fillMaxSize())
                }
            )
            
            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            ),
                            startY = 300f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = place.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 2,
                    lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = onMapClick,
                    modifier = Modifier.fillMaxWidth().height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent.copy(alpha = 0.9f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("View on Map", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun PlaceImageFallback(
    place: PlaceEntity,
    modifier: Modifier = Modifier
) {
    val colors = when (place.category) {
        PlaceCategory.SIGHTSEEING -> listOf(Color(0xFF8C6A43), Color(0xFFD8B07A))
        PlaceCategory.TEMPLE -> listOf(Color(0xFF7A3E3E), Color(0xFFE8C1A0))
        PlaceCategory.CULTURE -> listOf(Color(0xFF4D5C7A), Color(0xFFD3B6A6))
        PlaceCategory.NATURE, PlaceCategory.HIDDEN_GEM, PlaceCategory.RELAXATION -> listOf(Color(0xFF3E6B5A), Color(0xFF9FD7B1))
        PlaceCategory.VIEWPOINT -> listOf(Color(0xFF526C86), Color(0xFFC3D5E8))
        PlaceCategory.DINING -> listOf(Color(0xFF8A5334), Color(0xFFF2C078))
        PlaceCategory.SHOPPING -> listOf(Color(0xFF6F4C7B), Color(0xFFE0BDD8))
    }

    Box(
        modifier = modifier.background(Brush.linearGradient(colors))
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(42.dp)
            )
            Text(
                text = place.state,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.95f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = place.category.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ItemScopedRemoteImage(
    imageUrl: String?,
    requestIdentity: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackContent: @Composable BoxScope.() -> Unit = {
        ImageFailurePlaceholder(modifier = Modifier.fillMaxSize())
    }
) {
    val context = LocalContext.current

    if (imageUrl.isNullOrBlank()) {
        Box(modifier = modifier) {
            fallbackContent()
        }
        return
    }

    key(requestIdentity) {
        SubcomposeAsyncImage(
            model = buildStrictImageRequest(
                context = context,
                imageUrl = imageUrl,
                requestIdentity = requestIdentity
            ),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            loading = {
                Box(modifier = Modifier.fillMaxSize())
            },
            success = {
                SubcomposeAsyncImageContent()
            },
            error = {
                Box(modifier = Modifier.fillMaxSize()) {
                    fallbackContent()
                }
            }
        )
    }
}

private fun buildStrictImageRequest(
    context: android.content.Context,
    imageUrl: String,
    requestIdentity: String
): ImageRequest {
    return ImageRequest.Builder(context)
        .data(imageUrl)
        .crossfade(true)
        .memoryCachePolicy(CachePolicy.DISABLED)
        .diskCachePolicy(CachePolicy.DISABLED)
        .networkCachePolicy(CachePolicy.DISABLED)
        .setParameter("request_identity", requestIdentity)
        .build()
}

private fun buildItemIdentity(
    source: String,
    keys: List<String>
): String {
    val normalizedKeys = keys.map { key ->
        key.lowercase().replace(Regex("\\s+"), " ").trim()
    }
    return "$source|${normalizedKeys.joinToString("|")}"
}

@Composable
private fun ImageFailurePlaceholder(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(Color(0xFFDCECF6), Color(0xFFF3E1E8), Color(0xFFD4E1C9))
            )
        )
    )
}

@Composable
fun StateBannerFallback(
    title: String,
    modifier: Modifier = Modifier
) {
    val colors = when {
        title.contains("goa", true) -> listOf(Color(0xFF76BFA4), Color(0xFFC8E6C9))
        title.contains("kashmir", true) -> listOf(Color(0xFF7D9AB5), Color(0xFFD8E6F2))
        title.contains("rajasthan", true) -> listOf(Color(0xFFB97B4B), Color(0xFFF2D1A6))
        title.contains("kerala", true) -> listOf(Color(0xFF5A8F69), Color(0xFFC1E1C5))
        else -> listOf(Color(0xFF607D8B), Color(0xFFCFD8DC))
    }

    Box(
        modifier = modifier.background(Brush.linearGradient(colors))
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))) {
            Image(
                painter = painterResource(id = R.drawable.bg_travel),
                contentDescription = null,
                modifier = Modifier.matchParentSize().blur(16.dp),
                contentScale = ContentScale.Crop,
                alpha = 0.15f
            )
            content()
        }
    }
}

@Composable
fun GradientScaffold(
    destination: String?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val destLower = destination?.lowercase() ?: ""
    val targetGradient = when {
        destLower.contains("goa") || destLower.contains("beach") || destLower.contains("kerala") -> listOf(Color(0xFFE8F5E9), Color(0xFFB3E5FC), Color(0xFFE1BEE7))
        destLower.contains("kashmir") || destLower.contains("mountain") || destLower.contains("leh") -> listOf(Color(0xFFF3E5F5), Color(0xFFBBDEFB), Color(0xFFE8EAF6))
        destLower.contains("rajasthan") || destLower.contains("jaipur") || destLower.contains("desert") -> listOf(Color(0xFFFFF3E0), Color(0xFFFFCCBC), Color(0xFFFFAB91))
        destLower.contains("city") || destLower.contains("mumbai") || destLower.contains("delhi") -> listOf(Color(0xFFF5F5F5), Color(0xFFCFD8DC), Color(0xFFE0E0E0))
        else -> listOf(Color(0xFFFFF8E1), Color(0xFFFCE4EC), Color(0xFFE3F2FD)) // Ivory, Pastel Pink, Light Blue
    }

    val animatedColor1 by animateColorAsState(targetGradient[0], tween(800), label = "c1")
    val animatedColor2 by animateColorAsState(targetGradient[1], tween(800), label = "c2")
    val animatedColor3 by animateColorAsState(targetGradient[2], tween(800), label = "c3")

    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.bg_travel),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize().blur(12.dp),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            animatedColor1.copy(alpha = 0.5f),
                            animatedColor2.copy(alpha = 0.6f),
                            animatedColor3.copy(alpha = 0.75f)
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun LogoMark(
    modifier: Modifier = Modifier,
    showWordmark: Boolean = false
) {
    val painter = painterResource(id = R.drawable.itinera_logo)
    Image(
        painter = painter,
        contentDescription = "Itinera logo",
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
fun BrandedHeader(
    greeting: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LogoMark(modifier = Modifier.size(62.dp), showWordmark = false)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
        )
    }
}

@Composable
fun MetricPill(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.70f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = GoldAccent)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ScenicHero(
    title: String,
    subtitle: String,
    themeKey: String,
    modifier: Modifier = Modifier,
    imageUrl: String? = null
) {
    Card(
        modifier = modifier.height(240.dp),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (imageUrl != null) {
                ItemScopedRemoteImage(
                    imageUrl = imageUrl,
                    requestIdentity = buildItemIdentity(
                        source = "destination-hero",
                        keys = listOf(title, subtitle, themeKey, imageUrl)
                    ),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    fallbackContent = {
                        StateBannerFallback(title = title, modifier = Modifier.fillMaxSize())
                    }
                )
            } else {
                // Background based on themeKey
                val background = when {
                    themeKey.contains("goa", true) -> listOf(Color(0xFF95C4C0), Color(0xFFF3E5D6))
                    themeKey.contains("kashmir", true) -> listOf(Color(0xFFB9CBD8), Color(0xFFEFF4F8))
                    themeKey.contains("rajasthan", true) -> listOf(Color(0xFFD5B596), Color(0xFFF5E8D8))
                    else -> listOf(Color(0xFFB7C6D9), Color(0xFFF7F1E8))
                }
                Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(background)))
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                            startY = 300f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun PremiumDestinationCarouselCard(
    destination: DestinationCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val images = remember(destination.imageUrls) { destination.imageUrls.filter { it.isNotBlank() } }
    val pagerState = rememberPagerState(pageCount = { images.size.coerceAtLeast(1) })

    // Auto-rotation logic
    LaunchedEffect(images.size) {
        if (images.size <= 1) return@LaunchedEffect
        while (true) {
            delay(4000)
            val nextPage = (pagerState.currentPage + 1) % images.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .width(280.dp)
            .height(400.dp),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            StateBannerFallback(title = destination.title, modifier = Modifier.fillMaxSize())
            if (images.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    ItemScopedRemoteImage(
                        imageUrl = images[page],
                        requestIdentity = buildItemIdentity(
                            source = "destination-carousel",
                            keys = listOf(destination.id, destination.title, destination.location, page.toString(), images[page])
                        ),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        fallbackContent = {
                            StateBannerFallback(title = destination.title, modifier = Modifier.fillMaxSize())
                        }
                    )
                }
            }

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            ),
                            startY = 500f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = destination.rating,
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = destination.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Text(
                    text = destination.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun SeasonalityIndicator(status: String, period: String, modifier: Modifier = Modifier) {
    val (color, label) = when (status) {
        "PEAK" -> Color(0xFF4CAF50) to "Peak Season"
        "SHOULDER" -> Color(0xFFFFC107) to "Shoulder Season"
        else -> Color(0xFF9E9E9E) to "Off Season"
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
            Text(period, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun MoodTagChip(tag: String, modifier: Modifier = Modifier) {
    val contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    val containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
    
    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        color = containerColor,
        border = BorderStroke(1.dp, outlineColor)
    ) {
        Text(
            text = tag,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}

@Composable
fun DetailCarousel(
    images: List<String>,
    modifier: Modifier = Modifier,
    requestSource: String = "detail-carousel",
    fallbackTitle: String? = null
) {
    val safeImages = images.filter { it.isNotBlank() }
    if (safeImages.isEmpty()) {
        ImageFailurePlaceholder(modifier = modifier.fillMaxWidth().height(340.dp))
        return
    }

    val pagerState = rememberPagerState(pageCount = { safeImages.size })

    Box(modifier = modifier.fillMaxWidth().height(340.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            ItemScopedRemoteImage(
                imageUrl = safeImages[page],
                requestIdentity = buildItemIdentity(
                    source = requestSource,
                    keys = listOf(page.toString(), safeImages[page])
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                fallbackContent = {
                    StateBannerFallback(
                        title = fallbackTitle ?: requestSource,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            )
        }

        // Immersive Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )

        // Pager Indicators
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(safeImages.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) Color.White else Color.White.copy(alpha = 0.4f)
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == iteration) 10.dp else 6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
fun PremiumDestinationGridCard(
    destination: DestinationCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val images = remember(destination.imageUrls) { destination.imageUrls.filter { it.isNotBlank() } }
    val pagerState = rememberPagerState(pageCount = { images.size.coerceAtLeast(1) })

    // Auto-rotation logic
    LaunchedEffect(images.size) {
        if (images.size <= 1) return@LaunchedEffect
        while (true) {
            delay(5000) // Slightly slower for grid items
            val nextPage = (pagerState.currentPage + 1) % images.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            StateBannerFallback(title = destination.title, modifier = Modifier.fillMaxSize())
            if (images.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    ItemScopedRemoteImage(
                        imageUrl = images[page],
                        requestIdentity = buildItemIdentity(
                            source = "destination-grid",
                            keys = listOf(destination.id, destination.title, destination.location, page.toString(), images[page])
                        ),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        fallbackContent = {
                            StateBannerFallback(title = destination.title, modifier = Modifier.fillMaxSize())
                        }
                    )
                }
            }

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f)
                            ),
                            startY = 300f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = destination.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Rating ${destination.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "|",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                    Text(
                        text = destination.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}


