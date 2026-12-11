package com.example.clock

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.MediaStore
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private var service: MusicService? = null
    private val ui = Handler(Looper.getMainLooper())
    private lateinit var list: ListView
    private lateinit var title: TextView
    private lateinit var seek: SeekBar
    private lateinit var playBtn: Button
    private var dragging = false

    private val conn = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            service = (binder as MusicService.LocalBinder).service.also {
                it.onChange = { refresh() }
            }
            loadTracksIfAllowed()
            refresh()
        }
        override fun onServiceDisconnected(name: ComponentName) { service = null }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dp = resources.displayMetrics.density
        val pad = (16 * dp).toInt()

        list = ListView(this).apply {
            setOnItemClickListener { _, _, pos, _ -> service?.play(pos) }
        }
        title = TextView(this).apply {
            textSize = 16f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            text = "Nothing playing"
        }
        seek = SeekBar(this).apply {
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar, p: Int, fromUser: Boolean) {
                    if (fromUser) service?.seekTo(p)
                }
                override fun onStartTrackingTouch(s: SeekBar) { dragging = true }
                override fun onStopTrackingTouch(s: SeekBar) { dragging = false }
            })
        }
        playBtn = Button(this).apply { text = "Play"; setOnClickListener { service?.toggle() } }
        val prev = Button(this).apply { text = "Prev"; setOnClickListener { service?.prev() } }
        val next = Button(this).apply { text = "Next"; setOnClickListener { service?.next() } }
        val controls = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(prev); addView(playBtn); addView(next)
        }

        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(title); addView(seek); addView(controls)
        })

        startService(Intent(this, MusicService::class.java))
        bindService(Intent(this, MusicService::class.java), conn, Context.BIND_AUTO_CREATE)
        requestPermissions()
        tick()
    }

    private fun requestPermissions() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) {
            needed += Manifest.permission.READ_MEDIA_AUDIO
            needed += Manifest.permission.POST_NOTIFICATIONS
        } else needed += Manifest.permission.READ_EXTERNAL_STORAGE
        val missing = needed.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) requestPermissions(missing.toTypedArray(), 1)
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, res: IntArray) {
        loadTracksIfAllowed()
    }

    private fun audioPermission() =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE

    private fun loadTracksIfAllowed() {
        val svc = service ?: return
        if (checkSelfPermission(audioPermission()) != PackageManager.PERMISSION_GRANTED) return
        if (svc.tracks.isNotEmpty()) { showList(svc.tracks); return }
        val found = ArrayList<Track>()
        contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST),
            "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE"
        )?.use { c ->
            while (c.moveToNext()) {
                found += Track(
                    c.getString(1) ?: "Unknown",
                    c.getString(2) ?: "Unknown artist",
                    android.content.ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, c.getLong(0))
                )
            }
        }
        svc.tracks = found
        showList(found)
    }

    private fun showList(t: List<Track>) {
        list.adapter = object : ArrayAdapter<Track>(this, android.R.layout.simple_list_item_2, android.R.id.text1, t) {
            override fun getView(pos: Int, v: android.view.View?, parent: ViewGroup): android.view.View {
                val view = super.getView(pos, v, parent)
                view.findViewById<TextView>(android.R.id.text1).apply { text = t[pos].title; setTextColor(Color.WHITE) }
                view.findViewById<TextView>(android.R.id.text2).apply { text = t[pos].artist; setTextColor(0xFF8B93A1.toInt()) }
                return view
            }
        }
    }

    private fun refresh() {
        val s = service ?: return
        title.text = s.current?.let { "${it.title} — ${it.artist}" } ?: "Nothing playing"
        playBtn.text = if (s.isPlaying) "Pause" else "Play"
        seek.max = s.duration
    }

    private fun tick() {
        service?.let { if (!dragging) seek.progress = it.position }
        ui.postDelayed({ tick() }, 500)
    }

    override fun onDestroy() {
        service?.onChange = null
        ui.removeCallbacksAndMessages(null)
        unbindService(conn)
        super.onDestroy()
    }
}
