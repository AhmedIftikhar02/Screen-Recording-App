package com.example.screenrecorder.Adapter

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.screenrecorder.Fragments.HomeFragment
import com.example.screenrecorder.R
import com.example.screenrecorder.Utils.SharedPreferenceManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import android.media.MediaMetadataRetriever
import android.util.Log

class HomeAdapter(private val context: Context, private var list: MutableList<String>) : RecyclerView.Adapter<HomeAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.video_view, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val video = list[position]

        val sizeOfVideo = File(video).length()
        holder.videoSize.text = "Size: ${formatFileSize(sizeOfVideo)}"

        val durationOfVideo = getVideoDuration(video)
        holder.videoDuration.text = "Duration: ${formatDuration(durationOfVideo)}"

        val videoName = video.substringAfterLast("/")

        holder.videoName.text = videoName
        Glide.with(context).load(video).into(holder.videoImage)
        holder.videoName.isSelected = true
        holder.itemView.setOnLongClickListener {
            // show bottom sheet Dialog
            val bottomSheetDialog = BottomSheetDialog(context)
            val view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_dialog, null)
            bottomSheetDialog.setContentView(view)
            bottomSheetDialog.show()
            val delete = view.findViewById<TextView>(R.id.deleteBtn)
            delete.setOnClickListener {
                list.removeAt(position)
                notifyDataSetChanged()
                // Update SharedPreferences
                SharedPreferenceManager.removeVideoFromList(context, video)
                bottomSheetDialog.dismiss()
                Toast.makeText(context, "Video deleted", Toast.LENGTH_SHORT).show()
                HomeFragment.binding.noVideoView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE

            }
            val share = view.findViewById<TextView>(R.id.shareBtn)
            share.setOnClickListener {
                // Share video
                shareVideo(video)
                bottomSheetDialog.dismiss()

            }
            val saveToGallery = view.findViewById<TextView>(R.id.saveBtn)
            saveToGallery.setOnClickListener {
                // Save video to gallery
                saveToGallery(video)
                bottomSheetDialog.dismiss()
            }




            true

        }

        holder.itemView.setOnClickListener {
            try {
                // Create a File object for the selected video
                val file = File(video)

                // Get a content URI for the video using FileProvider
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                Log.d("opening", "onBindViewHolder: $uri")

                // Create an Intent to play the video
                val playIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "video/mp4")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    clipData = ClipData.newUri(context.contentResolver, "Video", uri)
                }

                // Start the activity without a chooser
                try {
                    context.startActivity(playIntent)
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(context, "No app found to open this video", Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Log.d("errorInOpen", "onBindViewHolder: ${e.message}")
            }

        }


    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun updateList(newList: List<String>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }


    fun getVideoDuration(videoPath: String): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(videoPath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0L
        } catch (e: Exception) {
            e.printStackTrace()
            0L
        } finally {
            retriever.release()
        }
    }
    fun formatDuration(durationInMillis: Long): String {
        val seconds = durationInMillis / 1000 % 60
        val minutes = durationInMillis / (1000 * 60) % 60
        val hours = durationInMillis / (1000 * 60 * 60)

        return when {
            hours > 0 -> String.format("%d:%02d:%02d", hours, minutes, seconds)
            minutes > 0 -> String.format("%d:%02d", minutes, seconds)
            else -> String.format("%02d sec", seconds)
        }
    }





    fun formatFileSize(sizeInBytes: Long): String {
        val sizeInKB = sizeInBytes / 1024.0
        val sizeInMB = sizeInKB / 1024.0
        val sizeInGB = sizeInMB / 1024.0

        return when {
            sizeInGB >= 1 -> String.format("%.2f GB", sizeInGB)
            sizeInMB >= 1 -> String.format("%.2f MB", sizeInMB)
            else -> String.format("%.2f KB", sizeInKB)
        }
    }


    private fun saveToGallery(videoPath: String) {
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, File(videoPath).name)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/MyRecordings")
        }

        val contentResolver = context.contentResolver
        val uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)

        try {
            uri?.let {
                val outputStream = contentResolver.openOutputStream(it)
                val inputStream = FileInputStream(File(videoPath))

                inputStream.use { input ->
                    outputStream?.use { output ->
                        input.copyTo(output)
                    }
                }

                Toast.makeText(context, "Saved to Gallery in 'My Recordings'", Toast.LENGTH_SHORT).show()
            } ?: throw IOException("Failed to create new MediaStore record.")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to save video", Toast.LENGTH_SHORT).show()
        }
    }



    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val videoName: TextView = itemView.findViewById(R.id.videoTitle)
        val videoImage: ImageView = itemView.findViewById(R.id.videoImg)
        val videoSize = itemView.findViewById<TextView>(R.id.videoSize)
        val videoDuration = itemView.findViewById<TextView>(R.id.videoDuration)
    }

    private fun shareVideo(videoPath: String) {
        val file = File(videoPath)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share video using"))
    }
}
