package com.example.mytv

// أضف في app/build.gradle.kts داخل dependencies:
//   implementation("androidx.media3:media3-exoplayer:1.4.1")
//   implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
//   implementation("androidx.media3:media3-ui:1.4.1")
//   implementation("androidx.appcompat:appcompat:1.7.0")
// وفي AndroidManifest.xml:
//   <uses-permission android:name="android.permission.INTERNET" />

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

// ضع هنا فقط روابط القنوات التي معك إذن ببثها
data class Channel(val name: String, val url: String)

class MainActivity : AppCompatActivity() {

    private val channels = listOf(
        Channel("بث تجريبي", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        // مواقع رسمية تفتح في المتصفح
        Channel("دبي الرياضية", "https://dubaisports.ae"),
        Channel("أبوظبي الرياضية", "https://adsports.ae"),
        Channel("قنوات الكأس", "https://www.alkass.net"),
        Channel("أوان", "https://www.awaan.ae"),
        Channel("ADtv", "https://adtv.ae")
    )
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        playerView = PlayerView(this)
        val list = ListView(this)
        list.adapter = ArrayAdapter(
            this, android.R.layout.simple_list_item_1, channels.map { it.name }
        )
        list.setOnItemClickListener { _, _, position, _ -> play(channels[position]) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(playerView, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        }
        setContentView(root)
    }

    // ننشئ المشغّل عند ظهور الشاشة ونحرره عند إخفائها
    override fun onStart() {
        super.onStart()
        player = ExoPlayer.Builder(this).build().also { playerView.player = it }
        play(channels.first())
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }

    private fun play(channel: Channel) {
        if (!channel.url.endsWith(".m3u8")) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(channel.url)))
            return
        }
        player?.apply {
            setMediaItem(MediaItem.fromUri(channel.url))
            prepare()
            playWhenReady = true
        }
    }
}
