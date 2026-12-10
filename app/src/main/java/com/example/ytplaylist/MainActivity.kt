package com.example.ytplaylist

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    // ID playlist mặc định (phần sau "list=" trong link). Có thể đổi ngay trong app.
    private val defaultPlaylistId = "PLRXlAP8Kdguc"

    private lateinit var webView: WebView
    private lateinit var tvTitle: TextView
    private lateinit var btnPlayPause: Button
    private lateinit var etPlaylist: EditText
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val items = mutableListOf<String>()
    private var isPlaying = false

    private fun buildHtml(playlistId: String) = """
        <html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>html,body{margin:0;height:100%;background:#000}</style>
        </head><body>
        <div id="player"></div>
        <script src="https://www.youtube.com/iframe_api"></script>
        <script>
        var player, sent = false;
        function onYouTubeIframeAPIReady() {
          player = new YT.Player('player', {
            width: '100%', height: window.innerHeight,
            playerVars: { listType: 'playlist', list: '$playlistId', playsinline: 1 },
            events: {
              onStateChange: function(e) {
                if (!sent) {
                  var pl = player.getPlaylist();
                  if (pl && pl.length) { sent = true; Android.onPlaylist(JSON.stringify(pl)); }
                }
                var d = player.getVideoData();
                Android.onState(e.data, player.getPlaylistIndex(), d ? d.title : '');
              },
              onError: function(e) { Android.onError(e.data); }
            }
          });
        }
        </script></body></html>
    """.trimIndent()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        tvTitle = findViewById(R.id.tvTitle)
        btnPlayPause = findViewById(R.id.btnPlayPause)
        etPlaylist = findViewById(R.id.etPlaylist)
        listView = findViewById(R.id.listVideos)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        listView.adapter = adapter

        webView.settings.javaScriptEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(Bridge(), "Android")

        etPlaylist.setText(defaultPlaylistId)
        loadPlaylist(defaultPlaylistId)

        findViewById<Button>(R.id.btnLoad).setOnClickListener {
            loadPlaylist(parsePlaylistId(etPlaylist.text.toString()))
        }
        findViewById<Button>(R.id.btnPrev).setOnClickListener { js("player.previousVideo()") }
        findViewById<Button>(R.id.btnNext).setOnClickListener { js("player.nextVideo()") }
        btnPlayPause.setOnClickListener {
            js(if (isPlaying) "player.pauseVideo()" else "player.playVideo()")
        }
        listView.setOnItemClickListener { _, _, position, _ ->
            js("player.playVideoAt($position)")
        }
    }

    private fun parsePlaylistId(input: String): String {
        val text = input.trim()
        return Regex("[?&]list=([A-Za-z0-9_-]+)").find(text)?.groupValues?.get(1) ?: text
    }

    private fun loadPlaylist(id: String) {
        items.clear()
        adapter.notifyDataSetChanged()
        isPlaying = false
        btnPlayPause.text = "▶ Play"
        tvTitle.text = "Đang tải..."
        webView.loadDataWithBaseURL(
            "https://www.youtube.com", buildHtml(id), "text/html", "utf-8", null
        )
    }

    private fun js(code: String) = webView.evaluateJavascript(code, null)

    inner class Bridge {
        @JavascriptInterface
        fun onPlaylist(json: String) = runOnUiThread {
            val arr = JSONArray(json)
            items.clear()
            for (i in 0 until arr.length()) items.add("Video ${i + 1}")
            adapter.notifyDataSetChanged()
        }

        @JavascriptInterface
        fun onState(state: Int, index: Int, title: String) = runOnUiThread {
            isPlaying = state == 1
            btnPlayPause.text = if (isPlaying) "⏸ Pause" else "▶ Play"
            if (title.isNotEmpty()) {
                tvTitle.text = title
                if (index in items.indices) {
                    items[index] = "${index + 1}. $title"
                    adapter.notifyDataSetChanged()
                }
            }
        }

        @JavascriptInterface
        fun onError(code: Int) = runOnUiThread {
            tvTitle.text = "Lỗi phát video (mã $code). Kiểm tra ID playlist hoặc video không cho nhúng."
        }
    }

    override fun onPause() { super.onPause(); webView.onPause() }
    override fun onResume() { super.onResume(); webView.onResume() }
    override fun onDestroy() { webView.destroy(); super.onDestroy() }
}
