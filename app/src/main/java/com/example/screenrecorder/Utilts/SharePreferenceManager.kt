package com.example.screenrecorder.Utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object SharedPreferenceManager {

    private const val PREF_NAME = "screen_recorder_prefs"
    private const val KEY_TIME_DELAY = "time_delay"
    private const val KEY_FPS = "fps"
    private const val KEY_RESOLUTION = "resolution"
    private const val KEY_SOUND_SOURCE = "sound_source"
    private const val KEY_VIDEO_LIST = "video_list"
    private const val KEY_SWITCH_STATE = "switch_state"
    private const val KEY_OPACITY_POPUP = "opacity_popup"
    private const val KEY_IS_FIRST_TIME = "is_first_time"


    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun performActionIfFirstTime(context: Context, action: () -> Unit) {
        val prefs = getPreferences(context)
        val isFirstTime = prefs.getBoolean(KEY_IS_FIRST_TIME, true)

        if (isFirstTime) {
            action()
            prefs.edit().putBoolean(KEY_IS_FIRST_TIME, false).apply()
        }
    }


    fun saveOpacityPopup(context: Context, value: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_OPACITY_POPUP, value)
        editor.apply()
    }

    fun getOpacityPopup(context: Context): String? {
        return getPreferences(context).getString(KEY_OPACITY_POPUP, "Default") // Default is 100
    }

    fun saveTimeDelay(context: Context, value: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_TIME_DELAY, value)
        editor.apply()
    }

    fun getTimeDelay(context: Context): String? {
        return getPreferences(context).getString(KEY_TIME_DELAY, "3 sec") // Default is 3 sec
    }

    fun saveFps(context: Context, value: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_FPS, value)
        editor.apply()
    }

    fun getFps(context: Context): String? {
        return getPreferences(context).getString(KEY_FPS, "Default") // Default is 30 FPS
    }

    fun saveResolution(context: Context, value: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_RESOLUTION, value)
        editor.apply()
    }

    fun getResolution(context: Context): String? {
        return getPreferences(context).getString(KEY_RESOLUTION, "Default") // Default is 1080p
    }

    fun saveSoundSource(context: Context, value: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_SOUND_SOURCE, value)
        editor.apply()
    }

    fun getSoundSource(context: Context): String? {
        return getPreferences(context).getString(KEY_SOUND_SOURCE, "Mute") // Default is Microphone
    }


    fun saveVideoList(context: Context, videoList: List<String>) {
        val gson = Gson()
        val json = gson.toJson(videoList)
        val editor = getPreferences(context).edit()
        editor.putString(KEY_VIDEO_LIST, json)
        editor.apply()
    }

    fun getVideoList(context: Context): List<String> {
        val gson = Gson()
        val json = getPreferences(context).getString(KEY_VIDEO_LIST, "[]")
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(json, type)
    }

    fun removeVideoFromList(context: Context, videoPath: String) {
        val videoList = getVideoList(context)?.toMutableSet()
        videoList?.remove(videoPath)
        saveVideoList(context, videoList?.toMutableList() ?: emptyList())
    }


    fun saveSwitchState(context: Context, isChecked: Boolean) {
        val editor = getPreferences(context).edit()
        editor.putBoolean(KEY_SWITCH_STATE, isChecked)
        editor.apply()
    }

    fun getSwitchState(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_SWITCH_STATE, true) // Default is true
    }

}
