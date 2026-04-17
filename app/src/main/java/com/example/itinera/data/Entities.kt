package com.example.itinera.data

import androidx.room.*
import java.util.UUID

@Entity(tableName = "user_preferences")
data class UserPreference(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val source: String,
    val destination: String,
    val travelPace: String,
    val budget: String
)

@Entity(tableName = "saved_trips")
data class SavedTrip(
    @PrimaryKey val tripId: String = UUID.randomUUID().toString(),
    val destination: String,
    val numDays: Int,
    val startDateLabel: String,
    val endDateLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ActivityStatus { PENDING, VISITED, SKIPPED }

@Entity(
    tableName = "saved_activities",
    foreignKeys = [ForeignKey(entity = SavedTrip::class, parentColumns = ["tripId"], childColumns = ["tripId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["tripId"])]
)
data class SavedActivity(
    @PrimaryKey val activityId: String = UUID.randomUUID().toString(),
    val tripId: String,
    val dayNumber: Int,
    val dateLabel: String,
    val arrivalTime: String,
    val departureTime: String,
    val transitTimeToNextMins: Int,
    val placeId: String,
    val placeName: String,
    val placeDesc: String,
    val category: String,
    val lat: Double,
    val lng: Double,
    val status: ActivityStatus = ActivityStatus.PENDING
)

// Relational query model
data class TripWithActivities(
    @Embedded val trip: SavedTrip,
    @Relation(
        parentColumn = "tripId",
        entityColumn = "tripId"
    )
    val activities: List<SavedActivity>
)

@Entity(tableName = "user_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val city: String = "",
    val bio: String = "",
    val travelStyle: String = "",
    val interests: String = "",
    val tripsCompleted: String = "",
    val wishlistCount: String = "",
    val favoriteDestination: String = ""
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "general" // e.g. "reminder", "countdown", "alert"
)
