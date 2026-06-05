package com.example.screenrecorder.Fragments

import android.app.ActivityManager
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.screenrecorder.R
import com.example.screenrecorder.Service.FloatingWidgetService
import com.example.screenrecorder.Service.ScreenRecordingService
import com.example.screenrecorder.Utils.SharedPreferenceManager
import com.example.screenrecorder.Utilts.PermissionsManager
import com.example.screenrecorder.databinding.FragmentSettingsBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton


class SettingsFragment : Fragment() {

    lateinit var binding: FragmentSettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Initialize the Switch state




        binding.popUpSwitch.isChecked = SharedPreferenceManager.getSwitchState(requireContext())


        binding.popUpSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isServiceRunning(requireContext())) {
                // Show a message and reset the switch to its previous state
                Toast.makeText(requireContext(), "Please try after recording completed", Toast.LENGTH_SHORT).show()
                binding.popUpSwitch.isChecked = !isChecked // Reset the switch to its previous state
            } else {
                // Save the switch state and update the text accordingly
                SharedPreferenceManager.saveSwitchState(requireContext(), isChecked)
                if (isChecked && PermissionsManager.IsOverLayGranted(requireContext())) {
                    binding.popUpTxt.text = "Floating Pop-up Enabled"
                } else {
                    binding.popUpTxt.text = "Floating Pop-up Disabled"
                }
            }
        }

        binding.howToUseView.setOnClickListener {
            if (!isServiceRunning(requireContext())){
                val dialog = Dialog(requireContext(), com.google.android.material.R.style.ThemeOverlay_Material3_MaterialCalendar_Fullscreen)
                dialog.setContentView(R.layout.how_to_use_lay)
                dialog.findViewById<FloatingActionButton>(R.id.CloseDialog).setOnClickListener {
                    dialog.dismiss()
                }
                dialog.show()
            }else{
                Toast.makeText(requireContext(), "Please try after recording completed", Toast.LENGTH_SHORT).show()
            }
        }


        binding.delaySec.text = SharedPreferenceManager.getTimeDelay(requireContext())
        binding.fpsSetTxt.text = SharedPreferenceManager.getFps(requireContext())
        binding.resolutionSetTxt.text = SharedPreferenceManager.getResolution(requireContext())
        binding.soundSetTxt.text = SharedPreferenceManager.getSoundSource(requireContext())
        binding.opacityPercent.text = SharedPreferenceManager.getOpacityPopup(requireContext())

        binding.popUpOpacity.setOnClickListener {
            showOptionsDialog("Select Opacity", arrayOf("25%", "50%", "75%", "100%")) { selectedOption ->
                SharedPreferenceManager.saveOpacityPopup(requireContext(), selectedOption)
                binding.opacityPercent.text = SharedPreferenceManager.getOpacityPopup(requireContext())
                // Handle the selected option
                Toast.makeText(requireContext(), "Selected Opacity: $selectedOption", Toast.LENGTH_SHORT).show()
            }
        }

        binding.timeDelayView.setOnClickListener {
            showOptionsDialog("Select Time Delay", arrayOf("3 sec", "5 sec", "10 sec")) { selectedOption ->
                SharedPreferenceManager.saveTimeDelay(requireContext(), selectedOption)
                binding.delaySec.text = SharedPreferenceManager.getTimeDelay(requireContext())
                // Handle the selected option
                Toast.makeText(requireContext(), "Selected Time Delay: $selectedOption", Toast.LENGTH_SHORT).show()
            }
        }

        binding.fpsView.setOnClickListener {
            showOptionsDialog("Select FPS", arrayOf("Default" ,"30 FPS", "60 FPS", "90 FPS")) { selectedOption ->
                SharedPreferenceManager.saveFps(requireContext(), selectedOption)
                binding.fpsSetTxt.text = SharedPreferenceManager.getFps(requireContext())
                // Handle the selected option
                Toast.makeText(requireContext(), "Selected FPS: $selectedOption", Toast.LENGTH_SHORT).show()
            }
        }

        binding.locationView.setOnClickListener {
            Toast.makeText(requireContext(), "storage/Movies/MyRecordings", Toast.LENGTH_SHORT).show()
        }

        binding.resolutionView.setOnClickListener {
            showOptionsDialog("Select Resolution", arrayOf( "Default", "360p", "480p", "720p", "1080p")) { selectedOption ->
                SharedPreferenceManager.saveResolution(requireContext(), selectedOption)
                binding.resolutionSetTxt.text = SharedPreferenceManager.getResolution(requireContext())
                // Handle the selected option
                Toast.makeText(requireContext(), "Selected Resolution: $selectedOption", Toast.LENGTH_SHORT).show()
            }
        }


        binding.soundSourceView.setOnClickListener {
            val options = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10 and above
                arrayOf("Device Internal Audio", "Mute", "Mice & Internal")
            } else {
                // Below Android 10
                arrayOf("Microphone", "Mute")
            }

            showOptionsDialog("Select Sound Source", options) { selectedOption ->
                SharedPreferenceManager.saveSoundSource(requireContext(), selectedOption)
                binding.soundSetTxt.text = SharedPreferenceManager.getSoundSource(requireContext())
                // Handle the selected option
                Toast.makeText(requireContext(), "Selected Sound Source: $selectedOption", Toast.LENGTH_SHORT).show()
            }
        }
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

    private fun showOptionsDialog(title: String, options: Array<String>, onOptionSelected: (String) -> Unit) {
        if (!isServiceRunning(requireContext())){
            AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setItems(options) { _, which ->
                    // which is the index of the selected item
                    onOptionSelected(options[which])
                }
                .create()
                .show()
        }else{
            Toast.makeText(requireContext(), "Please try after recording completed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (SharedPreferenceManager.getSwitchState(requireContext())){
            binding.popUpTxt.text = "Floating Pop-up Enabled"
        }else{
            binding.popUpTxt.text = "Floating Pop-up Disabled"
        }
    }

}