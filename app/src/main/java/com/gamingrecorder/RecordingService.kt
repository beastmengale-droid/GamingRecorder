
package com.gamingrecorder

import android.app.*
import android.content.*
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.os.Environment
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File

class RecordingService : Service() {

    private var recorder: MediaRecorder? = null
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var outputFile: File? = null

    companion object {
        const val CHANNEL_ID = "gaming_recorder_channel"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (intent?.action == "STOP_RECORDING") {
            stopRecording()
            return START_NOT_STICKY
        }

        if (intent?.action == "START_RECORDING") {
            startForeground(
                1,
                Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("Gaming Recorder")
                    .setContentText("Recording your screen")
                    .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                    .build()
            )

            val resultCode = intent.getIntExtra("resultCode", 0)
            val data = intent.getParcelableExtra("data") as? Intent

            if (data != null) {
                startRecording(resultCode, data)
            } else {
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun startRecording(
        resultCode: Int,
        data: Intent
    ) {
        try {
            val manager = getSystemService(
                MEDIA_PROJECTION_SERVICE
            ) as MediaProjectionManager

            projection = manager.getMediaProjection(
                resultCode,
                data
            )

            val metrics = DisplayMetrics()
            val windowManager =
                getSystemService(WINDOW_SERVICE) as WindowManager

            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)

            val width = metrics.widthPixels
            val height = metrics.heightPixels
            val density = metrics.densityDpi

            val folder = File(
                getExternalFilesDir(Environment.DIRECTORY_MOVIES),
                "GamingRecorder"
            )

            folder.mkdirs()

            outputFile = File(
                folder,
                "Recording_${System.currentTimeMillis()}.mp4"
            )

            val mediaRecorder =
                if (Build.VERSION.SDK_INT >= 31) {
                    MediaRecorder(this)
                } else {
                    @Suppress("DEPRECATION")
                    MediaRecorder()
                }

            recorder = mediaRecorder

            mediaRecorder.setVideoSource(
                MediaRecorder.VideoSource.SURFACE
            )
            mediaRecorder.setOutputFormat(
                MediaRecorder.OutputFormat.MPEG_4
            )
            mediaRecorder.setVideoEncoder(
                MediaRecorder.VideoEncoder.H264
            )
            mediaRecorder.setVideoSize(1280, 720)
            mediaRecorder.setVideoFrameRate(30)
            mediaRecorder.setVideoEncodingBitRate(4000000)
            mediaRecorder.setOutputFile(outputFile!!.absolutePath)

            mediaRecorder.prepare()

            virtualDisplay = projection!!.createVirtualDisplay(
                "GamingRecorder",
                1280,
                720,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                mediaRecorder.surface,
                null,
                null
            )

            mediaRecorder.start()

        } catch (e: Exception) {
            stopRecording()
        }
    }

    private fun stopRecording() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }

        try {
            recorder?.reset()
            recorder?.release()
        } catch (_: Exception) {
        }

        recorder = null

        virtualDisplay?.release()
        virtualDisplay = null

        projection?.stop()
        projection = null

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Gaming Recorder",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
    }
}
