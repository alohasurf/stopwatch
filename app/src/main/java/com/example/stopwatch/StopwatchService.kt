package com.example.stopwatch

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.stopwatch.utils.formatTime
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class StopwatchService : Service() {

    private val binder = StopwatchBinder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning

    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime: StateFlow<Long> = _elapsedTime

    private var startTime = 0L
    private var elapsedTimeBeforePause = 0L

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> start()
            ACTION_PAUSE -> pause()
            ACTION_RESET -> reset()
        }
        return START_NOT_STICKY
    }

    private fun start() {
        if (_isRunning.value) return // Prevent multiple starts
        _isRunning.value = true
        startTime = System.currentTimeMillis()
        startForeground(NOTIFICATION_ID, buildNotification())

        timerJob = scope.launch {
            var notificationUpdateTime = 0L
            while (_isRunning.value) {
                val currentTime = System.currentTimeMillis()
                _elapsedTime.value = elapsedTimeBeforePause + (currentTime - startTime)

                if (currentTime - notificationUpdateTime > 1000) {
                    getNotificationManager().notify(NOTIFICATION_ID, buildNotification())
                    notificationUpdateTime = currentTime
                }
                delay(10) // UI update precision
            }
        }
    }

    private fun pause() {
        if (!_isRunning.value) return
        _isRunning.value = false
        elapsedTimeBeforePause = _elapsedTime.value
        timerJob?.cancel()
        stopForeground(STOP_FOREGROUND_DETACH)
    }

    private fun reset() {
        pause()
        elapsedTimeBeforePause = 0L
        _elapsedTime.value = 0L
        getNotificationManager().notify(NOTIFICATION_ID, buildNotification())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Stopwatch",
                NotificationManager.IMPORTANCE_LOW
            )
            getNotificationManager().createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): android.app.Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val timeFormatted = formatTime(_elapsedTime.value)

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Stopwatch")
            .setContentText("Elapsed Time: $timeFormatted")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .build()
    }

    private fun getNotificationManager() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    override fun onBind(intent: Intent?): IBinder = binder

    inner class StopwatchBinder : Binder() {
        fun getService(): StopwatchService = this@StopwatchService
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    companion object {
        const val ACTION_START = "com.example.stopwatch.ACTION_START"
        const val ACTION_PAUSE = "com.example.stopwatch.ACTION_PAUSE"
        const val ACTION_RESET = "com.example.stopwatch.ACTION_RESET"

        private const val NOTIFICATION_CHANNEL_ID = "stopwatch_channel"
        private const val NOTIFICATION_ID = 1
    }
}