package com.example.pomodo.presentation.timer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.security.Provider

enum class TimerAction {START, STOP}
class TimerService : Service() {

    override fun onBind(p0: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action){
            TimerAction.START.name -> startForegroundService()
            TimerAction.STOP.name -> stopSelf()
        }

        return START_STICKY
    }

    private fun startForegroundService(){
        val channelId = "pomodoro_timer_channel"
        val notificationManager = getSystemService(NotificationManager::class.java)

        val channel = NotificationChannel(
            channelId,
            "Timer pomodoro",
            NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.status_bar_item_app_background)
            .setContentTitle("Foco Ativo")
            .setContentText("O timer está rodando")
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }
}