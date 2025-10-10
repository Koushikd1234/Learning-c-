package com.example.keymapper

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.view.WindowManager
import android.widget.Button
import android.graphics.PixelFormat
import android.os.Build
import android.view.MotionEvent
import android.view.View
import android.util.Log
import dev.rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var keyMappingManager: KeyMappingManager
    private val overlayViews = ArrayList<View>()

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        keyMappingManager = KeyMappingManager(this)

        val keyMappings = keyMappingManager.loadKeyMappings()
        for (mapping in keyMappings) {
            addOverlayButton(mapping)
        }
    }

    private fun addOverlayButton(mapping: KeyMapping) {
        val overlayView = Button(this)
        overlayView.text = mapping.keyCode.toString()
        overlayView.alpha = 0.5f

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            mapping.x,
            mapping.y,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        windowManager.addView(overlayView, params)
        overlayViews.add(overlayView)

        overlayView.setOnTouchListener(object : View.OnTouchListener {
            private var initialX: Int = 0
            private var initialY: Int = 0
            private var initialTouchX: Float = 0.toFloat()
            private var initialTouchY: Float = 0.toFloat()

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        executeShellCommand("input tap ${mapping.x} ${mapping.y}")
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(overlayView, params)
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun executeShellCommand(command: String) {
        try {
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                Log.d("OverlayService", line!!)
            }
            process.waitFor()
        } catch (e: Exception) {
            Log.e("OverlayService", "Error executing command: $command", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        for (view in overlayViews) {
            windowManager.removeView(view)
        }
    }
}
