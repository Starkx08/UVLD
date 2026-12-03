package com.uvld.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.*
import android.widget.*
import android.text.InputType
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var status: TextView
    private lateinit var results: LinearLayout
    private lateinit var count: TextView
    private val found = ConcurrentHashMap<String, String>()

    private val bg = Color.rgb(9, 12, 19)
    private val panel = Color.rgb(18, 24, 37)
    private val muted = Color.rgb(143, 155, 178)
    private val accent = Color.rgb(117, 119, 255)
    private val white = Color.rgb(244, 246, 251)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildUi()
        configureWebView()
        loadUrl("https://www.google.com")
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildUi() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(12), dp(10), dp(12), dp(8))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "▶  UVLD"
            textSize = 20f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = .08f
        }
        val sub = TextView(this).apply {
            text = "  VIDEO LINK DETECTOR"
            textSize = 9f
            setTextColor(muted)
        }
        header.addView(brand)
        header.addView(sub)
        outer.addView(header, LinearLayout.LayoutParams(-1, dp(38)))

        val addressRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(4), dp(4))
            setBackgroundColor(panel)
        }
        address = EditText(this).apply {
            hint = "Enter website URL"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 13f
            singleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(dp(5), 0, dp(5), 0)
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO) { loadUrl(text.toString()); true } else false
            }
        }
        val go = button("GO", accent)
        go.setOnClickListener { loadUrl(address.text.toString()) }
        addressRow.addView(address, LinearLayout.LayoutParams(0, dp(42), 1f))
        addressRow.addView(go, LinearLayout.LayoutParams(dp(54), dp(38)))
        val addressParams = LinearLayout.LayoutParams(-1, dp(50))
        addressParams.topMargin = dp(10)
        outer.addView(addressRow, addressParams)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = button("‹", panel)
        back.textSize = 24f
        back.setOnClickListener { if (web.canGoBack()) web.goBack() }
        val forward = button("›", panel)
        forward.textSize = 24f
        forward.setOnClickListener { if (web.canGoForward()) web.goForward() }
        val refresh = button("↻", panel)
        refresh.textSize = 20f
        refresh.setOnClickListener { web.reload() }
        val scan = button("⌕  SCAN VIDEO LINKS", accent)
        scan.setOnClickListener { scanPage() }
        actions.addView(back, LinearLayout.LayoutParams(dp(42), dp(40)).apply { rightMargin = dp(6) })
        actions.addView(forward, LinearLayout.LayoutParams(dp(42), dp(40)).apply { rightMargin = dp(6) })
        actions.addView(refresh, LinearLayout.LayoutParams(dp(42), dp(40)).apply { rightMargin = dp(7) })
        actions.addView(scan, LinearLayout.LayoutParams(0, dp(40), 1f))
        val actionParams = LinearLayout.LayoutParams(-1, dp(46))
        actionParams.topMargin = dp(7)
        outer.addView(actions, actionParams)

        status = TextView(this).apply {
            text = "Open a page, play a video, then scan."
            textSize = 10f
            setTextColor(muted)
            gravity = Gravity.CENTER_VERTICAL
        }
        outer.addView(status, LinearLayout.LayoutParams(-1, dp(25)))

        web = WebView(this)
        outer.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))

        val resultHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(5))
        }
        val title = TextView(this).apply {
            text = "DETECTED SOURCES"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            letterSpacing = .08f
        }
        count = TextView(this).apply {
            text = "0"
            textSize = 11f
            setTextColor(white)
            setPadding(dp(9), dp(4), dp(9), dp(4))
            setBackgroundColor(Color.rgb(39, 48, 76))
        }
        resultHeader.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        resultHeader.addView(count)
        outer.addView(resultHeader)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
        }
        results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(results)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, dp(155)))

        setContentView(outer)
        showEmpty("No sources yet. Scan a page to begin.")
    }

    private fun button(label: String, color: Int): Button =
        Button(this).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTextColor(white)
            setBackgroundColor(color)
            minHeight = 0
            minimumHeight = 0
            stateListAnimator = null
            setPadding(dp(5), 0, dp(5), 0)
        }

    private fun configureWebView() {
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.mediaPlaybackRequiresUserGesture = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)
        web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        CookieManager.getInstance().setAcceptCookie(true)

        web.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                url?.let { address.setText(it) }
                status.text = "Loading page…"
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                url?.let { address.setText(it) }
                status.text = "Page ready. Play a video, then scan."
            }

            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val u = request?.url?.toString() ?: return null
                val kind = kindFor(u)
                if (kind != null) {
                    runOnUiThread { addFound(u, "Network request · $kind") }
                }
                return null
            }
        }
        web.webChromeClient = WebChromeClient()
    }

    private fun loadUrl(raw: String) {
        var value = raw.trim()
        if (value.isEmpty()) return
        if (!value.contains("://")) value = "https://$value"
        try {
            val uri = URI(value)
            if (uri.scheme !in listOf("http", "https")) {
                status.text = "Only http:// and https:// websites are supported."
                return
            }
        } catch (_: Exception) {
            status.text = "Please enter a valid website address."
            return
        }
        address.setText(value)
        web.loadUrl(value)
    }

    private fun kindFor(raw: String): String? {
        val lower = raw.substringBefore("#").lowercase()
        val path = lower.substringBefore("?")
        return when {
            path.endsWith(".m3u8") -> "M3U8"
            path.endsWith(".mpd") -> "MPD"
            path.endsWith(".mp4") || path.endsWith(".m4v") -> "MP4"
            path.endsWith(".webm") -> "WEBM"
            path.endsWith(".mov") -> "MOV"
            path.endsWith(".ogv") || path.endsWith(".ogg") -> "OGG"
            else -> null
        }
    }

    private fun scanPage() {
        status.text = "Scanning page elements…"
        val js = """
            (function() {
              const out = [];
              const add = (u, source) => {
                if (u && typeof u === 'string' && !u.startsWith('data:') && !u.startsWith('javascript:'))
                  out.push({url:u, source:source});
              };
              document.querySelectorAll('video').forEach(v => {
                add(v.currentSrc, 'Video element · current source');
                add(v.src, 'Video element · src');
                v.querySelectorAll('source').forEach(s => add(s.src, 'Video element · source'));
              });
              document.querySelectorAll('source').forEach(s => add(s.src, 'Source element'));
              return JSON.stringify(out);
            })();
        """.trimIndent()
        web.evaluateJavascript(js) { encoded ->
            try {
                val decoded = if (encoded == null || encoded == "null") "[]" else
                    org.json.JSONTokener(encoded).nextValue() as? String ?: "[]"
                val array = JSONArray(decoded)
                var added = 0
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val url = obj.optString("url")
                    val source = obj.optString("source", "Page element")
                    if (url.isNotBlank() && addFound(url, source)) added++
                }
                status.text = "Scan complete · ${found.size} unique source(s) found"
                renderResults()
            } catch (_: Exception) {
                status.text = "Could not read page sources. Try again after video playback."
            }
        }
    }

    private fun addFound(url: String, source: String): Boolean {
        if (!url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("blob:")) return false
        val old = found.putIfAbsent(url, source)
        if (old == null) {
            runOnUiThread { renderResults() }
            return true
        }
        return false
    }

    private fun showEmpty(message: String) {
        results.removeAllViews()
        val tv = TextView(this).apply {
            text = message
            textSize = 11f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(18), dp(12), dp(18))
        }
        results.addView(tv)
        count.text = found.size.toString()
    }

    private fun renderResults() {
        if (!::results.isInitialized) return
        count.text = found.size.toString()
        if (found.isEmpty()) {
            showEmpty("No obvious video URLs found. Start playback and scan again.")
            return
        }
        results.removeAllViews()
        found.entries.sortedBy { it.key }.forEach { entry ->
            val url = entry.key
            val kind = if (url.startsWith("blob:")) "BLOB" else kindFor(url) ?: "VIDEO"
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(8), dp(10), dp(8))
                setBackgroundColor(panel)
            }
            val heading = TextView(this).apply {
                text = "$kind  ·  $url"
                textSize = 10f
                setTextColor(white)
                maxLines = 3
                setTextIsSelectable(true)
            }
            val origin = TextView(this).apply {
                text = entry.value
                textSize = 9f
                setTextColor(muted)
                setPadding(0, dp(4), 0, dp(5))
            }
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val copy = button("COPY LINK", accent)
            copy.setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Video URL", url))
                Toast.makeText(this@MainActivity, "Link copied", Toast.LENGTH_SHORT).show()
            }
            val open = button("OPEN", Color.rgb(42, 52, 75))
            open.setOnClickListener {
                if (url.startsWith("blob:")) {
                    Toast.makeText(this@MainActivity, "Blob URLs are temporary and only work in their original page.", Toast.LENGTH_LONG).show()
                } else {
                    web.loadUrl(url)
                }
            }
            row.addView(copy, LinearLayout.LayoutParams(0, dp(34), 1f).apply { rightMargin = dp(6) })
            row.addView(open, LinearLayout.LayoutParams(dp(82), dp(34)))
            card.addView(heading)
            card.addView(origin)
            card.addView(row)
            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(7)
            results.addView(card, params)
        }
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
