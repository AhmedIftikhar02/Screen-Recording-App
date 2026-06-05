package com.example.screenrecorder.Activities

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import com.example.screenrecorder.Fragments.AboutFragment
import com.example.screenrecorder.Fragments.HomeFragment
import com.example.screenrecorder.R
import com.example.screenrecorder.Fragments.SettingsFragment
import com.example.screenrecorder.Service.FloatingWidgetService
import com.example.screenrecorder.Utils.SharedPreferenceManager
import com.example.screenrecorder.Utilts.PermissionsManager
import com.example.screenrecorder.databinding.ActivityMainBinding
import com.google.android.gms.tasks.Task
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
class MainActivity : AppCompatActivity() {

    companion object{
        lateinit var binding: ActivityMainBinding
        private val UPDATE_REQUEST_CODE = 100
        private lateinit var appUpdateManager: AppUpdateManager
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        SharedPreferenceManager.performActionIfFirstTime(this) {
            // Your one-time action code here
           val dialog = Dialog(this, com.google.android.material.R.style.ThemeOverlay_Material3_MaterialCalendar_Fullscreen)
            dialog.setContentView(R.layout.how_to_use_lay)
            dialog.findViewById<FloatingActionButton>(R.id.CloseDialog).setOnClickListener {
                dialog.dismiss()
            }
            dialog.show()
        }



        // open home fragment as Default
        supportFragmentManager.beginTransaction().replace(R.id.mainFragContainer, HomeFragment()).commit()
        // setUp Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Set up Navigation Drawer
        val toggle = ActionBarDrawerToggle(this, binding.drawerLayout, binding.toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Set Navigation Item Selected Listener
        binding.navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_settings -> {
                    if (supportFragmentManager.findFragmentById(R.id.mainFragContainer) !is SettingsFragment) {
                        supportFragmentManager.beginTransaction()
                            .setCustomAnimations(
                                android.R.anim.slide_in_left, // Enter animation
                                android.R.anim.slide_out_right, // Exit animation
                                android.R.anim.slide_in_left, // Pop enter animation (when returning back)
                                android.R.anim.slide_out_right // Pop exit animation (when returning back)
                            )
                            .replace(R.id.mainFragContainer, SettingsFragment())
                            .addToBackStack(null) // Optionally add to back stack so you can return back to the previous fragment
                            .commit()
                    }
                }
                R.id.nav_about -> {
                    if (supportFragmentManager.findFragmentById(R.id.mainFragContainer) !is AboutFragment) {
                        supportFragmentManager.beginTransaction()
                            .setCustomAnimations(
                                android.R.anim.slide_in_left, // Enter animation
                                android.R.anim.slide_out_right, // Exit animation
                                android.R.anim.slide_in_left, // Pop enter animation (when returning back)
                                android.R.anim.slide_out_right // Pop exit animation (when returning back)
                            )
                            .replace(R.id.mainFragContainer, AboutFragment())
                            .addToBackStack(null) // Optionally add to back stack so you can return back to the previous fragment
                            .commit()
                    }
                }
                R.id.nav_exit -> {
                    val Alert = AlertDialog.Builder(this)
                    Alert.setTitle("Exit App")
                    Alert.setMessage("Are you sure you want to exit the app?")
                    Alert.setIcon(R.drawable.screen_icon_trans)
                    Alert.setPositiveButton("Yes") { _, _ ->
                        finish()
                    }
                    Alert.setNegativeButton("No") { _, _ ->
                    }
                    Alert.show()
                }
                R.id.nav_rate -> {
                    val url = "https://play.google.com/store/apps/dev?id=8446603120424227550&hl=en"
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse(url)
                    }
                    // Check if there's an activity to handle the intent
                    if (intent.resolveActivity(packageManager) != null) {
                        startActivity(intent)
                    }
                }
                R.id.nav_more_apps -> {
                    val url = "https://play.google.com/store/apps/dev?id=8446603120424227550&hl=en"
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse(url)
                    }
                    // Check if there's an activity to handle the intent
                    if (intent.resolveActivity(packageManager) != null) {
                        startActivity(intent)
                    }
                }
            }
            // Close the drawer after an item is clicked
            binding.drawerLayout.closeDrawers()
            true
        }


        // Go to settings with animation
        binding.settingBtn.setOnClickListener {
            if (supportFragmentManager.findFragmentById(R.id.mainFragContainer) !is SettingsFragment) {
                supportFragmentManager.beginTransaction()
                    .setCustomAnimations(
                        android.R.anim.slide_in_left, // Enter animation
                        android.R.anim.slide_out_right, // Exit animation
                        android.R.anim.slide_in_left, // Pop enter animation (when returning back)
                        android.R.anim.slide_out_right // Pop exit animation (when returning back)
                    )
                    .replace(R.id.mainFragContainer, SettingsFragment())
                    .addToBackStack(null) // Optionally add to back stack so you can return back to the previous fragment
                    .commit()
            }
        }

        // In-app update function ko yahan call karein
        checkForAppUpdate()

    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == UPDATE_REQUEST_CODE) {
            if (resultCode != Activity.RESULT_OK) {
                // Update failed ya cancel ho gayi
                Log.e("Update", "Update flow failed! Result code: $resultCode")
                // Dobara try karein ya user ko notify karein
            }
        }
    }



    private fun checkForAppUpdate() {
        appUpdateManager = AppUpdateManagerFactory.create(this)

        // Update ki availability check karein
        val appUpdateInfoTask: Task<AppUpdateInfo> = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                // Immediate update ke liye request karein
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    AppUpdateType.IMMEDIATE,
                    this,
                    UPDATE_REQUEST_CODE
                )
            }
        }
    }




    override fun onBackPressed() {
        // Close drawer if open
        if (binding.drawerLayout.isDrawerOpen(binding.navigationView)) {
            binding.drawerLayout.closeDrawers()
        } else {
            // Check if there are any fragments in the back stack
            val fragmentManager = supportFragmentManager
            if (fragmentManager.backStackEntryCount > 0) {
                fragmentManager.popBackStack()
            } else {
                // If no fragments in back stack, check if the current fragment is HomeFragment
                val currentFragment = fragmentManager.findFragmentById(R.id.mainFragContainer)
                if (currentFragment !is HomeFragment) {
                    // If the current fragment is not HomeFragment, navigate to HomeFragment
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.mainFragContainer, HomeFragment())
                        .commit()
                } else {
                    // If the current fragment is HomeFragment, allow the default back press behavior (close the app)
                    val Alert = AlertDialog.Builder(this)
                    Alert.setTitle("Exit App")
                    Alert.setMessage("Are you sure you want to exit the app?")
                    Alert.setIcon(R.drawable.screen_icon_trans)
                    Alert.setPositiveButton("Yes") { _, _ ->
                        super.onBackPressed()
                    }
                    Alert.setNegativeButton("No") { _, _ ->
                    }
                    Alert.show()
                }
            }
        }
    }






}