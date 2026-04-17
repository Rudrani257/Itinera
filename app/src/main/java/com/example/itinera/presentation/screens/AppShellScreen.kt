@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.example.itinera.presentation.screens

import android.Manifest
import android.app.Activity
import android.graphics.Bitmap
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.produceState
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.lazy.items
import com.example.itinera.R
import com.example.itinera.data.DestinationCard
import com.example.itinera.data.TimelineStop
import com.example.itinera.data.local.StateImageRepository
import com.example.itinera.presentation.viewmodel.RecommendationAction
import com.example.itinera.presentation.viewmodel.ThemeViewModel
import androidx.core.content.ContextCompat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

import com.example.itinera.presentation.viewmodel.PlannerViewModel
import com.example.itinera.data.EmergencyContact
import androidx.compose.ui.unit.sp

@Composable
fun AppShellScreen(
    themeViewModel: ThemeViewModel,
    plannerViewModel: PlannerViewModel,
    onOpenDestination: (String) -> Unit,
    onLaunchPlanner: () -> Unit,
    onLaunchItineraryResult: () -> Unit,
    onLogout: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val uiState by themeViewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf("create") }
    var showMenu by remember { mutableStateOf(false) }
    val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()

    val context = androidx.compose.ui.platform.LocalContext.current
    val db = remember(context) { com.example.itinera.data.AppDatabase.getDatabase(context) }
    val unreadCount by db.notificationDao().getUnreadCount().collectAsState(initial = 0)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> /* Handle safely explicitly avoiding crashes */ }
    )

    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val permissionStatus = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            if (permissionStatus != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Scaffold(
        topBar = {
            if (selectedTab == "create" || selectedTab == "profile") {
                androidx.compose.material3.TopAppBar(
                    title = { Text(if (selectedTab == "create") "Explore" else "Profile", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = onOpenNotifications) {
                            if (unreadCount > 0) {
                                androidx.compose.material3.BadgedBox(
                                    badge = { androidx.compose.material3.Badge { Text(unreadCount.toString()) } }
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                                }
                            } else {
                                Icon(Icons.Filled.NotificationsNone, contentDescription = "Notifications")
                            }
                        }

                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Toggle Theme") },
                                onClick = {
                                    showMenu = false
                                    themeViewModel.toggleTheme(isSystemDark)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Logout") },
                                onClick = {
                                    showMenu = false
                                    onLogout()
                                }
                            )
                        }
                    },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)) {
                uiState.tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.key,
                        onClick = { selectedTab = tab.key },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = tab.label,
                                maxLines = 1,
                                softWrap = false,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
                                fontSize = 10.sp
                            )
                        }
                    )
                }
            }
        }
    ) { padding ->
        GradientScaffold(
            destination = uiState.destinationTheme,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                "preferences" -> PlannerPreferencesScreen(
                    viewModel = plannerViewModel,
                    onGenerateComplete = onLaunchItineraryResult
                )
                "tools" -> TravelToolsTab(themeViewModel)
                "mytrips" -> MyTripsTab(plannerViewModel, onLaunchItineraryResult)
                "community" -> CommunityTab(themeViewModel)
                "profile" -> ProfileTab(themeViewModel)
                else -> CreateTab(themeViewModel, onOpenDestination, onLaunchPlanner)
            }
        }
    }
}

data class StateDashboardItem(
    val id: String,
    val name: String,
    val region: String,
    val tag: String,
    val rating: String,
    val images: List<String>
)

