package com.stand.sounder

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.util.concurrent.ConcurrentLinkedQueue

class BeepService : Service() {
    private val binder = LocalBinder()
    private val mediaPlayerQueue = ConcurrentLinkedQueue<MediaPlayer>()

    inner class LocalBinder : Binder() {
        fun getService(): BeepService = this@BeepService
    }

    override fun onBind(intent: Intent): IBinder = binder

    @SuppressLint("ForegroundServiceType")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, createNotification()) // 必须调用
        playBeep()
        return START_NOT_STICKY
    }

    private fun playBeep() {
        var mediaPlayer = MediaPlayer().apply {
            val file = BeepManager.getPublicBeepFile(this@BeepService)
            if(!file.exists()) return
            setDataSource(file.absolutePath)
            setOnCompletionListener { stopSelf() }
            prepareAsync()
            setOnPreparedListener { start() }
        }
        mediaPlayerQueue.add(mediaPlayer)
    }

    override fun onDestroy() {
        mediaPlayerQueue.poll()?.release()
        super.onDestroy()
    }

    private fun createNotification(): Notification {
        val channelId = "beep_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Beep Service",
                NotificationManager.IMPORTANCE_MIN
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("音频播放中")
            .setSmallIcon(R.mipmap.ic_launcher_round) // 必须设置一个有效图标
            .build()
    }
}