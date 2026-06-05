package com.example.screenrecorder.Fragments

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.screenrecorder.R
import com.example.screenrecorder.databinding.FragmentAboutBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton

class AboutFragment : Fragment() {

    var toggleAbout : Boolean = false
    var howToUseToggle : Boolean = false
    var versionToggle : Boolean = false

    lateinit var binding : FragmentAboutBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.versionContent.text = getVersionName()

        binding.aboutUsToggle.setOnClickListener {
            if (toggleAbout) {
                // Fade out animation
                binding.aboutUsContent.animate()
                    .alpha(0f)
                    .setDuration(300) // Duration of the animation in milliseconds
                    .withEndAction {
                        binding.aboutUsContent.visibility = View.GONE
                    }
            } else {
                binding.aboutUsContent.visibility = View.VISIBLE
                // Fade in animation
                binding.aboutUsContent.alpha = 0f
                binding.aboutUsContent.animate()
                    .alpha(1f)
                    .setDuration(300) // Duration of the animation in milliseconds
            }
            toggleAbout = !toggleAbout
        }

        binding.versionToggle.setOnClickListener {
            if (versionToggle) {
                // Fade out animation
                binding.versionContent.animate()
                    .alpha(0f)
                    .setDuration(300) // Duration of the animation in milliseconds
                    .withEndAction {
                        binding.versionContent.visibility = View.GONE
                    }
            } else {
                binding.versionContent.visibility = View.VISIBLE
                // Fade in animation
                binding.versionContent.alpha = 0f
                binding.versionContent.animate()
                    .alpha(1f)
                    .setDuration(300) // Duration of the animation in milliseconds
            }
            versionToggle = !versionToggle
        }

        binding.howToUseToggle.setOnClickListener {
            if (howToUseToggle) {
                // Fade out animation
                binding.howToUseContent.animate()
                    .alpha(0f)
                    .setDuration(300) // Duration of the animation in milliseconds
                    .withEndAction {
                        binding.howToUseContent.visibility = View.GONE
                    }
                binding.howToUseBtn.animate()
                    .alpha(0f)
                    .setDuration(300) // Duration of the animation in milliseconds
                    .withEndAction {
                        binding.howToUseBtn.visibility = View.GONE
                    }
            } else {
                binding.howToUseContent.visibility = View.VISIBLE
                binding.howToUseBtn.visibility = View.VISIBLE
                // Fade in animation
                binding.howToUseContent.alpha = 0f
                binding.howToUseContent.animate()
                    .alpha(1f)
                    .setDuration(300) // Duration of the animation in milliseconds

                binding.howToUseBtn.alpha = 0f
                binding.howToUseBtn.animate()
                    .alpha(1f)
                    .setDuration(300) // Duration of the animation in milliseconds
            }
            howToUseToggle = !howToUseToggle
        }

        binding.howToUseBtn.setOnClickListener {
            val dialog = Dialog(requireActivity(), com.google.android.material.R.style.ThemeOverlay_Material3_MaterialCalendar_Fullscreen)
            dialog.setContentView(R.layout.how_to_use_lay)
            dialog.findViewById<FloatingActionButton>(R.id.CloseDialog).setOnClickListener {
                dialog.dismiss()
            }
            dialog.show()
        }
    }






    private fun getVersionName(): String {
        val pInfo = requireActivity().packageManager.getPackageInfo(requireActivity().packageName, 0)
        return pInfo.versionName
    }

}