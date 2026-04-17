package com.example.itinera.presentation.viewmodel

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.itinera.data.AppTab
import com.example.itinera.data.AssistantMessage
import com.example.itinera.data.CommunityPost
import com.example.itinera.data.DashboardMetric
import com.example.itinera.data.DestinationCard
import com.example.itinera.data.ExpenseEntry
import com.example.itinera.data.ItineraryDay
import com.example.itinera.data.ItineraryOverview
import com.example.itinera.data.OnboardingHighlight
import com.example.itinera.data.RecommendationSignal
import com.example.itinera.data.TimelineStop
import com.example.itinera.data.ToolItem
import com.example.itinera.data.TravelPreferenceDraft
import com.example.itinera.data.EmergencyContact
import com.example.itinera.data.UserProfile
import com.example.itinera.data.local.AuthPreferences
import com.example.itinera.data.local.AuthResult
import com.example.itinera.data.local.AuthSnapshot
import com.example.itinera.data.local.StateImageRepository
import com.example.itinera.domain.RlRecommendationEngine
import com.example.itinera.data.local.OfflinePlacesProvider
import com.example.itinera.domain.Logic.StateItineraryBalancer
import com.example.itinera.domain.models.PlaceCategory
import com.example.itinera.domain.models.PlaceEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class ItineraUiState(
    val destinationTheme: String = "Kerala",
    val userProfile: UserProfile = UserProfile(),
    val isAuthenticated: Boolean = false,
    val hasRegisteredAccount: Boolean = false,
    val authResolved: Boolean = false,
    val preferences: TravelPreferenceDraft = TravelPreferenceDraft(),
    val onboarding: List<OnboardingHighlight> = emptyList(),
    val tabs: List<AppTab> = emptyList(),
    val featuredDestinations: List<DestinationCard> = emptyList(),
    val exploreDestinations: List<DestinationCard> = emptyList(),
    val dashboardMetrics: List<DashboardMetric> = emptyList(),
    val recommendationSignals: List<RecommendationSignal> = emptyList(),
    val checklist: List<ToolItem> = emptyList(),
    val expenses: List<ExpenseEntry> = emptyList(),
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val communityPosts: List<CommunityPost> = emptyList(),
    val itineraryOverview: ItineraryOverview = ItineraryOverview("", "", emptyList()),
    val itineraryDays: List<ItineraryDay> = emptyList(),
    val isGenerating: Boolean = false,
    val selectedDay: Int = 0
)

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = RlRecommendationEngine(
        seedCategories = listOf("Scenic", "Food", "Heritage", "Culture", "Leisure", "Nature")
    )

    private val authPreferences = AuthPreferences(application)
    private val database = com.example.itinera.data.AppDatabase.getDatabase(application)
    private val profileDao = database.profileDao()

    private val _uiState = MutableStateFlow(seedState())
    val uiState: StateFlow<ItineraUiState> = _uiState.asStateFlow()
    private val _destinationTheme = MutableStateFlow("Kerala")
    val destinationTheme = _destinationTheme.asStateFlow()

    private val _isDarkThemeOverride = MutableStateFlow<Boolean?>(null)
    val isDarkThemeOverride = _isDarkThemeOverride.asStateFlow()

    fun toggleTheme(isSystemDark: Boolean) {
        val current = _isDarkThemeOverride.value ?: isSystemDark
        _isDarkThemeOverride.value = !current
    }

    init {
        applyAuthSnapshot(authPreferences.snapshot())
        viewModelScope.launch {
            profileDao.getProfile().collect { profile ->
                if (profile != null) {
                    _uiState.update { state ->
                        state.copy(
                            userProfile = state.userProfile.copy(
                                name = profile.name,
                                city = profile.city,
                                email = state.userProfile.email,
                                bio = profile.bio,
                                tripsCompleted = profile.tripsCompleted,
                                wishlistCount = profile.wishlistCount,
                                favoriteDestination = profile.favoriteDestination,
                                travelStyle = profile.travelStyle,
                                interests = if (profile.interests.isNotBlank()) profile.interests.split(",") else emptyList()
                            )
                        )
                    }
                }
            }
        }
    }

    private fun seedState(): ItineraUiState {
        val preferences = TravelPreferenceDraft(destination = "Kerala")
        return ItineraUiState(
            destinationTheme = preferences.destination,
            userProfile = UserProfile(
                badges = emptyList(),
                notifications = emptyList()
            ),
            preferences = preferences,
            onboarding = listOf(
                OnboardingHighlight(
                    title = "Soft travel design with calmer premium depth",
                    subtitle = "Blurred glass cards, gentle gradients, and destination-led visuals across every screen.",
                    overline = "Itinera",
                    accent = androidx.compose.ui.graphics.Color(0xFF6B4B63)
                ),
                OnboardingHighlight(
                    title = "Maps, voice, and adaptive recommendations in one flow",
                    subtitle = "Routes, nearby places, assistant voice commands, and smarter suggestions over time.",
                    overline = "Smart Travel Planner",
                    accent = androidx.compose.ui.graphics.Color(0xFF6B8C8A)
                )
            ),
            tabs = listOf(
                AppTab("preferences", "Preferences", Icons.Default.EditCalendar),
                AppTab("create", "Explore", Icons.Default.Explore),
                AppTab("tools", "Tools", Icons.AutoMirrored.Filled.ReceiptLong),
                AppTab("mytrips", "My Trips", Icons.Default.Bookmarks),
                AppTab("community", "Community", Icons.Default.Groups),
                AppTab("profile", "Profile", Icons.Default.Person)
            ),
            featuredDestinations = featuredDestinations(),
            exploreDestinations = exploreIndia(),
            dashboardMetrics = metricsFor(preferences),
            recommendationSignals = recommendationSignals(),
            checklist = listOf(
                ToolItem("1", "Travel documents", "ID, tickets, reservations", true),
                ToolItem("2", "Clothing", "Outfits for weather and evenings", false),
                ToolItem("3", "Camera and chargers", "Phone, power bank, memory", false),
                ToolItem("4", "Essentials", "Medicine, sunscreen, toiletries", true)
            ),
            expenses = listOf(
                ExpenseEntry("1", "Hotel booking", 11800.0, 2, "Stay", "Receipt saved"),
                ExpenseEntry("2", "Dinner reservation", 2450.0, 2, "Food", "Awaiting receipt capture")
            ),
            emergencyContacts = listOf(
                EmergencyContact("1", "National Emergency Line", "112", "Official"),
                EmergencyContact("2", "Tourist Helpline", "1363", "Official")
            ),
            communityPosts = emptyList(),
            itineraryOverview = buildOverview(preferences),
            itineraryDays = buildDays(preferences)
        )
    }

    fun setDestinationTheme(destination: String?) {
        if (destination.isNullOrBlank()) return
        _destinationTheme.value = destination
        _uiState.update { it.copy(destinationTheme = destination) }
    }

    fun updateUserProfile(transform: (UserProfile) -> UserProfile) {
        val nextProfile = transform(_uiState.value.userProfile)
        _uiState.update { it.copy(userProfile = nextProfile) }
        
        viewModelScope.launch {
            profileDao.insertProfile(
                com.example.itinera.data.ProfileEntity(
                    id = 1,
                    name = nextProfile.name,
                    city = nextProfile.city,
                    bio = nextProfile.bio,
                    travelStyle = nextProfile.travelStyle,
                    tripsCompleted = nextProfile.tripsCompleted,
                    wishlistCount = nextProfile.wishlistCount,
                    favoriteDestination = nextProfile.favoriteDestination,
                    interests = nextProfile.interests.joinToString(",")
                )
            )
        }
    }

    suspend fun register(name: String, email: String, password: String): AuthActionResult {
        delay(650)
        return when (val result = authPreferences.register(name, email, password)) {
            is AuthResult.Success -> {
                applyAuthSnapshot(result.snapshot)
                updateUserProfile { profile ->
                    profile.copy(
                        name = name.trim(),
                        email = email.trim().lowercase()
                    )
                }
                AuthActionResult(success = true)
            }
            is AuthResult.Failure -> AuthActionResult(success = false, message = result.message)
        }
    }

    suspend fun login(email: String, password: String): AuthActionResult {
        delay(650)
        return when (val result = authPreferences.login(email, password)) {
            is AuthResult.Success -> {
                applyAuthSnapshot(result.snapshot)
                AuthActionResult(success = true)
            }
            is AuthResult.Failure -> AuthActionResult(success = false, message = result.message)
        }
    }

    fun logout() {
        authPreferences.logout()
        applyAuthSnapshot(authPreferences.snapshot())
    }

    fun updatePreferences(transform: (TravelPreferenceDraft) -> TravelPreferenceDraft) {
        _uiState.update { state ->
            val updated = transform(state.preferences)
            _destinationTheme.value = updated.destination
            state.copy(
                preferences = updated,
                destinationTheme = updated.destination,
                dashboardMetrics = metricsFor(updated)
            )
        }
    }

    fun setDateRange(start: LocalDate, end: LocalDate) {
        updatePreferences { it.copy(startDate = start, endDate = end) }
    }

    fun toggleChecklist(id: String) {
        _uiState.update { state ->
            state.copy(checklist = state.checklist.map { if (it.id == id) it.copy(checked = !it.checked) else it })
        }
    }

    fun addChecklistItem(title: String) {
        if (title.isBlank()) return
        _uiState.update { state ->
            val newItem = ToolItem(java.util.UUID.randomUUID().toString(), title, "Added custom", false)
            state.copy(checklist = state.checklist + newItem)
        }
    }

    fun removeChecklistItem(id: String) {
        _uiState.update { state ->
            state.copy(checklist = state.checklist.filterNot { it.id == id })
        }
    }

    fun addExpense(title: String, amount: Double, split: Int, category: String) {
        if (title.isBlank() || amount <= 0) return
        _uiState.update { state ->
            val newExpense = ExpenseEntry(
                id = java.util.UUID.randomUUID().toString(),
                title = title,
                amount = amount,
                splitBetween = split,
                category = category,
                receiptState = "Manual entry"
            )
            state.copy(expenses = state.expenses + newExpense)
        }
    }

    fun addExpenseFromCamera() {
        val simulatedOcrAmount = (Math.random() * 2000 + 500).toInt().toDouble()
        _uiState.update { state ->
            val newExpense = ExpenseEntry(
                id = java.util.UUID.randomUUID().toString(),
                title = "Scanned Receipt",
                amount = simulatedOcrAmount,
                splitBetween = 1,
                category = "Other",
                receiptState = "Extracted via OCR"
            )
            state.copy(expenses = state.expenses + newExpense)
        }
    }

    fun addEmergencyContact(name: String, phone: String, relation: String) {
        if (name.isBlank() || phone.isBlank()) return
        _uiState.update { state ->
            val newContact = EmergencyContact(
                id = java.util.UUID.randomUUID().toString(),
                name = name,
                phone = phone,
                relation = relation
            )
            state.copy(emergencyContacts = state.emergencyContacts + newContact)
        }
    }

    fun removeEmergencyContact(id: String) {
        _uiState.update { state ->
            state.copy(emergencyContacts = state.emergencyContacts.filterNot { it.id == id })
        }
    }

    fun addCommunityPost(caption: String, location: String, imageUrls: List<String>) {
        if (caption.isBlank() && imageUrls.isEmpty()) return
        _uiState.update { state ->
            val newPost = CommunityPost(
                id = "new-${java.util.UUID.randomUUID()}",
                author = state.userProfile.name,
                location = location.ifBlank { state.preferences.destination },
                caption = caption,
                imageUrls = imageUrls,
                likes = 0,
                isLiked = false,
                comments = 0
            )
            state.copy(communityPosts = listOf(newPost) + state.communityPosts)
        }
    }

    fun toggleLikePost(postId: String) {
        _uiState.update { state ->
            state.copy(
                communityPosts = state.communityPosts.map { post ->
                    if (post.id == postId) {
                        val newLikedState = !post.isLiked
                        val newLikes = if (newLikedState) post.likes + 1 else post.likes - 1
                        post.copy(isLiked = newLikedState, likes = newLikes)
                    } else post
                }
            )
        }
    }

    fun applyRecommendationFeedback(stopId: String, action: RecommendationAction) {
        val reward = when (action) {
            RecommendationAction.SKIP -> engine.rewardForSkip()
            RecommendationAction.LIKE -> engine.rewardForLike()
            RecommendationAction.LONG_STAY -> engine.rewardForLongStay()
            RecommendationAction.LOW_RATING -> engine.rewardForLowRating()
            RecommendationAction.HIGH_RATING -> engine.rewardForHighRating()
        }

        _uiState.update { state ->
            val updatedDays = state.itineraryDays.map { day ->
                val rankedStops = day.stops.map { stop ->
                    if (stop.id == stopId) {
                        engine.applyReward(stop.category, reward)
                    }
                    stop.copy(qScore = engine.qValueFor(stop.category))
                }
                day.copy(stops = engine.rankStops(rankedStops))
            }
            state.copy(
                itineraryDays = updatedDays,
                recommendationSignals = recommendationSignals()
            )
        }
    }

    fun selectItineraryDay(index: Int) {
        _uiState.update { it.copy(selectedDay = index.coerceIn(0, (it.itineraryDays.size - 1).coerceAtLeast(0))) }
    }

    fun destinationById(id: String): DestinationCard? {
        return (_uiState.value.featuredDestinations + _uiState.value.exploreDestinations).firstOrNull { it.id == id }
    }

    fun getPlacesForDestination(destinationName: String): Map<String, List<PlaceEntity>> {
        val all = OfflinePlacesProvider.getPlacesForState(destinationName)
        if (all.isEmpty()) return emptyMap()

        return mapOf(
            "Must-Visit Highlights" to all.filter { it.category == PlaceCategory.SIGHTSEEING || it.category == PlaceCategory.NATURE },
            "Spiritual & Cultural Heritage" to all.filter { it.category == PlaceCategory.TEMPLE || it.category == PlaceCategory.CULTURE },
            "Foodie Spots & Bazaars" to all.filter { it.category == PlaceCategory.DINING || it.category == PlaceCategory.SHOPPING },
            "Hidden Gems & Viewpoints" to all.filter { it.category == PlaceCategory.HIDDEN_GEM || it.category == PlaceCategory.VIEWPOINT }
        ).filterValues { it.isNotEmpty() }
    }

    fun generateItinerary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true) }
            delay(1200)
            _uiState.update { state ->
                state.copy(
                    itineraryOverview = buildOverview(state.preferences),
                    itineraryDays = buildDays(state.preferences),
                    dashboardMetrics = metricsFor(state.preferences),
                    recommendationSignals = recommendationSignals(),
                    destinationTheme = state.preferences.destination,
                    isGenerating = false,
                    selectedDay = 0
                )
            }
            _destinationTheme.value = _uiState.value.destinationTheme
        }
    }

    fun greeting(): String {
        return when (LocalTime.now().hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            in 18..21 -> "Good evening"
            else -> "Good night"
        }
    }

    fun displayName(): String = _uiState.value.userProfile.name.ifBlank { "Traveler" }

    private fun recommendationSignals(): List<RecommendationSignal> {
        val (topCategory, exploration) = engine.summary()
        return listOf(
            RecommendationSignal("Preference fit", "${(engine.qValueFor(topCategory) * 100).toInt()}%"),
            RecommendationSignal("Top category", topCategory),
            RecommendationSignal("Exploration", exploration)
        )
    }

    private fun applyAuthSnapshot(snapshot: AuthSnapshot) {
        _uiState.update { state ->
            state.copy(
                isAuthenticated = snapshot.isAuthenticated,
                hasRegisteredAccount = snapshot.hasRegisteredAccount,
                authResolved = true,
                userProfile = state.userProfile.copy(
                    name = state.userProfile.name.ifBlank { snapshot.currentUserName },
                    email = snapshot.currentUserEmail.ifBlank { state.userProfile.email }
                )
            )
        }
    }

    private fun metricsFor(pref: TravelPreferenceDraft): List<DashboardMetric> = listOf(
        DashboardMetric("Weather", weatherFor(pref.destination)),
        DashboardMetric("Mood", "${pref.budget} budget | ${pref.travelPace} pace | ${pref.groupSize} people"),
        DashboardMetric("Dates", "${pref.startDate.format(DateTimeFormatter.ofPattern("dd MMM"))} - ${pref.endDate.format(DateTimeFormatter.ofPattern("dd MMM"))}")
    )

    private fun buildOverview(pref: TravelPreferenceDraft): ItineraryOverview {
        val days = pref.endDate.toEpochDay() - pref.startDate.toEpochDay() + 1
        return ItineraryOverview(
            title = "${pref.destination} escape overview",
            summary = "${days.toInt()} days from ${pref.source} to ${pref.destination} with ${pref.budget.lowercase()} budget, ${pref.travelPace.lowercase()} pace, and food aligned to ${pref.dietaryPreferences.joinToString()}.",
            highlights = listOf(
                "Google Maps actions for routes and nearby places",
                "Voice-ready AI assistant commands",
                "Adaptive recommendations that learn from interactions"
            )
        )
    }

    private fun buildDays(pref: TravelPreferenceDraft): List<ItineraryDay> {
        return generateItinerary(pref)
    }

    private fun generateItinerary(pref: TravelPreferenceDraft): List<ItineraryDay> {
        val duration = (pref.endDate.toEpochDay() - pref.startDate.toEpochDay() + 1).toInt().coerceIn(1, 14)
        val balancedPlans = StateItineraryBalancer.generateBalancedItinerary(pref.destination, duration)
        
        if (balancedPlans.isEmpty()) {
            return listOf(
                ItineraryDay(1, "14 Apr", "Arrival & Discovery", listOf(
                    TimelineStop(
                        id = "s1", 
                        slot = "Morning", 
                        title = "Arrival at ${pref.destination}", 
                        category = "Leisure", 
                        details = "Welcome to explorer mode.",
                        nearbySuggestions = listOf("Arrival hall", "Taxi stand"),
                        imageTheme = pref.destination.lowercase(),
                        mapQuery = pref.destination,
                        routeQuery = pref.destination
                    ),
                    TimelineStop(
                        id = "s2", 
                        slot = "Evening", 
                        title = "Initial Sightseeing", 
                        category = "Scenic", 
                        details = "First views of the local landscape.",
                        nearbySuggestions = listOf("Viewpoint", "Cafe"),
                        imageTheme = pref.destination.lowercase(),
                        mapQuery = pref.destination,
                        routeQuery = pref.destination
                    )
                ))
            )
        }

        return balancedPlans.map { (dayNumber, places) ->
            val dayLabel = pref.startDate.plusDays(dayNumber.toLong() - 1).format(DateTimeFormatter.ofPattern("dd MMM"))
            ItineraryDay(
                dayNumber = dayNumber,
                label = dayLabel,
                headline = when(dayNumber) {
                    1 -> "Arrival & Iconic Highlights"
                    2 -> "Cultural Deep-Dive"
                    else -> "Nature & Hidden Trails"
                },
                stops = places.mapIndexed { index, place ->
                    TimelineStop(
                        id = "place-${place.id}",
                        slot = when {
                            index < 2 -> "Morning"
                            index < 3 -> "Afternoon"
                            else -> "Evening"
                        },
                        title = place.name,
                        category = place.category.name.lowercase().replaceFirstChar { it.uppercase() },
                        details = place.description,
                        nearbySuggestions = listOf("Local stop", "Photo point"),
                        imageTheme = pref.destination.lowercase(),
                        mapQuery = "${place.name}, ${place.city}",
                        routeQuery = "${place.lat},${place.lng}",
                        qScore = engine.qValueFor(place.category.name)
                    )
                }
            )
        }
    }

    private fun featuredDestinations(): List<DestinationCard> {
        val states = listOf(
            StateData("rajasthan", "Rajasthan", "Desert warmth & royal forts", "Northwest India", "4.9", "Royal", "rajasthan", "jaipur,jodhpur"),
            StateData("goa", "Goa", "Soft beaches & sunset cafes", "West India", "4.9", "Coastal", "goa", "beach,goa"),
            StateData("kerala", "Kerala", "Backwaters & tea hills", "South India", "4.9", "Backwaters", "kerala", "munnar,kerala"),
            StateData("kashmir", "Kashmir", "Paradise on Earth", "North India", "4.9", "Mountain", "mountain", "snow,dal lake"),
            StateData("delhi", "Delhi", "Historical capital", "North India", "4.8", "City", "city", "delhi,monument"),
            StateData("maharashtra", "Maharashtra", "Caves, forts & urban energy", "West India", "4.8", "City", "city", "mumbai,ajanta")
        )

        return states.map { s ->
            destination(s.id, s.name, s.subtitle, s.location, s.rating, s.category, s.themeKey, s.keywords)
        }
    }

    private fun exploreIndia(): List<DestinationCard> = listOf(
        StateData("gujarat", "Gujarat", "Salt deserts & heritage jewels", "West India", "4.7", "Heritage", "rajasthan", "rann,somnath"),
        StateData("assam", "Assam", "Tea gardens & wildlife", "Northeast India", "4.6", "Nature", "kerala", "kaziranga,tea"),
        StateData("himachal-pradesh", "Himachal Pradesh", "Snow peaks & pine valleys", "North India", "4.8", "Mountain", "mountain", "shimla,manali"),
        StateData("tamil-nadu", "Tamil Nadu", "Temple architecture & coastal art", "South India", "4.7", "Heritage", "heritage", "madurai,chennai"),
        StateData("karnataka", "Karnataka", "Palaces, ruins & tech hubs", "South India", "4.7", "Heritage", "royal", "hampi,coorg"),
        StateData("meghalaya", "Meghalaya", "Abode of clouds & living bridges", "Northeast India", "4.8", "Mountain", "mountain", "shillong,rootbridge")
    ).map { s ->
        destination(s.id, s.name, s.subtitle, s.location, s.rating, s.category, s.themeKey, s.keywords)
    }

    private fun destination(
        id: String,
        title: String,
        subtitle: String,
        location: String,
        rating: String,
        category: String,
        themeKey: String,
        keywords: String
    ): DestinationCard {
        val (history, bestTime, status, experiences, moodTags, curatedAttractions) = when {
            title.contains("Mumbai", true) || title.contains("Maharashtra", true) -> Sextet(
                "Founded on seven islands, Mumbai evolved from a colonial port to India's financial powerhouse and the home of Bollywood.",
                "Nov to Feb", "PEAK",
                listOf("Marine Drive Sunset", "Street Food at Juhu", "Local Train Experience"),
                listOf("Urban", "Energy", "Nightlife"),
                listOf("Gateway of India", "Marine Drive", "Elephanta Caves", "Colaba Causeway")
            )
            title.contains("Jaipur", true) || title.contains("Rajasthan", true) -> Sextet(
                "The Pink City, founded by Maharaja Sawai Jai Singh II, is a masterpiece of Rajput architecture and urban planning.",
                "Oct to Mar", "PEAK",
                listOf("Hawa Mahal Photo Op", "Bangle Shopping", "Traditional Rajasthani Thali"),
                listOf("Royal", "Heritage", "Art"),
                listOf("Amber Fort", "City Palace", "Jantar Mantar", "Hawa Mahal")
            )
            title.contains("Kerala", true) -> Sextet(
                "Known as 'God's Own Country', Kerala's history is steeped in the spice trade and a unique blend of coastal cultures.",
                "Sept to Mar", "PEAK",
                listOf("Houseboat Stay", "Tea Plantation Tour", "Kathakali Performance"),
                listOf("Calm", "Nature", "Wellness"),
                listOf("Munnar Hills", "Alleppey Backwaters", "Varkala Beach", "Thekkady Forest")
            )
            title.contains("Goa", true) -> Sextet(
                "A former Portuguese colony, Goa offers a unique mix of Indian and European heritage, famous for its 17th-century churches and tropical spice plantations.",
                "Nov to Feb", "PEAK",
                listOf("Sundowners at Anjuna", "Church Exploration", "Water Sports"),
                listOf("Relax", "Party", "Coastal"),
                listOf("Baga Beach", "Old Goa Churches", "Dudhsagar Falls", "Panjim Latin Quarter")
            )
            title.contains("Kashmir", true) -> Sextet(
                "Often called 'Paradise on Earth', Kashmir's history is tied to the Silk Road and centuries of Mughal gardening and artisan traditions.",
                "Apr to Oct", "PEAK",
                listOf("Shikara Ride", "Mughal Garden Walk", "Kashmiri Pheron & Saffron Shopping"),
                listOf("Scenic", "Romantic", "Quiet"),
                listOf("Dal Lake", "Gulmarg Gondola", "Pahalgam Valley", "Shalimar Bagh")
            )
            else -> Sextet(
                "A land of deep-rooted heritage and traditions, this destination reflects the vibrant soul of India's diverse geography.",
                "Oct to Mar", "SHOULDER",
                listOf("Local Market Walk", "Traditional Cuisine", "Heritage Site Visit"),
                listOf("Culture", "Discovery", "Local"),
                listOf("Iconic Landmark", "Scenic Viewpoint", "Cultural Market", "Signature Dining")
            )
        }

        val curatedImages = StateImageRepository.headerImagesFor(title)
        return DestinationCard(
            id = id,
            title = title,
            subtitle = subtitle,
            location = location,
            rating = rating,
            category = category,
            themeKey = themeKey,
            highlights = listOf("Top attractions", "Local cuisine", "Best photo spots"),
            attractions = curatedAttractions,
            mapQuery = "$title, $location",
            imageUrls = curatedImages,
            history = history,
            bestTime = bestTime,
            seasonalityStatus = status,
            popularExperiences = experiences,
            moodTags = moodTags
        )
    }

    private data class Sextet<A, B, C, D, E, F>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E, val sixth: F)

    private data class StateData(
        val id: String,
        val name: String,
        val subtitle: String,
        val location: String,
        val rating: String,
        val category: String,
        val themeKey: String,
        val keywords: String
    )

    private fun weatherFor(destination: String): String = when {
        destination.contains("Kerala", true) -> "29C, humid breeze, lush skies"
        destination.contains("Goa", true) -> "30C, sunset glow, coastal wind"
        destination.contains("Kashmir", true) -> "16C, crisp air, clear views"
        destination.contains("Rajasthan", true) -> "27C, warm light, dry breeze"
        destination.contains("Banaras", true) -> "25C, river haze, soft dawn light"
        destination.contains("Madhya", true) -> "24C, calm weather, forest air"
        else -> "27C, calm weather, golden light"
    }
}

enum class RecommendationAction {
    SKIP, LIKE, LONG_STAY, LOW_RATING, HIGH_RATING
}

data class AuthActionResult(
    val success: Boolean,
    val message: String? = null
)
