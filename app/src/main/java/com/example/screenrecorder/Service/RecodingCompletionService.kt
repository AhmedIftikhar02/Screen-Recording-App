package com.example.screenrecorder.Service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.example.screenrecorder.R
import java.io.File

class RecordingCompletionService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val videoFilePath = intent?.getStringExtra("videoPath") ?: return START_NOT_STICKY

        createNotificationChannel()
        val notification = createCompletionNotification(videoFilePath)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(2, notification)

        stopSelf()
        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "completion_channel",
                "Recording Completion",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for recording completion notifications"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createCompletionNotification(videoFilePath: String): Notification {
        // Intent to play the video
        val playVideoIntent = Intent(Intent.ACTION_VIEW).apply {
            val file = File(videoFilePath)
            val uri = FileProvider.getUriForFile(
                this@RecordingCompletionService,
                "${this@RecordingCompletionService.packageName}.fileprovider",
                file
            )
            setDataAndType(uri, "video/mp4")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Create a PendingIntent for the play video action
        val playVideoPendingIntent = PendingIntent.getActivity(
            this, 0, playVideoIntent, PendingIntent.FLAG_IMMUTABLE
        )

        // Intent to open the main activity
        val appOpenIntent = Intent(this, com.example.screenrecorder.Activities.MainActivity::class.java)
        val appOpenPendingIntent = PendingIntent.getActivity(
            this, 0, appOpenIntent, PendingIntent.FLAG_IMMUTABLE
        )

        // Create a share intent
        val shareIntent = createShareIntent(videoFilePath)
        val sharePendingIntent = PendingIntent.getActivity(
            this, 0, shareIntent, PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, "completion_channel")
            .setContentTitle("Recording Completed")
            .setContentText("Your video has been saved successfully.")
            .setSmallIcon(R.drawable.video_svgrepo_com__3_)
            .setAutoCancel(true)  // Makes the notification dismissible
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .addAction(R.drawable.play, "Open", playVideoPendingIntent)  // Action to play the video
            .addAction(R.drawable.share, "Share", sharePendingIntent)    // Action to share the video
            .setContentIntent(appOpenPendingIntent)  // Open the app when notification is clicked
            .build()
    }


    private fun createShareIntent(videoPath: String): Intent {
        val file = File(videoPath)
        val uri = FileProvider.getUriForFile(
            this, "${this.packageName}.fileprovider", file
        )

        return Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
