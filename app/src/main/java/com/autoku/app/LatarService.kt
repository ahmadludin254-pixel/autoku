package com.autoku.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

class LatarService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("autoku_latar", "AutoKu berjalan", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "autoku_latar")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("AutoKu berjalan")
            .setContentText("Script aktif sedang dijalankan")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(2, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(2, n)
        }
        return START_STICKY
    }
}
