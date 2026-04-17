package com.example.itinera.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreference(pref: UserPreference)

    @Query("SELECT * FROM user_preferences LIMIT 1")
    fun getPreference(): Flow<UserPreference?>
}

@Dao
interface TripDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: SavedTrip)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<SavedActivity>)

    @Transaction   
    @Query("SELECT * FROM saved_trips ORDER BY createdAt DESC")
    fun getAllTrips(): Flow<List<TripWithActivities>>

    @Transaction
    @Query("SELECT * FROM saved_trips WHERE tripId = :tripId")
    suspend fun getTripById(tripId: String): TripWithActivities?

    @Query("UPDATE saved_activities SET status = :newStatus WHERE activityId = :activityId")
    suspend fun updateActivityStatus(activityId: String, newStatus: ActivityStatus)

    @Query("DELETE FROM saved_trips")
    suspend fun clearAllTrips()

    @Query("DELETE FROM saved_trips WHERE tripId = :tripId")
    suspend fun deleteTripById(tripId: String)
}

@Dao
interface ProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getProfile(): Flow<ProfileEntity?>
}

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markAsRead(notificationId: Int)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
}