val dashboardStates = listOf(
    StateDashboardItem("rj", "Rajasthan", "North India", "Royal Heritage", "4.9", StateImageRepository.headerImagesFor("Rajasthan")),
    StateDashboardItem("goa", "Goa", "West India", "Coastal Vibes", "4.8", StateImageRepository.headerImagesFor("Goa")),
    StateDashboardItem("kl", "Kerala", "South India", "Backwaters", "4.9", StateImageRepository.headerImagesFor("Kerala")),
    StateDashboardItem("ks", "Kashmir", "North India", "Paradise", "4.9", StateImageRepository.headerImagesFor("Kashmir")),
    StateDashboardItem("dl", "Delhi", "North India", "Capital Heritage", "4.7", StateImageRepository.headerImagesFor("Delhi")),
    StateDashboardItem("mh", "Maharashtra", "West India", "Urban Skyline", "4.8", StateImageRepository.headerImagesFor("Maharashtra")),
    StateDashboardItem("gj", "Gujarat", "West India", "Vivid Deserts", "4.7", StateImageRepository.headerImagesFor("Gujarat")),
    StateDashboardItem("as", "Assam", "Northeast", "Tea Capital", "4.8", StateImageRepository.headerImagesFor("Assam")),
    StateDashboardItem("hp", "Himachal Pradesh", "North India", "Alpine Valleys", "4.9", StateImageRepository.headerImagesFor("Himachal Pradesh")),
    StateDashboardItem("tn", "Tamil Nadu", "South India", "Temple Heritage", "4.8", StateImageRepository.headerImagesFor("Tamil Nadu")),
    StateDashboardItem("ka", "Karnataka", "South India", "Ancient Ruins", "4.8", StateImageRepository.headerImagesFor("Karnataka")),
    StateDashboardItem("mg", "Meghalaya", "Northeast", "Cloud Above", "4.9", StateImageRepository.headerImagesFor("Meghalaya"))
)

@Composable
private fun CreateTab(
    themeViewModel: ThemeViewModel,
    onOpenDestination: (String) -> Unit,
    onLaunchPlanner: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandedHeader(
            greeting = "${themeViewModel.greeting()}, ${themeViewModel.displayName()}",
            subtitle = "Explore the vibrant states of India",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(dashboardStates, key = { it.id }) { state ->
                SwipeableStateGridCard(
                    stateItem = state,
                    onClick = { onOpenDestination(state.name) }
                )
            }
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun SwipeableStateGridCard(
    stateItem: StateDashboardItem,
    onClick: () -> Unit
) {
    val resolvedImages by produceState(initialValue = stateItem.images, key1 = stateItem.name) {
        value = StateImageRepository.resolveImagesFor(stateItem.name).ifEmpty { stateItem.images }
    }
    val images = resolvedImages.distinct().filter { it.isNotBlank() }
    val pagerState = rememberPagerState(pageCount = { images.size.coerceAtLeast(1) })

    androidx.compose.material3.Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable(onClick = onClick),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            StateBannerFallback(title = stateItem.name, modifier = Modifier.fillMaxSize())
            if (images.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    ItemScopedRemoteImage(
                        imageUrl = images[page],
                        requestIdentity = "state-header|${stateItem.id}|${stateItem.name}|${stateItem.region}|$page|${images[page]}",
                        contentDescription = stateItem.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        fallbackContent = {
                            StateBannerFallback(title = stateItem.name, modifier = Modifier.fillMaxSize())
                        }
                    )
                }
            }

            // Interaction indicators
            if (images.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(images.size) { iteration ->
                        val color = if (pagerState.currentPage == iteration) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.5f)
                        Box(modifier = Modifier.clip(CircleShape).background(color).size(4.dp))
                    }
                }
            }

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(androidx.compose.ui.graphics.Color.Transparent, androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.85f)),
                            startY = 200f
                        )
                    )
            )

            // Content
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = stateItem.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White,
                    maxLines = 1
                )
                Text(
                    text = "${stateItem.region} | ${stateItem.tag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.LightGray,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFFFFD700), modifier = Modifier.size(10.dp))
                    Text(" ${stateItem.rating}", style = MaterialTheme.typography.labelSmall, color = androidx.compose.ui.graphics.Color.White)
                }
            }
        }
    }
}

