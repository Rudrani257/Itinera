package com.example.itinera.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.itinera.R
import com.example.itinera.data.AppDatabase
import com.example.itinera.data.NotificationEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.app.PendingIntent
import android.content.Intent
import android.util.Log

class TripReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val title = inputData.getString("title") ?: "Itinera Alert"
        val message = inputData.getString("message") ?: "Time for your next trip!"
        val type = inputData.getString("type") ?: "reminder"

        Log.d("TripReminderWorker", "Executing worker for type: $type, message: $message")

        try {
            // 1. Insert into local Room DB so it shows up in in-app notification center
            val db = AppDatabase.getDatabase(applicationContext)
            db.notificationDao().insertNotification(
                NotificationEntity(
                    title = title,
                    message = message,
                    type = type
                )
            )

            // 2. Trigger native device notification
            showDeviceNotification(title, message)

            Result.success()
        } catch (e: Exception) {
            Log.e("TripReminderWorker", "Failed to execute notification logic", e)
            Result.retry()
        }
    }

    private fun showDeviceNotification(title: String, message: String) {
        val channelId = "itinera_trip_reminders"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Trip Reminders"
            val descriptionText = "Notifications for upcoming trips and travel alerts"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Cannot post notification natively, but it's already in the DB
                return
            }
        }

        val intent = Intent(applicationContext, com.example.itinera.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) 
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(applicationContext)) {
            try {
                notify(System.currentTimeMillis().toInt(), builder.build())
            }catch (e: SecurityException){
                Log.e("TripReminderWorker", "Missing permission: ", e)
            }
        }
    }
}
