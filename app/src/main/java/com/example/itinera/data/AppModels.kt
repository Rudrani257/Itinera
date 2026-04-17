package com.example.itinera.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate

data class UserProfile(
    val name: String = "",
    val age: String = "",
    val city: String = "",
    val email: String = "",
    val bio: String = "",
    val tripsCompleted: String = "",
    val wishlistCount: String = "",
    val favoriteDestination: String = "",
    val travelStyle: String = "",
    val interests: List<String> = emptyList(),
    val badges: List<Badge> = emptyList(),
    val notifications: List<NotificationData> = emptyList()
)

data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String
)

data class NotificationData(
    val id: String,
    val title: String,
    val message: String,
    val iconName: String
)

data class TravelPreferenceDraft(
    val source: String = "Delhi",
    val destination: String = "Kerala",
    val startDate: LocalDate = LocalDate.now().plusDays(10),
    val endDate: LocalDate = LocalDate.now().plusDays(14),
    val budget: String = "Medium",
    val travelPace: String = "Medium",
    val dietaryPreferences: Set<String> = setOf("Vegetarian", "Non-Veg"),
    val groupSize: String = "2"
)

data class OnboardingHighlight(
    val title: String,
    val subtitle: String,
    val overline: String,
    val accent: Color
)

data class DestinationCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val location: String,
    val rating: String,
    val category: String,
    val themeKey: String,
    val highlights: List<String>,
    val attractions: List<String>,
    val mapQuery: String,
    val imageUrls: List<String> = emptyList(),
    val history: String = "",
    val bestTime: String = "",
    val seasonalityStatus: String = "PEAK", // PEAK, SHOULDER, OFF
    val popularExperiences: List<String> = emptyList(),
    val moodTags: List<String> = emptyList()
)

data class DashboardMetric(
    val label: String,
    val value: String
)

data class RecommendationSignal(
    val label: String,
    val value: String
)

data class ToolItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val checked: Boolean
)

data class ExpenseEntry(
    val id: String,
    val title: String,
    val amount: Double,
    val splitBetween: Int,
    val category: String = "Other",
    val receiptState: String
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val relation: String
)

data class AssistantMessage(
    val id: String,
    val sender: String,
    val message: String
)

data class CommunityPost(
    val id: String,
    val author: String,
    val authorImage: String = "",
    val location: String,
    val caption: String,
    val imageUrls: List<String> = emptyList(),
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val comments: Int = 0
)

data class ItineraryOverview(
    val title: String,
    val summary: String,
    val highlights: List<String>
)

data class TimelineStop(
    val id: String,
    val slot: String,
    val title: String,
    val category: String,
    val details: String,
    val nearbySuggestions: List<String>,
    val imageTheme: String,
    val mapQuery: String,
    val routeQuery: String,
    val qScore: Float = 0.5f
)

data class ItineraryDay(
    val dayNumber: Int,
    val label: String,
    val headline: String,
    val stops: List<TimelineStop>
)

data class AppTab(
    val key: String,
    val label: String,
    val icon: ImageVector
)
