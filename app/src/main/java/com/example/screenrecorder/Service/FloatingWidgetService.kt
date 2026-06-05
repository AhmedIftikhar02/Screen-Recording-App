package com.example.screenrecorder.Service

import android.app.ActivityManager
import android.app.AlertDialog
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.example.screenrecorder.Fragments.HomeFragment
import com.example.screenrecorder.R
import com.example.screenrecorder.Utils.SharedPreferenceManager
import com.example.screenrecorder.Utilts.PermissionsManager

class FloatingWidgetService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingWidget: View
    private lateinit var crossIcon: View
    var floatingToggle = false
    private var isLongPress = false
    private val longPressTimeout = 300L // Milliseconds
    var updateStopUiReceiver: BroadcastReceiver? = null
    var updatePlayUiReciever: BroadcastReceiver? = null
    var resumeReceiver : BroadcastReceiver? = null
    var pauseReceiver : BroadcastReceiver? = null

    var isRecording = true

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()




        // Inflate the floating widget layout
        floatingWidget = LayoutInflater.from(this).inflate(R.layout.layout_floating_widget, null)
        crossIcon = LayoutInflater.from(this).inflate(R.layout.layout_cross_icon, null)


        val playPauseImg = floatingWidget.findViewById<ImageView>(R.id.playPauseImg)
        val playBtn = floatingWidget.findViewById<CardView>(R.id.playPauseBtn)
        val stopBtn = floatingWidget.findViewById<CardView>(R.id.stopBtn)
        val cardViewMain = floatingWidget.findViewById<CardView>(R.id.cardViewMain)

        val popUpOpacity = SharedPreferenceManager.getOpacityPopup(this)
        when(popUpOpacity){
            "25%" -> {
                cardViewMain.setCardBackgroundColor(Color.parseColor("#40FFFFFF"))
                playBtn.setCardBackgroundColor(Color.parseColor("#40FFFFFF"))
                stopBtn.setCardBackgroundColor(Color.parseColor("#40FFFFFF"))
            }
            "50%" -> {
                cardViewMain.setCardBackgroundColor(Color.parseColor("#80FFFFFF"))
                playBtn.setCardBackgroundColor(Color.parseColor("#80FFFFFF"))
                stopBtn.setCardBackgroundColor(Color.parseColor("#80FFFFFF"))
            }
            "75%" -> {
                cardViewMain.setCardBackgroundColor(Color.parseColor("#BFFFFFFF"))
                playBtn.setCardBackgroundColor(Color.parseColor("#BFFFFFFF"))
                stopBtn.setCardBackgroundColor(Color.parseColor("#BFFFFFFF"))
            }
            "100%" -> {
                cardViewMain.setCardBackgroundColor(Color.parseColor("#FFFFFFFF"))
                playBtn.setCardBackgroundColor(Color.parseColor("#FFFFFFFF"))
                stopBtn.setCardBackgroundColor(Color.parseColor("#FFFFFFFF"))
            }
            else -> {
                cardViewMain.setCardBackgroundColor(Color.parseColor("#80FFFFFF"))
                playBtn.setCardBackgroundColor(Color.parseColor("#80FFFFFF"))
                stopBtn.setCardBackgroundColor(Color.parseColor("#80FFFFFF"))
            }
        }


        updatePlayUiReciever = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?){
                when(intent?.action){
                    "com.example.Play_UI" -> {
                        playPauseImg.setImageResource(R.drawable.pause)
                        stopBtn.visibility = View.VISIBLE
                    }
                }
            }

        }


        // Register the receiver
        val filterPlay = IntentFilter("com.example.Play_UI")
        ContextCompat.registerReceiver(this, updatePlayUiReciever, filterPlay, ContextCompat.RECEIVER_NOT_EXPORTED)
