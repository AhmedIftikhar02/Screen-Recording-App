package com.example.screenrecorder.Activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import com.bumptech.glide.Glide
import com.example.screenrecorder.R
import com.example.screenrecorder.Utilts.PermissionsManager
import com.example.screenrecorder.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {
    private lateinit var binding : ActivitySplashBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

       // load GIF
        Glide.with(this).load(R.drawable.splash_gif).into(binding.splashBg)

        // delay for 2 seconds
       Handler().postDelayed({
           if (PermissionsManager.isNotificationGranted(this) && PermissionsManager.IsOverLayGranted(this)){
               Intent(this, MainActivity::class.java).also {
                   startActivity(it)
               }
               finish()
           }else{
                Intent(this, PermissionActivity::class.java).also {
                     startActivity(it)
                }
                finish()
           }

       }, 2000)

    }
}