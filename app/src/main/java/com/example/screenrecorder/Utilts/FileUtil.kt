package com.example.screenrecorder.Utilts
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.annotation.RequiresApi
import java.io.File

object FileUtil {
    fun getVideoFilePath(context: Context): String {
        val videoDirectory = File(
            context.getExternalFilesDir(Environment.DIRECTORY_MOVIES),
            "MyRecordings"
        )

        if (!videoDirectory.exists()) {
            videoDirectory.mkdirs()
        }

        return File(videoDirectory, "ScreenRecorder_${System.currentTimeMillis()}.mp4").absolutePath
    }





}
