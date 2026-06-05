
package com.example.screenrecorder.Fragments

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Environment
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import com.example.screenrecorder.Activities.MainActivity
import com.example.screenrecorder.Adapter.HomeAdapter
import com.example.screenrecorder.R
import com.example.screenrecorder.Service.FloatingWidgetService
import com.example.screenrecorder.Service.ScreenRecordingService
import com.example.screenrecorder.Utils.SharedPreferenceManager
import com.example.screenrecorder.Utilts.FileUtil
import com.example.screenrecorder.Utilts.PermissionsManager
import com.example.screenrecorder.databinding.FragmentHomeBinding
import java.io.File


class HomeFragment : Fragment() {

    companion object {
        const val REQUEST_CODE_SCREEN_CAPTURE = 1001
        lateinit var videoList: MutableList<String>
        lateinit var videoAdapter: HomeAdapter
        lateinit var binding: FragmentHomeBinding
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        videoList = SharedPreferenceManager.getVideoList(requireContext()).toMutableList()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpAdapter()
        setupFabAnimation()

        binding.cheking.visibility = View.GONE

        binding.cheking.setOnClickListener {
            Toast.makeText(requireContext(), "Checking Click", Toast.LENGTH_SHORT).show()
            PermissionsManager.requestReadStoragePermission(requireContext())
        }

        binding.stopFab.setOnClickListener {

            // SEND BROADCAST INTENT TO FLOATING WIDGET SERVICE TO UPDATE UI
            try {
                val updateStopUiIntent = Intent("com.example.STOP_UI")
                requireContext().sendBroadcast(updateStopUiIntent)

                val stopIntent = Intent(requireContext(), ScreenRecordingService::class.java)
                requireContext().stopService(stopIntent)
                Toast.makeText(requireContext(), "Recording stopped.", Toast.LENGTH_SHORT).show()
            }catch (e: Exception){
                Log.d("ErrorHome", e.toString())
            }

        }


        // startRecording from Floating Widget

        val updatePlayUiReciever = object : BroadcastReceiver(){
            override fun onReceive(context: Context?, intent: Intent?){
                when(intent?.action){
                    "com.example.startRecording" -> {
                        if (PermissionsManager.IsOverLayGranted(requireContext())
                            && PermissionsManager.isWriteStorageGranted(requireContext())
                            && PermissionsManager.isRecordAudioGranted(requireContext())
                            && PermissionsManager.isReadStorageGranted(requireContext())
                        ) {
                            startScreenRecording()
                        } else {
                            if (!PermissionsManager.IsOverLayGranted(requireContext()))  PermissionsManager.requestOverLayPermission(requireContext())
                            if (!PermissionsManager.isWriteStorageGranted(requireContext()))  PermissionsManager.requestWriteStoragePermission(requireContext())
                            if (!PermissionsManager.isRecordAudioGranted(requireContext()))  PermissionsManager.requestRecordAudioPermission(requireContext())
                            if (!PermissionsManager.isReadStorageGranted(requireContext()))  PermissionsManager.requestReadStoragePermission(requireContext())
                        }
                    }
                }
            }

        }

        val filter = IntentFilter("com.example.startRecording")
        ContextCompat.registerReceiver(requireContext(), updatePlayUiReciever, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
//        requireContext().registerReceiver(updatePlayUiReciever, filter)




        binding.fabAdd.setOnClickListener {
            if (PermissionsManager.IsOverLayGranted(requireContext())
                && PermissionsManager.isWriteStorageGranted(requireContext())
                && PermissionsManager.isRecordAudioGranted(requireContext())
                && PermissionsManager.isReadStorageGranted(requireContext())
            ) {
                startScreenRecording()
            } else {
                if (!PermissionsManager.IsOverLayGranted(requireContext()))  PermissionsManager.requestOverLayPermission(requireContext())
                if (!PermissionsManager.isWriteStorageGranted(requireContext()))  PermissionsManager.requestWriteStoragePermission(requireContext())
                if (!PermissionsManager.isRecordAudioGranted(requireContext()))  PermissionsManager.requestRecordAudioPermission(requireContext())
                if (!PermissionsManager.isReadStorageGranted(requireContext()))  PermissionsManager.requestReadStoragePermission(requireContext())
            }
        }
        binding.noVideoStart.setOnClickListener {
            if (PermissionsManager.IsOverLayGranted(requireContext())
                && PermissionsManager.isWriteStorageGranted(requireContext())
                && PermissionsManager.isRecordAudioGranted(requireContext())
                && PermissionsManager.isReadStorageGranted(requireContext())
            ) {
                startScreenRecording()
            } else {
                if (!PermissionsManager.IsOverLayGranted(requireContext()))  PermissionsManager.requestOverLayPermission(requireContext())
                if (!PermissionsManager.isWriteStorageGranted(requireContext()))  PermissionsManager.requestWriteStoragePermission(requireContext())
                if (!PermissionsManager.isRecordAudioGranted(requireContext()))  PermissionsManager.requestRecordAudioPermission(requireContext())
                if (!PermissionsManager.isReadStorageGranted(requireContext()))  PermissionsManager.requestReadStoragePermission(requireContext())
            }
        }
    }

    private fun setUpAdapter() {
        videoAdapter = HomeAdapter(requireContext(), videoList)
        binding.homeRecyclerView.adapter = videoAdapter
        binding.homeRecyclerView.setHasFixedSize(true)
        binding.homeRecyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
    }

    private fun startScreenRecording() {
        val mediaProjectionManager =
            requireActivity().getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(
            mediaProjectionManager.createScreenCaptureIntent(),
            REQUEST_CODE_SCREEN_CAPTURE
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_SCREEN_CAPTURE) {
            if (resultCode == AppCompatActivity.RESULT_OK && data != null) {

                val timeDelayMillis = getTimeDelayInMillis(requireContext())

                val countDownTimer = object : CountDownTimer(timeDelayMillis, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        MainActivity.binding.countTxt.text = (millisUntilFinished / 1000).toString()
                        binding.noVideoView.visibility = View.GONE
                        binding.fabAdd.isEnabled = false
                    }

                    override fun onFinish() {
                        MainActivity.binding.countView.visibility = View.GONE
                        MainActivity.binding.countTxt.text = ""

                        // SEND BROADCAST INTENT TO FLOATING WIDGET SERVICE TO UPDATE UI

                        val updateStartUiIntent = Intent("com.example.Play_UI")
                        requireContext().sendBroadcast(updateStartUiIntent)



                        val serviceIntent =
                            Intent(requireContext(), ScreenRecordingService::class.java).apply {
                                putExtra("resultCode", resultCode)
                                putExtra("data", data)
                            }
                        requireContext().startService(serviceIntent)
                        binding.stopFab.visibility = View.VISIBLE

                        if (!isFloatingWidgetServiceRunning() && SharedPreferenceManager.getSwitchState(requireContext())){
                            val intent = Intent(requireContext(), FloatingWidgetService::class.java)
                            requireContext().startService(intent)
                        }

                    }
                }
                // Show the countdown view and start the countdown
                MainActivity.binding.countView.visibility = View.VISIBLE
                countDownTimer.start()

            }
        }
    }

