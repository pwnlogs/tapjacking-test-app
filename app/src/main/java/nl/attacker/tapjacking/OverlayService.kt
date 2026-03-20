package nl.attacker.tapjacking

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.Button
import android.widget.LinearLayout
import androidx.core.app.NotificationCompat
import android.util.Log

class OverlayService : Service() {

    companion object {
        private const val TAG = "OverlayService"
    }

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: View

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private lateinit var params: WindowManager.LayoutParams


    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate 1")
        startForegroundService()
        Log.d(TAG, "onCreate 2")
        showOverlay()
        Log.d(TAG, "onCreate 3")
    }

    private fun startForegroundService() {
        val channelId = "overlay_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Overlay Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Overlay Running")
            .setContentText("Tap to open app")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        startForeground(1, notification)
    }


private fun showOverlay() {
    try {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        overlayView = Button(this).apply {
            text = "Close"
            setOnClickListener { stopSelf() }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        windowManager.addView(overlayView, params)

    } catch (e: Exception) {
        e.printStackTrace()
        stopSelf()
    }
}

    override fun onDestroy() {
        super.onDestroy()
        if (::overlayView.isInitialized) {
            windowManager.removeView(overlayView)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