@Composable
private fun TravelToolsTab(themeViewModel: ThemeViewModel) {
    val uiState by themeViewModel.uiState.collectAsState()
    var receiptPreview by remember { mutableStateOf<Bitmap?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        receiptPreview = bitmap
        if (bitmap != null) themeViewModel.addExpenseFromCamera()
    }

    // States for inputs
    var checklistInput by rememberSaveable { mutableStateOf("") }
    var expenseTitle by rememberSaveable { mutableStateOf("") }
    var expenseAmount by rememberSaveable { mutableStateOf("") }
    var expenseCategory by rememberSaveable { mutableStateOf("Transport") }
    var splitCount by rememberSaveable { mutableStateOf(1) }
    val expenseCategories = listOf("Transport", "Stay", "Food", "Activities")

    var emergencyName by rememberSaveable { mutableStateOf("") }
    var emergencyPhone by rememberSaveable { mutableStateOf("") }

    val totalSpent = uiState.expenses.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SectionHeader("Utilities", "Manage budget, packing, and documents.", modifier = Modifier.padding(top = 20.dp)) }

        // --- 1. EXPENSE CALCULATOR & SPLIT ---
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Expense Calculator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Total Trip Expenses: Rs ${totalSpent.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                    OutlinedTextField(
                        value = expenseTitle,
                        onValueChange = { expenseTitle = it },
                        label = { Text("What did you pay for?") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = expenseAmount,
                        onValueChange = { expenseAmount = it },
                        label = { Text("Amount (Rs)") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        expenseCategories.forEach { cat ->
                            FilterChip(
                                selected = expenseCategory == cat,
                                onClick = { expenseCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Split amongst:", style = MaterialTheme.typography.labelLarge)
                        IconButton(onClick = { if (splitCount > 1) splitCount-- }) { Text("-", style = MaterialTheme.typography.titleLarge) }
                        Text("$splitCount", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { splitCount++ }) { Text("+", style = MaterialTheme.typography.titleLarge) }
                    }

                    Button(
                        onClick = {
                            val amt = expenseAmount.toDoubleOrNull() ?: 0.0
                            themeViewModel.addExpense(expenseTitle, amt, splitCount, expenseCategory)
                            expenseTitle = ""
                            expenseAmount = ""
                            splitCount = 1
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = expenseTitle.isNotBlank() && expenseAmount.isNotBlank()
                    ) {
                        Text("Add Trip Expense")
                    }

                    if (uiState.expenses.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        uiState.expenses.asReversed().take(3).forEach { exp ->
                            val splitText = if (exp.splitBetween > 1) " (Rs ${String.format(Locale.getDefault(), "%.1f", exp.amount/exp.splitBetween)} each)" else ""
                            Text("| ${exp.category} - ${exp.title}: Rs ${exp.amount.toInt()}$splitText", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // --- 2. RECEIPT UPLOAD / OCR ---
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Receipt Scanner", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Upload a bill to automatically extract and log the total amount.", style = MaterialTheme.typography.bodySmall)

                    Button(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Capture Receipt")
                    }
                    if (receiptPreview != null) {
                        Image(
                            bitmap = receiptPreview!!.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                        Text("✅ Simulated Extraction: Saved to Expenses successfully.", color = Color(0xFF488960), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // --- 3. TRIP CHECKLIST ---
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Trip Checklist", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = checklistInput,
                            onValueChange = { checklistInput = it },
                            placeholder = { Text("Add passports, jackets...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        TextButton(onClick = {
                            themeViewModel.addChecklistItem(checklistInput)
                            checklistInput = ""
                        }) {
                            Text("Add")
                        }
                    }

                    uiState.checklist.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = item.checked,
                                onClick = { themeViewModel.toggleChecklist(item.id) },
                                label = { Text(item.title) },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { themeViewModel.removeChecklistItem(item.id) }) {
                                Text("X", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // --- 4. EMERGENCY CONTACTS ---
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Emergency Contacts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))

                    uiState.emergencyContacts.forEach { contact ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(contact.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text("${contact.relation} | ${contact.phone}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { themeViewModel.removeEmergencyContact(contact.id) }) {
                                Text("X", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(value = emergencyName, onValueChange = { emergencyName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = { Text("Phone") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(
                        onClick = {
                            themeViewModel.addEmergencyContact(emergencyName, emergencyPhone, "Personal")
                            emergencyName = ""
                            emergencyPhone = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = emergencyName.isNotBlank() && emergencyPhone.isNotBlank()
                    ) {
                        Text("Save Contact")
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

@Composable
private fun MyTripsTab(
    plannerViewModel: PlannerViewModel,
    onLaunchItineraryResult: () -> Unit
) {
    val tripsWithActivities by plannerViewModel.allSavedTrips.collectAsState(initial = emptyList())
    var tripToDelete by remember { mutableStateOf<String?>(null) }

    if (tripToDelete != null) {
        AlertDialog(
            onDismissRequest = { tripToDelete = null },
            title = { Text("Delete Trip") },
            text = { Text("Are you sure you want to permanently delete this trip and its scheduled reminders?") },
            confirmButton = {
                TextButton(onClick = {
                    plannerViewModel.deleteTrip(tripToDelete!!)
                    tripToDelete = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { tripToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SectionHeader("My Trips", "View and resume your permanently saved itineraries.", modifier = Modifier.padding(top = 20.dp)) }

        if (tripsWithActivities.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("No saved trips yet. Generate your first itinerary to see it here!", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(tripsWithActivities.size) { index ->
                val activeTrip = tripsWithActivities[index]
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Box(modifier = Modifier.weight(1f)) {
                                ScenicHero(
                                    title = activeTrip.trip.destination,
                                    subtitle = "${activeTrip.trip.numDays} Days | Created locally",
                                    themeKey = activeTrip.trip.destination.lowercase(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            IconButton(onClick = { tripToDelete = activeTrip.trip.tripId }) {
                                Icon(androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "Delete Trip", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        val totalActivities = activeTrip.activities.size
                        val completed = activeTrip.activities.count { it.status == com.example.itinera.data.ActivityStatus.VISITED }
                        val skipped = activeTrip.activities.count { it.status == com.example.itinera.data.ActivityStatus.SKIPPED }
                        Text("Progress: $completed visited, $skipped skipped out of $totalActivities spots.", style = MaterialTheme.typography.bodySmall)

                        Button(
                            onClick = {
                                plannerViewModel.loadTrip(activeTrip.trip.tripId)
                                onLaunchItineraryResult()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Place, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Open Itinerary")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityTab(themeViewModel: ThemeViewModel) {
    val uiState by themeViewModel.uiState.collectAsState()
    var showCreatePost by remember { mutableStateOf(false) }

    if (showCreatePost) {
        FullScreenCreatePostDialog(
            onDismiss = { showCreatePost = false },
            onPost = { caption, location, uriPaths ->
                themeViewModel.addCommunityPost(caption, location, uriPaths)
                showCreatePost = false
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = { showCreatePost = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Post")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item { SectionHeader("Community Feed", "Share your journey with fellow travelers", modifier = Modifier.padding(top = 20.dp)) }

            if (uiState.communityPosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(400.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No posts yet. Start sharing your journey ✈️",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(uiState.communityPosts, key = { it.id }) { post ->
                    CommunityPostCard(
                        post = post,
                        onToggleLike = { themeViewModel.toggleLikePost(post.id) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun CommunityPostCard(post: com.example.itinera.data.CommunityPost, onToggleLike: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (post.authorImage.isNotBlank()) {
                        AsyncImage(
                            model = post.authorImage,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(post.author.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.author, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("📍 ${post.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }

            // Image Content
            if (post.imageUrls.isNotEmpty()) {
                AsyncImage(
                    model = post.imageUrls.first(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF8BAAA7), Color(0xFFC7B19C)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Image unavailable", color = Color.White.copy(alpha = 0.8f))
                }
            }

            // Interactive Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 4.dp)) {
                    IconButton(onClick = onToggleLike, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLiked) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.likes}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Comment", modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.comments}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Caption
            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).padding(bottom = 12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenCreatePostDialog(
    onDismiss: () -> Unit,
    onPost: (caption: String, location: String, imageUrls: List<String>) -> Unit
) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var attachedImages by remember { mutableStateOf<List<String>>(emptyList()) }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            val file = java.io.File(context.cacheDir, "camera_${System.currentTimeMillis()}.png")
            file.outputStream().use { out -> it.compress(Bitmap.CompressFormat.PNG, 100, out) }
            attachedImages = attachedImages + android.net.Uri.fromFile(file).toString()
        }
    }

    // Gallery Launcher
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { attachedImages = attachedImages + it.toString() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            try { cameraLauncher.launch(null) } catch (e: Exception) { e.printStackTrace() }
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                androidx.compose.material3.TopAppBar(
                    title = { Text("Create Post") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                    },
                    actions = {
                        TextButton(
                            onClick = { onPost(caption, location, attachedImages) },
                            enabled = attachedImages.isNotEmpty() || caption.isNotBlank()
                        ) {
                            Text("Post", fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Media Preview
                if (attachedImages.isNotEmpty()) {
                    AsyncImage(
                        model = attachedImages.first(),
                        contentDescription = "Attachment preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                // Media Action Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = {
                            if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                try { cameraLauncher.launch(null) } catch (e: Exception) { e.printStackTrace() }
                            } else {
                                permissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera")
                    }
                    Button(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery")
                    }
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Add Location (e.g., Manali, Himachal)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Write a caption...") },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    maxLines = 5
                )
            }
        }
    }
}

@Composable
private fun ProfileTab(themeViewModel: ThemeViewModel) {
    val uiState by themeViewModel.uiState.collectAsState()
    val userProfile = uiState.userProfile
    var isEditingProfile by remember { mutableStateOf(false) }
    var favoritePlace by rememberSaveable { mutableStateOf("") }
    var favoriteCategory by rememberSaveable { mutableStateOf("") }
    var appRating by rememberSaveable { mutableStateOf(0) } // 0 = not rated

    if (isEditingProfile) {
        FullScreenEditProfileDialog(
            userProfile = userProfile,
            onDismiss = { isEditingProfile = false },
            onSave = { updatedProfile ->
                themeViewModel.updateUserProfile { updatedProfile }
                isEditingProfile = false
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle travel-themed background with readability overlay
        Image(
            painter = painterResource(id = R.drawable.bg_travel),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(14.dp),
            alpha = 0.22f
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item { SectionHeader("Profile", "Personalize your travel identity", modifier = Modifier.padding(top = 6.dp)) }

        // --- 1. Top Section: Identity & Travel Summary ---
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                        IconButton(onClick = { isEditingProfile = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (userProfile.name.isNotBlank()) userProfile.name.take(1).uppercase() else "?",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                userProfile.name.ifBlank { "Wandering Soul" },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (userProfile.city.isNotBlank()) {
                                Text("📍 ${userProfile.city}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }
                            if (userProfile.travelStyle.isNotBlank()) {
                                FilterChip(
                                    selected = true,
                                    onClick = {},
                                    label = { Text("Style: ${userProfile.travelStyle}", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.padding(top = 4.dp).height(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (userProfile.bio.isNotBlank()) {
                                Text(
                                    text = userProfile.bio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }
                    }

                    // Trip Log + Wishlist removed as requested.
                }
            }
        }

        // --- 2. Favorites (new) ---
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Favorites", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)

                    OutlinedTextField(
                        value = userProfile.favoriteDestination,
                        onValueChange = { /* display-only field (stored in profile) */ },
                        label = { Text("Favorite Destination") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = favoritePlace,
                        onValueChange = { favoritePlace = it },
                        label = { Text("Favorite Place") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = favoriteCategory,
                        onValueChange = { favoriteCategory = it },
                        label = { Text("Favorite Category (e.g., Food, Nature, Culture)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }

        // --- 3. Rate App (new) ---
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Rate App", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "How’s your experience so far?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        (1..5).forEach { star ->
                            val selected = star <= appRating
                            IconButton(onClick = { appRating = star }) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rate $star stars",
                                    tint = if (selected) Color(0xFFFFD54F) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (appRating == 0) "Not rated" else "$appRating/5",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }

        // --- 4. Middle Section: Interests ---
        if (userProfile.interests.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Interests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        userProfile.interests.forEach { interest ->
                            androidx.compose.material3.SuggestionChip(
                                onClick = { },
                                label = { Text(interest) }
                            )
                        }
                    }
                }
            }
        }

        // --- 5. Badges System ---
        val numericTrips = userProfile.tripsCompleted.toIntOrNull() ?: 0
        val earnedBadges = mutableListOf<com.example.itinera.data.Badge>()
        if (numericTrips >= 3) earnedBadges.add(com.example.itinera.data.Badge("1", "Explorer", "Completed 3+ trips natively", "explore"))
        if (userProfile.interests.contains("Trek")) earnedBadges.add(com.example.itinera.data.Badge("2", "Trekker", "Loves adventure mapping", "terrain"))
        if (userProfile.interests.contains("Food")) earnedBadges.add(com.example.itinera.data.Badge("3", "Foodie", "Gastronomy traveler", "restaurant"))

        if (earnedBadges.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Achievements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        earnedBadges.forEach { badge ->
                            GlassCard(modifier = Modifier.width(150.dp).height(140.dp)) {
                                Column(
                                    modifier = Modifier.padding(16.dp).fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = getIconByName(badge.iconName),
                                        contentDescription = null,
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(badge.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        badge.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        minLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenEditProfileDialog(
    userProfile: com.example.itinera.data.UserProfile,
    onDismiss: () -> Unit,
    onSave: (com.example.itinera.data.UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(userProfile.name) }
    var city by remember { mutableStateOf(userProfile.city) }
    var bio by remember { mutableStateOf(userProfile.bio) }
    var travelStyle by remember { mutableStateOf(userProfile.travelStyle) }
    var tripsCompleted by remember { mutableStateOf(userProfile.tripsCompleted) }
    var wishlistCount by remember { mutableStateOf(userProfile.wishlistCount) }
    var favoriteDestination by remember { mutableStateOf(userProfile.favoriteDestination) }

    val allInterests = listOf("Beach", "Trek", "Food", "Culture", "Nature", "Luxury")
    var selectedInterests by remember { mutableStateOf(userProfile.interests) }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Scaffold(
            topBar = {
                androidx.compose.material3.TopAppBar(
                    title = { Text("Edit Profile") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                    },
                    actions = {
                        androidx.compose.material3.TextButton(
                            onClick = {
                                onSave(
                                    userProfile.copy(
                                        name = name,
                                        city = city,
                                        bio = bio,
                                        travelStyle = travelStyle,
                                        tripsCompleted = tripsCompleted,
                                        wishlistCount = wishlistCount,
                                        favoriteDestination = favoriteDestination,
                                        interests = selectedInterests
                                    )
                                )
                            }
                        ) {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Identity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text("Travel Personas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Select Travel Style", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Adventure", "Relax", "Luxury").forEach { style ->
                        FilterChip(
                            selected = travelStyle == style,
                            onClick = { travelStyle = style },
                            label = { Text(style) }
                        )
                    }
                }

                Text("Select Interests", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allInterests.forEach { interest ->
                        FilterChip(
                            selected = selectedInterests.contains(interest),
                            onClick = {
                                selectedInterests = if (selectedInterests.contains(interest)) selectedInterests - interest
                                else selectedInterests + interest
                            },
                            label = { Text(interest) }
                        )
                    }
                }

                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text("Analytics Engine", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = tripsCompleted, onValueChange = { tripsCompleted = it },
                        label = { Text("Trips Logged") }, modifier = Modifier.weight(1f),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), singleLine = true
                    )
                    OutlinedTextField(
                        value = wishlistCount, onValueChange = { wishlistCount = it },
                        label = { Text("Wishlists") }, modifier = Modifier.weight(1f),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), singleLine = true
                    )
                }
                OutlinedTextField(value = favoriteDestination, onValueChange = { favoriteDestination = it }, label = { Text("Favorite Destination") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun getIconByName(name: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when(name) {
        "explore" -> Icons.Default.Explore
        "terrain" -> Icons.Default.Terrain
        "restaurant" -> Icons.Default.Restaurant
        "flight" -> Icons.Default.FlightTakeoff
        "backpack" -> Icons.Default.Backpack
        "hotel" -> Icons.Default.Hotel
        else -> Icons.Default.Star
    }
}

@Composable
private fun InlineMapPreview(
    stop: TimelineStop,
    destinationTheme: String,
    height: Dp,
    onExpand: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Box {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
            ) {
                val background = when {
                    destinationTheme.contains("goa", true) -> listOf(Color(0xFF95C4C0), Color(0xFFF3E5D6))
                    destinationTheme.contains("kashmir", true) -> listOf(Color(0xFFB9CBD8), Color(0xFFEFF4F8))
                    destinationTheme.contains("rajasthan", true) -> listOf(Color(0xFFD5B596), Color(0xFFF5E8D8))
                    else -> listOf(Color(0xFFB7C6D9), Color(0xFFF7F1E8))
                }
                drawRoundRect(
                    brush = Brush.linearGradient(background),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(34f, 34f)
                )
                val y = size.height * 0.72f
                val pathColor = primaryColor.copy(alpha = 0.92f)
                val points = listOf(
                    Offset(size.width * 0.12f, y),
                    Offset(size.width * 0.34f, size.height * 0.34f),
                    Offset(size.width * 0.61f, size.height * 0.58f),
                    Offset(size.width * 0.86f, size.height * 0.26f)
                )
                for (i in 0 until points.lastIndex) {
                    drawLine(
                        color = pathColor,
                        start = points[i],
                        end = points[i + 1],
                        strokeWidth = 8f
                    )
                }
                points.forEachIndexed { index, point ->
                    drawCircle(
                        color = if (index == points.lastIndex) tertiaryColor else Color.White.copy(alpha = 0.95f),
                        radius = if (index == points.lastIndex) 15f else 11f,
                        center = point
                    )
                }
                drawCircle(
                    color = primaryColor.copy(alpha = 0.14f),
                    radius = 64f,
                    center = Offset(size.width * 0.24f, size.height * 0.28f),
                    style = Stroke(width = 5f)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(stop.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Route preview | ${stop.category}", style = MaterialTheme.typography.bodySmall)
            }
            TextButton(
                onClick = onExpand,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Text("Preview map")
            }
        }
    }
}

@Composable
private fun MapPreviewDialog(
    stop: TimelineStop,
    destinationTheme: String,
    onDismiss: () -> Unit,
    onRoute: () -> Unit,
    onNearby: () -> Unit,
    onFullMap: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onFullMap) { Text("Open full map") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stop.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                InlineMapPreview(
                    stop = stop,
                    destinationTheme = destinationTheme,
                    height = 220.dp,
                    onExpand = {}
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onRoute, modifier = Modifier.weight(1f)) { Text("Route") }
                    Button(onClick = onNearby, modifier = Modifier.weight(1f)) { Text("Nearby") }
                }
            }
        }
    )
}

@Composable
private fun DestinationHeroCard(destination: DestinationCard, onClick: () -> Unit) {
    PremiumDestinationCarouselCard(
        destination = destination,
        onClick = onClick
    )
}

@Composable
private fun ExploreCard(destination: DestinationCard, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.width(164.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ScenicHero(
                title = destination.title,
                subtitle = destination.location,
                themeKey = destination.themeKey,
                modifier = Modifier.fillMaxWidth()
            )
            Text(destination.category, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("${destination.rating} stars | ${destination.subtitle}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Text("View")
            }
        }
    }
}

@Composable
private fun ChipSection(
    title: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = selected.contains(option),
                    onClick = { onToggle(option) },
                    label = { Text(option) }
                )
            }
        }
    }
}

@Composable
private fun DayTabs(themeViewModel: ThemeViewModel) {
    val uiState by themeViewModel.uiState.collectAsState()
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        uiState.itineraryDays.forEachIndexed { index, day ->
            FilterChip(
                selected = index == uiState.selectedDay,
                onClick = { themeViewModel.selectItineraryDay(index) },
                label = { Text("Day ${day.dayNumber}") }
            )
        }
    }
}

@Composable
private fun ItineraDateRangeDialog(
    start: LocalDate,
    end: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit
) {
    val zone = ZoneId.systemDefault()
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = start.atStartOfDay(zone).toInstant().toEpochMilli(),
        initialSelectedEndDateMillis = end.atStartOfDay(zone).toInstant().toEpochMilli(),
        yearRange = IntRange(LocalDate.now().year, LocalDate.now().year + 2)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val selectedStart = state.selectedStartDateMillis?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() } ?: start
                val selectedEnd = state.selectedEndDateMillis?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() } ?: selectedStart.plusDays(3)
                onConfirm(selectedStart, selectedEnd)
            }) {
                Text("Done")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { DateRangePicker(state = state, modifier = Modifier.fillMaxWidth()) }
    )
}

fun openSearchInMaps(context: Context, query: String) {
    openExternalUri(
        context = context,
        uri = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}"
    )
}

fun openNearbyInMaps(context: Context, query: String) {
    openExternalUri(
        context = context,
        uri = "https://www.google.com/maps/search/?api=1&query=${Uri.encode("restaurants near $query")}"
    )
}

fun openRouteInMaps(context: Context, routeQuery: String) {
    val parts = routeQuery.split(" to ", limit = 2)
    val destination = parts.getOrNull(1).orEmpty().ifBlank { routeQuery }
    val origin = parts.getOrNull(0).orEmpty()
    val uri = if (origin.isNotBlank()) {
        "https://www.google.com/maps/dir/?api=1&origin=${Uri.encode(origin)}&destination=${Uri.encode(destination)}&travelmode=driving"
    } else {
        "https://www.google.com/maps/dir/?api=1&destination=${Uri.encode(destination)}&travelmode=driving"
    }
    openExternalUri(context, uri)
}

private fun openExternalUri(context: Context, uri: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
        setPackage("com.google.android.apps.maps")
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
    }
}
