package com.example.clock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaPlayer
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.IBinder

data class Track(val title: String, val artist: String, val uri: Uri)

/** Plays audio in the background and keeps playing when the UI is closed. */
class MusicService : Service() {
    inner class LocalBinder : Binder() { val service get() = this@MusicService }

    private val binder = LocalBinder()
    private var player: MediaPlayer? = null
    var tracks: List<Track> = emptyList()
    var index = -1
        private set
    var onChange: (() -> Unit)? = null

    val isPlaying get() = player?.isPlaying == true
    val position get() = player?.currentPosition ?: 0
    val duration get() = player?.duration ?: 0
    val current get() = tracks.getOrNull(index)

    override fun onBind(intent: Intent?): IBinder = binder
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_NOT_STICKY

    fun play(i: Int) {
        if (tracks.isEmpty()) return
        val n = (i + tracks.size) % tracks.size
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(this@MusicService, tracks[n].uri)
            setOnCompletionListener { play(index + 1) }
            setOnErrorListener { _, _, _ -> play(index + 1); true }
            prepare()
            start()
        }
        index = n
        showNotification()
        onChange?.invoke()
    }

    fun toggle() {
        val p = player ?: run { play(0); return }
        if (p.isPlaying) p.pause() else p.start()
        showNotification()
        onChange?.invoke()
    }

    fun next() = play(index + 1)
    fun prev() = play(if (position > 3000) index else index - 1)
    fun seekTo(ms: Int) { player?.seekTo(ms) }

    private fun showNotification() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("playback", "Playback", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n: Notification = Notification.Builder(this, "playback")
            .setSmallIcon(if (isPlaying) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause)
            .setContentTitle(current?.title ?: "Music Player")
            .setContentText(current?.artist ?: "")
            .setContentIntent(open)
            .setOngoing(isPlaying)
            .build()
        if (Build.VERSION.SDK_INT >= 29)
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(1, n)
        if (!isPlaying) stopForeground(STOP_FOREGROUND_DETACH)
    }

    override fun onDestroy() {
        player?.release()
        super.onDestroy()
    }
}
