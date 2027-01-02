package com.autoku.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class Jembatan(private val c: Context) {
    private val ui = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun log(pesan: String, level: String) {
        LogStore.tambah(c, level, "web", pesan)
    }

    @JavascriptInterface
    fun simpan(k: String, v: String) {
        c.getSharedPreferences("autoku_data", Context.MODE_PRIVATE).edit().putString(k, v).apply()
    }

    @JavascriptInterface
    fun ambil(k: String): String = c.getSharedPreferences("autoku_data", Context.MODE_PRIVATE).getString(k, "") ?: ""


    @JavascriptInterface
    fun notifikasi(judul: String, isi: String) {
        Notif.kirim(c, judul, isi)
    }


    @JavascriptInterface
    fun toast(t: String) {
        ui.post { Toast.makeText(c, t, Toast.LENGTH_LONG).show() }
    }

    @JavascriptInterface
    fun getar(ms: Int) {
        val v = c.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        val a = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE), a)
    }

    @JavascriptInterface
    fun notifikasiLama(judul: String, isi: String) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val ch = NotificationChannel("autoku", "AutoKu", NotificationManager.IMPORTANCE_HIGH)
        ch.enableVibration(true)
        nm.createNotificationChannel(ch)
        val n = Notification.Builder(c, "autoku")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(isi)
            .setAutoCancel(true)
            .build()
        nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
    }
}

fun cocokWeb(url: String, kode: String): Boolean {
    val pola = Regex("@match\\s+web:(\\S+)").findAll(kode).map { it.groupValues[1] }.toList()
    if (pola.isEmpty()) return false
    val u = url.removePrefix("https://").removePrefix("http://")
    return pola.any { p ->
        val re = Regex("^" + p.split("*").joinToString(".*") { Regex.escape(it) } + "$")
        re.matches(u)
    }
}

private const val PRELUDE_WEB =
    "function toast(t){AutoKu.toast(String(t))}" +
    "function getar(ms){AutoKu.getar(ms)}" +
    "function notifikasi(j,i){AutoKu.notifikasi(String(j),String(i))}" +
    "try{navigator.vibrate=function(p){var m=Array.isArray(p)?p.reduce(function(a,b){return a+b},0):p;AutoKu.getar(m);return true}}catch(e){}"

class BrowserActivity : Activity() {
    private lateinit var wv: WebView
    private lateinit var alamat: EditText
    companion object {
        @Volatile
        var webView: WebView? = null
    }
    var pemilih: ValueCallback<Array<Uri>>? = null

    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()

    private fun kotak(isi: String, garis: String): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(Color.parseColor(isi))
        g.cornerRadius = dp(18).toFloat()
        g.setStroke(dp(1), Color.parseColor(garis))
        return g
    }

    private fun ukuran(): LinearLayout.LayoutParams {
        val p = LinearLayout.LayoutParams(dp(36), dp(36))
        p.setMargins(dp(2), 0, dp(2), 0)
        return p
    }

    private fun tombol(teks: String, desk: String, aksi: () -> Unit): TextView {
        val t = TextView(this)
        t.text = teks
        t.textSize = 17f
        t.gravity = Gravity.CENTER
        t.setTextColor(Color.parseColor("#F1F5F4"))
        t.background = kotak("#11181C", "#1E2B2F")
        t.contentDescription = desk
        t.setOnClickListener { aksi() }
        return t
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#0A0E11"))

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setBackgroundColor(Color.parseColor("#0A0E11"))
        bar.setPadding(dp(8), dp(8), dp(8), dp(8))

        alamat = EditText(this)
        alamat.setSingleLine(true)
        alamat.textSize = 12f
        alamat.setTextColor(Color.parseColor("#F1F5F4"))
        alamat.background = kotak("#11181C", "#1E2B2F")
        alamat.setPadding(dp(12), 0, dp(12), 0)
        alamat.imeOptions = EditorInfo.IME_ACTION_GO
        alamat.setOnEditorActionListener { _, a, _ ->
            if (a == EditorInfo.IME_ACTION_GO) {
                muat()
                true
            } else {
                false
            }
        }

        wv = WebView(this)
        webView = wv

        bar.addView(tombol("✕", "Tutup") { finish() }, ukuran())
        bar.addView(tombol("←", "Kembali") { if (wv.canGoBack()) wv.goBack() }, ukuran())
        bar.addView(tombol("→", "Maju") { if (wv.canGoForward()) wv.goForward() }, ukuran())
        val lpAlamat = LinearLayout.LayoutParams(0, dp(36), 1f)
        lpAlamat.setMargins(dp(4), 0, dp(4), 0)
        bar.addView(alamat, lpAlamat)
        bar.addView(tombol("↻", "Muat ulang") { wv.reload() }, ukuran())
        val buka = TextView(this)
        buka.text = "BUKA ↗"
        buka.textSize = 12f
        buka.typeface = Typeface.DEFAULT_BOLD
        buka.gravity = Gravity.CENTER
        buka.setTextColor(Color.parseColor("#1FBF85"))
        buka.background = kotak("#0B3B2C", "#1FBF85")
        buka.setPadding(dp(10), 0, dp(10), 0)
        buka.setOnClickListener { Luar.buka(this, wv.url ?: "https://pr.social/") }
        val lpBuka = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(36))
        lpBuka.setMargins(dp(2), 0, 0, 0)
        bar.addView(buka, lpBuka)
        root.addView(bar)

        wv.settings.javaScriptEnabled = true
        wv.settings.domStorageEnabled = true
        wv.settings.setSupportMultipleWindows(true)
        wv.settings.javaScriptCanOpenWindowsAutomatically = true
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
        wv.addJavascriptInterface(Jembatan(applicationContext), "AutoKu")
        wv.webChromeClient = ChromeAutoKu(this)
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val u = request?.url?.toString() ?: return false
                return Luar.tangani(this@BrowserActivity, u)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val v = view ?: return
                val u = url ?: return
                alamat.setText(u.removePrefix("https://").removePrefix("http://"))
                suntik(v, u)
            }
        }
        root.addView(wv, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        val awal = intent.getStringExtra("url") ?: "https://pr.social/"
        alamat.setText(awal.removePrefix("https://"))
        wv.loadUrl(awal)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 21) {
            pemilih?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
            pemilih = null
        }
    }

    override fun onDestroy() {
        if (webView === wv) webView = null
        super.onDestroy()
    }

    private fun muat() {
        var u = alamat.text.toString().trim()
        if (u.isEmpty()) return
        if (!u.startsWith("http")) u = "https://" + u
        wv.loadUrl(u)
    }

    private fun suntik(view: WebView, url: String) {
        for (s in ScriptStore.daftar(this)) {
            if (s.aktif && cocokWeb(url, s.kode)) {
                view.evaluateJavascript(PRELUDE_WEB + PRELUDE_NOTIF + PRELUDE_LOG + "\n" + s.kode, null)
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (wv.canGoBack()) wv.goBack() else super.onBackPressed()
    }
}

private const val PRELUDE_NOTIF =
    "(function(){function N(t,o){AutoKu.notifikasi(String(t),(o&&o.body)?String(o.body):'')}" +
    "N.permission='granted';" +
    "N.requestPermission=function(cb){if(cb)cb('granted');return Promise.resolve('granted')};" +
    "try{Object.defineProperty(window,'Notification',{value:N,configurable:true,writable:true})}catch(e){window.Notification=N}})();"