//        registerReceiver(updatePlayUiReciever, filterPlay)

        updateStopUiReceiver = object : BroadcastReceiver(){
            override fun onReceive(context: Context?, intent: Intent?){
                when(intent?.action){
                    "com.example.STOP_UI" -> {
                        playPauseImg.setImageResource(R.drawable.play)
                        stopBtn.visibility = View.GONE
                    }
                }
            }

        }


        // Register the receiver
        val filter = IntentFilter("com.example.STOP_UI")
        ContextCompat.registerReceiver(this, updateStopUiReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
//        registerReceiver(updateStopUiReceiver, filter)


        resumeReceiver = object : BroadcastReceiver(){
            override fun onReceive(context: Context?, intent: Intent?){
                when(intent?.action){
                    "com.example.resumeBtn" -> {
                       playPauseImg.setImageResource(R.drawable.pause)
                    }
                }
            }

        }

        val resumeFilter = IntentFilter("com.example.resumeBtn")
        ContextCompat.registerReceiver(this, resumeReceiver, resumeFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
//        registerReceiver(resumeReceiver, resumeFilter)

        pauseReceiver = object : BroadcastReceiver(){
            override fun onReceive(context: Context?, intent: Intent?){
                when(intent?.action){
                    "com.example.pauseBtn" -> {
                        playPauseImg.setImageResource(R.drawable.play)
                    }
                }
            }

        }

        val pauseFilter = IntentFilter("com.example.pauseBtn")
        ContextCompat.registerReceiver(this, pauseReceiver, pauseFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
//        registerReceiver(pauseReceiver, pauseFilter)




        // Set up layout parameters for the floating widget
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        // Set up layout parameters for the cross icon
        val crossParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        // Position the cross icon slightly above the bottom center
        crossParams.gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
        crossParams.y = 50 // Adjust this value to position the cross icon higher or lower

        // Set initial position of the widget
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 0
        params.y = 100

        // Get the WindowManager service
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // Add the widget and cross icon to the screen
        windowManager.addView(floatingWidget, params)
        windowManager.addView(crossIcon, crossParams)

        // Initially hide the cross icon
        crossIcon.visibility = View.GONE

        // Set up dragging functionality with long press detection
        floatingWidget.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var handler: Handler = Handler()

            private val longPressRunnable = Runnable {
                isLongPress = true
                crossIcon.visibility = View.VISIBLE // Show the cross icon on long press
            }
            private val clickThreshold = 10 // Adjust this threshold as needed

            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        handler.postDelayed(longPressRunnable, longPressTimeout)
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val deltaX = (event.rawX - initialTouchX).toInt()
                        val deltaY = (event.rawY - initialTouchY).toInt()
                        if (isLongPress || Math.abs(deltaX) > clickThreshold || Math.abs(deltaY) > clickThreshold) {
                            handler.removeCallbacks(longPressRunnable)
                            isLongPress = true
                            params.x = initialX + deltaX
                            params.y = initialY + deltaY
                            windowManager.updateViewLayout(floatingWidget, params)

                            // Check if the widget is dragged near the cross icon
                            val crossIconView = crossIcon.findViewById<ImageView>(R.id.cross_icon)
                            val crossIconLocation = IntArray(2)
                            crossIconView.getLocationOnScreen(crossIconLocation)

                            if (event.rawY >= crossIconLocation[1] - 50) { // Adjust the threshold as needed
                                floatingWidget.alpha = 0.5f // Visual feedback when near the cross icon
                            } else {
                                floatingWidget.alpha = 1.0f
                            }
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        handler.removeCallbacks(longPressRunnable)
                        if (isLongPress) {
                            isLongPress = false
                            crossIcon.visibility = View.GONE

                            // Check if the widget is dropped on the cross icon
                            val crossIconView = crossIcon.findViewById<ImageView>(R.id.cross_icon)
                            val crossIconLocation = IntArray(2)
                            crossIconView.getLocationOnScreen(crossIconLocation)

                            if (event.rawY >= crossIconLocation[1] - 50) { // Adjust the threshold as needed
                                stopSelf() // Stop the service, which removes the floating widget
                            }
                        } else {
                            // If there was no significant movement, consider it a click
                            floatingWidget.performClick()
                        }
                        return true
                    }
                    else -> return false
                }
            }
        })

        // Set up click listener to show options

        playBtn.setOnClickListener {
               if (!isScreenRecordingServiceRunning()) {
                   Toast.makeText(this, "Service is not running", Toast.LENGTH_SHORT).show()
                   val startRecordingIntent = Intent("com.example.startRecording")
                   this.sendBroadcast(startRecordingIntent)
                   isRecording = true
               }else{
                   if (isRecording){
                       playPauseImg.setImageResource(R.drawable.play)
                       pauseRecording()
                       isRecording = false
                   }else{
                       playPauseImg.setImageResource(R.drawable.pause)
                       resumeRecording()
                       isRecording = true
                   }
               }
        }

        stopBtn.setOnClickListener {
            if (isScreenRecordingServiceRunning()){
                val intent = Intent(this, ScreenRecordingService::class.java)
                stopService(intent)
                playPauseImg.setImageResource(R.drawable.play)
                stopBtn.visibility = View.GONE
                Toast.makeText(this, "Service is running", Toast.LENGTH_SHORT).show()
            }

        }

        floatingWidget.setOnClickListener {
            if (floatingToggle) {
                // Close animation: Slide up and fade out (disappear upwards)
                playBtn.animate()
                    .alpha(0.0f)                  // Fade out
                    .translationY(-100f)           // Slide up (move upwards off-screen)
                    .setDuration(300)              // Animation duration
                    .withEndAction {
                        playBtn.visibility = View.GONE
                        playBtn.isEnabled = false// Set visibility to GONE after animation
                    }
                    .start()

                stopBtn.animate()
                    .alpha(0.0f)
                    .translationY(-100f)
                    .setDuration(300)
                    .withEndAction {
                        stopBtn.visibility = View.GONE
                        stopBtn.isEnabled = false
                    }
                    .start()

                floatingToggle = false
            } else {
                // Open animation: Slide down and fade in (appear from above)
                if (isScreenRecordingServiceRunning()) {
                    val isPaused = ScreenRecordingService.isPaused
                    if (isPaused){
                        playPauseImg.setImageResource(R.drawable.play)
                    }else{
                        playPauseImg.setImageResource(R.drawable.pause)
                    }

                     // Set pause image if service is running
                    stopBtn.visibility = View.VISIBLE
                    playBtn.visibility = View.VISIBLE
                    stopBtn.isEnabled = true
                    playBtn.isEnabled = true
                } else {
                    playPauseImg.setImageResource(R.drawable.play)
                     // Set pause image if service is running // Set play image if service is not running
                    stopBtn.visibility = View.GONE
                    playBtn.visibility = View.VISIBLE
                    playBtn.isEnabled = true
                    stopBtn.isEnabled = false
                }

                playBtn.alpha = 0.0f
                playBtn.translationY = -100f       // Start off-screen above
                playBtn.animate()
                    .alpha(1.0f)                  // Fade in
                    .translationY(0f)             // Slide down to original position
                    .setDuration(300)             // Animation duration
                    .start()

                stopBtn.alpha = 0.0f
                stopBtn.translationY = -100f
                stopBtn.animate()
                    .alpha(1.0f)
                    .translationY(0f)
                    .setDuration(300)
                    .start()

                floatingToggle = true
            }
        }



    }

    private fun resumeRecording() {
        val resumeIntent = Intent("com.example.resumeRecording")
        this.sendBroadcast(resumeIntent)
    }

    private fun pauseRecording() {
        val pauseIntent = Intent("com.example.pauseRecording")
        this.sendBroadcast(pauseIntent)
    }

    private fun isScreenRecordingServiceRunning() : Boolean{
        val manager = this.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (ScreenRecordingService::class.java.name == service.service.className) {
                return true
            }
        }
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(updateStopUiReceiver)
        unregisterReceiver(updatePlayUiReciever)
        unregisterReceiver(resumeReceiver)
        unregisterReceiver(pauseReceiver)
        if (::floatingWidget.isInitialized) {
            windowManager.removeView(floatingWidget)
        }
        if (::crossIcon.isInitialized) {
            windowManager.removeView(crossIcon)
        }
    }
}