    fun getTimeDelayInMillis(context: Context): Long {
        val timeDelayString = SharedPreferenceManager.getTimeDelay(context) ?: "3 sec"
        return when (timeDelayString) {
            "3 sec" -> 3000L
            "5 sec" -> 5000L
            "10 sec" -> 10000L
            else -> 3000L // Default to 3 seconds
        }
    }


    private fun setupFabAnimation() {
        val scaleAnimation = ScaleAnimation(
            1f, 1.2f, // Start and end values for the X axis scaling
            1f, 1.2f, // Start and end values for the Y axis scaling
            Animation.RELATIVE_TO_SELF, 0.5f, // Pivot point of X scaling
            Animation.RELATIVE_TO_SELF, 0.5f  // Pivot point of Y scaling
        ).apply {
            duration = 1000 // Duration of the animation in milliseconds
            repeatCount = Animation.INFINITE // Repeat animation indefinitely
            repeatMode = Animation.REVERSE // Reverse animation at the end
        }

        // Start the animation
        binding.fabAdd.startAnimation(scaleAnimation)
    }

    fun isServiceRunning(context: Context): Boolean {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (ScreenRecordingService::class.java.name == service.service.className) {
                return true
            }
        }
        return false
    }

    override fun onResume() {
        super.onResume()

        if (videoList.isEmpty() && !isServiceRunning(requireContext())){
            binding.noVideoView.visibility = View.VISIBLE
        } else {
            binding.noVideoView.visibility = View.GONE
        }
        if (isServiceRunning(requireContext())) {
            binding.stopFab.visibility = View.VISIBLE
            binding.fabAdd.visibility = View.GONE
        } else {
            binding.stopFab.visibility = View.GONE
            binding.fabAdd.visibility = View.VISIBLE
        }

    }



    fun isFloatingWidgetServiceRunning() : Boolean {
        val manager = requireContext().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (FloatingWidgetService::class.java.name == service.service.className) {
                return true
            }
        }
        return false
    }


}