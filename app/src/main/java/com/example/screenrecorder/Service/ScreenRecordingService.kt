package com.example.screenrecorder.Service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.screenrecorder.R
import com.example.screenrecorder.Utilts.FileUtil
import com.example.screenrecorder.Utils.SharedPreferenceManager
import android.hardware.display.DisplayManager
import android.util.DisplayMetrics
import android.view.WindowManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import com.example.screenrecorder.Fragments.HomeFragment
import com.example.screenrecorder.Utilts.PermissionsManager

class ScreenRecordingService : Service() {

    private lateinit var videoFilePath: String
    private var mediaProjection: MediaProjection? = null
    private var mediaProjectionManager: MediaProjectionManager? = null
    private lateinit var mediaRecorder: MediaRecorder
    private var resultCode: Int = 0
    private var data: Intent? = null
    private val handler = Handler(Looper.getMainLooper())
    private var runnable: Runnable? = null

    private var elapsedTime = 0
    var resumeReceiver: BroadcastReceiver? = null
    var pauseReceiver: BroadcastReceiver? = null

    companion object{
        var isPaused = false
    }

    override fun onCreate() {
        super.onCreate()
        mediaProjectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        createNotificationChannel()
        startForeground(1, createNotification("00:00"))



    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (PermissionsManager.IsOverLayGranted(this) && SharedPreferenceManager.getSwitchState(this)){
            val intent = Intent(this, FloatingWidgetService::class.java)
            startService(intent)
        }

        HomeFragment.binding.noVideoView.visibility = android.view.View.GONE
        HomeFragment.binding.stopFab.visibility = View.VISIBLE
        HomeFragment.binding.fabAdd.visibility = View.GONE

        when (intent?.action) {
            "ACTION_PAUSE" -> {
                pauseRecording()
            }
            "ACTION_RESUME" -> {
                resumeRecording()
            }
            "ACTION_STOP" -> {
                stopSelf()
            }
            else -> {
                resultCode = intent?.getIntExtra("resultCode", 0) ?: 0
                data = intent?.getParcelableExtra("data")

                if (resultCode != 0 && data != null) {
                    mediaProjection = mediaProjectionManager?.getMediaProjection(resultCode, data!!)
                    videoFilePath = getOutputFilePath()
                    startRecording()
                    // Initialize the timer with the current elapsed time
                    startTimer { time ->
                        updateNotification(time)
                    }
                } else {
                    stopSelf()
                }
            }
        }

        resumeReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when(intent?.action) {
                    "com.example.resumeRecording" -> {
                        resumeRecording()
                    }
                }
            }
        }

        pauseReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when(intent?.action) {
                    "com.example.pauseRecording" -> {
                        pauseRecording()
                    }
                }
            }
        }

        val pauseFilter = IntentFilter("com.example.pauseRecording")
        ContextCompat.registerReceiver(this, pauseReceiver, pauseFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
//        registerReceiver(pauseReceiver, pauseFilter)

        val resumeFilter = IntentFilter("com.example.resumeRecording")
        ContextCompat.registerReceiver(this, resumeReceiver, resumeFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
//        registerReceiver(resumeReceiver, resumeFilter)



        return START_STICKY
    }


    private fun startRecording() {
        val fps = SharedPreferenceManager.getFps(this)
        val soundSource = SharedPreferenceManager.getSoundSource(this)
        val resolution = SharedPreferenceManager.getResolution(this)

        val setQuality = when (resolution) {
            "360p" -> 90000   // 0.9 Kbps
            "480p" -> 1500000  // 1.5 Mbps
            "720p" -> 8000000  // 8 Mbps
            "1080p" -> 12000000 // 12 Mbps
            else -> 8000000
        }

        val videoFrameRate = when (fps) {
            "30 FPS" -> 30
            "60 FPS" -> 60
            "90 FPS" -> 90
            else -> 60
        }

        val displayMetrics = DisplayMetrics()
        val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager.defaultDisplay.getRealMetrics(displayMetrics)
        val width = displayMetrics.widthPixels
        val height = displayMetrics.heightPixels

        mediaRecorder = MediaRecorder().apply {
            when (soundSource) {
                "Device Internal Audio" -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        setAudioSource(MediaRecorder.AudioSource.UNPROCESSED)
                    } else {
                        setAudioSource(MediaRecorder.AudioSource.DEFAULT)
                    }
                }
                "Mute" -> { /* No audio source set, so it will be silent */ }
                "Mice & Internal" -> {
                    setAudioSource(MediaRecorder.AudioSource.CAMCORDER)
                }
                else -> {
                    setAudioSource(MediaRecorder.AudioSource.CAMCORDER)
                }
            }
            setVideoSource(MediaRecorder.VideoSource.SURFACE)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            if (soundSource != "Mute") {
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            }
            setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            setOutputFile(videoFilePath)
            setVideoSize(width, height)
            setVideoFrameRate(videoFrameRate)
            // Additional settings to improve quality
            setAudioEncodingBitRate(192000) // 128 kbps for audio
            setVideoEncodingBitRate(setQuality)
            prepare()
        }

        // Register the MediaProjection callback to manage state changes
        mediaProjection?.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                super.onStop()
                // Handle the MediaProjection stop event, such as stopping the recording
                stopRecording()
            }
        }, handler)

        mediaProjection?.createVirtualDisplay(
            "ScreenRecording",
            width, height, displayMetrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            mediaRecorder.surface, null, handler
        )

        mediaRecorder.start()
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "recording_channel",
                "Screen Recording",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Channel for screen recording notifications"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(timerText: String): Notification {
        // Create intents for the actions (e.g., Pause/Play, Stop)
        val playPauseIntent = Intent(this, ScreenRecordingService::class.java).apply {
            action = if (isPaused) "ACTION_RESUME" else "ACTION_PAUSE"
        }
        val playPausePendingIntent: PendingIntent = PendingIntent.getService(
            this, 0, playPauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, ScreenRecordingService::class.java).apply {
            action = "ACTION_STOP"
        }
        val stopPendingIntent: PendingIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseIcon = if (isPaused) R.drawable.play else R.drawable.pause
        val playPauseText = if (isPaused) "Resume" else "Pause"

        // Create the notification
        return NotificationCompat.Builder(this, "recording_channel")
            .setContentTitle("Screen Recording")
            .setContentText(timerText)
            .setSmallIcon(R.drawable.video_svgrepo_com__3_)
            .setOngoing(true)
            .addAction(playPauseIcon, playPauseText, playPausePendingIntent)
            .addAction(R.drawable.record, "Stop", stopPendingIntent)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .build()
    }

    private fun updateNotification(timerText: String) {
        val notification = createNotification(timerText)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(1, notification)
    }

    private fun getOutputFilePath(): String {
        return FileUtil.getVideoFilePath(this)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {

        resumeReceiver?.let { unregisterReceiver(it) }
        pauseReceiver?.let { unregisterReceiver(it) }

        stopRecording()
        super.onDestroy()
    }

    private fun stopRecording() {
        try {
            if (PermissionsManager.IsOverLayGranted(this) && SharedPreferenceManager.getSwitchState(this)) {
                val stopFloatingService = Intent(this, FloatingWidgetService::class.java)
                stopService(stopFloatingService)
            }

            // Safely stop the recording
            if (this::mediaRecorder.isInitialized) {
                mediaRecorder.stop()
                mediaRecorder.reset()
                mediaRecorder.release()
            }

            mediaProjection?.stop()
            mediaProjection = null

            runnable?.let { handler.removeCallbacks(it) }

            // Reset elapsed time when stopping the recording
            elapsedTime = 0

            HomeFragment.binding.stopFab.visibility = View.GONE
            HomeFragment.binding.fabAdd.visibility = View.VISIBLE
            HomeFragment.binding.fabAdd.isEnabled = true

            val intent = Intent("com.example.screenrecorder.NEW_VIDEO")
            intent.putExtra("videoPath", videoFilePath)
            sendBroadcast(intent)

            val updateStopUiIntent = Intent("com.example.STOP_UI")
            sendBroadcast(updateStopUiIntent)

            HomeFragment.videoList.add(videoFilePath)
            HomeFragment.videoList.reverse()
            SharedPreferenceManager.saveVideoList(this, HomeFragment.videoList)
            HomeFragment.videoAdapter.notifyDataSetChanged()

            // Start the RecordingCompletionService to show a notification
            val completionIntent = Intent(this, RecordingCompletionService::class.java)
            completionIntent.putExtra("videoPath", videoFilePath)
            startService(completionIntent)

        } catch (e: IllegalStateException) {
            Log.d("error1", e.toString()) // Log the error to understand why it failed
        } catch (e: Exception) {
            Log.d("error2", e.toString()) // Catch any other potential exceptions
        }
    }


//    private fun stopRecording() {
//
//        if (PermissionsManager.IsOverLayGranted(this) && SharedPreferenceManager.getSwitchState(this)){
//            val stopFloatingService = Intent(this, FloatingWidgetService::class.java)
//            stopService(stopFloatingService)
//        }
//
//        runnable?.let { handler.removeCallbacks(it) }
//        mediaRecorder.stop()
//        mediaRecorder.reset()
//        mediaRecorder.release()
//        mediaProjection?.stop()
//        mediaProjection = null
//
//        // Reset elapsed time when stopping the recording
//        elapsedTime = 0
//
//        com.example.screenrecorder.Fragments.HomeFragment.Companion.binding.stopFab.visibility = android.view.View.GONE
//        com.example.screenrecorder.Fragments.HomeFragment.Companion.binding.fabAdd.visibility = android.view.View.VISIBLE
//        HomeFragment.binding.fabAdd.isEnabled = true
//
//        val intent = Intent("com.example.screenrecorder.NEW_VIDEO")
//        intent.putExtra("videoPath", videoFilePath)
//        sendBroadcast(intent)
//
//        val updateStopUiIntent = Intent("com.example.STOP_UI")
//        this.sendBroadcast(updateStopUiIntent)
//
//        com.example.screenrecorder.Fragments.HomeFragment.Companion.videoList.add(videoFilePath)
//        com.example.screenrecorder.Fragments.HomeFragment.Companion.videoList.reverse()
//        SharedPreferenceManager.saveVideoList(this, com.example.screenrecorder.Fragments.HomeFragment.Companion.videoList)
//        com.example.screenrecorder.Fragments.HomeFragment.Companion.videoAdapter.notifyDataSetChanged()
//
//        // Start the RecordingCompletionService to show a notification
//        val completionIntent = Intent(this, RecordingCompletionService::class.java)
//        completionIntent.putExtra("videoPath", videoFilePath)
//        startService(completionIntent)
//    }



    private fun startTimer(onTick: (String) -> Unit) {
        runnable = object : Runnable {
            override fun run() {
                if (!isPaused) {
                    val minutes = elapsedTime / 60
                    val secs = elapsedTime % 60

                    val time = String.format("%02d:%02d", minutes, secs)
                    onTick(time)

                    elapsedTime++
                }
                handler.postDelayed(this, 1000)
            }
        }

        handler.post(runnable!!)
    }


    fun pauseRecording() {
        if (!isPaused) {
            isPaused = true
            mediaRecorder.pause() // Pause the media recorder
            handler.removeCallbacks(runnable!!) // Pause the timer
            updateNotification("Paused")
            val changePlayBtnOfPopUp = Intent("com.example.pauseBtn")
            this.sendBroadcast(changePlayBtnOfPopUp)
        }
    }

     fun resumeRecording() {
        if (isPaused) {
            isPaused = false
            mediaRecorder.resume() // Resume the media recorder
            startTimer { time -> updateNotification(time) } // Resume the timer from where it left off

            val changePlayBtnOfPopUp = Intent("com.example.resumeBtn")
            this.sendBroadcast(changePlayBtnOfPopUp)
        }
    }

}