package com.example.screenrecorder.Activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.example.screenrecorder.R
import com.example.screenrecorder.Utilts.PermissionsManager
import com.example.screenrecorder.databinding.ActivityPermissionBinding

class PermissionActivity : AppCompatActivity() {

    lateinit var binding: ActivityPermissionBinding
    var OverLayToggle : Boolean = false
    var NotificationToggle : Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPermissionBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.overlayCardToggle.setOnClickListener {
            binding.overLayGuide.visibility = if(OverLayToggle) View.GONE else View.VISIBLE
            binding.overLayBtn.visibility = if(OverLayToggle) View.GONE else View.VISIBLE
            OverLayToggle = !OverLayToggle
        }
        binding.notificationCardToggle.setOnClickListener {
            binding.notificationGuide.visibility = if(NotificationToggle) View.GONE else View.VISIBLE
            binding.notificationBtn.visibility = if(NotificationToggle) View.GONE else View.VISIBLE
            NotificationToggle = !NotificationToggle
        }

        binding.overLayBtn.setOnClickListener {
            PermissionsManager.requestOverLayPermission(this)
        }
        binding.notificationBtn.setOnClickListener {
            PermissionsManager.requestNotificationPermission(this)
        }

    }

    override fun onResume() {
        super.onResume()
        if(PermissionsManager.IsOverLayGranted(this) && PermissionsManager.isNotificationGranted(this)){
            Intent(this, MainActivity::class.java).also {
                startActivity(it)
                finish()
            }
        }
        if (PermissionsManager.IsOverLayGranted(this)){
            binding.overLayBtnText.text = "Permission Granted"
        }
        if (PermissionsManager.isNotificationGranted(this)){
            binding.notificationBtnText.text = "Permission Granted"
        }
    }
}