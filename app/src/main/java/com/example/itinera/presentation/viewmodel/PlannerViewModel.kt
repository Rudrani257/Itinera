package com.example.itinera.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class PlannerState(
    val source: String = "",
    val destination: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val transportMediums: Set<String> = emptySet(),
    val budget: String = "Medium",
    val travelPace: String = "Medium",
    val dietaryPreferences: Set<String> = emptySet(),
    val groupSize: String = "2",
    val interests: Set<String> = emptySet(),
    val isGenerating: Boolean = false,
    val itineraryResult: StructuredItinerary? = null
)

data class StructuredItinerary(
    val tripId: String = "",
    val destination: String,
    val summary: String,
    val weather: String,
    val placeDetails: String,
    val days: List<ItineraryDayPlan>
)

data class ItineraryDayPlan(
    val dayNumber: Int,
    val dateLabel: String,
    val headline: String,
    val activities: List<TimelineActivity>,
    val completedPlaces: Int = 0,
    val totalPlaces: Int = 0,
    val completionRatio: Float = 0f
)

data class TimelineActivity(
    val arrivalTime: String,
    val departureTime: String,
    val transitTimeToNextMins: Int,
    val title: String,
    val description: String,
    val nearby: List<String>,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val timeRequiredMins: Int = 0,
    val activityId: String = "",
    val status: com.example.itinera.data.ActivityStatus = com.example.itinera.data.ActivityStatus.PENDING
)

class PlannerViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(PlannerState())
    val uiState: StateFlow<PlannerState> = _uiState.asStateFlow()
    
    private val tripDao = com.example.itinera.data.AppDatabase.getDatabase(application).tripDao()

    val allSavedTrips = tripDao.getAllTrips()

    // Mock India locations for auto-suggest
    val indianLocations = listOf(
        "Mumbai, Maharashtra", "Delhi", "Bengaluru, Karnataka", "Hyderabad, Telangana",
        "Ahmedabad, Gujarat", "Chennai, Tamil Nadu", "Kolkata, West Bengal",
        "Jaipur, Rajasthan", "Udaipur, Rajasthan", "Kochi, Kerala", "Munnar, Kerala",
        "Goa", "Srinagar, Kashmir", "Leh, Ladakh", "Manali, Himachal Pradesh",
        "Shimla, Himachal Pradesh", "Varanasi, Uttar Pradesh", "Agra, Uttar Pradesh",
        "Rishikesh, Uttarakhand", "Darjeeling, West Bengal", "Gangtok, Sikkim"
    )

    // Used for the Destination dropdown: states only (no cities/places).
    val indianStates = listOf(
        "Rajasthan",
        "Goa",
        "Kerala",
        "Kashmir",
        "Delhi",
        "Maharashtra",
        "Gujarat",
        "Assam",
        "Himachal Pradesh",
        "Tamil Nadu",
        "Karnataka",
        "Meghalaya"
    )

    fun updateSource(query: String) = _uiState.update { it.copy(source = query) }
    fun updateDestination(query: String) = _uiState.update { it.copy(destination = query) }
    
    fun setDateRange(start: LocalDate, end: LocalDate) = _uiState.update { 
        it.copy(startDate = start, endDate = end) 
    }

    fun toggleTransport(medium: String) = _uiState.update { state ->
        val updated = if (state.transportMediums.contains(medium)) {
            state.transportMediums - medium
        } else {
            state.transportMediums + medium
        }
        state.copy(transportMediums = updated)
    }

    fun setBudget(budget: String) = _uiState.update { it.copy(budget = budget) }
    fun setPace(pace: String) = _uiState.update { it.copy(travelPace = pace) }

    fun toggleDietary(diet: String) = _uiState.update { state ->
        val updated = if (state.dietaryPreferences.contains(diet)) {
            state.dietaryPreferences - diet
        } else {
            state.dietaryPreferences + diet
        }
        state.copy(dietaryPreferences = updated)
    }

    fun setGroupSize(size: String) = _uiState.update { 
        it.copy(groupSize = size.filter { char -> char.isDigit() }) 
    }

    fun toggleInterest(interest: String) = _uiState.update { state ->
        val updated = if (state.interests.contains(interest)) {
            state.interests - interest
        } else {
            state.interests + interest
        }
        state.copy(interests = updated)
    }

    fun generateItinerary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true) }
            
            // Simulate AI generation time
            delay(1800)
            
            val state = _uiState.value
            val engine = com.example.itinera.domain.SmartItineraryEngine()
            val dest = state.destination.ifBlank { "Jaipur" }
            
            // IMPORTANT: Insert Google Maps API Key here to fetch real data
            val apiKey = "YOUR_GOOGLE_MAPS_KEY_HERE"
            
            val start = state.startDate ?: LocalDate.now()
            val end = state.endDate ?: LocalDate.now().plusDays(2)
            val requestedDays = (end.toEpochDay() - start.toEpochDay() + 1).coerceAtMost(10).toInt()

            val validPlaces = engine.fetchDynamicPlaces(dest, apiKey, requestedDays)
            val maxPossibleDays = (validPlaces.size / 4).coerceAtLeast(1)
            val numDays = requestedDays.coerceAtMost(maxPossibleDays)
            
            val weather = "Expected: 24°C - 28°C. Pleasant breeze, mostly sunny." // Placeholder or fetch dynamic later

            val generatedTripId = java.util.UUID.randomUUID().toString()
            
            val daysList = if (validPlaces.isNotEmpty()) {
                val timelines = engine.generateMultiDayTimeline(validPlaces, numDays, state.interests)
                timelines.mapIndexed { idx, timeline ->
                    val dayNumber = idx + 1
                    val activities = timeline.mapIndexed { actIdx, activityData ->
                        val activityId = "${generatedTripId}_${dayNumber}_${actIdx + 1}_${activityData.place.id}"
                        TimelineActivity(
                            arrivalTime = activityData.arrivalTime,
                            departureTime = activityData.departureTime,
                            transitTimeToNextMins = activityData.transitTimeToNextMins,
                            title = activityData.place.name,
                            description = activityData.place.description,
                            nearby = activityData.place.nearbySuggestions,
                            lat = activityData.place.lat,
                            lng = activityData.place.lng,
                            timeRequiredMins = activityData.place.timeRequiredMins,
                            activityId = activityId,
                            status = activityData.status
                        )
                    }

                    val completed = activities.count { it.status == com.example.itinera.data.ActivityStatus.VISITED }
                    val total = activities.size
                    val ratio = if (total > 0) completed.toFloat() / total.toFloat() else 0f

                    ItineraryDayPlan(
                        dayNumber = dayNumber,
                        dateLabel = start.plusDays(idx.toLong()).toString(),
                        headline = if (timeline.isEmpty()) "Free Day - Relax and hit local cafes!" else "Exploring ${timeline.firstOrNull()?.place?.clusterRegion ?: dest} Region",
                        activities = activities,
                        completedPlaces = completed,
                        totalPlaces = total,
                        completionRatio = ratio
                    )
                }
            } else {
                (0 until numDays).map { dayIdx ->
                    val dayNumber = dayIdx + 1
                    val destKey = dest.ifBlank { "Destination" }
                    val fallbackActivities = listOf(
                        TimelineActivity(
                            arrivalTime = "",
                            departureTime = "",
                            transitTimeToNextMins = 20,
                            title = "Signature Landmark",
                            description = "Start your day with an iconic local highlight.",
                            nearby = emptyList(),
                            lat = 0.0,
                            lng = 0.0,
                            timeRequiredMins = 90,
                            activityId = "${generatedTripId}_${dayNumber}_1_fallback_1",
                            status = com.example.itinera.data.ActivityStatus.PENDING
                        ),
                        TimelineActivity(
                            arrivalTime = "",
                            departureTime = "",
                            transitTimeToNextMins = 15,
                            title = "Local Market",
                            description = "Explore crafts, street snacks, and local rhythm.",
                            nearby = emptyList(),
                            lat = 0.0,
                            lng = 0.0,
                            timeRequiredMins = 60,
                            activityId = "${generatedTripId}_${dayNumber}_2_fallback_2",
                            status = com.example.itinera.data.ActivityStatus.PENDING
                        ),
                        TimelineActivity(
                            arrivalTime = "",
                            departureTime = "",
                            transitTimeToNextMins = 25,
                            title = "Lunch & Relax",
                            description = "Recharge with authentic local cuisine and downtime.",
                            nearby = emptyList(),
                            lat = 0.0,
                            lng = 0.0,
                            timeRequiredMins = 75,
                            activityId = "${generatedTripId}_${dayNumber}_3_fallback_3",
                            status = com.example.itinera.data.ActivityStatus.PENDING
                        ),
                        TimelineActivity(
                            arrivalTime = "",
                            departureTime = "",
                            transitTimeToNextMins = 10,
                            title = "Evening Views",
                            description = "Wrap up the day with a scenic sunset spot.",
                            nearby = emptyList(),
                            lat = 0.0,
                            lng = 0.0,
                            timeRequiredMins = 60,
                            activityId = "${generatedTripId}_${dayNumber}_4_fallback_4",
                            status = com.example.itinera.data.ActivityStatus.PENDING
                        )
                    )

                    val completed = fallbackActivities.count { it.status == com.example.itinera.data.ActivityStatus.VISITED }
                    val total = fallbackActivities.size
                    val ratio = if (total > 0) completed.toFloat() / total.toFloat() else 0f

                    ItineraryDayPlan(
                        dayNumber = dayNumber,
                        dateLabel = start.plusDays(dayIdx.toLong()).toString(),
                        headline = "Discovering the essence of $destKey",
                        activities = fallbackActivities,
                        completedPlaces = completed,
                        totalPlaces = total,
                        completionRatio = ratio
                    )
                }
            }

            val mockItinerary = StructuredItinerary(
                tripId = generatedTripId,
                destination = dest,
                summary = "An AI-curated ${state.travelPace.lowercase()} pace journey to $dest focusing on ${state.interests.joinToString(", ").lowercase().ifBlank { "local highlights" }}. Real-world proximity routing applied.",
                weather = weather,
                placeDetails = "Your itinerary incorporates smart clustering to group proximal places. You can tap any location to open it in Google Maps.",
                days = daysList
            )
            
            val savedTrip = com.example.itinera.data.SavedTrip(
                tripId = generatedTripId,
                destination = dest,
                numDays = numDays,
                startDateLabel = start.toString(),
                endDateLabel = end.toString()
            )
            val savedActivities = daysList.flatMap { day ->
                day.activities.map { activity ->
                    com.example.itinera.data.SavedActivity(
                        activityId = activity.activityId,
                        tripId = generatedTripId,
                        dayNumber = day.dayNumber,
                        dateLabel = day.dateLabel,
                        arrivalTime = activity.arrivalTime,
                        departureTime = activity.departureTime,
                        transitTimeToNextMins = activity.transitTimeToNextMins,
                        placeId = activity.title, // UI-level placeholder; placeId can be improved later without breaking schema
                        placeName = activity.title,
                        placeDesc = activity.description,
                        category = "Generated",
                        lat = activity.lat,
                        lng = activity.lng,
                        status = activity.status
                    )
                }
            }
            
            tripDao.insertTrip(savedTrip)
            tripDao.insertActivities(savedActivities)
            
            // Schedule Workers (1 Day Before and Same Day Morning)
            val now = LocalDateTime.now()
            val tripDateStart = start.atStartOfDay()

            val oneDayBefore = tripDateStart.minusDays(1).plusHours(9) // 9 AM day before
            val sameDayMorning = tripDateStart.plusHours(8) // 8 AM same day

            val workManager = androidx.work.WorkManager.getInstance(getApplication())

            if (oneDayBefore.isAfter(now)) {
                val delay = ChronoUnit.SECONDS.between(now, oneDayBefore)
                val oneDayRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.itinera.workers.TripReminderWorker>()
                    .setInitialDelay(delay, java.util.concurrent.TimeUnit.SECONDS)
                    .setInputData(
                        androidx.work.Data.Builder()
                            .putString("title", "Trip Countdown ✈️")
                            .putString("message", "Your trip to $dest starts tomorrow! Pack your bags!")
                            .putString("type", "countdown")
                            .build()
                    )
                    .addTag("trip_$generatedTripId")
                    .build()
                workManager.enqueue(oneDayRequest)
            }

            if (sameDayMorning.isAfter(now)) {
                val delay = ChronoUnit.SECONDS.between(now, sameDayMorning)
                val sameDayRequest = androidx.work.OneTimeWorkRequestBuilder<com.example.itinera.workers.TripReminderWorker>()
                    .setInitialDelay(delay, java.util.concurrent.TimeUnit.SECONDS)
                    .setInputData(
                        androidx.work.Data.Builder()
                            .putString("title", "Trip Reminder ✈️")
                            .putString("message", "Today is the day! Enjoy your trip to $dest!")
                            .putString("type", "alert")
                            .build()
                    )
                    .addTag("trip_$generatedTripId")
                    .build()
                workManager.enqueue(sameDayRequest)
            }
            
            // Send Immediate Success Notification
            sendInstantNotification(dest)
            
            _uiState.update { it.copy(isGenerating = false, itineraryResult = mockItinerary) }
        }
    }
    
    fun resetWizard() {
        _uiState.update { it.copy(itineraryResult = null) }
    }
    
    fun updateActivityStatus(activityId: String, tripId: String, newStatus: com.example.itinera.data.ActivityStatus) {
        viewModelScope.launch {
            tripDao.updateActivityStatus(activityId, newStatus)
            loadTrip(tripId) // Reload the UI to reflect changes
        }
    }

    fun loadTrip(tripId: String) {
        viewModelScope.launch {
            val trip = tripDao.getTripById(tripId) ?: return@launch
            val offlinePlaces = com.example.itinera.data.local.OfflinePlacesProvider.getPlacesForState(trip.trip.destination)
            val timeByName = offlinePlaces.associateBy { it.name }
            val daysList = trip.activities.groupBy { it.dayNumber }.toSortedMap().map { (dayNum, acts) ->
                val sortedActs = if (acts.any { it.arrivalTime.isNotBlank() }) {
                    acts.sortedBy { it.arrivalTime }
                } else {
                    acts.sortedBy { it.activityId }
                }

                ItineraryDayPlan(
                    dayNumber = dayNum,
                    dateLabel = acts.firstOrNull()?.dateLabel ?: "",
                    headline = "Day $dayNum",
                    activities = sortedActs.map { act ->
                        val timeRequired = timeByName[act.placeName]?.timeRequiredMins ?: 60
                        TimelineActivity(
                            arrivalTime = act.arrivalTime,
                            departureTime = act.departureTime,
                            transitTimeToNextMins = act.transitTimeToNextMins,
                            title = act.placeName,
                            description = act.placeDesc,
                            nearby = emptyList(), // Can add if needed
                            lat = act.lat,
                            lng = act.lng,
                            timeRequiredMins = timeRequired,
                            activityId = act.activityId,
                            status = act.status
                        )
                    },
                    completedPlaces = acts.count { it.status == com.example.itinera.data.ActivityStatus.VISITED },
                    totalPlaces = acts.size,
                    completionRatio = if (acts.isNotEmpty()) {
                        acts.count { it.status == com.example.itinera.data.ActivityStatus.VISITED }.toFloat() / acts.size.toFloat()
                    } else 0f
                )
            }
            
            val loadedItinerary = StructuredItinerary(
                tripId = trip.trip.tripId,
                destination = trip.trip.destination,
                summary = "Your saved ${trip.trip.numDays}-day journey to ${trip.trip.destination}.",
                weather = "Expected: 24°C - 28°C. Pleasant breeze, mostly sunny.",
                placeDetails = "Saved trip loaded from offline storage. You can tap any location to open it in Google Maps.",
                days = daysList
            )
            
            _uiState.update { it.copy(isGenerating = false, itineraryResult = loadedItinerary) }
        }
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            tripDao.deleteTripById(tripId)
            androidx.work.WorkManager.getInstance(getApplication()).cancelAllWorkByTag("trip_$tripId")
        }
    }

    fun sendInstantNotification(destination: String) {
        val application = getApplication<Application>()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    application,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }
        
        val channelId = "itinera_trip_reminders"
        val notificationManager = application.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId, 
                "Trip Reminders", 
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for upcoming trips and travel alerts"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        val intent = android.content.Intent(application, com.example.itinera.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = android.app.PendingIntent.getActivity(
            application,
            0,
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val builder = androidx.core.app.NotificationCompat.Builder(application, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Itinerary Ready \u2708\ufe0f")
            .setContentText("Your trip to $destination is ready. Explore now!")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setDefaults(androidx.core.app.NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
