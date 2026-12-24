
package com.gamingrecorder

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity

class MainActivity : Activity() {

    private lateinit var projectionManager: MediaProjectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE)
                    as MediaProjectionManager

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)

        val title = TextView(this)
        title.text = "GAMING RECORDER"
        title.textSize = 28f
        title.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "Record your Minecraft gameplay!"
        subtitle.textSize = 16f
        subtitle.gravity = Gravity.CENTER

        val startButton = Button(this)
        startButton.text = "START RECORDING"

        val stopButton = Button(this)
        stopButton.text = "STOP RECORDING"

        startButton.setOnClickListener {
            val intent = projectionManager.createScreenCaptureIntent()
            startActivityForResult(intent, 1001)
        }

        stopButton.setOnClickListener {
            val intent = Intent(this, RecordingService::class.java)
            intent.action = "STOP_RECORDING"
            startService(intent)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }

    @Deprecated("Legacy result callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1001 &&
            resultCode == RESULT_OK &&
            data != null
        ) {
            val intent = Intent(this, RecordingService::class.java)
            intent.action = "START_RECORDING"
            intent.putExtra("resultCode", resultCode)
            intent.putExtra("data", data)

            startForegroundService(intent)
        }
    }
}
