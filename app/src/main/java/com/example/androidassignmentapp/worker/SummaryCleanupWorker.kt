package com.example.androidassignmentapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.androidassignmentapp.R
import com.example.androidassignmentapp.data.ObservationDatabase
import java.io.File

class SummaryCleanupWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val database = ObservationDatabase.getDatabase(context)
            val count = database.observationDao().getObservationCount()

            cleanupCacheFiles()
            sendNotification(count)

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun cleanupCacheFiles() {
        val filesDir = context.filesDir
        val files = filesDir.listFiles() ?: return
        val now = System.currentTimeMillis()
        val sevenDaysMs = 7 * 24 * 60 * 60 * 1000L

        for (file in files) {
            if (file.name.startsWith("temp_") && now - file.lastModified() > sevenDaysMs) {
                file.delete()
            }
        }
    }

    private fun sendNotification(observationCount: Int) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "ecotrack_summary_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "EcoTrack Summary",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Periodic summary of logged EcoTrack field observations"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle("EcoTrack Daily Summary")
            .setContentText("You have $observationCount observations recorded in your journal.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "EcoTrackSummaryCleanupWork"
    }
}
